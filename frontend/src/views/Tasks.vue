<template>
  <div>
    <el-card shadow="hover">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>巡检任务列表</span>
          <el-button type="primary" @click="generateTasks">
            <el-icon><Refresh /></el-icon>
            生成巡检任务
          </el-button>
        </div>
      </template>
      
      <el-table :data="tasks" border stripe>
        <el-table-column prop="deviceName" label="设备名称" width="150" />
        <el-table-column prop="deviceType" label="设备类型" width="120" />
        <el-table-column prop="area" label="所属区域" width="100" />
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskTagType(row.riskLevel)">{{ getRiskLabel(row.riskLevel) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="inspectorName" label="巡检人员" width="100" />
        <el-table-column prop="status" label="任务状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isAbnormal" label="巡检结果" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'COMPLETED'" :type="row.isAbnormal ? 'danger' : 'success'">
              {{ row.isAbnormal ? '异常' : '正常' }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="abnormalDescription" label="异常描述" width="180" show-overflow-tooltip />
        <el-table-column prop="planTime" label="计划时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.planTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="actualTime" label="完成时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.actualTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING' || row.status === 'OVERDUE'" 
                       size="small" type="primary" @click="completeTask(row)">
              完成巡检
            </el-button>
            <el-button v-if="row.status === 'COMPLETED' && row.isAbnormal" 
                       size="small" type="warning" @click="viewWorkOrder(row)">
              查看工单
            </el-button>
            <el-button v-if="row.status === 'COMPLETED' && !row.isAbnormal" 
                       size="small" type="success" disabled>
              巡检正常
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="完成巡检" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="是否异常">
          <el-switch v-model="form.isAbnormal" />
        </el-form-item>
        <el-form-item v-if="form.isAbnormal" label="异常描述" required>
          <el-input v-model="form.abnormalDescription" type="textarea" placeholder="请详细描述异常情况" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitComplete">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="workOrderDialogVisible" title="关联维修工单" width="700px">
      <el-descriptions :column="2" border v-if="relatedWorkOrder">
        <el-descriptions-item label="工单编号">{{ relatedWorkOrder.id }}</el-descriptions-item>
        <el-descriptions-item label="设备名称">{{ relatedWorkOrder.deviceName }}</el-descriptions-item>
        <el-descriptions-item label="工单状态">
          <el-tag :type="getStatusTagType(relatedWorkOrder.status)">{{ getWorkOrderStatusLabel(relatedWorkOrder.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="维修人员">{{ relatedWorkOrder.repairerName }}</el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="2">{{ relatedWorkOrder.problemDescription }}</el-descriptions-item>
        <el-descriptions-item label="审批人">{{ relatedWorkOrder.approverName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备件状态">
          <el-tag :type="relatedWorkOrder.partsSufficient ? 'success' : 'warning'">
            {{ relatedWorkOrder.partsSufficient ? '备件充足' : '待备件' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="解决方案" :span="2">{{ relatedWorkOrder.solution || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ formatTime(relatedWorkOrder.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="完成时间" :span="2">{{ formatTime(relatedWorkOrder.completeTime) }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="workOrderDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="goToWorkOrders">前往工单页面</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
const tasks = ref([])
const dialogVisible = ref(false)
const workOrderDialogVisible = ref(false)
const currentTaskId = ref('')
const relatedWorkOrder = ref(null)
const form = ref({
  isAbnormal: false,
  abnormalDescription: ''
})

const loadTasks = async () => {
  try {
    const res = await axios.get('/api/tasks')
    tasks.value = res.data.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
  } catch (error) {
    ElMessage.error('加载任务失败')
  }
}

const generateTasks = async () => {
  try {
    await axios.post('/api/tasks/generate')
    ElMessage.success('巡检任务生成成功')
    loadTasks()
  } catch (error) {
    ElMessage.error('生成任务失败')
  }
}

const completeTask = (row) => {
  currentTaskId.value = row.id
  form.value = {
    isAbnormal: false,
    abnormalDescription: ''
  }
  dialogVisible.value = true
}

const submitComplete = async () => {
  if (form.value.isAbnormal && !form.value.abnormalDescription) {
    ElMessage.warning('请填写异常描述')
    return
  }
  try {
    await axios.post(`/api/tasks/${currentTaskId.value}/complete`, form.value)
    ElMessage.success(form.value.isAbnormal ? '已记录异常并生成维修工单' : '巡检完成')
    dialogVisible.value = false
    loadTasks()
  } catch (error) {
    ElMessage.error('提交失败')
  }
}

const viewWorkOrder = async (row) => {
  try {
    const res = await axios.get('/api/workorders')
    const workOrder = res.data.find(w => w.taskId === row.id)
    if (workOrder) {
      relatedWorkOrder.value = workOrder
      workOrderDialogVisible.value = true
    } else {
      ElMessage.warning('未找到关联工单')
    }
  } catch (error) {
    ElMessage.error('查询工单失败')
  }
}

const goToWorkOrders = () => {
  workOrderDialogVisible.value = false
  router.push('/workorders')
}

const getRiskLabel = (level) => {
  const map = { HIGH: '高风险', MEDIUM: '中风险', LOW: '低风险' }
  return map[level] || level
}

const getRiskTagType = (level) => {
  const map = { HIGH: 'danger', MEDIUM: 'warning', LOW: 'success' }
  return map[level] || 'info'
}

const getStatusLabel = (status) => {
  const map = { PENDING: '待执行', IN_PROGRESS: '进行中', COMPLETED: '已完成', OVERDUE: '逾期' }
  return map[status] || status
}

const getStatusTagType = (status) => {
  const map = { PENDING: '', IN_PROGRESS: 'primary', COMPLETED: 'success', OVERDUE: 'danger' }
  return map[status] || 'info'
}

const getWorkOrderStatusLabel = (status) => {
  const map = {
    PENDING_APPROVAL: '待审批',
    APPROVED: '已批准',
    WAITING_PARTS: '待备件',
    IN_REPAIR: '维修中',
    COMPLETED: '已完成',
    REJECTED: '已拒绝'
  }
  return map[status] || status
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(loadTasks)
</script>