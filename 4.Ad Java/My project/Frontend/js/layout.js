window.Layout = {
  init({ activeMenu, pageTitle, allowedRoles = ['ADMIN', 'TEACHER'] }) {
    const user = Auth.requireAuth(allowedRoles);
    if (!user) return null;

    const menuItems = [
      { id: 'students', label: 'Quản lý Sinh viên', href: 'students.html', roles: ['ADMIN', 'TEACHER'] },
      { id: 'classes', label: 'Quản lý Lớp học', href: 'classes.html', roles: ['ADMIN', 'TEACHER'] },
      { id: 'courses', label: 'Quản lý Môn học', href: 'courses.html', roles: ['ADMIN', 'TEACHER'] },
      { id: 'scores', label: 'Quản lý Điểm số', href: 'scores.html', roles: ['ADMIN', 'TEACHER'] },
      { id: 'reports', label: 'Thống kê & Báo cáo', href: 'reports.html', roles: ['ADMIN', 'TEACHER'] },
      { id: 'accounts', label: 'Tài khoản & Quyền', href: 'accounts.html', roles: ['ADMIN'] },
    ];

    const navHtml = menuItems
      .filter((item) => item.roles.includes(user.role))
      .map((item) => `
        <a class="sms-nav-link ${item.id === activeMenu ? 'active' : ''}" href="${item.href}">
          
          <span>${item.label}</span>
        </a>
      `).join('');

    const sidebarEl = document.getElementById('sms-sidebar');
    if (sidebarEl) {
      sidebarEl.innerHTML = `
        <nav class="sms-nav">${navHtml}</nav>
      `;
    }

    const topbarEl = document.getElementById('sms-topbar');
    if (topbarEl) {
      topbarEl.innerHTML = `
        <div class="d-flex align-items-center gap-2">
          <h1 class="sms-page-title">SMS — ${UI.escapeHtml(pageTitle)}</h1>
        </div>
        <div class="d-flex align-items-center gap-3">
          <span class="small d-none d-sm-inline">
            <strong>${UI.escapeHtml(user.fullName || user.username)}</strong> (${Auth.roleLabel(user.role)})
          </span>
          <button class="btn btn-sm" id="btn-open-change-pw">
            Đổi mật khẩu
          </button>
          <button class="btn btn-sm" id="btn-logout">
            Đăng xuất
          </button>
        </div>
      `;

      document.getElementById('btn-logout').addEventListener('click', () => Auth.logout());
      this.injectChangePasswordModal();
      document.getElementById('btn-open-change-pw').addEventListener('click', () => {
        bootstrap.Modal.getOrCreateInstance(document.getElementById('changePwModal')).show();
      });
    }

    return user;
  },

  injectChangePasswordModal() {
    if (document.getElementById('changePwModal')) return;
    const div = document.createElement('div');
    div.innerHTML = `
      <div class="modal fade" id="changePwModal" tabindex="-1">
        <div class="modal-dialog modal-dialog-centered">
          <div class="modal-content">
            <form id="changePwForm">
              <div class="modal-header">
                <h5 class="modal-title">Đổi mật khẩu</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
              </div>
              <div class="modal-body">
                <div class="mb-3">
                  <label class="form-label">Mật khẩu hiện tại</label>
                  <input type="password" class="form-control" id="cpCurrent" required>
                </div>
                <div class="mb-3">
                  <label class="form-label">Mật khẩu mới (tối thiểu 6 ký tự)</label>
                  <input type="password" class="form-control" id="cpNew" minlength="6" required>
                </div>
                <div class="mb-2">
                  <label class="form-label">Xác nhận mật khẩu mới</label>
                  <input type="password" class="form-control" id="cpConfirm" minlength="6" required>
                </div>
              </div>
              <div class="modal-footer">
                <button type="button" class="btn" data-bs-dismiss="modal">Hủy</button>
                <button type="submit" class="btn">Cập nhật</button>
              </div>
            </form>
          </div>
        </div>
      </div>
    `;
    document.body.appendChild(div);
    document.getElementById('changePwForm').addEventListener('submit', async (e) => {
      e.preventDefault();
      const currentPassword = document.getElementById('cpCurrent').value;
      const newPassword = document.getElementById('cpNew').value;
      const confirm = document.getElementById('cpConfirm').value;
      if (newPassword !== confirm) {
        UI.showToast('Mật khẩu xác nhận không khớp.', 'danger');
        return;
      }
      try {
        await Api.post('/auth/change-password', { currentPassword, newPassword });
        UI.showToast('Đổi mật khẩu thành công!');
        e.target.reset();
        bootstrap.Modal.getInstance(document.getElementById('changePwModal')).hide();
      } catch (err) {
        UI.showToast(err.message, 'danger');
      }
    });
  },
};
