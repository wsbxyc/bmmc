<template>
  <div class="user-manage-container">
    <el-card>
      <div class="filter-container">
        <el-input 
          v-model="queryParams.keyword" 
          placeholder="搜索用户名" 
          class="filter-item" 
          style="width: 200px;" 
          clearable 
          @keyup.enter="handleFilter"
        />
        <el-button type="primary" class="filter-item" @click="handleFilter">搜索</el-button>
      </div>

      <el-table :data="list" v-loading="loading" border style="width: 100%;">
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="username" label="用户名" width="150" align="center" />
        <el-table-column prop="email" label="邮箱" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'success' : 'danger'">
              {{ scope.row.status === 0 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="禁用结束时间" width="180" align="center">
          <template #default="scope">
            {{ scope.row.disableEndTime ? formatDate(scope.row.disableEndTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="违规次数" width="100" align="center" prop="violateCount" />
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === 0" 
              type="danger" 
              size="small" 
              @click="handleBan(scope.row, 1)"
            >禁用</el-button>
            <el-button 
              v-else 
              type="success" 
              size="small" 
              @click="handleBan(scope.row, 0)"
            >解禁</el-button>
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
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/services/request'
import dayjs from 'dayjs'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

const getList = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/users', { params: queryParams })
    if (res.code === 1) {
      list.value = res.data.list
      total.value = res.data.total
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

const handleBan = (row, type) => {
  const actionText = type === 1 ? '禁用' : '解禁'
  ElMessageBox.confirm(`确定要${actionText}用户 "${row.username}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: type === 1 ? 'warning' : 'info'
  }).then(async () => {
    try {
      const res = await request.put('/admin/user/ban', null, {
        params: { userId: row.id, type }
      })
      if (res.code === 1) {
        ElMessage.success(`${actionText}成功`)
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
.user-manage-container {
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
</style>
