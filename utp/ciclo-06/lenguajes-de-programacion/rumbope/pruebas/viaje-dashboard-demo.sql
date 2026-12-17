-- Ejecutar después del esquema de demostración y de 001_dashboard_readonly.sql.
BEGIN;
INSERT INTO auth.users (id, email, raw_user_meta_data) VALUES
('10000000-0000-0000-0000-000000000001', 'despacho@rumbope.test', '{}'),
('10000000-0000-0000-0000-000000000002', 'mateo.rojas@rumbope.test', '{}'),
('10000000-0000-0000-0000-000000000003', 'lucia.vera@rumbope.test', '{}');
INSERT INTO public.usuarios (id, email, rol)
SELECT id, email, CASE WHEN id = '10000000-0000-0000-0000-000000000002' THEN 'CONDUCTOR' ELSE 'CLIENTE' END
FROM auth.users WHERE id IN ('10000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000003');
INSERT INTO rumbope_private.dashboard_admins (user_id) VALUES ('10000000-0000-0000-0000-000000000001');
INSERT INTO public.conductores (id, usuario_id) VALUES
('20000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000002');
INSERT INTO public.clientes (id, usuario_id) VALUES
('20000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000003');
INSERT INTO public.viajes (id, cliente_id, conductor_id, origen_lat, origen_lng, estado) VALUES
('30000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000003',
 '20000000-0000-0000-0000-000000000002', -12.04, -77.03, 'ACEPTADO');

SET LOCAL ROLE authenticated;
SELECT set_config('request.jwt.claim.sub', '10000000-0000-0000-0000-000000000003', true);
DO $$
BEGIN
    IF EXISTS (SELECT FROM public.viajes WHERE id = '30000000-0000-0000-0000-000000000001') THEN
        RAISE EXCEPTION 'Una cuenta ajena pudo leer el viaje';
    END IF;
    UPDATE public.viajes SET estado = 'EN_CAMINO' WHERE id = '30000000-0000-0000-0000-000000000001';
    IF FOUND THEN RAISE EXCEPTION 'Una cuenta ajena pudo actualizar el viaje'; END IF;
END $$;
SELECT set_config('request.jwt.claim.sub', '10000000-0000-0000-0000-000000000002', true);
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM public.usuarios WHERE id = auth.uid() AND rol = 'CONDUCTOR') THEN
        RAISE EXCEPTION 'El perfil del conductor no tiene el rol esperado';
    END IF;
    BEGIN
        UPDATE public.viajes SET estado = 'FINALIZADO' WHERE id = '30000000-0000-0000-0000-000000000001';
        RAISE EXCEPTION 'La demo permitió una transición fuera de alcance';
    EXCEPTION WHEN insufficient_privilege THEN NULL;
    END;
    BEGIN
        UPDATE public.viajes SET costo_final = 25 WHERE id = '30000000-0000-0000-0000-000000000001';
        RAISE EXCEPTION 'La demo permitió modificar el importe';
    EXCEPTION WHEN insufficient_privilege THEN NULL;
    END;
    UPDATE public.viajes SET estado = 'EN_CAMINO'
    WHERE id = '30000000-0000-0000-0000-000000000001' AND estado = 'ACEPTADO';
    IF NOT FOUND THEN RAISE EXCEPTION 'El conductor no pudo cambiar el estado'; END IF;
    UPDATE public.viajes SET estado = 'EN_CAMINO' WHERE id = '30000000-0000-0000-0000-000000000001';
    IF FOUND THEN RAISE EXCEPTION 'Se repitió una transición ya aplicada'; END IF;
    IF public.dashboard_access() THEN RAISE EXCEPTION 'El conductor recibió acceso administrativo'; END IF;
END $$;
SELECT set_config('request.jwt.claim.sub', '10000000-0000-0000-0000-000000000001', true);
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT FROM jsonb_array_elements(public.dashboard_list('viajes', 0)->'rows') AS fila
        WHERE fila->>'id' = '30000000-0000-0000-0000-000000000001' AND fila->>'estado' = 'EN_CAMINO'
    ) THEN RAISE EXCEPTION 'El dashboard no devolvió el estado actualizado'; END IF;
END $$;
ROLLBACK;
