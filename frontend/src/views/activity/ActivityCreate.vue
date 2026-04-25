<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">{{ isEdit ? '编辑活动' : '发布新活动' }}</span>
      <el-button @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
    </div>

    <el-card>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        style="max-width: 800px"
      >
        <el-form-item label="活动标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入活动标题" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="活动描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="5"
            placeholder="请输入活动详细描述"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="活动地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入活动地点" maxlength="100" show-word-limit />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="form.startTime"
                type="datetime"
                placeholder="选择开始时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="form.endTime"
                type="datetime"
                placeholder="选择结束时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="招募人数" prop="maxParticipants">
              <el-input-number
                v-model="form.maxParticipants"
                :min="1"
                :max="1000"
                placeholder="请输入招募人数"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="服务时长(小时)" prop="serviceHours">
              <el-input-number
                v-model="form.serviceHours"
                :min="0"
                :precision="1"
                placeholder="请输入预估服务时长"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="每小时积分" prop="pointsPerHour">
          <el-input-number
            v-model="form.pointsPerHour"
            :min="0"
            :max="100"
            placeholder="请输入每小时可获得的积分"
          />
          <span class="form-tip">参与志愿者完成服务后，每小时可获得的积分</span>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" @click="submitForm">
            <el-icon><Check /></el-icon>
            {{ isEdit ? '保存修改' : '保存草稿' }}
          </el-button>
          <el-button 
            v-if="!isEdit" 
            type="success" 
            size="large" 
            @click="submitAndPublish"
          >
            <el-icon><Share /></el-icon>
            保存并发布
          </el-button>
          <el-button size="large" @click="resetForm">
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import activityApi from '@/api/activity'
import { useUserStore } from '@/stores/user'
import { ActivityStatus } from '@/constants'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const isEdit = computed(() => !!route.params.id)
const currentOrganizerId = computed(() => userStore.currentUser.id)

const form = reactive({
  title: '',
  description: '',
  location: '',
  startTime: null,
  endTime: null,
  maxParticipants: 50,
  serviceHours: 4,
  pointsPerHour: 10,
  status: ActivityStatus.DRAFT
})

const validateTime = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请选择时间'))
  } else {
    callback()
  }
}

const validateEndTime = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请选择结束时间'))
  } else if (form.startTime && dayjs(value).isBefore(form.startTime)) {
    callback(new Error('结束时间必须晚于开始时间'))
  } else {
    callback()
  }
}

const rules = {
  title: [
    { required: true, message: '请输入活动标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入活动描述', trigger: 'blur' },
    { min: 10, max: 2000, message: '描述长度在 10 到 2000 个字符', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入活动地点', trigger: 'blur' },
    { min: 2, max: 100, message: '地点长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  startTime: [
    { validator: validateTime, trigger: 'change' }
  ],
  endTime: [
    { validator: validateEndTime, trigger: 'change' }
  ],
  maxParticipants: [
    { required: true, message: '请输入招募人数', trigger: 'blur' },
    { type: 'number', min: 1, max: 1000, message: '招募人数应在 1-1000 之间', trigger: 'blur' }
  ]
}

const loadActivity = async () => {
  if (!isEdit.value) return
  
  try {
    const res = await activityApi.getById(route.params.id)
    if (res.code === 200) {
      Object.assign(form, res.data)
      if (form.startTime) {
        form.startTime = dayjs(form.startTime).format('YYYY-MM-DD HH:mm:ss')
      }
      if (form.endTime) {
        form.endTime = dayjs(form.endTime).format('YYYY-MM-DD HH:mm:ss')
      }
    }
  } catch (e) {
    ElMessage.error('加载活动信息失败')
  }
}

const submitForm = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  try {
    const data = { ...form }
    if (isEdit.value) {
      const res = await activityApi.update(route.params.id, data)
      if (res.code === 200) {
        ElMessage.success('修改成功')
        router.push('/activities/list')
      }
    } else {
      const res = await activityApi.create(data, currentOrganizerId.value)
      if (res.code === 200) {
        ElMessage.success('保存成功')
        router.push('/activities/list')
      }
    }
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  }
}

const submitAndPublish = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  try {
    const data = { ...form }
    const createRes = await activityApi.create(data, currentOrganizerId.value)
    if (createRes.code === 200) {
      const publishRes = await activityApi.publish(createRes.data.id)
      if (publishRes.code === 200) {
        ElMessage.success('活动发布成功')
        router.push('/activities/list')
      }
    }
  } catch (e) {
    ElMessage.error(e.message || '发布失败')
  }
}

const resetForm = () => {
  formRef.value.resetFields()
}

const goBack = () => {
  router.push('/activities/list')
}

onMounted(() => {
  loadActivity()
})
</script>

<style scoped>
.form-tip {
  font-size: 12px;
  color: #909399;
  margin-left: 10px;
}
</style>
