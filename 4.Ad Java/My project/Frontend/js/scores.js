Layout.init({ activeMenu: 'scores', pageTitle: 'Quản lý Điểm số theo Lớp & Môn học', allowedRoles: ['ADMIN', 'TEACHER'] });

let currentRows = [];

function toLetter(score) {
  if (score === null) return '-';
  if (score >= 8.5) return 'A';
  if (score >= 8.0) return 'B+';
  if (score >= 7.0) return 'B';
  if (score >= 6.5) return 'C+';
  if (score >= 5.5) return 'C';
  if (score >= 5.0) return 'D+';
  if (score >= 4.0) return 'D';
  return 'F';
}

function passBadge(total) {
  if (total === null) return '<span>-</span>';
  return total >= 4.0
    ? 'Đạt'
    : 'Chưa đạt';
}

async function initSelectors() {
  const [semesters, courses, classes] = await Promise.all([
    Api.get('/scores/semesters'),
    Api.get('/courses/all'),
    Api.get('/classes/all'),
  ]);

  document.getElementById('semesterSelect').innerHTML = semesters
    .map((s) => `<option value="${UI.escapeHtml(s)}">${UI.escapeHtml(s)}</option>`).join('');
  document.getElementById('courseSelect').innerHTML = courses
    .map((c) => `<option value="${c.courseId}">${UI.escapeHtml(c.courseCode)} — ${UI.escapeHtml(c.courseName)}</option>`).join('');
  document.getElementById('classSelect').innerHTML = classes
    .map((c) => `<option value="${c.classId}">${UI.escapeHtml(c.className)} (${UI.escapeHtml(c.department)})</option>`).join('');

  await loadSheet();
}

async function loadSheet() {
  const semester = document.getElementById('semesterSelect').value;
  const courseId = document.getElementById('courseSelect').value;
  const classId = document.getElementById('classSelect').value;
  if (!semester || !courseId || !classId) return;

  currentRows = await Api.get('/scores', { semester, courseId, classId });
  const tbody = document.getElementById('scoreTableBody');

  if (!currentRows.length) {
    tbody.innerHTML = '<tr><td colspan="7" class="text-center py-4">Lớp học này chưa có sinh viên.</td></tr>';
    return;
  }

  tbody.innerHTML = currentRows.map((r) => `
    <tr data-student-id="${r.studentId}">
      <td class="fw-semibold">${UI.escapeHtml(r.studentCode)}</td>
      <td>${UI.escapeHtml(r.fullName)}</td>
      <td class="text-center">
        <input type="number" step="0.1" min="0" max="10"
          class="form-control form-control-sm score-input mx-auto mid-input"
          value="${r.midtermScore ?? ''}" placeholder="0 - 10">
      </td>
      <td class="text-center">
        <input type="number" step="0.1" min="0" max="10"
          class="form-control form-control-sm score-input mx-auto fin-input"
          value="${r.finalScore ?? ''}" placeholder="0 - 10">
      </td>
      <td class="text-center fw-bold total-cell">${r.totalScore !== null ? Number(r.totalScore).toFixed(2) : '-'}</td>
      <td class="text-center letter-cell">${UI.escapeHtml(r.letterGrade || '-')}</td>
      <td class="text-center pass-cell">${passBadge(r.totalScore)}</td>
    </tr>
  `).join('');

  tbody.querySelectorAll('tr[data-student-id]').forEach((tr) => {
    const midInput = tr.querySelector('.mid-input');
    const finInput = tr.querySelector('.fin-input');
    const recalc = () => {
      const total = UI.calcTotalScore(midInput.value, finInput.value);
      tr.querySelector('.total-cell').textContent = total !== null ? total.toFixed(2) : '-';
      tr.querySelector('.letter-cell').textContent = toLetter(total);
      tr.querySelector('.pass-cell').innerHTML = passBadge(total);
    };
    midInput.addEventListener('input', recalc);
    finInput.addEventListener('input', recalc);
  });
}

document.getElementById('btnSaveScores').addEventListener('click', async () => {
  const semester = document.getElementById('semesterSelect').value;
  const courseId = Number(document.getElementById('courseSelect').value);
  const classId = Number(document.getElementById('classSelect').value);

  const entries = [];
  let valid = true;
  document.querySelectorAll('#scoreTableBody tr[data-student-id]').forEach((tr) => {
    const studentId = Number(tr.dataset.studentId);
    const midVal = tr.querySelector('.mid-input').value.trim();
    const finVal = tr.querySelector('.fin-input').value.trim();
    if (midVal === '' && finVal === '') return;
    const m = Number(midVal);
    const f = Number(finVal);
    if (midVal === '' || finVal === '' || m < 0 || m > 10 || f < 0 || f > 10) {
      valid = false;
    }
    entries.push({ studentId, midtermScore: m, finalScore: f });
  });

  if (!valid) {
    UI.showToast('Vui lòng nhập đầy đủ điểm giữa kỳ và cuối kỳ trong khoảng 0 - 10.', 'danger');
    return;
  }
  if (!entries.length) {
    UI.showToast('Chưa có dòng điểm nào để lưu.', 'warning');
    return;
  }

  try {
    await Api.post('/scores/batch', { semester, courseId, classId, entries });
    UI.showToast('Đã lưu bảng điểm thành công!');
    await loadSheet();
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
});

['semesterSelect', 'courseSelect', 'classSelect'].forEach((id) => {
  document.getElementById(id).addEventListener('change', () => loadSheet());
});

initSelectors().catch((err) => UI.showToast(err.message, 'danger'));
