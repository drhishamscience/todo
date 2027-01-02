/* قايمة المهام — service worker
   بيخزن هيكل الصفحة (index.html + الأيقونات) عشان تفتح من غير نت.
   بيانات المهام والرسايل بتيجي من الشبكة دايمًا — مش بتتخزن هنا. */
const CACHE = 'loop-shell-v5';
const SHELL = [
  './',
  './index.html',
  './favicon-32.png',
  './favicon-48.png',
  './manifest.webmanifest',
  './icon-192.png',
  './icon-512.png',
  './icon-maskable-512.png',
  './apple-touch-icon.png'
];
const SHELL_PATHS = new Set(SHELL.map(function (p) { return new URL(p, self.location).pathname; }));

self.addEventListener('install', function (event) {
  event.waitUntil(
    caches.open(CACHE).then(function (cache) {
      return Promise.all(SHELL.map(function (url) {
        return cache.add(new Request(url, { cache: 'reload' })).catch(function () { return null; });
      }));
    }).then(function () { return self.skipWaiting(); })
  );
});

self.addEventListener('activate', function (event) {
  event.waitUntil(
    caches.keys().then(function (keys) {
      return Promise.all(keys.filter(function (k) { return k !== CACHE; })
        .map(function (k) { return caches.delete(k); }));
    }).then(function () { return self.clients.claim(); })
  );
});

self.addEventListener('fetch', function (event) {
  const req = event.request;
  if (req.method !== 'GET') return;

  let url;
  try { url = new URL(req.url); } catch (e) { return; }

  // بيانات المهام/الشات على سيرفر تاني: شبكة بس، من غير كاش
  if (url.origin !== self.location.origin) return;

  // مفيش تدخل في أي حاجة برّه هيكل الصفحة
  if (!SHELL_PATHS.has(url.pathname)) return;

  event.respondWith(
    fetch(req).then(function (res) {
      if (res && res.ok) {
        const copy = res.clone();
        caches.open(CACHE).then(function (c) { c.put(req, copy); }).catch(function () {});
      }
      return res;
    }).catch(function () {
      return caches.match(req).then(function (hit) {
        return hit || caches.match('./index.html') || caches.match('./');
      });
    })
  );
});
