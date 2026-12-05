/* 愚人节彩蛋：界面元素掉下来，可以拖、会互相碰撞，但仍能正常点击输入。
   默认只在 4 月 1 日首次打开时触发；?april=1 可强制（供测试）。 */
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
    } catch (e) { /* 忽略 */ }
  }

  var SELECTOR = [
    '.brand', '.actions > *', '.field', '.edition', '#submit',
    '.history', '.chip', '#output .tile', '#output .panel', '.facts', '.fact',
    '.empty-title', '.empty-sub', '.example', 'h1', '.foot', '.foot a', '.foot code'
  ].join(',');

  var bodies = [];
  var G = 1100;
  var dragging = null;
  var frozen = false;

  function start() {
    var els = Array.prototype.slice.call(document.querySelectorAll(SELECTOR));
    els.forEach(function (el) {
      var r = el.getBoundingClientRect();
      if (r.width < 6 || r.height < 6) return;
      var holder = document.createElement('div');
      holder.style.cssText = 'width:' + r.width + 'px;height:' + r.height + 'px;pointer-events:none;';
      el.parentNode.insertBefore(holder, el);
      el.style.cssText += ';position:fixed;left:' + r.left + 'px;top:' + r.top +
        'px;width:' + r.width + 'px;margin:0;z-index:20;transform-origin:50% 50%;' +
        'touch-action:none;user-select:none;';
      var b = {
        el: el, x: r.left, y: r.top, w: r.width, h: r.height,
        vx: (Math.random() - 0.5) * 2.2, vy: -Math.random() * 1.2,
        rot: 0, vr: (Math.random() - 0.5) * 0.05
      };
      bodies.push(b);
      attachDrag(b);
    });
    if (!bodies.length) return;
    var lastX = window.screenX, lastY = window.screenY, last = performance.now();

    function frame(t) {
      var dt = Math.min(0.045, (t - last) / 1000) || 0.016;
      last = t;
      var dx = window.screenX - lastX, dy = window.screenY - lastY;
      lastX = window.screenX; lastY = window.screenY;
      var vw = window.innerWidth, vh = window.innerHeight;

      bodies.forEach(function (b) {
        if (b === dragging) return;
        b.vy += G * dt;
        b.x += (b.vx - dx * 0.9);
        b.y += (b.vy - dy * 0.9);
        if (b.y + b.h > vh) {
          b.y = vh - b.h;
          if (b.vy > 0) b.vy = -b.vy * 0.38;
          b.vx *= 0.9;
          if (Math.abs(b.vy) < 24) b.vy = 0;
        }
        if (b.y < 0) { b.y = 0; if (b.vy < 0) b.vy = -b.vy * 0.3; }
        if (b.x < 0) { b.x = 0; b.vx = Math.abs(b.vx) * 0.55; }
        if (b.x + b.w > vw) { b.x = vw - b.w; b.vx = -Math.abs(b.vx) * 0.55; }
        if (Math.abs(b.vx) < 0.05) b.vx = 0;
        b.rot += b.vr;
        b.vr *= 0.985;
        var grounded = b.y + b.h > vh - 1.5 && Math.abs(b.vy) < 6;
        if (grounded) {
          b.vr *= 0.85;
          b.rot += (0 - b.rot) * 0.12;   // 落地后慢慢摆正，文字恢复可读
        }
      });

      // 两两碰撞（AABB 近似，按重叠较小的轴分离）
      for (var i = 0; i < bodies.length; i += 1) {
        for (var j = i + 1; j < bodies.length; j += 1) {
          resolve(bodies[i], bodies[j]);
        }
      }

      bodies.forEach(function (b) {
        if (b === dragging) return;
        b.el.style.transform = 'translate3d(' + (b.x - parseFloat(b.el.style.left)) + 'px,' +
          (b.y - parseFloat(b.el.style.top)) + 'px,0) rotate(' + b.rot.toFixed(3) + 'rad)';
      });
      if (!frozen) requestAnimationFrame(frame);
    }

    function resolve(a, b) {
      if (a === dragging || b === dragging) return;
      var ox = Math.min(a.x + a.w, b.x + b.w) - Math.max(a.x, b.x);
      var oy = Math.min(a.y + a.h, b.y + b.h) - Math.max(a.y, b.y);
      if (ox <= 0 || oy <= 0) return;
      if (ox < oy) {
        var dir = (a.x + a.w / 2 < b.x + b.w / 2) ? -1 : 1;
        a.x += dir * ox / 2; b.x -= dir * ox / 2;
        var tv = a.vx; a.vx = b.vx * 0.5; b.vx = tv * 0.5;
      } else {
        var dirY = (a.y + a.h / 2 < b.y + b.h / 2) ? -1 : 1;
        a.y += dirY * oy / 2; b.y -= dirY * oy / 2;
        var tv2 = a.vy; a.vy = b.vy * 0.35; b.vy = tv2 * 0.35;
      }
    }

    if (freezeMs > 0) {
      frozen = true;
      var t0 = performance.now();
      for (var k = 1; k <= freezeMs / 16; k += 1) frame(t0 + k * 16);
      return;
    }
    requestAnimationFrame(frame);
  }

  function attachDrag(b) {
    var el = b.el;
    var startX = 0, startY = 0, offX = 0, offY = 0, moved = false;
    var lastMoveX = 0, lastMoveY = 0, lastMoveT = 0;
    el.addEventListener('pointerdown', function (ev) {
      if (ev.button !== 0) return;
      startX = ev.clientX; startY = ev.clientY;
      offX = ev.clientX - b.x; offY = ev.clientY - b.y;
      moved = false;
    });
    el.addEventListener('pointermove', function (ev) {
      if (!moved && Math.hypot(ev.clientX - startX, ev.clientY - startY) < 6) return;
      if (!moved) {
        moved = true;
        dragging = b;
        try { el.setPointerCapture(ev.pointerId); } catch (e) { /* 忽略 */ }
        b.el.style.zIndex = String(100 + Math.floor(Math.random() * 50));
      }
      var now = performance.now();
      var stepT = Math.max(8, now - (lastMoveT || now));
      b.vx = ((ev.clientX - offX) - b.x) / stepT * 16;
      b.vy = ((ev.clientY - offY) - b.y) / stepT * 16;
      lastMoveT = now;
      b.x = ev.clientX - offX;
      b.y = ev.clientY - offY;
      b.el.style.transform = 'translate3d(' + (b.x - parseFloat(el.style.left)) + 'px,' +
        (b.y - parseFloat(el.style.top)) + 'px,0) rotate(' + b.rot.toFixed(3) + 'rad)';
      ev.preventDefault();
    });
    function end(ev) {
      if (dragging === b) {
        dragging = null;
        b.vx = Math.max(-90, Math.min(90, b.vx || 0));
        b.vy = Math.max(-120, Math.min(90, b.vy || 0));
      }
      if (el.hasPointerCapture && el.hasPointerCapture(ev.pointerId)) el.releasePointerCapture(ev.pointerId);
    }
    el.addEventListener('pointerup', end);
    el.addEventListener('pointercancel', end);
  }

  var freezeMs = Number(params.get('t') || 0);
  var delay = forced ? 0 : 600;
  if (document.readyState === 'complete') setTimeout(start, delay);
  else window.addEventListener('load', function () { setTimeout(start, delay); });
})();
