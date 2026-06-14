import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器：自动添加 Token
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：处理 401 未授权
request.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      ElMessage.warning('登录已过期，请重新登录')
      router.push('/login')
    }
    return Promise.reject(error)
  }
)

// 认证 API
export const authApi = {
  login: (data) => request.post('/auth/login', data),
  logout: () => request.post('/auth/logout'),
  getUserInfo: () => request.get('/auth/userinfo')
}

// 物料 API
export const materialApi = {
  list: (params) => request.get('/material/list', { params }),
  all: () => request.get('/material/all'),
  getById: (id) => request.get(`/material/${id}`),
  save: (data) => request.post('/material', data),
  update: (data) => request.put('/material', data),
  delete: (id) => request.delete(`/material/${id}`)
}

// 包装 API
export const packagingApi = {
  list: (params) => request.get('/packaging/list', { params }),
  all: () => request.get('/packaging/all'),
  getById: (id) => request.get(`/packaging/${id}`),
  save: (data) => request.post('/packaging', data),
  update: (data) => request.put('/packaging', data),
  delete: (id) => request.delete(`/packaging/${id}`)
}

// 供应商 API
export const supplierApi = {
  list: (params) => request.get('/supplier/list', { params }),
  all: () => request.get('/supplier/all'),
  getById: (id) => request.get(`/supplier/${id}`),
  save: (data) => request.post('/supplier', data),
  update: (data) => request.put('/supplier', data),
  delete: (id) => request.delete(`/supplier/${id}`)
}

// 库存 API
export const inventoryApi = {
  list: (params) => request.get('/inventory/list', { params }),
  all: () => request.get('/inventory/all'),
  getById: (id) => request.get(`/inventory/${id}`),
  save: (data) => request.post('/inventory', data),
  update: (data) => request.put('/inventory', data),
  delete: (id) => request.delete(`/inventory/${id}`),
  lowStock: () => request.get('/inventory/lowStock'),
  highStock: () => request.get('/inventory/highStock')
}

// 入库单 API
export const inboundApi = {
  list: (params) => request.get('/inbound/list', { params }),
  getById: (id) => request.get(`/inbound/${id}`),
  getDetails: (id) => request.get(`/inbound/${id}/details`),
  getKanbans: (id) => request.get(`/inbound/${id}/kanbans`),
  getPrintData: (id) => request.get(`/inbound/${id}/print`),
  save: (data) => request.post('/inbound', data),
  update: (data) => request.put('/inbound', data),
  delete: (id) => request.delete(`/inbound/${id}`),
  confirm: (data) => request.post('/inbound/confirm', data),
  trace: (materialCode) => request.get(`/inbound/trace/${materialCode}`)
}

// 出库单 API
export const outboundApi = {
  list: (params) => request.get('/outbound/list', { params }),
  getById: (id) => request.get(`/outbound/${id}`),
  getDetails: (id) => request.get(`/outbound/${id}/details`),
  save: (data) => request.post('/outbound', data),
  update: (data) => request.put('/outbound', data),
  delete: (id) => request.delete(`/outbound/${id}`),
  confirm: (data) => request.post('/outbound/confirm', data)
}

// 条码 API
export const barcodeApi = {
  list: (params) => request.get('/barcode/list', { params }),
  save: (data) => request.post('/barcode', data),
  update: (data) => request.put('/barcode', data),
  delete: (id) => request.delete(`/barcode/${id}`)
}

// 需求单 API
export const demandApi = {
  list: (params) => request.get('/demand/list', { params }),
  save: (data) => request.post('/demand', data),
  saveBatch: (data) => request.post('/demand/batch', data),
  update: (data) => request.put('/demand', data),
  delete: (id) => request.delete(`/demand/${id}`)
}

// 看板 API
export const kanbanApi = {
  list: (params) => request.get('/kanban/list', { params }),
  all: () => request.get('/kanban/all'),
  getById: (id) => request.get(`/kanban/${id}`),
  getPrintData: (id) => request.get(`/kanban/${id}/print`),
  byInbound: (inboundOrderId) => request.get(`/kanban/byInbound/${inboundOrderId}`),
  save: (data) => request.post('/kanban', data),
  saveBatch: (data) => request.post('/kanban/batch', data),
  update: (data) => request.put('/kanban', data),
  delete: (id) => request.delete(`/kanban/${id}`),
  reset: (id) => request.post(`/kanban/reset/${id}`),
  markPrinted: (id) => request.post(`/kanban/markPrinted/${id}`),
  markPrintedBatch: (ids) => request.post('/kanban/markPrintedBatch', ids),
  confirmInbound: (id, operator) => request.post(`/kanban/confirmInbound/${id}`, null, { params: { operator } }),
  scan: (data) => request.post('/kanban/scan', data),
  trace: (kanbanNo) => request.get(`/kanban/trace/${kanbanNo}`)
}

export default request
