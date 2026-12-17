import axios from 'axios';

const BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1';

const api = axios.create({ baseURL: BASE_URL });

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401) {
      localStorage.clear();
      window.location.href = '/';
    }
    return Promise.reject(err);
  }
);

export const authApi = {
  login: (data) => api.post('/auth/login', data),
};

export const incidentApi = {
  getAll: () => api.get('/dispatch/incidents'),
  create: (data) => api.post('/dispatch/incident', data),
  assign: (id) => api.post(`/dispatch/assign/${id}`),
  complete: (id) => api.patch(`/dispatch/complete/${id}`),
  getDispatch: (incidentId) => api.get(`/dispatch/incident/${incidentId}`),
};

export const teamApi = {
  getAll: () => api.get('/teams'),
  updateStatus: (id, status) => api.patch(`/teams/${id}/status`, { status }),
};

export const facilityApi = {
  getAll: () => api.get('/facilities'),
  updateOccupancy: (id, occupancy) => api.patch(`/facilities/${id}/occupancy`, { occupancy }),
};

export const reportApi = {
  getSummary: () => api.get('/reports/summary'),
  getStats:   () => api.get('/reports/stats'),
};

export default api;
