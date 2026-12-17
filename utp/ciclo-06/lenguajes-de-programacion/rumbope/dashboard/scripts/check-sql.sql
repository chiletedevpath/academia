BEGIN;
INSERT INTO auth.users (id, email, raw_user_meta_data) VALUES
('11111111-1111-1111-1111-111111111111', 'despacho@rumbope.test', '{}'),
('22222222-2222-2222-2222-222222222222', 'lucia.vera@rumbope.test', '{}');
INSERT INTO public.usuarios (id, email, nombre, rol) VALUES
('11111111-1111-1111-1111-111111111111', 'despacho@rumbope.test', 'Despacho', 'ADMIN'),
('22222222-2222-2222-2222-222222222222', 'lucia.vera@rumbope.test', 'Lucía', 'CLIENTE');
INSERT INTO rumbope_private.dashboard_admins(user_id) VALUES ('11111111-1111-1111-1111-111111111111');
SET LOCAL ROLE authenticated;
SELECT set_config('request.jwt.claim.sub', '22222222-2222-2222-2222-222222222222', true);
DO $$ BEGIN
    IF public.dashboard_access() THEN RAISE EXCEPTION 'Non-admin allowed'; END IF;
    BEGIN PERFORM public.dashboard_overview(); RAISE EXCEPTION 'Overview leaked'; EXCEPTION WHEN insufficient_privilege THEN NULL; END;
    BEGIN PERFORM public.dashboard_list('usuarios', 0); RAISE EXCEPTION 'Users leaked'; EXCEPTION WHEN insufficient_privilege THEN NULL; END;
    BEGIN PERFORM * FROM rumbope_private.dashboard_admins; RAISE EXCEPTION 'Allowlist leaked'; EXCEPTION WHEN insufficient_privilege THEN NULL; END;
END $$;
SELECT set_config('request.jwt.claim.sub', '11111111-1111-1111-1111-111111111111', true);
DO $$ DECLARE result jsonb; resource text; BEGIN
    IF NOT public.dashboard_access() THEN RAISE EXCEPTION 'Admin denied'; END IF;
    result := public.dashboard_overview();
    IF (result->>'usuarios')::int <> 2 OR jsonb_array_length(result->'dias') <> 7 THEN RAISE EXCEPTION 'Incorrect overview'; END IF;
    FOREACH resource IN ARRAY ARRAY['usuarios', 'conductores', 'viajes', 'avisos'] LOOP
        result := public.dashboard_list(resource, 0);
        IF jsonb_typeof(result->'rows') <> 'array' THEN RAISE EXCEPTION 'Invalid list'; END IF;
    END LOOP;
    result := public.dashboard_list('usuarios', 0);
    IF (result->>'total')::int IS DISTINCT FROM 2
        OR jsonb_array_length(result->'rows') IS DISTINCT FROM 2 THEN
        RAISE EXCEPTION 'Incorrect users list';
    END IF;
    IF jsonb_array_length(public.dashboard_list('usuarios', 1)->'rows') <> 0 THEN RAISE EXCEPTION 'Pagination failed'; END IF;
    BEGIN PERFORM public.dashboard_list('usuarios', -1); RAISE EXCEPTION 'Invalid page accepted'; EXCEPTION WHEN invalid_parameter_value THEN NULL; END;
    BEGIN PERFORM public.dashboard_list('auth.users', 0); RAISE EXCEPTION 'Arbitrary resource accepted'; EXCEPTION WHEN invalid_parameter_value THEN NULL; END;
END $$;
RESET ROLE;
DELETE FROM rumbope_private.dashboard_admins WHERE user_id = '11111111-1111-1111-1111-111111111111';
SET LOCAL ROLE authenticated;
DO $$ BEGIN
    BEGIN PERFORM public.dashboard_overview(); RAISE EXCEPTION 'Revoked admin allowed'; EXCEPTION WHEN insufficient_privilege THEN NULL; END;
END $$;
SET LOCAL ROLE anon;
DO $$ BEGIN
    BEGIN PERFORM public.dashboard_access(); RAISE EXCEPTION 'Anonymous execution allowed'; EXCEPTION WHEN insufficient_privilege THEN NULL; END;
END $$;
ROLLBACK;
