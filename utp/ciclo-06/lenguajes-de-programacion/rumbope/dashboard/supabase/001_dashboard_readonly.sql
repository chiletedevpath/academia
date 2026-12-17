-- Integración ADITIVA y de solo lectura.
BEGIN;
CREATE SCHEMA IF NOT EXISTS rumbope_private;
REVOKE ALL ON SCHEMA rumbope_private FROM PUBLIC, anon, authenticated;
CREATE TABLE IF NOT EXISTS rumbope_private.dashboard_admins (
    user_id uuid PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    created_at timestamptz NOT NULL DEFAULT now()
);
ALTER TABLE rumbope_private.dashboard_admins ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON rumbope_private.dashboard_admins FROM PUBLIC, anon, authenticated;

CREATE OR REPLACE FUNCTION public.dashboard_access()
RETURNS boolean LANGUAGE sql STABLE SECURITY DEFINER SET search_path = '' AS $$
    SELECT EXISTS (
        SELECT 1 FROM rumbope_private.dashboard_admins a WHERE a.user_id = auth.uid()
    );
$$;

CREATE OR REPLACE FUNCTION public.dashboard_overview()
RETURNS jsonb LANGUAGE plpgsql STABLE SECURITY DEFINER SET search_path = '' AS $$
DECLARE
    today_start timestamptz := date_trunc('day', now() AT TIME ZONE 'America/Lima') AT TIME ZONE 'America/Lima';
    result jsonb;
BEGIN
    IF NOT public.dashboard_access() THEN
        RAISE EXCEPTION 'Dashboard access denied' USING ERRCODE = '42501';
    END IF;
    SELECT jsonb_build_object(
        'usuarios', (SELECT count(*) FROM public.usuarios),
        'conductores', (SELECT count(*) FROM public.conductores WHERE verificado = true),
        'pendientes', (SELECT count(*) FROM public.verificaciones_rol WHERE tipo_rol = 'CONDUCTOR' AND estado = 'PENDIENTE'),
        'viajes_hoy', (SELECT count(*) FROM public.viajes WHERE fecha_solicitud >= today_start AND fecha_solicitud < today_start + interval '1 day'),
        'cancelados_hoy', (SELECT count(*) FROM public.viajes WHERE estado = 'CANCELADO' AND fecha_solicitud >= today_start AND fecha_solicitud < today_start + interval '1 day'),
        'roles', (SELECT coalesce(jsonb_agg(r), '[]'::jsonb) FROM (SELECT coalesce(rol, 'SIN ROL') AS rol, count(*) AS cantidad FROM public.usuarios GROUP BY rol) r),
        'dias', (SELECT jsonb_agg(d ORDER BY d.fecha) FROM (
            SELECT to_char(day, 'YYYY-MM-DD') AS fecha, (SELECT count(*) FROM public.viajes v WHERE v.fecha_solicitud >= day AT TIME ZONE 'America/Lima' AND v.fecha_solicitud < (day + interval '1 day') AT TIME ZONE 'America/Lima') AS cantidad
            FROM generate_series((today_start AT TIME ZONE 'America/Lima') - interval '6 days', today_start AT TIME ZONE 'America/Lima', interval '1 day') day
        ) d)
    ) INTO result;
    RETURN result;
END;
$$;

CREATE OR REPLACE FUNCTION public.dashboard_list(p_resource text, p_page integer DEFAULT 0)
RETURNS jsonb LANGUAGE plpgsql STABLE SECURITY DEFINER SET search_path = '' AS $$
DECLARE result jsonb; total bigint; skip integer;
BEGIN
    IF NOT public.dashboard_access() THEN
        RAISE EXCEPTION 'Dashboard access denied' USING ERRCODE = '42501';
    END IF;
    IF p_page IS NULL OR p_page < 0 OR p_page > 1000000 THEN
        RAISE EXCEPTION 'Invalid page' USING ERRCODE = '22023';
    END IF;
    skip := p_page * 25;
    CASE p_resource
    WHEN 'usuarios' THEN
        SELECT count(*) INTO total FROM public.usuarios;
        SELECT coalesce(jsonb_agg(t), '[]'::jsonb) INTO result FROM (
            SELECT id, email, nombre, apellido, rol, activo, created_at FROM public.usuarios ORDER BY created_at DESC, id LIMIT 25 OFFSET skip
        ) t;
    WHEN 'conductores' THEN
        SELECT count(*) INTO total FROM public.verificaciones_rol WHERE tipo_rol = 'CONDUCTOR';
        SELECT coalesce(jsonb_agg(t), '[]'::jsonb) INTO result FROM (
            SELECT v.id, u.nombre, u.apellido, v.vehiculo_placa, v.vehiculo_marca, v.estado, v.fecha_solicitud
            FROM public.verificaciones_rol v LEFT JOIN public.usuarios u ON u.id = v.usuario_id
            WHERE v.tipo_rol = 'CONDUCTOR' ORDER BY v.fecha_solicitud DESC, v.id LIMIT 25 OFFSET skip
        ) t;
    WHEN 'viajes' THEN
        SELECT count(*) INTO total FROM public.viajes;
        SELECT coalesce(jsonb_agg(t), '[]'::jsonb) INTO result FROM (
            SELECT v.id, concat_ws(' ', uc.nombre, uc.apellido) AS cliente, concat_ws(' ', ud.nombre, ud.apellido) AS conductor,
                   v.origen_direccion, v.destino_direccion, v.costo_final, v.costo_estimado, v.estado, v.fecha_solicitud
            FROM public.viajes v LEFT JOIN public.clientes c ON c.id = v.cliente_id LEFT JOIN public.usuarios uc ON uc.id = c.usuario_id
            LEFT JOIN public.conductores d ON d.id = v.conductor_id LEFT JOIN public.usuarios ud ON ud.id = d.usuario_id
            ORDER BY v.fecha_solicitud DESC, v.id LIMIT 25 OFFSET skip
        ) t;
    WHEN 'avisos' THEN
        SELECT count(*) INTO total FROM public.avisos;
        SELECT coalesce(jsonb_agg(t), '[]'::jsonb) INTO result FROM (
            SELECT id, titulo, mensaje, tipo, prioridad, activo, fecha_inicio, fecha_fin FROM public.avisos ORDER BY created_at DESC, id LIMIT 25 OFFSET skip
        ) t;
    ELSE RAISE EXCEPTION 'Invalid resource' USING ERRCODE = '22023';
    END CASE;
    RETURN jsonb_build_object('rows', result, 'total', total);
END;
$$;

REVOKE ALL ON FUNCTION public.dashboard_access() FROM PUBLIC, anon;
REVOKE ALL ON FUNCTION public.dashboard_overview() FROM PUBLIC, anon;
REVOKE ALL ON FUNCTION public.dashboard_list(text, integer) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.dashboard_access() TO authenticated;
GRANT EXECUTE ON FUNCTION public.dashboard_overview() TO authenticated;
GRANT EXECUTE ON FUNCTION public.dashboard_list(text, integer) TO authenticated;
COMMIT;
