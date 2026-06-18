-- 1. Tabla principal de Solicitudes de Crédito
CREATE TABLE IF NOT EXISTS public.solicitudes_credito (
  id SERIAL PRIMARY KEY,
  cliente_dni TEXT NOT NULL,
  cliente_nombres TEXT NOT NULL,
  cliente_apellidos TEXT NOT NULL,
  cliente_telefono TEXT,
  cliente_email TEXT,
  cliente_user_id UUID REFERENCES auth.users(id),
  monto_solicitado NUMERIC NOT NULL,
  plazo_meses INT DEFAULT 12,
  cuota_estimada NUMERIC,
  recomendacion TEXT,
  observaciones TEXT,
  asesor_campo_id INT REFERENCES public.asesores_negocio(id),
  asesor_campo_nombre TEXT,
  agencia_origen TEXT,
  estado TEXT DEFAULT 'pendiente',
  monto_aprobado NUMERIC,
  motivo_rechazo TEXT,
  fecha_solicitud TIMESTAMPTZ DEFAULT now(),
  fecha_resolucion TIMESTAMPTZ
);

-- 2. Tabla de Notificaciones para la App Cliente
CREATE TABLE IF NOT EXISTS public.notificaciones_cliente (
  id SERIAL PRIMARY KEY,
  user_id UUID REFERENCES auth.users(id),
  tipo TEXT,
  titulo TEXT,
  mensaje TEXT,
  monto NUMERIC,
  leido BOOLEAN DEFAULT false,
  created_at TIMESTAMPTZ DEFAULT now()
);

-- 3. RLS para solicitudes_credito
ALTER TABLE public.solicitudes_credito ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Asesores ven solicitudes" ON public.solicitudes_credito;
CREATE POLICY "Asesores ven solicitudes"
  ON public.solicitudes_credito FOR SELECT TO authenticated
  USING (true); 

DROP POLICY IF EXISTS "Asesores insertan solicitudes" ON public.solicitudes_credito;
CREATE POLICY "Asesores insertan solicitudes"
  ON public.solicitudes_credito FOR INSERT TO authenticated
  WITH CHECK (true);

DROP POLICY IF EXISTS "Asesores actualizan solicitudes" ON public.solicitudes_credito;
CREATE POLICY "Asesores actualizan solicitudes"
  ON public.solicitudes_credito FOR UPDATE TO authenticated
  USING (true);

-- 4. RLS para notificaciones_cliente
ALTER TABLE public.notificaciones_cliente ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Clientes ven sus notificaciones" ON public.notificaciones_cliente;
CREATE POLICY "Clientes ven sus notificaciones"
  ON public.notificaciones_cliente FOR SELECT TO authenticated
  USING (user_id = auth.uid());

DROP POLICY IF EXISTS "Clientes actualizan sus notificaciones" ON public.notificaciones_cliente;
CREATE POLICY "Clientes actualizan sus notificaciones"
  ON public.notificaciones_cliente FOR UPDATE TO authenticated
  USING (user_id = auth.uid());

-- 5. Función RPC para Aprobar Solicitud
CREATE OR REPLACE FUNCTION aprobar_solicitud(p_id INT, p_monto NUMERIC)
RETURNS void
LANGUAGE plpgsql
SECURITY DEFINER
AS $$
DECLARE
  v_user_id UUID;
BEGIN
  -- Actualizar solicitud
  UPDATE public.solicitudes_credito
  SET estado = 'aprobado', monto_aprobado = p_monto, fecha_resolucion = now()
  WHERE id = p_id
  RETURNING cliente_user_id INTO v_user_id;

  -- Si hay user_id (cliente vinculado), crear préstamo y notificación
  IF v_user_id IS NOT NULL THEN
    -- Insertar préstamo (simplificado para demo)
    INSERT INTO public.prestamos (user_id, tipo, numero_enmascarado, capital_total, capital_pendiente, cuotas_total, cuota_numero, capital_cuota, intereses_cuota, seguros_cuota, fecha_limite)
    VALUES (v_user_id, 'Crédito Personal', 'PRE-****-' || to_char(now(), 'YYYY'), p_monto, p_monto, 12, 1, p_monto/12, 10, 5, CURRENT_DATE + interval '1 month');

    -- Insertar notificación
    INSERT INTO public.notificaciones_cliente (user_id, tipo, titulo, mensaje, monto)
    VALUES (v_user_id, 'credito_aprobado', '¡Crédito aprobado!', 'Tu crédito ha sido aprobado exitosamente.', p_monto);
  END IF;
END;
$$;

-- 6. Función RPC para Rechazar Solicitud
CREATE OR REPLACE FUNCTION rechazar_solicitud(p_id INT, p_motivo TEXT)
RETURNS void
LANGUAGE plpgsql
SECURITY DEFINER
AS $$
BEGIN
  UPDATE public.solicitudes_credito
  SET estado = 'rechazado', motivo_rechazo = p_motivo, fecha_resolucion = now()
  WHERE id = p_id;
END;
$$;

-- 7. Permisos
GRANT SELECT, INSERT, UPDATE ON public.solicitudes_credito TO authenticated;
GRANT SELECT, UPDATE ON public.notificaciones_cliente TO authenticated;
