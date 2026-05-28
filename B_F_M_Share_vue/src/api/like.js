// src/api/like.js
import request from '@/services/request'

/**
 * ==================== 点赞接口 ====================
 * 目标类型 targetType: 0-动态，1-评论
 */

// 检查是否已点赞
export function checkLiked(targetType, targetId) {
  return request({
    url: `/like/check/${targetType}/${targetId}`,  // 注意：路径参数，不是 query 参数
    method: 'get'
  })
}

// 点赞
export function like(targetType, targetId) {
  return request({
    url: `/like/${targetType}/${targetId}`,  // 注意：路径参数，不是 query 参数
    method: 'post'
    // 根据接口文档，不需要请求体
  })
}

// 取消点赞
export function unlike(targetType, targetId) {
  return request({
    url: `/like/${targetType}/${targetId}`,  // 注意：路径参数，不是 query 参数
    method: 'delete'
    // 根据接口文档，不需要请求体
  })
}

// 获取点赞数量（如果需要）
export function getLikeCount(targetType, targetId) {
  return request({
    url: `/like/count/${targetType}/${targetId}`,
    method: 'get'
  })
}