const loginForm = document.getElementById('loginForm');
const forgotSection = document.getElementById('forgotSection');
const heading = document.getElementById('auth-heading');

document.getElementById('linkForgot').addEventListener('click', (e) => {
  e.preventDefault();
  loginForm.classList.add('d-none');
  forgotSection.classList.remove('d-none');
  heading.textContent = 'KHÔI PHỤC MẬT KHẨU';
});

document.getElementById('linkBackLogin').addEventListener('click', (e) => {
  e.preventDefault();
  forgotSection.classList.add('d-none');
  loginForm.classList.remove('d-none');
  heading.textContent = 'ĐĂNG NHẬP HỆ THỐNG';
});

loginForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  const btn = document.getElementById('btnLogin');
  btn.disabled = true;
  try {
    const res = await Api.post('/auth/login', {
      identifier: document.getElementById('identifier').value.trim(),
      password: document.getElementById('password').value,
    });
    Auth.saveSession(res);
    Auth.redirectHome(res.role);
  } catch (err) {
    UI.showToast(err.message, 'danger');
  } finally {
    btn.disabled = false;
  }
});

document.getElementById('sendOtpForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    const email = document.getElementById('fpEmail').value.trim();
    const res = await Api.post('/auth/forgot-password', { email });
    const box = document.getElementById('otpDemoBox');
    box.classList.remove('d-none');
    box.innerHTML = `${UI.escapeHtml(res.message)}<br>Mã OTP (demo): <strong>${UI.escapeHtml(res.demoOtp)}</strong>`;
    UI.showToast('Đã tạo mã OTP thành công!');
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
});

document.getElementById('resetPwForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    const email = document.getElementById('fpEmail').value.trim();
    const otpCode = document.getElementById('fpOtp').value.trim();
    const newPassword = document.getElementById('fpNewPassword').value;
    const res = await Api.post('/auth/reset-password', { email, otpCode, newPassword });
    UI.showToast(res.message);
    document.getElementById('linkBackLogin').click();
  } catch (err) {
    UI.showToast(err.message, 'danger');
  }
});
