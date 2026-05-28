// src/api/friend.js
import request from '@/services/request'

/**
 * ==================== 好友管理接口 ====================
 */

// 检查是否是好友
export function checkIsFriend(targetUserId) {
  return request({
    url: `/friend/check/${targetUserId}`,
    method: 'get'
  })
}

// 获取好友列表
export function getFriendList(params) {
  return request({
    url: '/friend/list',
    method: 'get',
    params
  })
}

// 获取黑名单列表
export function getBlockList(params) {
  return request({
    url: '/friend/block/list',
    method: 'get',
    params
  })
}

// 设置好友备注
export function setFriendRemark(data) {
  return request({
    url: '/friend/remark',
    method: 'put',
    data
  })
}

// 发送好友请求
export function sendFriendRequest(data) {
  return request({
    url: '/friend/request',
    method: 'post',
    data
  })
}

// 处理好友请求
export function handleFriendRequest(data) {
  return request({
    url: '/friend/request',  // 注意：这里是 PUT /friend/request，不是 /friend/request/handle
    method: 'put',
    data
  })
}

// 标记好友申请为已读
export function markFriendRequestRead() {
  return request({
    url: '/friend/request/read',
    method: 'put'
  })
}

// 获取收到的好友请求
export function getReceivedFriendRequests(params) {
  return request({
    url: '/friend/request/received',
    method: 'get',
    params
  })
}

// 获取发送的好友请求
export function getSentFriendRequests(params) {
  return request({
    url: '/friend/request/sent',
    method: 'get',
    params
  })
}

// 获取好友申请未读数
export function getFriendRequestUnreadCount() {
  return request({
    url: '/friend/request/unread/count',
    method: 'get'
  })
}

// 搜索用户（用于添加好友）
export function searchUser(params) {
  return request({
    url: '/friend/search',
    method: 'get',
    params
  })
}

// 删除好友
export function deleteFriend(friendId) {
  return request({
    url: `/friend/${friendId}`,
    method: 'delete'
  })
}

// 拉黑/取消拉黑好友
export function toggleBlockFriend(friendId, block) {
  return request({
    url: `/friend/${friendId}/block`,
    method: 'put',
    params: { block }  // true-拉黑，false-取消拉黑
  })
}

// 获取好友详情
export function getFriendDetail(friendId) {
  return request({
    url: `/friend/${friendId}/detail`,
    method: 'get'
  })
}

/**
 * ==================== 聊天/消息接口 ====================
 */

// 心跳接口
export function heartbeat() {
  return request({
    url: '/chat/heartbeat',
    method: 'post'
  })
}

// 获取聊天历史记录
export function getChatHistory(friendId, params) {
  return request({
    url: `/chat/history/${friendId}`,
    method: 'get',
    params
  })
}

// 删除聊天记录
export function deleteChatHistory(friendId) {
  return request({
    url: `/chat/history/${friendId}`,
    method: 'delete'
  })
}

// 获取聊天列表
export function getChatList() {
  return request({
    url: '/chat/list',
    method: 'get'
    // 注意：接口文档显示没有请求参数
  })
}

// 长轮询获取新消息
export function longPollMessages(lastMsgId) {
  return request({
    url: '/chat/long-polling',
    method: 'get',
    params: { lastMsgId },
    timeout: 35000, // 设置35秒超时，略大于后端的30秒，避免前端提前超时报错
    silent: true    // 长轮询错误静默，不弹全局报错
  })
}

// 简单轮询获取新消息（降级方案）
export function simplePollMessages(lastMsgId) {
  return request({
    url: '/chat/polling',
    method: 'get',
    params: { lastMsgId }
  })
}

// 获取好友在线状态
export function getFriendOnlineStatus(friendId) {
  return request({
    url: `/chat/online/${friendId}`,
    method: 'get'
  })
}

// 打开聊天窗口
export function openChatWindow(friendId, params) {
  return request({
    url: `/chat/open-chat/${friendId}`,
    method: 'get',
    params
  })
}

// 标记指定消息为已读
export function markMessagesRead(messageIds) {
  return request({
    url: '/chat/read-messages',
    method: 'put',
    data: messageIds  // 直接发送消息ID数组
  })
}

// 标记与好友的所有消息为已读
export function markAllMessagesRead(friendId) {
  return request({
    url: `/chat/read/${friendId}`,
    method: 'put'
  })
}

// 发送消息
export function sendMessage(data) {
  return request({
    url: '/chat/send',
    method: 'post',
    data
  })
}

// 获取聊天会话信息
export function getChatSessionInfo(friendId) {
  return request({
    url: `/chat/session/${friendId}`,
    method: 'get'
  })
}

// 获取未读消息数量
export function getUnreadMsgCount() {
  return request({
    url: '/chat/unread',
    method: 'get'
  })
}

// 撤回消息
export function withdrawMessage(messageId) {
  return request({
    url: `/chat/withdraw/${messageId}`,
    method: 'post'
  })
}

// 删除消息
export function deleteMessage(messageId) {
  return request({
    url: `/chat/delete/${messageId}`,
    method: 'post'
  })
}
