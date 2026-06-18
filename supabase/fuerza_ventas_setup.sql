-- Modulo App Fuerza de Ventas.
-- Ejecutar despues de scoring_preaprobados.sql y seed_agencias_asesores.sql.
-- Cada asesor debe existir tambien en auth.users; vincular su UUID en auth_user_id.

ALTER TABLE public.asesores_negocio
  ADD COLUMN IF NOT EXISTS auth_user_id UUID UNIQUE REFERENCES auth.users(id);

ALTER TABLE public.creditos_preaprobados
  ADD COLUMN IF NOT EXISTS asesor_id INT REFERENCES public.asesores_negocio(id);

ALTER TABLE public.fichas_campo
  ADD COLUMN IF NOT EXISTS asesor_id INT REFERENCES public.asesores_negocio(id);

-- Recupera asignaciones del seed historico, cuya unica relacion previa era el nombre.
UPDATE public.fichas_campo fc
SET asesor_id = an.id
FROM public.asesores_negocio an
JOIN public.agencias ag ON ag.id = an.id_agencia
WHERE fc.asesor_id IS NULL
  AND fc.asesor_nombre = an.nombres || ' ' || an.apellidos
  AND fc.agencia = ag.nombre;

UPDATE public.creditos_preaprobados cp
SET asesor_id = fc.asesor_id
FROM public.fichas_campo fc
WHERE cp.ficha_id = fc.id
  AND cp.asesor_id IS NULL;

ALTER TABLE public.asesores_negocio ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Asesor consulta su perfil laboral" ON public.asesores_negocio;
CREATE POLICY "Asesor consulta su perfil laboral"
  ON public.asesores_negocio FOR SELECT TO authenticated
  USING (auth_user_id = auth.uid());

DROP POLICY IF EXISTS "Asesor consulta su cartera" ON public.creditos_preaprobados;
CREATE POLICY "Asesor consulta su cartera"
  ON public.creditos_preaprobados FOR SELECT TO authenticated
  USING (
    EXISTS (
      SELECT 1 FROM public.asesores_negocio an
      WHERE an.id = creditos_preaprobados.asesor_id
        AND an.auth_user_id = auth.uid()
    )
  );

DROP POLICY IF EXISTS "Asesor actualiza estado de su cartera" ON public.creditos_preaprobados;
CREATE POLICY "Asesor actualiza estado de su cartera"
  ON public.creditos_preaprobados FOR UPDATE TO authenticated
  USING (
    EXISTS (
      SELECT 1 FROM public.asesores_negocio an
      WHERE an.id = creditos_preaprobados.asesor_id
        AND an.auth_user_id = auth.uid()
    )
  )
  WITH CHECK (
    EXISTS (
      SELECT 1 FROM public.asesores_negocio an
      WHERE an.id = creditos_preaprobados.asesor_id
        AND an.auth_user_id = auth.uid()
    )
  );

DROP POLICY IF EXISTS "Asesor consulta perfiles asignados" ON public.perfiles_clientes;
CREATE POLICY "Asesor consulta perfiles asignados"
  ON public.perfiles_clientes FOR SELECT TO authenticated
  USING (
    EXISTS (
      SELECT 1
      FROM public.creditos_preaprobados cp
      JOIN public.asesores_negocio an ON an.id = cp.asesor_id
      WHERE cp.user_id = perfiles_clientes.user_id
        AND an.auth_user_id = auth.uid()
    )
  );

DROP POLICY IF EXISTS "Asesor consulta scores asignados" ON public.scores_transaccionales;
CREATE POLICY "Asesor consulta scores asignados"
  ON public.scores_transaccionales FOR SELECT TO authenticated
  USING (
    EXISTS (
      SELECT 1
      FROM public.creditos_preaprobados cp
      JOIN public.asesores_negocio an ON an.id = cp.asesor_id
      WHERE cp.score_id = scores_transaccionales.id
        AND an.auth_user_id = auth.uid()
    )
  );

DROP POLICY IF EXISTS "Asesor registra ficha asignada" ON public.fichas_campo;
CREATE POLICY "Asesor registra ficha asignada"
  ON public.fichas_campo FOR INSERT TO authenticated
  WITH CHECK (
    EXISTS (
      SELECT 1
      FROM public.creditos_preaprobados cp
      JOIN public.asesores_negocio an ON an.id = cp.asesor_id
      WHERE cp.user_id = fichas_campo.user_id
        AND cp.asesor_id = fichas_campo.asesor_id
        AND an.auth_user_id = auth.uid()
    )
  );

DROP POLICY IF EXISTS "Asesor consulta sus fichas" ON public.fichas_campo;
CREATE POLICY "Asesor consulta sus fichas"
  ON public.fichas_campo FOR SELECT TO authenticated
  USING (
    EXISTS (
      SELECT 1 FROM public.asesores_negocio an
      WHERE an.id = fichas_campo.asesor_id
        AND an.auth_user_id = auth.uid()
    )
  );

CREATE OR REPLACE VIEW public.vw_asesor_sesion
WITH (security_invoker = true) AS
SELECT an.id, an.nombres, an.apellidos, an.nivel, an.zona_asignada, ag.nombre AS agencia
FROM public.asesores_negocio an
JOIN public.agencias ag ON ag.id = an.id_agencia
WHERE an.auth_user_id = auth.uid()
  AND an.activo = TRUE;

CREATE OR REPLACE VIEW public.vw_cartera_asesor
WITH (security_invoker = true) AS
SELECT cp.id, cp.user_id, cp.score_id, cp.segmento, cp.score_transaccional,
       cp.monto_hipotesis, st.ingreso_promedio_ref, cp.estado, cp.fecha_preaprobacion,
       pc.nombres, pc.apellidos, pc.telefono, pc.distrito, pc.tipo_negocio,
       pc.direccion_negocio, pc.lat_negocio, pc.lng_negocio
FROM public.creditos_preaprobados cp
JOIN public.asesores_negocio an ON an.id = cp.asesor_id
JOIN public.perfiles_clientes pc ON pc.user_id = cp.user_id
LEFT JOIN public.scores_transaccionales st ON st.id = cp.score_id
WHERE an.auth_user_id = auth.uid();

CREATE OR REPLACE VIEW public.vw_historial_asesor
WITH (security_invoker = true) AS
SELECT fc.id, fc.fecha_visita, pc.nombres || ' ' || pc.apellidos AS nombre_cliente,
       fc.segmento_resultante, fc.score_final, fc.recomendacion_asesor, fc.estado_ficha
FROM public.fichas_campo fc
JOIN public.asesores_negocio an ON an.id = fc.asesor_id
JOIN public.perfiles_clientes pc ON pc.user_id = fc.user_id
WHERE an.auth_user_id = auth.uid();

GRANT SELECT ON public.vw_asesor_sesion, public.vw_cartera_asesor, public.vw_historial_asesor TO authenticated;
GRANT SELECT, UPDATE ON public.creditos_preaprobados TO authenticated;
GRANT SELECT ON public.perfiles_clientes, public.scores_transaccionales, public.asesores_negocio TO authenticated;
GRANT SELECT, INSERT ON public.fichas_campo TO authenticated;

-- Ejemplo de vinculacion despues de crear al asesor en Authentication:
-- UPDATE public.asesores_negocio
-- SET auth_user_id = 'uuid-del-usuario-auth'
-- WHERE email = 'ana.apellido1@asesores.pe';

-- La carga nocturna debe insertar candidatos pendientes incluyendo la asignacion:
-- INSERT INTO public.creditos_preaprobados (..., asesor_id, estado)
-- VALUES (..., id_del_asesor, 'preaprobado');
