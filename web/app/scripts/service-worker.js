// The app's service worker, for offline play. The build (scripts/serviceWorkerPlugin.ts) puts
// this file at sw.js, after two lines that define VERSION and FILES (every file of the build).
/* global VERSION, FILES */

const PREFIX = 'sudoku-web-';
const CACHE = PREFIX + VERSION;

// Keep the whole app, engines included, so it opens and generates puzzles with no connection.
// A new version waits until the page asks for it (Reload) or every window of the app is closed.
self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE).then((cache) =>
      // cache: 'reload' skips the browser's HTTP cache, which could still hold the old files.
      cache.addAll(FILES.map((file) => new Request(new URL(file, self.registration.scope), { cache: 'reload' })))),
  );
});

// Drop the files of older versions.
self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys()
      .then((names) => Promise.all(names.filter((name) => name.startsWith(PREFIX) && name !== CACHE).map((name) => caches.delete(name))))
      .then(() => self.clients.claim()),
  );
});

self.addEventListener('message', (event) => {
  if (event.data && event.data.type === 'skipWaiting') self.skipWaiting();
});

// Answer from the kept files, falling back to the network for anything else.
self.addEventListener('fetch', (event) => {
  const request = event.request;
  if (request.method !== 'GET' || new URL(request.url).origin !== self.location.origin) return;
  const index = new URL('index.html', self.registration.scope).href;
  event.respondWith(
    caches.open(CACHE).then(async (cache) => {
      // ignoreVary: servers send Vary (Origin, Accept-Encoding), and the page's requests carry
      // headers the install requests did not, so a strict match would miss every kept file.
      const kept = request.mode === 'navigate'
        ? await cache.match(index, { ignoreVary: true })
        : await cache.match(request, { ignoreSearch: true, ignoreVary: true });
      return kept ?? fetch(request);
    }),
  );
});
