const currentUser = Layout.init({ activeMenu: 'students', pageTitle: 'Quản lý Sinh viên', allowedRoles: ['ADMIN', 'TEACHER'] });
const isAdmin = currentUser?.role === 'ADMIN';
if (!isAdmin) document.getElementById('btnAddStudent').classList.add('d-none');

let currentPage = 1;
const pageSize = document.getElementById('pageSize');
pageSize.addEventListener('change', () => loadStudents(1));
let classesCache = [];

async function loadInitial() {
  const [classes, report] = await Promise.all([
    Api.get('/classes/all'),
    Api.get('/reports/summary'),
  ]);
  classesCache = classes;

  const filterEl = document.getElementById('classFilter');
  const formClassEl = document.getElementById('classId');
  classes.forEach((c) => {
    filterEl.insertAdjacentHTML('beforeend', `<option value="${c.classId}">${UI.escapeHtml(c.className)} (${UI.escapeHtml(c.department)})</option>`);
    formClassEl.insertAdjacentHTML('beforeend', `<option value="${c.classId}">${UI.escapeHtml(c.className)} — ${UI.escapeHtml(c.department)}</option>`);
  });

  const urlClassId = new URLSearchParams(window.location.search).get('classId');
  if (urlClassId) filterEl.value = urlClassId;

  document.getElementById('kpiTotalStudents').textContent = report.totalStudents;
  document.getElementById('kpiTotalClasses').textContent = report.totalClasses;
  document.getElementById('kpiGoodRate').textContent = `${report.goodOrExcellentRate}%`;

  await loadStudents(1);
}

async function loadStudents(page = 1) {
  currentPage = page;
  const data = await Api.get('/students', {
    keyword: document.getElementById('searchInput').value.trim(),
    classId: document.getElementById('classFilter').value,
    status: document.getElementById('statusFilter').value,
    page,
    size: Number(pageSize.value),
  });

  if (page > Math.max(1, data.totalPages)) return loadStudents(Math.max(1, data.totalPages));

  const tbody = document.getElementById('studentTableBody');
  if (!data.content.length) {
    tbody.innerHTML = '<tr><td colspan="6" class="text-center py-4">Không tìm thấy sinh viên nào.</td></tr>';
  } else {
    tbody.innerHTML = data.content.map((s) => `
      <tr>
        <td class="fw-semibold">${UI.escapeHtml(s.studentCode)}</td>
        <td>${UI.escapeHtml(s.fullName)}</td>
        <td>${UI.escapeHtml(s.className)}</td>
        <td>${UI.escapeHtml(s.email)}</td>
        <td>${UI.studentStatusBadge(s.status)}</td>
        <td class="text-end">
          <button class="btn btn-sm me-1" onclick="viewStudent(${s.studentId})">Xem</button>
          ${isAdmin ? `
            <button class="btn btn-sm me-1" onclick="editStudent(${s.studentId})">Sửa</button>
            <button class="btn btn-sm" data-name="${UI.escapeHtml(s.fullName)}" onclick="deleteStudent(${s.studentId}, this.dataset.name)">Xóa</button>
          ` : ''}
        </td>
      </tr>
    `).join('');
  }

  UI.renderPagination(
    document.getElementById('paginationInfo'),
    document.getElementById('paginationNav'),
    data,
    loadStudents
  );
}

async function viewStudent(id) {
  const s = await Api.get(`/students/${id}`);
  document.getElementById('viewStudentBody').innerHTML = `
    <dl class="row mb-0">
      <dt class="col-4">Mã sinh viên</dt><dd class="col-8 fw-semibold">${UI.escapeHtml(s.studentCode)}</dd>
      <dt class="col-4">Họ và tên</dt><dd class="col-8">${UI.escapeHtml(s.fullName)}</dd>
      <dt class="col-4">Ngày sinh</dt><dd class="col-8">${UI.formatDate(s.dob)}</dd>
      <dt class="col-4">Giới tính</dt><dd class="col-8">${UI.genderLabel(s.gender)}</dd>
      <dt class="col-4">Lớp / Khoa</dt><dd class="col-8">${UI.escapeHtml(s.className)} (${UI.escapeHtml(s.department)})</dd>
      <dt class="col-4">Email</dt><dd class="col-8">${UI.escapeHtml(s.email)}</dd>
      <dt class="col-4">Số điện thoại</dt><dd class="col-8">${UI.escapeHtml(s.phone || '-')}</dd>
      <dt class="col-4">Địa chỉ</dt><dd class="col-8">${UI.escapeHtml(s.address || '-')}</dd>
      <dt class="col-4">Trạng thái</dt><dd class="col-8">${UI.studentStatusBadge(s.status)}</dd>
    </dl>
  `;
  bootstrap.Modal.getOrCreateInstance(document.getElementById('viewStudentModal')).show();
}

document.getElementById('btnAddStudent').addEventListener('click', () => {
  document.getElementById('studentForm').reset();
  document.getElementById('studentId').value = '';
  document.getElementById('studentModalTitle').textContent = 'Thêm mới hồ sơ sinh viên';
  document.getElementById('passwordGroup').classList.remove('d-none');
  bootstrap.Modal.getOrCreateInstance(document.getElementById('studentModal')).show();
});

async function editStudent(id) {
  const s = await Api.get(`/students/${id}`);
  document.getElementById('studentId').value = s.studentId;
  document.getElementById('studentCode').value = s.studentCode;
  document.getElementById('fullName').value = s.fullName;
  document.getElementById('dob').value = s.dob || '';
  document.getElementById('gender').value = s.gender || 'MALE';
  document.getElementById('status').value = s.status || 'STUDYING';
  document.getElementById('classId').value = s.classId;
  document.getElementById('email').value = s.email;
  document.getElementById('phone').value = s.phone || '';
  document.getElementById('address').value = s.address || '';
  document.getElementById('studentModalTitle').textContent = 'Cập nhật hồ sơ sinh viên';
  document.getElementById('passwordGroup').classList.add('d-none');
  bootstrap.Modal.getOrCreateInstance(document.getElementById('studentModal')).show();
}

async function deleteStudent(id, name) {
  if (!confirm(`Bạn có chắc muốn xóa sinh viên "${name}" và toàn bộ điểm số liên quan?`)) return;
  try {
    await Api.del(`/students/${id}`);
    UI.showToast('Đã xóa hồ sơ sinh viên.');
    loadStudents(currentPage);
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
}

document.getElementById('studentForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const id = document.getElementById('studentId').value;
  const payload = {
    studentCode: document.getElementById('studentCode').value.trim(),
    fullName: document.getElementById('fullName').value.trim(),
    dob: document.getElementById('dob').value,
    gender: document.getElementById('gender').value,
    status: document.getElementById('status').value,
    classId: Number(document.getElementById('classId').value),
    email: document.getElementById('email').value.trim(),
    phone: document.getElementById('phone').value.trim(),
    address: document.getElementById('address').value.trim(),
    password: document.getElementById('studentPassword').value.trim() || null,
  };
  try {
    if (id) {
      await Api.put(`/students/${id}`, payload);
      UI.showToast('Cập nhật hồ sơ sinh viên thành công!');
    } else {
      await Api.post('/students', payload);
      UI.showToast('Thêm sinh viên và tạo tài khoản thành công!');
    }
    bootstrap.Modal.getInstance(document.getElementById('studentModal')).hide();
    loadStudents(currentPage);
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
});

let debounceTimer;
document.getElementById('searchInput').addEventListener('input', () => {
  clearTimeout(debounceTimer);
  debounceTimer = setTimeout(() => loadStudents(1), 300);
});
document.getElementById('classFilter').addEventListener('change', () => loadStudents(1));
document.getElementById('statusFilter').addEventListener('change', () => loadStudents(1));

loadInitial().catch((err) => UI.showToast(err.message, 'danger'));
