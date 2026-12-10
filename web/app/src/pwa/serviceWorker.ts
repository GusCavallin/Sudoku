/**
 * Offline play: registers the service worker that the production build writes (sw.js), and tells
 * the page when a new version has been downloaded. Does nothing on the dev server.
 */

/** Called with a function that switches to the new version and reloads the page. */
export type OnUpdate = (applyUpdate: () => void) => void;

let started = false;

export function registerServiceWorker(onUpdate: OnUpdate): void {
  if (started || !import.meta.env.PROD || !('serviceWorker' in navigator)) return;
  started = true;
  const base = import.meta.env.BASE_URL;

  // After the page has loaded, so the first visit downloads the app before the offline copy.
  const register = async () => {
    let registration: ServiceWorkerRegistration;
    try {
      registration = await navigator.serviceWorker.register(`${base}sw.js`, { scope: base });
    } catch (e) {
      console.info('Offline play is not available.', e);
      return;
    }

    const offer = (waiting: ServiceWorker) => onUpdate(() => {
      // Reload once the new version has taken over.
      let reloaded = false;
      navigator.serviceWorker.addEventListener('controllerchange', () => {
        if (!reloaded) {
          reloaded = true;
          window.location.reload();
        }
      });
      waiting.postMessage({ type: 'skipWaiting' });
    });

    // The first install is not an update: only offer one when a version is already running.
    if (registration.waiting && navigator.serviceWorker.controller) offer(registration.waiting);
    registration.addEventListener('updatefound', () => {
      const installing = registration.installing;
      installing?.addEventListener('statechange', () => {
        if (installing.state === 'installed' && navigator.serviceWorker.controller) offer(installing);
      });
    });

    // An installed app can stay open for days: look for a new version whenever it comes back.
    document.addEventListener('visibilitychange', () => {
      if (document.visibilityState === 'visible') registration.update().catch(() => {});
    });
  };
  if (document.readyState === 'complete') void register();
  else window.addEventListener('load', () => void register(), { once: true });
}
