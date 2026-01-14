import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 响应拦截器
api.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

// 车险政策 API
export const policyApi = {
  list: (params) => api.get('/policies', { params }),
  get: (id) => api.get(`/policies/${id}`),
  create: (data) => api.post('/policies', data),
  update: (id, data) => api.put(`/policies/${id}`, data),
  delete: (id) => api.delete(`/policies/${id}`)
}

// 车型 API
export const carTypeApi = {
  list: (params) => api.get('/car-types', { params }),
  get: (id) => api.get(`/car-types/${id}`),
  create: (data) => api.post('/car-types', data),
  update: (id, data) => api.put(`/car-types/${id}`, data),
  delete: (id) => api.delete(`/car-types/${id}`)
}

// 承保公司 API
export const companyApi = {
  list: (params) => api.get('/insurance-companies', { params }),
  get: (id) => api.get(`/insurance-companies/${id}`),
  create: (data) => api.post('/insurance-companies', data),
  update: (id, data) => api.put(`/insurance-companies/${id}`, data),
  delete: (id) => api.delete(`/insurance-companies/${id}`)
}

// 承保区域 API
export const areaApi = {
  list: (params) => api.get('/coverage-areas', { params }),
  get: (id) => api.get(`/coverage-areas/${id}`),
  create: (data) => api.post('/coverage-areas', data),
  update: (id, data) => api.put(`/coverage-areas/${id}`, data),
  delete: (id) => api.delete(`/coverage-areas/${id}`)
}

export default api
