import api from './api';

export const notificationAPI = {
  getNotifications: () => api.get('/api/notifications'),
  getUnreadNotifications: () => api.get('/api/notifications/unread'),
  getUnreadCount: () => api.get('/api/notifications/count'),
  markAsRead: (id) => api.put(`/api/notifications/${id}/read`),
  markAllAsRead: () => api.put('/api/notifications/read-all'),
};

