CREATE TABLE IF NOT EXISTS public.notificaciones (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    destinatario_rol VARCHAR(20) NOT NULL CHECK (destinatario_rol IN ('ADMIN', 'CLIENTE')),
    perfil_id BIGINT NULL REFERENCES public.perfiles(id) ON DELETE CASCADE,
    cita_id BIGINT NULL REFERENCES public.citas(id) ON DELETE SET NULL,
    cita_codigo VARCHAR(40),
    tipo VARCHAR(40) NOT NULL,
    titulo VARCHAR(140) NOT NULL,
    mensaje VARCHAR(500) NOT NULL,
    detalle VARCHAR(1000),
    leida BOOLEAN NOT NULL DEFAULT FALSE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_notificaciones_admin
    ON public.notificaciones (destinatario_rol, leida, creado_en DESC);

CREATE INDEX IF NOT EXISTS idx_notificaciones_cliente
    ON public.notificaciones (perfil_id, leida, creado_en DESC);

ALTER TABLE public.notificaciones ENABLE ROW LEVEL SECURITY;
