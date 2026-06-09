import request from '@/utils/request'

export interface AppointmentVO {
  id: number
  memberId: number
  memberName: string
  memberPhone: string
  petId: number
  petName: string
  serviceId: number
  serviceName: string
  serviceDuration: number
  apptDate: string
  apptTime: string
  status: string
  statusName: string
  remark: string
  createTime: string
}

export function getAppointmentsByDate(date: string) {
  return request.get<any, AppointmentVO[]>('/appointment/list', { params: { date } })
}

export function getAppointmentsByMonth(year: number, month: number) {
  return request.get<any, AppointmentVO[]>('/appointment/month', { params: { year, month } })
}

export function createAppointment(data: {
  memberId: number; petId: number; serviceId: number
  apptDate: string; apptTime: string; remark?: string
}) {
  return request.post('/appointment', data)
}

export function confirmAppointment(id: number) { return request.put(`/appointment/${id}/confirm`) }
export function completeAppointment(id: number) { return request.put(`/appointment/${id}/complete`) }
export function cancelAppointment(id: number) { return request.put(`/appointment/${id}/cancel`) }
