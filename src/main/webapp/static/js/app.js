/* \u667a\u670d AI \u2014\u2014 \u516c\u5171\u811a\u672c\uff1aAjax \u5c01\u88c5\u3001\u63d0\u793a\u3001Markdown \u6e32\u67d3\u3001WebSocket\uff08\u5e26\u8f6e\u8be2\u964d\u7ea7\uff09 */
(function () {
  const CTX = window.CTX || '';

  /**
   * fetch \u5c01\u88c5\uff1aPOST \u4ee5\u8868\u5355\u683c\u5f0f\uff08application/x-www-form-urlencoded\uff09\u63d0\u4ea4\uff0c
   * \u8fd9\u6837 Struts2 \u7684 params \u62e6\u622a\u5668\u80fd\u628a\u53c2\u6570\u76f4\u63a5\u6ce8\u5165\u5230 Action \u5c5e\u6027\uff08\u5982 sessionId\u3001question\uff09\uff1b
   * \u540e\u7aef <result type="json"> \u8fd4\u56de {code,msg,data}\uff0c\u8fd9\u91cc\u8fd4\u56de\u5176\u4e2d\u7684 data\uff0c\u5931\u8d25\u629b\u51fa Error\u3002
   * url \u5f62\u5982 '/api/chat/ask.action'\uff08struts.action.extension=action\uff09
   */
  async function api(url, body, method) {
    const opt = { method: method || (body === undefined ? 'GET' : 'POST'), headers: { 'X-Requested-With': 'fetch' }, credentials: 'same-origin' };
    if (body !== undefined) {
      const form = new URLSearchParams();
      Object.keys(body || {}).forEach(k => { if (body[k] !== null && body[k] !== undefined) form.append(k, body[k]); });
      opt.headers['Content-Type'] = 'application/x-www-form-urlencoded;charset=UTF-8';
      opt.body = form.toString();
    }
    const resp = await fetch(CTX + url, opt);
    let json;
    try { json = await resp.json(); } catch (e) { throw new Error('\u670d\u52a1\u5668\u8fd4\u56de\u5f02\u5e38\uff08' + resp.status + '\uff09'); }
    if (json.code === 401) { toast('\u767b\u5f55\u5df2\u8fc7\u671f\uff0c\u8bf7\u91cd\u65b0\u767b\u5f55', 'err'); setTimeout(() => location.href = CTX + '/login.action', 900); throw new Error(json.msg); }
    if (json.code !== 200) throw new Error(json.msg || '\u8bf7\u6c42\u5931\u8d25');
    return json.data;
  }

  function toast(msg, type) {
    let box = document.querySelector('.toast-box');
    if (!box) { box = document.createElement('div'); box.className = 'toast-box'; document.body.appendChild(box); }
    const t = document.createElement('div');
    t.className = 'toast ' + (type === 'err' ? 'err' : 'ok');
    t.innerHTML = '<i class="' + (type === 'err' ? 'ri-error-warning-fill' : 'ri-checkbox-circle-fill') + '"></i><span></span>';
    t.querySelector('span').textContent = msg;
    box.appendChild(t);
    setTimeout(() => { t.style.transition = 'opacity .3s'; t.style.opacity = '0'; }, 2600);
    setTimeout(() => t.remove(), 3000);
  }

  function esc(s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }

  /** \u6781\u7b80 Markdown\uff08\u4e0e\u670d\u52a1\u7aef Md.java \u89c4\u5219\u4e00\u81f4\uff09\uff1a\u5148\u8f6c\u4e49\u518d\u5904\u7406\u52a0\u7c97 / \u5217\u8868 / \u6bb5\u843d */
  function md(src) {
    const inline = s => esc(s).replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>').replace(/`(.+?)`/g, '<code>$1</code>');
    let out = '', list = null, para = [];
    const flush = () => { if (para.length) { out += '<p>' + para.join('<br>') + '</p>'; para = []; } };
    String(src || '').split(/\r?\n/).forEach(raw => {
      const line = raw.trim();
      let m, type = null, item = null;
      if ((m = line.match(/^[-*] (.*)/))) { type = 'ul'; item = m[1]; }
      else if ((m = line.match(/^\d+[.\u3001] (.*)/))) { type = 'ol'; item = m[1]; }
      if (item !== null) {
        flush();
        if (list !== type) { if (list) out += '</' + list + '>'; out += '<' + type + '>'; list = type; }
        out += '<li>' + inline(item) + '</li>';
        return;
      }
      if (list) { out += '</' + list + '>'; list = null; }
      if (!line) flush(); else para.push(inline(line));
    });
    if (list) out += '</' + list + '>';
    flush();
    return out;
  }

  /**
   * \u5b9e\u65f6\u901a\u9053\uff1a\u4f18\u5148 WebSocket\uff1b\u8fde\u4e0d\u4e0a\uff08\u6216\u65ad\u5f00\uff09\u65f6\u81ea\u52a8\u6539\u4e3a Ajax \u8f6e\u8be2\u3002
   * onEvent(evt) \u6536\u5230 {type:'msg'|'accepted'|'queue'|'end'...}
   * pollFn() \u8f6e\u8be2\u51fd\u6570\uff08\u7531\u9875\u9762\u63d0\u4f9b\uff09\uff0cWebSocket \u4e0d\u53ef\u7528\u65f6\u6bcf 2.5 \u79d2\u8c03\u7528\u4e00\u6b21
   */
  function realtime(onEvent, pollFn) {
    let ws = null, timer = null, ping = null, retry = 0, mode = 'none';
    const listeners = [];
    const setMode = m => { mode = m; listeners.forEach(f => f(m)); };
    function startPoll() {
      if (timer || !pollFn) return;
      setMode('poll');
      timer = setInterval(() => pollFn().catch(() => {}), 2500);
    }
    function stopPoll() { if (timer) { clearInterval(timer); timer = null; } }
    function connect() {
      if (!('WebSocket' in window)) { startPoll(); return; }
      try {
        ws = new WebSocket((location.protocol === 'https:' ? 'wss://' : 'ws://') + location.host + CTX + '/ws/chat');
      } catch (e) { startPoll(); return; }
      ws.onopen = () => { retry = 0; stopPoll(); setMode('ws'); ping = setInterval(() => ws.readyState === 1 && ws.send('ping'), 25000); };
      ws.onmessage = e => { try { const d = JSON.parse(e.data); if (d.type !== 'pong' && d.type !== 'hello') onEvent(d); } catch (err) {} };
      ws.onclose = () => {
        clearInterval(ping);
        startPoll();
        if (retry < 5) setTimeout(connect, 2000 * (++retry));
      };
      ws.onerror = () => { try { ws.close(); } catch (e) {} };
    }
    connect();
    return { get mode() { return mode; }, onMode: f => { listeners.push(f); f(mode); }, pollNow: () => pollFn && pollFn() };
  }

  /** \u539f\u751f <dialog> \u5f39\u7a97\uff1adata-open="#id" \u6253\u5f00\uff0cdata-close \u5173\u95ed */
  document.addEventListener('click', e => {
    const o = e.target.closest('[data-open]');
    if (o) { const d = document.querySelector(o.dataset.open); if (d) { if (o.dataset.fill) fillForm(d, JSON.parse(o.dataset.fill)); d.showModal(); } }
    const c = e.target.closest('[data-close]');
    if (c) { const d = c.closest('dialog'); if (d) d.close(); }
    const cf = e.target.closest('[data-confirm]');
    if (cf && !confirm(cf.dataset.confirm)) { e.preventDefault(); e.stopPropagation(); }
  }, true);
  document.addEventListener('submit', e => {
    const f = e.target;
    if (f.dataset.confirmSubmit && !confirm(f.dataset.confirmSubmit)) { e.preventDefault(); return; }
    const b = f.querySelector('button[type=submit]');
    if (b && !f.dataset.noLock) { setTimeout(() => { b.disabled = true; }, 0); }
  });

  /** \u7528 data-fill \u7684 JSON \u586b\u5145\u5f39\u7a97\u91cc\u7684\u8868\u5355\uff08\u7f16\u8f91\u65f6\u7528\uff09 */
  function fillForm(dialog, data) {
    const form = dialog.querySelector('form');
    if (!form) return;
    form.reset();
    Object.keys(data).forEach(k => {
      const el = form.elements[k];
      if (!el) return;
      if (el.type === 'checkbox') el.checked = !!data[k] && data[k] !== '0' && data[k] !== 0;
      else el.value = data[k] == null ? '' : data[k];
    });
    const title = dialog.querySelector('[data-title]');
    if (title) title.textContent = data.id ? title.dataset.edit : title.dataset.add;
  }

  /** \u79d2\u6570 \u2192 \u201c3 \u5206 20 \u79d2\u201d */
  function dur(sec) {
    sec = Math.max(0, Math.floor(sec));
    if (sec < 60) return sec + ' \u79d2';
    if (sec < 3600) return Math.floor(sec / 60) + ' \u5206 ' + (sec % 60) + ' \u79d2';
    return Math.floor(sec / 3600) + ' \u5c0f\u65f6 ' + Math.floor(sec % 3600 / 60) + ' \u5206';
  }

  window.ZF = { api, toast, esc, md, realtime, dur, CTX, bot: CTX + '/static/img/bot.svg' };
})();
