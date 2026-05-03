import axiosClient from './axiosClient.js';

export const accountApi = {
  myAccount: () => axiosClient.get('/users/accounts/me').then((res) => res.data),
  createOwnAccount: () => axiosClient.post('/users/accounts').then((res) => res.data),
  deleteOwnAccount: () => axiosClient.delete('/users/accounts/me').then((res) => res.data),
  generatePin: (payload) => axiosClient.post('/users/pin', payload).then((res) => res.data),
  search: (query) => axiosClient.get('/staff/accounts/search', { params: { query } }).then((res) => res.data),
  updateStatus: (accountId, frozen) =>
    axiosClient.patch(`/staff/accounts/${accountId}/status`, { frozen }).then((res) => res.data),
  createForCustomer: (payload) => axiosClient.post('/staff/accounts', payload).then((res) => res.data),
};
