import axiosClient from './axiosClient.js';

export const managerApi = {
  overview: () => axiosClient.get('/manager/overview').then((res) => res.data),
  auditLogs: () => axiosClient.get('/manager/audit-logs').then((res) => res.data),
  users: (role) => axiosClient.get('/manager/users', { params: role ? { role } : {} }).then((res) => res.data),
  accounts: () => axiosClient.get('/manager/accounts').then((res) => res.data),
  transactions: () => axiosClient.get('/manager/transactions').then((res) => res.data),
  staff: () => axiosClient.get('/manager/staff').then((res) => res.data),
  createStaff: (payload) => axiosClient.post('/manager/staff', payload).then((res) => res.data),
  updateStaff: (userId, payload) => axiosClient.put(`/manager/staff/${userId}`, payload).then((res) => res.data),
  deleteStaff: (userId) => axiosClient.delete(`/manager/staff/${userId}`).then((res) => res.data),
  staffActivity: (userId) => axiosClient.get(`/manager/staff/${userId}/activity`).then((res) => res.data),
};
