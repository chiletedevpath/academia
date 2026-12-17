-- Aplicar exclusivamente sobre una instancia Supabase descartable y vacía.
BEGIN;
CREATE TABLE public.usuarios (
    id uuid PRIMARY KEY REFERENCES auth.users(id),
    email text NOT NULL, nombre text, apellido text, rol text,
    activo boolean NOT NULL DEFAULT true, created_at timestamptz NOT NULL DEFAULT now()
);
CREATE TABLE public.clientes (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(), usuario_id uuid UNIQUE REFERENCES public.usuarios(id)
);
CREATE TABLE public.conductores (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(), usuario_id uuid UNIQUE REFERENCES public.usuarios(id),
    verificado boolean NOT NULL DEFAULT false, online boolean DEFAULT false, disponible boolean DEFAULT false,
    latitud_actual double precision, longitud_actual double precision
);
CREATE TABLE public.viajes (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    cliente_id uuid NOT NULL REFERENCES public.clientes(id),
    conductor_id uuid REFERENCES public.conductores(id),
    origen_lat double precision NOT NULL, origen_lng double precision NOT NULL,
    destino_lat double precision, destino_lng double precision,
    origen_direccion text, destino_direccion text, costo_estimado numeric, costo_final numeric,
    estado text NOT NULL CHECK (estado IN ('SOLICITADO', 'ACEPTADO', 'EN_CAMINO', 'CANCELADO', 'FINALIZADO')),
    fecha_solicitud timestamptz NOT NULL DEFAULT now(), fecha_fin timestamptz
);
CREATE TABLE public.verificaciones_rol (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(), usuario_id uuid REFERENCES public.usuarios(id),
    tipo_rol text, vehiculo_placa text, vehiculo_marca text, estado text, fecha_solicitud timestamptz DEFAULT now()
);
CREATE TABLE public.avisos (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(), titulo text, mensaje text, tipo text, prioridad text,
    activo boolean DEFAULT true, fecha_inicio timestamptz, fecha_fin timestamptz, created_at timestamptz DEFAULT now()
);
ALTER TABLE public.usuarios ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.clientes ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.conductores ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.viajes ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.verificaciones_rol ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.avisos ENABLE ROW LEVEL SECURITY;
CREATE POLICY demo_usuario ON public.usuarios FOR SELECT TO authenticated USING (id = auth.uid());
CREATE POLICY demo_conductor ON public.conductores FOR SELECT TO authenticated USING (usuario_id = auth.uid());
CREATE POLICY demo_viaje_conductor ON public.viajes FOR SELECT TO authenticated
    USING (EXISTS (SELECT FROM public.conductores c WHERE c.id = conductor_id AND c.usuario_id = auth.uid()));
CREATE POLICY demo_estado_viaje ON public.viajes FOR UPDATE TO authenticated
    USING (estado = 'ACEPTADO' AND EXISTS (
        SELECT FROM public.conductores c WHERE c.id = conductor_id AND c.usuario_id = auth.uid()
    ))
    WITH CHECK (estado = 'EN_CAMINO' AND EXISTS (
        SELECT FROM public.conductores c WHERE c.id = conductor_id AND c.usuario_id = auth.uid()
    ));
REVOKE ALL ON public.usuarios, public.clientes, public.conductores, public.viajes, public.verificaciones_rol, public.avisos FROM anon, authenticated;
GRANT SELECT ON public.usuarios, public.conductores, public.viajes TO authenticated;
-- La demostración solo cambia a EN_CAMINO un viaje preasignado y aceptado.
GRANT UPDATE (estado) ON public.viajes TO authenticated;
COMMIT;
