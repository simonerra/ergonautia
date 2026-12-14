// Minimal runtime for the Ergonautia prototype screens.
// Each page holds an HTML template (with {{holes}}, <template data-sc-if> and <template data-sc-for>)
// and a Component class whose renderVals() returns the values the template shows.
(function () {
  'use strict';

  class DCLogic {
    constructor(props) { this.props = props || {}; this.state = {}; }
    setState(patch) {
      const next = typeof patch === 'function' ? patch(this.state) : patch;
      this.state = Object.assign({}, this.state, next);
      scheduleRender();
    }
  }

  const cache = new Map();
  function evaluate(expr, scope) {
    let fn = cache.get(expr);
    if (!fn) {
      fn = new Function('scope', 'with (scope) { return (' + expr + '); }');
      cache.set(expr, fn);
    }
    try { return fn(scope); } catch (e) { return undefined; }
  }

  const HOLE = /\{\{([\s\S]+?)\}\}/g;
  const WHOLE = /^\s*\{\{([\s\S]+?)\}\}\s*$/;
  function interpolate(text, scope) {
    return text.replace(HOLE, (_, expr) => {
      const v = evaluate(expr.trim(), scope);
      return v == null || v === false ? '' : String(v);
    });
  }

  // Builds a fresh DOM tree from the template for the current values.
  function build(node, scope, out) {
    if (node.nodeType === Node.TEXT_NODE) {
      out.push(document.createTextNode(interpolate(node.nodeValue, scope)));
      return;
    }
    if (node.nodeType !== Node.ELEMENT_NODE) return;
    if (node.localName === 'template' && node.hasAttribute('data-sc-if')) {
      if (evaluate(node.getAttribute('value').replace(WHOLE, '$1').trim(), scope)) {
        node.content.childNodes.forEach((c) => build(c, scope, out));
      }
      return;
    }
    if (node.localName === 'template' && node.hasAttribute('data-sc-for')) {
      const list = evaluate(node.getAttribute('list').replace(WHOLE, '$1').trim(), scope) || [];
      const as = node.getAttribute('as') || 'item';
      list.forEach((item, index) => {
        const inner = Object.create(scope);
        inner[as] = item;
        inner.$index = index;
        node.content.childNodes.forEach((c) => build(c, inner, out));
      });
      return;
    }
    const el = document.createElementNS(node.namespaceURI, node.localName);
    el.__events = {};
    for (const attr of Array.from(node.attributes)) {
      const name = attr.name;
      if (name.startsWith('hint-')) continue;
      if (name.startsWith('on')) {
        const m = attr.value.match(WHOLE);
        const fn = m ? evaluate(m[1].trim(), scope) : undefined;
        if (typeof fn === 'function') el.__events[name.slice(2).toLowerCase()] = fn;
        continue;
      }
      const value = interpolate(attr.value, scope);
      if (name === 'value') el.__value = value;
      el.setAttribute(name, value);
    }
    const kids = [];
    const source = node.localName === 'template' ? node.content.childNodes : node.childNodes;
    source.forEach((c) => build(c, scope, kids));
    kids.forEach((k) => el.appendChild(k));
    out.push(el);
  }

  // Brings the live DOM in line with the fresh tree, keeping nodes (and input focus) where it can.
  function patch(parent, fresh) {
    fresh.forEach((next, i) => {
      const cur = parent.childNodes[i];
      if (!cur) { parent.appendChild(next); return; }
      if (cur.nodeType !== next.nodeType || cur.nodeName !== next.nodeName) { parent.replaceChild(next, cur); return; }
      if (cur.nodeType === Node.TEXT_NODE) {
        if (cur.nodeValue !== next.nodeValue) cur.nodeValue = next.nodeValue;
        return;
      }
      for (const a of Array.from(cur.attributes)) if (!next.hasAttribute(a.name)) cur.removeAttribute(a.name);
      for (const a of Array.from(next.attributes)) if (cur.getAttribute(a.name) !== a.value) cur.setAttribute(a.name, a.value);
      cur.__events = next.__events;
      cur.__value = next.__value;
      patch(cur, Array.from(next.childNodes));
      syncValue(cur);
    });
    while (parent.childNodes.length > fresh.length) parent.removeChild(parent.lastChild);
  }

  function syncValue(el) {
    if (el.__value === undefined) return;
    const tag = el.localName;
    if ((tag === 'input' || tag === 'textarea' || tag === 'select') && el.value !== el.__value) el.value = el.__value;
  }
  function syncAll(root) {
    root.querySelectorAll('input,textarea,select').forEach(syncValue);
  }

  let component, template, app, pending = false;
  function render() {
    pending = false;
    const vals = component.renderVals();
    const scope = Object.create(null);
    Object.assign(scope, vals);
    const out = [];
    template.content.childNodes.forEach((c) => build(c, scope, out));
    patch(app, out);
    syncAll(app);
  }
  function scheduleRender() {
    if (!pending && component) { pending = true; queueMicrotask(render); }
  }

  const EVENTS = ['click', 'input', 'change', 'dragstart', 'dragend', 'dragover', 'drop'];
  function listen(type) {
    app.addEventListener(type, (e) => {
      for (let el = e.target; el && el !== app.parentNode; el = el.parentNode) {
        const fn = el.__events && el.__events[type];
        if (fn) {
          fn(e);
          if (e.cancelBubble) break;
        }
      }
    });
  }

  document.addEventListener('DOMContentLoaded', () => {
    template = document.getElementById('screen');
    const code = document.getElementById('screen-logic').textContent;
    const Component = new Function('DCLogic', code + '\nreturn Component;')(DCLogic);
    app = document.createElement('div');
    document.body.appendChild(app);
    EVENTS.forEach(listen);
    component = new Component({});
    render();
  });
})();
