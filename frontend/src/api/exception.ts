import { apiRequest } from './http'
import type { PageResult } from './contract'
import type { ActionDTO } from '../types/receive'
import type { ExceptionParams, ExceptionVO, ExceptionCreateDTO, AddressResolveDTO, ExceptionActionVO, ExceptionProgressVO, ExceptionRecordVO } from '../types/exception'
const path = (id:string) => `/exception-orders/${id}`
export const listExceptions = (params:ExceptionParams) => apiRequest<PageResult<ExceptionVO>>({method:'GET',url:'/exception-orders',params})
export const getException = (id:string) => apiRequest<ExceptionVO>({method:'GET',url:path(id)})
export const createException = (data:ExceptionCreateDTO) => apiRequest<ExceptionActionVO>({method:'POST',url:'/exception-orders',data})
const post = (id:string,action:string,data:object) => apiRequest<ExceptionActionVO>({method:'POST',url:`${path(id)}/${action}`,data})
export const startException = (id:string,data:ActionDTO) => post(id,'start',data)
export const remindException = (id:string,data:ActionDTO) => post(id,'remind',data)
export const resolveAddress = (id:string,data:AddressResolveDTO) => post(id,'resolve-address',data)
export const exceptionProgress = (id:string) => apiRequest<ExceptionProgressVO[]>({method:'GET',url:`${path(id)}/progress`})
export const exceptionRecords = (id:string,page:number,size:number) => apiRequest<PageResult<ExceptionRecordVO>>({method:'GET',url:`${path(id)}/records`,params:{page,size}})
