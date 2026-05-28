<!-- src/views/MomentDetail.vue -->
<template>
  <el-row :gutter="16">
    <el-col :span="16">
      <el-card v-if="moment" class="moment-card">
        <template #header>
          <div class="card-header">
            <span>动态详情</span>
            <el-button 
              v-if="moment.isOwn" 
              type="danger" 
              size="small"
              @click="handleDeleteMoment"
            >
              删除动态
            </el-button>
          </div>
        </template>
        <div class="header">
          <el-avatar :size="40" :src="moment.userAvatar" @click="$router.push(`/users/${moment.id}`)" />
          <div class="meta">
            <div class="username" @click="$router.push(`/users/${moment.id}`)" style="cursor: pointer;">{{ moment.username }}</div>
            <div class="time">{{ moment.publishTime }}</div>
          </div>
          <el-tag :type="visibilityTagType(moment.visibility)" size="small">
            {{ moment.visibilityDesc }}
          </el-tag>
        </div>
        <div class="content">
          {{ moment.content }}
        </div>
        <!-- 动态图片 -->
        <div v-if="moment.images" class="moment-images">
          <img
            v-for="(image, index) in moment.images.split(',')"
            :key="index"
            :src="image"
            class="moment-image"
            @click="previewImage(image)"
            alt="动态图片"
          />
        </div>
        <div class="footer">
          <el-space>
            <el-button 
              :type="moment.isLiked ? 'primary' : 'default'"
              text
              @click="toggleLike"
            >
              <el-icon><StarFilled v-if="moment.isLiked" /><Star v-else /></el-icon>
              点赞 {{ moment.likeCount || 0 }}
            </el-button>
            <el-button 
              :type="moment.isCollected ? 'warning' : 'default'"
              text
              @click="toggleCollect"
            >
              <el-icon>
                <CollectionTag v-if="moment.isCollected" />
                <Collection v-else />
              </el-icon>
              收藏 {{ moment.collectCount || 0 }}
            </el-button>
            <el-button 
              text
              @click="scrollToCommentInput"
            >
              <el-icon><ChatDotRound /></el-icon>
              评论 {{ moment.commentCount || 0 }}
            </el-button>
            <el-button 
              text
              type="danger"
              @click="handleReport"
            >
              <el-icon><Warning /></el-icon>
              举报
            </el-button>
          </el-space>
        </div>
      </el-card>
      <el-card v-else class="moment-card">
        <el-skeleton :rows="5" animated />
      </el-card>

      <el-card style="margin-top: 16px" class="comment-card">
        <template #header>
          <div class="card-header">
            <span>发表评论</span>
            <el-tag v-if="replyTo" closable @close="cancelReply" size="small">
              回复 @{{ replyTo.username }}
            </el-tag>
          </div>
        </template>
        <el-input
          v-model="commentForm.commentContent"
          type="textarea"
          :rows="3"
          placeholder="说点什么吧..."
          maxlength="500"
          show-word-limit
        />
        
        <!-- 评论图片上传区域 -->
        <div v-show="showImageUpload || commentImageList.length > 0" class="comment-upload-wrapper" style="margin: 10px 0;">
          <el-upload
            ref="commentUploadRef"
            class="comment-image-uploader"
            :action="'/api/common/upload?type=comments'"
            :on-success="handleCommentImageSuccess"
            :on-error="handleCommentImageError"
            :on-change="handleCommentImageChange"
            :limit="3"
            :multiple="true"
            list-type="picture-card"
            :file-list="commentImageList"
            :on-remove="handleRemoveCommentImage"
            :auto-upload="true"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </div>
        
        <!-- Emoji选择器 -->
        <div class="emoji-section" style="margin: 10px 0;">
          <el-button
            type="default"
            text
            @click="showEmojiPicker = !showEmojiPicker"
            class="emoji-button"
          >
            <el-icon><Smile /></el-icon> 表情
          </el-button>
          <el-button
            type="default"
            text
            @click="showImageUpload = !showImageUpload"
            class="emoji-button"
            :class="{ 'is-active': showImageUpload }"
          >
            <el-icon><Picture /></el-icon> 图片
          </el-button>
          <div v-if="showEmojiPicker" class="emoji-picker">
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
        <div class="comment-footer">
          <div class="comment-options">
            <el-checkbox v-model="commentForm.syncToMoment">
              同步到动态
            </el-checkbox>
            <el-select 
              v-if="commentForm.syncToMoment" 
              v-model="commentForm.momentVisibility" 
              size="small"
              style="width: 140px; margin-left: 8px;"
            >
              <el-option :value="0" label="所有人可见" />
              <el-option :value="1" label="好友可见" />
              <el-option :value="2" label="仅自己可见" />
            </el-select>
          </div>
          <el-button 
            type="primary" 
            :loading="commenting" 
            @click="handleComment"
          >
            提交评论
          </el-button>
        </div>
      </el-card>
    </el-col>

    <el-col :span="8">
      <el-card class="comment-list-card">
        <template #header>
          <div class="card-header">
            <span>评论列表 ({{ commentTotal }})</span>
            <el-radio-group v-model="commentSort" size="small" @change="loadComments">
              <el-radio-button value="0">最新</el-radio-button>
              <el-radio-button value="1">最热</el-radio-button>
            </el-radio-group>
          </div>
        </template>
        
        <el-skeleton v-if="commentLoading" :rows="5" animated />
        
        <el-empty v-else-if="comments.length === 0" description="暂无评论" />
        
        <div v-else class="comment-list">
          <div class="comment-item" v-for="item in comments" :key="item.commentId">
            <div class="comment-header">
              <el-avatar :size="24" :src="item.userAvatar" @click="$router.push(`/users/${item.userId}`)" />
              <div class="comment-meta">
                <span class="username" @click="$router.push(`/users/${item.userId}`)" style="cursor: pointer;">{{ item.username }}</span>
                <span class="time">{{ item.commentTime }}</span>
              </div>
              <el-button 
                v-if="item.canDelete || moment.isOwn"
                type="danger" 
                text 
                size="small"
                @click="handleDeleteComment(item.commentId)"
              >
                删除
              </el-button>
            </div>
            <div class="comment-body">
              <div v-if="item.status === 0" style="color: #909399; font-style: italic;">该内容因违规无法展示</div>
              <span v-else>{{ item.commentContent }}</span>
              <!-- 评论图片 -->
              <div v-if="item.images && item.status !== 0" class="comment-images">
                <img
                  v-for="(image, index) in item.images.split(',')"
                  :key="index"
                  :src="getFullImageUrl(image)"
                  class="comment-image"
                  @click="previewImage(getFullImageUrl(image))"
                  @error="handleImageError"
                  alt="评论图片"
                />
              </div>
            </div>
            <div class="comment-actions">
              <el-button 
                :type="item.isLiked ? 'primary' : 'default'"
                text 
                size="small"
                @click="toggleCommentLike(item)"
              >
                <el-icon><StarFilled v-if="item.isLiked" /><Star v-else /></el-icon>
                {{ item.likeCount || 0 }}
              </el-button>
              <el-button 
                text 
                size="small"
                @click="handleReply(item)"
              >
                回复
              </el-button>
              <el-button 
                text 
                size="small"
                type="warning"
                v-if="userStore.userInfo?.id !== item.userId"
                @click="handleReportComment(item)"
              >
                举报
              </el-button>
            </div>

            <div v-if="item.replies && item.replies.length > 0" class="replies-list">
              <div v-for="reply in item.replies" :key="reply.commentId" class="reply-item">
                <div class="reply-body">
                  <span class="reply-user" @click="$router.push(`/users/${reply.userId}`)" style="cursor: pointer;">{{ reply.username }}</span>
                  <span v-if="reply.replyUsername" class="reply-target"> 回复 {{ reply.replyUsername }}</span>
                  <span class="reply-colon">: </span>
                  <span class="reply-content">{{ reply.commentContent }}</span>
                </div>
                <div class="reply-footer">
                  <span class="reply-time">{{ reply.commentTime }}</span>
                  <el-button type="text" size="small" @click="handleReply(reply)">回复</el-button>
                  <el-button v-if="reply.canDelete || moment.isOwn" type="text" size="small" style="color: #F56C6C;" @click="handleDeleteComment(reply.commentId)">删除</el-button>
                  <el-button 
                    v-if="userStore.userInfo?.id !== reply.userId" 
                    type="text" 
                    size="small" 
                    style="color: #E6A23C;" 
                    @click="handleReportComment(reply)"
                  >
                    举报
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="pagination" v-if="commentTotal > commentQuery.pageSize">
          <el-pagination
            v-model:current-page="commentQuery.pageNum"
            v-model:page-size="commentQuery.pageSize"
            :total="commentTotal"
            small
            layout="prev, pager, next"
            @current-change="loadComments"
          />
        </div>
      </el-card>
    </el-col>
  </el-row>
  
  <!-- 图片预览组件 -->
  <el-image-viewer
    v-if="previewVisible"
    :url-list="[previewImageUrl]"
    @close="previewVisible = false"
  />
</template>

<script setup>
import { onMounted, ref, reactive, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, ElImageViewer } from 'element-plus'  // 只导入一次
import { Star, StarFilled, Collection, CollectionTag, ChatDotRound, Warning, Picture, Plus, Close } from '@element-plus/icons-vue'  // 只导入一次
import { 
  getMomentDetail, 
  likeMoment, 
  unlikeMoment, 
  collectMoment, 
  uncollectMoment,
  deleteMoment 
} from '@/api/moment'
import { 
  getCommentList, 
  publishComment, 
  deleteComment,
  likeComment,
  unlikeComment 
} from '@/api/comment'
import { reportContent } from '@/api/user'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const moment = ref(null)
const comments = ref([])
const commentTotal = ref(0)
const commentLoading = ref(false)
const commenting = ref(false)
const commentSort = ref('0')
const replyTo = ref(null)

// 从路由参数获取动态ID
const momentId = route.params.id

// 初始化表单
const commentForm = reactive({
  targetId: momentId,
  targetType: 0, // 0-动态
  commentContent: '',
  syncToMoment: false,
  momentVisibility: 0,
  replyCommentId: 0
})

// Emoji相关
const showEmojiPicker = ref(false)
const showImageUpload = ref(false)
const commentImageList = ref([])
const commentUploadRef = ref(null)

// 常用emoji
const emojis = [
  '😀', '😃', '😄', '😁', '😆', '😅', '😂', '🤣',
  '😊', '😇', '🙂', '🙃', '😉', '😌', '😍', '🥰',
  '😘', '😗', '😙', '😚', '😋', '😛', '😝', '😜',
  '🤪', '🤨', '🧐', '🤓', '😎', '🤩', '🥳', '😏',
  '😒', '😞', '😔', '😟', '😕', '🙁', '☹️', '😣',
  '😖', '😫', '😩', '🥺', '😢', '😭', '😤', '😠',
  '😡', '🤬', '🤯', '😳', '🥵', '🥶', '😱', '😨',
  '😰', '😥', '😓', '🤗', '🤔', '🤭', '🤫', '🤥',
  '😶', '😐', '😑', '😬', '🙄', '😯', '😦', '😧',
  '😮', '😲', '🥱', '😴', '🤤', '😪', '😵', '🤐'
]

// 插入emoji
const insertEmoji = (emoji) => {
  commentForm.commentContent += emoji
}

// 评论图片上传状态变化
const handleCommentImageChange = (uploadFile, uploadFiles) => {
  commentImageList.value = uploadFiles
}

// 评论图片上传成功
const handleCommentImageSuccess = (response, uploadFile, uploadFiles) => {
  if (response.code === 1) {
    uploadFile.url = response.data
    commentImageList.value = uploadFiles
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.msg || '图片上传失败')
  }
}

// 评论图片上传失败
const handleCommentImageError = () => {
  ElMessage.error('图片上传失败')
}

// 删除评论图片
const handleRemoveCommentImage = (uploadFile, uploadFiles) => {
  commentImageList.value = uploadFiles
}

// 获取完整图片URL
const getFullImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  // 图片路径是相对于域名的，直接返回
  // 添加时间戳避免缓存
  const fullUrl = url + '?t=' + Date.now()
  console.log('getFullImageUrl:', url, '->', fullUrl)
  return fullUrl
}

// 图片预览
const previewImage = (imageUrl) => {
  previewVisible.value = true
  previewImageUrl.value = imageUrl
}

// 图片加载错误处理
const handleImageError = (e) => {
  console.error('图片加载失败:', e.target.src)
  // 可以设置一个默认图片
  // e.target.src = '/default-image.png'
}

// 图片预览相关
const previewVisible = ref(false)
const previewImageUrl = ref('')

// 初始化查询参数
const commentQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  targetId: momentId,
  targetType: 0,
  sortType: 0 // 0-最新，1-最热
})

// 监听排序变化
watch(commentSort, (val) => {
  commentQuery.sortType = parseInt(val)
  commentQuery.pageNum = 1
  loadComments()
})

// 可见性标签类型
const visibilityTagType = (visibility) => {
  const types = {
    0: 'success',
    1: 'warning',
    2: 'info'
  }
  return types[visibility] || 'info'
}

// 加载动态详情
const loadMoment = async () => {
  if (!momentId) {
    ElMessage.error('动态ID不存在')
    router.push('/moments')
    return
  }
  
  try {
    console.log('加载动态详情，ID:', momentId)
    const res = await getMomentDetail(momentId)
    console.log('动态详情返回:', res)
    
    // 后端返回 code=1 表示成功
    if (res.code === 1 && res.data) {
      moment.value = res.data
      console.log('动态详情加载成功:', moment.value)
    } else {
      ElMessage.error(res.msg || '加载动态失败')
      setTimeout(() => {
        router.push('/moments')
      }, 1500)
    }
  } catch (error) {
    console.error('加载动态详情失败:', error)
    ElMessage.error(error.message || '加载动态详情失败')
    router.push('/moments')
  }
}

// 加载评论列表
const loadComments = async () => {
  if (!momentId) return
  
  commentLoading.value = true
  try {
    console.log('加载评论列表，参数:', commentQuery)
    const res = await getCommentList(commentQuery)
    console.log('评论列表返回:', res)
    
    // 后端返回 code=1 表示成功
    if (res.code === 1) {
      const data = res.data || {}
      comments.value = data.list || []
      commentTotal.value = data.total || 0
      console.log('评论列表加载成功:', comments.value.length, '条评论')
      console.log('第一条评论数据:', comments.value[0])
      // 检查每条评论的 images 字段
      comments.value.forEach((comment, index) => {
        console.log(`评论 ${index} - ID: ${comment.commentId}, images: ${comment.images}`)
      })
    } else {
      ElMessage.error(res.msg || '加载评论失败')
    }
  } catch (error) {
    console.error('加载评论失败:', error)
    ElMessage.error(error.message || '加载评论失败')
  } finally {
    commentLoading.value = false
  }
}

// 切换点赞
const toggleLike = async () => {
  if (!moment.value) {
    ElMessage.error('动态数据不存在')
    return
  }
  
  try {
    // 确保 momentId 存在
    if (!momentId) {
      console.error('动态ID不存在')
      ElMessage.error('动态ID不存在')
      return
    }
    
    console.log('切换点赞，动态ID:', momentId, '当前状态:', moment.value.isLiked)
    
    let res
    if (moment.value.isLiked) {
      res = await unlikeMoment(momentId)
    } else {
      res = await likeMoment(momentId)
    }
    
    console.log('点赞操作返回:', res)
    
    // 后端返回 code=1 表示成功
    if (res.code === 1) {
      moment.value.isLiked = res.data.liked
      moment.value.likeCount = res.data.likeCount
      
      // 显示提示消息
      if (moment.value.isLiked) {
        ElMessage.success('点赞成功')
      } else {
        ElMessage.success('取消点赞成功')
      }
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    console.error('点赞操作失败:', error)
    ElMessage.error(error.message || '操作失败')
  }
}

// 切换收藏
const toggleCollect = async () => {
  if (!moment.value) {
    ElMessage.error('动态数据不存在')
    return
  }
  
  try {
    // 确保 momentId 存在
    if (!momentId) {
      console.error('动态ID不存在')
      ElMessage.error('动态ID不存在')
      return
    }
    
    console.log('切换收藏，动态ID:', momentId, '当前状态:', moment.value.isCollected)
    
    let res
    if (moment.value.isCollected) {
      res = await uncollectMoment(momentId)
    } else {
      res = await collectMoment(momentId)
    }
    
    console.log('收藏操作返回:', res)
    
    // 后端返回 code=1 表示成功
    if (res.code === 1) {
      moment.value.isCollected = !moment.value.isCollected
      if (moment.value.isCollected) {
        moment.value.collectCount = (moment.value.collectCount || 0) + 1
        ElMessage.success(res.msg || '收藏成功')
      } else {
        moment.value.collectCount = Math.max(0, (moment.value.collectCount || 1) - 1)
        ElMessage.success(res.msg || '取消收藏成功')
      }
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
    ElMessage.error(error.message || '操作失败')
  }
}

// 删除动态
const handleDeleteMoment = async () => {
  try {
    await ElMessageBox.confirm('确定删除这条动态吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    console.log('删除动态，ID:', momentId)
    const res = await deleteMoment(momentId)
    console.log('删除动态返回:', res)
    
    if (res.code === 1) {
      ElMessage.success(res.msg || '删除成功')
      router.push('/moments')
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除动态失败:', error)
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const handleReport = () => {
  ElMessageBox.prompt('请输入举报理由', '举报', {
    confirmButtonText: '提交',
    cancelButtonText: '取消',
    inputPattern: /\S{5,}/,
    inputErrorMessage: '举报理由至少需要5个字符'
  }).then(async ({ value }) => {
    try {
      await reportContent({
        targetId: momentId,
        targetType: 1, // 1=动态
        reportContent: value
      })
      ElMessage.success('举报已提交，我们会尽快处理')
    } catch (e) {
      console.error(e)
    }
  }).catch(() => {})
}

const handleReportComment = (comment) => {
  ElMessageBox.prompt('请输入举报理由', '举报评论', {
    confirmButtonText: '提交',
    cancelButtonText: '取消',
    inputPattern: /\S{5,}/,
    inputErrorMessage: '举报理由至少需要5个字符'
  }).then(async ({ value }) => {
    try {
      await reportContent({
        targetId: comment.commentId,
        targetType: 2, // 2=评论
        reportContent: value
      })
      ElMessage.success('举报已提交，我们会尽快处理')
    } catch (e) {
      console.error(e)
    }
  }).catch(() => {})
}

// 提交评论
const handleComment = async () => {
  if (!commentForm.commentContent.trim() && commentImageList.value.length === 0) {
    ElMessage.warning('请输入评论内容或上传图片')
    return
  }
  
  commenting.value = true
  try {
    // 收集图片URL
    console.log('评论图片列表:', commentImageList.value)
    const imageUrls = commentImageList.value.map(file => {
      console.log('处理文件:', file)
      const url = file.url || (file.response && file.response.data)
      console.log('文件URL:', url)
      return url
    }).filter(Boolean)
    console.log('收集到的图片URL:', imageUrls)
    
    const commentData = {
      targetId: commentForm.targetId,
      targetType: commentForm.targetType,
      commentContent: commentForm.commentContent,
      replyCommentId: commentForm.replyCommentId || 0,
      images: imageUrls.join(',')
    }
    
    // 只有在同步到动态时才添加这两个字段
    if (commentForm.syncToMoment) {
      commentData.syncToMoment = true
      commentData.momentVisibility = commentForm.momentVisibility
    }
    
    console.log('发布评论，数据:', commentData)
    const res = await publishComment(commentData)
    console.log('发布评论返回:', res)
    
    // 后端返回 code=1 表示成功
    if (res.code === 1) {
      ElMessage.success(res.msg || '评论成功')
      commentForm.commentContent = ''
      commentForm.syncToMoment = false
      commentForm.replyCommentId = 0
      replyTo.value = null
      commentImageList.value = []
      showImageUpload.value = false
      // 清空上传组件
      if (commentUploadRef.value) {
        commentUploadRef.value.clearFiles()
      }
      commentQuery.pageNum = 1
      await loadComments()
      // 刷新动态详情（评论数可能变化）
      await loadMoment()
    } else {
      ElMessage.error(res.msg || '评论失败')
    }
  } catch (error) {
    console.error('发布评论失败:', error)
    ElMessage.error(error.message || '评论失败')
  } finally {
    commenting.value = false
  }
}

// 切换评论点赞
const toggleCommentLike = async (item) => {
  try {
    console.log('切换评论点赞，当前状态:', item.isLiked, '评论ID:', item.commentId)
    let res
    if (item.isLiked) {
      res = await unlikeComment(item.commentId)
    } else {
      res = await likeComment(item.commentId)
    }
    
    console.log('评论点赞返回:', res)
    
    // 后端返回 code=1 表示成功
    if (res.code === 1) {
      item.isLiked = !item.isLiked
      if (item.isLiked) {
        item.likeCount = (item.likeCount || 0) + 1
      } else {
        item.likeCount = Math.max(0, (item.likeCount || 1) - 1)
      }
      console.log('评论点赞状态更新:', item.isLiked, item.likeCount)
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    console.error('评论点赞失败:', error)
    ElMessage.error(error.message || '操作失败')
  }
}

// 删除评论
const handleDeleteComment = async (commentId) => {
  try {
    await ElMessageBox.confirm('确定删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    console.log('删除评论，ID:', commentId)
    const res = await deleteComment(commentId)
    console.log('删除评论返回:', res)
    
    if (res.code === 1) {
      ElMessage.success(res.msg || '删除成功')
      await loadComments()
      await loadMoment() // 刷新评论数
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除评论失败:', error)
      ElMessage.error(error.message || '删除失败')
    }
  }
}

// 回复评论
const handleReply = (comment) => {
  replyTo.value = comment
  commentForm.replyCommentId = comment.commentId
  scrollToCommentInput()
}

// 取消回复
const cancelReply = () => {
  replyTo.value = null
  commentForm.replyCommentId = 0
}

// 滚动到评论输入框
const scrollToCommentInput = () => {
  const el = document.querySelector('.comment-card .el-textarea__inner')
  if (el) {
    el.scrollIntoView({ behavior: 'smooth', block: 'center' })
    el.focus()
  }
}

// 页面加载
onMounted(async () => {
  console.log('MomentDetail 页面加载')
  console.log('当前路由参数:', route.params)
  console.log('动态ID:', momentId)
  
  // 检查 momentId 是否有效
  if (!momentId || momentId === 'undefined') {
    console.error('动态ID无效:', momentId)
    ElMessage.error('动态ID不存在')
    router.push('/moments')
    return
  }
  
  // 先加载动态详情
  await loadMoment()
  // 如果动态详情加载成功，再加载评论列表
  if (moment.value) {
    await loadComments()
  }
})
</script>

<style scoped>
.moment-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.meta {
  flex: 1;
}

.username {
  font-weight: 500;
  font-size: 14px;
}

.time {
  font-size: 12px;
  color: #909399;
}

.content {
  margin: 16px 0;
  white-space: pre-wrap;
  line-height: 1.6;
  font-size: 15px;
}

.moment-images {
  margin: 12px 0;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.moment-image {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
  cursor: zoom-in;
  transition: transform 0.2s;
}

.moment-image:hover {
  transform: scale(1.02);
}

.footer {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.comment-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.comment-options {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* Emoji选择器样式 */
.emoji-section {
  margin: 12px 0;
  position: relative;
}

.emoji-picker {
  position: absolute;
  z-index: 1000;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-top: 8px;
  max-width: 320px;
  max-height: 200px;
  overflow-y: auto;
}

.emoji-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid #ebeef5;
  font-size: 14px;
  color: #606266;
}

.emoji-close {
  cursor: pointer;
  font-size: 16px;
  transition: color 0.3s;
}

.emoji-close:hover {
  color: var(--el-color-primary);
}

.emoji-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 8px;
}

.emoji-item {
  font-size: 20px;
  cursor: pointer;
  text-align: center;
  padding: 4px;
  border-radius: 4px;
  transition: all 0.2s;
}

.emoji-item:hover {
  background-color: #f0f0f0;
  transform: scale(1.1);
}

/* 表情按钮样式 */
.emoji-button {
  margin-right: 12px;
}

.emoji-button.is-active {
  color: var(--el-color-primary);
}

/* 评论图片上传器样式 */
.comment-upload-wrapper {
  margin: 10px 0;
}

.comment-image-uploader :deep(.el-upload--picture-card) {
  width: 80px;
  height: 80px;
  line-height: 80px;
}

.comment-image-uploader :deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 80px;
  height: 80px;
}

/* 评论图片样式 */
.comment-images {
  margin-top: 8px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.comment-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.comment-image:hover {
  transform: scale(1.05);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.comment-list {
  max-height: 500px;
  overflow-y: auto;
}

.comment-item {
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.comment-meta {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.comment-meta .username {
  font-weight: 500;
}

.comment-meta .time {
  color: #909399;
}

.comment-body {
  margin-left: 32px;
  margin-bottom: 8px;
  font-size: 14px;
  word-break: break-word;
}

.comment-actions {
  margin-left: 32px;
  display: flex;
  gap: 8px;
}

.pagination {
  margin-top: 16px;
  text-align: center;
}

.replies-list {
  margin-left: 32px;
  background-color: #f8f9fa;
  padding: 8px 12px;
  border-radius: 4px;
  margin-top: 8px;
}

.reply-item {
  padding: 4px 0;
  font-size: 13px;
  border-bottom: 1px dashed #eee;
}

.reply-item:last-child {
  border-bottom: none;
}

.reply-body {
  line-height: 1.5;
}

.reply-user {
  color: #409EFF;
  font-weight: 500;
  cursor: pointer;
}

.reply-target {
  color: #909399;
  margin: 0 4px;
}

.reply-content {
  color: #606266;
}

.reply-footer {
  margin-top: 4px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #909399;
}
</style>
