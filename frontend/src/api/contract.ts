export interface Result<T> {
  code: number
  message: string
  data: T
}

export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
}

export class ApiError extends Error {
  constructor(
    message: string,
    public readonly status: number | null = null,
    public readonly code: number | null = null,
    public readonly data: unknown = null,
    public readonly retryAfter: string | null = null,
  ) {
    super(message)
    this.name = 'ApiError'
  }
}

export function isResult(value: unknown): value is Result<unknown> {
  if (typeof value !== 'object' || value === null) return false
  const x = value as Record<string, unknown>
  return typeof x.code === 'number' && typeof x.message === 'string' && 'data' in x
}

export function invalidatesSession(code: number | null): boolean {
  return code === 40102 || code === 40302
}

export function errorMessage(error: unknown): string {
  return error instanceof ApiError ? error.message : '操作失败，请稍后检查服务状态。'
}
