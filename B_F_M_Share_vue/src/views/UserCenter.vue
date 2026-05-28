<!-- src/views/UserCenter.vue -->
<template>
  <el-card>
      <template #header>个人中心</template>
      <el-form
        :model="form"
        :rules="rules"
        label-width="80px"
        ref="formRef"
      >
        <el-form-item label="头像">
          <el-avatar :size="64" :src="form.avatar">
            {{ form.username?.[0]?.toUpperCase() || '用' }}
          </el-avatar>
          <el-upload
            class="upload-demo ml-3"
            action="/api/common/upload"
            :data="{ type: 'uploads' }"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
            :headers="uploadHeaders"
          >
            <el-button size="small">上传头像</el-button>
          </el-upload>
        </el-form-item>

        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" />
        </el-form-item>
      
      <el-form-item label="粉丝数">
        <el-tag type="success">{{ form.fansCount || 0 }}</el-tag>
      </el-form-item>
      <el-form-item label="公开资料">
        <el-switch 
          v-model="form.profileVisible" 
          :active-value="1" 
          :inactive-value="0"
        />
        <el-button class="ml-3" size="small" @click="savePrivacy">保存</el-button>
      </el-form-item>

        <el-form-item label="邮箱">
          <el-input v-model="form.email" disabled />
          <el-button 
            size="small" 
            class="ml-3" 
            type="primary" 
            link
            @click="openChangePasswordDialog"
          >
            修改密码
          </el-button>
        </el-form-item>

        <!-- 性别选择 - 使用 sex 字段 -->
        <el-form-item label="性别" prop="sex">
          <el-radio-group v-model="form.sex">
            <el-radio :label="0">保密</el-radio>
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="地址">
          <el-input v-model="form.address" />
        </el-form-item>

        <el-form-item label="出生日期">
          <el-date-picker
            v-model="form.birthday"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            value-format="YYYY-MM-DD"
            format="YYYY-MM-DD"
          />
        </el-form-item>

        <el-form-item label="爱好">
          <el-input v-model="form.hobby" type="textarea" :rows="3" />
        </el-form-item>

        <el-form-item label="简介">
          <el-input v-model="form.intro" type="textarea" :rows="3" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">
            保存修改
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
  </el-card>

  <!-- 修改密码对话框 -->
  <el-dialog
    v-model="passwordDialogVisible"
    title="修改密码"
    width="400px"
    @close="resetPasswordForm"
  >
    <el-form
      :model="passwordForm"
      :rules="passwordRules"
      ref="passwordFormRef"
      label-width="80px"
    >
      <el-form-item label="邮箱">
        <el-input v-model="passwordForm.email" disabled />
      </el-form-item>
      <el-form-item label="验证码" prop="emailCode">
        <el-input v-model="passwordForm.emailCode" placeholder="请输入验证码" style="width: 200px">
          <template #append>
            <el-button 
              :disabled="codeSending || codeCountdown > 0"
              @click="sendPasswordCode"
            >
              {{ codeCountdown > 0 ? `${codeCountdown}s` : '获取验证码' }}
            </el-button>
          </template>
        </el-input>
      </el-form-item>
      <el-form-item label="新密码" prop="newPassword">
        <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
      </el-form-item>
      <el-form-item label="确认密码" prop="confirmPassword">
        <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="passwordDialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="passwordUpdating" @click="handleUpdatePassword">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserCenterInfo, updateUserInfo, sendUpdatePwdCode, updatePassword, updateUserPrivacy } from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// 表单相关 - 字段名与后端实体类保持一致
const formRef = ref(null)
const form = reactive({
  id: null,
  username: '',
  email: '',
  avatar: '',
  sex: 0,  // 修改：由 gender 改为 sex，默认0为保密
  address: '',
  birthday: '',  // LocalDate 类型，格式化为 YYYY-MM-DD
  hobby: '',
  intro: '',
  // 以下字段可能不需要在表单中显示，但保留以便完整接收数据
  fansCount: 0,
  userType: 0,
  status: 0,
  violateCount: 0
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度应在2-20个字符之间', trigger: 'blur' }
  ],
  sex: [  // 修改：由 gender 改为 sex
    { required: true, message: '请选择性别', trigger: 'change' }
  ]
}

const saving = ref(false)

// 密码修改相关
const passwordFormRef = ref(null)
const passwordDialogVisible = ref(false)
const codeSending = ref(false)
const codeCountdown = ref(0)
const passwordUpdating = ref(false)

const passwordForm = reactive({
  email: '',
  emailCode: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  emailCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码应为6位数字', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度应在6-20个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 格式化日期（处理 LocalDate）
const formatDate = (dateValue) => {
  if (!dateValue) return ''
  
  console.log('格式化日期 - 输入值:', dateValue, '类型:', typeof dateValue)
  
  // 如果已经是字符串格式 YYYY-MM-DD
  if (typeof dateValue === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(dateValue)) {
    return dateValue
  }
  
  // 处理数组格式 [year, month, day]（可能来自后端）
  if (Array.isArray(dateValue) && dateValue.length === 3) {
    const [year, month, day] = dateValue
    return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
  }
  
  // 处理 LocalDate 对象（如果有特殊格式）
  if (dateValue && typeof dateValue === 'object') {
    if (dateValue.year && dateValue.month && dateValue.day) {
      return `${dateValue.year}-${String(dateValue.month).padStart(2, '0')}-${String(dateValue.day).padStart(2, '0')}`
    }
  }
  
  return ''
}

// 加载用户信息
const loadData = async () => {
  try {
    const res = await getUserCenterInfo()
    console.log('后端返回数据:', res)
    
    const data = res.data || {}
    console.log('原始字段:', Object.keys(data))
    
    // 逐个字段赋值，确保字段名匹配
    form.id = data.id || null
    form.username = data.username || ''
    form.email = data.email || ''
    form.avatar = data.avatar || ''
    form.sex = data.sex !== undefined && data.sex !== null ? Number(data.sex) : 0  // 使用 sex 字段
    form.address = data.address || ''
    
    // 处理生日字段 - LocalDate 可能以不同格式返回
    if (data.birthday) {
      console.log('原始生日值:', data.birthday, '类型:', typeof data.birthday)
      form.birthday = formatDate(data.birthday)
    } else {
      form.birthday = ''
    }
    
    form.hobby = data.hobby || ''
    form.intro = data.intro || ''
    
    // 接收其他字段（可选）
    form.fansCount = data.fansCount || 0
    form.userType = data.userType || 0
    form.status = data.status || 0
    form.violateCount = data.violateCount || 0
    form.profileVisible = data.profileVisible ?? 1
    
    console.log('最终表单数据:', form)
    
    // 同步更新密码表单的邮箱
    passwordForm.email = data.email || ''
  } catch (e) {
    console.error('加载失败:', e)
    ElMessage.error(e.message || '加载个人信息失败')
  }
}

// 保存个人信息
const handleSave = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      // 准备提交的数据 - 使用 sex 字段
      const submitData = {
        id: form.id,
        username: form.username,
        email: form.email,
        avatar: form.avatar,
        sex: Number(form.sex),  // 确保是数字类型
        address: form.address,
        birthday: form.birthday,  // 已经是 YYYY-MM-DD 格式
        hobby: form.hobby,
        intro: form.intro
      }
      
      console.log('提交数据:', submitData)
      
      await updateUserInfo(submitData)
      ElMessage.success('个人信息修改成功')
      await loadData()
      // 更新store中的用户信息
      userStore.setUserInfo(form)
    } catch (e) {
      console.error('保存失败:', e)
      ElMessage.error(e.message || '保存失败')
    } finally {
      saving.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  loadData()
  ElMessage.info('已重置为最新数据')
}

// 头像上传
const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token') || userStore.userInfo?.token
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const beforeAvatarUpload = (rawFile) => {
  if (rawFile.type !== 'image/jpeg' && rawFile.type !== 'image/png') {
    ElMessage.error('头像必须是 JPG 或 PNG 格式!')
    return false
  } else if (rawFile.size / 1024 / 1024 > 2) {
    ElMessage.error('头像大小不能超过 2MB!')
    return false
  }
  return true
}

const handleAvatarSuccess = (response, uploadFile) => {
  // 注意：ResultVO 结构通常是 { code: 1, data: "url", msg: "msg" }
  if (response.code === 1) {
    form.avatar = response.data
    ElMessage.success('头像上传成功，请点击保存修改')
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

// 打开修改密码对话框
const openChangePasswordDialog = () => {
  passwordForm.email = form.email
  passwordDialogVisible.value = true
}

// 发送验证码
const sendPasswordCode = async () => {
  if (!form.email) {
    ElMessage.warning('邮箱不存在')
    return
  }

  codeSending.value = true
  try {
    await sendUpdatePwdCode({ email: form.email })
    ElMessage.success('验证码已发送，请查收邮箱')
    
    // 开始倒计时
    codeCountdown.value = 60
    const timer = setInterval(() => {
      if (codeCountdown.value > 0) {
        codeCountdown.value--
      } else {
        clearInterval(timer)
      }
    }, 1000)
  } catch (e) {
    ElMessage.error(e.message || '验证码发送失败')
  } finally {
    codeSending.value = false
  }
}

// 修改密码
const handleUpdatePassword = async () => {
  passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    passwordUpdating.value = true
    try {
      await updatePassword({
        email: passwordForm.email,
        emailCode: passwordForm.emailCode,
        newPassword: passwordForm.newPassword,
        confirmPassword: passwordForm.confirmPassword
      })
      
      ElMessage.success('密码修改成功，请重新登录')
      passwordDialogVisible.value = false
      
      // 提示用户重新登录
      setTimeout(() => {
        userStore.doLogout()
        window.location.href = '/login'
      }, 1500)
    } catch (e) {
      ElMessage.error(e.message || '密码修改失败')
    } finally {
      passwordUpdating.value = false
    }
  })
}

// 重置密码表单
const resetPasswordForm = () => {
  passwordForm.emailCode = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  codeCountdown.value = 0
}

// 初始化加载数据
onMounted(loadData)

const savePrivacy = async () => {
  try {
    await updateUserPrivacy({ profileVisible: form.profileVisible })
    ElMessage.success('隐私设置已更新')
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  }
}
</script>

<style scoped>
.ml-3 {
  margin-left: 12px;
}

.el-avatar {
  margin-right: 10px;
}

:deep(.el-radio-group) {
  line-height: 32px;
}

:deep(.el-radio) {
  margin-right: 20px;
}
</style>
