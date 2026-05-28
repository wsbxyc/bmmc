<template>
  <el-row :gutter="0" class="chat-page">
    <el-col :span="6" class="chat-sidebar-col">
      <div class="sidebar-container">
        <!-- 侧边栏顶部 Tab 切换 -->
        <div class="sidebar-tabs">
          <div 
            v-for="tab in ['messages', 'contacts', 'requests', 'blocked']" 
            :key="tab"
            :class="['sidebar-tab-item', currentSidebarTab === tab ? 'active' : '']"
            @click="switchSidebarTab(tab)"
          >
            <el-badge v-if="tab === 'messages' && totalUnread > 0" :value="totalUnread" class="tab-badge" />
            <el-badge v-if="tab === 'requests' && receivedUnreadCount > 0" :value="receivedUnreadCount" class="tab-badge" />
            <el-icon class="tab-icon">
              <el-icon v-if="tab === 'messages'"><ChatDotRound /></el-icon>
              <el-icon v-else-if="tab === 'contacts'"><User /></el-icon>
              <el-icon v-else-if="tab === 'requests'"><Bell /></el-icon>
              <el-icon v-else><WarningFilled /></el-icon>
            </el-icon>
            <span class="tab-text">
              {{ tab === 'messages' ? '消息' : (tab === 'contacts' ? '好友' : (tab === 'requests' ? '新朋友' : '黑名单')) }}
            </span>
          </div>
        </div>

        <!-- 1. 消息列表 (会话) -->
        <div v-if="currentSidebarTab === 'messages'" class="session-list-section">
          <div class="session-list">
            <el-empty v-if="sessions.length === 0" description="暂无会话" :image-size="60" />
            <div
              v-for="item in sessions"
              :key="item.sessionId"
              :class="['session-item', activeSessionId === String(item.sessionId) ? 'active' : '']"
              @click="selectSession(item)"
            >
              <el-avatar :size="40" :src="item.friendAvatar" class="session-avatar" @click="goProfile(item.friendId)">
                {{ item.friendName?.[0] }}
              </el-avatar>
              <div class="session-info">
                <div class="session-top">
                  <span class="friend-name">{{ item.displayName || item.friendName }}</span>
                  <span class="msg-time" v-if="item.lastMsgTime">{{ formatTimeShort(item.lastMsgTime) }}</span>
                </div>
                <div class="session-bottom">
                  <span class="last-msg">{{ item.lastMsgContent || '暂无消息' }}</span>
                  <el-badge
                    v-if="item.unreadCount && item.unreadCount > 0"
                    :value="item.unreadCount"
                    class="unread-badge"
                  />
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 2. 好友列表 -->
        <div v-else-if="currentSidebarTab === 'contacts'" class="contact-list-section">
           <div class="contact-search">
             <el-input v-model="contactSearchKey" placeholder="搜索好友" prefix-icon="Search" clearable />
           </div>
           <div class="contact-list" v-loading="contactLoading">
             <el-empty v-if="filteredContacts.length === 0" description="暂无好友" :image-size="60" />
             <div 
               v-for="contact in filteredContacts" 
               :key="contact.id"
               class="contact-item"
               @click="startChatWithContact(contact)"
             >
               <el-avatar :size="36" :src="contact.avatar" class="contact-avatar">
                 {{ contact.username?.[0] }}
               </el-avatar>
               <span class="contact-name">{{ contact.remark || contact.username }}</span>
             </div>
           </div>
        </div>

        <!-- 3. 新朋友 (好友申请) -->
        <div v-else-if="currentSidebarTab === 'requests'" class="request-full-section">
          <div class="request-tabs-header">
            <div 
              :class="['sub-tab-item', activeRequestTab === 'received' ? 'active' : '']"
              @click="switchRequestTab('received')"
            >
              收到的申请
            </div>
            <div 
              :class="['sub-tab-item', activeRequestTab === 'sent' ? 'active' : '']"
              @click="switchRequestTab('sent')"
            >
              发出的申请
            </div>
          </div>
          
          <div class="request-list-full" v-loading="reqLoading">
            <el-empty v-if="currentRequests.length === 0" description="暂无记录" :image-size="50" />
            <div v-else>
              <div
                v-for="r in currentRequests"
                :key="r.id"
                class="request-item"
              >
                <div class="request-row">
                  <!-- 头像 -->
                  <el-avatar :size="36" :src="activeRequestTab === 'received' ? r.fromAvatar : r.toAvatar" />

                  <!-- 用户名 + 时间 -->
                  <div class="req-info">
                    <span class="req-name">{{ activeRequestTab === 'received' ? r.fromUsername : r.toUsername }}</span>
                    <span class="req-time">{{ formatTime(r.createTime) }}</span>
                  </div>

                  <!-- 同意 / 拒绝 按钮 -->
                  <div class="request-actions" v-if="activeRequestTab === 'received'">
                    <template v-if="r.status === 0">
                      <el-button size="small" type="primary" @click="handleRequest(r, 1)">同意</el-button>
                      <el-button size="small" @click="handleRequest(r, 2)">拒绝</el-button>
                    </template>
                    <span v-else class="status-text">
                      {{ r.status === 1 ? '已同意' : (r.status === 2 ? '已拒绝' : '已忽略') }}
                    </span>
                  </div>

                  <!-- 发出的申请：状态 -->
                  <div class="request-status-display" v-else>
                    <el-tag v-if="r.status === 0" type="warning" size="small">等待验证</el-tag>
                    <el-tag v-else-if="r.status === 1" type="success" size="small">已通过</el-tag>
                    <el-tag v-else type="info" size="small">已拒绝</el-tag>
                  </div>
                </div>

                <!-- 留言（如果有） -->
                <div class="req-msg-wrapper" v-if="r.message">
                  <span class="req-msg">留言: {{ r.message }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 4. 黑名单列表 -->
        <div v-else class="blocked-list-section">
          <div class="blocked-panel" v-loading="blockedLoading">
            <div class="blocked-header">
              <span class="blocked-title">黑名单</span>
              <span class="blocked-count">共 {{ blockedList.length }} 人</span>
            </div>
            <el-empty v-if="blockedList.length === 0" description="暂无拉黑用户" :image-size="72" />
            <div v-else class="blocked-list">
              <div 
                v-for="user in blockedList" 
                :key="user.id"
                class="blocked-item"
              >
                <el-avatar :size="44" :src="user.avatar" class="blocked-avatar">
                  {{ user.username?.[0] }}
                </el-avatar>
                <div class="blocked-user-info">
                  <span class="blocked-name">{{ user.remark || user.username }}</span>
                  <span class="blocked-username">@{{ user.username }}</span>
                </div>
                <el-tag type="danger" effect="light" size="small">已拉黑</el-tag>
                <el-button 
                  class="unblock-btn"
                  type="primary" 
                  size="small"
                  plain
                  @click="handleUnblock(user)"
                >
                  解除拉黑
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-col>

    <el-col :span="18" class="chat-main-col">
      <div class="chat-container">
        <div class="chat-header">
          <div class="header-info">
            <span class="chat-title">{{ currentFriendName || '未选择会话' }}</span>
            <span v-if="activeFriendId" class="online-status"></span>
          </div>
          <div class="header-actions" v-if="activeFriendId">
            <el-button type="primary" link icon="Edit" class="action-btn" @click="handleSetRemark">备注</el-button>
            <el-popconfirm
              title="确定要拉黑该好友吗？拉黑后将无法收发消息"
              @confirm="handleBlockFriend"
              confirm-button-text="拉黑"
              cancel-button-text="取消"
              confirm-button-type="danger"
            >
              <template #reference>
                <el-button type="warning" link icon="Lock" class="action-btn">拉黑</el-button>
              </template>
            </el-popconfirm>
            <el-popconfirm
              title="确定要删除该好友吗？删除后将同时删除聊天记录"
              @confirm="handleDeleteFriend"
              confirm-button-text="删除"
              cancel-button-text="取消"
              confirm-button-type="danger"
            >
              <template #reference>
                <el-button type="danger" link icon="Delete" class="action-btn">删除</el-button>
              </template>
            </el-popconfirm>
          </div>
        </div>

        <div class="messages-container" ref="msgRef">
          <el-empty v-if="!activeFriendId" description="选择左侧好友开始聊天" :image-size="150"></el-empty>
          <div
            v-else
            v-for="msg in messages"
            :key="msg.id"
            :class="['msg-row', msg.isMine ? 'mine' : 'other']"
          >
            <el-avatar :size="36" :src="msg.isMine ? userStore.userInfo?.avatar : currentFriendAvatar" class="msg-avatar" @click="msg.isMine ? goProfile(userStore.userInfo?.id) : goProfile(activeFriendId)" />
            <div class="msg-content-box">
               <div class="msg-bubble" :class="{ 'msg-image': msg.messageType === 1, 'withdrawn': msg.isWithdrawn === 1 }" @contextmenu.prevent="showMessageMenu(msg, $event)">
                 <!-- 已撤回消息 -->
                 <template v-if="msg.isWithdrawn === 1">
                   <span class="withdrawn-text">消息已撤回</span>
                 </template>
                 <!-- 文本消息 -->
                 <template v-else-if="msg.messageType === 0">
                   {{ msg.content }}
                 </template>
                 <!-- 图片消息 -->
                 <template v-else-if="msg.messageType === 1">
                   <div v-if="!msg.content" class="image-error">图片加载失败</div>
                   <img v-else :src="msg.content" class="chat-image" @click="previewImage(msg.content)" @error="handleImageError" alt="图片" />
                 </template>
               </div>
               <div class="msg-footer">
                  <span class="time">{{ formatTime(msg.createTime) }}</span>
                  <span v-if="msg.isMine" :class="['read-status', msg.status === 1 ? 'read' : 'unread']">
                    {{ msg.status === 1 ? '已读' : '未读' }}
                  </span>
               </div>
            </div>
          </div>
        </div>

        <div class="chat-input-area" v-if="activeFriendId">
          <div class="input-toolbar">
            <el-button type="info" text circle @click="showEmojiPicker = !showEmojiPicker">
              <el-icon :size="20"><Sunny /></el-icon>
            </el-button>
            <el-upload
              class="chat-image-upload"
              :action="'/api/common/upload?type=chat'"
              :show-file-list="false"
              :on-success="handleImageUploadSuccess"
              :on-error="handleImageUploadError"
              accept="image/*"
            >
              <el-button type="info" text circle>
                <el-icon :size="20"><Picture /></el-icon>
              </el-button>
            </el-upload>
            
            <!-- Emoji选择器 -->
            <div v-if="showEmojiPicker" class="chat-emoji-picker">
              <div class="emoji-header">
                <span>选择表情</span>
                <el-icon class="emoji-close" @click="showEmojiPicker = false"><Close /></el-icon>
              </div>
              <div class="emoji-grid">
                <span
                  v-for="emoji in emojis"
                  :key="emoji"
                  class="emoji-item"
                  @click="insertEmoji(emoji)"
                >
                  {{ emoji }}
                </span>
              </div>
            </div>
          </div>
          <el-input
            v-model="msgContent"
            type="textarea"
            :rows="3"
            placeholder="输入消息..."
            resize="none"
            class="msg-input"
            @keydown.enter.prevent="handleSend"
          ></el-input>
          <div class="input-actions">
            <span class="tip">Enter 发送</span>
            <el-button type="primary" :loading="sending" @click="handleSend">发送</el-button>
          </div>
        </div>
      </div>
    </el-col>
  </el-row>
  
  <!-- 图片预览组件 -->
  <el-image-viewer
    v-if="previewVisible"
    :url-list="[previewImageUrl]"
    @close="previewVisible = false"
  />
  
  <!-- 消息右键菜单 -->
  <div
    v-if="showMenu"
    class="message-context-menu"
    :style="{ left: menuPosition.x + 'px', top: menuPosition.y + 'px' }"
    @click.stop
  >
    <div
      v-if="selectedMessage && canWithdraw(selectedMessage)"
      class="menu-item"
      @click="handleWithdraw"
    >
      撤回
    </div>
    <div
      class="menu-item"
      @click="handleDeleteMessage"
    >
      删除
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, computed, nextTick, onBeforeUnmount, watch } from 'vue'
import { ElMessage, ElMessageBox, ElImageViewer } from 'element-plus'
import { ChatDotRound, User, Bell, Search, Delete, Lock, Unlock, WarningFilled, Sunny, Picture, Close } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import {
  getChatList,
  getChatHistory,
  sendMessage,
  longPollMessages,
  markAllMessagesRead,
  getReceivedFriendRequests,
  getSentFriendRequests,
  handleFriendRequest,
  getFriendList,
  getFriendRequestUnreadCount,
  setFriendRemark,
  deleteFriend,
  toggleBlockFriend,
  getBlockList,
  withdrawMessage,
  deleteMessage
} from '@/api/friend'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const currentSidebarTab = ref('messages')
const sessions = ref([])
const activeSessionId = ref('')
const activeFriendId = ref(null)
const currentFriendName = ref('')
const currentFriendAvatar = ref('')
const messages = ref([])
const msgContent = ref('')
const sending = ref(false)
const msgRef = ref(null)
const lastMsgId = ref(0)

const contacts = ref([])
const contactSearchKey = ref('')
const contactLoading = ref(false)
const filteredContacts = computed(() => {
  if (!contactSearchKey.value) return contacts.value
  return contacts.value.filter(c => 
    (c.remark && c.remark.includes(contactSearchKey.value)) ||
    (c.username && c.username.includes(contactSearchKey.value))
  )
})

const activeRequestTab = ref('received')
const receivedRequests = ref([])
const sentRequests = ref([])
const reqLoading = ref(false)
const receivedUnreadCount = ref(0) 
const blockedList = ref([])
const blockedLoading = ref(false)

const currentRequests = computed(() => {
  return activeRequestTab.value === 'received' ? receivedRequests.value : sentRequests.value
})

const totalUnread = computed(() => {
  return sessions.value.reduce((acc, cur) => acc + (cur.unreadCount || 0), 0)
})

const pollingState = {
  isPolling: false,
  shouldStop: false
}

// Emoji相关
const showEmojiPicker = ref(false)
const emojis = [
  '😀', '😃', '😄', '😁', '😆', '😅', '😂', '🤣',
  '😊', '😇', '🙂', '🙃', '😉', '😌', '😍', '🥰',
  '😘', '😗', '😙', '😚', '😋', '😛', '😝', '😜',
  '🤪', '🤨', '🧐', '🤓', '😎', '🤩', '🥳', '😏',
  '😒', '😞', '😔', '😟', '😕', '🙁', '☹️', '😣',
  '😖', '😫', '😩', '🥺', '😢', '😭', '😤', '😠',
  '😡', '🤬', '🤯', '😳', '🥵', '🥶', '😱', '😨',
  '😰', '😥', '😓', '🤗', '🤔', '🤭', '🤫', '🤥'
]

// 图片预览相关
const previewVisible = ref(false)
const previewImageUrl = ref('')

// 消息菜单相关
const showMenu = ref(false)
const menuPosition = ref({ x: 0, y: 0 })
const selectedMessage = ref(null)

// 检查消息是否可以撤回（2分钟内）
const canWithdraw = (msg) => {
  if (!msg.isMine) return false
  if (msg.isWithdrawn === 1) return false
  const createTime = dayjs(msg.createTime)
  const now = dayjs()
  const diffMinutes = now.diff(createTime, 'minute')
  return diffMinutes <= 2
}

// 显示消息右键菜单
const showMessageMenu = (msg, event) => {
  selectedMessage.value = msg
  menuPosition.value = { x: event.clientX, y: event.clientY }
  showMenu.value = true
}

// 关闭菜单
const closeMenu = () => {
  showMenu.value = false
  selectedMessage.value = null
}

// 处理撤回消息
const handleWithdraw = async () => {
  if (!selectedMessage.value) return
  
  try {
    const res = await withdrawMessage(selectedMessage.value.id)
    if (res.code === 1) {
      ElMessage.success('消息已撤回')
      await loadHistory()
    } else {
      ElMessage.error(res.msg || '撤回失败，可能已超过2分钟')
    }
  } catch (error) {
    ElMessage.error('撤回失败')
  }
  closeMenu()
}

// 处理删除消息
const handleDeleteMessage = async () => {
  if (!selectedMessage.value) return
  
  try {
    const res = await deleteMessage(selectedMessage.value.id)
    if (res.code === 1) {
      ElMessage.success('消息已删除')
      await loadHistory()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    ElMessage.error('删除失败')
  }
  closeMenu()
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('MM-DD HH:mm')
}

// 插入emoji
const insertEmoji = (emoji) => {
  msgContent.value += emoji
  showEmojiPicker.value = false
}

// 图片上传成功
const handleImageUploadSuccess = async (response) => {
  if (response.code === 1) {
    try {
      await sendMessage({
        toUserId: activeFriendId.value,
        content: response.data,
        messageType: 1
      })
      await loadHistory()
      await loadSessions()
      ElMessage.success('图片发送成功')
    } catch (error) {
      ElMessage.error(error.message || '发送失败')
    }
  } else {
    ElMessage.error(response.msg || '图片上传失败')
  }
}

// 图片上传失败
const handleImageUploadError = () => {
  ElMessage.error('图片上传失败')
}

// 预览图片
const previewImage = (url) => {
  previewImageUrl.value = url
  previewVisible.value = true
}

// 图片加载失败处理
const handleImageError = (e) => {
  console.error('图片加载失败:', e.target.src)
  ElMessage.error('图片加载失败')
}

// 下载文件
const downloadFile = (url, fileName) => {
  const link = document.createElement('a')
  link.href = url
  link.download = fileName || 'download'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

const formatTimeShort = (time) => {
  if (!time) return ''
  const date = dayjs(time)
  const now = dayjs()
  if (date.isSame(now, 'day')) {
    return date.format('HH:mm')
  } else if (date.isSame(now.subtract(1, 'day'), 'day')) {
    return '昨天'
  } else {
    return date.format('MM-DD')
  }
}

const decorateMessages = (rawList = []) => {
  const myId = userStore.userInfo?.id
  return rawList.map((m) => ({
    ...m,
    isMine: myId && m.fromUserId === myId
  }))
}

const scrollToBottom = async () => {
  await nextTick()
  if (msgRef.value) {
    msgRef.value.scrollTop = msgRef.value.scrollHeight
  }
}

const handleDeleteFriend = async () => {
  if (!activeFriendId.value) return
  
  try {
    await deleteFriend(activeFriendId.value)
    ElMessage.success('删除好友成功')
    
    activeFriendId.value = null
    currentFriendName.value = ''
    currentFriendAvatar.value = ''
    messages.value = []
    
    if (currentSidebarTab.value === 'messages') {
      await loadSessions()
    } else if (currentSidebarTab.value === 'contacts') {
      await loadContacts()
    }
  } catch (error) {
    console.error('删除好友失败:', error)
    ElMessage.error(error.message || '删除好友失败')
  }
}

const normalizeSession = (item) => {
  const displayName = item.remark || item.friendRemark || item.friendName || item.username || ''
  return {
    ...item,
    displayName
  }
}

const sortSessions = (list = []) => {
  return list.sort((a, b) => {
    const timeA = new Date(a.lastMsgTime || a.updateTime || a.createTime || 0).getTime()
    const timeB = new Date(b.lastMsgTime || b.updateTime || b.createTime || 0).getTime()
    return timeB - timeA
  })
}

const loadSessions = async () => {
  try {
    const res = await getChatList()
    const data = res.data || []
    const raw = Array.isArray(data) ? data : data.list || data.records || []
    sessions.value = sortSessions(raw.map(normalizeSession))
  } catch (error) {
    console.error('加载聊天列表失败', error)
  }
}

const handleBlockFriend = async () => {
  if (!activeFriendId.value) return
  
  try {
    await toggleBlockFriend(activeFriendId.value, true)
    ElMessage.success('已拉黑该好友')
    
    activeFriendId.value = null
    currentFriendName.value = ''
    currentFriendAvatar.value = ''
    messages.value = []
    
    if (currentSidebarTab.value === 'messages') {
      await loadSessions()
    } else if (currentSidebarTab.value === 'contacts') {
      await loadContacts()
    }
  } catch (error) {
    console.error('拉黑好友失败:', error)
    ElMessage.error(error.message || '拉黑好友失败')
  }
}

const handleUnblock = async (user) => {
  try {
    await toggleBlockFriend(user.id, false)
    ElMessage.success('已解除拉黑')
    await loadBlockedList()
  } catch (error) {
    console.error('解除拉黑失败:', error)
    ElMessage.error(error.message || '解除拉黑失败')
  }
}

const loadBlockedList = async () => {
  blockedLoading.value = true
  try {
    const res = await getBlockList({ pageNum: 1, pageSize: 100 })
    const data = res.data || {}
    blockedList.value = data.list || []
  } catch (error) {
    console.error('加载黑名单失败:', error)
    ElMessage.error('加载黑名单失败')
  } finally {
    blockedLoading.value = false
  }
}

// 设置好友备注
const handleSetRemark = () => {
  if (!activeFriendId.value) return
  
  // 查找当前好友的原始信息
  const friend = contacts.value.find(c => c.id === activeFriendId.value)
  const currentRemark = friend ? friend.remark : ''
  
  ElMessageBox.prompt('请输入好友备注名', '设置备注', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputValue: currentRemark,
    inputPattern: /^.{0,20}$/,
    inputErrorMessage: '备注名不能超过20个字符'
  }).then(async ({ value }) => {
    try {
      const res = await setFriendRemark({
        friendId: activeFriendId.value,
        remark: value
      })
      
      if (res.code === 1) {
        ElMessage.success('备注设置成功')
        // 更新本地数据
        if (friend) {
          friend.remark = value
        }
        // 如果当前正在聊天，更新标题
        currentFriendName.value = value || friend?.username || currentFriendName.value
        // 更新会话列表中的名称（如果存在）
        const session = sessions.value.find(s => s.friendId === activeFriendId.value)
        if (session) {
          session.remark = value
          session.displayName = value || session.friendName || session.username || ''
        }
      } else {
        ElMessage.error(res.msg || '设置失败')
      }
    } catch (e) {
      ElMessage.error(e.message || '设置失败')
    }
  }).catch(() => {})
}

// 侧边栏Tab切换
const switchSidebarTab = async (tab) => {
  currentSidebarTab.value = tab
  try {
    if (tab === 'messages') {
      await loadSessions()
    } else if (tab === 'contacts') {
      await loadContacts()
    } else if (tab === 'requests') {
      await loadRequests()
    } else if (tab === 'blocked') {
      await loadBlockedList()
    }
  } catch (error) {
    ElMessage.error('加载失败，请稍后重试')
  }
}

const loadContacts = async () => {
  contactLoading.value = true
  try {
    const res = await getFriendList({ pageNum: 1, pageSize: 1000 })
    const data = res.data || {}
    contacts.value = data.list || data.records || []
  } catch (e) {
    ElMessage.error('加载好友列表失败')
  } finally {
    contactLoading.value = false
  }
}

const startChatWithContact = async (contact) => {
  const existingSession = sessions.value.find(s => s.friendId === contact.id)
  if (existingSession) {
    currentSidebarTab.value = 'messages'
    selectSession(existingSession)
  } else {
    const newSession = {
      sessionId: 'temp_' + contact.id,
      friendId: contact.id,
      friendName: contact.remark || contact.username,
      displayName: contact.remark || contact.username,
      friendAvatar: contact.avatar,
      unreadCount: 0
    }
    currentSidebarTab.value = 'messages'
    activeSessionId.value = newSession.sessionId
    activeFriendId.value = contact.id
    currentFriendName.value = newSession.friendName
    currentFriendAvatar.value = newSession.friendAvatar
    messages.value = []
    await loadHistory()
  }
}

const switchRequestTab = async (tab) => {
  activeRequestTab.value = tab
  await loadRequests()
}

const loadRequests = async () => {
  reqLoading.value = true
  try {
    if (activeRequestTab.value === 'received') {
      const res = await getReceivedFriendRequests({ pageNum: 1, pageSize: 50 })
      const data = res.data || {}
      receivedRequests.value = data.list || data.records || []
    } else {
      const res = await getSentFriendRequests({ pageNum: 1, pageSize: 50 })
      const data = res.data || {}
      sentRequests.value = data.list || data.records || []
    }
  } catch (e) {
    ElMessage.error(e.message || '加载好友申请失败')
  } finally {
    reqLoading.value = false
  }
}

const handleRequest = async (req, status) => {
  try {
    const res = await handleFriendRequest({ requestId: req.id, status })
    if (res.code === 1) {
      ElMessage.success(res.msg || '操作成功')
      await loadRequests()
      await loadSessions()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

const updateSessionReadState = (friendId) => {
  const session = sessions.value.find(s => s.friendId === friendId)
  if (session) {
    session.unreadCount = 0
  }
}

const loadHistory = async () => {
  if (!activeFriendId.value) return

  try {
    const res = await getChatHistory(activeFriendId.value, {
      pageNum: 1,
      pageSize: 100
    })
    const data = res.data || {}
    let list = data.list || data.records || []
    
    list.sort((a, b) => {
        const timeA = new Date(a.createTime || a.sendTime).getTime()
        const timeB = new Date(b.createTime || b.sendTime).getTime()
        return timeA - timeB
    })
    
    console.log('加载聊天历史:', list)

    messages.value = decorateMessages(list)
    if (messages.value.length > 0) {
      lastMsgId.value = messages.value[messages.value.length - 1].id
    }
    
    await scrollToBottom()
    await markAllMessagesRead(activeFriendId.value)
    updateSessionReadState(activeFriendId.value)
  } catch (error) {
    ElMessage.error(error.message || '加载消息失败')
  }
}

const selectSession = async (item) => {
  activeSessionId.value = String(item.sessionId)
  activeFriendId.value = item.friendId
  currentFriendName.value = item.displayName || item.friendName
  currentFriendAvatar.value = item.friendAvatar
  updateSessionReadState(item.friendId)
  await loadHistory()
}

const handleSend = async () => {
  if (!msgContent.value || !msgContent.value.trim() || !activeFriendId.value) {
    return
  }

  sending.value = true
  const content = msgContent.value.trim()

  try {
    await sendMessage({
      toUserId: activeFriendId.value,
      content,
      messageType: 0 // 文本消息
    })
    msgContent.value = ''
    await loadHistory()
    await loadSessions()
  } catch (error) {
    ElMessage.error(error.message || '发送失败')
  } finally {
    sending.value = false
  }
}

const startPolling = async () => {
  if (pollingState.isPolling) return

  pollingState.isPolling = true
  pollingState.shouldStop = false

  while (!pollingState.shouldStop) {
    try {
      const res = await longPollMessages(lastMsgId.value || 0)
      const data = res.data || {}
      const newMsgs = data.messages || []

      if (data.lastMsgId) {
        lastMsgId.value = data.lastMsgId
      }

      if (newMsgs.length > 0) {
        await loadSessions()
        if (activeFriendId.value) {
          await loadHistory()
        }
      }
    } catch (error) {
      if (!pollingState.shouldStop) {
        await new Promise(resolve => setTimeout(resolve, 3000))
      }
    }
  }
  pollingState.isPolling = false
}

const stopPolling = () => {
  pollingState.shouldStop = true
}

onMounted(async () => {
  await loadSessions()
  await loadRequests()
  startPolling()
  document.addEventListener('click', closeMenu)
})

onBeforeUnmount(() => {
  stopPolling()
  document.removeEventListener('click', closeMenu)
})

watch(() => activeFriendId.value, () => scrollToBottom())
watch(() => messages.value.length, () => scrollToBottom())

const goProfile = (uid) => {
  if (!uid) return
  window.location.href = `/users/${uid}`
}
</script>

<style scoped>
.chat-page {
  width: 100%;
  min-height: calc(100dvh - 140px);
  background: #ffffff;
  border-radius: var(--radius-lg);
  overflow: hidden;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-md);
  margin: 0;
  display: flex;
  align-items: stretch;
}

.chat-page :deep(.el-col-6) {
  flex: 0 0 28%;
  max-width: 28%;
}

.chat-page :deep(.el-col-18) {
  flex: 1 1 auto;
  max-width: none;
}

.chat-sidebar-col {
  border-right: 1px solid var(--border-color-light);
  display: flex;
  flex-direction: column;
  background: #ffffff;
  min-width: 280px;
}

.sidebar-container {
  min-height: 0;
  display: flex;
  flex-direction: column;
  flex: 1 1 auto;
}

.sidebar-tabs {
  display: flex;
  background-color: #fff;
  height: 64px;
  padding: 0 12px;
  gap: 8px;
  align-items: center;
  border-bottom: 1px solid var(--border-color-light);
}

.sidebar-tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--text-secondary);
  transition: var(--transition-base);
  border-radius: 12px;
  height: 44px;
  position: relative;
  background: var(--bg-page);
}

.sidebar-tab-item:hover {
  background-color: var(--color-primary-light);
  color: var(--color-primary);
}

.sidebar-tab-item.active {
  background: linear-gradient(135deg, var(--color-primary) 0%, #3F6AF2 100%);
  color: #ffffff;
  box-shadow: 0 4px 12px rgba(79, 123, 255, 0.3);
}

.tab-icon {
  font-size: 18px;
  margin-bottom: 2px;
}

.tab-text {
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.tab-badge {
  position: absolute;
  top: -2px;
  right: -2px;
  pointer-events: none;
  z-index: 10;
}

.session-list-section {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

.session-item {
  display: flex;
  padding: 14px 16px;
  cursor: pointer;
  transition: var(--transition-base);
  align-items: center;
  border-bottom: 1px solid var(--border-color-lighter);
}

.session-item:hover {
  background-color: var(--color-primary-light);
}

.session-item.active {
  background-color: var(--color-primary-light-2);
}

.session-avatar {
  margin-right: 14px;
  border: 2px solid transparent;
}

.session-item.active .session-avatar {
  border-color: var(--color-primary);
}

.session-info {
  flex: 1;
  min-width: 0;
}

.session-top {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}

.friend-name {
  font-weight: 700;
  color: var(--text-main);
  font-size: 15px;
}

.msg-time {
  font-size: 11px;
  color: var(--text-secondary);
}

.session-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.last-msg {
  font-size: 13px;
  color: var(--text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 160px;
}

.contact-search {
  padding: 16px;
}

.contact-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  cursor: pointer;
  transition: var(--transition-base);
  border-radius: 12px;
  margin: 2px 8px;
}

.contact-item:hover {
  background-color: var(--color-primary-light);
}

.contact-name {
  font-size: 14px;
  color: var(--text-main);
  font-weight: 600;
}

.request-tabs-header {
  display: flex;
  border-bottom: 1px solid var(--border-color-light);
  background-color: #fff;
  padding: 0 10px;
}

.sub-tab-item {
  flex: 1;
  text-align: center;
  padding: 14px 0;
  font-size: 14px;
  cursor: pointer;
  color: var(--text-secondary);
  border-bottom: 2px solid transparent;
  transition: var(--transition-base);
  font-weight: 600;
}

.sub-tab-item.active {
  color: var(--color-primary);
  border-bottom-color: var(--color-primary);
}

/* 申请卡片 - 已修改为你要的布局 */
.request-item {
  padding: 16px;
  background: var(--color-info-light);
  border: 1px solid var(--border-color-light);
  border-radius: 14px;
  margin: 10px;
  transition: var(--transition-base);
  display: flex;
  flex-direction: column;
}

.request-item:hover {
  background: #ffffff;
  border-color: var(--color-primary-light-2);
  box-shadow: var(--shadow-sm);
}

/* 横向一行布局 */
.request-row {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}

/* 用户名 + 时间水平或垂直排列视情况，这里改为水平以节省空间，或者垂直并排 */
.req-info {
  display: flex;
  flex-direction: column;
  justify-content: center;
  flex: 1;
  min-width: 0;
}

.req-name {
  font-size: 15px;
  font-weight: 700;
  color: var(--text-main);
}

.req-time {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 4px;
}

/* 按钮靠右 */
.request-actions {
  display: flex;
  gap: 8px;
  margin-left: auto;
}

.request-status-display {
  margin-left: auto;
}

/* 留言单独一行，增加一些左边距对齐头像右侧 */
.req-msg-wrapper {
  width: 100%;
  margin-top: 12px;
  padding-left: 48px; /* 36px avatar + 12px gap */
  box-sizing: border-box;
}
.req-msg {
  font-size: 13px;
  color: var(--text-regular);
  background: #fff;
  padding: 8px 12px;
  border-radius: 8px;
  border: 1px solid var(--border-color-light);
  display: inline-block;
  word-break: break-all;
}

.status-text {
  font-size: 12px;
  color: var(--text-secondary);
}

.blocked-list-section {
  flex: 1;
  padding: 12px;
  background: var(--bg-page);
  overflow-y: auto;
}

.blocked-panel {
  min-height: 100%;
  background: #fff;
  border: 1px solid var(--border-color-light);
  border-radius: 16px;
  padding: 16px;
}

.blocked-title {
  font-size: 16px;
  font-weight: 800;
  color: var(--text-main);
}

.blocked-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border: 1px solid var(--border-color-lighter);
  border-radius: 12px;
  background: #ffffff;
  transition: var(--transition-base);
  margin-bottom: 8px;
}

.blocked-item:hover {
  border-color: var(--color-danger-light);
  background: var(--color-danger-light);
}

.blocked-name {
  font-size: 15px;
  font-weight: 700;
  color: var(--text-main);
}

/* 聊天容器：固定结构，消息区高度固定 */
.chat-container {
  display: flex;
  flex-direction: column;
  background: var(--bg-page);
  flex: 1 1 auto;
  min-height: 0;
  height: 100%; /* 让容器占满父级高度 */
}

.chat-header {
  height: 64px;
  border-bottom: 1px solid var(--border-color-light);
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
}

.chat-title {
  font-size: 18px;
  font-weight: 800;
  color: var(--text-main);
}

.online-status {
  width: 8px;
  height: 8px;
  background-color: var(--color-success);
  border-radius: 50%;
  display: inline-block;
  margin-left: 8px;
}

/* 消息容器：固定高度，超出滚动 */
.messages-container {
  /* 固定高度：比如 500px，你可以按需要改 */
  height: 500px;
  max-height: 500px;
  min-height: 500px;
  padding: 24px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.msg-row {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  max-width: 80%;
}

.msg-row.mine {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.msg-bubble {
  padding: 12px 18px;
  border-radius: 18px;
  font-size: 14px;
  line-height: 1.6;
  position: relative;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.03);
  word-break: break-all;
}

.msg-row.other .msg-bubble {
  background: #ffffff;
  color: var(--text-main);
  border-bottom-left-radius: 4px;
  border: 1px solid #ffffff;
}

.msg-row.mine .msg-bubble {
  background: linear-gradient(135deg, var(--color-primary) 0%, #3F6AF2 100%);
  color: #ffffff;
  border-bottom-right-radius: 4px;
}

.msg-footer {
  display: flex;
  gap: 8px;
  font-size: 11px;
  color: var(--text-secondary);
  align-items: center;
  margin-top: 4px;
}

.msg-row.mine .msg-footer {
  flex-direction: row-reverse;
}

.read-status.unread {
  color: var(--color-primary);
  font-weight: 700;
}

.chat-input-area {
  background: #ffffff;
  padding: 20px 24px;
  border-top: 1px solid var(--border-color-light);
  display: flex;
  flex-direction: column;
}

.msg-input :deep(.el-textarea__inner) {
  border: none;
  background: var(--bg-page);
  border-radius: 12px;
  padding: 12px;
  font-size: 14px;
  line-height: 1.5;
  color: var(--text-main);
  box-shadow: none !important;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: 12px;
  gap: 12px;
}

/* 输入工具栏 */
.input-toolbar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  position: relative;
}

.chat-image-upload {
  display: inline-block;
}

/* Emoji选择器 */
.chat-emoji-picker {
  position: absolute;
  bottom: 100%;
  left: 0;
  z-index: 1000;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 8px;
  max-width: 320px;
  max-height: 200px;
  overflow-y: auto;
}

.chat-emoji-picker .emoji-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid #ebeef5;
  font-size: 14px;
  color: #606266;
}

.chat-emoji-picker .emoji-close {
  cursor: pointer;
  font-size: 16px;
  transition: color 0.3s;
}

.chat-emoji-picker .emoji-close:hover {
  color: var(--el-color-primary);
}

.chat-emoji-picker .emoji-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 8px;
}

.chat-emoji-picker .emoji-item {
  font-size: 20px;
  cursor: pointer;
  text-align: center;
  padding: 4px;
  border-radius: 4px;
  transition: all 0.2s;
}

.chat-emoji-picker .emoji-item:hover {
  background-color: #f0f0f0;
  transform: scale(1.1);
}

/* 消息气泡样式 */
.msg-bubble.msg-image {
  padding: 4px;
  background: transparent !important;
  border: none !important;
}

.chat-image {
  max-width: 200px;
  max-height: 200px;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.2s;
}

.chat-image:hover {
  transform: scale(1.02);
}

.image-error {
  padding: 20px;
  color: #999;
  font-size: 14px;
  text-align: center;
  background: #f5f5f5;
  border-radius: 8px;
  min-width: 100px;
}

/* 已撤回消息样式 */
.msg-bubble.withdrawn {
  background: #f0f0f0 !important;
  color: #999 !important;
}

.withdrawn-text {
  font-size: 13px;
  font-style: italic;
}

/* 消息右键菜单 */
.message-context-menu {
  position: fixed;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  z-index: 2000;
  min-width: 80px;
}

.menu-item {
  padding: 10px 16px;
  cursor: pointer;
  font-size: 14px;
  color: #606266;
  transition: background 0.2s;
}

.menu-item:hover {
  background: #f5f7fa;
  color: #409eff;
}

@media (max-width: 1200px) {
  .chat-page {
    min-height: calc(100dvh - 120px);
  }

  .chat-sidebar-col {
    min-width: 250px;
  }

  .chat-page :deep(.el-col-6) {
    flex-basis: 34%;
    max-width: 34%;
  }
}

::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
::-webkit-scrollbar-thumb {
  background: var(--border-color);
  border-radius: 3px;
}
::-webkit-scrollbar-thumb:hover {
  background: var(--text-secondary);
}
</style>
