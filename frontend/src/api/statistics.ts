import { apiRequest } from './http'
import type { PageResult } from './contract'
import type { StatisticsRange, StatisticsVO, DistributionVO, AuditLogVO, BusinessType } from '../types/statistics'
import { validAuditTarget } from '../utils/statistics'
export const getOverview = (params: StatisticsRange) => apiRequest<StatisticsVO>({ method: 'GET', url: '/statistics/overview', params })
export const getDistribution = (params: StatisticsRange) => apiRequest<DistributionVO>({ method: 'GET', url: '/statistics/status-distribution', params })
export function listAudit(type: BusinessType, id: string, page: number, size: number): Promise<PageResult<AuditLogVO>> {
  if (!validAuditTarget(type, id)) return Promise.reject(new Error('Invalid audit target'))
  return apiRequest({ method: 'GET', url: `/audit/${type}/${id}`, params: { page, size } })
}
