import axiosClient from './axiosClient.js';

export const userApi = {
  me: () => axiosClient.get('/users/me').then((res) => res.data),
  createAccount: () => axiosClient.post('/users/accounts').then((res) => res.data),
  myAccount: () => axiosClient.get('/users/accounts/me').then((res) => res.data),
  withdraw: (payload) => axiosClient.post('/users/withdraw', payload).then((res) => res.data),
  transfer: (payload) => axiosClient.post('/users/transfer', payload).then((res) => res.data),
  transactions: () => axiosClient.get('/users/transactions').then((res) => res.data),
};
