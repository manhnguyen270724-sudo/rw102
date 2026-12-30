const user = Layout.init({ activeMenu: 'courses', pageTitle: 'Quản lý Môn học', allowedRoles: ['ADMIN', 'TEACHER'] });
const isAdmin = user?.role === 'ADMIN';
if (!isAdmin) document.getElementById('btnAddCourse').classList.add('d-none');

let currentPage = 1;
const pageSize = document.getElementById('pageSize');
pageSize.addEventListener('change', () => loadCourses(1));

async function loadCourses(page = 1) {
  currentPage = page;
  const data = await Api.get('/courses', {
    keyword: document.getElementById('searchInput').value.trim(),
    credits: document.getElementById('creditsFilter').value,
    page,
    size: Number(pageSize.value),
  });

  if (page > Math.max(1, data.totalPages)) return loadCourses(Math.max(1, data.totalPages));

  const tbody = document.getElementById('courseTableBody');
  if (!data.content.length) {
    tbody.innerHTML = '<tr><td colspan="4" class="text-center py-4">Không có môn học nào.</td></tr>';
  } else {
    tbody.innerHTML = data.content.map((c) => `
      <tr>
        <td class="fw-semibold">${UI.escapeHtml(c.courseCode)}</td>
        <td>${UI.escapeHtml(c.courseName)}</td>
        <td>${c.credits} TC</td>
        <td class="text-end">
          ${isAdmin ? `
            <button class="btn btn-sm me-1" onclick="editCourse(${c.courseId})">Sửa</button>
            <button class="btn btn-sm" data-name="${UI.escapeHtml(c.courseName)}" onclick="deleteCourse(${c.courseId}, this.dataset.name)">Xóa</button>
          ` : '<span class="small">Chỉ xem</span>'}
        </td>
      </tr>
    `).join('');
  }

  UI.renderPagination(document.getElementById('paginationInfo'), document.getElementById('paginationNav'), data, loadCourses);
}

document.getElementById('btnAddCourse').addEventListener('click', () => {
  document.getElementById('courseForm').reset();
  document.getElementById('courseId').value = '';
  document.getElementById('courseModalTitle').textContent = 'Thêm môn học';
  bootstrap.Modal.getOrCreateInstance(document.getElementById('courseModal')).show();
});

async function editCourse(id) {
  const c = await Api.get(`/courses/${id}`);
  document.getElementById('courseId').value = c.courseId;
  document.getElementById('courseCode').value = c.courseCode;
  document.getElementById('courseName').value = c.courseName;
  document.getElementById('credits').value = c.credits;
  document.getElementById('courseModalTitle').textContent = 'Cập nhật môn học';
  bootstrap.Modal.getOrCreateInstance(document.getElementById('courseModal')).show();
}

async function deleteCourse(id, name) {
  if (!confirm(`Xác nhận xóa môn học "${name}"? Toàn bộ điểm của môn học này sẽ bị xóa.`)) return;
  try {
    await Api.del(`/courses/${id}`);
    UI.showToast('Đã xóa môn học.');
    loadCourses(currentPage);
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
}

document.getElementById('courseForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const id = document.getElementById('courseId').value;
  const payload = {
    courseCode: document.getElementById('courseCode').value.trim(),
    courseName: document.getElementById('courseName').value.trim(),
    credits: Number(document.getElementById('credits').value),
  };
  try {
    if (id) {
      await Api.put(`/courses/${id}`, payload);
      UI.showToast('Cập nhật môn học thành công!');
    } else {
      await Api.post('/courses', payload);
      UI.showToast('Thêm môn học thành công!');
    }
    bootstrap.Modal.getInstance(document.getElementById('courseModal')).hide();
    loadCourses(currentPage);
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
});

let t;
document.getElementById('searchInput').addEventListener('input', () => {
  clearTimeout(t);
  t = setTimeout(() => loadCourses(1), 300);
});
document.getElementById('creditsFilter').addEventListener('change', () => loadCourses(1));

loadCourses(1).catch((err) => UI.showToast(err.message, 'danger'));
