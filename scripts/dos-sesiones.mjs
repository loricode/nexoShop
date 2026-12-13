// Lección 31 · Dos (o más) sesiones de psql contra la base de desarrollo, intercaladas paso a paso.
// Uso (desde la raíz, con la base arriba):  node scripts/dos-sesiones.mjs db/pruebas/carrera-leer-y-guardar.txt
//
// Formato del guion, una línea por paso:
//   C< db/pruebas/preparar.sql   la sesión C ejecuta un archivo (ruta desde la carpeta actual)
//   A  BEGIN;            la sesión A ejecuta y se espera su respuesta
//   B& UPDATE …;         con &, no se espera: la sesión B puede quedar bloqueada esperando un candado
//   pausa 1500           milisegundos antes del siguiente paso (entre pasos: 400)
//   # comentario
// Al final imprime cada paso con su sesión, su respuesta y cuánto esperó.
import { spawn } from 'node:child_process';
import { readFileSync } from 'node:fs';

const CONTENEDOR = process.env.NEXOSHOP_DB ?? 'nexoshop-db-1';
const MARCA = '__FIN__';
const ENTRE_PASOS = 400;

const pasos = [];
for (const linea of readFileSync(process.argv[2], 'utf8').split(/\r?\n/)) {
  const l = linea.trim();
  if (!l || l.startsWith('#')) continue;
  const pausa = l.match(/^pausa\s+(\d+)$/);
  if (pausa) { pasos.at(-1).pausa = Number(pausa[1]); continue; }
  const archivo = l.match(/^([A-Z])<\s+(.+)$/);
  if (archivo) { pasos.push({ s: archivo[1], espera: true, sql: readFileSync(archivo[2], 'utf8'), archivo: archivo[2] }); continue; }
  const paso = l.match(/^([A-Z])(&?)\s+(.+)$/);
  if (!paso) throw new Error(`Línea no válida: ${l}`);
  pasos.push({ s: paso[1], espera: paso[2] !== '&', sql: paso[3] });
}

const sesiones = {};
function sesion(nombre) {
  if (sesiones[nombre]) return sesiones[nombre];
  // 2>&1 dentro del contenedor: así cada error llega en orden, junto a su sentencia
  const p = spawn('docker', ['exec', '-i', CONTENEDOR, 'sh', '-c', 'psql -X -U nexoshop -d nexoshop -P pager=off 2>&1'],
    { stdio: ['pipe', 'pipe', 'pipe'] });
  const s = { p, buf: '', cola: [] };
  const alLlegar = (d) => {
    s.buf += d.toString();
    let i;
    while ((i = s.buf.indexOf(MARCA)) >= 0) {
      const respuesta = s.buf.slice(0, i).replace(/\s+$/, '');
      s.buf = s.buf.slice(i + MARCA.length).replace(/^\r?\n/, '');
      s.cola.shift()?.(respuesta);
    }
  };
  p.stdout.on('data', alLlegar);
  p.stderr.on('data', alLlegar);
  return (sesiones[nombre] = s);
}

const t0 = Date.now();
const seg = (ms) => (ms / 1000).toFixed(1);
const dormir = (ms) => new Promise((ok) => setTimeout(ok, ms));
const pendientes = [];
for (const paso of pasos) {
  const s = sesion(paso.s);
  const inicio = Date.now();
  paso.inicio = seg(inicio - t0);
  const listo = new Promise((ok) => s.cola.push((respuesta) => {
    paso.respuesta = respuesta;
    paso.espero = (Date.now() - inicio) / 1000;
    ok();
  }));
  pendientes.push(listo);
  s.p.stdin.write(`${paso.sql}\n\\echo ${MARCA}\n`);
  if (paso.espera) await Promise.race([listo, dormir(15000)]);
  await dormir(paso.pausa ?? ENTRE_PASOS);
}
await Promise.all(pendientes);
for (const s of Object.values(sesiones)) s.p.stdin.end();

for (const paso of pasos) {
  const espera = paso.espero >= 0.5 ? `   ⏳ esperó ${paso.espero.toFixed(1)} s` : '';
  console.log(`[${paso.inicio.padStart(4)} s] ${paso.s}=> ${paso.archivo ? `\\i ${paso.archivo}` : paso.sql}${espera}`);
  if (paso.respuesta) console.log(paso.respuesta.split('\n').map((l) => `          ${l}`).join('\n'));
}
