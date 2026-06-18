-- ============================================================================
-- MIGRATION: Flujo Completo de Préstamos
-- Ejecutar en Supabase SQL Editor ANTES de probar la funcionalidad.
-- ============================================================================

-- 1. Función RPC: Buscar cliente por DNI
-- Retorna datos del cliente, si tiene préstamos activos, y elegibilidad
-- ============================================================================

CREATE OR REPLACE FUNCTION public.buscar_cliente_por_dni(p_dni TEXT)
RETURNS JSON
LANGUAGE plpgsql
SECURITY DEFINER
AS $$
DECLARE
  v_result JSON;
  v_user_id UUID;
  v_email TEXT;
  v_nombres TEXT;
  v_apellidos TEXT;
  v_telefono TEXT;
  v_tiene_prestamo BOOLEAN := FALSE;
  v_prestamo_activo JSON := NULL;
  v_score INT := 0;
  v_ingreso_promedio NUMERIC := 0;
  v_monto_maximo NUMERIC := 0;
  v_segmento TEXT := 'NO_APLICA';
  v_tiene_solicitud_pendiente BOOLEAN := FALSE;
BEGIN
  -- Buscar en perfiles_clientes primero (tabla del sistema de scoring)
  SELECT pc.user_id, u.email, pc.nombres, pc.apellidos, pc.telefono
  INTO v_user_id, v_email, v_nombres, v_apellidos, v_telefono
  FROM public.perfiles_clientes pc
  JOIN auth.users u ON u.id = pc.user_id
  WHERE pc.dni = p_dni OR pc.documento = p_dni
  LIMIT 1;

  -- Si no se encontró en perfiles_clientes, buscar directamente en auth.users
  -- usando raw_user_meta_data o la tabla de cuentas
  IF v_user_id IS NULL THEN
    -- Intentar búsqueda por metadata del usuario
    SELECT u.id, u.email,
           COALESCE(u.raw_user_meta_data->>'nombres', u.raw_user_meta_data->>'full_name', 'Cliente'),
           COALESCE(u.raw_user_meta_data->>'apellidos', ''),
           COALESCE(u.raw_user_meta_data->>'telefono', '')
    INTO v_user_id, v_email, v_nombres, v_apellidos, v_telefono
    FROM auth.users u
    WHERE u.raw_user_meta_data->>'dni' = p_dni
       OR u.raw_user_meta_data->>'documento' = p_dni
    LIMIT 1;
  END IF;

  -- Si aún no se encontró, retornar null
  IF v_user_id IS NULL THEN
    RETURN json_build_object(
      'encontrado', FALSE,
      'mensaje', 'No se encontró un cliente con DNI ' || p_dni
    );
  END IF;

  -- Verificar si tiene préstamo activo
  SELECT TRUE, json_build_object(
    'id', p.id,
    'tipo', p.tipo,
    'numero_enmascarado', p.numero_enmascarado,
    'capital_total', p.capital_total,
    'capital_pendiente', p.capital_pendiente,
    'cuota_numero', p.cuota_numero,
    'cuotas_total', p.cuotas_total,
    'fecha_limite', p.fecha_limite
  )
  INTO v_tiene_prestamo, v_prestamo_activo
  FROM public.prestamos p
  WHERE p.user_id = v_user_id
    AND p.capital_pendiente > 0
  ORDER BY p.fecha_limite ASC
  LIMIT 1;

  -- Verificar si tiene solicitud pendiente
  SELECT EXISTS(
    SELECT 1 FROM public.solicitudes_credito
    WHERE cliente_dni = p_dni AND estado = 'pendiente'
  ) INTO v_tiene_solicitud_pendiente;

  -- Obtener score transaccional si existe
  SELECT st.score_transaccional, st.ingreso_promedio_ref
  INTO v_score, v_ingreso_promedio
  FROM public.scores_transaccionales st
  JOIN public.creditos_preaprobados cp ON cp.score_id = st.id
  WHERE cp.user_id = v_user_id
  ORDER BY cp.fecha_preaprobacion DESC
  LIMIT 1;

  -- Si no tiene score, asignar un score base por defecto
  IF v_score IS NULL OR v_score = 0 THEN
    v_score := 400;
    v_ingreso_promedio := 1500;
  END IF;

  -- Calcular monto máximo elegible basado en score
  IF v_tiene_prestamo THEN
    v_monto_maximo := 0;
    v_segmento := 'CON_PRESTAMO';
  ELSIF v_tiene_solicitud_pendiente THEN
    v_monto_maximo := 0;
    v_segmento := 'SOLICITUD_PENDIENTE';
  ELSE
    IF v_score >= 650 THEN
      v_segmento := 'PREMIER';
      v_monto_maximo := LEAST(15000, v_ingreso_promedio * 5);
    ELSIF v_score >= 450 THEN
      v_segmento := 'ESTANDAR';
      v_monto_maximo := LEAST(8000, v_ingreso_promedio * 3);
    ELSIF v_score >= 300 THEN
      v_segmento := 'BASICO';
      v_monto_maximo := LEAST(3000, v_ingreso_promedio * 2);
    ELSE
      v_segmento := 'NO_APLICA';
      v_monto_maximo := 0;
    END IF;
  END IF;

  -- Construir resultado
  v_result := json_build_object(
    'encontrado', TRUE,
    'user_id', v_user_id,
    'email', v_email,
    'nombres', COALESCE(v_nombres, ''),
    'apellidos', COALESCE(v_apellidos, ''),
    'telefono', COALESCE(v_telefono, ''),
    'dni', p_dni,
    'tiene_prestamo', COALESCE(v_tiene_prestamo, FALSE),
    'prestamo_activo', v_prestamo_activo,
    'tiene_solicitud_pendiente', v_tiene_solicitud_pendiente,
    'score', COALESCE(v_score, 0),
    'ingreso_promedio', COALESCE(v_ingreso_promedio, 0),
    'monto_maximo_elegible', COALESCE(v_monto_maximo, 0),
    'segmento', v_segmento
  );

  RETURN v_result;
END;
$$;

GRANT EXECUTE ON FUNCTION public.buscar_cliente_por_dni TO authenticated;

-- ============================================================================
-- 2. Actualizar función aprobar_solicitud
-- Ahora crea préstamo real + transacción de desembolso + notificación
-- ============================================================================

CREATE OR REPLACE FUNCTION public.aprobar_solicitud(
  p_solicitud_id INT,
  p_monto_aprobado DECIMAL
) RETURNS void AS $$
DECLARE
  v_cliente_email VARCHAR;
  v_cliente_user_id UUID;
  v_plazo INT;
  v_cuenta_id UUID;
  v_prestamo_id UUID;
  v_tea NUMERIC := 0.60; -- TEA 60%
  v_tem NUMERIC;
  v_factor NUMERIC;
  v_cuota_total NUMERIC;
  v_capital_cuota NUMERIC;
  v_intereses_cuota NUMERIC;
  v_seguros_cuota NUMERIC;
BEGIN
  -- Obtener datos de la solicitud
  SELECT cliente_email, plazo_meses
  INTO v_cliente_email, v_plazo
  FROM public.solicitudes_credito
  WHERE id = p_solicitud_id;

  IF v_plazo IS NULL OR v_plazo <= 0 THEN
    v_plazo := 12;
  END IF;

  -- Calcular cuota mensual (sistema francés)
  v_tem := POWER(1 + v_tea, 1.0 / 12) - 1;
  v_factor := v_tem * POWER(1 + v_tem, v_plazo) / (POWER(1 + v_tem, v_plazo) - 1);
  v_cuota_total := ROUND(p_monto_aprobado * v_factor, 2);
  v_capital_cuota := ROUND(p_monto_aprobado / v_plazo, 2);
  v_intereses_cuota := ROUND(v_cuota_total - v_capital_cuota - 15, 2); -- 15 = seguros fijos
  IF v_intereses_cuota < 0 THEN v_intereses_cuota := 0; END IF;
  v_seguros_cuota := 15;

  -- Actualizar estado de solicitud
  UPDATE public.solicitudes_credito
  SET estado = 'aprobado',
      monto_solicitado = p_monto_aprobado,
      fecha_resolucion = timezone('utc'::text, now()),
      analista_id = auth.uid()
  WHERE id = p_solicitud_id
  RETURNING cliente_email INTO v_cliente_email;

  -- Buscar al usuario cliente por email
  SELECT id INTO v_cliente_user_id
  FROM auth.users
  WHERE email = v_cliente_email;

  IF v_cliente_user_id IS NOT NULL THEN
    -- Generar UUID para el préstamo
    v_prestamo_id := extensions.gen_random_uuid();

    -- Crear préstamo real en la tabla de préstamos
    INSERT INTO public.prestamos (
      id, user_id, tipo, numero_enmascarado,
      capital_total, capital_pendiente,
      cuota_numero, cuotas_total,
      fecha_limite,
      capital_cuota, intereses_cuota, seguros_cuota
    ) VALUES (
      v_prestamo_id,
      v_cliente_user_id,
      'Crédito Personal',
      'PRE-****-' || to_char(now(), 'YYYY'),
      p_monto_aprobado,
      p_monto_aprobado,
      1,
      v_plazo,
      CURRENT_DATE + interval '1 month',
      v_capital_cuota,
      v_intereses_cuota,
      v_seguros_cuota
    );

    -- Buscar cuenta principal del cliente para desembolsar
    SELECT id INTO v_cuenta_id
    FROM public.cuentas
    WHERE user_id = v_cliente_user_id
    ORDER BY saldo DESC
    LIMIT 1;

    IF v_cuenta_id IS NOT NULL THEN
      -- Acreditar monto en la cuenta del cliente
      UPDATE public.cuentas
      SET saldo = saldo + p_monto_aprobado
      WHERE id = v_cuenta_id;

      -- Registrar transacción de desembolso
      INSERT INTO public.transacciones (id, cuenta_id, tipo, descripcion, monto, fecha)
      VALUES (
        extensions.gen_random_uuid(),
        v_cuenta_id,
        'credito',
        'Desembolso Crédito Personal - Solicitud #' || p_solicitud_id,
        p_monto_aprobado,
        now()
      );
    END IF;

    -- Crear notificación para el cliente
    INSERT INTO public.notificaciones_cliente (
      user_id, solicitud_id, tipo, titulo, mensaje, monto
    ) VALUES (
      v_cliente_user_id,
      p_solicitud_id,
      'credito_aprobado',
      '¡Crédito Aprobado!',
      'Tu solicitud de crédito ha sido aprobada y desembolsada exitosamente por un monto de S/ ' || p_monto_aprobado || '. Revisa tu cuenta para ver el depósito.',
      p_monto_aprobado
    );
  END IF;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- ============================================================================
-- 3. Actualizar función rechazar_solicitud
-- Ahora crea notificación de rechazo al cliente
-- ============================================================================

CREATE OR REPLACE FUNCTION public.rechazar_solicitud(
  p_solicitud_id INT,
  p_motivo TEXT DEFAULT 'No cumple con los criterios de evaluación.'
) RETURNS void AS $$
DECLARE
  v_cliente_email VARCHAR;
  v_cliente_user_id UUID;
BEGIN
  -- Actualizar estado de solicitud
  UPDATE public.solicitudes_credito
  SET estado = 'rechazado',
      fecha_resolucion = timezone('utc'::text, now()),
      analista_id = auth.uid()
  WHERE id = p_solicitud_id
  RETURNING cliente_email INTO v_cliente_email;

  -- Buscar al usuario cliente por email
  SELECT id INTO v_cliente_user_id
  FROM auth.users
  WHERE email = v_cliente_email;

  IF v_cliente_user_id IS NOT NULL THEN
    -- Crear notificación de rechazo
    INSERT INTO public.notificaciones_cliente (
      user_id, solicitud_id, tipo, titulo, mensaje, monto
    ) VALUES (
      v_cliente_user_id,
      p_solicitud_id,
      'credito_rechazado',
      'Solicitud No Aprobada',
      'Lo sentimos, tu solicitud de crédito no pudo ser aprobada en este momento. Motivo: ' || COALESCE(p_motivo, 'No cumple con los criterios de evaluación.'),
      0
    );
  END IF;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- ============================================================================
-- 4. Agregar columna solicitud_id a notificaciones si no existe
-- ============================================================================

ALTER TABLE public.notificaciones_cliente
  ADD COLUMN IF NOT EXISTS solicitud_id INT REFERENCES public.solicitudes_credito(id);

-- ============================================================================
-- 5. Política para permitir inserción de notificaciones por analistas
-- ============================================================================

DROP POLICY IF EXISTS "Analistas insertan notificaciones" ON public.notificaciones_cliente;
CREATE POLICY "Analistas insertan notificaciones" ON public.notificaciones_cliente
  FOR INSERT WITH CHECK (
    EXISTS (
      SELECT 1 FROM public.asesores_negocio WHERE auth_user_id = auth.uid() AND activo = TRUE
    )
  );

-- ============================================================================
-- 6. Permisos
-- ============================================================================

GRANT EXECUTE ON FUNCTION public.buscar_cliente_por_dni TO authenticated;
GRANT EXECUTE ON FUNCTION public.aprobar_solicitud TO authenticated;
GRANT EXECUTE ON FUNCTION public.rechazar_solicitud TO authenticated;
GRANT SELECT, INSERT ON public.prestamos TO authenticated;
GRANT SELECT, INSERT ON public.transacciones TO authenticated;
GRANT SELECT, UPDATE ON public.cuentas TO authenticated;
GRANT SELECT, INSERT, UPDATE ON public.notificaciones_cliente TO authenticated;
