// src/services/request.js
import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
  baseURL: '/api', // 通过 Vite 代理到 http://localhost:8888
  timeout: 15000
})

// 请求拦截器：自动注入 token
service.interceptors.request.use(
  (config) => {
    // 用户端Token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    
    // 管理端Token
    const adminToken = localStorage.getItem('adminToken')
    if (adminToken) {
      config.headers['Admin-Token'] = adminToken
    }
    
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器
service.interceptors.response.use(
  (response) => {
    const res = response.data
    const isSilent = response.config?.silent || response.config?.meta?.silent

    // 标准返回：{ code, msg, data }
    if (res && res.code === 1) return res

    // 业务失败：直接抛出 msg
    const msg = res?.msg || '请求失败'
    if (!isSilent) {
      ElMessage.error(msg)
    }
    return Promise.reject(new Error(msg))
  },
  (error) => {
    const isSilent = error?.config?.silent || error?.config?.meta?.silent
    const isCanceled = axios.isCancel?.(error) || error?.code === 'ERR_CANCELED'
    const isTimeout = error?.code === 'ECONNABORTED'
    if (isCanceled || isSilent) {
      // 静默处理取消请求/被标记为静默的请求
      return Promise.reject(error)
    }
    // 网络/HTTP异常（后端若返回非2xx，这里能拿到 status）
    const status = error?.response?.status
    const msg =
      error?.response?.data?.msg ||
      (status ? `请求失败（HTTP ${status}）` : '') ||
      error.message ||
      '网络错误'
    ElMessage.error(msg)
    return Promise.reject(new Error(msg))
  }
)

export default service
