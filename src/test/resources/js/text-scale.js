// 200% text: double every element's font size (and px line-height), keep the page width.
// Runs once per page; a flag on <html> stops it from doubling twice.
() => {
    if (document.documentElement.dataset.textScaled) return;
    const all = [...document.querySelectorAll('body, body *')];
    const sizes = all.map(el => {
      const cs = getComputedStyle(el);
      return [parseFloat(cs.fontSize), cs.lineHeight];
    });
    all.forEach((el, i) => {
      const [fs, lh] = sizes[i];
      el.style.setProperty('font-size', fs * 2 + 'px', 'important');
      if (lh !== 'normal' && lh.endsWith('px')) {
        el.style.setProperty('line-height', parseFloat(lh) * 2 + 'px', 'important');
      }
    });
    document.documentElement.dataset.textScaled = '1';
  }
