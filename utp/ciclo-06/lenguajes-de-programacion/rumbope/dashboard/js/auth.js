'use strict';
(() => {
    const app = window.rumbope;
    const form = document.querySelector('#login-form');
    const status = document.querySelector('#auth-status');
    const submit = document.querySelector('#login-submit');
    let attempt = 0;
    const busy = v => { submit.disabled = v; submit.textContent = v ? 'Iniciando sesión…' : 'Iniciar sesión'; };
    async function enter() {
        const ticket = ++attempt;
        busy(true); app.hideDashboard();
        try {
            const { data, error } = await app.client.auth.getUser();
            if (error) {
                throw new Error(error.status >= 500 || !error.status
                    ? 'No podemos iniciar sesión en este momento. Inténtalo más tarde.'
                    : 'Tu sesión ha vencido. Inicia sesión nuevamente.');
            }
            if (!data.user) throw new Error('Tu sesión ha vencido. Inicia sesión nuevamente.');
            const allowed = await app.rpc('dashboard_access');
            if (!allowed) throw new Error('Tu cuenta no tiene acceso al panel administrativo.');
            if (ticket !== attempt) return;
            status.textContent = ''; app.showDashboard(data.user);
        } catch (error) {
            if (ticket !== attempt) return;
            status.textContent = error.message;
            await app.client.auth.signOut({ scope: 'local' });
        } finally { if (ticket === attempt) busy(false); }
    }
    form.addEventListener('submit', async event => {
        event.preventDefault();
        if (!app.client) { status.textContent = app.initError; return; }
        busy(true); status.textContent = 'Iniciando sesión…';
        try {
            const { error } = await app.client.auth.signInWithPassword({ email: form.elements.email.value.trim(), password: form.elements.password.value });
            form.elements.password.value = '';
            if (error) {
                status.textContent = error.code === 'invalid_credentials' ? 'El correo o la contraseña son incorrectos.' : error.code === 'email_not_confirmed' ? 'Confirma tu correo electrónico para continuar.' : 'No podemos iniciar sesión en este momento. Inténtalo más tarde.';
                busy(false); return;
            }
            await enter();
        } catch {
            form.elements.password.value = ''; status.textContent = 'No pudimos conectar con el servicio. Revisa tu conexión e inténtalo de nuevo.'; busy(false);
        }
    });
    document.querySelector('#logout').addEventListener('click', async () => {
        attempt++; app.hideDashboard(); busy(false); status.textContent = 'Cerrando sesión…';
        try {
            const { error } = await app.client.auth.signOut({ scope: 'local' });
            status.textContent = error ? 'No pudimos cerrar la sesión. Cierra esta pestaña antes de salir.' : 'Sesión cerrada.';
        } catch { status.textContent = 'No pudimos cerrar la sesión. Cierra esta pestaña antes de salir.'; }
    });
    if (!app.client) { status.textContent = app.initError; submit.disabled = true; return; }
    app.client.auth.onAuthStateChange(event => {
        if (event === 'SIGNED_OUT') { attempt++; app.hideDashboard(); busy(false); }
        // Diferir las llamadas Auth evita bloquear el callback interno del SDK.
        if (event === 'TOKEN_REFRESHED') setTimeout(enter, 0);
    });
    busy(true);
    app.client.auth.getSession().then(({ data, error }) => {
        if (error) throw error;
        if (data.session) return enter();
        busy(false); status.textContent = '';
    }).catch(() => { busy(false); status.textContent = 'Inicia sesión nuevamente para continuar.'; });
})();
