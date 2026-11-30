// Layout checks run inside the page after every step.
// Argument: isTouch (true for phone/tablet cells). Returns a plain object that Java reads as a Map.
(isTouch) => {
    const vw = window.innerWidth;
    const visible = el => {
      const r = el.getBoundingClientRect();
      const cs = getComputedStyle(el);
      return r.width > 0 && r.height > 0 && cs.visibility !== 'hidden' && cs.display !== 'none' && cs.opacity !== '0';
    };
    const describe = el => {
      let s = el.tagName.toLowerCase();
      if (el.id) s += '#' + el.id;
      else if (el.className && typeof el.className === 'string') s += '.' + el.className.trim().split(/\s+/).slice(0, 2).join('.');
      const t = (el.innerText || el.value || '').trim().replace(/\s+/g, ' ').slice(0, 40);
      return t ? `${s} "${t}"` : s;
    };

    // 1. horizontal scroll
    const pageWidth = document.documentElement.scrollWidth;
    const overflowPx = Math.max(0, pageWidth - vw);
    const sticking = [];
    if (overflowPx > 1) {
      for (const el of document.querySelectorAll('body *')) {
        if (!visible(el)) continue;
        const r = el.getBoundingClientRect();
        if (r.right > vw + 1 && !(el.parentElement && el.parentElement.getBoundingClientRect().right > vw + 1)) {
          sticking.push(`${describe(el)} (right edge at ${Math.round(r.right)}px)`);
        }
        if (sticking.length >= 6) break;
      }
    }

    // 2. clipped text (text cut off inside a box that hides overflow)
    const clipped = [];
    for (const el of document.querySelectorAll('body *')) {
      if (!visible(el) || !el.innerText || !el.innerText.trim()) continue;
      const cs = getComputedStyle(el);
      const hides = ['hidden', 'clip'].includes(cs.overflowX) || ['hidden', 'clip'].includes(cs.overflowY) || cs.textOverflow === 'ellipsis';
      if (!hides) continue;
      if (el.scrollWidth > el.clientWidth + 2 || el.scrollHeight > el.clientHeight + 2) {
        clipped.push(describe(el));
        if (clipped.length >= 8) break;
      }
    }

    // 3. small tap targets on touch screens (WCAG 2.5.8: at least 24x24 CSS px)
    const small = [];
    if (isTouch) {
      for (const el of document.querySelectorAll('a, button, input[type=submit], input[type=button], select')) {
        if (!visible(el)) continue;
        const r = el.getBoundingClientRect();
        if (r.top > window.innerHeight * 3) continue; // first 3 screens only
        if (r.width < 24 || r.height < 24) small.push(`${describe(el)} ${Math.round(r.width)}x${Math.round(r.height)}`);
      }
    }

    return { viewportWidth: vw, pageWidth, overflowPx, sticking, clipped, smallTargets: small.length, smallTargetSamples: small.slice(0, 6) };
  }
