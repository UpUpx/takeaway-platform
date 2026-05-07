import axios from 'axios'

const api = axios.create({
  baseURL: '/api'
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

export const auth = {
  login: data => api.post('/auth/login', data),
  register: data => api.post('/auth/register', data)
}

export const products = {
  getAll: () => api.get('/products'),
  create: data => api.post('/products', data)
}

export const cart = {
  get: userId => api.get(`/cart/${userId}`),
  add: data => api.post('/cart', data),
  clear: userId => api.delete(`/cart/${userId}`)
}

export const orders = {
  create: data => api.post('/orders', data),
  getByUser: userId => api.get(`/orders/${userId}`)
}
