import { apiRequest } from './http'
import type { PageResult } from './contract'
import type { ActionDTO } from '../types/receive'
import type { SendParams, SendSummaryVO, SendDetailVO, SendCreateDTO, SendActionVO, SendProgressVO, SendRecordVO } from '../types/send'
const path = (id:string) => `/send-orders/${id}`
export const listSend = (params:SendParams) => apiRequest<PageResult<SendSummaryVO>>({method:'GET',url:'/send-orders',params})
export const getSend = (id:string) => apiRequest<SendDetailVO>({method:'GET',url:path(id)})
export const createSend = (data:SendCreateDTO) => apiRequest<SendActionVO>({method:'POST',url:'/send-orders',data})
const post = (id:string, action:string, data:object) => apiRequest<SendActionVO>({method:'POST',url:`${path(id)}/${action}`,data})
export const acceptSend = (id:string,data:ActionDTO) => post(id,'accept',data)
export const verifySend = (id:string,data:ActionDTO & {weightKg:string;fee:string}) => post(id,'verify',data)
export const collectSend = (id:string,data:ActionDTO & {trackingNo:string}) => post(id,'collect',data)
export const dispatchSend = (id:string,data:ActionDTO) => post(id,'dispatch',data)
export const cancelSend = (id:string,data:{reason:string}) => post(id,'cancel',data)
export const rejectSend = (id:string,data:{reason:string;physicalReceived:boolean;parcelReturned:boolean}) => post(id,'reject',data)
export const sendProgress = (id:string) => apiRequest<SendProgressVO[]>({method:'GET',url:`${path(id)}/progress`})
export const sendRecords = (id:string,page:number,size:number) => apiRequest<PageResult<SendRecordVO>>({method:'GET',url:`${path(id)}/records`,params:{page,size}})
