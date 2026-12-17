-- Instancia local descartable. Crear primero las dos cuentas con Supabase Auth.
-- psql -v conductor_id=UUID -v admin_id=UUID -f preparar-viaje.sql
BEGIN;
INSERT INTO public.usuarios (id, email, nombre, rol)
SELECT id, email, 'Mateo Rojas', 'CONDUCTOR' FROM auth.users WHERE id = :'conductor_id';
INSERT INTO rumbope_private.dashboard_admins (user_id) VALUES (:'admin_id');
INSERT INTO public.conductores (usuario_id, verificado) VALUES (:'conductor_id', true);
WITH cliente_demo AS (INSERT INTO public.clientes DEFAULT VALUES RETURNING id)
INSERT INTO public.viajes (cliente_id, conductor_id, origen_lat, origen_lng, origen_direccion, destino_direccion, estado)
SELECT cl.id, co.id, -12.04, -77.03, 'Plaza de Armas de Lima', 'Parque de la Exposición', 'ACEPTADO'
FROM cliente_demo cl CROSS JOIN public.conductores co
WHERE co.usuario_id = :'conductor_id'
RETURNING id AS viaje_id;
COMMIT;
