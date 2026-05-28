<!-- src/views/MyInteractions.vue -->
<template>
  <el-card>
    <template #header>我的互动</template>
    <el-tabs v-model="activeTab">
        <el-tab-pane label="我的兴趣档案" name="interests" />
        <el-tab-pane label="我评论的" name="commented" />
        <el-tab-pane label="我点赞的" name="likes" />
        <el-tab-pane label="我收藏的" name="collects" />
    </el-tabs>

    <div v-if="activeTab === 'interests'">
      <InterestProfile />
    </div>

    <div v-else class="interaction-list">
      <el-empty v-if="list.length === 0" description="暂无记录" />
      <div
        v-for="item in list"
        :key="item.id"
        class="interaction-item"
        @click="$router.push(`/moments/${item.id}`)"
      >
        <div class="content">{{ item.content }}</div>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import InterestProfile from '@/components/InterestProfile.vue'
import {
  getMyCommentedMoments,
  getMyLikedMoments,
  getMyCollectedMoments
} from '@/api/moment'

const activeTab = ref('interests')
const list = ref([])
const query = reactive({
  pageNum: 1,
  pageSize: 20
})

const loadData = async () => {
  if (activeTab.value === 'interests') return // 兴趣档案由组件内部加载

  try {
    let res
    if (activeTab.value === 'commented') {
      res = await getMyCommentedMoments(query)
    } else if (activeTab.value === 'likes') {
      res = await getMyLikedMoments(query)
    } else {
      res = await getMyCollectedMoments(query)
    }
    const data = res.data || {}
    list.value = data.list || data.records || []
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  }
}

onMounted(loadData)
watch(
  () => activeTab.value,
  () => {
    if (activeTab.value !== 'interests') {
      query.pageNum = 1
      loadData()
    }
  }
)
</script>

<style scoped>
.interaction-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.interaction-item {
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
}

.interaction-item:last-child {
  border-bottom: none;
}

.interaction-item .content {
  font-size: 14px;
}
</style>
