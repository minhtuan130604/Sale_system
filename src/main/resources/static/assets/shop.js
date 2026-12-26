const count = document.querySelector('#count');
if (count) {
    fetch('/dashboard/cart/count').then(r => r.json()).then(data => {
        count.textContent = data.count;
        count.hidden = !data.count;
    }).catch(() => { count.hidden = true; });
}
const filters = document.getElementById('filters');
document.querySelectorAll('[data-category]').forEach(button => {
    button.addEventListener('click', () => {
        filters.elements.category.value = button.dataset.category;
        filters.requestSubmit();
    });
});
document.querySelector('[data-submit]')?.addEventListener('change', () => filters.requestSubmit());
const toggle = document.getElementById('toggle');
if (toggle) {
    const prices = document.getElementById('prices');
    toggle.setAttribute('aria-expanded', String(!prices.hidden));
    toggle.onclick = () => {
        prices.hidden = !prices.hidden;
        toggle.setAttribute('aria-expanded', String(!prices.hidden));
    };
}
document.querySelectorAll('[data-confirm]').forEach(form => {
    form.onsubmit = () => confirm(form.dataset.confirm);
});
for (const link of document.querySelectorAll('nav a')) {
    if (link.pathname === location.pathname) link.setAttribute('aria-current', 'page');
}
