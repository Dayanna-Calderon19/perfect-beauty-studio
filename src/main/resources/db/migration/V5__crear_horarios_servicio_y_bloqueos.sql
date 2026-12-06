CREATE TABLE IF NOT EXISTS public.horarios_servicio (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    servicio_id BIGINT NOT NULL REFERENCES public.servicios(id) ON DELETE CASCADE,
    dia_semana SMALLINT NOT NULL CHECK (dia_semana BETWEEN 1 AND 7),
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    intervalo_minutos INTEGER NOT NULL DEFAULT 60 CHECK (intervalo_minutos >= 15 AND intervalo_minutos <= 180),
    capacidad INTEGER NOT NULL DEFAULT 1 CHECK (capacidad >= 1 AND capacidad <= 20),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_horarios_servicio_rango CHECK (hora_fin > hora_inicio),
    CONSTRAINT uq_horarios_servicio_dia UNIQUE (servicio_id, dia_semana)
);

CREATE INDEX IF NOT EXISTS idx_horarios_servicio_lookup
    ON public.horarios_servicio (servicio_id, dia_semana, activo);

CREATE TABLE IF NOT EXISTS public.bloqueos_agenda (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    fecha DATE NOT NULL,
    hora_inicio TIME,
    hora_fin TIME,
    todo_el_dia BOOLEAN NOT NULL DEFAULT TRUE,
    motivo VARCHAR(200) NOT NULL,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_bloqueos_agenda_rango CHECK (
        todo_el_dia = TRUE OR (hora_inicio IS NOT NULL AND hora_fin IS NOT NULL AND hora_fin > hora_inicio)
    )
);

CREATE INDEX IF NOT EXISTS idx_bloqueos_agenda_fecha ON public.bloqueos_agenda (fecha);

ALTER TABLE public.horarios_servicio ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.bloqueos_agenda ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "horarios_servicio_lectura_publica" ON public.horarios_servicio;
CREATE POLICY "horarios_servicio_lectura_publica"
    ON public.horarios_servicio
    FOR SELECT
    TO anon, authenticated
    USING (activo = TRUE);
