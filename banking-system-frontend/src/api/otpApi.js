import axiosClient from './axiosClient.js';

export const otpApi = {
  send: (payload) => axiosClient.post('/otp/send', payload).then((res) => res.data),
  verify: (payload) => axiosClient.post('/otp/verify', payload).then((res) => res.data),
};
