<template>
  <div>
    <el-card shadow="hover">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>设备列表</span>
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            添加设备
          </el-button>
        </div>
      </template>
      
      <el-table :data="devices" border stripe>
        <el-table-column prop="name" label="设备名称" width="180" />
        <el-table-column prop="type" label="设备类型" width="120" />
        <el-table-column prop="area" label="所属区域" width="100" />
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskTagType(row.riskLevel)">{{ getRiskLabel(row.riskLevel) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="consecutiveAbnormalCount" label="连续异常次数" width="120" />
        <el-table-column prop="description" label="描述" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="editDevice(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteDevice(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑设备' : '添加设备'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="设备名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="设备类型">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="电气设备" value="电气设备" />
            <el-option label="机械设备" value="机械设备" />
            <el-option label="特种设备" value="特种设备" />
            <el-option label="通用设备" value="通用设备" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属区域">
          <el-select v-model="form.area" style="width: 100%">
            <el-option label="A区" value="A区" />
            <el-option label="B区" value="B区" />
            <el-option label="C区" value="C区" />
            <el-option label="D区" value="D区" />
          </el-select>
        </el-form-item>
        <el-form-item label="风险等级">
          <el-select v-model="form.riskLevel" style="width: 100%">
            <el-option label="高风险" value="HIGH" />
            <el-option label="中风险" value="MEDIUM" />
            <el-option label="低风险" value="LOW" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveDevice">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const devices = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({})

const loadDevices = async () => {
  try {
    const res = await axios.get('/api/devices')
    devices.value = res.data
  } catch (error) {
    ElMessage.error('加载设备失败')
  }
}

const showAddDialog = () => {
  isEdit.value = false
  form.value = {
    name: '',
    type: '',
    area: '',
    riskLevel: '',
    description: ''
  }
  dialogVisible.value = true
}

const editDevice = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const saveDevice = async () => {
  try {
    if (isEdit.value) {
      await axios.put('/api/devices', form.value)
      ElMessage.success('更新成功')
    } else {
      await axios.post('/api/devices', form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadDevices()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteDevice = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该设备吗？', '提示', {
      type: 'warning'
    })
    await axios.delete(`/api/devices/${id}`)
    ElMessage.success('删除成功')
    loadDevices()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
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
  const map = { NORMAL: '正常', ABNORMAL: '异常', IN_REPAIR: '维修中', LOCKED: '锁定' }
  return map[status] || status
}

const getStatusTagType = (status) => {
  const map = { NORMAL: 'success', ABNORMAL: 'warning', IN_REPAIR: 'danger', LOCKED: 'info' }
  return map[status] || 'info'
}

onMounted(loadDevices)
</script>