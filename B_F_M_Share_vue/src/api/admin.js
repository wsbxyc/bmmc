// src/api/admin.js
import request from '@/services/request'

// 用户管理
export function adminGetUsers(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

export function adminBanUser(data) {
  return request({
    url: '/admin/user/ban',
    method: 'post',
    data
  })
}

// 说说管理
export function adminGetMoments(params) {
  return request({
    url: '/admin/moments',
    method: 'get',
    params
  })
}

export function adminDeleteMoment(data) {
  return request({
    url: '/admin/moment/delete',
    method: 'post',
    data
  })
}

// 举报管理
export function adminGetReports(params) {
  return request({
    url: '/admin/reports',
    method: 'get',
    params
  })
}

export function adminHandleReport(data) {
  return request({
    url: '/admin/report/handle',
    method: 'post',
    data
  })
}

// 日志管理
export function adminGetLogs(params) {
  return request({
    url: '/admin/logs',
    method: 'get',
    params
  })
}

// 管理员个人信息
export function adminGetProfile() {
  return request({
    url: '/admin/profile',
    method: 'get'
  })
}

export function adminUpdateProfile(data) {
  return request({
    url: '/admin/profile',
    method: 'put',
    data
  })
}

// 图书管理
export function adminGetBooks(params) {
  return request({
    url: '/admin/books',
    method: 'get',
    params
  })
}

export function adminSaveBook(data) {
  return request({
    url: '/admin/book',
    method: 'post',
    data
  })
}

export function adminUpdateBook(data) {
  return request({
    url: '/admin/book',
    method: 'put',
    data
  })
}

export function adminDeleteBook(id) {
  return request({
    url: `/admin/book/${id}`,
    method: 'delete'
  })
}

// 电影管理
export function adminGetFilms(params) {
  return request({
    url: '/admin/films',
    method: 'get',
    params
  })
}

export function adminSaveFilm(data) {
  return request({
    url: '/admin/film',
    method: 'post',
    data
  })
}

export function adminUpdateFilm(data) {
  return request({
    url: '/admin/film',
    method: 'put',
    data
  })
}

export function adminDeleteFilm(id) {
  return request({
    url: `/admin/film/${id}`,
    method: 'delete'
  })
}

// 音乐管理
export function adminGetMusics(params) {
  return request({
    url: '/admin/musics',
    method: 'get',
    params
  })
}

export function adminSaveMusic(data) {
  return request({
    url: '/admin/music',
    method: 'post',
    data
  })
}

export function adminUpdateMusic(data) {
  return request({
    url: '/admin/music',
    method: 'put',
    data
  })
}

export function adminDeleteMusic(id) {
  return request({
    url: `/admin/music/${id}`,
    method: 'delete'
  })
}

// 月度报告管理
export function adminGetMonthlyReports(params) {
  return request({
    url: '/admin/monthly-reports',
    method: 'get',
    params
  })
}

export function adminDeleteMonthlyReport(id) {
  return request({
    url: `/admin/monthly-report/${id}`,
    method: 'delete'
  })
}