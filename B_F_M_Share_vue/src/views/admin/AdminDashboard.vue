<!-- src/views/admin/AdminDashboard.vue -->
<template>
  <el-tabs v-model="activeTab">
    <el-tab-pane label="用户管理" name="user">
      <UserManage />
    </el-tab-pane>
    <el-tab-pane label="说说管理" name="moment">
      <MomentManage />
    </el-tab-pane>
    <el-tab-pane label="举报管理" name="report">
      <ReportManage />
    </el-tab-pane>
    <el-tab-pane label="日志管理" name="log">
      <LogManage />
    </el-tab-pane>
    <el-tab-pane label="个人信息" name="profile">
      <AdminProfile />
    </el-tab-pane>
  </el-tabs>
</template>

<script setup>
import { ref } from 'vue'
import UserManage from './UserManage.vue'
import MomentManage from './MomentManage.vue'
import ReportManage from './ReportManage.vue'
import LogManage from './LogManage.vue'
import AdminProfile from './AdminProfile.vue'

const activeTab = ref('user')
</script>