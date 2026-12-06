CREATE TABLE IF NOT EXISTS public.citas (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    perfil_id BIGINT REFERENCES public.perfiles(id) ON DELETE SET NULL,
    nombre_cliente VARCHAR(150) NOT NULL,
    telefono_cliente VARCHAR(30) NOT NULL,
    correo_cliente VARCHAR(150),
    nombres_servicios TEXT NOT NULL,
    precio_total NUMERIC(10, 2) NOT NULL CHECK (precio_total >= 0),
    duracion_total_minutos INTEGER NOT NULL CHECK (duracion_total_minutos > 0),
    fecha_cita DATE NOT NULL,
    hora_cita VARCHAR(20) NOT NULL,
    notas TEXT,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'CONFIRMADA', 'REPROGRAMADA', 'CANCELADA', 'COMPLETADA')),
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.cita_servicios (
    cita_id BIGINT NOT NULL REFERENCES public.citas(id) ON DELETE CASCADE,
    servicio_id BIGINT NOT NULL REFERENCES public.servicios(id) ON DELETE RESTRICT,
    PRIMARY KEY (cita_id, servicio_id)
);

CREATE INDEX IF NOT EXISTS idx_citas_fecha_estado ON public.citas (fecha_cita, estado);
CREATE INDEX IF NOT EXISTS idx_citas_perfil_id ON public.citas (perfil_id);
CREATE INDEX IF NOT EXISTS idx_cita_servicios_servicio_id ON public.cita_servicios (servicio_id);

ALTER TABLE public.citas ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.cita_servicios ENABLE ROW LEVEL SECURITY;
