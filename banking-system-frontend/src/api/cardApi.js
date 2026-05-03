import axiosClient from './axiosClient.js';

export const cardApi = {
  own: () => axiosClient.get('/users/cards').then((res) => res.data),
  request: () => axiosClient.post('/users/cards/request').then((res) => res.data),
  block: (cardId) => axiosClient.post(`/users/cards/${cardId}/block`).then((res) => res.data),
  pendingApprovals: () =>
    axiosClient.get('/staff/cards', { params: { status: 'PENDING_APPROVAL' } }).then((res) => res.data),
  approve: (cardId) => axiosClient.post(`/staff/cards/${cardId}/approve`).then((res) => res.data),
};
