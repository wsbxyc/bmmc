// src/api/film.js
import request from '@/services/request'

export function filmAction(data) {
  return request({
    url: '/film/action',
    method: 'post',
    data
  })
}

export function getFilmByCategory(category, params) {
  return request({
    url: `/film/category/${encodeURIComponent(category)}`,
    method: 'get',
    params
  })
}

export function getFilmChart(chartType, params) {
  return request({
    url: `/film/chart/${chartType}`,
    method: 'get',
    params
  })
}

export function getFilmComments(filmId, params) {
  return request({
    url: `/film/comments/${filmId}`,
    method: 'get',
    params
  })
}

export function getFilmDetail(filmId) {
  return request({
    url: `/film/detail/${filmId}`,
    method: 'get'
  })
}

export function getFilmStatistics(filmId) {
  return request({
    url: `/film/stats/${filmId}`,
    method: 'get'
  })
}

export function getUserFilmStatusList(statusOrParams, params) {
  let status = statusOrParams
  let finalParams = params

  // 兼容旧调用方式: getUserFilmStatusList({ status: 3, ... })
  if (typeof statusOrParams === 'object' && statusOrParams !== null) {
    status = statusOrParams.status || 3
    finalParams = statusOrParams
  }

  return request({
    url: `/film/status/list/${status}`,
    method: 'get',
    params: finalParams
  })
}

export function getUserFilmStatus(filmId) {
  return request({
    url: `/film/status/${filmId}`,
    method: 'get'
  })
}

export function getRecommendFilms() {
  return request({
    url: '/film/recommend',
    method: 'get'
  })
}