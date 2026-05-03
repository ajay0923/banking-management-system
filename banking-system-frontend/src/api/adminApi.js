import axiosClient from './axiosClient.js';

export const adminApi = {
  branches: () => axiosClient.get('/admin/branches').then((res) => res.data),
  createBranch: (payload) => axiosClient.post('/admin/branches', payload).then((res) => res.data),
  updateBranch: (branchId, payload) => axiosClient.put(`/admin/branches/${branchId}`, payload).then((res) => res.data),
  users: (role) => axiosClient.get('/admin/users', { params: role ? { role } : {} }).then((res) => res.data),
  createUser: (payload) => axiosClient.post('/admin/users', payload).then((res) => res.data),
  updateUser: (userId, payload) => axiosClient.put(`/admin/users/${userId}`, payload).then((res) => res.data),
  deleteUser: (userId) => axiosClient.delete(`/admin/users/${userId}`).then((res) => res.data),
  userActivity: (userId) => axiosClient.get(`/admin/users/${userId}/activity`).then((res) => res.data),
};
