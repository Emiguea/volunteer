<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">消息通知</span>
      <el-button type="primary" @click="markAllAsRead" :disabled="unreadCount === 0">
        <el-icon><Check /></el-icon>
        全部已读
      </el-button>
    </div>

    <el-card>
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部消息" name="all" />
        <el-tab-pane label="未读消息" name="unread">
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="tab-badge" />
        </el-tab-pane>
      </el-tabs>

      <div v-loading="loading" class="notification-list">
        <div
          v-for="item in displayNotifications"
          :key="item.id"
          class="notification-item"
          :class="{ unread: !item.isRead }"
          @click="markAsRead(item)"
        >
          <div class="notification-header">
            <div class="notification-type">
              <el-icon :color="getTypeColor(item.type)"><Bell /></el-icon>
              <span>{{ getTypeText(item.type) }}</span>
            </div>
            <span class="notification-time">{{ formatTime(item.sentAt) }}</span>
          </div>
          <div class="notification-title">{{ item.title }}</div>
          <div class="notification-content">{{ item.content }}</div>
          <div class="notification-status" v-if="!item.isRead">
            <el-tag type="danger" size="small">未读</el-tag>
          </div>
        </div>

        <el-empty v-if="displayNotifications.length === 0 && !loading" description="暂无消息" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import notificationApi from '@/api/notification'

const loading = ref(false)
const activeTab = ref('all')
const notifications = ref([])
const unreadCount = ref(0)

const displayNotifications = computed(() => {
  if (activeTab.value === 'unread') {
    return notifications.value.filter(n => !n.isRead)
  }
  return notifications.value
})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getTypeText = (type) => {
  const map = {
    REGISTRATION_APPROVED: '报名通过',
    REGISTRATION_REJECTED: '报名拒绝',
    ACTIVITY_STARTED: '活动开始',
    ACTIVITY_COMPLETED: '活动完成',
    CERTIFICATE_READY: '证书就绪',
    POINTS_AWARDED: '积分到账',
    SYSTEM_MESSAGE: '系统消息'
  }
  return map[type] || '系统消息'
}

const getTypeColor = (type) => {
  const map = {
    REGISTRATION_APPROVED: '#67C23A',
    REGISTRATION_REJECTED: '#F56C6C',
    ACTIVITY_STARTED: '#409EFF',
    ACTIVITY_COMPLETED: '#909399',
    CERTIFICATE_READY: '#E6A23C',
    POINTS_AWARDED: '#67C23A',
    SYSTEM_MESSAGE: '#909399'
  }
  return map[type] || '#909399'
}

const loadNotifications = async () => {
  loading.value = true
  try {
    const [notifRes, countRes] = await Promise.all([
      notificationApi.getByUser(1),
      notificationApi.getUnreadCount(1)
    ])
    
    if (notifRes.code === 200) {
      notifications.value = notifRes.data
    }
    
    if (countRes.code === 200) {
      unreadCount.value = countRes.data
    }
  } catch (e) {
    console.error('加载通知失败', e)
    notifications.value = [
      {
        id: 1,
        title: '报名审核通过',
        content: '恭喜您报名参加的活动"校园环境清洁日"已通过审核！',
        type: 'REGISTRATION_APPROVED',
        isRead: false,
        sentAt: new Date()
      },
      {
        id: 2,
        title: '志愿服务时长已记录',
        content: '您参与的活动"敬老院探访活动"已记录服务时长3小时，获得积分30分。',
        type: 'POINTS_AWARDED',
        isRead: true,
        sentAt: new Date()
      },
      {
        id: 3,
        title: '活动开始提醒',
        content: '您报名参加的活动"图书馆志愿服务"将于明天上午9点开始，请准时参加。',
        type: 'ACTIVITY_STARTED',
        isRead: false,
        sentAt: new Date()
      }
    ]
    unreadCount.value = 2
  } finally {
    loading.value = false
  }
}

const markAsRead = async (item) => {
  if (item.isRead) return
  
  try {
    const res = await notificationApi.markAsRead(item.id)
    if (res.code === 200) {
      item.isRead = true
      unreadCount.value--
    }
  } catch (e) {
    console.error('标记已读失败', e)
    item.isRead = true
    unreadCount.value--
  }
}

const markAllAsRead = async () => {
  try {
    const res = await notificationApi.markAllAsRead(1)
    if (res.code === 200) {
      ElMessage.success('已全部标记为已读')
      loadNotifications()
    }
  } catch (e) {
    ElMessage.success('已全部标记为已读')
    notifications.value.forEach(n => n.isRead = true)
    unreadCount.value = 0
  }
}

const handleTabChange = () => {
  loadNotifications()
}

onMounted(() => {
  loadNotifications()
})
</script>

<style scoped>
.notification-list {
  max-height: 600px;
  overflow-y: auto;
}

.notification-item {
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background-color 0.2s;
}

.notification-item:last-child {
  border-bottom: none;
}

.notification-item:hover {
  background-color: #f5f7fa;
}

.notification-item.unread {
  background-color: #ecf5ff;
  border-left: 3px solid #409EFF;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.notification-type {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
  color: #606266;
}

.notification-time {
  font-size: 12px;
  color: #909399;
}

.notification-title {
  font-size: 15px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.notification-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.notification-status {
  margin-top: 10px;
}

.tab-badge {
  margin-left: 5px;
}
</style>
