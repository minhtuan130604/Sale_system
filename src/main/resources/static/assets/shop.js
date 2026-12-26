const count = document.querySelector('#count');
if (count) {
    fetch('/dashboard/cart/count').then(r => r.json()).then(data => {
        count.textContent = data.count;
        count.hidden = !data.count;
    }).catch(() => { count.hidden = true; });
}
const filters = document.getElementById('filters');
document.querySelectorAll('button[aria-haspopup="dialog"]').forEach(trigger => {
    const panel = document.getElementById(trigger.getAttribute('aria-controls'));
    trigger.onclick = () => {
        panel.showModal();
        panel.scrollTop = 0;
    };
    panel.querySelector('.dismiss').onclick = () => panel.close();
    panel.onclick = event => {
        if (event.target === panel) panel.close();
    };
});
document.querySelector('[data-submit]')?.addEventListener('change', () => filters.requestSubmit());
const filterPanel = document.querySelector('#filter-panel');
if (filterPanel) {
    const {category, minPrice, maxPrice} = filters.elements;
    const validate = () => {
        maxPrice.setCustomValidity(minPrice.valueAsNumber > maxPrice.valueAsNumber
            ? shopPreferences.text('Максимальная цена должна быть не ниже минимальной') : '');
    };
    filters.oninput = validate;
    filterPanel.onclose = () => {
        for (const field of [category, minPrice, maxPrice]) field.value = field.dataset.original;
        validate();
    };
    for (const field of [category, minPrice, maxPrice]) field.dataset.original = field.value;
    document.querySelector('#clear-filters').onclick = () => {
        category.value = minPrice.value = maxPrice.value = '';
        validate();
        filters.requestSubmit();
    };
}
document.querySelectorAll('[data-confirm]').forEach(form => {
    form.onsubmit = () => confirm(form.dataset.confirm);
});
for (const link of document.querySelectorAll('nav a')) {
    if (link.pathname === location.pathname) link.setAttribute('aria-current', 'page');
}
let noticeTimer;
function notify(message, cart = false) {
    const toast = document.querySelector('#toast');
    toast.querySelector('span').textContent = shopPreferences.text(message);
    toast.querySelector('a').hidden = !cart;
    toast.hidden = false;
    clearTimeout(noticeTimer);
    noticeTimer = setTimeout(() => {toast.hidden = true}, 3400);
}
function refreshCount(value) {
    if (!count) return;
    count.hidden = !value;
    count.textContent = value;
}
document.querySelectorAll('form[data-add],form[data-save]').forEach(form => {
    form.addEventListener('submit',async event => {
        event.preventDefault();
        const button = form.querySelector('button');
        if (button.disabled) return;
        const data = new FormData(form);
        const adding = form.hasAttribute('data-add');
        const id = adding ? form.dataset.add : form.dataset.save;
        const url = adding ? '/dashboard/cart/quick/' : '/dashboard/favorites/save/';
        if (!adding) data.set('active', String(button.getAttribute('aria-pressed') !== 'true'));
        button.disabled = true;
        try {
            const response = await fetch(url + id, {method:'POST', body:data});
            if (response.redirected || response.status === 403) {
                location.href = '/auth/login?next=/dashboard/products/' + id;
                return;
            }
            if (!response.ok) throw new Error();
            const result = await response.json();
            if (result.error) return notify(result.error);
            if (adding) {
                refreshCount(result.count);
                notify('Товар добавлен', true);
            } else {
                button.setAttribute('aria-pressed',String(result.active));
                notify(result.active ? 'Добавлено в избранное' : 'Удалено из избранного');
                if (!result.active && location.pathname === '/dashboard/favorites') {
                    form.closest('article').remove();
                    if (!document.querySelector('article')) location.reload();
                }
            }
        } catch {
            notify('Не удалось обновить. Проверьте соединение.');
        } finally { button.disabled = false; }
    });
});
const query = document.querySelector('#find-order');
const state = document.querySelector('#state');
if (query && state) {
    const rows = [...document.querySelectorAll('[data-state]')];
    const filterOrders = () => {
        for (const row of rows) {
            row.hidden = (state.value && row.dataset.state !== state.value) ||
                !row.querySelector('strong').textContent.toLowerCase().includes(query.value.toLowerCase().trim());
        }
        document.querySelector('#no-orders').hidden = !rows.length || rows.some(row => !row.hidden);
    };
    query.addEventListener('input', filterOrders);
    state.addEventListener('change', filterOrders);
}
for (const image of document.images) {
    function fallback() {
        image.hidden = true;
        if (image.parentElement.matches('.photo,.stage')) image.parentElement.classList.add('missing');
    }
    image.addEventListener('error',fallback);
    if (image.complete && !image.naturalWidth) fallback();
}
window.addEventListener('pageshow', event => {
    if (event.persisted && (count || document.querySelector('.store'))) location.reload();
});
