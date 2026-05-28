<template>
  <div class="report-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>月度报告管理</span>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column label="报告时间" width="120">
          <template #default="scope">
            {{ scope.row.year }}年{{ scope.row.month }}月
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="generateTime" label="生成时间" :formatter="formatDate" width="180" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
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
import { adminGetMonthlyReports, adminDeleteMonthlyReport } from '@/api/admin'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const formatDate = (row, column, cellValue) => {
  if (!cellValue || !Array.isArray(cellValue)) return '-'
  const [year, month, day, hour, minute, second] = cellValue
  const pad = (n) => (n < 10 ? '0' + n : n)
  return `${year}-${pad(month)}-${pad(day)} ${pad(hour)}:${pad(minute)}:${pad(second)}`
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await adminGetMonthlyReports(queryParams)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (val) => {
  queryParams.pageSize = val
  loadData()
}

const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该报告吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await adminDeleteMonthlyReport(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error(error)
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>