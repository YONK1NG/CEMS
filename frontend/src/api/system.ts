import { apiRequest } from './http'
export interface HealthVO { status: 'UP' }
export function health(): Promise<HealthVO> {
  return apiRequest({ method: 'GET', url: '/health' })
}
