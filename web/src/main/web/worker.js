// Runs the TeaVM-compiled Java solver and generator off the page's main thread.
import { generate, solve } from './sudoku.js';

self.onmessage = (event) => {
    const { id, op, args } = event.data;
    const result = op === 'generate' ? generate(...args) : solve(...args);
    self.postMessage({ id, result: JSON.parse(result) });
};
