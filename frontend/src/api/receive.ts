import { apiRequest } from './http'
import type { PageResult } from './contract'
import type { ReceiveParams, ReceiveSummaryVO, ReceiveDetailVO, ReceiveCreateDTO, ReceiveActionVO, ReceiveProgressVO, ActionDTO, PickupDTO, PickupCodeVO, NotificationVO, ReadVO } from '../types/receive'
const order = (id: string) => `/receive-orders/${id}`
export const listReceive = (params: ReceiveParams) => apiRequest<PageResult<ReceiveSummaryVO>>({ method: 'GET', url: '/receive-orders', params })
export const getReceive = (id: string) => apiRequest<ReceiveDetailVO>({ method: 'GET', url: order(id) })
export const createReceive = (data: ReceiveCreateDTO) => apiRequest<ReceiveActionVO>({ method: 'POST', url: '/receive-orders', data })
export const notifyReceive = (id: string, data: ActionDTO) => apiRequest<ReceiveActionVO>({ method: 'POST', url: `${order(id)}/notify`, data })
export const getPickupCode = (id: string) => apiRequest<PickupCodeVO>({ method: 'GET', url: `${order(id)}/pickup-code` })
export const pickupReceive = (id: string, data: PickupDTO) => apiRequest<ReceiveActionVO>({ method: 'POST', url: `${order(id)}/pickup`, data })
export const signReceive = (id: string, data: ActionDTO) => apiRequest<ReceiveActionVO>({ method: 'POST', url: `${order(id)}/sign`, data })
export const archiveReceive = (id: string, data: ActionDTO) => apiRequest<ReceiveActionVO>({ method: 'POST', url: `${order(id)}/archive`, data })
export const receiveProgress = (id: string) => apiRequest<ReceiveProgressVO[]>({ method: 'GET', url: `${order(id)}/progress` })
export const listNotifications = (params: { page: number; size: number; unread?: boolean }) => apiRequest<PageResult<NotificationVO>>({ method: 'GET', url: '/notifications', params })
export const readNotification = (id: string) => apiRequest<ReadVO>({ method: 'PATCH', url: `/notifications/${id}/read` })
