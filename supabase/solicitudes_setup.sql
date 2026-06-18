-- 1. Tabla de Solicitudes de Crédito
CREATE TABLE IF NOT EXISTS public.solicitudes_credito (
    id SERIAL PRIMARY KEY,
    cliente_dni VARCHAR(20) NOT NULL,
    cliente_nombres VARCHAR(100) NOT NULL,
    cliente_apellidos VARCHAR(100) NOT NULL,
    cliente_telefono VARCHAR(20),
    cliente_email VARCHAR(100) NOT NULL,
    monto_solicitado DECIMAL(12,2) NOT NULL,
    plazo_meses INTEGER NOT NULL,
    recomendacion TEXT,
    observaciones TEXT,
    asesor_campo_id INTEGER NOT NULL REFERENCES public.asesores_negocio(id),
    asesor_campo_nombre VARCHAR(150),
    agencia_origen VARCHAR(100),
    estado VARCHAR(20) DEFAULT 'pendiente' CHECK (estado IN ('pendiente', 'aprobado', 'rechazado')),
    fecha_solicitud TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL,
    fecha_resolucion TIMESTAMP WITH TIME ZONE,
    analista_id UUID REFERENCES auth.users(id)
);

-- 2. Tabla de Notificaciones Cliente
CREATE TABLE IF NOT EXISTS public.notificaciones_cliente (
    id SERIAL PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES auth.users(id),
    solicitud_id INTEGER REFERENCES public.solicitudes_credito(id),
    tipo VARCHAR(50) NOT NULL,
    titulo VARCHAR(100) NOT NULL,
    mensaje TEXT NOT NULL,
    monto DECIMAL(12,2),
    leido BOOLEAN DEFAULT false,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);

-- 3. Habilitar RLS
ALTER TABLE public.solicitudes_credito ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.notificaciones_cliente ENABLE ROW LEVEL SECURITY;

-- 4. Políticas para Solicitudes
-- Asesores de campo pueden insertar y ver las suyas
CREATE POLICY "Asesores ven sus solicitudes" ON public.solicitudes_credito
    FOR SELECT USING (
        asesor_campo_id IN (
            SELECT id FROM public.asesores_negocio WHERE auth_user_id = auth.uid()
        )
    );

CREATE POLICY "Asesores insertan solicitudes" ON public.solicitudes_credito
    FOR INSERT WITH CHECK (
        asesor_campo_id IN (
            SELECT id FROM public.asesores_negocio WHERE auth_user_id = auth.uid()
        )
    );

-- Analistas web pueden ver todas y actualizarlas
CREATE POLICY "Analistas ven todas las solicitudes" ON public.solicitudes_credito
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM public.asesores_negocio WHERE auth_user_id = auth.uid() AND activo = TRUE
        )
    );

CREATE POLICY "Analistas actualizan solicitudes" ON public.solicitudes_credito
    FOR UPDATE USING (
        EXISTS (
            SELECT 1 FROM public.asesores_negocio WHERE auth_user_id = auth.uid() AND activo = TRUE
        )
    );

-- 5. Políticas para Notificaciones
-- Clientes pueden ver y actualizar sus propias notificaciones
CREATE POLICY "Clientes ven sus notificaciones" ON public.notificaciones_cliente
    FOR SELECT USING (auth.uid() = user_id);

CREATE POLICY "Clientes actualizan sus notificaciones" ON public.notificaciones_cliente
    FOR UPDATE USING (auth.uid() = user_id);

-- Analistas pueden insertar notificaciones (vía función o directamente)
CREATE POLICY "Analistas insertan notificaciones" ON public.notificaciones_cliente
    FOR INSERT WITH CHECK (
        EXISTS (
            SELECT 1 FROM public.asesores_negocio WHERE auth_user_id = auth.uid() AND activo = TRUE
        )
    );

-- 6. Función para aprobar solicitud
CREATE OR REPLACE FUNCTION public.aprobar_solicitud(
    p_solicitud_id INT,
    p_monto_aprobado DECIMAL
) RETURNS void AS $$
DECLARE
    v_cliente_email VARCHAR;
    v_cliente_user_id UUID;
BEGIN
    -- Actualizar estado de solicitud
    UPDATE public.solicitudes_credito
    SET estado = 'aprobado',
        monto_solicitado = p_monto_aprobado, -- Guardamos el monto final aprobado
        fecha_resolucion = timezone('utc'::text, now()),
        analista_id = auth.uid()
    WHERE id = p_solicitud_id
    RETURNING cliente_email INTO v_cliente_email;

    -- Buscar al usuario cliente por email para enviarle la notificación
    -- Asumimos que los clientes están en auth.users
    SELECT id INTO v_cliente_user_id
    FROM auth.users
    WHERE email = v_cliente_email;

    IF v_cliente_user_id IS NOT NULL THEN
        -- Insertar notificación
        INSERT INTO public.notificaciones_cliente (
            user_id, solicitud_id, tipo, titulo, mensaje, monto
        ) VALUES (
            v_cliente_user_id,
            p_solicitud_id,
            'credito_aprobado',
            'Crédito Aprobado',
            'Tu solicitud de crédito ha sido aprobada por un monto de',
            p_monto_aprobado
        );
    END IF;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- 7. Función para rechazar solicitud
CREATE OR REPLACE FUNCTION public.rechazar_solicitud(
    p_solicitud_id INT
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

    -- Buscar al usuario cliente por email para enviarle la notificación
    SELECT id INTO v_cliente_user_id
    FROM auth.users
    WHERE email = v_cliente_email;

    IF v_cliente_user_id IS NOT NULL THEN
        -- Insertar notificación
        INSERT INTO public.notificaciones_cliente (
            user_id, solicitud_id, tipo, titulo, mensaje, monto
        ) VALUES (
            v_cliente_user_id,
            p_solicitud_id,
            'credito_rechazado',
            'Crédito Rechazado',
            'Lo sentimos, tu solicitud de crédito no pudo ser aprobada en este momento.',
            0
        );
    END IF;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Permisos
GRANT SELECT, INSERT, UPDATE ON public.solicitudes_credito TO authenticated;
GRANT SELECT, INSERT, UPDATE ON public.notificaciones_cliente TO authenticated;
GRANT EXECUTE ON FUNCTION public.aprobar_solicitud TO authenticated;
GRANT EXECUTE ON FUNCTION public.rechazar_solicitud TO authenticated;
