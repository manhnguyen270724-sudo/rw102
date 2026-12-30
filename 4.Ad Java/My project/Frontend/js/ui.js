window.UI = {
  escapeHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  },

  showToast(message, type = 'success') {
    let container = document.getElementById('sms-toast-container');
    if (!container) {
      container = document.createElement('div');
      container.id = 'sms-toast-container';
      document.body.appendChild(container);
    }
    const el = document.createElement('div');
    el.className = `toast align-items-center  mb-2`;
    el.role = 'alert';
    el.innerHTML = `
      <div class="d-flex">
        <div class="toast-body">${(type === 'danger' ? 'Lỗi: ' : '') + this.escapeHtml(message)}</div>
        <button type="button" class="btn-close me-2 m-auto" data-bs-dismiss="toast"></button>
      </div>
    `;
    container.appendChild(el);
    const toast = new bootstrap.Toast(el, { delay: 3200 });
    toast.show();
    el.addEventListener('hidden.bs.toast', () => el.remove());
  },

  formatDate(isoDate) {
    if (!isoDate) return '-';
    const parts = String(isoDate).split('-');
    if (parts.length !== 3) return isoDate;
    return `${parts[2]}/${parts[1]}/${parts[0]}`;
  },

  genderLabel(g) {
    return { MALE: 'Nam', FEMALE: 'Nữ', OTHER: 'Khác' }[g] || '-';
  },

  studentStatusBadge(status) {
    if (status === 'STUDYING') {
      return 'Đang học';
    }
    return 'Bảo lưu';
  },

  roleBadge(role) {
    if (role === 'ADMIN') return 'Admin';
    if (role === 'TEACHER') return 'Giảng viên';
    return 'Sinh viên';
  },

  accountStatusBadge(status) {
    if (status === 'ACTIVE') return 'Active';
    return 'Locked';
  },

  calcTotalScore(mid, fin) {
    const m = parseFloat(mid);
    const f = parseFloat(fin);
    if (Number.isNaN(m) || Number.isNaN(f)) return null;
    return Math.round((m * 0.3 + f * 0.7) * 100) / 100;
  },

  renderPagination(infoEl, navEl, pageData, onPageChange) {
    const total = pageData.totalElements || 0;
    const size = pageData.size || 10;
    const current = (pageData.number || 0) + 1; // 1-indexed
    const totalPages = pageData.totalPages || 0;

    if (total === 0) {
      infoEl.textContent = 'Không có bản ghi nào.';
      navEl.innerHTML = '';
      return;
    }

    const from = (current - 1) * size + 1;
    const to = Math.min(current * size, total);
    infoEl.textContent = `Hiển thị ${from}–${to} trên tổng số ${total} bản ghi`;

    navEl.replaceChildren();
    function addButton(label, page, description) {
      const item = document.createElement('li');
      item.className = 'page-item';
      const button = document.createElement('button');
      button.className = 'page-link';
      button.textContent = label;
      button.setAttribute('aria-label', description);
      button.disabled = page < 1 || page > totalPages;
      if (page === current) {
        item.classList.add('active');
        button.setAttribute('aria-current', 'page');
      }
      button.onclick = () => {
        if (page !== current) onPageChange(page).catch(error => UI.showToast(error.message, 'danger'));
      };
      item.append(button);
      navEl.append(item);
    }

    addButton('‹', current - 1, 'Trang trước');
    const start = Math.max(1, Math.min(current - 2, totalPages - 4));
    for (let i = start; i <= Math.min(start + 4, totalPages); i++) {
      addButton(i, i, 'Trang ' + i);
    }
    addButton('›', current + 1, 'Trang sau');
  },
};
