CREATE TABLE IF NOT EXISTS public.servicios (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL UNIQUE,
    categoria VARCHAR(40) NOT NULL CHECK (categoria IN ('CORTE_PEINADO', 'MAQUILLAJE', 'COLORACION', 'SPA_TRATAMIENTOS')),
    descripcion TEXT NOT NULL,
    duracion_minutos INTEGER NOT NULL CHECK (duracion_minutos > 0),
    precio NUMERIC(10, 2) NOT NULL CHECK (precio >= 0),
    url_imagen VARCHAR(500),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    destacado BOOLEAN NOT NULL DEFAULT FALSE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_servicios_categoria_activo ON public.servicios (categoria, activo);

ALTER TABLE public.servicios ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "servicios_lectura_publica" ON public.servicios;
CREATE POLICY "servicios_lectura_publica"
    ON public.servicios
    FOR SELECT
    TO anon, authenticated
    USING (activo = TRUE);
