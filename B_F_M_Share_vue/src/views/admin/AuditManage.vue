<template>
  <div class="audit-manage-container">
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="内容类型">
          <el-select v-model="queryForm.type" @change="handleTypeChange">
            <el-option label="动态" :value="0" />
            <el-option label="评论" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">刷新</el-button>
          <el-button 
            type="success" 
            :disabled="selectedIds.length === 0" 
            @click="handleBatchAudit(1)"
          >
            批量通过
          </el-button>
          <el-button 
            type="danger" 
            :disabled="selectedIds.length === 0" 
            @click="handleBatchAudit(2)"
          >
            批量驳回
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table 
        v-loading="loading" 
        :data="tableData" 
        border 
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="发布者ID" width="100" />
        <el-table-column prop="content" label="内容" show-overflow-tooltip>
          <template #default="{ row }">
            <div v-html="highlightViolation(row.content, row.violationWords)"></div>
          </template>
        </el-table-column>
        <el-table-column prop="violationWords" label="检测到的违禁词" width="150">
          <template #default="{ row }">
            <el-tag type="danger">{{ row.violationWords }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="handleAudit(row, 1)">通过</el-button>
            <el-button type="danger" size="small" @click="handleAudit(row, 2)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryForm.pageNum"
          v-model:page-size="queryForm.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/services/request'
import dayjs from 'dayjs'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const selectedIds = ref([])

const queryForm = reactive({
  type: 0, // 0=动态, 1=评论
  pageNum: 1,
  pageSize: 10
})

const getAuditList = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/audits', { params: queryForm })
    if (res.code === 1) {
      tableData.value = res.data.list
      total.value = res.data.total
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryForm.pageNum = 1
  getAuditList()
}

const handleTypeChange = () => {
  handleQuery()
}

const handleSelectionChange = (val) => {
  selectedIds.value = val.map(item => item.id)
}

const handleAudit = (row, status) => {
  const actionText = status === 1 ? '通过' : '驳回'
  ElMessageBox.confirm(
    `确定要${actionText}该${queryForm.type === 0 ? '动态' : '评论'}吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: status === 1 ? 'success' : 'warning'
    }
  ).then(async () => {
    try {
      const res = await request.put('/admin/audit', null, {
        params: {
          id: row.id,
          type: queryForm.type,
          status
        }
      })
      if (res.code === 1) {
        ElMessage.success('操作成功')
        getAuditList()
      }
    } catch (error) {
      console.error(error)
    }
  })
}

const handleBatchAudit = (status) => {
  const actionText = status === 1 ? '通过' : '驳回'
  ElMessageBox.confirm(
    `确定要批量${actionText}选中的 ${selectedIds.value.length} 条记录吗？`,
    '批量操作',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: status === 1 ? 'success' : 'warning'
    }
  ).then(async () => {
    try {
      const res = await request.put('/admin/audit/batch', {
        ids: selectedIds.value,
        type: queryForm.type,
        status
      })
      if (res.code === 1) {
        ElMessage.success('批量操作成功')
        selectedIds.value = []
        getAuditList()
      }
    } catch (error) {
      console.error(error)
    }
  })
}

const highlightViolation = (content, words) => {
  if (!content || !words) return content
  const wordList = words.split(',')
  let result = content
  wordList.forEach(word => {
    // 简单的替换高亮
    result = result.replaceAll(word, `<span style="color: red; font-weight: bold;">${word}</span>`)
  })
  return result
}

const formatTime = (dateArr) => {
  if (!dateArr || !Array.isArray(dateArr)) return '-'
  const [year, month, day, hour, minute, second] = dateArr
  const pad = (n) => (n < 10 ? '0' + n : n)
  return `${year}-${pad(month)}-${pad(day)} ${pad(hour)}:${pad(minute)}:${pad(second)}`
}

const handleSizeChange = (val) => {
  queryForm.pageSize = val
  getAuditList()
}

const handleCurrentChange = (val) => {
  queryForm.pageNum = val
  getAuditList()
}

onMounted(() => {
  getAuditList()
})
</script>

<style scoped>
.audit-manage-container {
  padding: 4px;
}
.filter-card {
  margin-bottom: 16px;
}
.pagination-container {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}
</style>
