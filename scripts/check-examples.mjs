import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const examples = path.join(root, 'examples');
const serverFile = path.join(root, 'src/main/language-server/server.js');
const files = [
  'secure-reverse-proxy/Caddyfile',
  'imports/Caddyfile',
  'imports/snippets/security.caddy',
  'diagnostics/Caddyfile',
  'certificates/Caddyfile',
];

const child = spawn(process.execPath, [serverFile, '--stdio'], { stdio: ['pipe', 'pipe', 'pipe'] });
let stdout = Buffer.alloc(0);
let stderr = '';
let nextId = 1;
const pending = new Map();
const diagnostics = new Map();
const diagnosticWaiters = new Map();

child.stderr.setEncoding('utf8');
child.stderr.on('data', (chunk) => { stderr += chunk; });
child.on('exit', (code, signal) => {
  if (code !== 0 && code !== null) fail(`Language server exited with ${code}${signal ? ` (${signal})` : ''}.\n${stderr}`);
});

function fail(message) {
  console.error(message);
  child.kill();
  process.exitCode = 1;
}

function send(message) {
  const json = JSON.stringify(message);
  child.stdin.write(`Content-Length: ${Buffer.byteLength(json)}\r\n\r\n${json}`);
}

function request(method, params) {
  const id = nextId++;
  send({ jsonrpc: '2.0', id, method, params });
  return new Promise((resolve, reject) => pending.set(id, { resolve, reject }));
}

function notify(method, params) {
  send({ jsonrpc: '2.0', method, params });
}

function respond(id, result) {
  send({ jsonrpc: '2.0', id, result });
}

function handle(message) {
  if (message.method === 'workspace/configuration' && message.id !== undefined) {
    const config = {
      version: '2.11.9',
      validate: { enable: true, unknownDirectives: true, ignoredDirectives: [], missingFiles: true, placeholders: true },
      tls: { profile: 'intermediate', lint: { enable: true, disabledRules: [] } },
      security: { lint: { enable: true, disabledRules: [] } },
      certificates: { diagnostics: true, expiryWarningDays: 30, allowOutsideWorkspace: false },
      completion: { enable: true },
      certView: { codeLens: false },
    };
    respond(message.id, (message.params?.items ?? []).map(() => config));
    return;
  }
  if (message.method === 'textDocument/publishDiagnostics') {
    diagnostics.set(message.params.uri, message.params.diagnostics);
    diagnosticWaiters.get(message.params.uri)?.(message.params.diagnostics);
    diagnosticWaiters.delete(message.params.uri);
    return;
  }
  if (message.id !== undefined && !message.method) {
    const waiter = pending.get(message.id);
    if (!waiter) return;
    pending.delete(message.id);
    if (message.error) waiter.reject(new Error(message.error.message));
    else waiter.resolve(message.result);
  }
}

child.stdout.on('data', (chunk) => {
  stdout = Buffer.concat([stdout, chunk]);
  while (true) {
    const headerEnd = stdout.indexOf('\r\n\r\n');
    if (headerEnd < 0) return;
    const header = stdout.subarray(0, headerEnd).toString('ascii');
    const length = Number(/Content-Length:\s*(\d+)/i.exec(header)?.[1]);
    if (!Number.isFinite(length)) return fail(`Invalid LSP header: ${header}`);
    const messageEnd = headerEnd + 4 + length;
    if (stdout.length < messageEnd) return;
    const body = stdout.subarray(headerEnd + 4, messageEnd).toString('utf8');
    stdout = stdout.subarray(messageEnd);
    handle(JSON.parse(body));
  }
});

function waitForDiagnostics(uri) {
  if (diagnostics.has(uri)) return Promise.resolve(diagnostics.get(uri));
  return new Promise((resolve, reject) => {
    diagnosticWaiters.set(uri, resolve);
    setTimeout(() => {
      diagnosticWaiters.delete(uri);
      reject(new Error(`Timed out waiting for diagnostics for ${uri}\n${stderr}`));
    }, 10_000).unref();
  });
}

async function checkSnippetArguments() {
  const uri = pathToFileURL(path.join(examples, 'snippet-arguments.Caddyfile')).href;
  const text = `(greet) {
  respond "{args.0} {args[1]}"
}
(proxy) {
  reverse_proxy {args[1:]}
}
example.com {
  import greet one two
  import greet "one two"
  import greet {args[:]}
  import {$TARGET} one
  import proxy one
}
(first) {
  respond {args[0]}
}
other.example.com {
  import first hello
}`;
  notify('textDocument/didOpen', { textDocument: { uri, languageId: 'caddyfile', version: 1, text } });
  const findings = await waitForDiagnostics(uri);
  assert.deepEqual(findings.map((d) => d.code).sort(), ['deprecated-snippet-argument', 'missing-snippet-argument']);
  const missing = findings.find((d) => d.code === 'missing-snippet-argument');
  assert.deepEqual(missing.range, { start: { line: 8, character: 9 }, end: { line: 8, character: 14 } });
  const legacy = findings.find((d) => d.code === 'deprecated-snippet-argument');
  const range = { start: { line: 1, character: 11 }, end: { line: 1, character: 19 } };
  assert.deepEqual(legacy.range, range);
  const fixes = await request('textDocument/codeAction', {
    textDocument: { uri }, range, context: { diagnostics: [legacy] },
  });
  assert.deepEqual(fixes.map((fix) => fix.edit.changes[uri]), [[{ range, newText: '{args[0]}' }]]);
  notify('textDocument/didClose', { textDocument: { uri } });
  console.log('Checked local snippet argument diagnostics and migration edit');
}

async function checkClientAuth() {
  const uri = pathToFileURL(path.join(examples, 'client-auth.Caddyfile')).href;
  const text = `example.com {
  tls {
    client_auth {
      mode request
    }
  }
  respond ok
}
example.com:443 {
  tls {
    client_auth {
      mode require_and_verify
    }
  }
  respond ok
}
*.example.org {
  tls {
    client_auth {
      mode require_and_verify
    }
  }
  respond ok
}
public.example.org {
  respond ok
}`;
  notify('textDocument/didOpen', { textDocument: { uri, languageId: 'caddyfile', version: 1, text } });
  const findings = await waitForDiagnostics(uri);
  assert.deepEqual(findings.map((d) => d.code).sort(), ['client-auth-conflict', 'sec-client-auth-not-inherited']);
  assert.equal(findings.find((d) => d.code === 'client-auth-conflict').range.start.line, 10);
  assert.equal(findings.find((d) => d.code === 'sec-client-auth-not-inherited').range.start.line, 24);
  notify('textDocument/didClose', { textDocument: { uri } });
  console.log('Checked client_auth conflict and wildcard inheritance diagnostics');
}

async function checkMultilineAddresses() {
  const uri = pathToFileURL(path.join(examples, 'multiline-addresses.Caddyfile')).href;
  const text = `localhost:8082,
example.org,
www.example.org {
  respond ok
}
example.net {
  reverse_proxi app:80
}`;
  notify('textDocument/didOpen', { textDocument: { uri, languageId: 'caddyfile', version: 1, text } });
  const findings = await waitForDiagnostics(uri);
  assert.deepEqual(findings.map((d) => d.code), ['unknown-directive']);
  assert.equal(findings[0].range.start.line, 6);
  notify('textDocument/didClose', { textDocument: { uri } });
  console.log('Checked a site address list continued after a trailing comma');
}

async function checkEnvironmentSitesAndNestedNot() {
  const uri = pathToFileURL(path.join(examples, 'frankenphp.Caddyfile')).href;
  const text = `{
  frankenphp
}

{$CADDY_EXTRA_CONFIG}

{$SERVER_NAME:localhost} {
  @spa {
    not file {
      try_files {path} {path}/
    }
  }
  rewrite @spa /index.php
  php_server
  reverse_proxi app:80
}`;
  notify('textDocument/didOpen', { textDocument: { uri, languageId: 'caddyfile', version: 1, text } });
  const findings = await waitForDiagnostics(uri);
  assert.deepEqual(findings.map((d) => d.code), ['unknown-directive']);
  assert.equal(findings[0].range.start.line, 14);
  notify('textDocument/didClose', { textDocument: { uri } });
  console.log('Checked a {$SERVER_NAME} site, not file { try_files } and FrankenPHP directives');
}

async function checkRejectedConfigs() {
  const uri = pathToFileURL(path.join(examples, 'rejected.Caddyfile')).href;
  const text = `{
  email
}

:8080 {
  handle /a/* /b/* {
    reverse_proxy localhost:9000/api
  }
  handle /c { respond ok }
  reverse_proxy http://a https://b {
    lb_policy roundrobin
    health_interval 10
  }
}

:8081 {
  @paths path /a/* /b/*
  handle @paths {
    reverse_proxy unix//run/app.sock
  }
  reverse_proxy http://a http://b {
    lb_policy round_robin
    health_interval 10s
  }
}`;
  notify('textDocument/didOpen', { textDocument: { uri, languageId: 'caddyfile', version: 1, text } });
  const findings = (await waitForDiagnostics(uri)).map((d) => `${d.range.start.line + 1} ${d.code}`);
  assert.deepEqual(findings.sort(), [
    '10 invalid-upstream',
    '11 unknown-module',
    '12 invalid-argument',
    '2 missing-argument',
    '6 invalid-argument',
    '7 invalid-upstream',
    '9 syntax',
  ]);
  notify('textDocument/didClose', { textDocument: { uri } });
  console.log('Checked configurations that Caddy rejects or answers with 502');
}

async function checkGlobalOptionsPosition() {
  const snippet = '(compressed) {\n  encode gzip\n}\n';
  const globals = '{\n  email admin@example.com\n}\n';
  const site = 'example.com {\n  import compressed\n}\n';
  for (const [name, text, wanted] of [
    ['after-snippet', snippet + globals + site, []],
    ['after-site', snippet + site + globals, ['7 global-options-not-first']],
  ]) {
    const uri = pathToFileURL(path.join(examples, `${name}.Caddyfile`)).href;
    notify('textDocument/didOpen', { textDocument: { uri, languageId: 'caddyfile', version: 1, text } });
    const findings = (await waitForDiagnostics(uri)).map((d) => `${d.range.start.line + 1} ${d.code}`);
    assert.deepEqual(findings, wanted);
    notify('textDocument/didClose', { textDocument: { uri } });
  }
  console.log('Checked the global options block after a snippet and after a site');
}

async function checkUnreadablePaths() {
  // Permissions do not restrict root, and Windows ignores the mode bits chmod sets.
  if (process.platform === 'win32' || process.getuid?.() === 0) return;
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'caddy-locked-'));
  const locked = path.join(dir, 'private');
  fs.mkdirSync(locked);
  fs.chmodSync(locked, 0o000);
  try {
    const uri = pathToFileURL(path.join(examples, 'unreadable.Caddyfile')).href;
    const text = `import ${locked}/sites/app.caddy\n\nexample.com {\n  tls ${locked}/site.crt ${locked}/site.key\n}\n`;
    notify('textDocument/didOpen', { textDocument: { uri, languageId: 'caddyfile', version: 1, text } });
    const findings = await waitForDiagnostics(uri);
    assert.deepEqual(findings.map((d) => d.code), ['missing-import', 'missing-certificate', 'missing-certificate']);
    notify('textDocument/didClose', { textDocument: { uri } });
  } finally {
    fs.chmodSync(locked, 0o700);
    fs.rmSync(dir, { recursive: true, force: true });
  }
  console.log('Checked that paths below an unreadable directory count as missing');
}

function expected(text) {
  return [...text.matchAll(/# EXPECT:\s*([^\n]+)/g)]
    .flatMap((match) => match[1].trim().split(/\s+/))
    .sort();
}

try {
  const rootUri = pathToFileURL(`${examples}${path.sep}`).href;
  await request('initialize', {
    processId: process.pid,
    rootUri,
    capabilities: { workspace: { configuration: true, workspaceFolders: true } },
    workspaceFolders: [{ uri: rootUri, name: 'examples' }],
  });
  notify('initialized', {});

  for (const relative of files) {
    const file = path.join(examples, relative);
    const uri = pathToFileURL(file).href;
    const text = fs.readFileSync(file, 'utf8');
    notify('textDocument/didOpen', { textDocument: { uri, languageId: 'caddyfile', version: 1, text } });
    const actual = (await waitForDiagnostics(uri)).map((item) => String(item.code)).sort();
    const wanted = expected(text);
    if (JSON.stringify(actual) !== JSON.stringify(wanted)) {
      throw new Error(`${relative}: expected ${JSON.stringify(wanted)}, got ${JSON.stringify(actual)}`);
    }
    notify('textDocument/didClose', { textDocument: { uri } });
    console.log(`Checked ${relative}: ${actual.length ? actual.join(', ') : 'no diagnostics'}`);
  }

  await checkSnippetArguments();
  await checkClientAuth();
  await checkMultilineAddresses();
  await checkEnvironmentSitesAndNestedNot();
  await checkRejectedConfigs();
  await checkGlobalOptionsPosition();
  await checkUnreadablePaths();
  await request('shutdown', null);
  notify('exit');
  child.stdin.end();
} catch (error) {
  fail(error.stack ?? String(error));
}
