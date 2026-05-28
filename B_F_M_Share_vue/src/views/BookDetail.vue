<!-- src/views/BookDetail.vue -->
<template>
  <div class="detail-container">
    <el-row :gutter="24">
      <!-- 左侧主要内容 -->
      <el-col :span="16">
        <!-- 图书信息卡片 -->
        <el-card class="info-card" shadow="hover">
          <div class="book-info">
            <div class="cover-wrapper" v-if="detail?.coverUrl">
              <el-image :src="detail.coverUrl" fit="cover" class="book-cover">
                <template #error>
                  <div class="image-slot">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
            <div class="info-content">
              <h1 class="title">{{ detail?.bookName }}</h1>
              <div class="meta-list">
                <div class="meta-item"><span class="label">作者：</span>{{ detail?.author }}</div>
                <div class="meta-item"><span class="label">出版时间：</span>{{ detail?.publishDate }}</div>
                <div class="meta-item"><span class="label">出版社：</span>{{ detail?.publisher }}</div>
                <div class="meta-item"><span class="label">ISBN：</span>{{ detail?.isbn }}</div>
              </div>
              <div class="intro-section">
                <h3>简介</h3>
                <p class="intro-text">{{ detail?.intro || '暂无简介' }}</p>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 操作卡片 -->
        <el-card class="action-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>评价与状态</span>
            </div>
          </template>
          <el-form :model="actionForm" label-width="80px" class="action-form">
            <el-form-item label="状态">
              <el-radio-group v-model="actionForm.status">
                <el-radio-button :label="1">想读</el-radio-button>
                <el-radio-button :label="2">在读</el-radio-button>
                <el-radio-button :label="3">读过</el-radio-button>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="评分">
              <el-rate 
                :model-value="(actionForm.rating || 0) / 2"
                allow-half
                @change="(val) => actionForm.rating = Math.round(val * 2 * 10) / 10"
              />
            </el-form-item>

            <el-form-item label="评论">
              <el-input 
                v-model="actionForm.content" 
                type="textarea" 
                :rows="4"
                placeholder="写下你的读书心得..."
                maxlength="500"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="同步动态">
              <div class="sync-options">
                <el-switch v-model="actionForm.syncToMoment" active-text="同步到动态广场" />
                <el-select 
                  v-if="actionForm.syncToMoment" 
                  v-model="actionForm.momentVisibility" 
                  class="visibility-select"
                  size="small"
                >
                  <el-option :value="0" label="所有人可见" />
                  <el-option :value="1" label="好友可见" />
                  <el-option :value="2" label="仅自己可见" />
                </el-select>
              </div>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" :loading="saving" @click="handleAction" class="submit-btn">
                提交评价
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 右侧侧边栏 -->
      <el-col :span="8">
        <!-- 统计信息 -->
        <el-card class="stat-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>书籍统计</span>
            </div>
          </template>
          <div v-if="statistics" class="stat-content">
            <div class="rating-overview">
              <div class="score">
                <span class="num">{{ statistics.avgScore }}</span>
                <span class="total">/ 10</span>
              </div>
              <el-rate
                :model-value="(statistics.avgScore || 0) / 2"
                disabled
                text-color="#ff9900"
                allow-half
              />
              <div class="rating-count">{{ statistics.ratingCount }} 人参与评分</div>
            </div>
            <el-divider />
            <div class="status-stats">
              <div class="stat-item">
                <div class="label">想读</div>
                <div class="value">{{ statistics.wantCount }}</div>
              </div>
              <div class="stat-item">
                <div class="label">在读</div>
                <div class="value">{{ statistics.readingCount }}</div>
              </div>
              <div class="stat-item">
                <div class="label">读过</div>
                <div class="value">{{ statistics.readCount }}</div>
              </div>
            </div>
          </div>
          <el-skeleton v-else :rows="4" animated />
        </el-card>

        <!-- 评论列表 -->
        <el-card class="comments-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>最新评论</span>
            </div>
          </template>
          <el-empty v-if="comments.length === 0" description="暂无评论，快来抢沙发！" />
          <div v-else class="comment-list">
            <div v-for="c in comments" :key="c.commentId" class="comment-item">
              <div class="comment-header">
                <div class="user-info" @click="$router.push(`/users/${c.userId}`)" style="cursor: pointer;">
                  <el-avatar :size="24" :src="c.userAvatar">{{ c.username?.[0] }}</el-avatar>
                  <span class="username">{{ c.username }}</span>
                </div>
                <span class="time">{{ c.commentTime }}</span>
              </div>
              <div class="comment-body">
                <el-rate v-if="c.rating" :model-value="(c.rating || 0) / 2" disabled size="small" allow-half />
                <p class="content">{{ c.commentContent }}</p>
              </div>
              <div class="comment-footer">
                <el-button
                  v-if="userStore.userInfo?.id !== c.userId"
                  link
                  type="danger"
                  size="small"
                  class="report-btn"
                  @click="handleReportComment(c)"
                >
                  <el-icon><Warning /></el-icon> 举报
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Picture, Warning } from '@element-plus/icons-vue'
import { getBookDetail, getBookStatistics, bookAction, getBookComments } from '@/api/book'
import { reportContent } from '@/api/user'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()
const bookId = ref(null)
const detail = ref(null)
const statistics = ref(null)
const comments = ref([])
const saving = ref(false)

const actionForm = reactive({
  bookId: null,
  status: 3,
  rating: 5,
  content: '',
  syncToMoment: false,
  momentVisibility: 0
})

const loadDetail = async () => {
  const id = route.params.id
  bookId.value = id
  actionForm.bookId = Number(id)

  try {
    const [detailRes, statRes] = await Promise.all([
      getBookDetail(id),
      getBookStatistics(id)
    ])
    detail.value = detailRes.data || null
    statistics.value = statRes.data || null
  } catch (e) {
    ElMessage.error(e.message || '加载图书详情失败')
  }
}

const loadComments = async () => {
  const id = route.params.id
  try {
    const res = await getBookComments(id, { pageNum: 1, pageSize: 50, sortType: 0 })
    const data = res.data || {}
    comments.value = data.list || data.records || []
  } catch (e) {
    console.error('加载评论失败', e)
  }
}

const handleAction = async () => {
  saving.value = true
  try {
    const res = await bookAction({ ...actionForm })

    if (res.data?.comment?.auditStatus === 0) {
      ElMessage.warning('您的评论包含敏感内容，需管理员审核后发布，请耐心等待~')
    } else {
      ElMessage.success('评价发布成功')
    }

    // 刷新详情、统计和评论
    await Promise.all([
      loadDetail(), // 刷新统计数据
      loadComments()
    ])
    // 清空评论输入
    actionForm.content = ''
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    saving.value = false
  }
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
        targetType: 2,
        reportContent: value
      })
      ElMessage.success('举报已提交，我们会尽快处理')
    } catch (e) {
      ElMessage.error(e.message || '举报失败')
    }
  }).catch(() => {})
}

onMounted(async () => {
  await loadDetail()
  await loadComments()
})
</script>

<style scoped>
.detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 0;
}

.info-card {
  margin-bottom: 24px;
}

.book-info {
  display: flex;
  gap: 24px;
}

.cover-wrapper {
  flex-shrink: 0;
  width: 180px;
  height: 260px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.book-cover {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f5f7fa;
  color: #909399;
}

.info-content {
  flex: 1;
}

.title {
  margin: 0 0 16px;
  font-size: 24px;
  color: #303133;
}

.meta-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 20px;
}

.meta-item {
  font-size: 14px;
  color: #606266;
}

.meta-item .label {
  color: #909399;
  margin-right: 8px;
}

.intro-section h3 {
  font-size: 16px;
  margin: 0 0 8px;
  color: #303133;
}

.intro-text {
  font-size: 14px;
  line-height: 1.6;
  color: #606266;
  margin: 0;
  text-align: justify;
}

.action-card .card-header {
  font-weight: bold;
}

.sync-options {
  display: flex;
  align-items: center;
  gap: 16px;
}

.visibility-select {
  width: 140px;
}

.submit-btn {
  width: 120px;
}

.stat-card {
  margin-bottom: 24px;
}

.rating-overview {
  text-align: center;
  padding: 16px 0;
}

.score .num {
  font-size: 48px;
  font-weight: bold;
  color: #303133;
}

.score .total {
  font-size: 14px;
  color: #909399;
  margin-left: 4px;
}

.rating-count {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.status-stats {
  display: flex;
  justify-content: space-around;
  text-align: center;
}

.stat-item .label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.stat-item .value {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.comments-card .comment-list {
  max-height: 500px;
  overflow-y: auto;
}

.comment-item {
  padding: 16px 0;
  border-bottom: 1px solid #ebeef5;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-info .username {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.comment-header .time {
  font-size: 12px;
  color: #909399;
}

.comment-body .content {
  margin: 8px 0;
  font-size: 14px;
  line-height: 1.5;
  color: #606266;
}

.comment-footer {
  display: flex;
  justify-content: flex-end;
}

.report-btn {
  font-size: 12px;
  padding: 0;
}
</style>
