import request from '@/utils/request'
import type { PageResult } from './member'

export interface Transaction {
  id: number
  memberId: number
  type: string
  amount: number
  points: number
  balanceAfter: number
  pointsAfter: number
  orderNo: string
  remark: string
  createTime: string
}

export function getTransactionList(params: { page: number; size: number; memberId?: number }) {
  return request.get<any, PageResult<Transaction>>('/transaction/list', { params })
}

export function recharge(data: { memberId: number; amount: number; bonus?: number }) {
  return request.post('/transaction/recharge', data)
}

export function redeemPoints(data: { memberId: number; points: number }) {
  return request.post('/transaction/points/redeem', data)
}
