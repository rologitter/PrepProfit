import axios from 'axios'

const client = axios.create({
  baseURL: '/api/v1',
  headers: { 'Content-Type': 'application/json' },
})

client.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

client.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  },
)

export default client

export const authApi = {
  login: (data) => client.post('/auth/login', data),
  register: (data) => client.post('/auth/register', data),
}

export const ingredientApi = {
  list: (params) => client.get('/ingredients', { params }),
  get: (id) => client.get(`/ingredients/${id}`),
  create: (data) => client.post('/ingredients', data),
  update: (id, data) => client.put(`/ingredients/${id}`, data),
  delete: (id) => client.delete(`/ingredients/${id}`),
  lowStock: () => client.get('/ingredients/low-stock'),
  expiringSoon: (days = 7) => client.get('/ingredients/expiring-soon', { params: { days } }),
}

export const supplierApi = {
  list: (params) => client.get('/suppliers', { params }),
  get: (id) => client.get(`/suppliers/${id}`),
  create: (data) => client.post('/suppliers', data),
  update: (id, data) => client.put(`/suppliers/${id}`, data),
  delete: (id) => client.delete(`/suppliers/${id}`),
  addPrice: (data) => client.post('/suppliers/prices', data),
  priceHistory: (id) => client.get(`/suppliers/${id}/price-history`),
}

export const recipeApi = {
  list: (params) => client.get('/recipes', { params }),
  get: (id) => client.get(`/recipes/${id}`),
  create: (data) => client.post('/recipes', data),
  update: (id, data) => client.put(`/recipes/${id}`, data),
  delete: (id) => client.delete(`/recipes/${id}`),
  costAnalysis: (id) => client.get(`/recipes/${id}/cost-analysis`),
}

export const batchApi = {
  list: (params) => client.get('/batches', { params }),
  get: (id) => client.get(`/batches/${id}`),
  create: (data) => client.post('/batches', data),
}

export const wasteApi = {
  list: (params) => client.get('/waste', { params }),
  record: (data) => client.post('/waste', data),
}

export const saleApi = {
  list: (params) => client.get('/sales', { params }),
  get: (id) => client.get(`/sales/${id}`),
  record: (data) => client.post('/sales', data),
}

export const inventoryApi = {
  transactions: (params) => client.get('/inventory/transactions', { params }),
  recordTransaction: (data) => client.post('/inventory/transactions', data),
}

export const analyticsApi = {
  dashboard: (start, end) => client.get('/analytics/dashboard', { params: { start, end } }),
}
