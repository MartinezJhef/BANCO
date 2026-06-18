-- Script de configuracion final de Analista
UPDATE auth.users SET email_confirmed_at = now() WHERE email = 'analista3@bancoandino.com';

INSERT INTO public.asesores_negocio (
  codigo, nombres, apellidos, nivel, zona_asignada, id_agencia, activo, auth_user_id, 
  cartera_clientes_promedio, meta_creditos_mes, meta_monto_mes
)
VALUES (
  'ANALISTA03', 'Analista', 'Portal', 'operador', 'Zona Central', 
  (SELECT id FROM public.agencias LIMIT 1), true, '13147e24-70f0-4ed0-8470-1f6e5d844e78', 0, 0, 0
)
ON CONFLICT (auth_user_id) 
DO UPDATE SET codigo = 'ANALISTA03', activo = true;
