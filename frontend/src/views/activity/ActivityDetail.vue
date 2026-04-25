<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">活动详情</span>
      <el-button @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
    </div>

    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>{{ activity?.title }}</span>
              <el-tag :type="getStatusType(activity?.status)">
                {{ getStatusText(activity?.status) }}
              </el-tag>
            </div>
          </template>

          <el-descriptions :column="2" border>
            <el-descriptions-item label="活动地点">{{ activity?.location || '-' }}</el-descriptions-item>
            <el-descriptions-item label="组织者">{{ activity?.organizerName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="开始时间">
              {{ formatTime(activity?.startTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="结束时间">
              {{ formatTime(activity?.endTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="招募人数">
              <span :class="{ 'text-danger': activity?.registeredCount >= activity?.maxParticipants }">
                {{ activity?.registeredCount || 0 }} / {{ activity?.maxParticipants || 0 }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="已录取人数">
              {{ activity?.approvedCount || 0 }} 人
            </el-descriptions-item>
            <el-descriptions-item label="预估服务时长">
              {{ activity?.serviceHours || 0 }} 小时
            </el-descriptions-item>
            <el-descriptions-item label="每小时积分">
              {{ activity?.pointsPerHour || 0 }} 分
            </el-descriptions-item>
          </el-descriptions>

          <el-divider content-position="left">活动描述</el-divider>
          <div class="activity-description">
            {{ activity?.description || '暂无描述' }}
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card>
          <template #header>
            <span>操作</span>
          </template>
          
          <div class="action-buttons">
            <el-button 
              type="primary" 
              size="large" 
              :disabled="!canRegister"
              @click="handleRegister"
              class="full-width"
            >
              <el-icon><EditPen /></el-icon>
              立即报名
            </el-button>

            <el-button 
              type="warning" 
              size="large" 
              :disabled="activity?.status === 'CANCELLED' || activity?.status === 'COMPLETED'"
              @click="handleCancel"
              class="full-width"
              v-if="activity?.status === 'PUBLISHED' || activity?.status === 'ONGOING'"
            >
              <el-icon><Warning /></el-icon>
              取消活动
            </el-button>

            <el-button 
              type="success" 
              size="large" 
              :disabled="activity?.status !== 'DRAFT'"
              @click="handlePublish"
              class="full-width"
              v-if="activity?.status === 'DRAFT'"
            >
              <el-icon><Share /></el-icon>
              发布活动
            </el-button>
          </div>

          <el-divider />

          <div class="quick-info">
            <div class="info-item">
              <el-icon color="#409EFF"><Calendar /></el-icon>
              <span>报名状态: {{ canRegister ? '可报名' : '已截止' }}</span>
            </div>
            <div class="info-item">
              <el-icon color="#67C23A"><User /></el-icon>
              <span>剩余名额: {{ activity ? activity.maxParticipants - activity.registeredCount : 0 }}</span>
            </div>
            <div class="info-item">
              <el-icon color="#E6A23C"><Coin /></el-icon>
              <span>预计获得: {{ (activity?.serviceHours || 0) * (activity?.pointsPerHour || 0) }} 积分</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import activityApi from '@/api/activity'
import registrationApi from '@/api/registration'

const router = useRouter()
const route = useRoute()

const activity = ref(null)
const userRegistration = ref(null)

const canRegister = computed(() => {
  if (!activity.value) return false
  if (activity.value.status !== 'PUBLISHED') return false
  if (activity.value.registeredCount >= activity.value.maxParticipants) return false
  return true
})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getStatusType = (status) => {
  const map = {
    DRAFT: 'info',
    PUBLISHED: 'success',
    ONGOING: 'warning',
    COMPLETED: '',
    CANCELLED: 'danger'
  }
  return map[status] || ''
}

const getStatusText = (status) => {
  const map = {
    DRAFT: '草稿',
    PUBLISHED: '已发布',
    ONGOING: '进行中',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

const loadActivity = async () => {
  try {
    const res = await activityApi.getById(route.params.id)
    if (res.code === 200) {
      activity.value = res.data
    }
  } catch (e) {
    ElMessage.error('加载活动信息失败')
    activity.value = {
      id: route.params.id,
      title: '校园环境清洁日',
      description: '为了维护校园环境的整洁美观，特组织本次校园清洁志愿服务活动。活动内容包括：校园道路清扫、花坛整理、垃圾捡拾等。欢迎同学们积极参与，共同建设美丽校园！',
      location: '校园内各主干道',
      startTime: new Date(),
      endTime: new Date(),
      maxParticipants: 50,
      registeredCount: 35,
      approvedCount: 30,
      serviceHours: 4,
      pointsPerHour: 10,
      status: 'PUBLISHED',
      organizerName: '志愿者协会'
    }
  }
}

const handleRegister = async () => {
  try {
    const motivation = `我自愿报名参加"${activity.value.title}"活动，希望能够为校园志愿服务贡献自己的一份力量。`
    const skills = '吃苦耐劳，有团队协作精神'
    
    await ElMessageBox.confirm(`确定要报名参加"${activity.value.title}"吗？`, '确认报名', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    const res = await registrationApi.create(activity.value.id, 1, motivation, skills)
    if (res.code === 200) {
      ElMessage.success('报名成功')
      loadActivity()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '报名失败')
    }
  }
}

const handlePublish = async () => {
  try {
    await ElMessageBox.confirm(`确定要发布活动"${activity.value.title}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await activityApi.publish(activity.value.id)
    if (res.code === 200) {
      ElMessage.success('活动发布成功')
      loadActivity()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '发布失败')
    }
  }
}

const handleCancel = async () => {
  try {
    await ElMessageBox.confirm(`确定要取消活动"${activity.value.title}"吗？已报名的用户将收到通知。`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await activityApi.cancel(activity.value.id)
    if (res.code === 200) {
      ElMessage.success('活动已取消')
      loadActivity()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '取消失败')
    }
  }
}

const goBack = () => {
  router.push('/activities/list')
}

onMounted(() => {
  loadActivity()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.activity-description {
  white-space: pre-wrap;
  line-height: 1.8;
  color: #606266;
}

.text-danger {
  color: #f56c6c;
  font-weight: bold;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.full-width {
  width: 100%;
}

.quick-info {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #606266;
}
</style>
