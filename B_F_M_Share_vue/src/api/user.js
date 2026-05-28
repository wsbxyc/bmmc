// src/api/user.js
import request from '@/services/request'
//查询个人信息
export function getUserCenterInfo() {
  return request({
    url: '/user/center/info',
    method: 'get'
  })
}
//修改个人信息
export function updateUserInfo(data) {
  return request({
    url: '/user/center/info',
    method: 'put',
    data
  })
}
//发送修改密码验证码
export function sendUpdatePwdCode(data) {
  return request({
    url: '/user/center/sendPwdCode',
    method: 'post',
    data
  })
}
//修改密码
export function updatePassword(data) {
  return request({
    url: '/user/center/updatePwd',
    method: 'put',
    data
  })
}
//用户登录
export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}
//退出登录
export function logout() {
  return request({
    url: '/user/logout',
    method: 'post'
  })
}
//刷新token
export function refreshToken() {
  return request({
    url: '/user/refresh/token',
    method: 'post'
  })
}
//用户注册提交
export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}
//发送注册邮箱验证码
export function sendRegisterCode(data) {
  return request({
    url: '/user/register/sendCode',
    method: 'post',
    data
  })
}

export function reportContent(data) {
  return request({
    url: '/user/report',
    method: 'post',
    data: {
      targetId: data.targetId,
      targetType: data.targetType,
      reportContent: data.reportContent,
      targetContent: data.targetContent || '' // 可选
    }
  })
}

// ============== 关注相关接口 ==============
export function followUser(targetUserId) {
  return request({
    url: `/user/follow/${targetUserId}`,
    method: 'post'
  })
}

export function unfollowUser(targetUserId) {
  return request({
    url: `/user/follow/${targetUserId}`,
    method: 'delete'
  })
}

export function getFollowStatus(targetUserId) {
  return request({
    url: `/user/follow/status/${targetUserId}`,
    method: 'get'
  })
}

export function getFansCount(userId) {
  return request({
    url: `/user/fans/count/${userId}`,
    method: 'get'
  })
}

export function updateUserPrivacy(data) {
  return request({
    url: '/user/center/privacy',
    method: 'put',
    data
  })
}

export function getUserProfile(userId) {
  return request({
    url: `/user/profile/${userId}`,
    method: 'get'
  })
}
