import { apiRequest } from './http'
import type { PageResult } from './contract'
import type { RegisterDTO, UserVO, UserRole } from '../types/auth'
import type { MasterKind, MasterVO, MasterCreateDTO, MasterUpdateDTO, StudentLookupVO } from '../types/masterdata'
export interface PageParams { page: number; size: number }
export interface UserParams extends PageParams { username?: string; role?: UserRole; enabled?: boolean }
export interface MasterParams extends PageParams { code?: string; enabled?: boolean }
export const listUsers = (params: UserParams) => apiRequest<PageResult<UserVO>>({ method: 'GET', url: '/users', params })
export const createStaff = (data: RegisterDTO) => apiRequest<UserVO>({ method: 'POST', url: '/users/staff', data })
export const setUserEnabled = (id: string, enabled: boolean) => apiRequest<UserVO>({ method: 'PATCH', url: `/users/${id}/enabled`, data: { enabled } })
export const lookupStudent = (username: string) => apiRequest<StudentLookupVO>({ method: 'GET', url: '/users/student-lookup', params: { username } })
export const listMaster = (kind: MasterKind, params: MasterParams) => apiRequest<PageResult<MasterVO>>({ method: 'GET', url: `/${kind}`, params })
export const createMaster = (kind: MasterKind, data: MasterCreateDTO) => apiRequest<MasterVO>({ method: 'POST', url: `/${kind}`, data })
export const renameMaster = (kind: MasterKind, id: string, data: MasterUpdateDTO) => apiRequest<MasterVO>({ method: 'PATCH', url: `/${kind}/${id}`, data })
export const setMasterEnabled = (kind: MasterKind, id: string, enabled: boolean) => apiRequest<MasterVO>({ method: 'PATCH', url: `/${kind}/${id}/enabled`, data: { enabled } })
