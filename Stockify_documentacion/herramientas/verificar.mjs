// Comprueba la documentación contra el código real y escribe verificacion.md.
// Solo LEE de ../Stockify. Lo único que se normaliza son los finales de línea (CRLF/LF).
import fs from 'node:fs';
import path from 'node:path';
import { execSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const salida = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const raiz = path.resolve(salida, '..', 'Stockify');
const todo = (dir, omitir) => fs.readdirSync(dir, { withFileTypes: true }).flatMap((e) =>
  omitir.includes(e.name) ? [] : e.isDirectory() ? todo(path.join(dir, e.name), omitir) : [path.join(dir, e.name)]);
const norm = (s) => s.replaceAll('\r\n', '\n');
const rel = (p, b) => path.relative(b, p).replaceAll('\\', '/');

const docs = todo(salida, ['fuentes', 'herramientas']).filter((p) => p.endsWith('.md') && path.basename(p) !== 'verificacion.md');
const filas = [], sinFuente = [], noExisten = new Map();

// Todo el texto del proyecto, para comprobar los identificadores citados
const proyecto = todo(raiz, ['build', '.gradle', '.idea', '.kotlin']);
const texto = proyecto.filter((p) => /\.(kt|kts|xml|toml|properties|keep)$/.test(p)).map((p) => norm(fs.readFileSync(p, 'utf8'))).join('\n');
const palabras = new Set(texto.match(/\w+/g));
for (const p of proyecto) for (const t of rel(p, raiz).match(/\w+/g) ?? []) palabras.add(t);
// Clases que genera ViewBinding a partir del nombre del layout
for (const p of proyecto.filter((p) => /[\\/]layout[\\/]/.test(p)))
  palabras.add(path.basename(p, '.xml').split('_').map((x) => x[0].toUpperCase() + x.slice(1)).join('') + 'Binding');
const externos = new Set(fs.readFileSync(path.join(salida, 'herramientas', 'externos.txt'), 'utf8').split(/\s+/));

let citas = 0, fragmentos = 0;
for (const d of docs) {
  const l = norm(fs.readFileSync(d, 'utf8')).split('\n');
  const doc = rel(d, salida);
  for (let i = 0; i < l.length; i++) {
    const m = l[i].match(/^\*\*Fuente:\*\* `([^`]+)` \(líneas (\d+)–(\d+)\)$/);
    if (/^\*\*Fuente:\*\*/.test(l[i]) && !m) filas.push([doc, l[i], '', 'FALLO: formato']);
    const valla = l[i].match(/^```(\w*)$/);
    if (valla) {
      let j = i + 1;
      while (j < l.length && l[j] !== '```') j++;
      const cuerpo = l.slice(i + 1, j).join('\n');
      const f = l[i - 1]?.match(/^\*\*Fuente:\*\* `([^`]+)` \(líneas (\d+)–(\d+)\)$/);
      if (f) {
        fragmentos++;
        const p = path.join(raiz, f[1]);
        let r = 'FALLO: no existe el archivo';
        if (fs.existsSync(p)) {
          const real = norm(fs.readFileSync(p, 'utf8')).split('\n').slice(+f[2] - 1, +f[3]).join('\n');
          r = real === cuerpo ? 'OK' : 'FALLO: no coincide';
        }
        filas.push([doc, f[1], `${f[2]}–${f[3]}`, r]);
      } else if (!['mermaid', 'text', 'powershell'].includes(valla[1])) sinFuente.push(`${doc}:${i + 1}`);
      i = j;
      continue;
    }
    if (l[i].startsWith('**Fuente:**')) continue;
    for (const c of l[i].matchAll(/`([^`]+)`/g)) {
      // archivo:línea
      const ref = c[1].match(/^([\w.]+\.(?:kt|xml|kts|toml)):(\d+)(?:–(\d+))?$/);
      if (ref) {
        citas++;
        const p = proyecto.find((x) => path.basename(x) === ref[1]);
        const n = p ? norm(fs.readFileSync(p, 'utf8')).split('\n').length : 0;
        if (+(ref[3] ?? ref[2]) > n) noExisten.set(`${doc}: ${c[1]}`, 'línea o archivo inexistente');
        continue;
      }
      if (/^cap_\d/.test(c[1])) continue;
      if (c[1].includes('/') && fs.existsSync(path.join(salida, c[1]))) continue;
      for (const t of c[1].match(/[A-Za-z_]\w{2,}/g) ?? []) {
        citas++;
        if (!palabras.has(t) && !externos.has(t) && !externos.has(c[1]) && !fs.existsSync(path.join(salida, c[1])))
          noExisten.set(`${doc}: \`${c[1]}\` → ${t}`, 'no aparece en el proyecto');
      }
    }
  }
}
// Copias de fuentes/ idénticas byte a byte
const copias = todo(path.join(salida, 'fuentes'), []);
const distintas = copias.filter((p) => !fs.readFileSync(p).equals(fs.readFileSync(path.join(raiz, rel(p, path.join(salida, 'fuentes'))))));
const git = (c) => execSync('git ' + c, { cwd: raiz, encoding: 'utf8' }).trim();
const ok = filas.filter((f) => f[3] === 'OK').length;
// Huella y fecha de los archivos del proyecto: ninguno debe ser posterior a la carpeta de salida
const inicio = fs.statSync(salida).birthtimeMs;
const tocados = proyecto.filter((p) => fs.statSync(p).mtimeMs > inicio);

fs.writeFileSync(path.join(salida, 'verificacion.md'), `# Verificación

Generado por \`herramientas/verificar.mjs\`. Se compara cada bloque **Fuente** con el archivo real y sus líneas exactas (solo se igualan los finales de línea CRLF/LF).

| Comprobación | Resultado |
|---|---|
| Fragmentos comprobados | ${fragmentos} |
| Fragmentos OK | ${ok} |
| Fragmentos con FALLO | ${filas.length - ok} |
| Bloques de código sin Fuente | ${sinFuente.length} |
| Copias en fuentes/ | ${copias.length}, ${distintas.length} distintas del original |
| Identificadores y referencias citados | ${citas}, ${noExisten.size} no encontrados |
| Archivos del proyecto modificados desde que se creó esta carpeta | ${tocados.length} |

${sinFuente.map((x) => '- Sin fuente: ' + x).join('\n')}
${[...noExisten].map(([k, v]) => `- ${k} (${v})`).join('\n')}
${tocados.map((x) => '- Modificado: ' + rel(x, raiz)).join('\n')}

## Estado de Git

HEAD ${git('rev-parse HEAD')}, rama ${git('rev-parse --abbrev-ref HEAD')}.

\`\`\`text
${execSync('git status --short', { cwd: path.dirname(raiz), encoding: 'utf8' }).trimEnd()}
\`\`\`

La carpeta Stockify está sin seguimiento en Git, así que \`git status\` por sí solo no detectaría un cambio dentro de ella. Por eso se comprueba además la fecha de modificación de todos sus archivos.

## Detalle por fragmento

| # | Documento | Archivo | Líneas | Resultado |
|---:|---|---|---|---|
${filas.map((f, i) => `| ${i + 1} | ${f[0]} | ${f[1]} | ${f[2]} | ${f[3]} |`).join('\n')}
`);
console.log({ fragmentos, ok, fallos: filas.length - ok, sinFuente, noExisten: [...noExisten.keys()], copias: copias.length, distintas: distintas.length, tocados });
