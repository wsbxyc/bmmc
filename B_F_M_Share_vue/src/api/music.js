// src/api/music.js
import request from '@/services/request'

/**
 * ==================== 音乐模块接口 ====================
 * 用户状态 status: 1-想听，2-在听，3-听过
 */

// 音乐统一操作（状态修改+评分+评论+同步到动态）
export function musicAction(data) {
  return request({
    url: '/music/action',
    method: 'post',
    data: {
      musicId: data.musicId,                // 音乐ID，必填
      status: data.status,                   // 状态：1-想听，2-在听，3-听过，可选
      rating: data.rating,                    // 评分：1-5星，可选
      content: data.content,                   // 评论内容，可选
      syncToMoment: data.syncToMoment || false, // 是否同步到动态，可选
      momentVisibility: data.momentVisibility    // 动态可见性，同步时有效
    }
  })
}

// 获取音乐榜单
export function getMusicChart(chartType, params) {
  return request({
    url: `/music/chart/${chartType}`,  // chartType: hot-热歌榜，soar-飙升榜，new-新歌榜
    method: 'get',
    params: {
      pageNum: params?.pageNum || 1,
      pageSize: params?.pageSize || 10,
      ...params
    }
  })
}

// 按分类查找音乐
export function getMusicByCategory(category, params) {
  return request({
    url: `/music/category/${encodeURIComponent(category)}`,
    method: 'get',
    params
  })
}

// 获取音乐评论列表
export function getMusicComments(musicId, params) {
  return request({
    url: `/music/comments/${musicId}`,
    method: 'get',
    params: {
      pageNum: params?.pageNum || 1,
      pageSize: params?.pageSize || 10,
      sortType: params?.sortType || 0,  // 0-最新，1-最热
      ...params
    }
  })
}

// 获取音乐详情
export function getMusicDetail(musicId) {
  return request({
    url: `/music/detail/${musicId}`,  // 注意：这里是 /music/detail/{musicId}，不是 /music/details/{musicId}
    method: 'get'
  })
}

// 获取音乐统计数据
export function getMusicStatistics(musicId) {
  return request({
    url: `/music/stats/${musicId}`,  // 注意：这里是 /music/stats/{musicId}，不是 /music/statistics/{musicId}
    method: 'get'
  })
}

// 获取用户状态音乐列表（想听/在听/听过）
export function getUserMusicStatusList(statusOrParams, params) {
  let status = statusOrParams
  let finalParams = params

  if (typeof statusOrParams === 'object' && statusOrParams !== null) {
     status = statusOrParams.status || 3
     finalParams = statusOrParams
  }

  return request({
    url: `/music/status/list/${status}`,
    method: 'get',
    params: {
      pageNum: finalParams?.pageNum || 1,
      pageSize: finalParams?.pageSize || 10,
      sortField: finalParams?.sortField,
      sortType: finalParams?.sortType,
      ...finalParams
    }
  })
}

// 获取用户对某首音乐的状态
export function getUserMusicStatus(musicId) {
  return request({
    url: `/music/status/${musicId}`,  // 注意：这里是 /music/status/{musicId}，不是 /music/user/status/{musicId}
    method: 'get'
  })
}

// 快捷方法：标记为想听
export function markAsWantToListen(musicId, options = {}) {
  return musicAction({
    musicId,
    status: 1,  // 1-想听
    ...options
  })
}

// 快捷方法：标记为在听
export function markAsListening(musicId, options = {}) {
  return musicAction({
    musicId,
    status: 2,  // 2-在听
    ...options
  })
}

// 快捷方法：标记为听过（带评分和评论）
export function markAsListened(musicId, rating, content, options = {}) {
  return musicAction({
    musicId,
    status: 3,  // 3-听过
    rating,
    content,
    ...options
  })
}

// 获取音乐推荐
export function getRecommendMusics() {
  return request({
    url: '/music/recommend',
    method: 'get'
  })
}