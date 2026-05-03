import axiosClient from './axiosClient.js';

export const staffApi = {
  createUser: (payload) => axiosClient.post('/staff/users', payload).then((res) => res.data),
  deleteUser: (userId) => axiosClient.delete(`/staff/users/${userId}`).then((res) => res.data),
  users: (role) => axiosClient.get('/staff/users', { params: role ? { role } : {} }).then((res) => res.data),
  createAccount: (payload) => axiosClient.post('/staff/accounts', payload).then((res) => res.data),
  deleteAccount: (accountId) => axiosClient.delete(`/staff/accounts/${accountId}`).then((res) => res.data),
  freezeAccount: (accountId, frozen) =>
    axiosClient.patch(`/staff/accounts/${accountId}/freeze`, { frozen }).then((res) => res.data),
  accounts: () => axiosClient.get('/staff/accounts').then((res) => res.data),
  deposit: (payload) => axiosClient.post('/staff/deposit', payload).then((res) => res.data),
  transactions: () => axiosClient.get('/staff/transactions').then((res) => res.data),
};
