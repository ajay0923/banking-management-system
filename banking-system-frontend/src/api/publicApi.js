import axiosClient from './axiosClient.js';

export const publicApi = {
  bankInfo: () => axiosClient.get('/public/bank-info').then((res) => res.data),
};
