Layout.init({ activeMenu: 'accounts', pageTitle: 'Quản lý Tài khoản & Quyền', allowedRoles: ['ADMIN'] });
let currentPage = 1;
const pageSize = document.getElementById('pageSize');
pageSize.addEventListener('change', () => loadAccounts(1));

async function loadAccounts(page = 1) {
  currentPage = page;
  const data = await Api.get('/accounts', {
    keyword: document.getElementById('searchInput').value.trim(),
    role: document.getElementById('roleFilter').value,
    page,
    size: Number(pageSize.value),
  });

  if (page > Math.max(1, data.totalPages)) return loadAccounts(Math.max(1, data.totalPages));

  const tbody = document.getElementById('accountTableBody');
  if (!data.content.length) {
    tbody.innerHTML = '<tr><td colspan="5" class="text-center py-4">Không có tài khoản nào.</td></tr>';
  } else {
    tbody.innerHTML = data.content.map((a) => `
      <tr>
        <td class="fw-semibold">${UI.escapeHtml(a.username)}</td>
        <td>${UI.escapeHtml(a.email)}</td>
        <td>${UI.roleBadge(a.role)}</td>
        <td>${UI.accountStatusBadge(a.status)}</td>
        <td class="text-end">
          <button class="btn btn-sm me-1" onclick="openRoleModal(${a.accountId}, '${a.role}')">Phân quyền</button>
          <button class="btn btn-sm me-1" onclick="toggleStatus(${a.accountId}, '${a.status}')">
            ${a.status === 'ACTIVE' ? 'Khóa' : 'Mở khóa'}
          </button>
          <button class="btn btn-sm me-1" onclick="openResetModal(${a.accountId})">Đặt lại MK</button>
          <button class="btn btn-sm" data-name="${UI.escapeHtml(a.username)}" onclick="deleteAccount(${a.accountId}, this.dataset.name)">Xóa</button>
        </td>
      </tr>
    `).join('');
  }

  UI.renderPagination(document.getElementById('paginationInfo'), document.getElementById('paginationNav'), data, loadAccounts);
}

document.getElementById('btnAddAccount').addEventListener('click', () => {
  document.getElementById('createAccForm').reset();
  bootstrap.Modal.getOrCreateInstance(document.getElementById('createAccModal')).show();
});

document.getElementById('createAccForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    await Api.post('/accounts', {
      username: document.getElementById('accUsername').value.trim(),
      email: document.getElementById('accEmail').value.trim(),
      password: document.getElementById('accPassword').value,
      role: document.getElementById('accRole').value,
    });
    UI.showToast('Tạo tài khoản thành công!');
    bootstrap.Modal.getInstance(document.getElementById('createAccModal')).hide();
    loadAccounts(1);
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
});

function openRoleModal(id, role) {
  document.getElementById('roleAccId').value = id;
  document.getElementById('newRole').value = role;
  bootstrap.Modal.getOrCreateInstance(document.getElementById('roleModal')).show();
}

document.getElementById('roleForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    const id = document.getElementById('roleAccId').value;
    await Api.put(`/accounts/${id}/role`, { role: document.getElementById('newRole').value });
    UI.showToast('Cập nhật vai trò thành công!');
    bootstrap.Modal.getInstance(document.getElementById('roleModal')).hide();
    loadAccounts(currentPage);
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
});

async function toggleStatus(id, currentStatus) {
  const next = currentStatus === 'ACTIVE' ? 'LOCKED' : 'ACTIVE';
  try {
    await Api.put(`/accounts/${id}/status`, { status: next });
    UI.showToast(next === 'LOCKED' ? 'Đã khóa tài khoản.' : 'Đã mở khóa tài khoản.');
    loadAccounts(currentPage);
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
}

function openResetModal(id) {
  document.getElementById('resetAccId').value = id;
  document.getElementById('resetNewPw').value = '';
  bootstrap.Modal.getOrCreateInstance(document.getElementById('resetPwModal')).show();
}

document.getElementById('resetPwForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    const id = document.getElementById('resetAccId').value;
    const res = await Api.post(`/accounts/${id}/reset-password`, {
      newPassword: document.getElementById('resetNewPw').value,
    });
    UI.showToast(res.message);
    bootstrap.Modal.getInstance(document.getElementById('resetPwModal')).hide();
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
});

async function deleteAccount(id, username) {
  if (!confirm(`Xác nhận xóa tài khoản "${username}"?`)) return;
  try {
    await Api.del(`/accounts/${id}`);
    UI.showToast('Đã xóa tài khoản.');
    loadAccounts(currentPage);
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
}

let t;
document.getElementById('searchInput').addEventListener('input', () => {
  clearTimeout(t);
  t = setTimeout(() => loadAccounts(1), 300);
});
document.getElementById('roleFilter').addEventListener('change', () => loadAccounts(1));

loadAccounts(1).catch((err) => UI.showToast(err.message, 'danger'));
