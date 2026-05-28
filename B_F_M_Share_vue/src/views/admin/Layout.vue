<template>
  <div class="admin-layout-wrapper">
    <el-container class="layout-container">
      <el-aside width="200px" class="admin-aside">
        <div class="logo">
          <span>书影音后台</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="admin-menu"
          router
        >
          <el-menu-item index="/admin/dashboard">
            <el-icon><DataBoard /></el-icon>
            <span>首页统计</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          
          <el-sub-menu index="resources">
            <template #title>
              <el-icon><Notebook /></el-icon>
              <span>资源管理</span>
            </template>
            <el-menu-item index="/admin/books">图书管理</el-menu-item>
            <el-menu-item index="/admin/films">电影管理</el-menu-item>
            <el-menu-item index="/admin/musics">音乐管理</el-menu-item>
          </el-sub-menu>

          <el-menu-item index="/admin/monthly-reports">
            <el-icon><TrendCharts /></el-icon>
            <span>月度报告管理</span>
          </el-menu-item>

          <el-menu-item index="/admin/reports">
            <el-icon><Warning /></el-icon>
            <span>举报管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/audits">
            <el-icon><Collection /></el-icon>
            <span>审核管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <el-container class="main-container">
        <el-header class="admin-header">
          <div class="header-left">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item>{{ currentRouteName }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <span class="el-dropdown-link">
                {{ adminName }}
                <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <el-main class="admin-main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { DataBoard, User, Collection, Warning, ArrowDown, Notebook, TrendCharts } from '@element-plus/icons-vue'
import request from '@/services/request'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => route.path)
const currentRouteName = computed(() => route.meta.title || '')
const adminName = ref('管理员')

onMounted(() => {
  const adminInfo = JSON.parse(localStorage.getItem('adminInfo') || '{}')
  if (adminInfo.username) {
    adminName.value = adminInfo.username
  }
})

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      logout()
    }).catch(() => {})
  }
}

const logout = async () => {
  try {
    await request.post('/admin/logout')
    localStorage.removeItem('adminToken')
    localStorage.removeItem('adminInfo')
    ElMessage.success('退出成功')
    router.push('/admin/login')
  } catch (error) {
    console.error(error)
  }
}
</script>

<style scoped>
.admin-layout-wrapper {
  position: absolute;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background-color: var(--bg-page);
  overflow: hidden;
}

.layout-container {
  width: 100%;
  height: 100%;
  display: flex;
}

.admin-aside {
  background-color: #ffffff;
  border-right: 1px solid var(--border-color-light);
  box-shadow: 4px 0 24px rgba(0, 0, 0, 0.02);
  z-index: 10;
  transition: var(--transition-base);
  display: flex;
  flex-direction: column;
  height: 100%;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 20px;
  background: linear-gradient(135deg, var(--color-primary) 0%, #3F6AF2 100%);
  flex-shrink: 0;
}

.logo span {
  font-size: 18px;
  font-weight: 800;
  color: #ffffff;
  letter-spacing: 1px;
}

.admin-menu {
  border-right: none;
  padding: 12px;
  flex: 1;
  overflow-y: auto;
}

.admin-menu :deep(.el-menu-item) {
  height: 50px;
  line-height: 50px;
  margin-bottom: 8px;
  border-radius: 12px;
  color: var(--text-regular);
  transition: var(--transition-base);
}

.admin-menu :deep(.el-menu-item:hover) {
  background-color: var(--color-primary-light);
  color: var(--color-primary);
}

.admin-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, var(--color-primary) 0%, #6389ff 100%) !important;
  color: #ffffff !important;
  box-shadow: 0 4px 12px rgba(79, 123, 255, 0.3);
}

.admin-menu :deep(.el-icon) {
  font-size: 18px;
  margin-right: 12px;
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
}

.admin-header {
  background-color: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--border-color-light);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 64px;
  flex-shrink: 0;
}

.header-left :deep(.el-breadcrumb__inner) {
  color: var(--text-secondary);
  font-weight: 500;
}

.header-left :deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: var(--text-main);
  font-weight: 700;
}

.header-right {
  display: flex;
  align-items: center;
}

.el-dropdown-link {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: var(--text-main);
  font-weight: 600;
  padding: 8px 12px;
  border-radius: 10px;
  transition: var(--transition-base);
}

.el-dropdown-link:hover {
  background-color: var(--color-info-light);
}

.admin-main {
  padding: 24px;
  background-color: var(--bg-page);
  flex: 1;
  overflow-y: auto;
}

:deep(.el-card) {
  border-radius: 16px;
  border: none;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.04);
}
</style>