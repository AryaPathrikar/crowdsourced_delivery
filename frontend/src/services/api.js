import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

// Create axios instance with default config
const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token to requests if available
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Handle 401 errors (unauthorized)
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Auth API
export const authAPI = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
};

// Customer API
export const customerAPI = {
  createDelivery: (data) => api.post('/customer/deliveries', data),
  getMyDeliveries: () => api.get('/customer/deliveries'),
  updateDeliveryStatus: (id, status) => 
    api.put(`/customer/deliveries/${id}/status?status=${status}`),
  calculatePrice: (pickupLat, pickupLng, dropLat, dropLng) =>
    api.get('/customer/deliveries/calculate-price', {
      params: { pickupLat, pickupLng, dropLat, dropLng }
    }),
};

// Commuter API
export const commuterAPI = {
  getOpenDeliveries: () => api.get('/commuter/deliveries/open'),
  acceptDelivery: (id) => api.post(`/commuter/deliveries/${id}/accept`),
  getMyDeliveries: () => api.get('/commuter/deliveries'),
  updateDeliveryStatus: (id, status) => 
    api.put(`/commuter/deliveries/${id}/status?status=${status}`),
};

export default api;

