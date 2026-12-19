import { productsApi } from '../api';

const resource = path => ({
  list: params => productsApi.get(path, { params }).then(r => r.data),
  get: id => productsApi.get(path + '/' + id).then(r => r.data),
  create: body => productsApi.post(path, body).then(r => r.data),
  update: (id, body) => productsApi.put(path + '/' + id, body).then(r => r.data),
  remove: id => productsApi.delete(path + '/' + id)
});

export const catalogService = {
  products: resource('/products'),
  categories: resource('/categories'),
  brands: resource('/brands'),
  images: {
    list: productId => productsApi.get('/products/' + productId + '/images').then(r => r.data),
    create: (productId, body) => productsApi.post('/products/' + productId + '/images', body).then(r => r.data),
    update: (id, body) => productsApi.put('/product-images/' + id, body).then(r => r.data),
    remove: id => productsApi.delete('/product-images/' + id)
  }
};
