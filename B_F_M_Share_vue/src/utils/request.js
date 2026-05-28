import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/api/user'

// 创建 Axios 实例
const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers = config.headers || {}
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    ElMessage.error('请求发送失败：' + error.message)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 1) {
      // 检查是否是 token 相关错误
      const errorMsg = res.msg || ''
      if (errorMsg.includes('登录') || errorMsg.includes('token') || errorMsg.includes('过期') || errorMsg.includes('无效')) {
        const userStore = useUserStore()
        ElMessageBox.confirm('登录已过期，请重新登录', '提示', {
          confirmButtonText: '重新登录',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          userStore.doLogout()
          window.location.href = '/login'
        })
        return Promise.reject(res)
      }
      ElMessage.error(res.msg || '请求失败')
      return Promise.reject(res)
    }
    return res
  },
  (error) => {
    const status = error.response?.status
    const userStore = useUserStore()

    switch (status) {
      case 401:
        ElMessageBox.confirm('登录已过期，请重新登录', '提示', {
          confirmButtonText: '重新登录',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          userStore.doLogout()
          window.location.href = '/login'
        })
        break
      case 403:
        ElMessage.error('暂无权限访问')
        break
      case 404:
        ElMessage.error('请求地址不存在')
        break
      case 500:
        ElMessage.error('服务器内部错误')
        break
      default:
        ElMessage.error('请求异常：' + error.message)
    }
    return Promise.reject(error)
  }
)

// 封装请求方法（移除 TS 泛型）
export const request = {
  get(url, params) {
    return service.get(url, { params })
  },
  post(url, data) {
    return service.post(url, data)
  },
  put(url, data) {
    return service.put(url, data)
  },
  delete(url, params) {
    return service.delete(url, { params })
  }
}

export default service