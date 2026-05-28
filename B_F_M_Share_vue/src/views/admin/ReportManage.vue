<template>
  <div class="report-manage-container">
    <el-card>
      <div class="filter-container">
        <el-select v-model="queryParams.status" placeholder="审核状态" clearable class="filter-item" @change="handleFilter">
          <el-option label="待审核" :value="0" />
          <el-option label="违规" :value="1" />
          <el-option label="驳回" :value="2" />
        </el-select>
        <el-button type="primary" class="filter-item" @click="handleFilter">搜索</el-button>
      </div>

      <el-table :data="list" v-loading="loading" border style="width: 100%;" :empty-text="loading ? '加载中...' : '暂无数据'">
        <el-table-column label="ID" width="90" align="center">
          <template #default="scope">
            {{ scope.row.reportId || scope.row.id || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="举报人ID" width="110" align="center">
          <template #default="scope">
            {{ scope.row.reportUserId || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="目标ID" width="110" align="center">
          <template #default="scope">
            {{ scope.row.reportedContentId || scope.row.targetId || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="目标类型" width="90" align="center">
          <template #default="scope">
            <span v-if="scope.row.targetType === 1">动态</span>
            <span v-else-if="scope.row.targetType === 2">评论</span>
            <span v-else-if="scope.row.targetType === 3">用户</span>
            <span v-else>未知</span>
          </template>
        </el-table-column>
        <el-table-column label="被举报内容预览" min-width="240" show-overflow-tooltip>
          <template #default="scope">
            {{ getContentPreview(scope.row) }}
          </template>
        </el-table-column>
        <el-table-column prop="reportContent" label="举报理由" show-overflow-tooltip />
        <el-table-column label="举报时间" width="180" align="center">
          <template #default="scope">
            {{ formatDate(scope.row.reportTime) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.auditStatus === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="scope.row.auditStatus === 1" type="danger">违规</el-tag>
            <el-tag v-else-if="scope.row.auditStatus === 2" type="info">驳回</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="scope">
            <div class="action-group">
              <el-button type="primary" size="small" @click="openDetail(scope.row)">查看详情</el-button>
              <el-button v-if="scope.row.auditStatus === 0" type="danger" size="small" @click="handleAudit(scope.row, 1)">违规</el-button>
              <el-button v-if="scope.row.auditStatus === 0" type="info" size="small" @click="handleAudit(scope.row, 2)">驳回</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          layout="total, prev, pager, next, jumper"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>

  <el-drawer v-model="detailVisible" title="举报详情" size="520px">
    <div v-if="detailReport" class="detail-content">
      <div class="detail-row"><span class="label">举报ID：</span>{{ detailReport.reportId || detailReport.id || '-' }}</div>
      <div class="detail-row"><span class="label">举报人ID：</span>{{ detailReport.reportUserId || '-' }}</div>
      <div class="detail-row"><span class="label">目标类型：</span>{{ getTypeName(detailReport.targetType || detailReport.contentType) }}</div>
      <div class="detail-row"><span class="label">目标ID：</span>{{ detailReport.targetId || detailReport.reportedContentId || '-' }}</div>
      <div class="detail-row"><span class="label">举报理由：</span>{{ detailReport.reportContent || '-' }}</div>
      <div class="detail-row"><span class="label">举报时间：</span>{{ formatDate(detailReport.reportTime) }}</div>
      <div class="detail-row">
        <span class="label">被举报内容：</span>
        <div class="content-box">{{ detailReport.targetContent || detailReport.content || '-' }}</div>
      </div>
      <div class="detail-row">
        <span class="label">状态：</span>
        <el-tag v-if="detailReport.auditStatus === 0" type="warning">待审核</el-tag>
        <el-tag v-else-if="detailReport.auditStatus === 1" type="danger">违规</el-tag>
        <el-tag v-else-if="detailReport.auditStatus === 2" type="info">驳回</el-tag>
      </div>
      <div class="drawer-actions">
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button v-if="detailReport?.auditStatus === 0" type="danger" @click="handleAudit(detailReport, 1)">违规</el-button>
        <el-button v-if="detailReport?.auditStatus === 0" type="info" @click="handleAudit(detailReport, 2)">驳回</el-button>
      </div>
    </div>
  </el-drawer>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/services/request'

// 引入API接口
const getMomentDetail = (id) => request.get(`/admin/moment/${id}`)
const getCommentDetail = (id) => request.get(`/admin/comment/${id}`)
const getUserDetail = (id) => request.get(`/admin/user/${id}`)

const list = ref([])
const total = ref(0)
const loading = ref(false)
const detailVisible = ref(false)
const detailReport = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: 0 // 默认看待审核
})

const getList = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/reports', { params: queryParams })
    if (res.code === 1) {
      list.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleFilter = () => {
  queryParams.pageNum = 1
  getList()
}

const handlePageChange = (val) => {
  queryParams.pageNum = val
  getList()
}

const getTypeName = (type) => {
  if (type === 1) return '动态'
  if (type === 2) return '评论'
  if (type === 3) return '用户'
  return '未知'
}

const getContentPreview = (row) => {
  if (!row) return '-'
  const content = row.targetContent || row.content
  if (content) {
    return content.length > 40 ? content.slice(0, 40) + '...' : content
  }
  if (row.targetType === 3) return `用户ID：${row.targetId}`
  if (row.reportedUserName) return `用户：${row.reportedUserName}`
  return '-'
}

const openDetail = async (row) => {
  detailReport.value = { ...row }
  detailVisible.value = true
  
  // 如果没有内容，尝试异步获取
  if (!row.targetContent && !row.content) {
    const targetId = row.targetId || row.reportedContentId
    const targetType = row.targetType || row.contentType
    
    if (targetType === 1) { // 动态
      try {
        // 这里假设有获取动态详情的接口，如果没有则需要后端补充
        // const res = await request.get(`/admin/moment/${targetId}`)
        // if (res.code === 1) detailReport.value.targetContent = res.data.content
      } catch (e) {}
    } else if (targetType === 2) { // 评论
      try {
         // const res = await request.get(`/admin/comment/${targetId}`)
         // if (res.code === 1) detailReport.value.targetContent = res.data.content
      } catch (e) {}
    } else if (targetType === 3) { // 用户
      try {
         const res = await request.get(`/admin/user/${targetId}`)
         if (res.code === 1) detailReport.value.targetContent = `用户：${res.data.username}`
      } catch (e) {}
    }
  }
}

const handleAudit = (row, status) => {
  let confirmMessage = ''
  if (status === 1) {
    if (row.targetType === 3) {
      confirmMessage = '是否要禁用该用户？'
    } else if (row.targetType === 2) {
      confirmMessage = '是否要删除该评论？'
    } else if (row.targetType === 1) {
      confirmMessage = '是否要删除该动态？'
    } else {
      confirmMessage = '确定要标记为违规吗？'
    }
  } else {
    confirmMessage = '确定要驳回该举报吗？'
  }
  
  ElMessageBox.confirm(confirmMessage, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: status === 1 ? 'warning' : 'info'
  }).then(async () => {
    try {
      const res = await request.put('/admin/report/audit', null, {
        params: { reportId: row.reportId || row.id, status }
      })
      if (res.code === 1) {
        ElMessage.success('审核完成')
        detailVisible.value = false
        getList()
      }
    } catch (error) {
      console.error(error)
    }
  })
}

const formatDate = (dateArr) => {
  if (!dateArr || !Array.isArray(dateArr)) return '-'
  const [year, month, day, hour, minute, second] = dateArr
  const pad = (n) => (n < 10 ? '0' + n : n)
  return `${year}-${pad(month)}-${pad(day)} ${pad(hour)}:${pad(minute)}:${pad(second)}`
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.report-manage-container {
  padding: 4px;
}
.filter-container {
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}
.filter-item {
  margin-right: 0;
}
.pagination-container {
  margin-top: 14px;
  text-align: right;
}
.action-group {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}
.detail-content {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.detail-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  line-height: 1.6;
}
.detail-row .label {
  min-width: 88px;
  color: #909399;
}
.content-box {
  flex: 1;
  background: #f5f7fa;
  border-radius: 6px;
  padding: 8px 10px;
  color: #606266;
  white-space: pre-wrap;
}
.drawer-actions {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
