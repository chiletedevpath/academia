/* global supabase, RUMBOPE_CONFIG */
'use strict';
window.rumbope = {};
try {
    if (!window.RUMBOPE_CONFIG?.publishableKey) {
        throw new Error('missing-config');
    }
    window.rumbope.client = supabase.createClient(RUMBOPE_CONFIG.url, RUMBOPE_CONFIG.publishableKey, {
        auth: { persistSession: true, storage: window.sessionStorage, autoRefreshToken: true, detectSessionInUrl: false },
        global: { fetch: (url, options = {}) => fetch(url, {
            ...options, signal: options.signal || AbortSignal.timeout(20000)
        }) }
    });
} catch (error) {
    window.rumbope.initError = error.message === 'missing-config'
        ? 'Falta configurar Supabase. Inicia el panel con scripts/start-local.ps1.'
        : 'No pudimos cargar el acceso al panel. Recarga la página.';
}

window.rumbope.rpc = async function (name, parameters = {}) {
    if (!this.client) throw new Error(this.initError);
    const { data, error } = await this.client.rpc(name, parameters);
    if (error) {
        // Solo códigos técnicos: nunca registrar tokens, credenciales o respuestas con datos.
        console.warn('[Rumbope RPC]', name, error.code || 'UNKNOWN');
        if (error.code === 'PGRST202' || error.code === '42883') {
            throw new Error('El servicio no está disponible en este momento. Inténtalo más tarde.');
        }
        if (error.code === '42501') throw new Error('Tu cuenta no tiene acceso al panel administrativo.');
        throw new Error('No pudimos cargar los datos. Inténtalo de nuevo.');
    }
    return data;
};
