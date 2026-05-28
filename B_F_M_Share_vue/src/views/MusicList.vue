<!-- src/views/MusicList.vue -->
<template>
  <div class="music-list">
    <el-row :gutter="16">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <h2>音乐榜单</h2>
              <div class="header-actions">
                <el-input
                  v-model="searchCategory"
                  placeholder="按分类搜索（如：流行）"
                  clearable
                  style="width: 200px; margin-right: 16px"
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                >
                  <template #append>
                    <el-button @click="handleSearch">搜索</el-button>
                  </template>
                </el-input>
                <el-radio-group v-model="chartType" @change="loadData">
                  <el-radio-button label="hot">热歌榜</el-radio-button>
                  <el-radio-button label="soar">飙升榜</el-radio-button>
                  <el-radio-button label="new">新歌榜</el-radio-button>
                </el-radio-group>
              </div>
            </div>
          </template>

          <el-row :gutter="20">
            <el-col
              v-for="music in musicList"
              :key="music.musicId"
              :xs="24"
              :sm="12"
              :md="8"
              :lg="6"
              style="margin-bottom: 20px"
            >
              <el-card class="music-card" :body-style="{ padding: '0' }" shadow="hover">
                <div class="music-cover-wrapper" @click="viewMusicDetail(music.musicId)">
                  <el-image
                    :src="music.cover || music.coverUrl"
                    class="music-cover"
                    fit="cover"
                  >
                    <template #error>
                      <div class="image-placeholder">🎵</div>
                    </template>
                  </el-image>
                </div>
                <div class="music-info">
                  <h3 class="music-title" :title="music.musicName">{{ music.musicName }}</h3>
                  <p class="music-singer">歌手：{{ music.singer }}</p>
                  <div class="music-rating">
                    <el-rate
                      :model-value="(music.averageScore || 0) / 2"
                      disabled
                      allow-half
                      text-color="#ff9900"
                    />
                    <span class="rating-text">
                      {{ (music.averageScore || 0).toFixed(1) }} 分
                    </span>
                  </div>
                  <div class="music-meta">
                    <span v-if="music.album">专辑：{{ music.album }}</span>
                  </div>
                  <div class="music-actions">
                    <el-button
                      type="primary"
                      size="small"
                      @click="viewMusicDetail(music.musicId)"
                    >
                      查看详情
                    </el-button>
                    <el-button size="small" @click="addToListenList(music)">
                      想听
                    </el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <div class="pagination">
            <el-pagination
              v-model:current-page="pageNum"
              v-model:page-size="pageSize"
              :page-sizes="[12, 24, 36, 48]"
              :total="total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadData"
              @current-change="loadData"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getMusicChart, getMusicByCategory } from '@/api/music'

const router = useRouter()

// 榜单类型：hot-热歌榜，soar-飙升榜，new-新歌榜
const chartType = ref(localStorage.getItem('musicChartType') || 'hot')

// 监听榜单类型变化，保存到本地存储
watch(chartType, (newValue) => {
  localStorage.setItem('musicChartType', newValue)
})

// 搜索分类
const searchCategory = ref('')
const isSearching = ref(false)

// 分页参数
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

// 音乐列表数据
const musicList = ref([])

// 加载音乐列表
const loadData = async () => {
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    
    let res
    if (isSearching.value && searchCategory.value) {
      // 如果处于搜索状态且有关键词，调用分类搜索接口
      res = await getMusicByCategory(searchCategory.value, params)
    } else {
      // 否则调用榜单接口
      res = await getMusicChart(chartType.value, params)
    }
    
    const data = res.data || {}
    musicList.value = data.list || data.records || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error(error.message || '加载音乐列表失败')
  }
}

// 处理搜索
const handleSearch = () => {
  if (searchCategory.value) {
    isSearching.value = true
  } else {
    isSearching.value = false
  }
  pageNum.value = 1 // 重置页码
  loadData()
}

// 查看音乐详情
const viewMusicDetail = (id) => {
  router.push(`/music/${id}`)
}

// 添加到想听列表（预留功能）
const addToListenList = (music) => {
  ElMessage.success(`已将《${music.musicName}》添加到想听列表`)
}

// 初始化加载
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.music-list {
  padding: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 800;
  color: var(--text-main);
  background: linear-gradient(135deg, var(--text-main) 0%, var(--color-primary) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.music-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  border-radius: var(--radius-lg);
  overflow: hidden;
  border: 1px solid var(--border-color-light);
  transition: var(--transition-base);
}

.music-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary-light-2);
}

.music-cover-wrapper {
  width: 100%;
  height: 200px;
  background-color: var(--color-primary-light);
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
  cursor: pointer;
  position: relative;
}

.music-cover-wrapper::after {
  content: '查看详情';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(79, 123, 255, 0.4);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: var(--transition-base);
  font-weight: 600;
}

.music-cover-wrapper:hover::after {
  opacity: 1;
}

.music-cover {
  height: 85%;
  width: auto;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: transform 0.5s ease;
}

.music-card:hover .music-cover {
  transform: rotate(6deg) scale(1.05);
}

.image-placeholder {
  font-size: 48px;
}

.music-info {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.music-title {
  margin: 0 0 6px 0;
  font-size: 17px;
  font-weight: 700;
  color: var(--text-main);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.music-singer {
  margin: 0 0 10px 0;
  font-size: 13px;
  color: var(--text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.music-rating {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.rating-text {
  font-size: 14px;
  color: var(--color-warning);
  font-weight: 700;
}

.music-meta {
  font-size: 12px;
  color: var(--text-secondary);
  margin-bottom: 16px;
  opacity: 0.8;
}

.music-actions {
  display: flex;
  gap: 10px;
  margin-top: auto;
}

.music-actions .el-button {
  flex: 1;
}

.pagination {
  margin-top: 32px;
  display: flex;
  justify-content: center;
}
</style>
