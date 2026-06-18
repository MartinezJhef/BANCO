-- Script para insertar un Analista / Asesor de prueba para el Portal Web
-- Login en la app o portal:
--   Email: analista@bancoandino.com
--   Password: 12345678

CREATE EXTENSION IF NOT EXISTS pgcrypto WITH SCHEMA extensions;

DO $$
DECLARE
  v_email TEXT := 'analista@bancoandino.com';
  v_password TEXT := '12345678';
  v_user_id UUID;
  v_agencia_id INT;
BEGIN
  -- 1. Crear o actualizar el usuario en auth.users
  SELECT id INTO v_user_id FROM auth.users WHERE lower(email) = lower(v_email) LIMIT 1;
  
  IF v_user_id IS NULL THEN
    v_user_id := extensions.gen_random_uuid();
    INSERT INTO auth.users (
      id, instance_id, aud, role, email, encrypted_password, email_confirmed_at, 
      created_at, updated_at, raw_app_meta_data, raw_user_meta_data, is_super_admin
    )
    VALUES (
      v_user_id, '00000000-0000-0000-0000-000000000000', 'authenticated', 'authenticated', 
      lower(v_email), extensions.crypt(v_password, extensions.gen_salt('bf')), now(), 
      now(), now(), '{"provider":"email","providers":["email"]}'::jsonb, '{}'::jsonb, false
    );
    
    INSERT INTO auth.identities (
      id, user_id, identity_data, provider, provider_id, last_sign_in_at, created_at, updated_at
    )
    VALUES (
      extensions.gen_random_uuid(), v_user_id, 
      jsonb_build_object('sub', v_user_id::text, 'email', lower(v_email), 'email_verified', true), 
      'email', lower(v_email), now(), now(), now()
    );
  ELSE
    UPDATE auth.users 
    SET encrypted_password = extensions.crypt(v_password, extensions.gen_salt('bf')), 
        email_confirmed_at = COALESCE(email_confirmed_at, now()), 
        updated_at = now() 
    WHERE id = v_user_id;
  END IF;

  -- 2. Asegurar que exista al menos una agencia (id=1)
  SELECT id INTO v_agencia_id FROM public.agencias LIMIT 1;
  
  IF v_agencia_id IS NULL THEN
    INSERT INTO public.agencias (id, nombre) VALUES (1, 'Agencia Principal') 
    ON CONFLICT DO NOTHING;
    v_agencia_id := 1;
  END IF;

  -- 3. Insertar el asesor/analista vinculado al auth_user_id
  -- Usamos ON CONFLICT por si la tabla tiene restricción UNIQUE en auth_user_id
  INSERT INTO public.asesores_negocio (nombres, apellidos, nivel, zona_asignada, id_agencia, activo, auth_user_id)
  VALUES ('Analista', 'Portal', 'Senior', 'Zona Central', v_agencia_id, true, v_user_id)
  ON CONFLICT (auth_user_id) 
  DO UPDATE SET nombres = 'Analista', apellidos = 'Portal';

END $$;
