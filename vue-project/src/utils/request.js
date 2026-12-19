import axios from 'axios'
import { ElMessage } from 'element-plus'
import { serverHost } from '../../config/config.default.js'
import router from '@/router/index.js'

const request = axios.create({
  baseURL: serverHost,
  timeout: 15000,
})

export function getAccount() {
  try {
    return JSON.parse(localStorage.getItem('account') || 'null')
  } catch (e) {
    return null
  }
}

export function setAccount(account) {
  localStorage.setItem('account', JSON.stringify(account))
}

export function clearAccount() {
  localStorage.removeItem('account')
}

/**
 * 少数接口（支付 /orders/pay、发货 /orders/shipment）在后端是 GET + JSON 请求体。
 * 浏览器规范会直接丢弃 GET 的 body，所以这里以 POST 发给 vite 开发代理，
 * 由代理把请求方法改写成 GET 后再转发给后端。
 */
export function requestGetWithBody(url, data) {
  return request({
    method: 'post',
    baseURL: `${window.location.origin}/__proxy__`,
    url,
    data,
  })
}

request.interceptors.request.use(
  (config) => {
    const account = getAccount()
    if (account && account.token) {
      config.headers['token'] = account.token
    }
    // 图片上传必须交给浏览器自动生成 multipart 边界
    if (config.data instanceof FormData) {
      delete config.headers['Content-Type']
    } else {
      config.headers['Content-Type'] = 'application/json;charset=utf-8'
    }
    return config
  },
  (error) => Promise.reject(error),
)

request.interceptors.response.use(
  (response) => {
    if (response.config.responseType === 'blob') {
      return response.data
    }
    let res = response.data
    // 上传接口直接返回文件名（纯字符串），不是统一 Result 结构
    if (typeof res === 'string') {
      try {
        res = JSON.parse(res)
      } catch (e) {
        return res
      }
    }
    const code = String(res.code)
    if (code === '401') {
      clearAccount()
      ElMessage.error(res.msg || '登录状态已失效，请重新登录')
      const current = router.currentRoute.value
      if (!current.path.startsWith('/login')) {
        router.replace({ path: '/login', query: { redirect: current.fullPath } })
      }
      return Promise.reject(new Error(res.msg || '未登录'))
    }
    if (code !== '200') {
      ElMessage.error(res.msg || '操作失败')
    }
    return res
  },
  (error) => {
    const msg =
      error.code === 'ECONNABORTED'
        ? '请求超时，请稍后重试'
        : '网络异常，请确认后端服务已启动'
    ElMessage.error(msg)
    return Promise.reject(error)
  },
)

export default request
