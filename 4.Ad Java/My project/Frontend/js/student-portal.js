const user = Auth.requireAuth(['STUDENT']);
if (user) {
  document.getElementById('studentHeaderName').textContent = user.fullName || user.username;
}

function switchTab(tabName) {
  ['transcript', 'profile', 'courses', 'password'].forEach((t) => {
    document.getElementById(`tab-${t}`).classList.toggle('d-none', t !== tabName);
  });
  document.querySelectorAll('#student-sidebar .sms-nav-link').forEach((a) => {
    a.classList.toggle('active', a.dataset.tab === tabName);
  });
}

document.querySelectorAll('#student-sidebar .sms-nav-link').forEach((a) => {
  a.addEventListener('click', (e) => {
    e.preventDefault();
    switchTab(a.dataset.tab);
  });
});

async function loadTranscript(semester = '') {
  const data = await Api.get('/scores/my', { semester });
  document.getElementById('kpiGpa').textContent = data.cumulativeGpa !== null ? data.cumulativeGpa.toFixed(2) : '-';
  document.getElementById('kpiCredits').textContent = `${data.accumulatedCredits} TC`;
  document.getElementById('kpiRank').textContent = data.academicRank;

  const sel = document.getElementById('semesterSelect');
  if (sel.options.length === 1 && data.semesters.length) {
    data.semesters.forEach((s) => {
      sel.insertAdjacentHTML('beforeend', `<option value="${UI.escapeHtml(s)}">${UI.escapeHtml(s)}</option>`);
    });
  }

  const tbody = document.getElementById('transcriptBody');
  if (!data.scores.length) {
    tbody.innerHTML = '<tr><td colspan="9" class="text-center py-4">Chưa có điểm trong học kỳ này.</td></tr>';
    return;
  }

  tbody.innerHTML = data.scores.map((s) => `
    <tr>
      <td>${UI.escapeHtml(s.semester)}</td>
      <td class="fw-semibold">${UI.escapeHtml(s.courseCode)}</td>
      <td>${UI.escapeHtml(s.courseName)}</td>
      <td class="text-center">${s.credits}</td>
      <td class="text-center">${s.midtermScore ?? '-'}</td>
      <td class="text-center">${s.finalScore ?? '-'}</td>
      <td class="text-center fw-bold">${s.totalScore ?? '-'}</td>
      <td class="text-center">${UI.escapeHtml(s.letterGrade)}</td>
      <td class="text-center">
        ${s.passed === true
          ? 'Đạt'
          : 'Chưa đạt'}
      </td>
    </tr>
  `).join('');
}

async function loadProfileAndCourses() {
  const [profile, courses] = await Promise.all([
    Api.get('/students/me'),
    Api.get('/courses/all'),
  ]);
  document.getElementById('studentHeaderName').textContent = `${profile.fullName} (${profile.studentCode})`;
  document.getElementById('pCode').value = profile.studentCode;
  document.getElementById('pName').value = profile.fullName;
  document.getElementById('pClass').value = `${profile.className} — ${profile.department}`;
  document.getElementById('pEmail').value = profile.email;
  document.getElementById('pDob').value = profile.dob || '';
  document.getElementById('pGender').value = profile.gender || 'MALE';
  document.getElementById('pPhone').value = profile.phone || '';
  document.getElementById('pAddress').value = profile.address || '';

  document.getElementById('myClassInfo').innerHTML = `
    <strong>Lớp:</strong> ${UI.escapeHtml(profile.className)} &middot;
    <strong>Khoa:</strong> ${UI.escapeHtml(profile.department)} &middot;
    <strong>Niên khóa:</strong> ${UI.escapeHtml(profile.academicYear)}
  `;

  document.getElementById('courseListBody').innerHTML = courses.map((c) => `
    <tr>
      <td class="fw-semibold">${UI.escapeHtml(c.courseCode)}</td>
      <td>${UI.escapeHtml(c.courseName)}</td>
      <td>${c.credits} tín chỉ</td>
    </tr>
  `).join('');
}

document.getElementById('semesterSelect').addEventListener('change', (e) => loadTranscript(e.target.value));

document.getElementById('profileForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    await Api.put('/students/me', {
      dob: document.getElementById('pDob').value || null,
      gender: document.getElementById('pGender').value,
      phone: document.getElementById('pPhone').value.trim(),
      address: document.getElementById('pAddress').value.trim(),
    });
    UI.showToast('Cập nhật thông tin cá nhân thành công!');
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
});

document.getElementById('studentPwForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const currentPassword = document.getElementById('spCurrent').value;
  const newPassword = document.getElementById('spNew').value;
  const confirm = document.getElementById('spConfirm').value;
  if (newPassword !== confirm) {
    UI.showToast('Mật khẩu xác nhận không khớp.', 'danger');
    return;
  }
  try {
    await Api.post('/auth/change-password', { currentPassword, newPassword });
    UI.showToast('Đổi mật khẩu thành công!');
    e.target.reset();
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
});

Promise.all([loadTranscript(), loadProfileAndCourses()])
  .catch((err) => UI.showToast(err.message, 'danger'));
