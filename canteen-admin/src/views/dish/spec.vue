<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSpecs, createSpec, updateSpec, deleteSpec, getAdminDishes } from '@/api/dish'

const loading = ref(false)
const tableData = ref([])
const dishList = ref([])
const searchDishId = ref(null)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const form = reactive({ id: null, dishId: null, name: '', price: 0, stock: 0 })
const submitting = ref(false)

const loadData = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchDishId.value) params.dishId = searchDishId.value
    const res = await getSpecs(params)
    tableData.value = res.data
  } finally {
    loading.value = false
  }
}

const loadDishes = async () => {
  const res = await getAdminDishes({ pageSize: 999 })
  dishList.value = (res.data.records || []).filter(d => d.status === 1)
}

const handleAdd = () => {
  dialogTitle.value = '新增规格'
  isEdit.value = false
  Object.assign(form, { id: null, dishId: null, name: '', price: 0, stock: 0 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑规格'
  isEdit.value = true
  Object.assign(form, { id: row.id, dishId: row.dishId, name: row.name, price: row.price, stock: row.stock })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.dishId) { ElMessage.warning('请选择菜品'); return }
  if (!form.name) { ElMessage.warning('请输入规格名称'); return }
  submitting.value = true
  try {
    const data = { dishId: form.dishId, name: form.name, price: form.price, stock: form.stock }
    if (isEdit.value) {
      await updateSpec(form.id, data)
      ElMessage.success('更新成功')
    } else {
      await createSpec(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该规格吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteSpec(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const getDishName = (dishId) => {
  const d = dishList.value.find(d => d.id === dishId)
  return d ? d.name : ''
}

onMounted(() => { loadData(); loadDishes() })
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header"><span>菜品规格</span><el-button type="primary" @click="handleAdd">新增规格</el-button></div>
      </template>
      <el-form :inline="true" class="search-form">
        <el-form-item label="菜品">
          <el-select v-model="searchDishId" placeholder="全部" clearable @change="loadData" style="width:200px">
            <el-option v-for="d in dishList" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" empty-text="暂无数据">
        <el-table-column label="菜品" width="150"><template #default="{ row }">{{ getDishName(row.dishId) }}</template></el-table-column>
        <el-table-column prop="name" label="规格名称" width="120" />
        <el-table-column prop="price" label="价格" width="100" />
        <el-table-column prop="stock" label="库存" width="100" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="450px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="菜品"><el-select v-model="form.dishId" placeholder="请选择菜品" style="width:100%"><el-option v-for="d in dishList" :key="d.id" :label="d.name" :value="d.id" /></el-select></el-form-item>
        <el-form-item label="规格名称"><el-input v-model="form.name" placeholder="如: 大份" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
