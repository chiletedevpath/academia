import http from 'node:http';
import { readFile } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';

const root = new URL('../', import.meta.url);
const port = Number(process.argv[2] || 5501);
const apiUrl = process.env.RUMBOPE_LOCAL_API_URL || 'http://127.0.0.1:54321';
if (!/^http:\/\/127\.0\.0\.1:\d{1,5}$/.test(apiUrl)) {
    throw new Error('La API de pruebas debe usar HTTP en 127.0.0.1 y un puerto explícito.');
}
const types = { html: 'text/html; charset=utf-8', css: 'text/css; charset=utf-8', js: 'text/javascript; charset=utf-8', png: 'image/png' };
http.createServer(async (req, res) => {
    const path = new URL(req.url, 'http://localhost').pathname;
    const file = path === '/' ? 'index.html' : path.slice(1);
    if (!['GET', 'HEAD'].includes(req.method) || !/^(index\.html|assets\/rumbope-logo\.png|(?:css|js)\/[a-zA-Z0-9_-]+\.(?:css|js))$/.test(file)) {
        res.writeHead(404); res.end('Not found'); return;
    }
    try {
        const publicKey = process.env.RUMBOPE_LOCAL_ANON_KEY;
        const body = file === 'js/config.js' && publicKey
            ? 'window.RUMBOPE_CONFIG = Object.freeze(' + JSON.stringify({
                url: apiUrl, publishableKey: publicKey
            }) + ');'
            : await readFile(fileURLToPath(new URL(file, root)));
        res.writeHead(200, { 'Content-Type': types[file.split('.').pop()], 'Cache-Control': 'no-store', 'X-Content-Type-Options': 'nosniff' });
        res.end(req.method === 'HEAD' ? undefined : body);
    } catch { res.writeHead(404); res.end('Not found'); }
}).listen(port, '127.0.0.1', () => console.log(`Rumbope: http://127.0.0.1:${port}`));
