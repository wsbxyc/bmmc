<!-- src/views/MovieList.vue -->
<template>
  <div class="movie-list">
    <el-row :gutter="16">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <h2>电影榜单</h2>
              <div class="header-actions">
                <el-input
                  v-model="searchCategory"
                  placeholder="按分类搜索（如：科幻）"
                  clearable
                  style="width: 200px; margin-right: 16px"
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                >
                  <template #append>
                    <el-button @click="handleSearch">搜索</el-button>
                  </template>
                </el-input>
                <el-radio-group v-model="chartType" @change="loadMovies">
                  <el-radio-button label="high">高分电影</el-radio-button>
                  <el-radio-button label="showing">正在上映</el-radio-button>
                  <el-radio-button label="coming">即将上映</el-radio-button>
                </el-radio-group>
              </div>
            </div>
          </template>

          <!-- 电影列表（来自 /film/chart/{chartType} 的 FilmVO 列表） -->
          <el-row :gutter="20">
            <el-col
              v-for="movie in movieList"
              :key="movie.id"
              :xs="24"
              :sm="12"
              :md="8"
              :lg="6"
              style="margin-bottom: 20px"
            >
              <el-card class="movie-card" :body-style="{ padding: '0' }" shadow="hover">
                <div class="movie-cover-wrapper" @click="viewMovieDetail(movie.id)">
                  <el-image
                    :src="movie.coverUrl"
                    class="movie-poster"
                    fit="contain"
                  >
                    <template #error>
                      <div class="image-placeholder">🎬</div>
                    </template>
                  </el-image>
                </div>
                <div class="movie-info">
                  <h3 class="movie-title">{{ movie.filmName }}</h3>
                  <p class="movie-year">
                    {{ movie.releaseDate }} · {{ movie.category || '电影' }}
                  </p>
                  <p class="movie-director">导演：{{ movie.director }}</p>
                  <div class="movie-rating">
                    <el-rate
                      :model-value="(movie.averageScore || 0) / 2"
                      disabled
                      allow-half
                      text-color="#ff9900"
                    />
                    <span class="rating-text">
                      {{ (movie.averageScore || 0).toFixed(1) }} 分
                    </span>
                  </div>
                  <div class="movie-actions">
                    <el-button
                      type="primary"
                      size="small"
                      @click="viewMovieDetail(movie.id)"
                    >
                      查看详情
                    </el-button>
                    <el-button size="small" @click="addToWatchlist(movie)">
                      想看
                    </el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 分页 -->
          <div class="pagination">
            <el-pagination
              v-model:current-page="pageNum"
              v-model:page-size="pageSize"
              :page-sizes="[12, 24, 36, 48]"
              :total="total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadMovies"
              @current-change="loadMovies"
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
import { getFilmChart, getFilmByCategory } from '@/api/film'

const router = useRouter()

// 榜单类型：high-高分电影，showing-正在上映，coming-即将上映
const chartType = ref(localStorage.getItem('filmChartType') || 'high')

// 监听榜单类型变化，保存到本地存储
watch(chartType, (newValue) => {
  localStorage.setItem('filmChartType', newValue)
})

// 搜索分类
const searchCategory = ref('')
const isSearching = ref(false)

// 分页参数
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

// 电影列表数据
const movieList = ref([])

// 加载电影列表
const loadMovies = async () => {
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    
    let res
    if (isSearching.value && searchCategory.value) {
      // 如果处于搜索状态且有关键词，调用分类搜索接口
      res = await getFilmByCategory(searchCategory.value, params)
    } else {
      // 否则调用榜单接口
      res = await getFilmChart(chartType.value, params)
    }
    
    const data = res.data || {}
    movieList.value = data.list || data.records || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error(error.message || '加载电影列表失败')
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
  loadMovies()
}

// 查看电影详情
const viewMovieDetail = (id) => {
  router.push(`/movies/${id}`)
}

// 添加到想看列表
const addToWatchlist = (movie) => {
  const title = movie.filmName || movie.title || '未知电影'
  ElMessage.success(`已将《${title}》添加到想看列表`)
}

// 初始化加载
onMounted(() => {
  loadMovies()
})
</script>

<style scoped>
.movie-list {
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

.movie-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  border-radius: var(--radius-lg);
  overflow: hidden;
  border: 1px solid var(--border-color-light);
  transition: var(--transition-base);
}

.movie-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary-light-2);
}

.movie-cover-wrapper {
  width: 100%;
  height: 280px;
  background-color: var(--color-primary-light);
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
  cursor: pointer;
  position: relative;
}

.movie-cover-wrapper::after {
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

.movie-cover-wrapper:hover::after {
  opacity: 1;
}

.movie-poster {
  height: 100%;
  width: auto;
  transition: transform 0.5s ease;
}

.movie-card:hover .movie-poster {
  transform: scale(1.05);
}

.image-placeholder {
  font-size: 48px;
}

.movie-info {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.movie-title {
  margin: 0 0 6px 0;
  font-size: 17px;
  font-weight: 700;
  color: var(--text-main);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.movie-year {
  margin: 0 0 4px 0;
  font-size: 13px;
  color: var(--text-secondary);
}

.movie-director {
  margin: 0 0 10px 0;
  font-size: 13px;
  color: var(--text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.movie-rating {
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

.movie-actions {
  display: flex;
  gap: 10px;
  margin-top: auto;
}

.movie-actions .el-button {
  flex: 1;
}

.pagination {
  margin-top: 32px;
  display: flex;
  justify-content: center;
}
</style>
