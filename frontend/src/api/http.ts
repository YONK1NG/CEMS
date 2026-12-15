import axios from 'axios'
import type { AxiosRequestConfig, InternalAxiosRequestConfig } from 'axios'
import { ApiError, invalidatesSession, isResult } from './contract'
import type { Result } from './contract'

interface AuthSnapshot {
  token: string | null
  revision: number
}
interface AuthHooks {
  snapshot: () => AuthSnapshot
  invalidate: (revision: number) => void
}
type TaggedConfig = InternalAxiosRequestConfig & { cemsRevision?: number }
let hooks: AuthHooks | undefined
export function configureHttpAuth(value: AuthHooks): void {
  hooks = value
}

export function isPublicRequest(method: string, url: string): boolean {
  return (
    (method === 'POST' && (url === '/auth/login' || url === '/auth/register')) ||
    (method === 'GET' && url === '/health')
  )
}

const http = axios.create({ baseURL: '/api', timeout: 10000, allowAbsoluteUrls: false })
http.interceptors.request.use((config: TaggedConfig) => {
  const url = config.url ?? ''
  // Only same-origin API paths. Never attach a token to another host.
  if (!/^\/(?!\/)[A-Za-z0-9_/-]+$/.test(url) || /^\/api(?:\/|$)/.test(url)) {
    throw new ApiError('非法 API 请求路径')
  }
  config.baseURL = '/api'
  config.headers.delete('Authorization')
  delete config.cemsRevision
  if (!isPublicRequest((config.method ?? 'get').toUpperCase(), url)) {
    const snapshot = hooks?.snapshot()
    if (snapshot?.token) {
      config.headers.set('Authorization', `Bearer ${snapshot.token}`)
      config.cemsRevision = snapshot.revision
    }
  }
  return config
})

function handleInvalidation(error: ApiError, config?: TaggedConfig): void {
  if (invalidatesSession(error.code) && config?.cemsRevision !== undefined) {
    hooks?.invalidate(config.cemsRevision)
  }
}

http.interceptors.response.use(
  (response) => {
    if (!isResult(response.data)) throw new ApiError('服务返回了非约定的响应格式', response.status)
    if (response.data.code !== 200) {
      const error = new ApiError(response.data.message, response.status, response.data.code, response.data.data)
      handleInvalidation(error, response.config)
      throw error
    }
    return response
  },
  (cause: unknown) => {
    if (cause instanceof ApiError) return Promise.reject(cause)
    if (axios.isAxiosError<unknown>(cause)) {
      const response = cause.response
      let error: ApiError
      if (response && isResult(response.data)) {
        const retry = response.headers['retry-after']
        error = new ApiError(response.data.message, response.status, response.data.code, response.data.data,
          retry == null ? null : String(retry))
      } else if (response) {
        error = new ApiError(`服务请求失败（HTTP ${response.status}）`, response.status)
      } else {
        error = new ApiError(cause.code === 'ECONNABORTED' || cause.code === 'ETIMEDOUT'
          ? '请求超时，请先核对业务状态再决定是否重试。'
          : '无法连接服务，请检查网络及后端是否启动。')
      }
      handleInvalidation(error, cause.config)
      return Promise.reject(error)
    }
    return Promise.reject(new ApiError('请求处理失败'))
  },
)

// Do not expose Axios errors/configs: they may contain passwords or tokens.
export async function apiResponse<T>(config: AxiosRequestConfig): Promise<{ status: number; result: Result<T> }> {
  const response = await http.request<Result<T>>(config)
  return { status: response.status, result: response.data }
}

export async function apiRequest<T>(config: AxiosRequestConfig): Promise<T> {
  return (await apiResponse<T>(config)).result.data
}
