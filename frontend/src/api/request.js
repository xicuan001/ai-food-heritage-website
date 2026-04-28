import axios from 'axios'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  timeout: 20000,
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('ai-food-token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && typeof body.code !== 'undefined') {
      if (body.code !== 200) {
        return Promise.reject(new Error(body.message || '请求失败'))
      }
      return body
    }
    return response.data
  },
  (error) => Promise.reject(new Error(error?.response?.data?.message || error.message || '网络异常')),
)

export default request
