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
JOIN public.asesores_negocio an ON an.id = sc.asesor_campo_id
WHERE an.auth_user_id = auth.uid() AND sc.estado IN ('pendiente', 'en_evaluacion');

-- Restaurar los permisos de la vista que se eliminaron al hacer DROP
GRANT SELECT ON public.vw_cartera_asesor TO authenticated;
