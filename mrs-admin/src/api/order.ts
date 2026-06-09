import request from '@/utils/request'
import type { PageResult } from './member'

export interface OrderDetailVO {
  itemType: string
  itemName: string
  quantity: number
  price: number
  subtotal: number
}

export interface OrderVO {
  id: number
  orderNo: string
  memberId: number
  memberName: string
  totalAmount: number
  discountAmount: number
  paidAmount: number
  payType: string
  pointsUsed: number
  status: string
  createTime: string
  details: OrderDetailVO[]
}

export function getOrderList(params: { page: number; size: number; keyword?: string }) {
  return request.get<any, PageResult<OrderVO>>('/order/list', { params })
}

export function createOrder(data: {
  memberId: number
  items: { itemType: string; itemId: number; itemName: string; quantity: number; price: number }[]
  payType: string
  pointsUsed: number
  cashAmount: number
}) {
  return request.post<any, OrderVO>('/order', data)
}
