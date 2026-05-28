// src/api/book.js
import request from '@/services/request'

// 图书统一操作（状态修改+评分+评论+同步到动态）
export function bookAction(data) {
  return request({
    url: '/book/action',
    method: 'post',
    data
  })
}
//按分类查找图书
export function getBooksByCategory(category, params) {
  return request({
    url: `/book/category/${encodeURIComponent(category)}`,
    method: 'get',
    params
  })
}
//获取图书榜单
export function getBookChart(chartType, params) {
  return request({
    url: `/book/chart/${chartType}`,
    method: 'get',
    params
  })
}
//获取图书评论列表
export function getBookComments(bookId, params) {
  return request({
    url: `/book/comments/${bookId}`,
    method: 'get',
    params
  })
}
//获取图书详情
export function getBookDetail(bookId) {
  return request({
    url: `/book/detail/${bookId}`,
    method: 'get'
  })
}
//获取图书统计数据
export function getBookStatistics(bookId) {
  return request({
    url: `/book/stats/${bookId}`,
    method: 'get'
  })
}
// 获取用户的图书状态列表
export function getUserBookStatusList(statusOrParams, params) {
  let status = statusOrParams
  let finalParams = params

  if (typeof statusOrParams === 'object' && statusOrParams !== null) {
     status = statusOrParams.status || 3
     finalParams = statusOrParams
  }

  return request({
    url: `/book/status/list/${status}`,
    method: 'get',
    params: finalParams
  })
}
//获取用户图书状态
export function getUserBookStatus(bookId) {
  return request({
    url: `/book/status/${bookId}`,
    method: 'get'
  })
}

// 获取图书推荐
export function getRecommendBooks() {
  return request({
    url: '/book/recommend',
    method: 'get'
  })
}