import axios from 'axios'

const api = axios.create({
  baseURL: '/api'
})

api.interceptors.request.use(config => {
  const token = sessionStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

export const auth = {
  login: data => api.post('/auth/login', data),
  register: data => api.post('/auth/register', data),
  getMerchants: () => api.get('/auth/merchants')
}

export const products = {
  getAll: (merchantId) => api.get('/products', { params: merchantId ? { merchantId } : {} }),
  create: data => api.post('/products', data)
}

export const cart = {
  get: userId => api.get(`/cart/${userId}`),
  add: data => api.post('/cart', data),
  updateQuantity: (itemId, quantity) => api.put(`/cart/${itemId}/quantity`, { quantity }),
  clear: userId => api.delete(`/cart/${userId}`)
}

export const orders = {
  create: data => api.post('/orders', data),
  getByUser: userId => api.get(`/orders/${userId}`),
  pay: id => api.post(`/orders/${id}/pay`),
  complete: id => api.post(`/orders/${id}/complete`)
}

export const admin = {
  getStats: (ids) => api.get('/admin/stats', { params: ids?.length ? { merchantIds: ids.join(',') } : {} }),
  getAllOrders: (ids) => api.get('/admin/orders', { params: ids?.length ? { merchantIds: ids.join(',') } : {} }),
  getProducts: (ids) => api.get('/admin/products', { params: ids?.length ? { merchantIds: ids.join(',') } : {} }),
  acceptOrder: id => api.post(`/admin/orders/${id}/accept`),
  deliverOrder: id => api.post(`/admin/orders/${id}/deliver`),
  createProduct: data => api.post('/admin/products', data),
  updateProduct: (id, data) => api.put(`/admin/products/${id}`, data),
  deleteProduct: id => api.delete(`/admin/products/${id}`),
  getAllUsers: () => api.get('/admin/users')
}
