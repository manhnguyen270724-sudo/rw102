const user = Layout.init({ activeMenu: 'classes', pageTitle: 'Quản lý Lớp học', allowedRoles: ['ADMIN', 'TEACHER'] });
const isAdmin = user?.role === 'ADMIN';
if (!isAdmin) document.getElementById('btnAddClass').classList.add('d-none');

let currentPage = 1;
const pageSize = document.getElementById('pageSize');
pageSize.addEventListener('change', () => loadClasses(1));

async function loadYears() {
  const years = await Api.get('/classes/academic-years');
  const sel = document.getElementById('yearFilter');
  sel.innerHTML = '<option value="">Tất cả niên khóa</option>' +
    years.map((y) => `<option value="${UI.escapeHtml(y)}">${UI.escapeHtml(y)}</option>`).join('');
}

async function loadClasses(page = 1) {
  currentPage = page;
  const data = await Api.get('/classes', {
    keyword: document.getElementById('searchInput').value.trim(),
    academicYear: document.getElementById('yearFilter').value,
    page,
    size: Number(pageSize.value),
  });

  if (page > Math.max(1, data.totalPages)) return loadClasses(Math.max(1, data.totalPages));

  const tbody = document.getElementById('classTableBody');
  if (!data.content.length) {
    tbody.innerHTML = '<tr><td colspan="5" class="text-center py-4">Không có lớp học nào.</td></tr>';
  } else {
    tbody.innerHTML = data.content.map((c) => `
      <tr>
        <td class="fw-semibold">${UI.escapeHtml(c.className)}</td>
        <td>${UI.escapeHtml(c.department)}</td>
        <td>${UI.escapeHtml(c.academicYear)}</td>
        <td>${c.studentCount} SV</td>
        <td class="text-end">
          <a class="btn btn-sm me-1" href="students.html?classId=${c.classId}">DS Sinh viên</a>
          ${isAdmin ? `
            <button class="btn btn-sm me-1" onclick="editClass(${c.classId})">Sửa</button>
            <button class="btn btn-sm" data-name="${UI.escapeHtml(c.className)}" onclick="deleteClass(${c.classId}, this.dataset.name)">Xóa</button>
          ` : ''}
        </td>
      </tr>
    `).join('');
  }

  UI.renderPagination(document.getElementById('paginationInfo'), document.getElementById('paginationNav'), data, loadClasses);
}

document.getElementById('btnAddClass').addEventListener('click', () => {
  document.getElementById('classForm').reset();
  document.getElementById('classId').value = '';
  document.getElementById('classModalTitle').textContent = 'Thêm lớp học';
  bootstrap.Modal.getOrCreateInstance(document.getElementById('classModal')).show();
});

async function editClass(id) {
  const c = await Api.get(`/classes/${id}`);
  document.getElementById('classId').value = c.classId;
  document.getElementById('className').value = c.className;
  document.getElementById('department').value = c.department;
  document.getElementById('academicYear').value = c.academicYear;
  document.getElementById('classModalTitle').textContent = 'Cập nhật lớp học';
  bootstrap.Modal.getOrCreateInstance(document.getElementById('classModal')).show();
}

async function deleteClass(id, name) {
  if (!confirm(`Xác nhận xóa lớp "${name}"?`)) return;
  try {
    await Api.del(`/classes/${id}`);
    UI.showToast('Đã xóa lớp học.');
    await loadYears();
    loadClasses(currentPage);
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
}

document.getElementById('classForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const id = document.getElementById('classId').value;
  const payload = {
    className: document.getElementById('className').value.trim(),
    department: document.getElementById('department').value.trim(),
    academicYear: document.getElementById('academicYear').value.trim(),
  };
  try {
    if (id) {
      await Api.put(`/classes/${id}`, payload);
      UI.showToast('Cập nhật lớp học thành công!');
    } else {
      await Api.post('/classes', payload);
      UI.showToast('Thêm lớp học thành công!');
    }
    bootstrap.Modal.getInstance(document.getElementById('classModal')).hide();
    await loadYears();
    loadClasses(currentPage);
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
});

let t;
document.getElementById('searchInput').addEventListener('input', () => {
  clearTimeout(t);
  t = setTimeout(() => loadClasses(1), 300);
});
document.getElementById('yearFilter').addEventListener('change', () => loadClasses(1));

Promise.all([loadYears(), loadClasses(1)]).catch((err) => UI.showToast(err.message, 'danger'));
