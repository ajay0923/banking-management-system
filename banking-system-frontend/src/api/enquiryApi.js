import axiosClient from './axiosClient.js';

export const enquiryApi = {
  create: (payload) => axiosClient.post('/users/enquiries', payload).then((res) => res.data),
  own: () => axiosClient.get('/users/enquiries').then((res) => res.data),
  tickets: () => axiosClient.get('/staff/tickets').then((res) => res.data),
  assign: (ticketId) => axiosClient.post(`/staff/tickets/${ticketId}/assign`).then((res) => res.data),
  resolve: (ticketId, comments) => axiosClient.post(`/staff/tickets/${ticketId}/resolve`, { comments }).then((res) => res.data),
};
