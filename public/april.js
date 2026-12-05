/* 愚人节彩蛋：让界面元素掉下去。默认只在 4 月 1 日首次打开时触发；
   ?april=1 可强制（供测试）。 */
(function () {
  'use strict';
  var params = new URLSearchParams(location.search);
  var forced = params.get('april') === '1';
  var now = new Date();
  var isDay = now.getMonth() === 3 && now.getDate() === 1;
  if (!forced && !isDay) return;
  var key = 'mc-motd:april:' + now.getFullYear();
  if (!forced) {
    try {
      if (localStorage.getItem(key)) return;
      localStorage.setItem(key, '1');
    } catch (e) { /* 储存不可用也照玩 */ }
  }

  var SELECTOR = [
    '.brand', '.actions > *', '.field', '.edition', '#submit',
    '.history', '.chip', '.empty-title', '.empty-sub', '.example',
    '.tile', '.panel', '.facts', '.fact', 'h1', 'h2', '.foot', '.foot a', '.foot code'
  ].join(',');

  function start() {
    var els = Array.prototype.slice.call(document.querySelectorAll(SELECTOR));
    var bodies = [];
    els.forEach(function (el) {
      var r = el.getBoundingClientRect();
      if (r.width < 8 || r.height < 8) return;
      var holder = document.createElement('div');
      holder.style.cssText = 'width:' + r.width + 'px;height:' + r.height + 'px;pointer-events:none;';
      el.parentNode.insertBefore(holder, el);
      el.style.cssText += ';position:fixed;left:' + r.left + 'px;top:' + r.top +
        'px;width:' + r.width + 'px;margin:0;z-index:20;pointer-events:none;transform-origin:50% 50%;';
      bodies.push({
        el: el, x: r.left, y: r.top, w: r.width, h: r.height,
        vx: (Math.random() - 0.5) * 2.4, vy: -Math.random() * 1.5,
        rot: 0, vr: (Math.random() - 0.5) * 0.16
      });
    });
    if (!bodies.length) return;

    var lastX = window.screenX, lastY = window.screenY;
    var last = performance.now();
    var G = 2400;

    function frame(t) {
      var dt = Math.min(0.05, (t - last) / 1000) || 0.016;
      last = t;
      var dx = window.screenX - lastX, dy = window.screenY - lastY;
      lastX = window.screenX; lastY = window.screenY;
      var vh = window.innerHeight, vw = window.innerWidth;

      bodies.forEach(function (b) {
        b.vy += G * dt;
        b.x += b.vx - dx * 0.9;
        b.y += b.vy - dy * 0.9;
        b.rot += b.vr;
        if (b.y + b.h > vh) {
          b.y = vh - b.h;
          if (b.vy > 0) b.vy = -b.vy * 0.42;
          b.vx *= 0.92;
          b.vr *= 0.86;
        }
        if (b.x < 0) { b.x = 0; b.vx = Math.abs(b.vx) * 0.6; }
        if (b.x + b.w > vw) { b.x = vw - b.w; b.vx = -Math.abs(b.vx) * 0.6; }
        if (Math.abs(b.vx) < 0.02) b.vx = 0;
        b.el.style.transform = 'translate3d(' + (b.x - parseFloat(b.el.style.left)) + 'px,' +
          (b.y - parseFloat(b.el.style.top)) + 'px,0) rotate(' + b.rot.toFixed(3) + 'rad)';
      });
      requestAnimationFrame(frame);
    }
    requestAnimationFrame(frame);
  }

  if (document.readyState === 'complete') setTimeout(start, 600);
  else window.addEventListener('load', function () { setTimeout(start, 600); });
})();
