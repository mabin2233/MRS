import request from '@/utils/request'

export interface LoginParams {
  phone: string
  password: string
}

export interface LoginResult {
  token: string
  userId: number
  username: string
  level: number
}

export function login(data: LoginParams) {
  return request.post<any, LoginResult>('/auth/login', data)
}
