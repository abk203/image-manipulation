const TOKEN_KEY = 'lightbox.token';
const USER_KEY = 'lightbox.user';

export const session = {
  get token() { return localStorage.getItem(TOKEN_KEY); },
  get user() { return localStorage.getItem(USER_KEY); },
  save(token, user) { localStorage.setItem(TOKEN_KEY, token); localStorage.setItem(USER_KEY, user); },
  clear() { localStorage.removeItem(TOKEN_KEY); localStorage.removeItem(USER_KEY); },
};

export class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

let onUnauthorized = () => {};
export function setUnauthorizedHandler(fn) { onUnauthorized = fn; }

async function request(path, { method = 'GET', body, json, signal, raw } = {}) {
  const headers = {};
  if (session.token) headers.Authorization = `Bearer ${session.token}`;
  if (json !== undefined) {
    headers['Content-Type'] = 'application/json';
    body = JSON.stringify(json);
  }
  const res = await fetch(path, { method, headers, body, signal });
  if (res.status === 401 && !path.startsWith('/api/auth')) {
    onUnauthorized();
    throw new ApiError(401, 'Your session has ended. Sign in again.');
  }
  if (!res.ok) {
    let message = `Request failed (${res.status})`;
    try {
      const problem = await res.json();
      if (problem.detail) message = problem.detail;
    } catch { /* body wasn't JSON */ }
    throw new ApiError(res.status, message);
  }
  if (raw) return res.blob();
  if (res.status === 204) return null;
  return res.json();
}

export const api = {
  register: (username, password) => request('/api/auth/register', { method: 'POST', json: { username, password } }),
  login: (username, password) => request('/api/auth/login', { method: 'POST', json: { username, password } }),
  operations: () => request('/api/operations'),
  images: () => request('/api/images'),
  upload(file) {
    const form = new FormData();
    form.append('file', file);
    return request('/api/images', { method: 'POST', body: form });
  },
  content: (id) => request(`/api/images/${id}/content`, { raw: true }),
  preview: (id, req, signal) => request(`/api/images/${id}/preview`, { method: 'POST', json: req, raw: true, signal }),
  apply: (id, req) => request(`/api/images/${id}/apply`, { method: 'POST', json: req }),
  remove: (id) => request(`/api/images/${id}`, { method: 'DELETE' }),
};
