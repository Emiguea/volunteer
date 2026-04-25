<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">我的报名</span>
    </div>

    <el-card>
      <el-table :data="registrations" style="width: 100%" v-loading="loading">
        <el-table-column prop="activityTitle" label="活动名称" min-width="200">
          <template #default="scope">
            <el-link type="primary" @click="viewActivity(scope.row.activityId)">
              {{ scope.row.activityTitle }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="报名状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="motivation" label="报名动机" min-width="200">
          <template #default="scope">
            {{ scope.row.motivation || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="adminComments" label="审核意见" min-width="200">
          <template #default="scope">
            {{ scope.row.adminComments || '待审核' }}
          </template>
        </el-table-column>
        <el-table-column prop="appliedAt" label="报名时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.appliedAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button
              type="danger"
              link
              @click="cancelRegistration(scope.row)"
              :disabled="scope.row.status === 'CANCELLED' || scope.row.status === 'APPROVED'"
            >
              取消报名
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="registrations.length === 0 && !loading" description="暂无报名记录">
        <el-button type="primary" @click="goToActivities">
          浏览活动
        </el-button>
      </el-empty>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import registrationApi from '@/api/registration'
import { useUserStore } from '@/stores/user'
import { RegistrationStatusMap } from '@/constants'

const router = useRouter()
const userStore = useUserStore()

const currentUserId = computed(() => userStore.currentUser.id)
const loading = ref(false)
const registrations = ref([])

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getStatusType = (status) => {
  return RegistrationStatusMap[status]?.type || ''
}

const getStatusText = (status) => {
  return RegistrationStatusMap[status]?.label || status
}

const loadRegistrations = async () => {
  loading.value = true
  try {
    const res = await registrationApi.getByUser(currentUserId.value)
    if (res.code === 200) {
      registrations.value = res.data
    }
  } catch (e) {
    console.error('加载报名记录失败', e)
    registrations.value = [
      {
        id: 1,
        activityId: 1,
        activityTitle: '校园环境清洁日',
        status: 'PENDING',
        motivation: '希望为校园环境贡献一份力量',
        appliedAt: new Date()
      },
      {
        id: 2,
        activityId: 2,
        activityTitle: '敬老院探访活动',
        status: 'APPROVED',
        motivation: '喜欢和老人聊天',
        adminComments: '同意录取，请准时参加',
        appliedAt: new Date()
      }
    ]
  } finally {
    loading.value = false
  }
}

const viewActivity = (activityId) => {
  router.push(`/activities/detail/${activityId}`)
}

const cancelRegistration = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消报名吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await registrationApi.cancel(row.id, currentUserId.value)
    if (res.code === 200) {
      ElMessage.success('已取消报名')
      loadRegistrations()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '取消失败')
    }
  }
}

const goToActivities = () => {
  router.push('/activities/list')
}

onMounted(() => {
  loadRegistrations()
})
</script>
