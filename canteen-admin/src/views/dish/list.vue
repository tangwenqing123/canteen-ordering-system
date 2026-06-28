<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminDishes, createDish, updateDish, deleteDish, getCategories, getSpecs, createSpec, updateSpec, deleteSpec } from '@/api/dish'
import { formatMoney } from '@/utils/format'

const loading = ref(false)
const tableData = ref([])
const categoryList = ref([])
const searchForm = reactive({ keyword: '', categoryId: '', status: '' })
const pagination = reactive({ page: 1, pageSize: 20, total: 0 })

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const form = reactive({ id: null, name: '', categoryId: null, price: 0, image: '', description: '', status: 1 })
const formSpecs = ref([])
const submitting = ref(false)

const specVisible = ref(false)
const specDishId = ref(null)
const specDishName = ref('')
const specList = ref([])
const specDialogVisible = ref(false)
const specForm = reactive({ id: null, dishId: null, name: '', price: 0, stock: 0 })

const loadData = async () => {
  loading.value = true
  try {
    const params = { page: pagination.page, pageSize: pagination.pageSize }
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.categoryId) params.categoryId = searchForm.categoryId
    if (searchForm.status !== '') params.status = searchForm.status
    const res = await getAdminDishes(params)
    tableData.value = res.data.records
    pagination.total = res.data.total
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  const res = await getCategories()
  categoryList.value = res.data || []
}

const handleSearch = () => { pagination.page = 1; loadData() }
const handleReset = () => { Object.assign(searchForm, { keyword: '', categoryId: '', status: '' }); handleSearch() }

const handleAdd = () => {
  dialogTitle.value = '新增菜品'
  isEdit.value = false
  Object.assign(form, { id: null, name: '', categoryId: null, price: 0, image: '', description: '', status: 1 })
  formSpecs.value = []
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑菜品'
  isEdit.value = true
  Object.assign(form, { id: row.id, name: row.name, categoryId: row.categoryId, price: row.price, image: row.image, description: row.description, status: row.status })
  formSpecs.value = (row.specs || []).map(s => ({ name: s.name, price: s.price, stock: s.stock }))
  dialogVisible.value = true
}

const addSpec = () => formSpecs.value.push({ name: '', price: 0, stock: 0 })
const removeSpec = (index) => formSpecs.value.splice(index, 1)

const handleSubmit = async () => {
  if (!form.name) { ElMessage.warning('请输入菜品名称'); return }
  if (!form.categoryId) { ElMessage.warning('请选择分类'); return }
  submitting.value = true
  try {
    const data = { ...form, specs: formSpecs.value }
    if (isEdit.value) {
      await updateDish(form.id, data)
      ElMessage.success('更新成功')
    } else {
      await createDish(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该菜品吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteDish(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleManageSpecs = async (row) => {
  specDishId.value = row.id
  specDishName.value = row.name
  const res = await getSpecs({ dishId: row.id })
  specList.value = res.data || []
  specVisible.value = true
}

const handleSpecAdd = () => {
  Object.assign(specForm, { id: null, dishId: specDishId.value, name: '', price: 0, stock: 0 })
  specDialogVisible.value = true
}

const handleSpecEdit = (row) => {
  Object.assign(specForm, { id: row.id, dishId: row.dishId, name: row.name, price: row.price, stock: row.stock })
  specDialogVisible.value = true
}

const handleSpecDelete = (row) => {
  ElMessageBox.confirm('确定删除该规格吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteSpec(row.id)
    ElMessage.success('删除成功')
    handleManageSpecs({ id: specDishId.value, name: specDishName.value })
  }).catch(() => {})
}

const handleSpecSubmit = async () => {
  if (!specForm.name) { ElMessage.warning('请输入规格名称'); return }
  try {
    const data = { dishId: specForm.dishId, name: specForm.name, price: specForm.price, stock: specForm.stock }
    if (specForm.id) {
      await updateSpec(specForm.id, data)
      ElMessage.success('更新成功')
    } else {
      await createSpec(data)
      ElMessage.success('创建成功')
    }
    specDialogVisible.value = false
    handleManageSpecs({ id: specDishId.value, name: specDishName.value })
  } catch (e) { /* handled by interceptor */ }
}

const handleSizeChange = (val) => { pagination.pageSize = val; loadData() }
const handleCurrentChange = (val) => { pagination.page = val; loadData() }

onMounted(() => { loadData(); loadCategories() })
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header"><span>菜品列表</span><el-button type="primary" @click="handleAdd">新增菜品</el-button></div>
      </template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词"><el-input v-model="searchForm.keyword" placeholder="菜品名称" clearable /></el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="全部" clearable style="width:140px">
            <el-option v-for="c in categoryList" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:100px">
            <el-option label="上架" :value="1" /><el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" empty-text="暂无数据">
        <el-table-column label="图片" width="80">
          <template #default="{ row }"><el-image v-if="row.image" :src="row.image" style="width:50px;height:50px" fit="cover" /><span v-else>-</span></template>
        </el-table-column>
        <el-table-column prop="name" label="菜品名称" width="140" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="price" label="价格" width="100"><template #default="{ row }">{{ formatMoney(row.price) }}</template></el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '上架' : '下架' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handleManageSpecs(row)">规格</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pagination.page" v-model:page-size="pagination.pageSize"
        :total="pagination.total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange" @current-change="handleCurrentChange" style="margin-top:16px;justify-content:flex-end"
      />
    </el-card>

    <!-- Dish Add/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name" placeholder="菜品名称" /></el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width:100%">
            <el-option v-for="c in categoryList" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="图片"><el-input v-model="form.image" placeholder="图片URL" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="2" placeholder="菜品描述" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="上架" inactive-text="下架" /></el-form-item>
        <el-divider>规格配置</el-divider>
        <div v-for="(spec, index) in formSpecs" :key="index" style="display:flex;gap:8px;margin-bottom:8px;align-items:center">
          <el-input v-model="spec.name" placeholder="规格名称" style="width:120px" />
          <el-input-number v-model="spec.price" :min="0" :precision="2" placeholder="价格" style="width:120px" />
          <el-input-number v-model="spec.stock" :min="0" placeholder="库存" style="width:100px" />
          <el-button type="danger" :icon="'Delete'" circle @click="removeSpec(index)" />
        </div>
        <el-button type="primary" link @click="addSpec">+ 添加规格</el-button>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- Spec Management Dialog -->
    <el-dialog v-model="specVisible" :title="`${specDishName} - 规格管理`" width="550px">
      <div style="margin-bottom:12px"><el-button type="primary" @click="handleSpecAdd">添加规格</el-button></div>
      <el-table :data="specList" empty-text="暂无规格">
        <el-table-column prop="name" label="规格名称" width="120" />
        <el-table-column prop="price" label="价格" width="100" />
        <el-table-column prop="stock" label="库存" width="100" />
        <el-table-column label="操作" width="160">
          <template #default="{ row: specRow }">
            <el-button type="primary" link @click="handleSpecEdit(specRow)">编辑</el-button>
            <el-button type="danger" link @click="handleSpecDelete(specRow)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- Spec Add/Edit Dialog -->
    <el-dialog v-model="specDialogVisible" :title="specForm.id ? '编辑规格' : '添加规格'" width="400px">
      <el-form :model="specForm" label-width="80px">
        <el-form-item label="名称"><el-input v-model="specForm.name" placeholder="如: 大份" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="specForm.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="specForm.stock" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="specDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSpecSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
