<template>
  <div>
    <el-card shadow="hover">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>备件管理</span>
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            添加备件
          </el-button>
        </div>
      </template>
      
      <el-table :data="parts" border stripe>
        <el-table-column prop="name" label="备件名称" width="150" />
        <el-table-column prop="model" label="型号" width="150" />
        <el-table-column prop="quantity" label="库存数量" width="120">
          <template #default="{ row }">
            <el-tag :type="row.quantity < row.safeStock ? 'danger' : 'success'">
              {{ row.quantity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="safeStock" label="安全库存" width="100" />
        <el-table-column label="库存状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.quantity < row.safeStock ? 'warning' : 'success'">
              {{ row.quantity < row.safeStock ? '库存不足' : '库存充足' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="updateStock(row, 1)">入库</el-button>
            <el-button size="small" type="warning" @click="updateStock(row, -1)">出库</el-button>
            <el-button size="small" type="danger" @click="deletePart(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑备件' : '添加备件'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="备件名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="型号">
          <el-input v-model="form.model" />
        </el-form-item>
        <el-form-item label="库存数量">
          <el-input-number v-model="form.quantity" :min="0" />
        </el-form-item>
        <el-form-item label="安全库存">
          <el-input-number v-model="form.safeStock" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePart">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const parts = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({})

const loadParts = async () => {
  try {
    const res = await axios.get('/api/parts')
    parts.value = res.data
  } catch (error) {
    ElMessage.error('加载备件失败')
  }
}

const showAddDialog = () => {
  isEdit.value = false
  form.value = {
    name: '',
    model: '',
    quantity: 0,
    safeStock: 5
  }
  dialogVisible.value = true
}

const savePart = async () => {
  try {
    if (isEdit.value) {
      await axios.put('/api/parts', form.value)
      ElMessage.success('更新成功')
    } else {
      await axios.post('/api/parts', form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadParts()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const updateStock = async (row, change) => {
  try {
    await ElMessageBox.confirm(
      `确定要${change > 0 ? '入库' : '出库'}1件${row.name}吗？`,
      '提示',
      { type: 'warning' }
    )
    await axios.put(`/api/parts/${row.id}/stock`, { quantityChange: change })
    ElMessage.success('操作成功')
    loadParts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const deletePart = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该备件吗？', '提示', { type: 'warning' })
    await axios.delete(`/api/parts/${id}`)
    ElMessage.success('删除成功')
    loadParts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(loadParts)
</script>