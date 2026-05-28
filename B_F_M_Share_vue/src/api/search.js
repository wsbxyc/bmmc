// src/api/search.js
import request from '@/services/request'

/**
 * ==================== 搜索功能接口 ====================
 */

// 统一搜索
export function unifiedSearch(params) {
  return request({
    url: '/search',
    method: 'get',
    params
  })
}

// 获取搜索建议（带类型）
export function getSearchAdvice(params) {
  return request({
    url: '/search/advice',
    method: 'get',
    params: {
      keyword: params.keyword  // 只需要keyword参数
    }
  })
}

// 获取搜索历史
export function getSearchHistory() {
  return request({
    url: '/search/history',
    method: 'get'
    // 注意：接口文档显示没有请求参数
  })
}

// 清除所有搜索历史
export function clearSearchHistory() {
  return request({
    url: '/search/history',
    method: 'delete'
    // 注意：这里是 DELETE /search/history，不是 /search/history/clear
  })
}

// 删除单条搜索历史
export function deleteSearchHistory(keyword) {
  return request({
    url: `/search/history/${encodeURIComponent(keyword)}`,  // 使用keyword作为路径参数
    method: 'delete'
  })
}

// 获取热门搜索词（简单列表）
export function getHotKeywords() {
  return request({
    url: '/search/hot',
    method: 'get'
    // 返回字符串数组
  })
}

// 获取热门搜索词详情（带搜索次数和排名）
export function getHotKeywordDetail() {
  return request({
    url: '/search/hot/detail',
    method: 'get'
    // 返回热门搜索VO数组，包含keyword、rank、searchCount
  })
}

// 搜索自动补全
export function getSearchSuggest(params) {
  return request({
    url: '/search/suggest',
    method: 'get',
    params: {
      keyword: params.keyword  // 只需要keyword参数
    },
    silent: true
  })
}

// 为了兼容旧代码，保留getAutocomplete作为getSearchSuggest的别名
export function getAutocomplete(params) {
  return getSearchSuggest(params)
}
