import request from '@/utils/request'
import type { PageResult } from './member'

export interface ProductCategory {
  id: number
  name: string
  sort: number
}

export interface Product {
  id: number
  categoryId: number
  name: string
  barcode: string
  price: number
  costPrice: number
  stock: number
  unit: string
  image: string
  status: number
  createTime: string
}

export interface ServiceItem {
  id: number
  name: string
  price: number
  duration: number
  description: string
  status: number
}

export interface ServicePrice {
  id: number
  serviceId: number
  memberLevel: number
  price: number
}

// 分类
export function getCategoryList() { return request.get<any, ProductCategory[]>('/product/category/list') }
export function addCategory(data: Partial<ProductCategory>) { return request.post('/product/category', data) }
export function deleteCategory(id: number) { return request.delete(`/product/category/${id}`) }

// 商品
export function getProductList(params: any) { return request.get<any, PageResult<Product>>('/product/list', { params }) }
export function addProduct(data: any) { return request.post('/product', data) }
export function updateProduct(id: number, data: any) { return request.put(`/product/${id}`, data) }
export function deleteProduct(id: number) { return request.delete(`/product/${id}`) }
export function searchProducts(keyword: string) { return request.get<any, Product[]>('/product/search', { params: { keyword } }) }

// 服务
export function getServiceList() { return request.get<any, ServiceItem[]>('/service/list') }
export function addService(data: any) { return request.post('/service', data) }
export function updateService(id: number, data: any) { return request.put(`/service/${id}`, data) }
export function deleteService(id: number) { return request.delete(`/service/${id}`) }
export function getServicePrices(id: number) { return request.get<any, ServicePrice[]>(`/service/${id}/prices`) }
export function saveServicePrices(id: number, prices: ServicePrice[]) { return request.put(`/service/${id}/prices`, prices) }
