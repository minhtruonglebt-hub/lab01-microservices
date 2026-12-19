import { ordersApi, notificationsApi } from '../api';

export const orderService = {
  list: params => ordersApi.get('/orders', { params }).then(r => r.data),
  get: id => ordersApi.get('/orders/' + id).then(r => r.data),
  create: body => ordersApi.post('/orders', body).then(r => r.data),
  update: (id, body) => ordersApi.put('/orders/' + id, body).then(r => r.data),
  changeStatus: (id, status) => ordersApi.patch('/orders/' + id + '/status', { status }).then(r => r.data),
  remove: id => ordersApi.delete('/orders/' + id)
};

export const notificationService = {
  list: () => notificationsApi.get('/notifications').then(r => r.data)
};
