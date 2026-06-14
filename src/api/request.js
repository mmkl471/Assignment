import axios from 'axios'
//axios:向后端发送请求，访问后端端口8080

//前端端口没有指定，默认5173，，5174
const request = axios.create({
  baseURL: 'http://localhost:8080',//硬编码
  timeout: 10000,
  withCredentials: true//跨域请求带cookie
})
// 请求拦截器
request.interceptors.request.use(
  config => config,
  error => Promise.reject(error)
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res
  },
  error => {
    // 如果后端返回 401（未登录），跳转到登录页
    if (error.response && error.response.status === 401) {
      window.location.href = '/login'
      return Promise.reject(new Error('请先登录'))
    }
    return Promise.reject(error)
  }
)

export default request
