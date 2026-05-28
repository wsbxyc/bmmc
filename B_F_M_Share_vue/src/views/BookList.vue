<!-- src/views/BookList.vue -->
<template>
  <div class="book-list">
    <el-row :gutter="16">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <h2>图书榜单</h2>
              <div class="header-actions">
                <el-input
                  v-model="searchCategory"
                  placeholder="按分类搜索（如：文学）"
                  clearable
                  style="width: 200px; margin-right: 16px"
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                >
                  <template #append>
                    <el-button @click="handleSearch">搜索</el-button>
                  </template>
                </el-input>
                <el-radio-group v-model="chartType" @change="loadBooks">
                  <el-radio-button label="high">高分图书</el-radio-button>
                  <el-radio-button label="recommend">推荐书籍</el-radio-button>
                </el-radio-group>
              </div>
            </div>
          </template>

          <el-row :gutter="20">
            <el-col
              v-for="book in bookList"
              :key="book.id"
              :xs="24"
              :sm="12"
              :md="8"
              :lg="6"
              style="margin-bottom: 20px"
            >
              <el-card class="book-card" :body-style="{ padding: '0' }" shadow="hover">
                <div class="book-cover-wrapper" @click="viewBookDetail(book.id)">
                  <el-image
                    :src="book.coverUrl"
                    class="book-cover"
                    fit="cover"
                  >
                    <template #error>
                      <div class="image-placeholder">📖</div>
                    </template>
                  </el-image>
                </div>
                <div class="book-info">
                  <h3 class="book-title" :title="book.bookName">{{ book.bookName }}</h3>
                  <p class="book-author">作者：{{ book.author }}</p>
                  <div class="book-rating">
                    <el-rate
                      :model-value="(book.averageScore || 0) / 2"
                      disabled
                      allow-half
                      text-color="#ff9900"
                    />
                    <span class="rating-text">
                      {{ (book.averageScore || 0).toFixed(1) }} 分
                    </span>
                  </div>
                  <div class="book-meta">
                    <span>{{ book.publishDate }}</span>
                    <span v-if="book.publisher"> · {{ book.publisher }}</span>
                  </div>
                  <div class="book-actions">
                    <el-button
                      type="primary"
                      size="small"
                      @click="viewBookDetail(book.id)"
                    >
                      查看详情
                    </el-button>
                    <el-button size="small" @click="addToReadList(book)">
                      想读
                    </el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <div class="pagination">
            <el-pagination
              v-model:current-page="pageNum"
              v-model:page-size="pageSize"
              :page-sizes="[12, 24, 36, 48]"
              :total="total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadBooks"
              @current-change="loadBooks"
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
import { getBookChart, getBooksByCategory } from '@/api/book'

const router = useRouter()

// 榜单类型：high-高分图书，recommend-推荐书籍
const chartType = ref(localStorage.getItem('bookChartType') || 'high')

// 监听榜单类型变化，保存到本地存储
watch(chartType, (newValue) => {
  localStorage.setItem('bookChartType', newValue)
})

// 搜索分类
const searchCategory = ref('')
const isSearching = ref(false)

// 分页参数
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

// 图书列表数据
const bookList = ref([])

// 加载图书列表
const loadBooks = async () => {
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    
    let res
    if (isSearching.value && searchCategory.value) {
      // 如果处于搜索状态且有关键词，调用分类搜索接口
      res = await getBooksByCategory(searchCategory.value, params)
    } else {
      // 否则调用榜单接口
      res = await getBookChart(chartType.value, params)
    }
    
    const data = res.data || {}
    bookList.value = data.list || data.records || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error(error.message || '加载图书列表失败')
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
  loadBooks()
}

// 查看图书详情
const viewBookDetail = (id) => {
  router.push(`/books/${id}`)
}

// 添加到想读列表（预留功能）
const addToReadList = (book) => {
  ElMessage.success(`已将《${book.bookName}》添加到想读列表`)
}

// 初始化加载
onMounted(() => {
  loadBooks()
})
</script>

<style scoped>
.book-list {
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

.book-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  border-radius: var(--radius-lg);
  overflow: hidden;
  border: 1px solid var(--border-color-light);
  transition: var(--transition-base);
}

.book-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary-light-2);
}

.book-cover-wrapper {
  width: 100%;
  height: 220px;
  background-color: var(--color-primary-light);
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
  cursor: pointer;
  position: relative;
}

.book-cover-wrapper::after {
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

.book-cover-wrapper:hover::after {
  opacity: 1;
}

.book-cover {
  height: 90%;
  width: auto;
  border-radius: 4px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.image-placeholder {
  font-size: 48px;
}

.book-info {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.book-title {
  margin: 0 0 6px 0;
  font-size: 17px;
  font-weight: 700;
  color: var(--text-main);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.book-author {
  margin: 0 0 10px 0;
  font-size: 13px;
  color: var(--text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.book-rating {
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

.book-meta {
  font-size: 12px;
  color: var(--text-secondary);
  margin-bottom: 16px;
  opacity: 0.8;
}

.book-actions {
  display: flex;
  gap: 10px;
  margin-top: auto;
}

.book-actions .el-button {
  flex: 1;
}

.pagination {
  margin-top: 32px;
  display: flex;
  justify-content: center;
}
</style>
