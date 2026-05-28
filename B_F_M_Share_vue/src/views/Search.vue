<!-- src/views/Search.vue -->
<template>
  <div class="search-page">
    <el-card class="search-card">
      <template #header>
        搜索
      </template>

      <!-- 搜索仪表盘（无关键字时显示） -->
      <div v-if="!keyword || !keyword.trim()">
        <el-row :gutter="16" class="dashboard-row">
          <el-col :span="12">
            <el-card shadow="hover" class="panel-card">
              <template #header>
                <div class="card-header">
                  <span class="panel-title">搜索历史</span>
                  <el-button link type="danger" size="small" @click="handleClearHistory">清空</el-button>
                </div>
              </template>
              <div v-if="history.length === 0" class="panel-empty">
                <el-empty description="暂无搜索历史" />
              </div>
              <div v-else class="chip-list">
                <el-tag
                  v-for="h in history"
                  :key="h"
                  class="chip tag"
                  closable
                  @close="handleDeleteHistory(h)"
                  @click="$router.push({ path: '/search', query: { keyword: h } })"
                >
                  {{ h }}
                </el-tag>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card shadow="hover" class="panel-card">
              <template #header>
                <div class="card-header">
                  <span class="panel-title">经常搜索</span>
                </div>
              </template>
              <div v-if="hotDetail.length === 0 && hotKeywords.length === 0" class="panel-empty">
                <el-empty description="暂无热门搜索" />
              </div>
              <el-table
                v-else-if="hotDetail.length > 0"
                :data="hotDetail"
                size="small"
                border
                class="hot-table"
                @row-click="(row) => $router.push({ path: '/search', query: { keyword: row.keyword } })"
              >
                <el-table-column prop="rank" label="#" width="60" />
                <el-table-column prop="keyword" label="关键词" />
                <el-table-column prop="searchCount" label="搜索次数" width="120" />
              </el-table>
              <div v-else class="chip-list">
                <el-tag
                  v-for="w in hotKeywords"
                  :key="w"
                  class="chip tag tag-success"
                  type="success"
                  @click="$router.push({ path: '/search', query: { keyword: w } })"
                >
                  {{ w }}
                </el-tag>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 有关键字时显示搜索结果 -->
      <el-empty v-else-if="loading" description="搜索中..." />

      <el-tabs v-else v-model="activeTab">
        <el-tab-pane label="动态" name="moments">
          <el-empty v-if="moments.length === 0" description="暂无相关动态" />
          <el-timeline v-else>
            <el-timeline-item
              v-for="item in moments"
              :key="item.id"
              :timestamp="item.publishTime"
            >
              <div class="moment-item" @click="$router.push(`/moments/${item.id}`)">
                <strong>{{ item.username }}</strong>：{{ item.content }}
              </div>
            </el-timeline-item>
          </el-timeline>
        </el-tab-pane>

        <el-tab-pane label="用户" name="users">
          <el-empty v-if="users.length === 0" description="暂无相关用户" />
          <div v-else class="user-list">
            <el-card
              v-for="u in users"
              :key="u.id"
              class="user-card"
              shadow="hover"
            >
              <div class="user-info-wrapper">
                 <el-avatar :size="50" :src="u.avatar" @click="$router.push(`/users/${u.id}`)" />
                 <div class="user-details" @click="$router.push(`/users/${u.id}`)" style="cursor: pointer;">
                    <div class="user-header">
                        <span class="username">{{ u.username || u.nickname }}</span>
                        <span class="user-id">ID: {{ u.id }}</span>
                    </div>
                    <div class="bio">{{ u.bio || '暂无简介' }}</div>
                 </div>
                 <div class="user-actions">
                    <el-tag v-if="u.isFriend" type="success" size="small">已是好友</el-tag>
                    <el-tag v-else-if="u.hasPendingRequest" type="warning" size="small">待确认</el-tag>
                    <el-button
                      v-else
                      size="small"
                      type="primary"
                      @click="handleSendFriendRequest(u)"
                    >
                      发送好友请求
                    </el-button>
                    <el-button
                      size="small"
                      type="success"
                      plain
                      v-if="!u.following"
                      @click="handleFollow(u)"
                    >关注</el-button>
                    <el-button
                      size="small"
                      type="info"
                      plain
                      v-else
                      @click="handleUnfollow(u)"
                    >已关注</el-button>
                    <el-button
                      size="small"
                      type="danger"
                      plain
                      @click="handleReportUser(u)"
                    >
                      举报
                    </el-button>
                 </div>
              </div>
            </el-card>
          </div>
        </el-tab-pane>

        <el-tab-pane label="图书" name="books">
          <el-empty v-if="books.length === 0" description="暂无相关图书" />
          <el-table
            v-else
            :data="books"
            @row-click="(row) => $router.push(`/books/${row.id}`)"
          >
            <el-table-column prop="bookName" label="书名" />
            <el-table-column prop="author" label="作者" />
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="电影" name="movies">
          <el-empty v-if="movies.length === 0" description="暂无相关电影" />
          <el-table
            v-else
            :data="movies"
            @row-click="(row) => $router.push(`/movies/${row.id}`)"
          >
            <el-table-column prop="filmName" label="片名" />
            <el-table-column prop="director" label="导演" />
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="音乐" name="music">
          <el-empty v-if="music.length === 0" description="暂无相关音乐" />
          <el-table
            v-else
            :data="music"
            @row-click="(row) => $router.push(`/music/${row.id}`)"
          >
            <el-table-column prop="musicName" label="歌名" />
            <el-table-column prop="singer" label="歌手" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { unifiedSearch } from '@/api/search'
import { ElMessage, ElMessageBox } from 'element-plus'
import { sendFriendRequest } from '@/api/friend'
import { reportContent, followUser, unfollowUser, getFollowStatus } from '@/api/user'
import { getSearchHistory, clearSearchHistory, deleteSearchHistory, getHotKeywords, getHotKeywordDetail } from '@/api/search'

const route = useRoute()
const router = useRouter()
const keyword = ref(route.query.keyword || '')
const loading = ref(false)
const activeTab = ref('moments')

const moments = ref([])
const users = ref([])
const books = ref([])
const movies = ref([])
const music = ref([])
const history = ref([])
const hotKeywords = ref([])
const hotDetail = ref([])

// SearchResultVO: { moments, users, books, movies, musics }
const doSearch = async () => {
  if (!keyword.value.trim()) return
  loading.value = true
  try {
    const res = await unifiedSearch({ keyword: keyword.value.trim() })
    const data = res.data || {}
    moments.value = data.moments || []
    users.value = data.users || []
    books.value = data.books || []
    movies.value = data.movies || []
    music.value = data.musics || []
    // 查询关注状态
    for (const u of users.value) {
      try {
        const st = await getFollowStatus(u.id)
        u.following = !!st.data
      } catch (e) {
        u.following = false
      }
    }
  } catch (e) {
    ElMessage.error(e.message || '搜索失败')
  } finally {
    loading.value = false
  }
}

onMounted(doSearch)

// 加载仪表盘数据（无关键字时）
onMounted(async () => {
  if (!keyword.value || !keyword.value.trim()) {
    try {
      const [hRes, hdRes] = await Promise.all([
        getSearchHistory(),
        getHotKeywordDetail()
      ])
      history.value = hRes.data || []
      hotDetail.value = hdRes.data || []
      if (!hotDetail.value || hotDetail.value.length === 0) {
        const hkRes = await getHotKeywords()
        hotKeywords.value = hkRes.data || []
      }
    } catch (e) {
      // 静默失败
      console.warn('加载搜索仪表盘失败', e)
    }
  }
})

watch(
  () => route.query.keyword,
  (val) => {
    keyword.value = val || ''
    doSearch()
  }
)

// 发送好友请求
const handleSendFriendRequest = (user) => {
  ElMessageBox.prompt('请输入申请留言', '发送好友请求', {
    confirmButtonText: '发送',
    cancelButtonText: '取消',
    inputPlaceholder: '我是...',
    inputPattern: /^.{0,50}$/,
    inputErrorMessage: '留言不能超过50个字符'
  }).then(async ({ value }) => {
    try {
      const res = await sendFriendRequest({
        toUserId: user.id,
        message: value || ''
      })
      if (res.code === 1) {
        ElMessage.success(res.msg || '已发送好友请求')
        user.hasPendingRequest = true
      } else {
        ElMessage.error(res.msg || '发送失败')
      }
    } catch (e) {
      ElMessage.error(e.message || '发送失败')
    }
  }).catch(() => {
    // 取消发送
  })
}

const handleReportUser = (user) => {
  ElMessageBox.prompt('请输入举报理由', '举报用户', {
    confirmButtonText: '提交',
    cancelButtonText: '取消',
    inputPattern: /\S{5,}/,
    inputErrorMessage: '举报理由至少需要5个字符'
  }).then(async ({ value }) => {
    try {
      await reportContent({
        targetId: user.id,
        targetType: 3, // 3=用户
        reportContent: value
      })
      ElMessage.success('举报已提交，我们会尽快处理')
    } catch (e) {
      console.error(e)
      ElMessage.error(e.message || '举报失败')
    }
  }).catch(() => {})
}

// 关注
const handleFollow = async (user) => {
  try {
    const res = await followUser(user.id)
    if (res.code === 1) {
      ElMessage.success(res.msg || '关注成功')
      user.following = true
    } else {
      ElMessage.error(res.msg || '关注失败')
    }
  } catch (e) {
    ElMessage.error(e.message || '关注失败')
  }
}

// 取消关注
const handleUnfollow = async (user) => {
  try {
    const res = await unfollowUser(user.id)
    if (res.code === 1) {
      ElMessage.success(res.msg || '已取消关注')
      user.following = false
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

// 清空历史
const handleClearHistory = async () => {
  try {
    await clearSearchHistory()
    history.value = []
    ElMessage.success('搜索历史已清空')
  } catch (e) {
    ElMessage.error(e.message || '清空失败')
  }
}

// 删除单条历史
const handleDeleteHistory = async (kw) => {
  try {
    await deleteSearchHistory(kw)
    history.value = history.value.filter(x => x !== kw)
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}
</script>

<style scoped>
.search-page { max-width: 1000px; margin: 0 auto; }
.search-card :deep(.el-card__header) { font-weight: 600; }
.dashboard-row { align-items: stretch; }
.panel-card { border-radius: 8px; }
.panel-title { font-weight: 600; color: #303133; }
.panel-empty { padding: 12px 0; }

.moment-item { cursor: pointer; }

.chip-list { display: flex; flex-wrap: wrap; gap: 8px; }
.chip { cursor: pointer; }
.tag { border-radius: 6px; padding: 6px 10px; font-size: 13px; }
.tag-success { background: #ecf5ff; border-color: #c6e2ff; color: #409EFF; }

.card-header { display: flex; justify-content: space-between; align-items: center; }

.hot-table :deep(.el-table__header-wrapper th) { background: #f5f7fa; color: #606266; font-weight: 500; }
.hot-table { border-radius: 8px; overflow: hidden; }

.user-list { display: flex; flex-direction: column; gap: 15px; }
.user-card { border-radius: 8px; }
.user-info-wrapper { display: flex; align-items: center; gap: 15px; }
.user-details { flex: 1; display: flex; flex-direction: column; gap: 5px; }
.user-header { display: flex; align-items: center; gap: 10px; }
.username { font-size: 16px; font-weight: bold; color: #303133; }
.user-id { font-size: 12px; color: #909399; background-color: #f4f4f5; padding: 2px 6px; border-radius: 4px; }
.bio { font-size: 14px; color: #606266; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.user-actions { margin-left: auto; }
</style>
