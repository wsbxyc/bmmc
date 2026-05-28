<template>
  <div class="admin-login-container">
    <el-card class="login-card">
      <template #header>
        <h2 class="login-title">管理后台登录</h2>
        <p class="login-subtitle">欢迎回来，请输入管理员账号信息</p>
      </template>
      <el-form :model="loginForm" :rules="rules" ref="loginFormRef">
        <el-form-item prop="account">
          <el-input v-model="loginForm.account" placeholder="请输入管理员账号/邮箱" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码" 
            prefix-icon="Lock" 
            show-password 
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import request from '@/services/request'

const router = useRouter()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  account: '',
  password: ''
})

const rules = {
  account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = () => {
  loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await request.post('/admin/login', loginForm)
        if (res.code === 1) {
          ElMessage.success('登录成功')
          // 存储 Token 和管理员信息
          localStorage.setItem('adminToken', res.data.token)
          localStorage.setItem('adminInfo', JSON.stringify(res.data))
          router.push('/admin/dashboard')
        } else {
          ElMessage.error(res.msg || '登录失败')
        }
      } catch (error) {
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.admin-login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(140deg, #f2f7ff 0%, #f7fbff 60%, #faf6ff 100%);
}

.login-card {
  width: 420px;
  border-radius: 16px;
  border: 1px solid #e8edf6;
  box-shadow: 0 16px 42px rgba(50, 74, 126, 0.15);
}

.login-title {
  text-align: center;
  margin: 0 0 8px;
  color: #1f2a44;
  font-weight: 700;
}

.login-subtitle {
  margin: 0;
  text-align: center;
  color: #7a8394;
  font-size: 13px;
}

.login-btn {
  width: 100%;
  height: 40px;
  border-radius: 10px;
  font-weight: 600;
}
</style>
