const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = 5174;
const DIST = path.join(__dirname, 'dist');
const GATEWAY = 'http://localhost:8000';

const MIME = {
  '.html': 'text/html', '.js': 'application/javascript',
  '.css': 'text/css', '.json': 'application/json',
  '.png': 'image/png', '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon', '.woff2': 'font/woff2',
};

// 静态文件服务
function serveStatic(res, filePath) {
  const ext = path.extname(filePath);
  fs.readFile(filePath, (err, data) => {
    if (err) {
      // SPA fallback
      fs.readFile(path.join(DIST, 'index.html'), (e2, d2) => {
        if (e2) { res.writeHead(500); res.end('Error'); return; }
        res.writeHead(200, {
          'Content-Type': 'text/html',
          'Cache-Control': 'no-cache, no-store, must-revalidate',
        });
        res.end(d2);
      });
      return;
    }
    const headers = { 'Content-Type': MIME[ext] || 'application/octet-stream' };
    // HTML / 入口资源禁用缓存，避免构建后仍加载旧 JS 导致 API 格式不兼容
    if (ext === '.html' || filePath.endsWith(`${path.sep}index.html`)) {
      headers['Cache-Control'] = 'no-cache, no-store, must-revalidate';
    } else if (ext === '.js' || ext === '.css') {
      headers['Cache-Control'] = 'no-cache';
    }
    res.writeHead(200, headers);
    res.end(data);
  });
}

const server = http.createServer((req, res) => {
  const url = req.url;

  // API 代理路由
  if (url.startsWith('/account-service') || url.startsWith('/engine-service') ||
      url.startsWith('/data-service') || url.startsWith('/server-api')) {
    const targetPath = url.startsWith('/server-api') ? url.replace('/server-api', '') : url;
    const options = {
      hostname: 'localhost',
      port: 8000,
      path: targetPath,
      method: req.method,
      headers: { ...req.headers, 'host': 'localhost:8000' },
    };
    const proxyReq = http.request(options, (proxyRes) => {
      res.writeHead(proxyRes.statusCode, proxyRes.headers);
      proxyRes.pipe(res);
    });
    proxyReq.on('error', () => { res.writeHead(502); res.end('Bad Gateway'); });
    if (req.method === 'POST' || req.method === 'PUT') {
      req.pipe(proxyReq);
    } else {
      proxyReq.end();
    }
    return;
  }

  // 静态文件
  let filePath = path.join(DIST, url === '/' ? '/index.html' : url);
  serveStatic(res, filePath);
});

server.listen(PORT, '0.0.0.0', () => {
  console.log(`Proxy running on http://0.0.0.0:${PORT}`);
});
