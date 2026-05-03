import axiosClient from './axiosClient.js';

export const authApi = {
  login: (payload) => axiosClient.post('/auth/login', payload).then((res) => res.data),
  register: (payload) => axiosClient.post('/auth/register', payload).then((res) => res.data),
};
