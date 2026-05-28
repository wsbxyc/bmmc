<template>
  <div class="guess-you-like">
    <div class="header">
      <h2 class="title">猜你喜欢</h2>
      <div class="tabs">
        <span 
          v-for="type in types" 
          :key="type.key" 
          class="tab-item" 
          :class="{ active: activeType === type.key }"
          @click="handleTypeChange(type.key)"
        >
          {{ type.label }}
        </span>
      </div>
    </div>

    <div class="content-wrapper" v-loading="loading">
      <el-scrollbar>
        <div class="card-list">
          <div 
            v-for="item in list" 
            :key="item.id" 
            class="card-item"
            @click="goDetail(item)"
          >
            <div class="cover-box">
              <el-image :src="item.coverUrl || item.cover" fit="cover" class="cover-img">
                <template #error>
                  <div class="image-slot">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
              <div class="rating-badge" v-if="item.averageScore > 0">
                {{ item.averageScore.toFixed(1) }}
              </div>
            </div>
            <h3 class="item-title">{{ item.bookName || item.filmName || item.musicName }}</h3>
            <p class="item-meta">{{ getMetaInfo(item) }}</p>
          </div>
          <el-empty v-if="!loading && list.length === 0" description="暂无推荐" style="width: 100%" />
        </div>
      </el-scrollbar>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getRecommendBooks } from '@/api/book'
import { getRecommendFilms } from '@/api/film'
import { getRecommendMusics } from '@/api/music'
import { Picture } from '@element-plus/icons-vue'

const router = useRouter()
const activeType = ref('book')
const loading = ref(false)
const list = ref([])

const types = [
  { key: 'book', label: '图书' },
  { key: 'film', label: '电影' },
  { key: 'music', label: '音乐' }
]

const loadData = async () => {
  loading.value = true
  try {
    let res
    if (activeType.value === 'book') {
      res = await getRecommendBooks()
    } else if (activeType.value === 'film') {
      res = await getRecommendFilms()
    } else {
      res = await getRecommendMusics()
    }
    
    if (res.code === 1) {
      list.value = res.data || []
    } else {
      list.value = []
    }
  } catch (e) {
    console.error(e)
    list.value = []
  } finally {
    loading.value = false
  }
}

const handleTypeChange = (type) => {
  if (activeType.value === type) return
  activeType.value = type
  loadData()
}

const getMetaInfo = (item) => {
  if (activeType.value === 'book') {
    return item.author || '未知作者'
  } else if (activeType.value === 'film') {
    // 电影可能返回 releaseDate 数组 [2023, 5, 20]
    const year = Array.isArray(item.releaseDate) ? item.releaseDate[0] : (item.releaseDate || '')
    return year ? `${year}` : ''
  } else {
    return item.singer || '未知歌手'
  }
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
.guess-you-like {
  margin-bottom: 24px;
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.tabs {
  display: flex;
  background: #f5f7fa;
  border-radius: 4px;
  padding: 2px;
}

.tab-item {
  padding: 4px 12px;
  font-size: 13px;
  color: #606266;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.3s;
}

.tab-item.active {
  background: #fff;
  color: #409eff;
  font-weight: 500;
  box-shadow: 0 1px 2px rgba(0,0,0,0.05);
}

.card-list {
  display: flex;
  gap: 16px;
  padding-bottom: 10px; /* 预留滚动条空间 */
}

.card-item {
  width: 120px;
  flex-shrink: 0;
  cursor: pointer;
}

.cover-box {
  width: 120px;
  height: 160px;
  border-radius: 6px;
  overflow: hidden;
  position: relative;
  margin-bottom: 8px;
  background: #f5f7fa;
}

.cover-img {
  width: 100%;
  height: 100%;
  transition: transform 0.3s;
}

.card-item:hover .cover-img {
  transform: scale(1.05);
}

.rating-badge {
  position: absolute;
  top: 4px;
  right: 4px;
  background: rgba(0,0,0,0.6);
  color: #ff9900;
  font-size: 12px;
  padding: 2px 4px;
  border-radius: 4px;
  font-weight: bold;
  backdrop-filter: blur(4px);
}

.item-title {
  font-size: 14px;
  color: #303133;
  margin: 0 0 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-meta {
  font-size: 12px;
  color: #909399;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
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
</style>