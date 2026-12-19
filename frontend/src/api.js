import axios from 'axios';
export const productsApi = axios.create({ baseURL: import.meta.env.VITE_PRODUCT_API_URL || 'http://localhost:8081/api', timeout: 10000 });
export const ordersApi = axios.create({ baseURL: import.meta.env.VITE_ORDER_API_URL || 'http://localhost:8082/api', timeout: 10000 });
export const notificationsApi = axios.create({ baseURL: import.meta.env.VITE_NOTIFICATION_API_URL || '/notification-api', timeout: 10000 });
