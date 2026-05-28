<template>
  <div class="book-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>图书管理</span>
          <el-button type="primary" @click="handleAdd">新增图书</el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <!-- 目前暂不支持复杂搜索，可预留 -->

      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="封面" width="100">
          <template #default="scope">
            <el-image 
              style="width: 50px; height: 75px" 
              :src="scope.row.coverUrl" 
              fit="cover"
              :preview-src-list="[scope.row.coverUrl]"
              preview-teleported
            />
          </template>
        </el-table-column>
        <el-table-column prop="bookName" label="书名" />
        <el-table-column prop="author" label="作者" />
        <el-table-column prop="publisher" label="出版社" />
        <el-table-column prop="category" label="分类" />
        <el-table-column prop="publishDate" label="出版日期" width="120" />
        <el-table-column prop="pageCount" label="页数" width="80" />
        <el-table-column prop="averageScore" label="评分" width="80" />
        <el-table-column prop="createTime" label="创建时间" :formatter="formatDate" width="180" />
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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

    <!-- 编辑/新增对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增图书' : '编辑图书'"
      width="50%"
    >
      <el-form :model="formData" label-width="100px">
        <el-form-item label="书名" required>
          <el-input v-model="formData.bookName" />
        </el-form-item>
        <el-form-item label="作者" required>
          <el-input v-model="formData.author" />
        </el-form-item>
        <el-form-item label="出版社">
          <el-input v-model="formData.publisher" />
        </el-form-item>
        <el-form-item label="出版日期">
          <el-date-picker
            v-model="formData.publishDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="formData.category" />
        </el-form-item>
        <el-form-item label="ISBN">
          <el-input v-model="formData.isbn" />
        </el-form-item>
        <el-form-item label="页数">
          <el-input-number v-model="formData.pageCount" :min="1" />
        </el-form-item>
        <el-form-item label="封面URL">
          <el-upload
            class="cover-uploader"
            action="/api/common/upload"
            :data="{ type: 'books' }"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
          >
            <img v-if="formData.coverUrl" :src="formData.coverUrl" class="cover-preview" />
            <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <el-input v-model="formData.coverUrl" placeholder="或直接输入URL" style="margin-top: 10px" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="formData.intro" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="榜单类型">
          <el-select v-model="formData.rankType">
            <el-option label="普通" :value="0" />
            <el-option label="高分图书" :value="1" />
            <el-option label="推荐书籍" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { adminGetBooks, adminSaveBook, adminUpdateBook, adminDeleteBook } from '@/api/admin'

const uploadHeaders = computed(() => {
  return {
    'Admin-Token': localStorage.getItem('adminToken')
  }
})

const handleUploadSuccess = (res) => {
  if (res.code === 1) {
    formData.coverUrl = res.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || res.msg || '上传失败')
  }
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
  }
  return isImage
}

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogType = ref('add')
const formData = reactive({})

// 时间格式化
const formatDate = (row, column, cellValue) => {
  if (!cellValue) return '-'
  if (Array.isArray(cellValue)) {
    const [year, month, day, hour, minute, second] = cellValue
    const pad = (n) => (n < 10 ? '0' + n : n)
    return `${year}-${pad(month)}-${pad(day)} ${pad(hour)}:${pad(minute)}:${pad(second)}`
  }
  return cellValue
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await adminGetBooks(queryParams)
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

const handleAdd = () => {
  dialogType.value = 'add'
  Object.keys(formData).forEach(key => delete formData[key])
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogType.value = 'edit'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该图书吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await adminDeleteBook(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error(error)
    }
  })
}

const handleSubmit = async () => {
  try {
    if (dialogType.value === 'add') {
      await adminSaveBook(formData)
      ElMessage.success('新增成功')
    } else {
      await adminUpdateBook(formData)
      ElMessage.success('更新成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error(error)
  }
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
.cover-uploader {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.cover-uploader:hover {
  border-color: var(--el-color-primary);
}

.cover-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 140px;
  text-align: center;
  line-height: 140px;
}

.cover-preview {
  width: 100px;
  height: 140px;
  display: block;
  object-fit: cover;
}
</style>