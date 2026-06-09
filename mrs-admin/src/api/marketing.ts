import request from '@/utils/request'

export interface CouponVO {
  id: number
  name: string
  type: string
  typeName: string
  threshold: number
  discountValue: number
  totalCount: number
  usedCount: number
  validDays: number
  status: number
  createTime: string
}

export function getCouponList() {
  return request.get<any, CouponVO[]>('/marketing/coupon/list')
}

export function createCoupon(data: any) {
  return request.post<any, CouponVO>('/marketing/coupon', data)
}

export function updateCoupon(id: number, data: any) {
  return request.put(`/marketing/coupon/${id}`, data)
}

export function deleteCoupon(id: number) {
  return request.delete(`/marketing/coupon/${id}`)
}

export function grantCoupon(couponId: number, memberId: number) {
  return request.post('/marketing/coupon/grant', { couponId, memberId })
}
