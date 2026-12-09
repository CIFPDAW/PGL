// Genera la documentación a partir de herramientas/plantillas.
// Solo LEE de ../Stockify y solo ESCRIBE dentro de Stockify_documentacion.
// El código nunca se teclea: cada fragmento se copia del archivo fuente.
//
// Directivas (una por línea):
//   @@F  archivo                     archivo completo
//   @@R  archivo a-b                 rango de líneas
//   @@fn archivo nombre              función (con el comentario que la precede)
//   @@de archivo :: inicio :: fin    desde la línea que contiene "inicio" hasta la que contiene "fin"
//   @@IDS archivo.xml                tabla de ids del layout
//   @@ARBOL / @@CLASES / @@LAYOUTS   inventarios automáticos
// En línea: {{archivo|texto}}  ->  `archivo:línea` de la primera línea que contiene ese texto
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const aqui = path.dirname(fileURLToPath(import.meta.url));
const salida = path.resolve(aqui, '..');
const raiz = path.resolve(salida, '..', 'Stockify');
const plantillas = path.join(aqui, 'plantillas');
let errores = 0;
const fallo = (m) => { errores++; console.error('ERROR', m); return `⚠️ ERROR DE GENERACIÓN: ${m}`; };

function listar(dir) {
  return fs.readdirSync(dir, { withFileTypes: true }).flatMap((e) => {
    if (['build', '.gradle', '.idea', '.kotlin'].includes(e.name)) return [];
    const p = path.join(dir, e.name);
    return e.isDirectory() ? listar(p) : [path.relative(raiz, p).replaceAll('\\', '/')];
  });
}
const archivos = listar(raiz);
const cache = {};
const leer = (f) => (cache[f] ??= fs.readFileSync(path.join(raiz, f), 'utf8').replaceAll('\r\n', '\n').replace(/\n$/, '').split('\n'));
function buscar(nombre) {
  const c = archivos.filter((f) => f === nombre || f.endsWith('/' + nombre));
  if (c.length === 1) return c[0];
  if (c.includes(nombre)) return nombre;
  throw new Error(`"${nombre}": ${c.length} archivos coinciden ${c}`);
}
const lenguaje = (f) => (/\.kts?$/.test(f) ? 'kotlin' : f.endsWith('.xml') ? 'xml' : f.endsWith('.toml') ? 'toml' : 'properties');
function bloque(f, a, b) {
  return `**Fuente:** \`${f}\` (líneas ${a}–${b})\n\`\`\`${lenguaje(f)}\n${leer(f).slice(a - 1, b).join('\n')}\n\`\`\``;
}
function funcion(f, nombre) {
  const l = leer(f);
  const re = new RegExp(`\\bfun (?:[A-Za-z]+\\.)?${nombre}\\(`);
  const i = l.findIndex((x) => re.test(x));
  if (i < 0) throw new Error(`función ${nombre} no está en ${f}`);
  let ini = i;
  while (ini > 0 && /^\s*(\/\/|@)/.test(l[ini - 1])) ini--;
  let par = 0, lla = 0, abierta = false, fin = i;
  for (; fin < l.length; fin++) {
    const s = l[fin].replace(/\/\/.*$/, '');
    for (const ch of s) {
      if (ch === '(') par++; else if (ch === ')') par--;
      else if (ch === '{') { lla++; abierta = true; } else if (ch === '}') lla--;
    }
    if (abierta ? lla === 0 : par === 0) break;
  }
  return [ini + 1, fin + 1];
}
function linea(f, texto, desde = 0) {
  const i = leer(f).findIndex((x, n) => n >= desde && x.includes(texto));
  if (i < 0) throw new Error(`"${texto}" no está en ${f}`);
  return i + 1;
}
function ids(f) {
  const filas = [...leer(f).join('\n').matchAll(/<([\w.]+)((?:\s+[\w:]+="[^"]*")*)\s*\/?>/g)]
    .map((m) => [m[2].match(/android:id="@\+id\/(\w+)"/)?.[1], m[1].split('.').pop()]).filter((x) => x[0]);
  return '| ID | Tipo |\n|---|---|\n' + filas.map(([i, t]) => `| \`${i}\` | \`${t}\` |`).join('\n');
}
function arbol() {
  const rel = archivos.filter((f) => !/webp$|^local\.properties$|\.jar$/.test(f)).sort();
  const out = ['Stockify/'];
  const vistos = new Set();
  for (const f of rel) {
    const p = f.split('/');
    for (let i = 0; i < p.length - 1; i++) {
      const d = p.slice(0, i + 1).join('/');
      if (!vistos.has(d)) { vistos.add(d); out.push('  '.repeat(i + 1) + p[i] + '/'); }
    }
    out.push('  '.repeat(p.length) + p.at(-1));
  }
  return '```text\n' + out.join('\n') + '\n```\n\n(Se omiten `build/`, `.gradle/`, `.idea/`, `.kotlin/`, `local.properties` y los iconos binarios `.webp`.)';
}
function clases() {
  const info = JSON.parse(fs.readFileSync(path.join(aqui, 'clases.json'), 'utf8'));
  const kt = archivos.filter((f) => /\.kt$/.test(f)).sort();
  const filas = kt.map((f) => {
    const n = path.basename(f, '.kt');
    if (!info[n]) fallo(`clases.json no describe ${n}`);
    const [tipo, resp] = info[n] ?? ['?', '?'];
    return `| \`${f.replace('app/src/main/java/dev/danoglez/stockify/', '').replace('app/src/test/java/dev/danoglez/stockify/', 'test/')}\` | ${tipo} | ${leer(f).length} | ${resp} |`;
  });
  const main = kt.filter((f) => /src\/main/.test(f)), test = kt.filter((f) => /src\/test/.test(f));
  const suma = (l) => l.reduce((s, f) => s + leer(f).length, 0);
  return '| Archivo | Tipo | Líneas | Responsabilidad |\n|---|---|---:|---|\n' + filas.join('\n') +
    `\n\n**Totales:** ${main.length} archivos Kotlin de aplicación (${suma(main)} líneas) y ${test.length} de tests (${suma(test)} líneas).`;
}
function layouts() {
  const kt = archivos.filter((f) => /src\/main.*\.kt$/.test(f));
  const filas = archivos.filter((f) => /\/layout\//.test(f)).sort().map((f) => {
    const n = path.basename(f, '.xml');
    const b = n.split('_').map((x) => x[0].toUpperCase() + x.slice(1)).join('') + 'Binding';
    const usan = kt.filter((k) => new RegExp(`\\b${b}\\s*\\.inflate`).test(leer(k).join('\n'))).map((k) => '`' + path.basename(k) + '`');
    return `| \`${n}.xml\` | ${leer(f).length} | ${usan.join(', ') || '⚠️ nadie'} | \`${b}\` |`;
  });
  return '| Layout | Líneas | Clase que lo infla | Clase de ViewBinding |\n|---|---:|---|---|\n' + filas.join('\n');
}
function expandir(t, origen) {
  return t.split('\n').map((x) => {
    try {
      let m;
      if ((m = x.match(/^@@F (\S+)$/))) { const f = buscar(m[1]); return bloque(f, 1, leer(f).length); }
      if ((m = x.match(/^@@R (\S+) (\d+)-(\d+)$/))) return bloque(buscar(m[1]), +m[2], +m[3]);
      if ((m = x.match(/^@@fn (\S+) (\w+)$/))) { const f = buscar(m[1]); return bloque(f, ...funcion(f, m[2])); }
      if ((m = x.match(/^@@de (\S+) :: (.+) :: (.+)$/))) { const f = buscar(m[1]); const a = linea(f, m[2]); return bloque(f, a, linea(f, m[3], a - 1)); }
      if ((m = x.match(/^@@IDS (\S+)$/))) return ids(buscar(m[1]));
      if (x === '@@ARBOL') return arbol();
      if (x === '@@CLASES') return clases();
      if (x === '@@LAYOUTS') return layouts();
      if (x.startsWith('@@')) throw new Error('directiva desconocida ' + x);
      return x.replace(/\{\{([^|{}]+)\|(.+?)\}\}/g, (_, a, b) => { const f = buscar(a); return `\`${path.basename(f)}:${linea(f, b)}\``; });
    } catch (e) { return fallo(`${origen}: ${e.message}`); }
  }).join('\n');
}
// 1. Copia literal de los archivos fuente relevantes
for (const f of archivos.filter((f) => (/^app\/src\/(main|test)\//.test(f) && !/mipmap|ic_launcher|keepRules/.test(f)) || /(gradle\.kts|libs\.versions\.toml|gradle\.properties|gradle-wrapper\.properties)$/.test(f))) {
  const d = path.join(salida, 'fuentes', f);
  fs.mkdirSync(path.dirname(d), { recursive: true });
  fs.copyFileSync(path.join(raiz, f), d);
}
// 2. Expansión de plantillas
for (const e of fs.readdirSync(plantillas, { recursive: true })) {
  const p = String(e);
  if (!p.endsWith('.md')) continue;
  const d = path.join(salida, p);
  fs.mkdirSync(path.dirname(d), { recursive: true });
  fs.writeFileSync(d, expandir(fs.readFileSync(path.join(plantillas, p), 'utf8').replaceAll('\r\n', '\n'), p));
}
console.log(errores ? `${errores} errores` : 'Generado sin errores');
process.exitCode = errores ? 1 : 0;
