import request from '@/utils/request'

// 查询商品列表
export function listProduct(query) {
  return request({
    url: '/ecommerce/product/page',
    method: 'get',
    params: query
  })
}

// 查询商品详情
export function getProduct(id) {
  return request({
    url: '/ecommerce/product/' + id,
    method: 'get'
  })
}

// 新增商品
export function addProduct(data) {
  return request({
    url: '/ecommerce/product',
    method: 'post',
    data: data
  })
}

// 修改商品
export function updateProduct(data) {
  return request({
    url: '/ecommerce/product',
    method: 'put',
    data: data
  })
}

// 删除商品
export function delProduct(id) {
  return request({
    url: '/ecommerce/product/' + id,
    method: 'delete'
  })
}

// 上架商品
export function onShelf(id) {
  return request({
    url: '/ecommerce/product/' + id + '/on-shelf',
    method: 'put'
  })
}

// 下架商品
export function offShelf(id) {
  return request({
    url: '/ecommerce/product/' + id + '/off-shelf',
    method: 'put'
  })
}
