<template>
  <div class="home">
    <div class="home-mask"></div>
    <div class="page-title">
      <div class="title-main">
        <h2>数据看板</h2>
        <span>你的书影音与社区互动概览</span>
      </div>
    </div>

    <!-- 猜你喜欢模块 -->
    <GuessYouLike />

    <el-row :gutter="16" class="overview-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="overview-card blue panel-card">
          <div class="card-head"><span class="card-label">我的动态</span><span class="card-icon">✦</span></div>
          <div class="card-value">{{ stats.momentCount }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="overview-card green panel-card">
          <div class="card-head"><span class="card-label">读过的书</span><span class="card-icon">📚</span></div>
          <div class="card-value">{{ stats.bookCount }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="overview-card orange panel-card">
          <div class="card-head"><span class="card-label">看过的电影</span><span class="card-icon">🎬</span></div>
          <div class="card-value">{{ stats.movieCount }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="overview-card purple panel-card">
          <div class="card-head"><span class="card-label">听过的音乐</span><span class="card-icon">🎵</span></div>
          <div class="card-value">{{ stats.musicCount }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :md="14">
        <el-card class="panel-card">
          <template #header>
            <div class="block-header">
              <span class="block-title">近30天趋势</span>
              <span class="block-subtitle">按行为时间聚合</span>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="10">
        <el-card class="panel-card">
          <template #header>
            <div class="block-header">
              <span class="block-title">分类占比</span>
              <span class="block-subtitle">Top 8 类别</span>
            </div>
          </template>
          <div ref="categoryChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="top-card panel-card">
      <template #header>
        <div class="block-header">
          <span class="block-title">热门Top榜</span>
          <span class="block-subtitle">图书 / 电影 / 音乐综合排序</span>
        </div>
      </template>
      <el-table :data="hotTopList" stripe class="top-table">
        <el-table-column label="排名" width="70" align="center">
          <template #default="{ $index }">
            <el-tag :type="$index < 3 ? 'danger' : 'info'" effect="plain">#{{ $index + 1 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="名称" min-width="220" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="110" align="center" />
        <el-table-column prop="scoreText" label="评分" width="100" align="center" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import GuessYouLike from '@/components/GuessYouLike.vue'
import { useUserStore } from '@/stores/user'
import { getUserBookStatusList, getBookChart } from '@/api/book'
import { getUserMusicStatusList, getMusicChart } from '@/api/music'
import { getUserFilmStatusList, getFilmChart } from '@/api/film'
import { getUserMomentList } from '@/api/moment'

const userStore = useUserStore()

const stats = reactive({
  momentCount: 0,
  bookCount: 0,
  movieCount: 0,
  musicCount: 0
})

const trendChartRef = ref(null)
const categoryChartRef = ref(null)
const hotTopList = ref([])
let trendChart = null
let categoryChart = null

const getListData = (res) => {
  const data = res?.data || {}
  return data.list || data.records || []
}

const getTotalData = (res) => {
  return Number(res?.data?.total || 0)
}

const getCategory = (item) => {
  const raw = item?.category || item?.type || item?.genre || item?.bookCategory || item?.filmCategory || item?.musicCategory || ''
  if (!raw) return '其他'
  const first = String(raw).split(/[\/、,，|]/)[0]
  return first || '其他'
}

const getTime = (item) => {
  return item?.updateTime || item?.createTime || item?.operateTime || item?.statusTime || item?.readTime || item?.watchTime || item?.listenTime || null
}

const buildLast30Days = () => {
  const labels = []
  const keys = []
  for (let i = 29; i >= 0; i -= 1) {
    const d = dayjs().subtract(i, 'day')
    labels.push(d.format('MM-DD'))
    keys.push(d.format('YYYY-MM-DD'))
  }
  return { labels, keys }
}

const renderTrendChart = (bookList, filmList, musicList, momentList) => {
  if (!trendChartRef.value) return
  const { labels, keys } = buildLast30Days()
  const indexMap = keys.reduce((acc, key, idx) => {
    acc[key] = idx
    return acc
  }, {})

  const source = {
    书籍: new Array(30).fill(0),
    电影: new Array(30).fill(0),
    音乐: new Array(30).fill(0),
    动态: new Array(30).fill(0)
  }

  const fill = (list, name) => {
    list.forEach((item) => {
      const time = getTime(item)
      if (!time) {
        return
      }
      const key = dayjs(time).format('YYYY-MM-DD')
      const idx = indexMap[key]
      if (idx !== undefined) {
        source[name][idx] += 1
      }
    })
  }

  fill(momentList, '动态')

  const bookCount = stats.bookCount
  const filmCount = stats.movieCount
  const musicCount = stats.musicCount

  if (bookCount > 0) {
    source['书籍'][29] = bookCount
  }
  if (filmCount > 0) {
    source['电影'][29] = filmCount
  }
  if (musicCount > 0) {
    source['音乐'][29] = musicCount
  }

  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }

  trendChart.setOption({
    tooltip: { 
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.9)',
      borderColor: '#E5EAF2',
      borderWidth: 1,
      textStyle: { color: '#1F2937' },
      extraCssText: 'box-shadow: 0 4px 12px rgba(0,0,0,0.1); border-radius: 8px;'
    },
    legend: { 
      top: 4, 
      icon: 'circle',
      itemWidth: 8,
      itemHeight: 8,
      data: Object.keys(source), 
      textStyle: { color: '#6B7280', fontSize: 12 } 
    },
    grid: { left: 18, right: 12, top: 44, bottom: 16, containLabel: true },
    xAxis: {
      type: 'category',
      data: labels,
      axisLabel: { color: '#9CA3AF', fontSize: 11 },
      axisLine: { lineStyle: { color: '#E5EAF2' } },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      axisLabel: { color: '#9CA3AF', fontSize: 11 },
      splitLine: { lineStyle: { color: '#F1F5F9', type: 'dashed' } }
    },
    series: [
      {
        name: '书籍',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        showSymbol: false,
        lineStyle: { width: 3, color: '#4F7BFF' },
        itemStyle: { color: '#4F7BFF' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(79,123,255,0.2)' }, { offset: 1, color: 'rgba(79,123,255,0)' }]) },
        data: source.书籍
      },
      {
        name: '电影',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        showSymbol: false,
        lineStyle: { width: 3, color: '#15B79E' },
        itemStyle: { color: '#15B79E' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(21,183,158,0.2)' }, { offset: 1, color: 'rgba(21,183,158,0)' }]) },
        data: source.电影
      },
      {
        name: '音乐',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        showSymbol: false,
        lineStyle: { width: 3, color: '#667085' },
        itemStyle: { color: '#667085' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(102,112,133,0.2)' }, { offset: 1, color: 'rgba(102,112,133,0)' }]) },
        data: source.音乐
      },
      {
        name: '动态',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        showSymbol: false,
        lineStyle: { width: 3, color: '#FF9D42' },
        itemStyle: { color: '#FF9D42' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(255,157,66,0.2)' }, { offset: 1, color: 'rgba(255,157,66,0)' }]) },
        data: source.动态
      }
    ]
  })
}

const renderCategoryChart = (bookList, filmList, musicList) => {
  if (!categoryChartRef.value) return
  const counter = {}
  ;[...bookList, ...filmList, ...musicList].forEach((item) => {
    const cat = getCategory(item)
    counter[cat] = (counter[cat] || 0) + 1
  })

  const pieData = Object.entries(counter)
    .map(([name, value]) => ({ name, value }))
    .sort((a, b) => b.value - a.value)
    .slice(0, 8)

  if (!categoryChart) {
    categoryChart = echarts.init(categoryChartRef.value)
  }

  categoryChart.setOption({
    tooltip: { 
      trigger: 'item',
      backgroundColor: 'rgba(255, 255, 255, 0.9)',
      borderColor: '#E5EAF2',
      borderWidth: 1,
      textStyle: { color: '#1F2937' }
    },
    legend: { 
      bottom: 0, 
      type: 'scroll', 
      itemWidth: 10,
      itemHeight: 10,
      textStyle: { color: '#6B7280', fontSize: 11 } 
    },
    series: [
      {
        type: 'pie',
        radius: ['45%', '72%'],
        center: ['50%', '42%'],
        avoidLabelOverlap: true,
        label: { show: false },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold',
            formatter: '{b}\n{d}%'
          }
        },
        itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
        color: ['#4F7BFF', '#15B79E', '#FF9D42', '#F04438', '#667085', '#3F6AF2', '#10B981', '#F59E0B'],
        data: pieData.length ? pieData : [{ name: '暂无数据', value: 1, itemStyle: { color: '#F1F5F9' } }]
      }
    ]
  })
}

const loadTopList = async () => {
  const [bookRes, filmRes, musicRes] = await Promise.all([
    getBookChart('high', { pageNum: 1, pageSize: 5 }),
    getFilmChart('high', { pageNum: 1, pageSize: 5 }),
    getMusicChart('hot', { pageNum: 1, pageSize: 5 })
  ])

  const books = getListData(bookRes).map((item) => ({
    title: item.bookName || '未知图书',
    type: '图书',
    score: Number(item.averageScore || 0)
  }))
  const films = getListData(filmRes).map((item) => ({
    title: item.filmName || '未知电影',
    type: '电影',
    score: Number(item.averageScore || 0)
  }))
  const musics = getListData(musicRes).map((item) => ({
    title: item.musicName || '未知音乐',
    type: '音乐',
    score: Number(item.averageScore || 0)
  }))

  hotTopList.value = [...books, ...films, ...musics]
    .sort((a, b) => b.score - a.score)
    .slice(0, 10)
    .map((item) => ({ ...item, scoreText: item.score ? item.score.toFixed(1) : '-' }))
}

const loadDashboard = async () => {
  const userId = userStore.userInfo?.id
  if (!userId) return

  const [momentRes, bookRes, filmRes, musicRes] = await Promise.all([
    getUserMomentList(userId, { pageNum: 1, pageSize: 300 }),
    getUserBookStatusList(3, { pageNum: 1, pageSize: 300 }),
    getUserFilmStatusList({ status: 3, pageNum: 1, pageSize: 300 }),
    getUserMusicStatusList(3, { pageNum: 1, pageSize: 300 })
  ])

  stats.momentCount = getTotalData(momentRes)
  stats.bookCount = getTotalData(bookRes)
  stats.movieCount = getTotalData(filmRes)
  stats.musicCount = getTotalData(musicRes)

  const momentList = getListData(momentRes)
  const bookList = getListData(bookRes)
  const filmList = getListData(filmRes)
  const musicList = getListData(musicRes)

  await nextTick()
  renderTrendChart(bookList, filmList, musicList, momentList)
  renderCategoryChart(bookList, filmList, musicList)
}

const handleResize = () => {
  trendChart && trendChart.resize()
  categoryChart && categoryChart.resize()
}

onMounted(async () => {
  try {
    await Promise.all([loadDashboard(), loadTopList()])
    window.addEventListener('resize', handleResize)
  } catch (error) {
    ElMessage.warning(error?.message || '首页数据加载部分失败')
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (trendChart) {
    trendChart.dispose()
    trendChart = null
  }
  if (categoryChart) {
    categoryChart.dispose()
    categoryChart = null
  }
})
</script>

<style scoped>
.home {
  position: relative;
  padding: 24px;
  min-height: calc(100dvh - 140px);
}

.home-mask {
  position: fixed;
  right: -100px;
  top: -100px;
  width: 500px;
  height: 500px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(79, 123, 255, 0.08) 0%, rgba(79, 123, 255, 0) 70%);
  pointer-events: none;
  z-index: 0;
}

.page-title {
  position: relative;
  z-index: 1;
  margin-bottom: 24px;
}

.title-main h2 {
  margin: 0;
  font-size: 28px;
  font-weight: 800;
  color: var(--text-main);
  background: linear-gradient(135deg, var(--text-main) 0%, var(--color-primary) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.title-main span {
  display: inline-block;
  margin-top: 6px;
  font-size: 14px;
  color: var(--text-secondary);
}

.overview-row {
  margin-bottom: 24px;
}

.overview-card {
  height: 120px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  border: none;
  position: relative;
  overflow: hidden;
}

.overview-card::before {
  content: '';
  position: absolute;
  right: -20px;
  bottom: -20px;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.15);
}

.overview-card.blue {
  background: linear-gradient(135deg, #4F7BFF 0%, #3F6AF2 100%);
  color: white;
}

.overview-card.green {
  background: linear-gradient(135deg, #15B79E 0%, #10B981 100%);
  color: white;
}

.overview-card.orange {
  background: linear-gradient(135deg, #FF9D42 0%, #F59E0B 100%);
  color: white;
}

.overview-card.purple {
  background: linear-gradient(135deg, #8B5CF6 0%, #7C3AED 100%);
  color: white;
}

.card-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.card-label {
  font-size: 14px;
  font-weight: 500;
  opacity: 0.9;
}

.card-icon {
  font-size: 20px;
}

.card-value {
  font-size: 32px;
  font-weight: 800;
  letter-spacing: -1px;
}

.chart-row {
  margin-bottom: 24px;
}

.panel-card {
  height: 100%;
}

.block-header {
  display: flex;
  flex-direction: column;
}

.block-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-main);
}

.block-subtitle {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 2px;
}

.chart-box {
  height: 320px;
  width: 100%;
}

.top-table {
  margin: -12px 0;
}

:deep(.el-table__row) {
  transition: var(--transition-base);
}

:deep(.el-table__row:hover) {
  background-color: var(--color-primary-light) !important;
}

@media (max-width: 768px) {
  .home { padding: 16px; }
  .overview-card { margin-bottom: 12px; }
  .chart-box { height: 260px; }
}
</style>
