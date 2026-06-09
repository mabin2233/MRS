import request from '@/utils/request'

export interface Pet {
  id: number
  memberId: number
  name: string
  breed: string
  gender: string
  birthDate: string
  color: string
  weight: number
  neutered: number
  photo: string
  note: string
  createTime: string
}

export interface PetHealth {
  id: number
  petId: number
  recordType: string
  recordDate: string
  description: string
  createTime: string
}

export function getPetList(memberId: number) {
  return request.get<any, Pet[]>(`/pet/list/${memberId}`)
}

export function addPet(data: any) {
  return request.post('/pet', data)
}

export function updatePet(id: number, data: any) {
  return request.put(`/pet/${id}`, data)
}

export function deletePet(id: number) {
  return request.delete(`/pet/${id}`)
}

export function getHealthRecords(petId: number) {
  return request.get<any, PetHealth[]>(`/pet/health/${petId}`)
}

export function addHealthRecord(data: any) {
  return request.post('/pet/health', data)
}

export function deleteHealthRecord(id: number) {
  return request.delete(`/pet/health/${id}`)
}
