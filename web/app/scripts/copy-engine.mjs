// Copies the TeaVM-compiled engine from the Maven build (web/target/web) into
// public/engine, where the app's worker loads it. Build the engine first:
//   mvn -pl web -am package        (from the project folder)
import { copyFileSync, existsSync, mkdirSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const app = join(dirname(fileURLToPath(import.meta.url)), '..');
const from = join(app, '..', 'target', 'web');
const to = join(app, 'public', 'engine');

const files = ['sudoku.js', 'wasm/sudoku.wasm', 'wasm/wasm-gc-module-runtime.js'];

const missing = files.filter((file) => !existsSync(join(from, file)));
if (missing.length > 0) {
  console.error(`The engine has not been built yet (missing: ${missing.join(', ')}).`);
  console.error('Build it first, from the project folder:  mvn -pl web -am package');
  process.exit(1);
}

for (const file of files) {
  mkdirSync(dirname(join(to, file)), { recursive: true });
  copyFileSync(join(from, file), join(to, file));
}
console.log(`Engine copied to public/engine (${files.length} files).`);
