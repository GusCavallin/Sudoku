import { useEffect, useState } from 'react';
import { useEngine } from './engine/useEngine';
import type { Puzzle } from './engine/types';
import { boardSize } from './engine/types';

export function App() {
  const { engine, kind, error } = useEngine();
  const [puzzle, setPuzzle] = useState<Puzzle | null>(null);
  const [status, setStatus] = useState('Loading the Sudoku engine…');

  useEffect(() => {
    if (!engine) return;
    const seed = Math.floor(Math.random() * 2 ** 31);
    setStatus(`Generating board with seed ${seed}…`);
    engine.generate(seed, { width: 3, height: 3 }, 'MODERATE').then(
      (p) => {
        setPuzzle(p);
        setStatus(`'${p.name}' is shown. Empty cells: ${p.emptyCells}`);
      },
      (e: Error) => setStatus(e.message),
    );
  }, [engine]);

  const size = puzzle ? boardSize(puzzle.box) : 9;

  return (
    <main className="app">
      <h1>Sudoku</h1>
      {puzzle && (
        <div className="grid" style={{ ['--size' as string]: size }}>
          {puzzle.cells.map((v, i) => (
            <div key={i} className={v ? 'cell given' : 'cell'}>
              {v || ''}
            </div>
          ))}
        </div>
      )}
      <p className="status">{error ?? status}</p>
      {kind && <p className="engine">Engine: {kind === 'wasm' ? 'WebAssembly' : 'JavaScript'}</p>}
    </main>
  );
}
