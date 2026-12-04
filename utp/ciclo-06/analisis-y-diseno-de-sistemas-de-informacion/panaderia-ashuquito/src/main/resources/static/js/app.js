/* Panadería Ashuquito: menú, líneas dinámicas y previsualización de la venta. */
(function () {
  'use strict';

  const sidebar = document.getElementById('app-sidebar');
  const backdrop = document.querySelector('[data-menu-backdrop]');
  const toggle = document.querySelector('[data-menu-toggle]');
  const closeBtn = document.querySelector('[data-menu-close]');

  function openMenu(open) {
    if (!sidebar || !toggle || !backdrop) return;
    sidebar.classList.toggle('menu-open', open);
    backdrop.hidden = !open;
    toggle.setAttribute('aria-expanded', String(open));
    toggle.setAttribute('aria-label', open ? 'Cerrar menú de navegación' : 'Abrir menú de navegación');
    document.body.classList.toggle('menu-visible', open);
    if (open) sidebar.querySelector('.nav-link')?.focus();
    else toggle.focus();
  }
  toggle?.addEventListener('click', () => openMenu(!sidebar.classList.contains('menu-open')));
  closeBtn?.addEventListener('click', () => openMenu(false));
  backdrop?.addEventListener('click', () => openMenu(false));
  document.addEventListener('keydown', e => {
    if (e.key === 'Escape' && sidebar?.classList.contains('menu-open')) openMenu(false);
  });
  const path = window.location.pathname.replace(/\/+$/, '') || '/';
  document.querySelectorAll('[data-nav-path]').forEach(link => {
    const href = link.dataset.navPath;
    const active = href === '/' ? path === '/' : path === href || path.startsWith(href + '/');
    if (active) link.setAttribute('aria-current', 'page');
    else link.removeAttribute('aria-current');
  });

  // Los nombres productos[0].productoId e insumos[0].cantidad deben permanecer
  // consecutivos para que Spring MVC vincule correctamente cada línea.
  function reindex(container) {
    container.querySelectorAll('[data-line-row]').forEach((row, i) => {
      row.querySelectorAll('[name]').forEach(el => {
        el.name = el.name.replace(/\[\d+\]/, `[${i}]`);
      });
    });
  }

  function updateSummary() {
    const total = document.querySelector('[data-sale-total]');
    if (!total) return;
    let amount = 0, units = 0;
    document.querySelectorAll('[data-kind="sale"] [data-line-row]').forEach(row => {
      const select = row.querySelector('[data-product-select]');
      const price = Number(select?.selectedOptions?.[0]?.dataset.price || 0);
      const quantity = Number(row.querySelector('[data-line-quantity]')?.value || 0);
      if (select?.value && price >= 0 && Number.isInteger(quantity) && quantity > 0) {
        amount += price * quantity;
        units += quantity;
      }
    });
    total.textContent = new Intl.NumberFormat('es-PE', {
      style: 'currency', currency: 'PEN', minimumFractionDigits: 2, maximumFractionDigits: 2
    }).format(amount).replace('PEN', 'S/');
    const count = document.querySelector('[data-sale-count]');
    if (count) count.textContent = `${units} ${units === 1 ? 'unidad seleccionada' : 'unidades seleccionadas'}`;
  }

  document.addEventListener('click', e => {
    const add = e.target.closest('[data-add-row]');
    if (add) {
      const container = document.getElementById(add.dataset.addRow);
      if (!container) return;
      const old = container.querySelector('[data-line-row]');
      if (!old) return;
      const row = old.cloneNode(true);
      row.querySelectorAll('input,select').forEach(field => {field.value = '';});
      row.querySelectorAll('[aria-invalid]').forEach(el => el.removeAttribute('aria-invalid'));
      container.append(row);
      reindex(container);
      updateSummary();
      row.querySelector('select,input')?.focus();
    }
    const remove = e.target.closest('[data-remove-row]');
    if (remove) {
      const row = remove.closest('[data-line-row]');
      const container = remove.closest('[data-row-container]');
      if (!row || !container) return;
      if (container.querySelectorAll('[data-line-row]').length > 1) row.remove();
      else row.querySelectorAll('input,select').forEach(field => {field.value = '';});
      reindex(container);
      updateSummary();
    }
  });

  document.addEventListener('input', e => {
    if (e.target.closest('[data-kind="sale"]')) updateSummary();
  });
  document.addEventListener('change', e => {
    if (e.target.closest('[data-kind="sale"]')) updateSummary();
  });
  updateSummary();

  document.querySelectorAll('[data-table-search]').forEach(input => {
    input.addEventListener('input', () => {
      const q = input.value.toLocaleLowerCase('es').trim();
      const table = document.getElementById(input.dataset.tableSearch);
      table?.querySelectorAll('tbody tr').forEach(row => {
        row.hidden = !row.textContent.toLocaleLowerCase('es').includes(q);
      });
    });
  });
})();
