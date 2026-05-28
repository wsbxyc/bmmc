<!-- src/views/Login.vue -->
<template>
  <div class="auth-wrapper">
    <el-card class="auth-card">
      <h2 class="title">用户登录</h2>
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="80px"
      >
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            placeholder="请输入密码"
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="userStore.loading"
            style="width: 100%"
            @click="onSubmit"
          >
            登录
          </el-button>
        </el-form-item>

        <el-form-item>
          <span>还没有账号？</span>
          <el-link type="primary" @click="$router.push('/register')">
            去注册
          </el-link>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const router = useRouter()
const route = useRoute()

const formRef = ref(null)
const form = reactive({
  email: '',
  password: ''
})

const rules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const onSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await userStore.login({
        email: form.email,
        password: form.password
      })
      ElMessage.success('登录成功')
      const redirect = route.query.redirect || '/'
      router.push(redirect)
    } catch (e) {
      ElMessage.error(e.message || '登录失败')
    }
  })
}
</script>

<style scoped>
.auth-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: calc(100dvh - 64px);
  padding: 18px;
}

.auth-card {
  width: 420px;
  border-radius: 14px;
  border: 1px solid #e8edf6;
  box-shadow: 0 16px 36px rgba(40, 58, 108, 0.12);
}

.title {
  text-align: center;
  margin-bottom: 16px;
  font-size: 24px;
  font-weight: 700;
  color: #203055;
}
</style>
