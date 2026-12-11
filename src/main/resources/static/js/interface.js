document.querySelectorAll('[data-nav]').forEach(link => {
 const path = location.pathname;
 const target = link.dataset.nav;
 const active = target === '/' ? path === '/' : target === '/sales' ? path === '/sales' || /^\/sales\/\d+$/.test(path) : path.startsWith(target);
 if (active) { link.classList.add('current'); link.setAttribute('aria-current', 'page'); }
});
