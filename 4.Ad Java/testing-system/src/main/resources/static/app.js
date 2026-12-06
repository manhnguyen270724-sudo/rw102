const API_ACCOUNTS = '/api/accounts';
const API_DEPARTMENTS = '/api/departments';

let accounts = [];
let departments = [];
let deleteTargetId = null;

const elements = {
    tableBody: document.getElementById('accountTableBody'),
    searchInput: document.getElementById('searchInput'),
    departmentFilter: document.getElementById('departmentFilter'),
    totalAccounts: document.getElementById('totalAccounts'),
    totalDepartments: document.getElementById('totalDepartments'),
    showingAccounts: document.getElementById('showingAccounts'),
    btnAddAccount: document.getElementById('btnAddAccount'),
    btnRefresh: document.getElementById('btnRefresh'),
    accountModal: document.getElementById('accountModal'),
    modalTitle: document.getElementById('modalTitle'),
    accountForm: document.getElementById('accountForm'),
    accountId: document.getElementById('accountId'),
    username: document.getElementById('username'),
    fullName: document.getElementById('fullName'),
    email: document.getElementById('email'),
    departmentId: document.getElementById('departmentId'),
    formError: document.getElementById('formError'),
    btnSaveAccount: document.getElementById('btnSaveAccount'),
    deleteModal: document.getElementById('deleteModal'),
    deleteAccountName: document.getElementById('deleteAccountName'),
    btnConfirmDelete: document.getElementById('btnConfirmDelete'),
    toastContainer: document.getElementById('toastContainer'),
};

document.addEventListener('DOMContentLoaded', () => {
    bindEvents();
    loadInitialData();
});

function bindEvents() {
    elements.btnAddAccount.addEventListener('click', openCreateModal);
    elements.btnRefresh.addEventListener('click', loadAccounts);
    elements.searchInput.addEventListener('input', renderAccounts);
    elements.departmentFilter.addEventListener('change', renderAccounts);
    elements.accountForm.addEventListener('submit', handleSaveAccount);
    elements.btnConfirmDelete.addEventListener('click', handleConfirmDelete);

    document.querySelectorAll('[data-close-modal]').forEach((el) => {
        el.addEventListener('click', () => closeModal(el.dataset.closeModal));
    });

    elements.tableBody.addEventListener('click', (event) => {
        const editBtn = event.target.closest('[data-edit-id]');
        if (editBtn) {
            openEditModal(Number(editBtn.dataset.editId));
            return;
        }
        const deleteBtn = event.target.closest('[data-delete-id]');
        if (deleteBtn) {
            openDeleteModal(Number(deleteBtn.dataset.deleteId));
        }
    });
}

async function loadInitialData() {
    await Promise.all([loadDepartments(), loadAccounts()]);
}

async function loadDepartments() {
    try {
        const response = await fetch(API_DEPARTMENTS);
        if (!response.ok) {
            throw new Error('Failed to load departments');
        }
        departments = await response.json();
        elements.totalDepartments.textContent = departments.length;
        populateDepartmentSelects();
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function loadAccounts() {
    try {
        const response = await fetch(API_ACCOUNTS);
        if (!response.ok) {
            throw new Error('Failed to load accounts');
        }
        accounts = await response.json();
        elements.totalAccounts.textContent = accounts.length;
        renderAccounts();
    } catch (error) {
        elements.tableBody.innerHTML = `
            <tr><td colspan="7" class="empty-state">Unable to load accounts.</td></tr>
        `;
        showToast(error.message, 'error');
    }
}

function populateDepartmentSelects() {
    const filterValue = elements.departmentFilter.value;
    const filterOptions = ['<option value="">All Departments</option>']
        .concat(departments.map((d) => `<option value="${d.id}">${escapeHtml(d.name)}</option>`));
    elements.departmentFilter.innerHTML = filterOptions.join('');
    elements.departmentFilter.value = filterValue;

    const formOptions = ['<option value="">-- No Department --</option>']
        .concat(departments.map((d) => `<option value="${d.id}">${escapeHtml(d.name)}</option>`));
    elements.departmentId.innerHTML = formOptions.join('');
}

function renderAccounts() {
    const query = elements.searchInput.value.trim().toLowerCase();
    const selectedDeptId = elements.departmentFilter.value;

    const filtered = accounts.filter((acc) => {
        const matchesDept = !selectedDeptId || String(acc.departmentId ?? '') === selectedDeptId;
        if (!matchesDept) return false;
        if (!query) return true;
        return (
            (acc.username || '').toLowerCase().includes(query) ||
            (acc.fullName || '').toLowerCase().includes(query) ||
            (acc.email || '').toLowerCase().includes(query) ||
            (acc.departmentName || '').toLowerCase().includes(query)
        );
    });

    elements.showingAccounts.textContent = filtered.length;

    if (filtered.length === 0) {
        elements.tableBody.innerHTML = `
            <tr><td colspan="7" class="empty-state">No matching accounts found.</td></tr>
        `;
        return;
    }

    elements.tableBody.innerHTML = filtered.map((acc) => `
        <tr>
            <td>${acc.id}</td>
            <td><strong>${escapeHtml(acc.username)}</strong></td>
            <td>${escapeHtml(acc.fullName)}</td>
            <td>${escapeHtml(acc.email)}</td>
            <td>
                ${acc.departmentName
                    ? `<span class="badge">${escapeHtml(acc.departmentName)}</span>`
                    : '<span class="badge badge-muted">None</span>'}
            </td>
            <td>${formatDate(acc.createDate)}</td>
            <td class="actions-col">
                <div class="action-group">
                    <button class="btn btn-secondary btn-sm" type="button" data-edit-id="${acc.id}">Edit</button>
                    <button class="btn btn-danger btn-sm" type="button" data-delete-id="${acc.id}">Delete</button>
                </div>
            </td>
        </tr>
    `).join('');
}

function openCreateModal() {
    elements.modalTitle.textContent = 'Add Account';
    elements.accountId.value = '';
    elements.accountForm.reset();
    clearFormError();
    openModal('accountModal');
    elements.username.focus();
}

function openEditModal(id) {
    const acc = accounts.find((item) => item.id === id);
    if (!acc) return;

    elements.modalTitle.textContent = `Edit Account #${acc.id}`;
    elements.accountId.value = acc.id;
    elements.username.value = acc.username || '';
    elements.fullName.value = acc.fullName || '';
    elements.email.value = acc.email || '';
    elements.departmentId.value = acc.departmentId != null ? String(acc.departmentId) : '';
    clearFormError();
    openModal('accountModal');
    elements.username.focus();
}

async function handleSaveAccount(event) {
    event.preventDefault();
    clearFormError();

    const id = elements.accountId.value;
    const payload = {
        username: elements.username.value.trim(),
        fullName: elements.fullName.value.trim(),
        email: elements.email.value.trim(),
        departmentId: elements.departmentId.value ? Number(elements.departmentId.value) : null,
    };

    if (!payload.username || !payload.fullName || !payload.email) {
        showFormError('Username, Full Name, and Email are required.');
        return;
    }

    elements.btnSaveAccount.disabled = true;
    try {
        const isEdit = Boolean(id);
        const url = isEdit ? `${API_ACCOUNTS}/${id}` : API_ACCOUNTS;
        const method = isEdit ? 'PUT' : 'POST';

        const response = await fetch(url, {
            method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload),
        });

        const data = await response.json().catch(() => ({}));
        if (!response.ok) {
            throw new Error(data.message || 'Failed to save account');
        }

        closeModal('accountModal');
        showToast(isEdit ? 'Account updated successfully.' : 'Account created successfully.', 'success');
        await loadAccounts();
    } catch (error) {
        showFormError(error.message);
    } finally {
        elements.btnSaveAccount.disabled = false;
    }
}

function openDeleteModal(id) {
    const acc = accounts.find((item) => item.id === id);
    if (!acc) return;
    deleteTargetId = id;
    elements.deleteAccountName.textContent = `${acc.fullName} (@${acc.username})`;
    openModal('deleteModal');
}

async function handleConfirmDelete() {
    if (deleteTargetId == null) return;
    elements.btnConfirmDelete.disabled = true;

    try {
        const response = await fetch(`${API_ACCOUNTS}/${deleteTargetId}`, {
            method: 'DELETE',
        });
        if (!response.ok) {
            const data = await response.json().catch(() => ({}));
            throw new Error(data.message || 'Failed to delete account');
        }

        closeModal('deleteModal');
        showToast('Account deleted successfully.', 'success');
        deleteTargetId = null;
        await loadAccounts();
    } catch (error) {
        showToast(error.message, 'error');
    } finally {
        elements.btnConfirmDelete.disabled = false;
    }
}

function openModal(modalId) {
    document.getElementById(modalId).classList.remove('hidden');
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.add('hidden');
}

function showFormError(message) {
    elements.formError.textContent = message;
    elements.formError.classList.remove('hidden');
}

function clearFormError() {
    elements.formError.textContent = '';
    elements.formError.classList.add('hidden');
}

function showToast(message, type = 'success') {
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.textContent = message;
    elements.toastContainer.appendChild(toast);
    setTimeout(() => toast.remove(), 3500);
}

function formatDate(value) {
    if (!value) return '-';
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return '-';
    return date.toLocaleString('vi-VN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
    });
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = String(text ?? '');
    return div.innerHTML;
}
