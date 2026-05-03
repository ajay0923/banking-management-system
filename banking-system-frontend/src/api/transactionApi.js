import axiosClient from './axiosClient.js';

export const transactionApi = {
  myTransactions: () => axiosClient.get('/users/transactions').then((res) => res.data),
  transfer: (payload) => axiosClient.post('/users/transfer', payload).then((res) => res.data),
  deposit: (payload) => axiosClient.post('/staff/deposit', payload).then((res) => res.data),
  all: () => axiosClient.get('/staff/transactions').then((res) => res.data),
  statement: (params) => axiosClient.get('/users/statements/download', { params, responseType: 'blob' }),
};
