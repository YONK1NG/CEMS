import { apiRequest } from './http'
import type { LoginDTO, LoginVO, RegisterDTO, UserVO } from '../types/auth'

export function login(dto: LoginDTO): Promise<LoginVO> {
  return apiRequest({ method: 'POST', url: '/auth/login', data: dto })
}
export function register(dto: RegisterDTO): Promise<UserVO> {
  return apiRequest({ method: 'POST', url: '/auth/register', data: dto })
}
export function me(): Promise<UserVO> {
  return apiRequest({ method: 'GET', url: '/auth/me' })
}
