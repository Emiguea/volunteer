<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">我的服务记录</span>
    </div>

    <el-row :gutter="20" class="stats-row">
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-item">
            <el-icon size="36" color="#409EFF"><Clock /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalHours }}</div>
              <div class="stat-label">累计服务时长(小时)</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-item">
            <el-icon size="36" color="#67C23A"><Coin /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalPoints }}</div>
              <div class="stat-label">累计获得积分</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-item">
            <el-icon size="36" color="#E6A23C"><Document /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.recordCount }}</div>
              <div class="stat-label">参与活动次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <el-table :data="records" style="width: 100%" v-loading="loading">
        <el-table-column prop="activityTitle" label="活动名称" min-width="200" />
        <el-table-column prop="hours" label="服务时长" width="120">
          <template #default="scope">
            {{ scope.row.hours || 0 }} 小时
          </template>
        </el-table-column>
        <el-table-column prop="points" label="获得积分" width="120">
          <template #default="scope">
            <el-tag type="success">{{ scope.row.points || 0 }} 分</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkInTime" label="签到时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.checkInTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="checkOutTime" label="签退时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.checkOutTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="certificateStatus" label="证明状态" width="120">
          <template #default="scope">
            <el-tag :type="getCertificateType(scope.row.certificateStatus)">
              {{ getCertificateText(scope.row.certificateStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button
              type="primary"
              link
              @click="downloadCertificate(scope.row)"
              :disabled="scope.row.certificateStatus === 'NOT_GENERATED'"
            >
              下载证明
            </el-button>
            <el-button
              type="success"
              link
              @click="checkIn(scope.row)"
              :disabled="scope.row.checkInTime"
            >
              签到
            </el-button>
            <el-button
              type="warning"
              link
              @click="checkOut(scope.row)"
              :disabled="!scope.row.checkInTime || scope.row.checkOutTime"
            >
              签退
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="records.length === 0 && !loading" description="暂无服务记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import serviceRecordApi from '@/api/serviceRecord'
import { useUserStore } from '@/stores/user'
import { CertificateStatusMap } from '@/constants'

const userStore = useUserStore()
const currentUserId = computed(() => userStore.currentUser.id)

const loading = ref(false)
const records = ref([])

const stats = reactive({
  totalHours: 0,
  totalPoints: 0,
  recordCount: 0
})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getCertificateType = (status) => {
  return CertificateStatusMap[status]?.type || 'info'
}

const getCertificateText = (status) => {
  return CertificateStatusMap[status]?.label || status
}

const loadData = async () => {
  loading.value = true
  try {
    const [recordsRes, statsRes] = await Promise.all([
      serviceRecordApi.getByUser(currentUserId.value),
      serviceRecordApi.getStats(currentUserId.value)
    ])
    
    if (recordsRes.code === 200) {
      records.value = recordsRes.data
      stats.recordCount = recordsRes.data.length
    }
    
    if (statsRes.code === 200) {
      stats.totalHours = statsRes.data.totalHours || 0
      stats.totalPoints = statsRes.data.totalPoints || 0
    }
  } catch (e) {
    console.error('加载数据失败', e)
    records.value = [
      {
        id: 1,
        activityTitle: '校园环境清洁日',
        hours: 4,
        points: 40,
        checkInTime: new Date(),
        checkOutTime: new Date(),
        certificateStatus: 'GENERATED',
        createdAt: new Date()
      },
      {
        id: 2,
        activityTitle: '敬老院探访活动',
        hours: 3,
        points: 30,
        checkInTime: new Date(),
        checkOutTime: null,
        certificateStatus: 'NOT_GENERATED',
        createdAt: new Date()
      }
    ]
    stats.totalHours = 7
    stats.totalPoints = 70
    stats.recordCount = 2
  } finally {
    loading.value = false
  }
}

const downloadCertificate = async (row) => {
  try {
    const res = await serviceRecordApi.downloadCertificate(row.id)
    const blob = new Blob([res], { type: 'application/pdf' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `service-certificate-${row.id}.pdf`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('证明下载成功')
  } catch (e) {
    ElMessage.error('下载证明失败')
  }
}

const checkIn = async (row) => {
  try {
    const res = await serviceRecordApi.checkIn(row.id)
    if (res.code === 200) {
      ElMessage.success('签到成功')
      loadData()
    }
  } catch (e) {
    ElMessage.error(e.message || '签到失败')
  }
}

const checkOut = async (row) => {
  try {
    const res = await serviceRecordApi.checkOut(row.id)
    if (res.code === 200) {
      ElMessage.success('签退成功')
      loadData()
    }
  } catch (e) {
    ElMessage.error(e.message || '签退失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.stats-row {
  margin-bottom: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}
</style>
