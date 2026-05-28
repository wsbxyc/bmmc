<template>
  <div class="user-profile">
    <el-card>
      <template #header>用户信息</template>
      <div class="profile-header">
        <el-avatar :size="64" :src="data.avatar" />
        <div class="meta">
          <div class="username">{{ data.username }}</div>
          <div class="email" v-if="data.email">{{ data.email }}</div>
        </div>
      </div>
      <el-descriptions :column="2" v-if="dataLoaded">
        <el-descriptions-item label="性别">{{ sexText }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ data.address || '-' }}</el-descriptions-item>
        <el-descriptions-item label="生日">{{ formattedBirthday }}</el-descriptions-item>
        <el-descriptions-item label="爱好">{{ data.hobby || '-' }}</el-descriptions-item>
        <el-descriptions-item label="简介">{{ data.intro || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-empty v-else description="该用户未公开详细资料" />
    </el-card>

    <el-card class="moments-card">
      <template #header>用户动态</template>
      <el-skeleton v-if="loading" :rows="4" animated />
      <el-empty v-else-if="moments.length === 0" description="暂无可见动态" />
      <el-timeline v-else>
        <el-timeline-item
          v-for="m in moments"
          :key="m.momentId"
          :timestamp="m.publishTime"
        >
          <div class="moment-item">
            <div class="moment-header">
              <el-avatar :size="32" :src="m.userAvatar" />
              <div class="meta">
                <div class="username">{{ m.username }}</div>
                <div class="visibility">{{ m.visibilityDesc }}</div>
              </div>
              <el-button type="text" size="small" @click="goMomentDetail(m.momentId)">查看详情</el-button>
            </div>
            <div class="content">{{ m.content }}</div>
          </div>
        </el-timeline-item>
      </el-timeline>
      <div class="pagination" v-if="total > query.pageSize">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadMoments"
          @size-change="loadMoments"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref, computed, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getUserProfile } from '@/api/user'
import { getUserMomentList } from '@/api/moment'

const route = useRoute()
const router = useRouter()
const userId = Number(route.params.id)
const data = ref({})
const dataLoaded = ref(false)
const loading = ref(false)
const moments = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })

const sexText = computed(() => {
  if (data.value.sex === 1) return '男'
  if (data.value.sex === 2) return '女'
  return '保密'
})

const formattedBirthday = computed(() => {
  const v = data.value.birthday
  if (!v) return '-'
  if (typeof v === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(v)) return v
  if (Array.isArray(v) && v.length === 3) {
    const [y, m, d] = v
    return `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`
  }
  if (typeof v === 'object' && v.year && v.month && v.day) {
    return `${v.year}-${String(v.month).padStart(2, '0')}-${String(v.day).padStart(2, '0')}`
  }
  return '-'
})

const loadMoments = async () => {
  loading.value = true
  try {
    const res = await getUserMomentList(userId, { ...query })
    const data = res.data || {}
    moments.value = data.list || []
    total.value = data.total || 0
  } catch (e) {
    ElMessage.error(e.message || '加载用户动态失败')
  } finally {
    loading.value = false
  }
}

const goMomentDetail = (id) => {
  router.push(`/moments/${id}`)
}

onMounted(async () => {
  try {
    const res = await getUserProfile(userId)
    data.value = res.data || {}
    dataLoaded.value = !!data.value.email
    await loadMoments()
  } catch (e) {
    ElMessage.error(e.message || '加载用户信息失败')
  }
})
</script>

<style scoped>
.user-profile {
  max-width: 800px;
  margin: 0 auto;
}
.profile-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
.username {
  font-size: 18px;
  font-weight: 600;
}
.email {
  font-size: 13px;
  color: #909399;
}
.moments-card { margin-top: 16px; }
.moment-item { padding: 8px 0; }
.moment-header { display: flex; align-items: center; justify-content: space-between; }
.moment-header .meta { flex: 1; margin-left: 8px; }
.visibility { font-size: 12px; color: #909399; }
.content { margin: 8px 0; }
.pagination { margin-top: 12px; text-align: right; }
</style>
