import { useEffect, useState } from 'react';
import { Engine } from './engine';
import type { EngineKind } from './types';

/**
 * One engine (one Web Worker) for the page. `kind` is null while it loads.
 */
export function useEngine(): { engine: Engine | null; kind: EngineKind | null; error: string | null } {
  const [engine, setEngine] = useState<Engine | null>(null);
  const [kind, setKind] = useState<EngineKind | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const created = new Engine();
    let active = true;
    created.ready.then(
      (k) => {
        if (active) {
          setEngine(created);
          setKind(k);
        }
      },
      (e: Error) => active && setError(e.message),
    );
    return () => {
      active = false;
      created.terminate();
    };
  }, []);

  return { engine, kind, error };
}
