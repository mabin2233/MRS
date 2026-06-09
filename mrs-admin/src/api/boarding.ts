import request from '@/utils/request'
import type { PageResult } from './member'

export interface BoardingVO {
  id: number
  memberId: number
  memberName: string
  memberPhone: string
  petId: number
  petName: string
  petBreed: string
  checkInDate: string
  checkOutDate: string
  actualCheckOut: string
  dailyRate: number
  days: number
  totalAmount: number
  status: string
  statusName: string
  remark: string
  createTime: string
}

export function getBoardingList(params: {
  page: number
  size: number
  status?: string
  keyword?: string
}) {
  return request.get<any, PageResult<BoardingVO>>('/boarding/list', { params })
}

export function createBoarding(data: {
  memberId: number
  petId: number
  checkInDate: string
  checkOutDate: string
  dailyRate: number
  remark?: string
}) {
  return request.post('/boarding', data)
}

export function checkOutBoarding(id: number, date: string) {
  return request.put(`/boarding/${id}/checkout`, null, { params: { date } })
}

export function cancelBoarding(id: number) {
  return request.put(`/boarding/${id}/cancel`)
}
