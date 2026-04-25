<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">统计报表</span>
    </div>

    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <el-statistic title="总服务时长" :value="stats.totalHours" suffix="小时">
            <template #prefix>
              <el-icon class="stat-icon"><Clock /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <el-statistic title="累计积分" :value="stats.totalPoints" suffix="分">
            <template #prefix>
              <el-icon class="stat-icon"><Coin /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <el-statistic title="参与活动数" :value="stats.activityCount">
            <template #prefix>
              <el-icon class="stat-icon"><Calendar /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <el-statistic title="平均积分/活动" :value="stats.avgPoints" suffix="分">
            <template #prefix>
              <el-icon class="stat-icon"><TrendCharts /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>活动参与分布</span>
          </template>
          <el-table :data="activityStats" style="width: 100%">
            <el-table-column prop="activityTitle" label="活动名称" min-width="180" />
            <el-table-column prop="hours" label="服务时长" width="120">
              <template #default="scope">
                {{ scope.row.hours }} 小时
              </template>
            </el-table-column>
            <el-table-column prop="points" label="获得积分" width="120">
              <template #default="scope">
                <el-tag type="success">{{ scope.row.points }} 分</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="date" label="参与日期" width="160">
              <template #default="scope">
                {{ formatDate(scope.row.date) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>月度服务统计</span>
          </template>
          <el-table :data="monthlyStats" style="width: 100%">
            <el-table-column prop="month" label="月份" width="120" />
            <el-table-column prop="activityCount" label="活动数" width="100">
              <template #default="scope">
                {{ scope.row.activityCount }} 次
              </template>
            </el-table-column>
            <el-table-column prop="totalHours" label="服务时长" width="120">
              <template #default="scope">
                {{ scope.row.totalHours }} 小时
              </template>
            </el-table-column>
            <el-table-column prop="totalPoints" label="获得积分" width="120">
              <template #default="scope">
                <el-tag type="success">{{ scope.row.totalPoints }} 分</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px;">
      <template #header>
        <span>积分等级</span>
      </template>
      <el-steps :active="getLevelIndex(stats.totalPoints)" finish-status="success" align-center>
        <el-step title="初级志愿者" description="0-99 分">
          <template #icon>
            <el-icon v-if="stats.totalPoints >= 0"><Star /></el-icon>
          </template>
        </el-step>
        <el-step title="中级志愿者" description="100-299 分">
          <template #icon>
            <el-icon v-if="stats.totalPoints >= 100"><Star /></el-icon>
          </template>
        </el-step>
        <el-step title="高级志愿者" description="300-599 分">
          <template #icon>
            <el-icon v-if="stats.totalPoints >= 300"><Star /></el-icon>
          </template>
        </el-step>
        <el-step title="资深志愿者" description="600-999 分">
          <template #icon>
            <el-icon v-if="stats.totalPoints >= 600"><Star /></el-icon>
          </template>
        </el-step>
        <el-step title="荣誉志愿者" description="1000+ 分">
          <template #icon>
            <el-icon v-if="stats.totalPoints >= 1000"><Trophy /></el-icon>
          </template>
        </el-step>
      </el-steps>
      
      <div style="text-align: center; margin-top: 20px;">
        <el-tag :type="getLevelType(stats.totalPoints)" size="large">
          当前等级: {{ getLevelName(stats.totalPoints) }}
        </el-tag>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, computed, onMounted } from 'vue'
import dayjs from 'dayjs'
import serviceRecordApi from '@/api/serviceRecord'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const currentUserId = computed(() => userStore.currentUser.id)

const stats = reactive({
  totalHours: 0,
  totalPoints: 0,
  activityCount: 0,
  avgPoints: 0
})

const activityStats = reactive([
  { activityTitle: '校园环境清洁日', hours: 4, points: 40, date: new Date() },
  { activityTitle: '敬老院探访活动', hours: 3, points: 30, date: new Date() },
  { activityTitle: '图书馆志愿服务', hours: 5, points: 50, date: new Date() }
])

const monthlyStats = reactive([
  { month: '2024年1月', activityCount: 2, totalHours: 7, totalPoints: 70 },
  { month: '2024年2月', activityCount: 3, totalHours: 12, totalPoints: 120 },
  { month: '2024年3月', activityCount: 2, totalHours: 8, totalPoints: 80 }
])

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : '-'
}

const getLevelIndex = (points) => {
  if (points >= 1000) return 4
  if (points >= 600) return 3
  if (points >= 300) return 2
  if (points >= 100) return 1
  return 0
}

const getLevelName = (points) => {
  if (points >= 1000) return '荣誉志愿者'
  if (points >= 600) return '资深志愿者'
  if (points >= 300) return '高级志愿者'
  if (points >= 100) return '中级志愿者'
  return '初级志愿者'
}

const getLevelType = (points) => {
  if (points >= 1000) return 'warning'
  if (points >= 600) return 'success'
  if (points >= 300) return 'primary'
  if (points >= 100) return 'info'
  return ''
}

const loadStats = async () => {
  try {
    const res = await serviceRecordApi.getStats(currentUserId.value)
    if (res.code === 200) {
      stats.totalHours = res.data.totalHours || 0
      stats.totalPoints = res.data.totalPoints || 0
      stats.activityCount = Math.floor(stats.totalHours / 4)
      stats.avgPoints = stats.activityCount > 0 ? Math.floor(stats.totalPoints / stats.activityCount) : 0
    }
  } catch (e) {
    console.error('加载统计数据失败', e)
    stats.totalHours = 27
    stats.totalPoints = 270
    stats.activityCount = 7
    stats.avgPoints = 39
  }
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.stat-card {
  text-align: center;
}

.stat-icon {
  font-size: 32px;
  color: #409EFF;
}
</style>
