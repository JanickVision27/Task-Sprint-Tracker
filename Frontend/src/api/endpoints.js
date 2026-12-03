import api from './client';

// Health check (wakes up Render container when user visits Login/Register)
export const healthApi = {
  check: () => api.get('/health'),
};

// Auth
export const authApi = {
  login: (email, password) => api.post('/auth/login', { email, password }),
  register: (data) => api.post('/auth/register', data),

  // Forgot password: step 1 asks the backend to email a single-use reset link via Brevo.
  // The response is intentionally generic (it never says whether the account exists).
  forgotPassword: (email) => api.post('/auth/forgot-password', { email }),

  // Step 2 checks the link before rendering the form, so expired links show a friendly state.
  validateResetToken: (token) => api.get('/auth/reset-password/validate', { params: { token } }),

  // Step 3 stores the new BCrypt-hashed password and burns the token.
  resetPassword: (token, newPassword) =>
    api.post('/auth/reset-password', { token, newPassword }),
};

// Users
export const userApi = {
  getAll: () => api.get('/users'),
  // Only MANAGER accounts can own a project, so the "Assign manager" picker asks for
  // exactly those instead of filtering a full user list in the browser.
  getManagers: () => api.get('/users', { params: { role: 'MANAGER' } }),
};

// Projects
export const projectApi = {
  getAll: () => api.get('/projects'),
  create: (data) => api.post('/projects', data),
  getById: (id) => api.get(`/projects/${id}`),
  delete: (id) => api.delete(`/projects/${id}`),
};

// Sprints
export const sprintApi = {
  getAll: (projectId) => api.get(`/sprints/project/${projectId}`),
  create: (data) => api.post('/sprints', data),
  delete: (id) => api.delete(`/sprints/${id}`),
};

// Tasks
export const taskApi = {
  getBySprint: (sprintId) => api.get(`/tasks/sprint/${sprintId}`),
  create: (data) => api.post('/tasks', data),
  update: (taskId, data) => api.put(`/tasks/${taskId}`, data),
  delete: (taskId) => api.delete(`/tasks/${taskId}`),
};
