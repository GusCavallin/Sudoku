import { useCallback, useEffect, useState } from 'react';
import { Engine } from './engine';
import type { EngineKind } from './types';

/**
 * One engine (one Web Worker) for the page. `kind` is null while it loads. `restart` stops the
 * engine, ending whatever it is doing (a call in progress rejects), and loads a fresh one.
 */
export function useEngine(): { engine: Engine | null; kind: EngineKind | null; error: string | null; restart: () => void } {
  const [engine, setEngine] = useState<Engine | null>(null);
  const [kind, setKind] = useState<EngineKind | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [run, setRun] = useState(0);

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
  }, [run]);

  const restart = useCallback(() => {
    setEngine(null);
    setKind(null);
    setRun((r) => r + 1);
  }, []);

  return { engine, kind, error, restart };
}
