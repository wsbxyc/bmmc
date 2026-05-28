// src/api/comment.js
import request from '@/services/request'

/**
 * ==================== 评论模块接口 ====================
 * 目标类型 targetType: 0-动态，1-图书，2-电影，3-音乐
 */

// 发布评论
export function publishComment(data) {
  return request({
    url: '/comment/publish',  // 注意：这里是 /comment/publish，不是 /comment
    method: 'post',
    data: {
      targetId: data.targetId,           // 目标ID，必填
      targetType: data.targetType,       // 目标类型，必填
      commentContent: data.commentContent, // 评论内容，必填
      rating: data.rating,                // 评分（1-5分），可选
      replyCommentId: data.replyCommentId || 0, // 回复的评论ID，默认0表示主评论
      syncToMoment: data.syncToMoment || false, // 是否同步到动态
      momentVisibility: data.momentVisibility, // 动态可见性，同步时有效
      images: data.images                 // 评论图片URL，多个用逗号分隔
    }
  })
}

// 修改评论
export function updateComment(commentId, data) {
  return request({
    url: `/comment/update/${commentId}`,  // 注意：这里是 /comment/update/{commentId}，不是 /comment/{commentId}
    method: 'put',
    data: {
      commentContent: data.commentContent, // 评论内容，必填
      rating: data.rating                  // 评分，可选
    }
  })
}

// 删除评论
export function deleteComment(commentId) {
  return request({
    url: `/comment/delete/${commentId}`,  // 注意：这里是 /comment/delete/{commentId}，不是 /comment/{commentId}
    method: 'delete'
  })
}

// 获取评论详情
export function getCommentDetail(commentId) {
  return request({
    url: `/comment/detail/${commentId}`,  // 注意：这里是 /comment/detail/{commentId}
    method: 'get'
  })
}

// 获取评论列表
export function getCommentList(params) {
  return request({
    url: '/comment/list',
    method: 'get',
    params: {
      targetId: params.targetId,           // 目标ID，必填
      targetType: params.targetType,       // 目标类型，必填
      pageNum: params.pageNum || 1,
      pageSize: params.pageSize || 10,
      sortType: params.sortType || 0,      // 排序方式（0-最新，1-最热）
      ...params
    }
  })
}

// 获取我点赞的评论
export function getMyLikedComments(params) {
  return request({
    url: '/comment/my/likes',
    method: 'get',
    params
  })
}

// 点赞评论
export function likeComment(commentId) {
  return request({
    url: `/comment/like/${commentId}`,  // 注意：这里是 /comment/like/{commentId}
    method: 'post'
  })
}

// 取消点赞评论
export function unlikeComment(commentId) {
  return request({
    url: `/comment/like/${commentId}`,  // 注意：这里是 /comment/like/{commentId} (DELETE)
    method: 'delete'
  })
}

// 获取回复列表
export function getCommentReplies(commentId, params) {
  return request({
    url: `/comment/replies/${commentId}`,  // 注意：这里是 /comment/replies/{commentId}
    method: 'get',
    params
  })
}

// 获取评论统计数据
export function getCommentStatistics(params) {
  return request({
    url: '/comment/stats',  // 注意：这里是 /comment/stats，不是 /comment/statistics
    method: 'get',
    params: {
      targetId: params.targetId,     // 目标ID，必填
      targetType: params.targetType   // 目标类型，必填
    }
  })
}

// 获取用户发布的评论列表
export function getUserComments(userId, params) {
  return request({
    url: `/comment/user/${userId}`,  // 注意：这里是 /comment/user/{userId}
    method: 'get',
    params: {
      pageNum: params?.pageNum || 1,
      pageSize: params?.pageSize || 10,
      targetType: params?.targetType,  // 目标类型过滤，可选
      ...params
    }
  })
}

// 举报评论（支持多级评论）
export function reportComment(commentId, data) {
  return request({
    url: `/comment/report/${commentId}`,
    method: 'post',
    data: {
      reportContent: data?.reportContent || data?.reason
    }
  })
}
