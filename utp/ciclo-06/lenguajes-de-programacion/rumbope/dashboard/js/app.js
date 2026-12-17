
'use strict';
(() => {
    const $ = s => document.querySelector(s);
    let generation = 0, current = 'dashboard', page = 0;
    let charts = [];
    const money = v => v == null ? '—' : new Intl.NumberFormat('es-PE', { style: 'currency', currency: 'PEN' }).format(v);
    const date = v => v ? new Intl.DateTimeFormat('es-PE', { timeZone: 'America/Lima', dateStyle: 'medium' }).format(new Date(v)) : '—';
    const columns = {
        usuarios: [['Email', r => r.email], ['Nombre', r => `${r.nombre || ''} ${r.apellido || ''}`], ['Rol', r => r.rol], ['Estado', r => r.activo ? 'Activo' : 'Inactivo'], ['Registro', r => date(r.created_at)]],
        conductores: [['Nombre', r => `${r.nombre || ''} ${r.apellido || ''}`], ['Vehículo', r => r.vehiculo_marca], ['Placa', r => r.vehiculo_placa], ['Estado', r => r.estado], ['Solicitud', r => date(r.fecha_solicitud)]],
        viajes: [['ID', r => r.id], ['Cliente', r => r.cliente], ['Conductor', r => r.conductor], ['Origen', r => r.origen_direccion], ['Destino', r => r.destino_direccion], ['Costo final', r => money(r.costo_final)], ['Estimado', r => money(r.costo_estimado)], ['Estado', r => r.estado]],
        avisos: [['Título', r => r.titulo], ['Mensaje', r => r.mensaje], ['Tipo', r => r.tipo], ['Prioridad', r => r.prioridad], ['Habilitado', r => r.activo ? 'Sí' : 'No'], ['Inicio', r => date(r.fecha_inicio)], ['Fin', r => date(r.fecha_fin)]]
    };
    const titles = { dashboard: 'Dashboard', usuarios: 'Usuarios', conductores: 'Verificación de conductores', viajes: 'Viajes', avisos: 'Avisos', reportes: 'Reportes', configuracion: 'Configuración' };
    const emptyMessages = { usuarios: 'No hay usuarios registrados.', conductores: 'No hay solicitudes de conductores.', viajes: 'No hay viajes registrados.', avisos: 'No hay avisos publicados.' };
    function clearData() {
        charts.forEach(c => c.destroy()); charts = [];
        $('#chart-viajes-data').replaceChildren();
        $('#chart-usuarios-data').replaceChildren();
        document.querySelectorAll('[data-stat]').forEach(el => { el.textContent = '—'; });
        $('#data-head').replaceChildren(); $('#data-body').replaceChildren();
        $('#page-info').textContent = '';
        $('#previous').disabled = true; $('#next').disabled = true;
    }
    function renderChartValues(selector, rows, label) {
        const list = $(selector);
        const values = rows.map(row => `${label(row)}: ${new Intl.NumberFormat('es-PE').format(row.cantidad)}`);
        for (const value of values.length ? values : ['Sin datos.']) {
            const item = document.createElement('li');
            item.textContent = value;
            list.append(item);
        }
    }
    async function load() {
        const ticket = ++generation;
        clearData();
        $('#data-status').textContent = 'Cargando datos…';
        $('#refresh').disabled = true;
        try {
            if (current === 'dashboard') {
                const data = await window.rumbope.rpc('dashboard_overview');
                if (ticket !== generation) return;
                document.querySelectorAll('[data-stat]').forEach(el => { el.textContent = new Intl.NumberFormat('es-PE').format(data[el.dataset.stat]); });
                renderChartValues('#chart-viajes-data', data.dias, row => row.fecha);
                renderChartValues('#chart-usuarios-data', data.roles, row => row.rol);
                if (window.Chart) {
                    charts.push(new Chart($('#chartViajes'), { type: 'bar', data: { labels: data.dias.map(r => r.fecha.slice(5)), datasets: [{ label: 'Viajes solicitados', data: data.dias.map(r => r.cantidad), backgroundColor: '#2563eb' }] }, options: { responsive: true, maintainAspectRatio: false } }));
                    charts.push(new Chart($('#chartUsuarios'), { type: 'doughnut', data: { labels: data.roles.map(r => r.rol), datasets: [{ data: data.roles.map(r => r.cantidad), backgroundColor: ['#2563eb', '#10b981', '#f59e0b', '#64748b'] }] }, options: { responsive: true, maintainAspectRatio: false } }));
                }
                $('#data-status').textContent = `Datos actualizados. Fechas en hora de Lima.${window.Chart ? '' : ' No pudimos mostrar los gráficos. Actualiza la página.'}`;
            } else if (columns[current]) {
                const data = await window.rumbope.rpc('dashboard_list', { p_resource: current, p_page: page });
                if (ticket !== generation) return;
                const tr = document.createElement('tr');
                columns[current].forEach(([label]) => { const th = document.createElement('th'); th.scope = 'col'; th.textContent = label; tr.append(th); });
                $('#data-head').append(tr);
                data.rows.forEach(row => {
                    const tr = document.createElement('tr');
                    columns[current].forEach(([, value]) => { const td = document.createElement('td'); td.textContent = value(row) || '—'; tr.append(td); });
                    $('#data-body').append(tr);
                });
                $('#data-status').textContent = data.rows.length ? 'Datos actualizados.' : (data.total ? 'No hay registros en esta página.' : emptyMessages[current]);
                $('#page-info').textContent = `${data.total} registros · Página ${page + 1}`;
                $('#previous').disabled = page === 0;
                $('#next').disabled = (page + 1) * 25 >= data.total;
            } else $('#data-status').textContent = '';
        } catch (error) {
            if (ticket === generation) $('#data-status').textContent = error.message;
        } finally { if (ticket === generation) $('#refresh').disabled = false; }
    }
    function navigate(id) {
        if (!Object.hasOwn(titles, id)) return;
        current = id; page = 0;
        $('#refresh').hidden = id !== 'dashboard' && !columns[id];
        $('#page-title').textContent = titles[id];
        $('#overview').hidden = id !== 'dashboard';
        $('#records').hidden = !columns[id];
        $('#pending-section').hidden = Boolean(columns[id]) || id === 'dashboard';
        $('#pending-message').textContent = id === 'reportes' ? 'Los reportes aún no están disponibles.' : 'La configuración aún no está disponible.';
        document.querySelectorAll('[data-section]').forEach(el => {
            el.classList.toggle('active', el.dataset.section === id);
            if (el.dataset.section === id) el.setAttribute('aria-current', 'page'); else el.removeAttribute('aria-current');
        });
        load();
    }
    window.rumbope.showDashboard = user => {
        $('#login-view').hidden = true; $('#dashboard-view').hidden = false;
        $('#account-email').textContent = user.email; navigate('dashboard');
    };
    window.rumbope.hideDashboard = () => {
        generation++; clearData(); $('#account-email').textContent = '';
        $('#dashboard-view').hidden = true; $('#login-view').hidden = false; $('#data-status').textContent = '';
    };
    document.querySelectorAll('[data-section]').forEach(el => el.addEventListener('click', e => { e.preventDefault(); navigate(el.dataset.section); }));
    $('#refresh').addEventListener('click', load);
    $('#previous').addEventListener('click', () => { if (page > 0) { page--; load(); } });
    $('#next').addEventListener('click', () => { page++; load(); });
})();
