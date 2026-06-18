-- Usuario demo para App Clientes.
-- Ejecutar en Supabase SQL Editor despues de tener creadas las tablas publicas.
-- Login en la app:
--   Numero de tarjeta: 4557880012345678
--   Numero de documento: 12345678
--
-- Nota: la app usa el numero de documento como password de Supabase Auth.

CREATE EXTENSION IF NOT EXISTS pgcrypto WITH SCHEMA extensions;

CREATE TABLE IF NOT EXISTS public.cuentas (
  id UUID PRIMARY KEY,
  user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  tipo TEXT NOT NULL,
  numero_cuenta TEXT NOT NULL,
  saldo NUMERIC NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS public.transacciones (
  id UUID PRIMARY KEY,
  cuenta_id UUID NOT NULL REFERENCES public.cuentas(id) ON DELETE CASCADE,
  tipo TEXT NOT NULL,
  descripcion TEXT NOT NULL,
  monto NUMERIC NOT NULL DEFAULT 0,
  fecha TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.cuentas_ahorro (
  id UUID PRIMARY KEY,
  user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  saldo NUMERIC NOT NULL DEFAULT 0,
  meta_ahorro NUMERIC NOT NULL DEFAULT 0,
  tasa_interes NUMERIC NOT NULL DEFAULT 0,
  fecha_apertura DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE IF NOT EXISTS public.tarjetas (
  id UUID PRIMARY KEY,
  user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  tipo TEXT NOT NULL,
  numero_enmascarado TEXT NOT NULL,
  estado TEXT NOT NULL DEFAULT 'activa',
  saldo_disponible NUMERIC NOT NULL DEFAULT 0,
  cuenta_asociada TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS public.prestamos (
  id UUID PRIMARY KEY,
  user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  tipo TEXT NOT NULL,
  numero_enmascarado TEXT NOT NULL,
  capital_total NUMERIC NOT NULL DEFAULT 0,
  capital_pendiente NUMERIC NOT NULL DEFAULT 0,
  cuota_numero INT NOT NULL DEFAULT 0,
  cuotas_total INT NOT NULL DEFAULT 0,
  fecha_limite DATE NOT NULL DEFAULT CURRENT_DATE,
  capital_cuota NUMERIC NOT NULL DEFAULT 0,
  intereses_cuota NUMERIC NOT NULL DEFAULT 0,
  seguros_cuota NUMERIC NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS public.pagos (
  id UUID PRIMARY KEY,
  user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  servicio TEXT NOT NULL,
  numero_contrato TEXT NOT NULL,
  monto NUMERIC NOT NULL DEFAULT 0,
  estado TEXT NOT NULL DEFAULT 'pendiente',
  fecha DATE NOT NULL DEFAULT CURRENT_DATE
);

ALTER TABLE public.cuentas ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.transacciones ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.cuentas_ahorro ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.tarjetas ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.prestamos ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.pagos ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Cliente consulta sus cuentas" ON public.cuentas;
CREATE POLICY "Cliente consulta sus cuentas"
  ON public.cuentas FOR SELECT TO authenticated
  USING (user_id = auth.uid());

DROP POLICY IF EXISTS "Cliente consulta sus transacciones" ON public.transacciones;
CREATE POLICY "Cliente consulta sus transacciones"
  ON public.transacciones FOR SELECT TO authenticated
  USING (
    EXISTS (
      SELECT 1
      FROM public.cuentas c
      WHERE c.id = transacciones.cuenta_id
        AND c.user_id = auth.uid()
    )
  );

DROP POLICY IF EXISTS "Cliente consulta su ahorro" ON public.cuentas_ahorro;
CREATE POLICY "Cliente consulta su ahorro"
  ON public.cuentas_ahorro FOR SELECT TO authenticated
  USING (user_id = auth.uid());

DROP POLICY IF EXISTS "Cliente consulta sus tarjetas" ON public.tarjetas;
CREATE POLICY "Cliente consulta sus tarjetas"
  ON public.tarjetas FOR SELECT TO authenticated
  USING (user_id = auth.uid());

DROP POLICY IF EXISTS "Cliente consulta sus prestamos" ON public.prestamos;
CREATE POLICY "Cliente consulta sus prestamos"
  ON public.prestamos FOR SELECT TO authenticated
  USING (user_id = auth.uid());

DROP POLICY IF EXISTS "Cliente consulta sus pagos" ON public.pagos;
CREATE POLICY "Cliente consulta sus pagos"
  ON public.pagos FOR SELECT TO authenticated
  USING (user_id = auth.uid());

GRANT SELECT ON public.cuentas, public.transacciones, public.cuentas_ahorro,
  public.tarjetas, public.prestamos, public.pagos TO authenticated;

DO $$
DECLARE
  v_email TEXT := 'jhef@bcp.com';
  v_password TEXT := '12345678';
  v_user_id UUID;
  v_cuenta_corriente UUID := '11111111-1111-1111-1111-111111111111';
  v_cuenta_ahorro UUID := '22222222-2222-2222-2222-222222222222';
  v_tarjeta UUID := '33333333-3333-3333-3333-333333333333';
  v_prestamo UUID := '44444444-4444-4444-4444-444444444444';
  v_servicios_permitidos TEXT[];
  v_servicio_1 TEXT;
  v_servicio_2 TEXT;
BEGIN
  SELECT id
  INTO v_user_id
  FROM auth.users
  WHERE lower(email) = lower(v_email)
  LIMIT 1;

  IF v_user_id IS NULL THEN
    v_user_id := extensions.gen_random_uuid();

    INSERT INTO auth.users (
      id,
      instance_id,
      aud,
      role,
      email,
      encrypted_password,
      email_confirmed_at,
      created_at,
      updated_at,
      raw_app_meta_data,
      raw_user_meta_data,
      is_super_admin
    )
    VALUES (
      v_user_id,
      '00000000-0000-0000-0000-000000000000',
      'authenticated',
      'authenticated',
      lower(v_email),
      extensions.crypt(v_password, extensions.gen_salt('bf')),
      now(),
      now(),
      now(),
      '{"provider":"email","providers":["email"]}'::jsonb,
      '{}'::jsonb,
      false
    );
  ELSE
    UPDATE auth.users
    SET encrypted_password = extensions.crypt(v_password, extensions.gen_salt('bf')),
        email_confirmed_at = COALESCE(email_confirmed_at, now()),
        updated_at = now()
    WHERE id = v_user_id;
  END IF;

  INSERT INTO auth.identities (
    id,
    user_id,
    identity_data,
    provider,
    provider_id,
    last_sign_in_at,
    created_at,
    updated_at
  )
  VALUES (
    extensions.gen_random_uuid(),
    v_user_id,
    jsonb_build_object('sub', v_user_id::text, 'email', lower(v_email), 'email_verified', true),
    'email',
    lower(v_email),
    now(),
    now(),
    now()
  )
  ON CONFLICT (provider_id, provider)
  DO UPDATE SET
    user_id = EXCLUDED.user_id,
    identity_data = EXCLUDED.identity_data,
    updated_at = now();

  DELETE FROM public.transacciones
  WHERE cuenta_id IN (v_cuenta_corriente, v_cuenta_ahorro);

  DELETE FROM public.pagos
  WHERE user_id = v_user_id;

  DELETE FROM public.prestamos
  WHERE user_id = v_user_id;

  DELETE FROM public.tarjetas
  WHERE user_id = v_user_id;

  DELETE FROM public.cuentas_ahorro
  WHERE user_id = v_user_id;

  INSERT INTO public.cuentas (id, user_id, tipo, numero_cuenta, saldo)
  VALUES
    (v_cuenta_corriente, v_user_id, 'ahorro', '001-4557880012345678', 3250.80),
    (v_cuenta_ahorro, v_user_id, 'corriente', '001-000123456789', 1280.40)
  ON CONFLICT (id)
  DO UPDATE SET
    user_id = EXCLUDED.user_id,
    tipo = EXCLUDED.tipo,
    numero_cuenta = EXCLUDED.numero_cuenta,
    saldo = EXCLUDED.saldo;

  INSERT INTO public.cuentas_ahorro (id, user_id, saldo, meta_ahorro, tasa_interes, fecha_apertura)
  VALUES (
    extensions.gen_random_uuid(),
    v_user_id,
    3250.80,
    8000.00,
    3.50,
    CURRENT_DATE - INTERVAL '8 months'
  );

  INSERT INTO public.tarjetas (
    id,
    user_id,
    tipo,
    numero_enmascarado,
    estado,
    saldo_disponible,
    cuenta_asociada
  )
  VALUES (
    v_tarjeta,
    v_user_id,
    'debito',
    '4557-8800-1234-5678',
    'activa',
    3250.80,
    '001-4557880012345678'
  );

  INSERT INTO public.transacciones (id, user_id, cuenta_id, tipo, descripcion, monto, fecha)
  VALUES
    (extensions.gen_random_uuid(), v_user_id, v_cuenta_corriente, 'credito', 'Deposito sueldo', 1800.00, now() - INTERVAL '2 days'),
    (extensions.gen_random_uuid(), v_user_id, v_cuenta_corriente, 'debito', 'Pago servicio de luz', 95.70, now() - INTERVAL '3 days'),
    (extensions.gen_random_uuid(), v_user_id, v_cuenta_corriente, 'debito', 'Compra con tarjeta', 48.50, now() - INTERVAL '4 days'),
    (extensions.gen_random_uuid(), v_user_id, v_cuenta_corriente, 'credito', 'Transferencia recibida', 420.00, now() - INTERVAL '6 days'),
    (extensions.gen_random_uuid(), v_user_id, v_cuenta_corriente, 'debito', 'Retiro cajero', 200.00, now() - INTERVAL '8 days');

  INSERT INTO public.prestamos (
    id,
    user_id,
    tipo,
    numero_enmascarado,
    capital_total,
    capital_pendiente,
    cuota_numero,
    cuotas_total,
    fecha_limite,
    capital_cuota,
    intereses_cuota,
    seguros_cuota
  )
  VALUES (
    v_prestamo,
    v_user_id,
    'credito personal',
    'PRE-****-2026',
    5000.00,
    3200.00,
    4,
    12,
    CURRENT_DATE + INTERVAL '18 days',
    350.00,
    82.00,
    15.00
  );

  SELECT array_agg(match[1])
  INTO v_servicios_permitidos
  FROM pg_constraint c
  CROSS JOIN LATERAL regexp_matches(pg_get_constraintdef(c.oid), '''([^'']+)''', 'g') AS match
  WHERE c.conrelid = 'public.pagos'::regclass
    AND c.conname = 'pagos_servicio_check';

  v_servicio_1 := COALESCE(v_servicios_permitidos[1], 'Luz');
  v_servicio_2 := COALESCE(v_servicios_permitidos[2], v_servicio_1);

  INSERT INTO public.pagos (id, user_id, servicio, numero_contrato, monto, estado, fecha)
  VALUES
    (extensions.gen_random_uuid(), v_user_id, v_servicio_1, 'LDS-778899', 95.70, 'pendiente', CURRENT_DATE + INTERVAL '5 days'),
    (extensions.gen_random_uuid(), v_user_id, v_servicio_2, 'MOV-112233', 69.90, 'pendiente', CURRENT_DATE + INTERVAL '9 days');
END $$;
