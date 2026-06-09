import request from '@/utils/request'

export interface MemberVO {
  id: number
  cardNo: string
  name: string
  phone: string
  avatar: string
  gender: string
  level: number
  levelName: string
  totalSpent: number
  points: number
  balance: number
  status: number
  createTime: string
}

export interface PageResult<T> {
  total: number
  page: number
  size: number
  records: T[]
}

export function getMemberList(params: { page: number; size: number; keyword?: string }) {
  return request.get<any, PageResult<MemberVO>>('/member/list', { params })
}

export function getMemberDetail(id: number) {
  return request.get<any, MemberVO>(`/member/${id}`)
}

export function registerMember(data: { phone: string; name: string; password: string; gender?: string }) {
  return request.post('/member/register', data)
}

export function updateMember(id: number, data: { name?: string; avatar?: string; gender?: string; status?: number }) {
  return request.put(`/member/${id}`, data)
}

export function deleteMember(id: number) {
  return request.delete(`/member/${id}`)
}
