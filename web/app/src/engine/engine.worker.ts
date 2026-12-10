/// <reference lib="webworker" />
/**
 * Runs the game's Java engine off the page's main thread, so the page stays responsive
 * while a puzzle is generated. Loads the WebAssembly build when the browser supports it
 * (about 3× faster), otherwise the JavaScript build.
 */
import type { EngineExports, EngineKind } from './types';

export type EngineRequest =
  | { id: number; op: 'generate'; args: [seed: number, boxWidth: number, boxHeight: number, difficulty: string] }
  | { id: number; op: 'solve'; args: [cells: string, boxWidth: number, boxHeight: number] };

export type EngineResponse =
  | { type: 'ready'; engine: EngineKind }
  | { type: 'failed'; message: string }
  | { type: 'result'; id: number; json: string }
  | { type: 'crash'; id: number; message: string };

const base = new URL(import.meta.env.BASE_URL + 'engine/', self.location.origin).href;

async function loadWasm(): Promise<EngineExports> {
  const runtime = await import(/* @vite-ignore */ base + 'wasm/wasm-gc-module-runtime.js');
  const teavm = await runtime.load(base + 'wasm/sudoku.wasm');
  return teavm.exports as EngineExports;
}

async function loadJs(): Promise<EngineExports> {
  return (await import(/* @vite-ignore */ base + 'sudoku.js')) as EngineExports;
}

async function loadEngine(): Promise<{ exports: EngineExports; engine: EngineKind }> {
  try {
    return { exports: await loadWasm(), engine: 'wasm' };
  } catch (wasmError) {
    console.info('WebAssembly engine not available, using the JavaScript engine.', wasmError);
    return { exports: await loadJs(), engine: 'js' };
  }
}

const scope = self as unknown as DedicatedWorkerGlobalScope;
const loading = loadEngine();

loading.then(
  ({ engine }) => scope.postMessage({ type: 'ready', engine } satisfies EngineResponse),
  (error) => scope.postMessage({ type: 'failed', message: String(error) } satisfies EngineResponse),
);

scope.onmessage = async (event: MessageEvent<EngineRequest>) => {
  const request = event.data;
  try {
    const { exports } = await loading;
    const json = request.op === 'generate' ? exports.generate(...request.args) : exports.solve(...request.args);
    scope.postMessage({ type: 'result', id: request.id, json } satisfies EngineResponse);
  } catch (error) {
    scope.postMessage({ type: 'crash', id: request.id, message: String(error) } satisfies EngineResponse);
  }
};
