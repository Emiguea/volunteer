<template>
  <div class="home-container">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <el-icon size="40" color="#409EFF"><Calendar /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalActivities }}</div>
              <div class="stat-label">活动总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <el-icon size="40" color="#67C23A"><User /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalUsers }}</div>
              <div class="stat-label">注册用户</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <el-icon size="40" color="#E6A23C"><Document /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalHours }}</div>
              <div class="stat-label">服务时长(h)</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <el-icon size="40" color="#F56C6C"><Coin /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalPoints }}</div>
              <div class="stat-label">累计积分</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="list-card">
          <template #header>
            <div class="card-header">
              <span>最新活动</span>
              <el-button type="primary" link @click="goToActivities">查看全部</el-button>
            </div>
          </template>
          <el-table :data="recentActivities" style="width: 100%" v-loading="loading">
            <el-table-column prop="title" label="活动名称" min-width="200">
              <template #default="scope">
                <el-link type="primary" @click="viewActivity(scope.row.id)">
                  {{ scope.row.title }}
                </el-link>
              </template>
            </el-table-column>
            <el-table-column prop="location" label="地点" width="150" />
            <el-table-column prop="startTime" label="开始时间" width="180">
              <template #default="scope">
                {{ formatTime(scope.row.startTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="报名进度" width="150">
              <template #default="scope">
                <el-progress 
                  :percentage="getProgress(scope.row)" 
                  :status="getProgressStatus(scope.row)"
                />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="list-card">
          <template #header>
            <div class="card-header">
              <span>快捷操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <el-button type="primary" size="large" @click="goToCreateActivity" class="action-btn">
              <el-icon><Plus /></el-icon>
              发布新活动
            </el-button>
            <el-button type="success" size="large" @click="goToMyRegistrations" class="action-btn">
              <el-icon><Document /></el-icon>
              我的报名
            </el-button>
            <el-button type="warning" size="large" @click="goToServiceRecords" class="action-btn">
              <el-icon><DataAnalysis /></el-icon>
              服务记录
            </el-button>
            <el-button type="info" size="large" @click="goToReview" class="action-btn">
              <el-icon><Edit /></el-icon>
              报名审核
            </el-button>
          </div>
        </el-card>

        <el-card class="list-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>通知消息</span>
              <el-badge :value="unreadCount" :hidden="unreadCount === 0">
                <el-button type="primary" link @click="goToNotifications">查看</el-button>
              </el-badge>
            </div>
          </template>
          <el-empty v-if="recentNotifications.length === 0" description="暂无消息" />
          <div v-else class="notification-list">
            <div 
              v-for="item in recentNotifications.slice(0, 5)" 
              :key="item.id" 
              class="notification-item"
              :class="{ unread: !item.isRead }"
            >
              <div class="notification-title">{{ item.title }}</div>
              <div class="notification-time">{{ formatTime(item.sentAt) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import activityApi from '@/api/activity'
import notificationApi from '@/api/notification'
import serviceRecordApi from '@/api/serviceRecord'
import { useUserStore } from '@/stores/user'
import { ActivityStatusMap } from '@/constants'

const router = useRouter()
const userStore = useUserStore()

const currentUserId = computed(() => userStore.currentUser.id)

const loading = ref(false)
const recentActivities = ref([])
const recentNotifications = ref([])
const unreadCount = ref(0)

const stats = ref({
  totalActivities: 0,
  totalUsers: 0,
  totalHours: 0,
  totalPoints: 0
})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getStatusType = (status) => {
  return ActivityStatusMap[status]?.type || ''
}

const getStatusText = (status) => {
  return ActivityStatusMap[status]?.label || status
}

const getProgress = (row) => {
  if (!row.maxParticipants || row.maxParticipants === 0) return 0
  return Math.round((row.registeredCount / row.maxParticipants) * 100)
}

const getProgressStatus = (row) => {
  const progress = getProgress(row)
  if (progress >= 100) return 'exception'
  if (progress >= 80) return 'warning'
  return null
}

const loadData = async () => {
  loading.value = true
  try {
    const [activitiesRes, statsRes, notificationsRes, unreadRes] = await Promise.all([
      activityApi.getAvailable(),
      serviceRecordApi.getStats(currentUserId.value),
      notificationApi.getByUser(currentUserId.value),
      notificationApi.getUnreadCount(currentUserId.value)
    ])
    
    if (activitiesRes.code === 200) {
      recentActivities.value = activitiesRes.data.slice(0, 5)
      stats.value.totalActivities = activitiesRes.data.length
    }
    
    if (statsRes.code === 200) {
      stats.value.totalHours = statsRes.data.totalHours || 0
      stats.value.totalPoints = statsRes.data.totalPoints || 0
    }
    
    if (notificationsRes.code === 200) {
      recentNotifications.value = notificationsRes.data
    }
    
    if (unreadRes.code === 200) {
      unreadCount.value = unreadRes.data
    }
  } catch (e) {
    console.error('加载数据失败', e)
    recentActivities.value = [
      { id: 1, title: '校园环境清洁日', location: '校园内', startTime: new Date(), status: 'PUBLISHED', maxParticipants: 50, registeredCount: 35 },
      { id: 2, title: '敬老院探访活动', location: '阳光敬老院', startTime: new Date(), status: 'PUBLISHED', maxParticipants: 30, registeredCount: 28 },
      { id: 3, title: '图书馆志愿服务', location: '校图书馆', startTime: new Date(), status: 'ONGOING', maxParticipants: 20, registeredCount: 15 }
    ]
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})

const viewActivity = (id) => {
  router.push(`/activities/detail/${id}`)
}

const goToActivities = () => {
  router.push('/activities/list')
}

const goToCreateActivity = () => {
  router.push('/activities/create')
}

const goToMyRegistrations = () => {
  router.push('/registrations/my')
}

const goToServiceRecords = () => {
  router.push('/service-records/my')
}

const goToReview = () => {
  router.push('/registrations/review')
}

const goToNotifications = () => {
  router.push('/notifications')
}
</script>

<style scoped>
.home-container {
  padding: 0;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  height: 120px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
  height: 100%;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.list-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.action-btn {
  height: 50px;
  width: 100%;
}

.notification-list {
  max-height: 300px;
  overflow-y: auto;
}

.notification-item {
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
}

.notification-item:last-child {
  border-bottom: none;
}

.notification-item.unread {
  background-color: #f4f4f5;
  padding: 12px 8px;
  margin: 0 -8px;
}

.notification-title {
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
}

.notification-time {
  font-size: 12px;
  color: #909399;
}
</style>
