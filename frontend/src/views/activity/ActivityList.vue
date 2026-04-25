<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">活动列表</span>
      <el-button type="primary" @click="goToCreate">
        <el-icon><Plus /></el-icon>
        发布活动
      </el-button>
    </div>

    <el-card>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="活动状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已发布" value="PUBLISHED" />
            <el-option label="进行中" value="ONGOING" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadActivities">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="activities" style="width: 100%" v-loading="loading">
        <el-table-column prop="title" label="活动名称" min-width="200">
          <template #default="scope">
            <el-link type="primary" @click="viewDetail(scope.row.id)">
              {{ scope.row.title }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="地点" width="150" />
        <el-table-column prop="startTime" label="开始时间" width="160">
          <template #default="scope">
            {{ formatTime(scope.row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="160">
          <template #default="scope">
            {{ formatTime(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column label="招募情况" width="180">
          <template #default="scope">
            <el-progress 
              :percentage="getProgress(scope.row)" 
              :status="getProgressStatus(scope.row)"
              :format="() => `${scope.row.registeredCount}/${scope.row.maxParticipants}`"
            />
          </template>
        </el-table-column>
        <el-table-column prop="serviceHours" label="服务时长" width="100">
          <template #default="scope">
            {{ scope.row.serviceHours || 0 }}h
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="viewDetail(scope.row.id)">
              详情
            </el-button>
            <el-button 
              type="primary" 
              link 
              @click="editActivity(scope.row)"
              :disabled="scope.row.status !== 'DRAFT'"
            >
              编辑
            </el-button>
            <el-button 
              type="success" 
              link 
              @click="publishActivity(scope.row)"
              :disabled="scope.row.status !== 'DRAFT'"
            >
              发布
            </el-button>
            <el-button 
              type="warning" 
              link 
              @click="cancelActivity(scope.row)"
              :disabled="scope.row.status === 'CANCELLED' || scope.row.status === 'COMPLETED'"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import activityApi from '@/api/activity'

const router = useRouter()

const loading = ref(false)
const activities = ref([])

const searchForm = ref({
  status: null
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

const loadActivities = async () => {
  loading.value = true
  try {
    const res = await activityApi.getAll()
    if (res.code === 200) {
      activities.value = res.data
    }
  } catch (e) {
    console.error('加载活动失败', e)
    activities.value = [
      { id: 1, title: '校园环境清洁日', location: '校园内', startTime: new Date(), endTime: new Date(), maxParticipants: 50, registeredCount: 35, serviceHours: 4, status: 'PUBLISHED' },
      { id: 2, title: '敬老院探访活动', location: '阳光敬老院', startTime: new Date(), endTime: new Date(), maxParticipants: 30, registeredCount: 28, serviceHours: 3, status: 'PUBLISHED' },
      { id: 3, title: '图书馆志愿服务', location: '校图书馆', startTime: new Date(), endTime: new Date(), maxParticipants: 20, registeredCount: 15, serviceHours: 5, status: 'DRAFT' }
    ]
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.value.status = null
  loadActivities()
}

const goToCreate = () => {
  router.push('/activities/create')
}

const viewDetail = (id) => {
  router.push(`/activities/detail/${id}`)
}

const editActivity = (row) => {
  router.push(`/activities/edit/${row.id}`)
}

const publishActivity = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要发布活动 "${row.title}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await activityApi.publish(row.id)
    if (res.code === 200) {
      ElMessage.success('活动发布成功')
      loadActivities()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '发布失败')
    }
  }
}

const cancelActivity = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要取消活动 "${row.title}" 吗？已报名的用户将收到通知。`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await activityApi.cancel(row.id)
    if (res.code === 200) {
      ElMessage.success('活动已取消')
      loadActivities()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '取消失败')
    }
  }
}

onMounted(() => {
  loadActivities()
})
</script>

<style scoped>
.search-form {
  margin-bottom: 20px;
}
</style>
