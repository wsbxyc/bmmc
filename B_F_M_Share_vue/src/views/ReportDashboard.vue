<!-- src/views/ReportDashboard.vue -->
<template>
  <div class="report-dashboard">
    <!-- 侧边栏：历史报告列表与筛选 -->
    <div class="sidebar">
      <el-card class="sidebar-card" shadow="hover">
        <template #header>
          <div class="sidebar-header">
            <span class="title">历史报告</span>
            <div class="filter-group">
               <el-select v-model="filterYear" placeholder="年份" size="small" style="width: 85px" clearable @change="loadReports">
                  <el-option v-for="y in yearOptions" :key="y" :label="y + '年'" :value="y" />
               </el-select>
               <el-select v-model="filterMonth" placeholder="月份" size="small" style="width: 80px" clearable @change="loadReports">
                  <el-option v-for="m in 12" :key="m" :label="m + '月'" :value="m" />
               </el-select>
            </div>
          </div>
        </template>
        
        <!-- 生成新报告 -->
        <div class="generate-box">
           <el-select v-model="generateYear" placeholder="年" size="small" style="width: 80px">
              <el-option v-for="y in yearOptions" :key="y" :label="y + '年'" :value="y" />
           </el-select>
           <el-select v-model="generateMonth" placeholder="月" size="small" style="width: 75px">
              <el-option v-for="m in 12" :key="m" :label="m + '月'" :value="m" />
           </el-select>
           <el-button size="small" type="primary" :loading="generating" @click="handleGenerate" class="gen-btn">
             生成
           </el-button>
        </div>

        <div class="report-list" v-loading="loadingList">
          <div v-if="list.length === 0" class="empty-list">暂无报告</div>
          <div 
            v-for="item in list" 
            :key="item.id" 
            class="report-item" 
            :class="{ active: currentReport?.id === item.id }"
            @click="handleRowClick(item)"
          >
            <div class="item-info">
              <span class="item-title">{{ item.year }}年{{ item.month }}月报告</span>
              <span class="item-date">{{ formatTimeShort(item.generateTime) }}</span>
            </div>
            <el-button 
              type="danger" 
              link 
              icon="Delete" 
              class="delete-btn" 
              @click.stop="handleDelete(item.id)"
            />
          </div>
        </div>
      </el-card>
    </div>

    <!-- 主内容区：报告详情展示 -->
    <div class="main-content" v-loading="loadingDetail">
      <template v-if="currentReport">
        <!-- 封面与摘要 -->
        <div class="report-cover">
          <div class="cover-bg"></div>
          <div class="cover-content">
            <h1 class="report-title">{{ currentReport.title || `${currentReport.year}年${currentReport.month}月书影音足迹报告` }}</h1>
            <p class="report-summary">" {{ currentReport.summary || currentReport.overview?.conclusion || '本月你与许多美好的作品相遇。' }} "</p>
            <div class="report-meta">
              <span>生成时间: {{ formatTime(currentReport.generateTime) }}</span>
            </div>
          </div>
        </div>

        <div class="report-sections">
          <!-- 统计概览 -->
          <div class="section-card overview-card">
            <h3 class="section-title"><el-icon><DataLine /></el-icon> 本月足迹概览</h3>
            <div class="overview-stats">
              <div class="stat-box book-bg">
                <div class="stat-icon"><el-icon><Reading /></el-icon></div>
                <div class="stat-data">
                  <div class="stat-value">{{ (currentReport.bookStats?.readCount || 0) + (currentReport.bookStats?.readingCount || 0) }}</div>
                  <div class="stat-label">阅读(本)</div>
                </div>
              </div>
              <div class="stat-box film-bg">
                <div class="stat-icon"><el-icon><VideoCamera /></el-icon></div>
                <div class="stat-data">
                  <div class="stat-value">{{ (currentReport.filmStats?.watchedCount || 0) + (currentReport.filmStats?.watchingCount || 0) }}</div>
                  <div class="stat-label">观影(部)</div>
                </div>
              </div>
              <div class="stat-box music-bg">
                <div class="stat-icon"><el-icon><Headset /></el-icon></div>
                <div class="stat-data">
                  <div class="stat-value">{{ (currentReport.musicStats?.listenedCount || 0) + (currentReport.musicStats?.listeningCount || 0) }}</div>
                  <div class="stat-label">听歌(首)</div>
                </div>
              </div>
            </div>
          </div>

          <!-- 图表分析：雷达图 & 饼图 -->
          <div class="section-card charts-row">
            <div class="chart-container">
              <h3 class="section-title"><el-icon><PieChart /></el-icon> 行为偏好分析</h3>
              <div ref="pieChartRef" class="echart-box"></div>
            </div>
            <div class="chart-container">
              <h3 class="section-title"><el-icon><TrendCharts /></el-icon> 互动活跃度</h3>
              <div ref="radarChartRef" class="echart-box"></div>
            </div>
          </div>

          <!-- 最爱榜单 -->
          <div class="section-card favorites-card">
            <h3 class="section-title"><el-icon><Star /></el-icon> 本月最爱榜单</h3>
            <div class="favorites-grid">
              <!-- 最爱图书 -->
              <div class="fav-column" v-if="currentReport.bookStats?.favoriteBooks?.length">
                <h4 class="fav-title">📚 沉浸阅读</h4>
                <div class="fav-list">
                  <div class="fav-item" v-for="(item, idx) in currentReport.bookStats.favoriteBooks.slice(0,3)" :key="item.id">
                    <span class="rank" :class="'rank-'+(idx+1)">{{idx+1}}</span>
                    <el-avatar shape="square" :size="40" :src="item.cover" class="fav-cover">{{item.name?.charAt(0)}}</el-avatar>
                    <div class="fav-info">
                      <div class="fav-name">{{item.name}}</div>
                      <div class="fav-count">{{item.count}} 次互动</div>
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 最爱电影 -->
              <div class="fav-column" v-if="currentReport.filmStats?.favoriteFilms?.length">
                <h4 class="fav-title">🎬 光影世界</h4>
                <div class="fav-list">
                  <div class="fav-item" v-for="(item, idx) in currentReport.filmStats.favoriteFilms.slice(0,3)" :key="item.id">
                    <span class="rank" :class="'rank-'+(idx+1)">{{idx+1}}</span>
                    <el-avatar shape="square" :size="40" :src="item.cover" class="fav-cover">{{item.name?.charAt(0)}}</el-avatar>
                    <div class="fav-info">
                      <div class="fav-name">{{item.name}}</div>
                      <div class="fav-count">{{item.count}} 次互动</div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 最爱音乐 -->
              <div class="fav-column" v-if="currentReport.musicStats?.favoriteMusics?.length">
                <h4 class="fav-title">🎵 旋律环绕</h4>
                <div class="fav-list">
                  <div class="fav-item" v-for="(item, idx) in currentReport.musicStats.favoriteMusics.slice(0,3)" :key="item.id">
                    <span class="rank" :class="'rank-'+(idx+1)">{{idx+1}}</span>
                    <el-avatar shape="square" :size="40" :src="item.cover" class="fav-cover">{{item.name?.charAt(0)}}</el-avatar>
                    <div class="fav-info">
                      <div class="fav-name">{{item.name}}</div>
                      <div class="fav-count">{{item.count}} 次互动</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 趋势折线图 -->
          <div class="section-card chart-card">
            <h3 class="section-title"><el-icon><Calendar /></el-icon> 活跃度趋势</h3>
            <div ref="lineChartRef" class="echart-box-large"></div>
          </div>

        </div>
      </template>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <el-icon :size="60" color="#c0c4cc"><Document /></el-icon>
        <h2>开启你的专属记忆</h2>
        <p>左侧选择月份生成报告，回顾本月书影音足迹</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, watch, computed, nextTick, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'
import { DataAnalysis, Document, Delete, DataLine, Reading, VideoCamera, Headset, Star, PieChart, TrendCharts, Calendar } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { getReportList, getReportDetail, generateMonthlyReport, deleteReport } from '@/api/report'

const list = ref([])
const currentReport = ref(null)
const pieChartRef = ref(null)
const radarChartRef = ref(null)
const lineChartRef = ref(null)
let pieChartInstance = null
let radarChartInstance = null
let lineChartInstance = null

const generating = ref(false)
const loadingList = ref(false)
const loadingDetail = ref(false)

// 生成报告的选项
const generateYear = ref(dayjs().year())
const generateMonth = ref(dayjs().month() + 1)

// 筛选报告的选项
const filterYear = ref('')
const filterMonth = ref('')

const yearOptions = computed(() => {
  const currentYear = dayjs().year()
  return Array.from({ length: 5 }, (_, i) => currentYear - i)
})

const formatTime = (dateArr) => {
  if (!dateArr || !Array.isArray(dateArr)) return ''
  const [year, month, day, hour, minute, second] = dateArr
  const pad = (n) => (n < 10 ? '0' + n : n)
  return `${year}-${pad(month)}-${pad(day)} ${pad(hour)}:${pad(minute)}:${pad(second)}`
}

const formatTimeShort = (dateArr) => {
  if (!dateArr || !Array.isArray(dateArr)) return ''
  const [year, month, day] = dateArr
  const pad = (n) => (n < 10 ? '0' + n : n)
  return `${year}-${pad(month)}-${pad(day)}`
}

const initCharts = () => {
  if (pieChartRef.value) {
    if (pieChartInstance) pieChartInstance.dispose()
    pieChartInstance = echarts.init(pieChartRef.value)
  }
  if (radarChartRef.value) {
    if (radarChartInstance) radarChartInstance.dispose()
    radarChartInstance = echarts.init(radarChartRef.value)
  }
  if (lineChartRef.value) {
    if (lineChartInstance) lineChartInstance.dispose()
    lineChartInstance = echarts.init(lineChartRef.value)
  }
}

const renderCharts = (report) => {
  initCharts()

  // 1. 饼图：行为占比
  if (pieChartInstance) {
    const bookCount = (report.bookStats?.readCount || 0) + (report.bookStats?.readingCount || 0)
    const filmCount = (report.filmStats?.watchedCount || 0) + (report.filmStats?.watchingCount || 0)
    const musicCount = (report.musicStats?.listenedCount || 0) + (report.musicStats?.listeningCount || 0)
    
    pieChartInstance.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: '0', left: 'center' },
      color: ['#5470c6', '#91cc75', '#fac858'],
      series: [
        {
          name: '足迹占比',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: { show: false, position: 'center' },
          emphasis: {
            label: { show: true, fontSize: 18, fontWeight: 'bold' }
          },
          labelLine: { show: false },
          data: [
            { value: bookCount, name: '图书' },
            { value: filmCount, name: '电影' },
            { value: musicCount, name: '音乐' }
          ]
        }
      ]
    })
  }

  // 2. 雷达图：各项数据对比
  if (radarChartInstance) {
    const maxReview = Math.max(report.bookStats?.reviewCount||0, report.filmStats?.reviewCount||0, report.musicStats?.reviewCount||0, 10)
    const maxWant = Math.max(report.bookStats?.wantCount||0, report.filmStats?.wantCount||0, report.musicStats?.wantCount||0, 10)
    
    radarChartInstance.setOption({
      tooltip: {},
      radar: {
        indicator: [
          { name: '阅读评价', max: maxReview },
          { name: '想读', max: maxWant },
          { name: '观影评价', max: maxReview },
          { name: '想看', max: maxWant },
          { name: '听歌评价', max: maxReview },
          { name: '想听', max: maxWant }
        ],
        splitArea: {
          areaStyle: { color: ['#f8f9fa', '#f5f7fa', '#f0f2f5', '#ebeef5'] }
        }
      },
      series: [{
        name: '行为维度',
        type: 'radar',
        data: [{
          value: [
            report.bookStats?.reviewCount||0, report.bookStats?.wantCount||0,
            report.filmStats?.reviewCount||0, report.filmStats?.wantCount||0,
            report.musicStats?.reviewCount||0, report.musicStats?.wantCount||0
          ],
          name: '本月互动',
          areaStyle: { color: 'rgba(64, 158, 255, 0.2)' },
          lineStyle: { color: '#409EFF' },
          itemStyle: { color: '#409EFF' }
        }]
      }]
    })
  }

  // 3. 折线图：每日分布
  if (lineChartInstance && report.overview?.dailyDistribution) {
    const dailyData = report.overview.dailyDistribution
    // 将 Map 对象转换为按日期排序的数组
    const dates = Object.keys(dailyData).sort()
    const counts = dates.map(d => dailyData[d])
    
    // 如果没有数据，或者数据太少，生成一些平滑的占位数据以展示曲线
    let xData = dates
    let sData = counts
    if (dates.length === 0) {
       xData = Array.from({length: 30}, (_, i) => `${i+1}日`)
       sData = Array.from({length: 30}, () => 0)
    }

    lineChartInstance.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: xData,
        axisLine: { lineStyle: { color: '#ddd' } },
        axisLabel: { color: '#666' }
      },
      yAxis: {
        type: 'value',
        splitLine: { lineStyle: { type: 'dashed', color: '#eee' } }
      },
      series: [
        {
          name: '互动次数',
          type: 'line',
          smooth: true,
          data: sData,
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(103, 194, 58, 0.5)' },
              { offset: 1, color: 'rgba(103, 194, 58, 0.1)' }
            ])
          },
          lineStyle: { color: '#67C23A', width: 3 },
          itemStyle: { color: '#67C23A' }
        }
      ]
    })
  }
}

const loadReports = async () => {
  try {
    loadingList.value = true
    const params = { pageNum: 1, pageSize: 100 }
    if (filterYear.value) params.year = filterYear.value
    if (filterMonth.value) params.month = filterMonth.value
    
    const res = await getReportList(params)
    const data = res.data || {}
    list.value = data.list || data.records || []
    
    // 如果有报告且当前没有选中报告，默认选中第一个
    if (list.value.length > 0 && !currentReport.value) {
      handleRowClick(list.value[0])
    } else if (list.value.length === 0) {
      currentReport.value = null
    }
  } catch (e) {
    ElMessage.error(e.message || '加载报告列表失败')
  } finally {
    loadingList.value = false
  }
}

const loadDetail = async (reportId) => {
  if (!reportId) return
  try {
    loadingDetail.value = true
    const res = await getReportDetail(reportId)
    currentReport.value = res.data || {}
    
    // 等待 DOM 更新后渲染图表
    nextTick(() => {
        renderCharts(currentReport.value)
    })
  } catch (e) {
    ElMessage.error(e.message || '加载报告详情失败')
  } finally {
    loadingDetail.value = false
  }
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除这份月度报告吗？删除后不可恢复。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteReport(id)
      if (res.code === 1) {
        ElMessage.success('删除成功')
        if (currentReport.value?.id === id) {
          currentReport.value = null
        }
        loadReports()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    } catch (e) {
      ElMessage.error(e.message || '删除失败')
    }
  }).catch(() => {})
}

const handleRowClick = (row) => {
  loadDetail(row.id)
}

const handleGenerate = async () => {
  try {
    if (!generateYear.value || !generateMonth.value) {
        ElMessage.warning('请选择年份和月份')
        return
    }
    generating.value = true
    const res = await generateMonthlyReport({ 
        year: generateYear.value, 
        month: generateMonth.value 
    })
    if (res.code === 1) {
      ElMessage.success(res.msg || '生成成功')
      await loadReports()
      // 生成成功后，自动选中新生成的报告
      // 如果后端返回了 id，则直接加载
      // 如果没有返回 id，loadReports 后默认选中第一个（因为按时间倒序，新生成的通常在第一个）
      if (res.data && res.data.id) {
          loadDetail(res.data.id)
      } else {
          // 重新加载列表后，手动触发选中第一行
          if (list.value.length > 0) {
              handleRowClick(list.value[0])
          }
      }
    } else {
      ElMessage.error(res.msg || '生成失败')
    }
  } catch (e) {
    ElMessage.error(e.message || '生成失败')
  } finally {
    generating.value = false
  }
}

onMounted(async () => {
  await loadReports()
})

// 监听窗口大小变化调整图表
window.addEventListener('resize', () => {
    pieChartInstance && pieChartInstance.resize()
    radarChartInstance && radarChartInstance.resize()
    lineChartInstance && lineChartInstance.resize()
})

onUnmounted(() => {
  if (pieChartInstance) pieChartInstance.dispose()
  if (radarChartInstance) radarChartInstance.dispose()
  if (lineChartInstance) lineChartInstance.dispose()
})
</script>

<style scoped>
.report-dashboard {
  display: flex;
  gap: 20px;
  height: calc(100vh - 100px);
  max-width: 1200px;
  margin: 0 auto;
}

/* 侧边栏样式 */
.sidebar {
  width: 300px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
}

.sidebar-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  border-radius: 12px;
}

.sidebar-card :deep(.el-card__body) {
  flex: 1;
  padding: 10px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-weight: 600;
  font-size: 16px;
}

.filter-group {
  display: flex;
  gap: 5px;
}

.generate-box {
  display: flex;
  gap: 5px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 10px;
}

.gen-btn {
  flex: 1;
}

.report-list {
  flex: 1;
  overflow-y: auto;
  padding-right: 5px;
}

.empty-list {
  text-align: center;
  color: #909399;
  padding: 30px 0;
}

.report-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 15px;
  border-radius: 8px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid transparent;
}

.report-item:hover {
  background: #f5f7fa;
}

.report-item.active {
  background: var(--el-color-primary-light-9);
  border-color: var(--el-color-primary-light-5);
}

.item-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.item-title {
  font-weight: 500;
  color: #303133;
}

.item-date {
  font-size: 12px;
  color: #909399;
}

.delete-btn {
  opacity: 0;
  transition: opacity 0.3s;
}

.report-item:hover .delete-btn {
  opacity: 1;
}

/* 主内容区样式 */
.main-content {
  flex: 1;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  overflow-y: auto;
  position: relative;
}

.report-cover {
  position: relative;
  height: 240px;
  overflow: hidden;
  border-radius: 12px 12px 0 0;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-bg {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
  z-index: 1;
}

.cover-content {
  position: relative;
  z-index: 2;
  text-align: center;
  padding: 0 40px;
}

.report-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 15px 0;
  text-shadow: 0 2px 4px rgba(0,0,0,0.2);
}

.report-summary {
  font-size: 16px;
  line-height: 1.6;
  opacity: 0.9;
  margin-bottom: 20px;
  max-width: 600px;
}

.report-meta {
  font-size: 12px;
  opacity: 0.7;
}

.report-sections {
  padding: 30px;
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.section-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
  border: 1px solid #ebeef5;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px 0;
}

/* 概览卡片 */
.overview-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.stat-box {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 20px;
  border-radius: 10px;
  color: #fff;
}

.stat-box.book-bg { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.stat-box.film-bg { background: linear-gradient(135deg, #ff0844 0%, #ffb199 100%); }
.stat-box.music-bg { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

.stat-icon {
  font-size: 36px;
  opacity: 0.8;
}

.stat-data {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}

/* 图表区 */
.charts-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  background: transparent;
  box-shadow: none;
  border: none;
  padding: 0;
}

.chart-container {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
  border: 1px solid #ebeef5;
}

.echart-box {
  height: 300px;
  width: 100%;
}

.echart-box-large {
  height: 350px;
  width: 100%;
}

/* 最爱榜单 */
.favorites-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.fav-column {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 15px;
}

.fav-title {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #303133;
  text-align: center;
}

.fav-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.fav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  background: #fff;
  padding: 10px;
  border-radius: 6px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.02);
}

.rank {
  font-size: 14px;
  font-weight: bold;
  color: #909399;
  width: 20px;
  text-align: center;
}

.rank-1 { color: #f56c6c; font-size: 18px; }
.rank-2 { color: #e6a23c; font-size: 16px; }
.rank-3 { color: #67c23a; }

.fav-info {
  flex: 1;
  overflow: hidden;
}

.fav-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.fav-count {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

/* 空状态 */
.empty-state {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #606266;
}

.empty-state h2 {
  margin: 20px 0 10px;
  color: #303133;
}

.empty-state p {
  color: #909399;
}

/* 自定义滚动条 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 3px;
}
::-webkit-scrollbar-track {
  background: transparent;
}
</style>
