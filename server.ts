import { exec, spawn, ChildProcess } from 'child_process';
import fs from 'fs';
import http from 'http';
import path from 'path';
import { promisify } from 'util';

const execAsync = promisify(exec);

const SPRING_PORT = 8085;
const PUBLIC_PORT = 3000;
const SKILLSWAP_DIR = path.resolve(process.cwd(), 'skillswap');
const JAR_PATH = path.join(SKILLSWAP_DIR, 'target', 'skillswap-1.0.0.jar');

let springProcess: ChildProcess | null = null;
let springReady = false;
let bootStage = 'Initializing SkillSwap runtime...';
let bootError: string | null = null;

function runCommandAsync(cmd: string, args: string[], cwd: string): Promise<void> {
  return new Promise((resolve, reject) => {
    const child = spawn(cmd, args, { cwd, stdio: ['ignore', 'pipe', 'pipe'] });
    child.stdout?.on('data', (chunk: Buffer) => process.stdout.write(chunk.toString()));
    child.stderr?.on('data', (chunk: Buffer) => process.stderr.write(chunk.toString()));
    child.on('error', (err) => reject(err));
    child.on('exit', (code) => {
      if (code === 0) resolve();
      else reject(new Error(`${cmd} ${args.join(' ')} exited with code ${code}`));
    });
  });
}

async function hasBinary(bin: string): Promise<boolean> {
  try {
    await execAsync(`command -v ${bin}`);
    return true;
  } catch {
    return false;
  }
}

async function cleanupExistingSpringBoot(): Promise<void> {
  try {
    await execAsync(
      "if pgrep -f 'skillswap-1.0.0.jar' >/dev/null 2>&1; then pkill -f 'skillswap-1.0.0.jar' || true; for i in 1 2 3 4 5 6; do pgrep -f 'skillswap-1.0.0.jar' >/dev/null 2>&1 || break; sleep 0.5; done; pkill -9 -f 'skillswap-1.0.0.jar' >/dev/null 2>&1 || true; fi"
    );
  } catch {
    // Ignore cleanup errors if no previous process exists
  }
}

async function ensureAndStartSpringBoot() {
  try {
    bootError = null;
    const hasJava = await hasBinary('java');
    const hasJar = fs.existsSync(JAR_PATH);
    const hasMvn = await hasBinary('mvn');

    const missingPkgs: string[] = [];
    if (!hasJava) missingPkgs.push('openjdk-17-jdk-headless');
    if (!hasJar && !hasMvn) missingPkgs.push('maven');

    if (missingPkgs.length > 0) {
      bootStage = `Installing required runtime (${missingPkgs.join(', ')})...`;
      console.log(`[SkillSwap Proxy] ${bootStage}`);
      await runCommandAsync(
        'bash',
        ['-lc', `apt-get update && DEBIAN_FRONTEND=noninteractive apt-get install -y ${missingPkgs.join(' ')}`],
        process.cwd()
      );
    }

    if (!fs.existsSync(JAR_PATH)) {
      bootStage = 'Building SkillSwap Spring Boot package (Maven)...';
      console.log(`[SkillSwap Proxy] ${bootStage}`);
      await runCommandAsync('mvn', ['-f', 'skillswap/pom.xml', '-DskipTests', 'package'], process.cwd());
    }

    bootStage = 'Starting Java Spring Boot server on port ' + SPRING_PORT + '...';
    await cleanupExistingSpringBoot();
    console.log('[SkillSwap Proxy]', bootStage);

    springProcess = spawn(
      'java',
      ['-Xmx512m', '-jar', JAR_PATH, `--server.port=${SPRING_PORT}`],
      {
        cwd: SKILLSWAP_DIR,
        stdio: ['ignore', 'pipe', 'pipe'],
      }
    );

    springProcess.on('error', (err) => {
      console.error('[SkillSwap Proxy] Failed to launch Java process:', err.message);
      bootError = err.message;
      springReady = false;
    });

    springProcess.stdout?.on('data', (chunk: Buffer) => {
      const text = chunk.toString();
      process.stdout.write(text);
      if (text.includes('Started SkillSwapApplication')) {
        springReady = true;
        bootStage = 'Ready';
      }
    });

    springProcess.stderr?.on('data', (chunk: Buffer) => {
      process.stderr.write(chunk.toString());
    });

    springProcess.on('exit', (code) => {
      console.log('[SkillSwap Proxy] Spring Boot exited with code', code);
      springReady = false;
    });
  } catch (err) {
    const message = err instanceof Error ? err.message : String(err);
    console.error('[SkillSwap Proxy] Startup bootstrap error:', message);
    bootError = message;
  }
}

function detectHttps(req: http.IncomingMessage): boolean {
  const forwardedProto = String(req.headers['x-forwarded-proto'] || '').toLowerCase();
  if (forwardedProto === 'https') return true;

  const origin = String(req.headers.origin || '').toLowerCase();
  if (origin.startsWith('https://')) return true;

  const referer = String(req.headers.referer || '').toLowerCase();
  if (referer.startsWith('https://')) return true;

  const secFetchDest = String(req.headers['sec-fetch-dest'] || '').toLowerCase();
  if (secFetchDest === 'iframe') return true;

  const host = String(req.headers.host || '').toLowerCase().split(':')[0];
  if (host && host !== 'localhost' && host !== '127.0.0.1' && host !== '0.0.0.0') {
    return true;
  }

  return false;
}

function rewriteSetCookieForIframe(cookies: string[] | string | undefined, isHttps: boolean): string[] | undefined {
  if (!cookies) return undefined;
  const list = Array.isArray(cookies) ? cookies : [cookies];
  if (!isHttps) return list;

  return list.map((cookie) => {
    let updated = cookie.replace(/;\s*SameSite=(Lax|Strict|None)/gi, '');
    updated = updated.replace(/;\s*Secure/gi, '');
    updated = updated.replace(/;\s*Partitioned/gi, '');
    return `${updated}; Secure; SameSite=None; Partitioned`;
  });
}

function normalizeLocationHeader(location: string | undefined, reqHost: string, isHttps: boolean): string | undefined {
  if (!location) return undefined;
  try {
    const parsed = new URL(location);
    const reqHostname = reqHost.split(':')[0].toLowerCase();
    if (parsed.hostname.toLowerCase() === reqHostname) {
      return `${parsed.pathname}${parsed.search}${parsed.hash}`;
    }
    if (isHttps && parsed.protocol === 'http:' && parsed.hostname.toLowerCase() === reqHostname) {
      parsed.protocol = 'https:';
      return parsed.toString();
    }
  } catch {
    // Already a relative location path
  }
  return location;
}

const server = http.createServer((req, res) => {
  const hostHeader = String(req.headers.host || `localhost:${PUBLIC_PORT}`);
  const isHttps = detectHttps(req);
  const forwardedPort = isHttps
    ? '443'
    : (hostHeader.includes(':') ? hostHeader.split(':')[1] : String(PUBLIC_PORT));

  const proxyHeaders: http.OutgoingHttpHeaders = {
    ...req.headers,
    host: hostHeader,
    'x-forwarded-host': req.headers['x-forwarded-host'] || hostHeader,
    'x-forwarded-proto': isHttps ? 'https' : 'http',
    'x-forwarded-port': req.headers['x-forwarded-port'] || forwardedPort,
  };

  const proxyReq = http.request(
    {
      hostname: '127.0.0.1',
      port: SPRING_PORT,
      path: req.url || '/',
      method: req.method,
      headers: proxyHeaders,
    },
    (proxyRes) => {
      springReady = true;
      const outHeaders: http.IncomingHttpHeaders = { ...proxyRes.headers };
      delete outHeaders['x-frame-options'];

      const rewrittenCookies = rewriteSetCookieForIframe(proxyRes.headers['set-cookie'], isHttps);
      if (rewrittenCookies) {
        outHeaders['set-cookie'] = rewrittenCookies;
      }

      if (typeof outHeaders['location'] === 'string') {
        outHeaders['location'] = normalizeLocationHeader(outHeaders['location'], hostHeader, isHttps);
      }

      res.writeHead(proxyRes.statusCode || 200, outHeaders);
      proxyRes.pipe(res);
    }
  );

  proxyReq.on('error', () => {
    if (!res.headersSent) {
      res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
      const rawDetail = bootError ? `Error: ${bootError}` : bootStage;
      const statusDetail = rawDetail
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
      res.end(`<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta http-equiv="refresh" content="3" />
  <title>Starting SkillSwap...</title>
  <style>
    body { margin:0; min-height:100vh; display:flex; align-items:center; justify-content:center;
      background:#141519; color:#fff; font-family:system-ui,-apple-system,sans-serif; }
    .card { background:#202127; border:1px solid rgba(255,255,255,0.08); border-radius:16px;
      padding:28px 32px; text-align:center; max-width:440px; }
    .tag { display:inline-block; background:rgba(255,90,121,0.16); color:#ff5a79;
      padding:4px 12px; border-radius:6px; font-size:12px; font-weight:600; margin-bottom:12px; }
  </style>
</head>
<body>
  <div class="card">
    <div class="tag">Spring Boot + Thymeleaf + H2</div>
    <h2 style="margin:0 0 8px;font-size:20px;">Starting SkillSwap...</h2>
    <p style="margin:0;color:#9ca3af;font-size:14px;">${statusDetail}</p>
  </div>
</body>
</html>`);
    }
  });

  req.pipe(proxyReq);
});

server.listen(PUBLIC_PORT, '0.0.0.0', () => {
  console.log(`[SkillSwap Proxy] Listening on http://0.0.0.0:${PUBLIC_PORT} -> Spring Boot :${SPRING_PORT} (ready=${springReady})`);
  void ensureAndStartSpringBoot();
});

function shutdown() {
  if (springProcess && !springProcess.killed) {
    springProcess.kill('SIGTERM');
  }
  server.close(() => process.exit(0));
}

process.on('SIGTERM', shutdown);
process.on('SIGINT', shutdown);
