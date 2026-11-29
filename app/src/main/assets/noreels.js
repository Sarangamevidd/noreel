(function () {
  if (window.__noreelsInstalled) { if (window.__noreelsRun) window.__noreelsRun(); return; }
  window.__noreelsInstalled = true;

  var cfg = window.__NR_CFG || { hideAll: false };
  var H = 'data-nr';

  function addStyle() {
    var st = document.createElement('style');
    st.textContent = '[' + H + ']{display:none!important}';
    (document.head || document.documentElement).appendChild(st);
  }
  addStyle();

  // Climb while the parent holds only this element, so the whole wrapper is hidden without a gap.
  function wrap(e) {
    for (var i = 0; i < 6; i++) {
      var p = e.parentElement;
      if (!p || p === document.body || p.children.length !== 1) break;
      e = p;
    }
    return e;
  }
  function hide(e) { if (e) e.setAttribute(H, '1'); }

  var queued = false;
  function run() {
    queued = false;
    var p = location.pathname;

    if (/^\/reels?(\/|$)/.test(p)) { location.replace('/'); return; }

    document.querySelectorAll('a[href="/reels/"],a[href="/reels"],a[href$="/reels/"]')
      .forEach(function (a) { hide(wrap(a)); });

    if (p.indexOf('/direct') !== 0) {
      document.querySelectorAll('a[href*="/reel/"]')
        .forEach(function (a) { hide(a.closest('article') || wrap(a)); });
    }

    if (cfg.hideAll) {
      if (p === '/') {
        document.querySelectorAll('article').forEach(hide);
      } else if (p.indexOf('/explore') === 0) {
        document.querySelectorAll('a[href*="/p/"],a[href*="/reel/"]')
          .forEach(function (a) { hide(wrap(a)); });
      }
    }
  }
  window.__noreelsRun = run;

  function queue() {
    if (!queued) { queued = true; requestAnimationFrame(run); }
  }

  new MutationObserver(queue).observe(document.documentElement, { childList: true, subtree: true });
  window.addEventListener('popstate', queue);
  run();
})();
