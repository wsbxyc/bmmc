// src/api/moment.js
import request from '@/services/request'

// 发布动态
export function publishMoment(data) {
  // 确保字段名与后端期望的一致
  const requestData = {
    content: data.content,
    images: data.images || '',
    visibility: data.visibility // 0-所有人可见，1-好友可见，2-仅自己可见
  }
  console.log('发布动态请求数据:', requestData)
  return request({
    url: '/moment/publish',
    method: 'post',
    data: requestData
  })
}

// 获取动态详情
export function getMomentDetail(momentId) {
  return request({
    url: `/moment/detail/${momentId}`,
    method: 'get'
  })
}

// 获取动态列表（首页）- 根据可见性过滤
export function getMomentList(params) {
  return request({
    url: '/moment/list',
    method: 'get',
    params
  })
}

// 获取好友动态列表
export function getFriendMomentList(params) {
  return request({
    url: '/moment/friend',
    method: 'get',
    params
  })
}

// 获取仅自己可见的动态
export function getPrivateMomentList(params) {
  return request({
    url: '/moment/private',
    method: 'get',
    params
  })
}

// 获取用户发布的动态列表
export function getUserMomentList(targetUserId, params) {
  return request({
    url: `/moment/user/${targetUserId}`,
    method: 'get',
    params
  })
}

// 修改动态可见性
export function changeMomentVisibility(momentId, visibility) {
  return request({
    url: `/moment/visibility/${momentId}`,
    method: 'put',
    params: { visibility }
  })
}

// 删除动态
export function deleteMoment(momentId) {
  return request({
    url: `/moment/delete/${momentId}`,
    method: 'delete'
  })
}

/**
 * 点赞相关接口
 * 注意：根据接口文档，点赞使用 /moment/like/{momentId}
 */

// 点赞动态
export function likeMoment(momentId) {
  return request({
    url: `/moment/like/${momentId}`, // 修正：使用正确的路径变量
    method: 'post'
  })
}

// 取消点赞动态
export function unlikeMoment(momentId) {
  return request({
    url: `/moment/like/${momentId}`, // 修正：使用正确的路径变量
    method: 'delete'
  })
}

// 检查是否已点赞动态
export function checkMomentLiked(momentId) {
  return request({
    url: `/like/check/0/${momentId}`, // 0 表示动态类型
    method: 'get'
  })
}

/**
 * 收藏相关接口
 * 根据接口文档：需要发送 { dynamicId, operateType }
 */

// 收藏动态
export function collectMoment(momentId) {
  const data = {
    dynamicId: momentId,
    operateType: 2 // 2-收藏
  }
  console.log('收藏请求数据:', data)
  return request({
    url: '/moment/collect',
    method: 'post',
    data
  })
}

// 取消收藏
export function uncollectMoment(momentId) {
  const data = {
    dynamicId: momentId,
    operateType: 3 // 3-取消收藏
  }
  console.log('取消收藏请求数据:', data)
  return request({
    url: '/moment/uncollect',
    method: 'post',
    data
  })
}

// 获取我收藏的动态
export function getMyCollectedMoments(params) {
  return request({
    url: '/moment/my/collects',
    method: 'get',
    params
  })
}

// 获取我评论过的动态
export function getMyCommentedMoments(params) {
  return request({
    url: '/moment/my/commented',
    method: 'get',
    params
  })
}

// 获取我点赞的动态
export function getMyLikedMoments(params) {
  return request({
    url: '/moment/my/likes',
    method: 'get',
    params
  })
}