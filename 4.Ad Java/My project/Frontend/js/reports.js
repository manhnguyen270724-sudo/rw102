Layout.init({ activeMenu: 'reports', pageTitle: 'Thống kê & Báo cáo Học lực', allowedRoles: ['ADMIN', 'TEACHER'] });

async function initFilters() {
  const [semesters, departments, classes] = await Promise.all([
    Api.get('/scores/semesters'),
    Api.get('/classes/departments'),
    Api.get('/classes/all'),
  ]);

  semesters.forEach((s) => document.getElementById('semesterFilter')
    .insertAdjacentHTML('beforeend', `<option value="${UI.escapeHtml(s)}">${UI.escapeHtml(s)}</option>`));
  departments.forEach((d) => document.getElementById('deptFilter')
    .insertAdjacentHTML('beforeend', `<option value="${UI.escapeHtml(d)}">${UI.escapeHtml(d)}</option>`));
  classes.forEach((c) => document.getElementById('classFilter')
    .insertAdjacentHTML('beforeend', `<option value="${c.classId}">${UI.escapeHtml(c.className)}</option>`));

  await loadReport();
}

function getParams() {
  return {
    semester: document.getElementById('semesterFilter').value,
    department: document.getElementById('deptFilter').value,
    classId: document.getElementById('classFilter').value,
  };
}

async function loadReport() {
  const data = await Api.get('/reports/summary', getParams());
  document.getElementById('kpiPassRate').textContent = `${data.passRate}%`;
  document.getElementById('kpiGoodRate').textContent = `${data.goodOrExcellentRate}%`;
  document.getElementById('kpiWeakCount').textContent = `${data.weakCount} SV`;

  const tbody = document.getElementById('reportTableBody');
  if (!data.classBreakdown.length) {
    tbody.innerHTML = '<tr><td colspan="8" class="text-center py-4">Không có dữ liệu thống kê.</td></tr>';
    return;
  }

  tbody.innerHTML = data.classBreakdown.map((r) => `
    <tr>
      <td class="fw-semibold">${UI.escapeHtml(r.className)}</td>
      <td>${UI.escapeHtml(r.department)}</td>
      <td class="text-center">${r.totalStudents}</td>
      <td class="text-center">${r.excellentCount}</td>
      <td class="text-center">${r.goodCount}</td>
      <td class="text-center">${r.averageCount}</td>
      <td class="text-center">${r.weakCount}</td>
      <td class="text-center fw-semibold">${r.passRate}%</td>
    </tr>
  `).join('');
}

document.getElementById('btnExportCsv').addEventListener('click', async () => {
  try {
    const blob = await Api.blob('/reports/export/csv', getParams());
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'bao-cao-hoc-luc.csv';
    a.click();
    URL.revokeObjectURL(url);
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
});

['semesterFilter', 'deptFilter', 'classFilter'].forEach((id) => {
  document.getElementById(id).addEventListener('change', () => loadReport());
});

initFilters().catch((err) => UI.showToast(err.message, 'danger'));
