// Compara los diagramas de docs/arquitectura con el código.
//   1. c4.md (nivel 3, componentes) contra el diagrama que genera Spring Modulith (components.puml)
//   2. flujo-*.md: cada mensaje a un módulo debe existir en su puerta (paquete raíz), salvo si dice "propuesta"
// Uso (desde la raíz del repositorio):
//   cd backend; ./mvnw test -Dtest=ModularidadTest; cd ..
//   node scripts/revisar-diagramas.mjs
import { readFileSync, readdirSync, existsSync } from 'node:fs';
import { join } from 'node:path';

const PUML = 'backend/target/spring-modulith-docs/components.puml';
const MODULOS = 'backend/src/main/java/com/nexoshop';

const normal = (s) => s.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase().trim();
// Con core.autocrlf, en Windows los .md llegan con CRLF
const bloques = (md) => [...md.replace(/\r\n/g, '\n').matchAll(/```mermaid\n([\s\S]*?)```/g)].map((m) => m[1]);

if (!existsSync(PUML)) {
  console.error(`Falta ${PUML}: ejecuta antes ./mvnw test -Dtest=ModularidadTest (desde backend/)`);
  process.exit(2);
}

let diferencias = 0;
const mal = (texto) => { diferencias++; console.log(`  ✗ ${texto}`); };

// ── 1. Componentes ──────────────────────────────────────────────
console.log('Componentes · c4.md contra components.puml (Spring Modulith)');
const c4 = bloques(readFileSync('docs/arquitectura/c4.md', 'utf8')).find((b) => b.trim().startsWith('C4Component'));
const nombres = {};
for (const m of c4.matchAll(/Component\(\s*(\w+)\s*,\s*"([^"]+)"/g)) nombres[m[1]] = normal(m[2]);
const enDiagrama = new Set(
  [...c4.matchAll(/Rel\(\s*(\w+)\s*,\s*(\w+)/g)]
    .filter((m) => nombres[m[1]] && nombres[m[2]])
    .map((m) => `${nombres[m[1]]} → ${nombres[m[2]]}`),
);

const puml = readFileSync(PUML, 'utf8');
const enCodigo = new Set(
  [...puml.matchAll(/Rel\([\w.]*\.(\w+),\s*[\w.]*\.(\w+),/g)].map((m) => `${normal(m[1])} → ${normal(m[2])}`),
);

const modulosPuml = new Set([...puml.matchAll(/Component\([\w.]*\.(\w+),/g)].map((m) => normal(m[1])));
for (const n of Object.values(nombres)) if (!modulosPuml.has(n)) mal(`${n}: módulo en el diagrama, no en el código`);
for (const n of modulosPuml) if (!Object.values(nombres).includes(n)) mal(`${n}: módulo en el código, no en el diagrama`);
for (const r of enDiagrama) if (!enCodigo.has(r)) mal(`${r}: está en el diagrama, no en el código`);
for (const r of enCodigo) if (!enDiagrama.has(r)) mal(`${r}: está en el código, no en el diagrama`);
const comunes = [...enDiagrama].filter((r) => enCodigo.has(r));
if (comunes.length) console.log(`  ✓ ${comunes.join(' · ')}`);

// ── 2. Flujos (flujo-*.md) ──────────────────────────────────────
const modulos = readdirSync(MODULOS, { withFileTypes: true }).filter((d) => d.isDirectory()).map((d) => d.name);
const puerta = (modulo) => {
  const dir = join(MODULOS, modulo);
  const metodos = new Set();
  for (const f of readdirSync(dir).filter((f) => f.endsWith('.java'))) {
    for (const m of readFileSync(join(dir, f), 'utf8').matchAll(/public\s+[\w<>, ]+\s+(\w+)\s*\(/g)) metodos.add(m[1]);
  }
  return metodos;
};

for (const archivo of readdirSync('docs/arquitectura').filter((f) => /^flujo-.*\.md$/.test(f))) {
  console.log(`Flujo · ${archivo} contra las puertas de los módulos`);
  for (const sec of bloques(readFileSync(join('docs/arquitectura', archivo), 'utf8')).filter((b) => b.trim().startsWith('sequenceDiagram'))) {
    const alias = {};
    for (const m of sec.matchAll(/^\s*(?:participant|actor)\s+(\w+)(?:\s+as\s+(.+))?$/gm)) alias[m[1]] = normal(m[2] ?? m[1]);
    for (const m of sec.matchAll(/^\s*\w+\s*-[->)x]+\s*(\w+)\s*:\s*(\w+)\((.*)$/gm)) {
      const modulo = alias[m[1]];
      if (!modulos.includes(modulo)) continue;
      if (puerta(modulo).has(m[2])) console.log(`  ✓ ${modulo}.${m[2]}()`);
      // Lo que todavía no existe se marca en el mensaje como "propuesta"
      else if (m[3].includes('propuesta')) console.log(`  · ${modulo}.${m[2]}(): propuesta, aún no existe`);
      else mal(`${modulo}.${m[2]}(): no existe en la puerta de ${modulo}`);
    }
  }
}

console.log(diferencias ? `${diferencias} diferencias: el mapa no coincide con el código` : 'Sin diferencias: el mapa coincide con el código');
process.exit(diferencias ? 1 : 0);
