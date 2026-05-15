<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <el-icon size="40" color="#409EFF"><Tools /></el-icon>
            <div style="font-size: 24px; font-weight: bold; margin: 10px 0">{{ deviceCount }}</div>
            <div style="color: #909399">设备总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <el-icon size="40" color="#67C23A"><List /></el-icon>
            <div style="font-size: 24px; font-weight: bold; margin: 10px 0">{{ taskCount }}</div>
            <div style="color: #909399">巡检任务</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <el-icon size="40" color="#E6A23C"><Document /></el-icon>
            <div style="font-size: 24px; font-weight: bold; margin: 10px 0">{{ workOrderCount }}</div>
            <div style="color: #909399">维修工单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <el-icon size="40" color="#F56C6C"><Warning /></el-icon>
            <div style="font-size: 24px; font-weight: bold; margin: 10px 0">{{ pendingApprovalCount }}</div>
            <div style="color: #909399">待审批</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>设备状态分布</span>
            </div>
          </template>
          <div v-if="deviceStatusData.length">
            <div v-for="item in deviceStatusData" :key="item.label" style="margin: 10px 0">
              <div style="display: flex; justify-content: space-between; margin-bottom: 5px">
                <span>{{ item.label }}</span>
                <span>{{ item.value }}台</span>
              </div>
              <el-progress :percentage="item.percentage" :color="item.color" />
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>系统通知</span>
              <el-button size="small" type="primary" @click="clearNotifications">清空</el-button>
            </div>
          </template>
          <div v-if="notifications.length" style="max-height: 300px; overflow-y: auto">
            <div v-for="(note, index) in notifications" :key="index" style="padding: 10px; border-bottom: 1px solid #eee">
              <el-icon color="#409EFF"><Bell /></el-icon>
              <span style="margin-left: 10px">{{ note }}</span>
            </div>
          </div>
          <el-empty v-else description="暂无通知" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>快捷操作</span>
            </div>
          </template>
          <el-space wrap>
            <el-button type="primary" @click="generateTasks">
              <el-icon><Refresh /></el-icon>
              生成巡检任务
            </el-button>
            <el-button type="success" @click="$router.push('/tasks')">
              <el-icon><Check /></el-icon>
              处理巡检任务
            </el-button>
            <el-button type="warning" @click="$router.push('/workorders')">
              <el-icon><Tools /></el-icon>
              处理维修工单
            </el-button>
            <el-button type="danger" @click="$router.push('/devices')">
              <el-icon><Plus /></el-icon>
              添加设备
            </el-button>
          </el-space>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
const deviceCount = ref(0)
const taskCount = ref(0)
const workOrderCount = ref(0)
const pendingApprovalCount = ref(0)
const deviceStatusData = ref([])
const notifications = ref([])

const loadData = async () => {
  try {
    const [devicesRes, tasksRes, workOrdersRes, notificationsRes] = await Promise.all([
      axios.get('/api/devices'),
      axios.get('/api/tasks'),
      axios.get('/api/workorders'),
      axios.get('/api/notifications')
    ])
    
    deviceCount.value = devicesRes.data.length
    taskCount.value = tasksRes.data.length
    workOrderCount.value = workOrdersRes.data.length
    pendingApprovalCount.value = workOrdersRes.data.filter(w => w.status === 'PENDING_APPROVAL').length
    notifications.value = notificationsRes.data

    const statusCount = {}
    devicesRes.data.forEach(d => {
      statusCount[d.status] = (statusCount[d.status] || 0) + 1
    })
    
    const statusMap = {
      NORMAL: { label: '正常', color: '#67C23A' },
      ABNORMAL: { label: '异常', color: '#E6A23C' },
      IN_REPAIR: { label: '维修中', color: '#F56C6C' },
      LOCKED: { label: '锁定', color: '#909399' }
    }

    deviceStatusData.value = Object.entries(statusCount).map(([key, value]) => ({
      label: statusMap[key]?.label || key,
      value,
      percentage: Math.round((value / devicesRes.data.length) * 100),
      color: statusMap[key]?.color || '#409EFF'
    }))
  } catch (error) {
    console.error('加载数据失败', error)
  }
}

const generateTasks = async () => {
  try {
    await axios.post('/api/tasks/generate')
    ElMessage.success('巡检任务生成成功')
    loadData()
  } catch (error) {
    ElMessage.error('生成任务失败')
  }
}

const clearNotifications = async () => {
  try {
    await axios.delete('/api/notifications')
    notifications.value = []
    ElMessage.success('通知已清空')
  } catch (error) {
    ElMessage.error('清空失败')
  }
}

onMounted(() => {
  loadData()
  setInterval(loadData, 30000)
})
</script>