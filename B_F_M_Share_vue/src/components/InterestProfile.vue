<template>
  <div class="interest-profile">
    <!-- 筛选区域 -->
    <div class="filter-area">
      <div class="filter-row">
        <span class="filter-label">类型：</span>
        <el-radio-group v-model="activeType" size="small" @change="handleTypeChange">
          <el-radio-button label="book">图书</el-radio-button>
          <el-radio-button label="film">电影</el-radio-button>
          <el-radio-button label="music">音乐</el-radio-button>
        </el-radio-group>
      </div>
      <div class="filter-row">
        <span class="filter-label">状态：</span>
        <el-radio-group v-model="activeStatus" size="small" @change="handleStatusChange">
          <el-radio-button :label="0">全部</el-radio-button>
          <el-radio-button :label="1">{{ getStatusLabel(1) }}</el-radio-button>
          <el-radio-button :label="2">{{ getStatusLabel(2) }}</el-radio-button>
          <el-radio-button :label="3">{{ getStatusLabel(3) }}</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 列表区域 -->
    <div class="list-container" v-loading="loading">
      <el-empty v-if="!list.length" description="暂无相关记录" />
      <div v-else class="item-card" v-for="item in list" :key="item.id" @click="goDetail(item)">
        <div class="cover-wrapper">
          <el-image :src="item.coverUrl || item.cover" fit="cover" class="cover-img">
            <template #error>
              <div class="image-slot">
                <el-icon><Picture /></el-icon>
              </div>
            </template>
          </el-image>
        </div>
        <div class="info-wrapper">
          <div class="header-row">
            <h3 class="title">
              {{ item.bookName || item.filmName || item.musicName }}
            </h3>
            <el-tag size="small" :type="getStatusType(item.userStatus || item.status)">
              {{ getStatusText(item.userStatus || item.status) }}
            </el-tag>
          </div>
          <div class="meta-row">
            <el-rate
              v-model="item.averageScore"
              disabled
              show-score
              text-color="#ff9900"
              score-template="{value}"
            />
            <span class="date">{{ formatDate(item.createTime) }}</span>
          </div>
          <div class="intro" v-if="item.intro">{{ item.intro }}</div>
          
          <!-- 操作栏 -->
          <div class="action-bar">
            <el-button type="primary" link size="small" @click.stop="goDetail(item)">查看详情</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getUserBookStatusList } from '@/api/book'
import { getUserFilmStatusList } from '@/api/film'
import { getUserMusicStatusList } from '@/api/music'
import { Picture } from '@element-plus/icons-vue'

const router = useRouter()
const activeType = ref('book')
const activeStatus = ref(0)
const loading = ref(false)
const list = ref([])
const total = ref(0)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const getStatusLabel = (status) => {
  const labels = {
    book: { 1: '想读', 2: '在读', 3: '读过' },
    film: { 1: '想看', 2: '在看', 3: '看过' },
    music: { 1: '想听', 2: '在听', 3: '听过' }
  }
  return labels[activeType.value][status]
}

const getStatusText = (status) => {
  if (!status) return '未知'
  return getStatusLabel(status)
}

const getStatusType = (status) => {
  if (status === 1) return 'info'
  if (status === 2) return 'warning'
  if (status === 3) return 'success'
  return ''
}

const formatDate = (dateArr) => {
  if (!dateArr) return ''
  if (Array.isArray(dateArr)) {
    return `${dateArr[0]}-${String(dateArr[1]).padStart(2, '0')}-${String(dateArr[2]).padStart(2, '0')}`
  }
  return dateArr
}

const loadData = async () => {
  loading.value = true
  try {
    let res
    // 当状态为0（全部）时，传给后端的应该是 undefined 或 null，或者后端接口需要兼容0
    // 根据之前的后端修改，后端已经可以处理 0 了，但是这里为了保险，以及配合可能的接口调整
    // 我们检查一下调用方式
    const statusParam = activeStatus.value === 0 ? 0 : activeStatus.value

    if (activeType.value === 'book') {
      res = await getUserBookStatusList(statusParam, queryParams)
    } else if (activeType.value === 'film') {
      // film 接口在 api/film.js 中做了特殊处理，支持对象传参兼容旧逻辑
      // 但这里我们直接传 statusParam 应该也是可以的，前提是 api/film.js 的逻辑正确
      // 根据之前的修改，api/film.js: getUserFilmStatusList(statusOrParams, params)
      // 如果 statusParam 是 0，它不是对象，所以会走 status = 0, finalParams = params
      // 这符合预期
      res = await getUserFilmStatusList(statusParam, queryParams)
    } else {
      res = await getUserMusicStatusList(statusParam, queryParams)
    }
    
    if (res.code === 1) {
      list.value = res.data.list || []
      total.value = res.data.total || 0
      
      // 如果后端没有返回 userStatus，我们根据 activeStatus 补全（如果不是全部）
      if (activeStatus.value !== 0) {
        list.value.forEach(item => {
          if (!item.userStatus && !item.status) {
            item.userStatus = activeStatus.value
          }
        })
      }
    } else {
        list.value = []
        total.value = 0
    }
  } catch (e) {
    console.error(e)
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleTypeChange = () => {
  activeStatus.value = 0
  queryParams.pageNum = 1
  loadData()
}

const handleStatusChange = () => {
  queryParams.pageNum = 1
  loadData()
}

const goDetail = (item) => {
  if (activeType.value === 'book') {
    router.push(`/books/${item.id}`) 
  } else if (activeType.value === 'film') {
    router.push(`/movies/${item.id}`)
  } else {
    router.push(`/music/${item.id}`)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.interest-profile {
  padding: 10px 0;
}
.filter-area {
  margin-bottom: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.filter-row {
  display: flex;
  align-items: center;
}
.filter-label {
  width: 60px;
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}
.list-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.item-card {
  display: flex;
  padding: 12px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  background-color: #fff;
  transition: all 0.3s;
  cursor: pointer;
}
.item-card:hover {
  box-shadow: 0 4px 12px 0 rgba(0,0,0,0.1);
  transform: translateY(-2px);
}
.cover-wrapper {
  width: 90px;
  height: 120px;
  flex-shrink: 0;
  border-radius: 4px;
  overflow: hidden;
  background-color: #f5f7fa;
}
.cover-img {
  width: 100%;
  height: 100%;
}
.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  color: #909399;
  font-size: 24px;
}
.info-wrapper {
  flex: 1;
  margin-left: 16px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 4px 0;
}
.header-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}
.title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  line-height: 1.4;
  margin-right: 10px;
}
.meta-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 8px;
}
.date {
  font-size: 12px;
  color: #909399;
}
.intro {
  margin-top: 8px;
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}
.action-bar {
  margin-top: auto;
  display: flex;
  justify-content: flex-end;
}
.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>