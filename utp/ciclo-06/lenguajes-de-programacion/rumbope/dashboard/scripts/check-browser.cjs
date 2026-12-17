// Pruebas de UI con un SDK simulado. No usan credenciales ni escriben en Supabase.
const { chromium } = require(process.env.PLAYWRIGHT_MODULE || "playwright");
const assert = require("node:assert/strict");
const path = require("node:path");
const os = require("node:os");
(async () => {
  const browser = await chromium.launch({ headless: true });
  const page = await browser.newPage();
  const errors = [];
  page.on("pageerror", (error) => errors.push(error.message));
  await page.route("**/supabase.js", async (route) => {
    if (!route.request().url().startsWith("https://cdn.jsdelivr.net/")) return route.continue();
    await route.fulfill({
      contentType: "text/javascript",
      body: `
        window.testMode = 'admin'; window.testPage = 0;
        let listener;
        window.supabase = { createClient() { return {
            auth: {
                onAuthStateChange(fn) { listener = fn; },
                async getSession() { return { data: { session: null } }; },
                async getUser() { return { data: { user: { email: 'despacho@rumbope.test' } } }; },
                async signInWithPassword() { return { error: window.testMode === 'bad-password' ? { code: 'invalid_credentials' } : null }; },
                async signOut() { listener('SIGNED_OUT'); return {}; }
            },
            async rpc(name, args) {
                if (window.testMode === 'missing') return { error: { code: 'PGRST202' } };
                if (name === 'dashboard_access') return { data: window.testMode !== 'denied' };
                if (window.testMode === 'network') return { error: { code: 'NETWORK' } };
                if (name === 'dashboard_overview') return { data: { usuarios: 26, conductores: 3, pendientes: 2, viajes_hoy: 4, cancelados_hoy: 1, dias: [{ fecha: '2026-09-17', cantidad: 4 }], roles: [{ rol: 'CLIENTE', cantidad: 26 }] } };
                window.testPage = args.p_page;
                return { data: { total: window.testMode === 'empty' ? 0 : 26, rows: window.testMode === 'empty' ? [] : [{ email: '<img src=x onerror=alert(1)>', nombre: 'Prueba', apellido: 'Local', rol: 'CLIENTE', activo: true, created_at: '2026-09-17T01:00:00Z' }] } };
            }
        }; } };`
    });
  });
  await page.route("**/chart.min.js", (route) =>
    route.fulfill({
      contentType: "text/javascript",
      body: "// Chart.js no está disponible."
    })
  );
  await page.goto("http://127.0.0.1:5501");
  await page.locator("#login-submit").waitFor({ state: "visible" });
  await page.waitForFunction(() => !document.querySelector("#login-submit").disabled);
  assert.equal(await page.locator("#dashboard-view").isVisible(), false);
  assert.equal(await page.locator("#auth-status").innerText(), "");
  for (const width of [360, 768, 1024, 1440]) {
    await page.setViewportSize({ width, height: 900 });
    assert(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
    await page.screenshot({ path: path.join(os.tmpdir(), "rumbope-login-" + width + ".png") });
  }
  async function login(mode) {
    await page.evaluate((m) => {
      window.testMode = m;
    }, mode);
    await page.fill("#email", "despacho@rumbope.test");
    await page.fill("#password", "only-local-test");
    await page.click("#login-submit");
  }
  await login("bad-password");
  await page.getByText("El correo o la contraseña son incorrectos.").waitFor();
  await login("denied");
  await page
    .getByText("Tu cuenta no tiene acceso al panel administrativo.", { exact: false })
    .waitFor();
  assert.equal(await page.locator("#dashboard-view").isVisible(), false);
  await login("missing");
  await page
    .getByText("El servicio no está disponible en este momento.", { exact: false })
    .waitFor();
  await login("admin");
  await page.locator("#dashboard-view").waitFor({ state: "visible" });
  await page.waitForFunction(
    () => document.querySelector('[data-stat="usuarios"]').textContent === "26"
  );
  await page.getByText("Valores de viajes por día").click();
  await page.getByText("2026-09-17: 4", { exact: true }).waitFor();
  await page.getByText("Valores de usuarios por rol").click();
  await page.getByText("CLIENTE: 26", { exact: true }).waitFor();
  for (const width of [360, 768, 1024, 1440]) {
    await page.setViewportSize({ width, height: 900 });
    assert(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
    await page.screenshot({ path: path.join(os.tmpdir(), "rumbope-dashboard-" + width + ".png") });
  }
  await page.click('.menu-link[data-section="usuarios"]');
  await page.getByText("26 registros · Página 1").waitFor();
  assert.equal(await page.locator("#data-body img").count(), 0);
  assert.match(await page.locator("#data-body").innerText(), /<img/);
  await page.click("#next");
  await page.getByText("26 registros · Página 2").waitFor();
  assert.equal(await page.evaluate(() => window.testPage), 1);
  assert.equal(await page.locator("#next").isDisabled(), true);
  await page.evaluate(() => {
    window.testMode = "empty";
  });
  await page.click("#refresh");
  await page.getByText("No hay usuarios registrados.").waitFor();
  await page.evaluate(() => {
    window.testMode = "network";
  });
  await page.click("#refresh");
  await page.getByText("No pudimos cargar los datos.", { exact: false }).waitFor();
  assert.equal(await page.locator("#data-body tr").count(), 0);
  await page.click('.menu-link[data-section="reportes"]');
  await page.getByText("Los reportes aún no están disponibles.").waitFor();
  assert.equal(await page.locator("#refresh").isVisible(), false);
  await page.click('.menu-link[data-section="configuracion"]');
  await page.getByText("La configuración aún no está disponible.").waitFor();
  await page.evaluate(() => {
    window.testMode = "empty";
  });
  for (const [section, message] of [
    ["conductores", "No hay solicitudes de conductores."],
    ["viajes", "No hay viajes registrados."],
    ["avisos", "No hay avisos publicados."]
  ]) {
    await page.click(`.menu-link[data-section="${section}"]`);
    await page.getByText(message).waitFor();
    assert.equal(await page.locator("#refresh").isVisible(), true);
  }
  await page.click("#logout");
  await page.getByText("Sesión cerrada.").waitFor();
  assert.equal(await page.locator("#dashboard-view").isVisible(), false);
  assert.equal(await page.locator("#data-body tr").count(), 0);
  assert.equal(await page.locator("#chart-viajes-data li, #chart-usuarios-data li").count(), 0);
  assert.deepEqual(errors, []);
  await browser.close();
  console.log(
    "OK: login, denegación, SQL ausente, datos, paginación, XSS, vacíos por sección, errores, secciones pendientes, logout y 360/768/1024/1440 px."
  );
})().catch((error) => {
  console.error(error);
  process.exit(1);
});
