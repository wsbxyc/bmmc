<!-- src/views/Register.vue -->
<template>
  <div class="auth-wrapper">
    <el-card class="auth-card">
      <h2 class="title">用户注册</h2>
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>

        <el-form-item label="验证码" prop="emailCode">
          <el-input v-model="form.emailCode" placeholder="请输入邮箱验证码" />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="codeLoading"
            @click="handleSendCode"
          >
            发送验证码
          </el-button>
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
            style="width: 100%"
            :loading="submitLoading"
            @click="onSubmit"
          >
            注册
          </el-button>
        </el-form-item>

        <el-form-item>
          <span>已有账号？</span>
          <el-link type="primary" @click="$router.push('/login')">
            去登录
          </el-link>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register, sendRegisterCode } from '@/api/user'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)

const form = reactive({
  username: '',
  email: '',
  emailCode: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }],
  emailCode: [{ required: true, message: '请输入邮箱验证码', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const codeLoading = ref(false)
const submitLoading = ref(false)

const handleSendCode = async () => {
  if (!form.email) {
    ElMessage.warning('请先输入邮箱')
    return
  }
  codeLoading.value = true
  try {
    await sendRegisterCode({
      email: form.email,
      codeType: 0
    })
    ElMessage.success('验证码已发送，请查收邮箱')
  } catch (e) {
    ElMessage.error(e.message || '发送验证码失败')
  } finally {
    codeLoading.value = false
  }
}

const onSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const res = await register({ ...form })
      const data = res.data || {}
      // 注册接口根据文档返回 UserInfoVO，包含 token
      if (data.token) {
        userStore.setToken(data.token)
      }
      userStore.setUserInfo(data)
      ElMessage.success('注册成功，已自动登录')
      router.push('/')
    } catch (e) {
      ElMessage.error(e.message || '注册失败')
    } finally {
      submitLoading.value = false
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
