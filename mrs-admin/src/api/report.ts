import request from '@/utils/request'

export interface DashboardData {
  todayRevenue: number
  totalMembers: number
  boardingCount: number
  todayAppts: number
}

export function getDashboard() {
  return request.get<any, DashboardData>('/report/dashboard')
}

export function getRevenueTrend(type: string) {
  return request.get<any, { date: string; amount: number }[]>('/report/revenue', { params: { type } })
}

export function getMemberGrowth(type: string) {
  return request.get<any, { date: string; count: number }[]>('/report/member-growth', { params: { type } })
}

export function getSalesRanking() {
  return request.get<any, { name: string; qty: number; amount: number }[]>('/report/sales-ranking')
}
