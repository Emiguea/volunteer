<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">报名审核</span>
    </div>

    <el-card>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="选择活动">
          <el-select v-model="searchForm.activityId" placeholder="全部活动" clearable style="width: 300px">
            <el-option
              v-for="item in activities"
              :key="item.id"
              :label="item.title"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadRegistrations">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
        </el-form-item>
      </el-form>

      <el-table :data="registrations" style="width: 100%" v-loading="loading">
        <el-table-column prop="userName" label="报名人" width="120" />
        <el-table-column prop="studentId" label="学号" width="150" />
        <el-table-column prop="activityTitle" label="活动名称" min-width="180" />
        <el-table-column prop="motivation" label="报名动机" min-width="180">
          <template #default="scope">
            {{ scope.row.motivation || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="skills" label="技能特长" width="120">
          <template #default="scope">
            {{ scope.row.skills || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="appliedAt" label="报名时间" width="160">
          <template #default="scope">
            {{ formatTime(scope.row.appliedAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <template v-if="scope.row.status === 'PENDING'">
              <el-button type="success" link @click="handleApprove(scope.row)">
                通过
              </el-button>
              <el-button type="danger" link @click="handleReject(scope.row)">
                拒绝
              </el-button>
            </template>
            <el-button type="primary" link @click="viewDetail(scope.row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="registrations.length === 0 && !loading" description="暂无报名记录" />
    </el-card>

    <el-dialog v-model="detailVisible" title="报名详情" width="600px">
      <el-descriptions :column="1" border v-if="currentRegistration">
        <el-descriptions-item label="报名人">{{ currentRegistration.userName }}</el-descriptions-item>
        <el-descriptions-item label="学号">{{ currentRegistration.studentId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="活动名称">{{ currentRegistration.activityTitle }}</el-descriptions-item>
        <el-descriptions-item label="报名动机">{{ currentRegistration.motivation || '-' }}</el-descriptions-item>
        <el-descriptions-item label="技能特长">{{ currentRegistration.skills || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag :type="getStatusType(currentRegistration.status)">
            {{ getStatusText(currentRegistration.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审核意见">{{ currentRegistration.adminComments || '无' }}</el-descriptions-item>
        <el-descriptions-item label="报名时间">{{ formatTime(currentRegistration.appliedAt) }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ formatTime(currentRegistration.reviewedAt) }}</el-descriptions-item>
      </el-descriptions>
      
      <template #footer v-if="currentRegistration?.status === 'PENDING'">
        <el-button @click="detailVisible = false">取消</el-button>
        <el-button type="success" @click="handleApprove(currentRegistration)">通过</el-button>
        <el-button type="danger" @click="handleReject(currentRegistration)">拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import registrationApi from '@/api/registration'
import activityApi from '@/api/activity'

const loading = ref(false)
const registrations = ref([])
const activities = ref([])
const detailVisible = ref(false)
const currentRegistration = ref(null)

const searchForm = reactive({
  activityId: null,
  status: null
})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getStatusType = (status) => {
  const map = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
    CANCELLED: 'info'
  }
  return map[status] || ''
}

const getStatusText = (status) => {
  const map = {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已拒绝',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

const loadActivities = async () => {
  try {
    const res = await activityApi.getAll()
    if (res.code === 200) {
      activities.value = res.data
    }
  } catch (e) {
    activities.value = [
      { id: 1, title: '校园环境清洁日' },
      { id: 2, title: '敬老院探访活动' }
    ]
  }
}

const loadRegistrations = async () => {
  loading.value = true
  try {
    let res
    if (searchForm.activityId) {
      if (searchForm.status) {
        res = await registrationApi.getByActivity(searchForm.activityId, searchForm.status)
      } else {
        res = await registrationApi.getByActivity(searchForm.activityId)
      }
    } else {
      res = {
        code: 200,
        data: [
          {
            id: 1,
            userName: '张三',
            studentId: '2021001',
            activityTitle: '校园环境清洁日',
            motivation: '希望为校园环境贡献一份力量',
            skills: '吃苦耐劳',
            status: 'PENDING',
            appliedAt: new Date()
          },
          {
            id: 2,
            userName: '李四',
            studentId: '2021002',
            activityTitle: '校园环境清洁日',
            motivation: '喜欢参与志愿服务',
            skills: '有组织经验',
            status: 'APPROVED',
            adminComments: '同意录取',
            appliedAt: new Date()
          }
        ]
      }
    }
    if (res.code === 200) {
      registrations.value = res.data
    }
  } catch (e) {
    console.error('加载报名记录失败', e)
  } finally {
    loading.value = false
  }
}

const viewDetail = (row) => {
  currentRegistration.value = row
  detailVisible.value = true
}

const handleApprove = async (row) => {
  try {
    const { value: comments } = await ElMessageBox.prompt('请输入审核意见（可选）', '通过审核', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入意见...'
    })
    
    const res = await registrationApi.approve(row.id, comments)
    if (res.code === 200) {
      ElMessage.success('审核通过')
      detailVisible.value = false
      loadRegistrations()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '操作失败')
    }
  }
}

const handleReject = async (row) => {
  try {
    const { value: comments } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝审核', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入原因...',
      inputValidator: (value) => {
        if (!value) return '请输入拒绝原因'
        return true
      }
    })
    
    const res = await registrationApi.reject(row.id, comments)
    if (res.code === 200) {
      ElMessage.success('已拒绝')
      detailVisible.value = false
      loadRegistrations()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '操作失败')
    }
  }
}

onMounted(() => {
  loadActivities()
  loadRegistrations()
})
</script>

<style scoped>
.search-form {
  margin-bottom: 20px;
}
</style>
