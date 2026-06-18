-- 1. ACTUALIZAR LA VISTA vw_cartera_asesor
-- Esto permite que las solicitudes recién creadas ("enviado") sean visibles para cualquier asesor activo.
DROP VIEW IF EXISTS public.vw_cartera_asesor;

CREATE VIEW public.vw_cartera_asesor
WITH (security_invoker = true) AS
SELECT cp.id::text, cp.user_id, cp.score_id, cp.segmento, cp.score_transaccional,
       cp.monto_hipotesis, st.ingreso_promedio_ref, cp.estado, cp.fecha_preaprobacion,
       pc.nombres, pc.apellidos, pc.telefono, pc.distrito, pc.tipo_negocio,
       pc.direccion_negocio, pc.lat_negocio, pc.lng_negocio
FROM public.creditos_preaprobados cp
JOIN public.asesores_negocio an ON an.id = cp.asesor_id
JOIN public.perfiles_clientes pc ON pc.user_id = cp.user_id
LEFT JOIN public.scores_transaccionales st ON st.id = cp.score_id
WHERE an.auth_user_id = auth.uid()

UNION ALL

SELECT 'SOL_' || sc.id::text as id, null::uuid as user_id, null::uuid as score_id, 'EMPRESARIAL' as segmento, 0 as score_transaccional,
       sc.monto_solicitado as monto_hipotesis, COALESCE(sc.ingresos_declarados, 0) as ingreso_promedio_ref, sc.estado, sc.fecha_solicitud as fecha_preaprobacion,
       sc.cliente_nombres as nombres, sc.cliente_apellidos as apellidos, sc.cliente_telefono as telefono, 'N/A' as distrito, sc.destino as tipo_negocio,
       'N/A' as direccion_negocio, 0 as lat_negocio, 0 as lng_negocio
FROM public.solicitudes_credito sc
CROSS JOIN public.asesores_negocio an_me
WHERE an_me.auth_user_id = auth.uid() 
  AND (sc.asesor_campo_id = an_me.id OR (sc.estado = 'enviado' AND sc.asesor_campo_id IS NULL));

GRANT SELECT ON public.vw_cartera_asesor TO authenticated;


-- 2. ACTUALIZAR LA FUNCIÓN DE APROBACIÓN PARA CREAR LA CUENTA Y ABONAR EL DESEMBOLSO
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
    v_cuenta_id UUID;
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

        -- *** CREACIÓN DE CUENTA Y ABONO DEL DESEMBOLSO ***
        v_cuenta_id := extensions.gen_random_uuid();
        
        INSERT INTO public.cuentas (
            id, user_id, tipo, numero_cuenta, saldo
        ) VALUES (
            v_cuenta_id, v_cliente_user_id, 'Cuenta Débito',
            '191-' || CAST(floor(random() * 90000000 + 10000000) AS TEXT),
            p_monto_aprobado
        );

        INSERT INTO public.transacciones (
            id, cuenta_id, tipo, descripcion, monto, fecha
        ) VALUES (
            extensions.gen_random_uuid(), v_cuenta_id, 'Abono', 'Desembolso Préstamo Empresarial', p_monto_aprobado, now()
        );

        -- Notificación
        INSERT INTO public.notificaciones_cliente (
            user_id, solicitud_id, tipo, titulo, mensaje, monto
        ) VALUES (
            v_cliente_user_id, p_solicitud_id, 'credito_aprobado',
            'Crédito Empresarial Aprobado', 'Tu solicitud ha sido aprobada y el desembolso ya se encuentra en tu nueva cuenta débito.', p_monto_aprobado
        );
    END IF;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;
