<template>
  <div>
    <el-card shadow="hover">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>人员管理</span>
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            添加人员
          </el-button>
        </div>
      </template>
      
      <el-table :data="personnel" border stripe>
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="phone" label="电话" width="150" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="skills" label="技能" width="250">
          <template #default="{ row }">
            <el-tag v-for="skill in row.skills" :key="skill" size="small" style="margin: 2px">
              {{ skill }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isSupervisor" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isSupervisor ? 'danger' : 'primary'">
              {{ row.isSupervisor ? '主管' : '员工' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="editPersonnel(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deletePersonnel(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑人员' : '添加人员'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="姓名">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="技能">
          <el-select v-model="form.skills" multiple style="width: 100%">
            <el-option label="基础巡检" value="基础巡检" />
            <el-option label="电气维修" value="电气维修" />
            <el-option label="机械维修" value="机械维修" />
            <el-option label="特种作业" value="特种作业" />
            <el-option label="维修" value="维修" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否主管">
          <el-switch v-model="form.isSupervisor" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePersonnel">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const personnel = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({})

const loadPersonnel = async () => {
  try {
    const res = await axios.get('/api/personnel')
    personnel.value = res.data
  } catch (error) {
    ElMessage.error('加载人员失败')
  }
}

const showAddDialog = () => {
  isEdit.value = false
  form.value = {
    name: '',
    phone: '',
    email: '',
    skills: [],
    isSupervisor: false
  }
  dialogVisible.value = true
}

const editPersonnel = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const savePersonnel = async () => {
  try {
    if (isEdit.value) {
      await axios.put('/api/personnel', form.value)
      ElMessage.success('更新成功')
    } else {
      await axios.post('/api/personnel', form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadPersonnel()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deletePersonnel = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该人员吗？', '提示', { type: 'warning' })
    await axios.delete(`/api/personnel/${id}`)
    ElMessage.success('删除成功')
    loadPersonnel()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(loadPersonnel)
</script>