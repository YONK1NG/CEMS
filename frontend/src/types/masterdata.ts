export type MasterKind = 'companies' | 'shelves'
export interface MasterVO {
  id: string
  code: string
  name: string
  enabled: boolean
  createdAt: string
  updatedAt: string
}
export interface MasterCreateDTO { code: string; name: string }
export interface MasterUpdateDTO { name: string }
export interface StudentLookupVO { id: string; username: string; displayName: string }
