<template>
  <el-container class="app-container">
    <el-header class="app-header">
      <div class="header-left">
        <el-icon size="28" color="#409EFF"><UserFilled /></el-icon>
        <span class="app-title">校园志愿服务报名管理平台</span>
      </div>
      <div class="header-right">
        <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge">
          <el-button type="primary" link @click="goToNotifications">
            <el-icon><Bell /></el-icon>
            通知
          </el-button>
        </el-badge>
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-icon><Avatar /></el-icon>
            {{ currentUser?.name || '用户' }}
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    
    <el-container>
      <el-aside width="220px" class="app-aside">
        <el-menu
          :default-active="activeMenu"
          class="side-menu"
          router
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
        >
          <el-menu-item index="/">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          
          <el-sub-menu index="activity">
            <template #title>
              <el-icon><Calendar /></el-icon>
              <span>活动管理</span>
            </template>
            <el-menu-item index="/activities/list">活动列表</el-menu-item>
            <el-menu-item index="/activities/create">发布活动</el-menu-item>
          </el-sub-menu>
          
          <el-sub-menu index="registration">
            <template #title>
              <el-icon><Document /></el-icon>
              <span>报名管理</span>
            </template>
            <el-menu-item index="/registrations/my">我的报名</el-menu-item>
            <el-menu-item index="/registrations/review">报名审核</el-menu-item>
          </el-sub-menu>
          
          <el-sub-menu index="service">
            <template #title>
              <el-icon><DataAnalysis /></el-icon>
              <span>服务记录</span>
            </template>
            <el-menu-item index="/service-records/my">我的记录</el-menu-item>
            <el-menu-item index="/service-records/stats">统计报表</el-menu-item>
          </el-sub-menu>
          
          <el-menu-item index="/notifications">
            <el-icon><Bell /></el-icon>
            <span>消息通知</span>
          </el-menu-item>
          
          <el-menu-item index="/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import notificationApi from '@/api/notification'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const currentUser = ref({
  id: 1,
  name: '管理员',
  role: 'ADMIN'
})

const unreadCount = ref(0)

const activeMenu = computed(() => {
  return route.path
})

onMounted(() => {
  loadUnreadCount()
})

const loadUnreadCount = async () => {
  try {
    const res = await notificationApi.getUnreadCount(currentUser.value.id)
    if (res.code === 200) {
      unreadCount.value = res.data
    }
  } catch (e) {
    console.error('加载未读通知数失败', e)
  }
}

const goToNotifications = () => {
  router.push('/notifications')
}

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        ElMessage.success('已退出登录')
        router.push('/')
      }).catch(() => {})
      break
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
}

.app-container {
  height: 100%;
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 0 20px;
  color: #fff;
  height: 60px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.app-title {
  font-size: 20px;
  font-weight: bold;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
}

.app-aside {
  background-color: #304156;
}

.side-menu {
  border-right: none;
  height: 100%;
}

.app-main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}

.page-container {
  background: #fff;
  border-radius: 4px;
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}
</style>
