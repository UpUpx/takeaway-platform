import axios from 'axios'

const api = axios.create({ baseURL: '/api' })
api.interceptors.request.use(config => {
  const token = sessionStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  if (config.method === 'get') config.params = { ...config.params, _t: Date.now() }
  return config
})

export const merchant = {
  getProducts: () => api.get('/merchant/products'),
  createProduct: data => api.post('/merchant/products', data),
  updateProduct: (id, data) => api.put(`/merchant/products/${id}`, data),
  deleteProduct: id => api.delete(`/merchant/products/${id}`),
  getOrders: () => api.get('/merchant/orders'),
  acceptOrder: id => api.post(`/merchant/orders/${id}/accept`),
  deliverOrder: id => api.post(`/merchant/orders/${id}/deliver`)
}
