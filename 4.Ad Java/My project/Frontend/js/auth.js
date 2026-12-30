window.Auth = {
  getToken() {
    return localStorage.getItem('sms_token');
  },
  getUser() {
    try {
      return JSON.parse(localStorage.getItem('sms_user') || 'null');
    } catch {
      return null;
    }
  },
  saveSession(loginResponse) {
    localStorage.setItem('sms_token', loginResponse.token);
    localStorage.setItem('sms_user', JSON.stringify({
      accountId: loginResponse.accountId,
      username: loginResponse.username,
      email: loginResponse.email,
      role: loginResponse.role,
      fullName: loginResponse.fullName,
      studentId: loginResponse.studentId,
    }));
  },
  logout() {
    localStorage.removeItem('sms_token');
    localStorage.removeItem('sms_user');
    window.location.href = 'login.html';
  },
  requireAuth(allowedRoles = []) {
    const token = this.getToken();
    const user = this.getUser();
    if (!token || !user) {
      window.location.href = 'login.html';
      return null;
    }
    if (allowedRoles.length > 0 && !allowedRoles.includes(user.role)) {
      alert('Bạn không có quyền truy cập trang này.');
      this.redirectHome(user.role);
      return null;
    }
    return user;
  },
  redirectHome(role) {
    if (role === 'STUDENT') window.location.href = 'student-portal.html';
    else if (role === 'TEACHER') window.location.href = 'scores.html';
    else window.location.href = 'students.html';
  },
  roleLabel(role) {
    const map = { ADMIN: 'Admin', TEACHER: 'Giảng viên', STUDENT: 'Sinh viên' };
    return map[role] || role;
  },
};
