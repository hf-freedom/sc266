<template>
  <div>
    <el-card shadow="hover">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <div style="display: flex; align-items: center; gap: 20px">
            <span style="font-size: 18px; font-weight: bold">维修工单管理</span>
            <el-badge v-if="pendingApprovalCount > 0" :value="pendingApprovalCount" type="danger" class="item">
              <el-tag type="danger" size="large">待审批工单</el-tag>
            </el-badge>
          </div>
          <el-steps :active="2" finish-status="success" simple style="width: 500px">
            <el-step title="巡检异常" />
            <el-step title="生成工单" />
            <el-step title="主管审批" />
            <el-step title="维修处理" />
            <el-step title="维修完成" />
          </el-steps>
        </div>
      </template>
      
      <el-alert
        v-if="pendingApprovalCount > 0"
        title="高风险设备异常升级提醒"
        type="error"
        :closable="false"
        style="margin-bottom: 20px"
      >
        <template #default>
          <p>⚠️ 当前有 <strong>{{ pendingApprovalCount }}</strong> 个高风险设备异常工单需要主管审批！</p>
          <p>请及时处理，高风险设备在审批期间保持锁定状态，不能被业务占用。</p>
          <el-button type="danger" size="small" style="margin-top: 10px" @click="filterPendingApproval">
            立即处理待审批工单
          </el-button>
        </template>
      </el-alert>
      
      <el-alert
        title="设备维修锁定说明"
        type="warning"
        :closable="false"
        style="margin-bottom: 20px"
      >
        <template #default>
          <p>1. 巡检发现设备异常后，自动生成维修工单并锁定设备状态</p>
          <p>2. <strong style="color: #f56c6c">高风险设备需要主管审批后才能进入维修状态</strong></p>
          <p>3. 维修期间设备状态为"维修中"，不能被业务占用</p>
          <p>4. 维修完成后设备状态自动恢复为"正常"</p>
        </template>
      </el-alert>
      
      <div style="margin-bottom: 20px; display: flex; gap: 15px; align-items: center">
        <span>工单状态筛选：</span>
        <el-radio-group v-model="statusFilter" @change="filterWorkOrders">
          <el-radio-button label="ALL">全部工单</el-radio-button>
          <el-radio-button label="PENDING_APPROVAL">
            待审批
            <el-badge v-if="pendingApprovalCount > 0" :value="pendingApprovalCount" type="danger" style="margin-left: 5px" />
          </el-radio-button>
          <el-radio-button label="IN_REPAIR">维修中</el-radio-button>
          <el-radio-button label="WAITING_PARTS">待备件</el-radio-button>
          <el-radio-button label="COMPLETED">已完成</el-radio-button>
        </el-radio-group>
      </div>
      
      <el-table :data="filteredWorkOrders" border stripe>
        <el-table-column prop="deviceName" label="设备名称" width="150">
          <template #default="{ row }">
            <div style="display: flex; align-items: center; gap: 5px">
              <span>{{ row.deviceName }}</span>
              <el-tag v-if="row.status === 'PENDING_APPROVAL'" type="danger" size="small">升级</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskTagType(row.riskLevel)">{{ getRiskLabel(row.riskLevel) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="repairerName" label="维修人员" width="100" />
        <el-table-column prop="status" label="工单状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" effect="dark">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="partsSufficient" label="备件状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.partsSufficient ? 'success' : 'warning'">
              {{ row.partsSufficient ? '备件充足' : '待备件' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="problemDescription" label="问题描述" width="180" show-overflow-tooltip />
        <el-table-column prop="solution" label="解决方案" width="180" show-overflow-tooltip />
        <el-table-column prop="approverName" label="审批人" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="completeTime" label="完成时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.completeTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING_APPROVAL'" 
                       size="small" type="danger" @click="approveOrder(row)">
              <el-icon><Check /></el-icon>
              主管审批
            </el-button>
            <el-button v-if="row.status === 'IN_REPAIR' || row.status === 'APPROVED'" 
                       size="small" type="success" @click="completeOrder(row)">
              <el-icon><Tools /></el-icon>
              完成维修
            </el-button>
            <el-button size="small" type="primary" @click="viewDetail(row)">
              <el-icon><View /></el-icon>
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="approveDialogVisible" title="高风险工单审批" width="650px">
      <el-alert
        title="高风险设备异常审批"
        type="error"
        :closable="false"
        style="margin-bottom: 20px"
      >
        <p>此设备为高风险设备，维修工单需要主管审批确认后方可进行维修。</p>
        <p>审批通过后，设备状态将从"锁定"变更为"维修中"。</p>
      </el-alert>
      
      <el-descriptions :column="2" border v-if="currentOrder" style="margin-bottom: 20px">
        <el-descriptions-item label="设备名称">{{ currentOrder.deviceName }}</el-descriptions-item>
        <el-descriptions-item label="风险等级">
          <el-tag type="danger">{{ getRiskLabel(currentOrder.riskLevel) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="维修人员">{{ currentOrder.repairerName }}</el-descriptions-item>
        <el-descriptions-item label="审批人">{{ currentOrder.approverName }}</el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="2">{{ currentOrder.problemDescription }}</el-descriptions-item>
      </el-descriptions>
      
      <el-form :model="approveForm" label-width="100px">
        <el-form-item label="审批意见" required>
          <el-radio-group v-model="approveForm.approved">
            <el-radio :label="true" border>
              <span style="color: #67c23c">✅ 批准维修</span>
            </el-radio>
            <el-radio :label="false" border>
              <span style="color: #f56c6c">❌ 拒绝申请</span>
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批备注" required>
          <el-input v-model="approveForm.approvalOpinion" type="textarea" :rows="3" placeholder="请填写审批意见，说明批准或拒绝的理由" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApproval" :loading="submitting">
          确认审批
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="completeDialogVisible" title="完成维修" width="600px">
      <el-descriptions :column="2" border v-if="currentOrder" style="margin-bottom: 20px">
        <el-descriptions-item label="设备名称">{{ currentOrder.deviceName }}</el-descriptions-item>
        <el-descriptions-item label="维修人员">{{ currentOrder.repairerName }}</el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="2">{{ currentOrder.problemDescription }}</el-descriptions-item>
      </el-descriptions>
      <el-form :model="completeForm" label-width="100px">
        <el-form-item label="解决方案" required>
          <el-input v-model="completeForm.solution" type="textarea" :rows="4" placeholder="请详细描述维修方案、更换的零件和处理结果" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitComplete">确认完成</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="工单详情" width="750px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="工单编号">{{ currentOrder.id }}</el-descriptions-item>
        <el-descriptions-item label="设备名称">{{ currentOrder.deviceName }}</el-descriptions-item>
        <el-descriptions-item label="风险等级">
          <el-tag :type="getRiskTagType(currentOrder.riskLevel)">{{ getRiskLabel(currentOrder.riskLevel) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="工单状态">
          <el-tag :type="getStatusTagType(currentOrder.status)">{{ getStatusLabel(currentOrder.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="维修人员">{{ currentOrder.repairerName }}</el-descriptions-item>
        <el-descriptions-item label="备件状态">
          <el-tag :type="currentOrder.partsSufficient ? 'success' : 'warning'">
            {{ currentOrder.partsSufficient ? '备件充足' : '待备件' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="2">{{ currentOrder.problemDescription }}</el-descriptions-item>
        <el-descriptions-item label="审批人">{{ currentOrder.approverName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审批意见">{{ currentOrder.approvalOpinion || '-' }}</el-descriptions-item>
        <el-descriptions-item label="解决方案" :span="2">{{ currentOrder.solution || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ formatTime(currentOrder.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="完成时间" :span="2">{{ formatTime(currentOrder.completeTime) }}</el-descriptions-item>
      </el-descriptions>
      
      <div style="margin-top: 20px">
        <h4 style="margin-bottom: 10px; display: flex; align-items: center; gap: 10px">
          <el-icon><Timer /></el-icon>
          工单处理流程
        </h4>
        <el-steps direction="vertical" :active="getCurrentStep(currentOrder)" finish-status="success">
          <el-step title="巡检异常" description="巡检发现设备异常，记录异常信息">
            <template #icon>
              <el-icon><Warning /></el-icon>
            </template>
          </el-step>
          <el-step title="生成工单" description="系统自动生成维修工单，设备状态锁定">
            <template #icon>
              <el-icon><Document /></el-icon>
            </template>
          </el-step>
          <el-step v-if="currentOrder.riskLevel === 'HIGH'" title="主管审批" description="高风险设备需主管审批确认">
            <template #icon>
              <el-icon><User /></el-icon>
            </template>
          </el-step>
          <el-step title="维修处理" description="维修人员进行设备维修处理">
            <template #icon>
              <el-icon><Tools /></el-icon>
            </template>
          </el-step>
          <el-step title="维修完成" description="维修完成，设备状态恢复正常">
            <template #icon>
              <el-icon><CircleCheck /></el-icon>
            </template>
          </el-step>
        </el-steps>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const workOrders = ref([])
const approveDialogVisible = ref(false)
const completeDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentOrderId = ref('')
const currentOrder = ref(null)
const approveForm = ref({ approved: true, approvalOpinion: '' })
const completeForm = ref({ solution: '' })
const statusFilter = ref('ALL')
const submitting = ref(false)

const pendingApprovalCount = computed(() => {
  return workOrders.value.filter(w => w.status === 'PENDING_APPROVAL').length
})

const filteredWorkOrders = computed(() => {
  if (statusFilter.value === 'ALL') {
    return workOrders.value
  }
  return workOrders.value.filter(w => w.status === statusFilter.value)
})

const loadWorkOrders = async () => {
  try {
    const res = await axios.get('/api/workorders')
    workOrders.value = res.data.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
  } catch (error) {
    ElMessage.error('加载工单失败')
  }
}

const filterPendingApproval = () => {
  statusFilter.value = 'PENDING_APPROVAL'
}

const filterWorkOrders = () => {
}

const approveOrder = (row) => {
  currentOrderId.value = row.id
  currentOrder.value = row
  approveForm.value = { approved: true, approvalOpinion: '' }
  approveDialogVisible.value = true
}

const submitApproval = async () => {
  if (!approveForm.value.approvalOpinion) {
    ElMessage.warning('请填写审批意见')
    return
  }
  submitting.value = true
  try {
    await axios.post(`/api/workorders/${currentOrderId.value}/approve`, approveForm.value)
    ElMessage.success(approveForm.value.approved ? '审批通过，设备进入维修状态' : '审批已拒绝，设备状态已恢复')
    approveDialogVisible.value = false
    loadWorkOrders()
  } catch (error) {
    ElMessage.error('审批失败')
  } finally {
    submitting.value = false
  }
}

const completeOrder = (row) => {
  currentOrderId.value = row.id
  currentOrder.value = row
  completeForm.value = { solution: '' }
  completeDialogVisible.value = true
}

const submitComplete = async () => {
  if (!completeForm.value.solution) {
    ElMessage.warning('请填写解决方案')
    return
  }
  try {
    await axios.post(`/api/workorders/${currentOrderId.value}/complete`, completeForm.value)
    ElMessage.success('维修完成，设备状态已恢复正常')
    completeDialogVisible.value = false
    loadWorkOrders()
  } catch (error) {
    ElMessage.error('提交失败')
  }
}

const viewDetail = (row) => {
  currentOrder.value = row
  detailDialogVisible.value = true
}

const getCurrentStep = (order) => {
  const status = order.status
  if (status === 'COMPLETED') return order.riskLevel === 'HIGH' ? 5 : 4
  if (status === 'IN_REPAIR') return order.riskLevel === 'HIGH' ? 3 : 2
  if (status === 'APPROVED') return order.riskLevel === 'HIGH' ? 3 : 2
  if (status === 'WAITING_PARTS') return order.riskLevel === 'HIGH' ? 3 : 2
  if (status === 'PENDING_APPROVAL') return 2
  if (status === 'REJECTED') return 2
  return 1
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

const getStatusTagType = (status) => {
  const map = {
    PENDING_APPROVAL: 'warning',
    APPROVED: '',
    WAITING_PARTS: 'info',
    IN_REPAIR: 'primary',
    COMPLETED: 'success',
    REJECTED: 'danger'
  }
  return map[status] || 'info'
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(loadWorkOrders)
</script>