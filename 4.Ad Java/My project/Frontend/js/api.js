const API_BASE = localStorage.getItem('sms_api_base') || 'http://localhost:8082/api';

function getAuthHeaders(isJson = true) {
  const headers = {};
  if (isJson) {
    headers['Content-Type'] = 'application/json';
  }
  const token = localStorage.getItem('sms_token');
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  return headers;
}

async function apiRequest(path, options = {}) {
  const { method = 'GET', body, params, isBlob = false } = options;
  let url = `${API_BASE}${path}`;
  if (params) {
    const qs = new URLSearchParams();
    Object.entries(params).forEach(([k, v]) => {
      if (v !== null && v !== undefined && v !== '') {
        qs.append(k, v);
      }
    });
    const str = qs.toString();
    if (str) url += `?${str}`;
  }

  const res = await fetch(url, {
    method,
    headers: getAuthHeaders(body !== undefined),
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (res.status === 401 && !path.startsWith('/auth/login')) {
    localStorage.removeItem('sms_token');
    localStorage.removeItem('sms_user');
    window.location.href = 'login.html';
    throw new Error('Phiên đăng nhập đã hết hạn.');
  }

  if (!res.ok) {
    let errMsg = `Lỗi ${res.status}`;
    try {
      const data = await res.json();
      errMsg = data.message || errMsg;
    } catch {
      // ignore non-JSON body
    }
    throw new Error(errMsg);
  }

  if (res.status === 204) return null;
  if (isBlob) return res.blob();
  return res.json();
}

window.Api = {
  get: (path, params) => apiRequest(path, { method: 'GET', params }),
  post: (path, body) => apiRequest(path, { method: 'POST', body }),
  put: (path, body) => apiRequest(path, { method: 'PUT', body }),
  del: (path) => apiRequest(path, { method: 'DELETE' }),
  blob: (path, params) => apiRequest(path, { method: 'GET', params, isBlob: true }),
};
