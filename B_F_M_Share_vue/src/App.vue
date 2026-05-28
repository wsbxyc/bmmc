<!-- src/App.vue -->
<template>
  <el-config-provider>
    <div class="app-layout">
      <!-- 只有非后台页面才显示 App 的头部 -->
      <el-header class="app-header" v-if="!route.path.startsWith('/admin')">
        <div class="left">
          <div class="logo" @click="$router.push('/')">
            书影音足迹
          </div>
          <el-menu
            mode="horizontal"
            :default-active="activeMenu"
            class="nav-menu"
            :ellipsis="false"
          >
            <el-menu-item index="/" @click="$router.push('/')">首页</el-menu-item>
            <el-menu-item index="/moments" @click="$router.push('/moments')">动态广场</el-menu-item>
            <el-menu-item index="/books" @click="$router.push('/books')">图书</el-menu-item>
            <el-menu-item index="/movies" @click="$router.push('/movies')">电影</el-menu-item>
            <el-menu-item index="/music" @click="$router.push('/music')">音乐</el-menu-item>
            <el-menu-item index="/reports" @click="$router.push('/reports')">月度报告</el-menu-item>
            <el-menu-item index="/chat" @click="$router.push('/chat')">好友聊天</el-menu-item>
            <el-menu-item
              v-if="userStore.userInfo?.isAdmin"
              index="/admin"
              @click="$router.push('/admin')"
            >
              管理后台
            </el-menu-item>
          </el-menu>
        </div>

        <div class="center">
          <el-autocomplete
            v-model="searchKeyword"
            :fetch-suggestions="querySearch"
            placeholder="搜索动态 / 用户 / 书 / 影 / 音"
            clearable
            @select="handleSelectSuggest"
            @keyup.enter="handleSearch"  
            @focus="openSearchDashboard"
            style="width: 360px"
          >
            <template #suffix>
              <el-icon @click.stop="handleSearch" class="search-icon">
                <Search />
              </el-icon>
            </template>
          </el-autocomplete>
        </div>

        <div class="right user-section">
          <template v-if="userStore.isLoggedIn">
            <el-button text @click="$router.push('/my-interactions')">
              我的互动
            </el-button>
            <el-dropdown>
              <span class="el-dropdown-link">
                <el-avatar
                  :size="36"
                  :src="userStore.userInfo?.avatar"
                  class="avatar"
                >
                  {{ userStore.userInfo?.username?.[0] || '用' }}
                </el-avatar>
                <span class="username">
                  {{ userStore.userInfo?.username || '未命名用户' }}
                </span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="$router.push('/profile')">
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" size="small" @click="$router.push('/login')">
              登录
            </el-button>
            <el-button size="small" @click="$router.push('/register')">
              注册
            </el-button>
          </template>
        </div>
      </el-header>

      <!-- 如果是后台路由，直接渲染 router-view，不包裹在 App 的布局容器中 -->
      <router-view v-if="route.path.startsWith('/admin')" />
      
      <!-- 非后台路由，使用 App 的主体布局 -->
      <el-main class="app-main" v-else>
        <router-view />
      </el-main>
    </div>
  </el-config-provider>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox, ElMessage } from 'element-plus'
import { getAutocomplete } from '@/api/search'
import { Search } from '@element-plus/icons-vue'

const userStore = useUserStore()
const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/moments')) return '/moments'
  if (path.startsWith('/books')) return '/books'
  if (path.startsWith('/movies')) return '/movies'
  if (path.startsWith('/music')) return '/music'
  if (path.startsWith('/reports')) return '/reports'
  if (path.startsWith('/chat')) return '/chat'
  if (path.startsWith('/admin')) return '/admin'
  return '/'
})

const searchKeyword = ref('')

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确认退出登录吗？', '提示', { type: 'warning' })
    await userStore.doLogout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch (e) {}
}

// 自动补全
const querySearch = async (queryString, cb) => {
  if (!queryString) {
    cb([])
    return
  }
  if (!userStore.isLoggedIn) {
    cb([])
    return
  }
  try {
    const res = await getAutocomplete({ keyword: queryString })
    const suggestions = res.data || []
    cb(suggestions.map((item) => ({ value: item })))
  } catch (e) {
    cb([])
  }
}

const handleSearch = () => {
  if (!searchKeyword.value.trim()) return
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再使用搜索功能')
    router.push({ path: '/login', query: { redirect: '/search' } })
    return
  }
  router.push({ path: '/search', query: { keyword: searchKeyword.value.trim() } })
}

const handleSelectSuggest = (item) => {
  searchKeyword.value = item.value
  handleSearch()
}

const openSearchDashboard = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再使用搜索功能')
    router.push({ path: '/login', query: { redirect: '/search' } })
    return
  }
  // 跳到搜索仪表盘（无关键字）
  router.push({ path: '/search' })
}
</script>

<style scoped>
.app-layout {
  min-height: 100dvh;
  background-color: var(--bg-page);
  display: flex;
  flex-direction: column;
}

/* 移除全局的 .app-layout :deep(.el-container) 样式，避免干扰后台布局 */
/* 如果需要针对前台页面设置样式，可以使用专门的类名 */

.app-header {
  height: 64px;
  background-color: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--border-color-light);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  position: sticky;
  top: 0;
  z-index: 1000;
  box-shadow: 0 4px 20px rgba(79, 123, 255, 0.05);
}

.left {
  display: flex;
  align-items: center;
  gap: 24px;
}

.logo {
  font-size: 20px;
  font-weight: 900;
  color: var(--color-primary);
  cursor: pointer;
  letter-spacing: 1px;
  background: linear-gradient(135deg, var(--color-primary) 0%, #3F6AF2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  white-space: nowrap;
}

.nav-menu {
  background: transparent;
  border-bottom: none;
}

.nav-menu :deep(.el-menu-item) {
  height: 64px;
  line-height: 64px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-regular);
  transition: var(--transition-base);
  border-bottom: 2px solid transparent !important;
}

.nav-menu :deep(.el-menu-item:hover) {
  color: var(--color-primary) !important;
  background: transparent !important;
}

.nav-menu :deep(.el-menu-item.is-active) {
  color: var(--color-primary) !important;
  border-bottom-color: var(--color-primary) !important;
  background: transparent !important;
}

.center {
  flex: 1;
  display: flex;
  justify-content: center;
  padding: 0 24px;
}

.center :deep(.el-input__wrapper) {
  background-color: var(--border-color-light);
  border: none;
  box-shadow: none !important;
  border-radius: 12px;
  padding: 0 16px;
  transition: var(--transition-base);
}

.center :deep(.el-input__wrapper.is-focus) {
  background-color: #ffffff;
  box-shadow: 0 0 0 1px var(--color-primary) inset !important;
}

.search-icon {
  cursor: pointer;
  color: var(--text-secondary);
  font-size: 18px;
}

.search-icon:hover {
  color: var(--color-primary);
}

.right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-section {
  display: flex;
  align-items: center;
}

.el-dropdown-link {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 10px;
  transition: var(--transition-base);
}

.el-dropdown-link:hover {
  background-color: var(--color-primary-light);
}

.avatar {
  border: 2px solid #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.username {
  font-size: 14px;
  font-weight: 700;
  color: var(--text-main);
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.app-main {
  padding: 24px;
  width: 100%;
  max-width: 1380px;
  margin: 0 auto;
  flex: 1 1 auto;
  min-height: 0;
}

@media (max-width: 1200px) {
  .center :deep(.el-autocomplete) { width: 300px !important; }
}

@media (max-width: 1024px) {
  .logo { font-size: 18px; }
  .center { display: none; }
  .app-header { padding: 0 16px; }
}

@media (max-width: 768px) {
  .nav-menu { display: none; }
  .app-main { padding: 16px; }
}
</style>
