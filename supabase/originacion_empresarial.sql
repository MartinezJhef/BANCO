-- Extensiones y tablas auxiliares para Originacion Empresarial

ALTER TABLE public.solicitudes_credito
  ADD COLUMN IF NOT EXISTS tipo_garantia TEXT DEFAULT 'sin garantia',
  ADD COLUMN IF NOT EXISTS destino TEXT,
  ADD COLUMN IF NOT EXISTS con_seguro BOOLEAN DEFAULT false,
  ADD COLUMN IF NOT EXISTS ingresos_declarados NUMERIC DEFAULT 0,
  ADD COLUMN IF NOT EXISTS gastos_declarados NUMERIC DEFAULT 0,
  ADD COLUMN IF NOT EXISTS lat_visita NUMERIC,
  ADD COLUMN IF NOT EXISTS lng_visita NUMERIC,
  ADD COLUMN IF NOT EXISTS visita_observacion TEXT,
  ADD COLUMN IF NOT EXISTS pre_eval_resultado TEXT,
  ADD COLUMN IF NOT EXISTS pre_eval_score INT,
  ADD COLUMN IF NOT EXISTS buro_calificacion TEXT,
  ADD COLUMN IF NOT EXISTS buro_entidades INT,
  ADD COLUMN IF NOT EXISTS buro_deuda NUMERIC,
  ADD COLUMN IF NOT EXISTS buro_mora_dias INT;

-- Simulador de Buro Determinista
CREATE OR REPLACE FUNCTION simular_buro(p_dni TEXT)
RETURNS JSON AS $$
DECLARE
  v_ultimo_digito INT;
  v_calificacion TEXT := 'NORMAL';
  v_entidades INT := 1;
  v_deuda NUMERIC := 5000;
  v_mora INT := 0;
  v_inhabilitado BOOLEAN := false;
BEGIN
  v_ultimo_digito := CAST(SUBSTRING(p_dni FROM LENGTH(p_dni) FOR 1) AS INT);
  
  -- Casos especificos de la documentacion
  IF p_dni = '43337037' THEN -- Caso 28
    v_calificacion := 'PERDIDA'; v_entidades := 4; v_deuda := 40000; v_mora := 210; v_inhabilitado := true;
  ELSIF p_dni = '41884084' OR p_dni = '43334034' THEN -- Caso 29 y 30
    v_calificacion := 'DUDOSO'; v_entidades := 3; v_deuda := 25000; v_mora := 95;
  ELSIF p_dni = '40550055' THEN -- Caso 14
    v_calificacion := 'DEFICIENTE'; v_entidades := 2; v_deuda := 16000; v_mora := 45;
  ELSIF p_dni = '43880088' THEN -- Caso 16
    v_calificacion := 'CPP'; v_entidades := 1; v_deuda := 9000; v_mora := 20;
  ELSIF p_dni = '41552052' OR p_dni = '41888088' OR p_dni = '42220022' THEN -- Casos 25, 26, 27
    v_calificacion := 'CPP'; v_entidades := 2; v_deuda := 18000; v_mora := 15;
  ELSIF p_dni = '43336033' OR p_dni = '43339033' THEN -- Casos 13, 19
    v_calificacion := 'NORMAL'; v_entidades := 0; v_deuda := 0; v_mora := 0;
  ELSE
    -- Default NORMAL para el resto
    v_calificacion := 'NORMAL'; 
    v_entidades := CASE WHEN v_ultimo_digito % 2 = 0 THEN 1 ELSE 2 END;
    v_deuda := CASE WHEN v_ultimo_digito % 2 = 0 THEN 6000 ELSE 12000 END;
    v_mora := 0;
  END IF;

  RETURN json_build_object(
    'calificacion', v_calificacion,
    'entidades', v_entidades,
    'deuda', v_deuda,
    'dias_mora', v_mora,
    'inhabilitado', v_inhabilitado
  );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Funcion de pre-evaluacion
CREATE OR REPLACE FUNCTION evaluar_solicitud_campo(p_solicitud_id INT)
RETURNS JSON AS $$
DECLARE
  v_solicitud RECORD;
  v_buro JSON;
  v_score INT := 85;
  v_resultado TEXT := 'APTO';
  v_capacidad NUMERIC;
BEGIN
  SELECT * INTO v_solicitud FROM public.solicitudes_credito WHERE id = p_solicitud_id;
  
  v_buro := simular_buro(v_solicitud.cliente_dni);
  
  -- Logica Pre-evaluacion Capacidad de Pago
  v_capacidad := v_solicitud.ingresos_declarados - v_solicitud.gastos_declarados;
  IF v_solicitud.monto_solicitado > (v_capacidad * 10) THEN
    v_score := 60;
    v_resultado := 'REVISAR';
  END IF;
  
  -- Si inhabilitado
  IF CAST(v_buro->>'inhabilitado' AS BOOLEAN) = true THEN
    v_score := 0;
    v_resultado := 'NO_PROCEDE';
  END IF;

  UPDATE public.solicitudes_credito SET
    pre_eval_resultado = v_resultado,
    pre_eval_score = v_score,
    buro_calificacion = v_buro->>'calificacion',
    buro_entidades = CAST(v_buro->>'entidades' AS INT),
    buro_deuda = CAST(v_buro->>'deuda' AS NUMERIC),
    buro_mora_dias = CAST(v_buro->>'dias_mora' AS INT),
    estado = 'en_evaluacion'
  WHERE id = p_solicitud_id;

  RETURN json_build_object('score', v_score, 'resultado', v_resultado, 'buro', v_buro);
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Reemplazar aprobar_solicitud para cronograma Frances
CREATE OR REPLACE FUNCTION public.aprobar_solicitud_empresarial(
    p_solicitud_id INT,
    p_monto_aprobado DECIMAL
) RETURNS void AS $$
DECLARE
    v_sol RECORD;
    v_cliente_user_id UUID;
    v_tea NUMERIC;
    v_tem NUMERIC;
    v_factor NUMERIC;
    v_cuota NUMERIC;
    v_capital NUMERIC;
    v_interes NUMERIC;
BEGIN
    SELECT * INTO v_sol FROM public.solicitudes_credito WHERE id = p_solicitud_id;
    
    -- Definir TEA segun seguro
    IF v_sol.con_seguro = true THEN
        v_tea := 0.4092;
    ELSE
        v_tea := 0.4392;
    END IF;

    -- Actualizar estado de solicitud
    UPDATE public.solicitudes_credito
    SET estado = 'aprobado',
        monto_aprobado = p_monto_aprobado,
        fecha_resolucion = timezone('utc'::text, now()),
        analista_id = auth.uid()
    WHERE id = p_solicitud_id;

    SELECT id INTO v_cliente_user_id FROM auth.users WHERE email = v_sol.cliente_email;

    IF v_cliente_user_id IS NOT NULL THEN
        -- Calculo Cuota
        v_tem := POWER(1 + v_tea, 1.0 / 12) - 1;
        v_factor := v_tem * POWER(1 + v_tem, v_sol.plazo_meses) / (POWER(1 + v_tem, v_sol.plazo_meses) - 1);
        v_cuota := ROUND(p_monto_aprobado * v_factor, 2);
        
        -- Interes primera cuota
        v_interes := ROUND(p_monto_aprobado * v_tem, 2);
        v_capital := v_cuota - v_interes;

        -- Guardar prestamo
        INSERT INTO public.prestamos (
            id, user_id, tipo, numero_enmascarado,
            capital_total, capital_pendiente, cuotas_total, cuota_numero,
            fecha_limite, capital_cuota, intereses_cuota, seguros_cuota
        ) VALUES (
            extensions.gen_random_uuid(), v_cliente_user_id, 'Crédito Empresarial',
            'EMP-****-' || to_char(now(), 'YYYY'),
            p_monto_aprobado, p_monto_aprobado, v_sol.plazo_meses, 1,
            CURRENT_DATE + interval '1 month', v_capital, v_interes, 0
        );

        INSERT INTO public.notificaciones_cliente (
            user_id, solicitud_id, tipo, titulo, mensaje, monto
        ) VALUES (
            v_cliente_user_id, p_solicitud_id, 'credito_aprobado',
            'Crédito Empresarial Aprobado', 'Tu solicitud de crédito empresarial ha sido aprobada.', p_monto_aprobado
        );
    END IF;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;
