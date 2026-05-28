<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon user-icon">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">总用户数</div>
            <div class="stat-value">{{ stats.userCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon moment-icon">
            <el-icon><Collection /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">总动态数</div>
            <div class="stat-value">{{ stats.momentCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon report-icon">
            <el-icon><Warning /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">待处理举报</div>
            <div class="stat-value">{{ stats.reportCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon user-icon">
            <el-icon><Notebook /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">图书总数</div>
            <div class="stat-value">{{ stats.bookCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon moment-icon">
            <el-icon><DataBoard /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">电影总数</div>
            <div class="stat-value">{{ stats.filmCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon report-icon">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">音乐总数</div>
            <div class="stat-value">{{ stats.musicCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon moment-icon">
            <el-icon><Collection /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">待审核数</div>
            <div class="stat-value">{{ stats.auditCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { User, Collection, Warning, Notebook, TrendCharts, DataBoard } from '@element-plus/icons-vue'
import request from '@/services/request'

const stats = ref({})

const loadStats = async () => {
  try {
    const res = await request.get('/admin/stats')
    if (res.code === 1) {
      stats.value = res.data
    }
  } catch (error) {
    console.error('加载统计失败', error)
  }
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.dashboard-container {
  padding: 4px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 18px;
  border-radius: 14px;
}

.stat-icon {
  width: 58px;
  height: 58px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 28px;
  color: #fff;
  margin-right: 16px;
}

.user-icon {
  background: linear-gradient(135deg, #4f7bff, #3f6af2);
}

.moment-icon {
  background: linear-gradient(135deg, #15b79e, #129782);
}

.report-icon {
  background: linear-gradient(135deg, #ff8b3d, #f04438);
}

.stat-info {
  flex: 1;
}

.stat-title {
  font-size: 13px;
  color: #7a8497;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1f2b4d;
  margin-top: 6px;
}
</style>
