export type UserRole = 'STUDENT' | 'STAFF' | 'ADMIN'

export interface UserVO {
  id: string
  username: string
  displayName: string
  role: UserRole
  enabled: boolean
  createdAt: string
  updatedAt: string
}

export interface LoginDTO {
  username: string
  password: string
}

export interface RegisterDTO extends LoginDTO {
  displayName: string
}

export interface LoginVO {
  token: string
  tokenType: 'Bearer'
  expiresIn: number
  user: UserVO
}

export const roleLabels: Record<UserRole, string> = {
  STUDENT: '学生',
  STAFF: '工作人员',
  ADMIN: '管理员',
}
