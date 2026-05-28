<!-- src/views/MomentList.vue -->
<template>
  <div class="moment-page">
    <el-card class="publish-card">
      <template #header>发布动态</template>
      <div class="publish-area">
        <el-input
          v-model="publishForm.content"
          type="textarea"
          :rows="3"
          placeholder="分享此刻的想法..."
          class="publish-input"
          resize="none"
        />
        
        <!-- 图片上传区域 (点击图标后显示) -->
        <div v-show="showImageUpload || imageFileList.length > 0" class="upload-wrapper">
          <el-upload
            class="image-uploader"
            :action="'/api/common/upload?type=moments'"
            :on-success="handleImageUploadSuccess"
            :on-error="handleImageUploadError"
            :limit="9"
            :multiple="true"
            list-type="picture-card"
            :file-list="imageFileList"
            :on-remove="handleRemoveImage"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </div>

        <!-- Emoji选择面板 (点击图标后显示) -->
        <div v-show="showEmojiPicker" class="emoji-wrapper">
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

        <!-- 底部工具栏 -->
        <div class="publish-toolbar">
          <div class="left-tools">
            <el-select v-model="publishForm.visibility" size="small" style="width: 120px; margin-right: 12px;">
              <el-option :value="0" label="所有人可见" />
              <el-option :value="1" label="好友可见" />
              <el-option :value="2" label="仅自己可见" />
            </el-select>
            
            <el-tooltip content="插入图片" placement="bottom">
              <el-button 
                type="info" 
                text 
                circle 
                @click="toggleImageUpload"
                :class="{ 'is-active': showImageUpload }"
              >
                <el-icon :size="18"><Picture /></el-icon>
              </el-button>
            </el-tooltip>
            
            <el-tooltip content="插入表情" placement="bottom">
              <el-button 
                type="info" 
                text 
                circle 
                @click="toggleEmojiPicker"
                :class="{ 'is-active': showEmojiPicker }"
              >
                <el-icon :size="18"><EmojiIcon /></el-icon>
              </el-button>
            </el-tooltip>
          </div>
          
          <el-button
            type="primary"
            :loading="publishing"
            @click="handlePublish"
            size="small"
            class="publish-btn"
          >
            发布
          </el-button>
        </div>
      </div>
    </el-card>

    <el-card style="margin-top: 16px">
      <template #header>动态广场</template>

      <div class="filter-bar">
        <el-radio-group v-model="listType" @change="loadData">
          <el-radio-button label="all">动态广场</el-radio-button>
          <el-radio-button label="friend">好友动态</el-radio-button>
          <el-radio-button label="me">仅自己可见</el-radio-button>
        </el-radio-group>
        <el-radio-group v-model="sortType" @change="loadData">
          <el-radio-button label="new">最新</el-radio-button>
          <el-radio-button label="hot">最热</el-radio-button>
        </el-radio-group>
      </div>

      <el-divider />

      <el-skeleton
        v-if="loading"
        :rows="4"
        animated
      />

      <el-empty v-else-if="moments.length === 0" description="暂无动态" />

      <el-timeline v-else>
        <el-timeline-item
          v-for="item in moments"
          :key="item.momentId"
          :timestamp="item.publishTime"
        >
          <div class="moment-item">
            <div class="moment-header">
              <el-avatar :size="32" :src="item.userAvatar" @click="goProfile(item.userId || item.id)" />
              <div class="meta">
                <div class="username" @click="goProfile(item.userId || item.id)" style="cursor: pointer;">{{ item.username }}</div>
                <div class="visibility">{{ item.visibilityDesc }}</div>
              </div>
              <el-button
                text
                type="primary"
                size="small"
                @click="goToDetail(item.momentId)"
                style="z-index: 10;"
              >
                查看详情
              </el-button>
            </div>
            <div class="content" @click="goToDetail(item.momentId)" style="cursor: pointer;">{{ item.content }}</div>
            <!-- 动态图片 -->
            <div v-if="item.images" class="moment-images">
              <img
                v-for="(image, index) in item.images.split(',')"
                :key="index"
                :src="image"
                class="moment-image"
                @click="previewImage(image)"
                alt="动态图片"
              />
            </div>
            <!-- 动态广场不展示互动数据 -->
            <!-- <div class="actions">
              <el-button
                text
                size="small"
                @click="toggleLike(item)"
              >
                <el-icon><StarFilled v-if="item.isLiked" /><Star v-else /></el-icon>
                {{ item.likeCount }}
              </el-button>
              <el-button
                text
                size="small"
                @click="toggleCollect(item)"
              >
                <el-icon>
                  <CollectionTag v-if="item.isCollected" />
                  <Collection v-else />
                </el-icon>
                {{ item.collectCount }}
              </el-button>
              <el-button
                text
                size="small"
                @click="goToDetail(item.momentId)"
              >
                <el-icon><ChatDotRound /></el-icon>
                {{ item.commentCount || 0 }}
              </el-button>
            </div> -->
          </div>
        </el-timeline-item>
      </el-timeline>

      <div class="pagination">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadData"
          @size-change="loadData"
        />
      </div>
    </el-card>
  </div>
  
  <!-- 图片预览组件 -->
  <el-image-viewer
    v-if="previewVisible"
    :url-list="[previewImageUrl]"
    @close="previewVisible = false"
  />
</template>

<script setup>
import { onMounted, onActivated, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElImageViewer } from 'element-plus'  // 只导入一次
import { Star, StarFilled, Collection, CollectionTag, ChatDotRound, Plus, Picture, Sugar as EmojiIcon, Close } from '@element-plus/icons-vue'  // 只导入一次
import {
  getMomentList,
  getFriendMomentList,
  getPrivateMomentList,
  likeMoment,
  unlikeMoment,
  collectMoment,
  uncollectMoment,
  publishMoment
} from '@/api/moment'

const router = useRouter()
const listType = ref('all')
const sortType = ref('new')
const loading = ref(false)
const moments = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10
})

const publishing = ref(false)
const publishForm = reactive({
  content: '',
  images: '',
  visibility: 0
})

// 图片上传相关
const imageFileList = ref([])
const showEmojiPicker = ref(false)
const showImageUpload = ref(false)

const toggleImageUpload = () => {
  showImageUpload.value = !showImageUpload.value
  // 如果打开图片上传，关闭表情面板
  if (showImageUpload.value) {
    showEmojiPicker.value = false
  }
}

const toggleEmojiPicker = () => {
  showEmojiPicker.value = !showEmojiPicker.value
  // 互斥逻辑：如果打开表情，不需要关闭图片上传，因为图片已经上传了可能需要预览
  // 但为了界面整洁，可以考虑互斥
}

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

// 处理图片上传成功
const handleImageUploadSuccess = (response, file, fileList) => {
  if (response.code === 1 && response.data) {
    const imageUrl = response.data
    // 收集所有图片URL
    const imageUrls = fileList.map(item => item.response?.data || '').filter(Boolean)
    publishForm.images = imageUrls.join(',')
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error('图片上传失败')
  }
}

// 处理图片上传失败
const handleImageUploadError = (error) => {
  ElMessage.error('图片上传失败')
  console.error('上传错误:', error)
}

// 处理图片移除
const handleRemoveImage = (file, fileList) => {
  // 更新图片列表
  const imageUrls = fileList.map(item => item.response?.data || item.url).filter(Boolean)
  publishForm.images = imageUrls.join(',')
}

// 插入emoji
const insertEmoji = (emoji) => {
  publishForm.content += emoji
}

// 清空发布表单
const clearPublishForm = () => {
  publishForm.content = ''
  publishForm.images = ''
  publishForm.visibility = 0
  imageFileList.value = []
  showEmojiPicker.value = false
  showImageUpload.value = false
}

// 图片预览
const previewImage = (imageUrl) => {
  previewVisible.value = true
  previewImageUrl.value = imageUrl
}

// 图片预览相关
const previewVisible = ref(false)
const previewImageUrl = ref('')

const loadData = async () => {
  loading.value = true
  try {
    let res
    if (listType.value === 'friend') {
      res = await getFriendMomentList(query)
    } else if (listType.value === 'me') {
      res = await getPrivateMomentList(query)
    } else {
      // 动态广场：仅返回所有人可见
      const params = { ...query, visibility: 0 }
      res = await getMomentList(params)
    }
    
    // 后端返回 code=1 表示成功
    if (res.code === 1) {
      const data = res.data || {}
      let list = data.list || data.records || []
      
      // 根据排序类型进行排序
      if (sortType.value === 'hot') {
        // 最热：按点赞数从高到低排序
        list.sort((a, b) => (b.likeCount || 0) - (a.likeCount || 0))
      } else {
        // 最新：按发布时间排序（默认最新）
        list.sort((a, b) => new Date(b.publishTime) - new Date(a.publishTime))
      }
      
      moments.value = list
      total.value = data.total || 0
    } else {
      ElMessage.error(res.msg || '加载动态失败')
    }
  } catch (e) {
    ElMessage.error(e.message || '加载动态失败')
  } finally {
    loading.value = false
  }
}

// 跳转到详情页
const goToDetail = (id) => {
  if (!id) return
  console.log('跳转到动态详情，ID:', id)
  router.push(`/moments/${id}`)
}
const goProfile = (uid) => {
  if (!uid) return
  router.push(`/users/${uid}`)
}

// 切换点赞
const toggleLike = async (item) => {
  try {
    // 检查 item 和 item.momentId 是否存在
    if (!item || !item.momentId) {
      console.error('动态数据不存在或ID缺失:', item)
      ElMessage.error('动态数据错误')
      return
    }
    
    console.log('切换点赞，动态ID:', item.momentId, '当前状态:', item.isLiked)
    
    let res
    if (item.isLiked) {
      res = await unlikeMoment(item.momentId)
    } else {
      res = await likeMoment(item.momentId)
    }
    
    console.log('点赞操作返回:', res)
    
    // 后端返回 code=1 表示成功
    if (res.code === 1) {
      item.isLiked = res.data.liked
      item.likeCount = res.data.likeCount
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (e) {
    console.error('点赞操作错误:', e)
    ElMessage.error(e.message || '操作失败')
  }
}

// 切换收藏
const toggleCollect = async (item) => {
  try {
    // 检查 item 和 item.momentId 是否存在
    if (!item || !item.momentId) {
      console.error('动态数据不存在或ID缺失:', item)
      ElMessage.error('动态数据错误')
      return
    }
    
    console.log('切换收藏，动态ID:', item.momentId, '当前状态:', item.isCollected)
    
    let res
    if (item.isCollected) {
      res = await uncollectMoment(item.momentId)
    } else {
      res = await collectMoment(item.momentId)
    }
    
    console.log('收藏操作返回:', res)
    
    // 后端返回 code=1 表示成功
    if (res.code === 1) {
      item.isCollected = !item.isCollected
      if (item.isCollected) {
        item.collectCount = (item.collectCount || 0) + 1
        ElMessage.success(res.msg || '收藏成功')
      } else {
        item.collectCount = Math.max(0, (item.collectCount || 1) - 1)
        ElMessage.success(res.msg || '取消收藏成功')
      }
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (e) {
    console.error('收藏操作错误:', e)
    ElMessage.error(e.message || '操作失败')
  }
}

const handlePublish = async () => {
  if (!publishForm.content.trim() && !publishForm.images) {
    ElMessage.warning('请输入动态内容或上传图片')
    return
  }
  publishing.value = true
  try {
    const res = await publishMoment({ ...publishForm })
    
    if (res.code === 1) {
      if (res.data?.auditStatus === 0) {
        ElMessage.warning(res.msg || '发布成功，因包含敏感词需审核')
      } else {
        ElMessage.success(res.msg || '发布成功')
      }
      clearPublishForm()
      await loadData()
    } else {
      ElMessage.error(res.msg || '发布失败')
    }
  } catch (e) {
    ElMessage.error(e.message || '发布失败')
  } finally {
    publishing.value = false
  }
}

onMounted(loadData)
onActivated(loadData)
</script>

<style scoped>
.moment-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.publish-card {
  margin-bottom: 20px;
}

.publish-area {
  position: relative;
}

.publish-input :deep(.el-textarea__inner) {
  border: none;
  background: #f5f7fa;
  border-radius: 8px;
  padding: 12px;
  box-shadow: inset 0 1px 2px rgba(0,0,0,0.05);
}

.publish-input :deep(.el-textarea__inner):focus {
  background: #fff;
  box-shadow: inset 0 1px 2px rgba(0,0,0,0.05), 0 0 0 1px var(--el-color-primary-light-5);
}

.upload-wrapper {
  margin-top: 12px;
  padding: 10px;
  background: #f9f9f9;
  border-radius: 8px;
  border: 1px dashed #dcdfe6;
}

.emoji-wrapper {
  margin-top: 12px;
  padding: 12px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
  position: absolute;
  z-index: 10;
  width: 300px;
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
  max-height: 200px;
  overflow-y: auto;
}

.emoji-item {
  cursor: pointer;
  font-size: 20px;
  text-align: center;
  padding: 4px;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.emoji-item:hover {
  background-color: #f0f2f5;
}

.publish-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.left-tools {
  display: flex;
  align-items: center;
  gap: 8px;
}

.left-tools .el-button {
  padding: 8px;
  color: #606266;
  transition: all 0.3s;
}

.left-tools .el-button:hover {
  color: var(--el-color-primary);
  background-color: var(--el-color-primary-light-9);
}

.left-tools .el-button.is-active {
  color: var(--el-color-primary);
  background-color: var(--el-color-primary-light-9);
}

.publish-btn {
  padding: 8px 24px;
  border-radius: 20px;
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.moment-item {
  padding-bottom: 20px;
}

.moment-header {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.meta {
  margin-left: 12px;
  flex: 1;
}

.username {
  font-weight: bold;
  font-size: 14px;
  color: #333;
}

.visibility {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.content {
  font-size: 15px;
  line-height: 1.6;
  color: #333;
  margin-bottom: 12px;
  white-space: pre-wrap;
}

.moment-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.moment-image {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 4px;
  cursor: zoom-in;
}

.actions {
  display: flex;
  gap: 16px;
  margin-top: 12px;
  border-top: 1px solid #f0f0f0;
  padding-top: 12px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
