// src/api/movie.js
import request from '@/services/request'

/**
 * ==================== 电影接口 ====================
 * 注意：接口路径中使用的是 /film 而不是 /movie
 */

// 获取电影列表
export function getMovieList(params) {
  return request({
    url: '/film/list',  // 注意：这里是 /film/list，不是 /movie/list
    method: 'get',
    params
  })
}

// 搜索电影
export function searchMovies(params) {
  return request({
    url: '/film/search',  // 注意：这里是 /film/search，不是 /movie/search
    method: 'get',
    params
  })
}

// 获取电影详情
export function getMovieDetail(filmId) {  // 参数名改为 filmId
  return request({
    url: `/film/detail/${filmId}`,  // 注意：这里是 /film/detail/{filmId}，不是 /movie/detail/{id}
    method: 'get'
  })
}

// 获取用户状态电影列表（想看/在看/看过）
export function getUserMovieStatusList(status, params) {  // 注意：需要 status 参数
  return request({
    url: `/film/status/list/${status}`,  // 注意：这里是 /film/status/list/{status}
    method: 'get',
    params: {
      pageNum: params?.pageNum || 1,
      pageSize: params?.pageSize || 10,
      sortField: params?.sortField,
      sortType: params?.sortType,
      ...params
    }
  })
}

// 获取用户对某部电影的状态
export function getUserMovieStatus(filmId) {  // 新增：获取用户电影状态
  return request({
    url: `/film/status/${filmId}`,  // 注意：这里是 /film/status/{filmId}
    method: 'get'
  })
}

// 更新电影状态（想看/在看/看过）
export function updateMovieStatus(data) {  // 新增：更新电影状态
  return request({
    url: '/film/status',
    method: 'post',  // 或 put，根据后端实际接口
    data: {
      filmId: data.filmId,
      status: data.status,  // 1-想看，2-在看，3-看过
      score: data.score,     // 评分（可选）
      review: data.review    // 评论（可选）
    }
  })
}

// 添加想看（快捷方式）
export function addToWatchlist(filmId) {  // 修改：使用 filmId 参数
  return updateMovieStatus({
    filmId: filmId,
    status: 1  // 1-想看
  })
}

// 标记为在看
export function markAsWatching(filmId) {  // 新增：标记为在看
  return updateMovieStatus({
    filmId: filmId,
    status: 2  // 2-在看
  })
}

// 标记为看过
export function markAsWatched(filmId, score, review) {  // 新增：标记为看过
  return updateMovieStatus({
    filmId: filmId,
    status: 3,  // 3-看过
    score: score,
    review: review
  })
}

// 获取电影评分
export function getMovieRatings(filmId, params) {  // 新增：获取电影评分列表
  return request({
    url: `/film/rating/${filmId}`,
    method: 'get',
    params
  })
}

// 提交电影评分
export function submitMovieRating(data) {  // 新增：提交电影评分
  return request({
    url: '/film/rating',
    method: 'post',
    data: {
      filmId: data.filmId,
      score: data.score,
      review: data.review
    }
  })
}