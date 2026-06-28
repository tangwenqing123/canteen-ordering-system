<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getNotifications, createNotification, publishNotification, deleteNotification } from '@/api/notification'

const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({ status: '', type: '' })
const pagination = reactive({ page: 1, pageSize: 20, total: 0 })

const dialogVisible = ref(false)
const dialogTitle = ref('')
const form = reactive({ id: null, title: '', type: 'SYSTEM', content: '', image: '', isPush: false })
const submitting = ref(false)

const typeOptions = [
  { label: '系统公告', value: 'SYSTEM' },
  { label: '菜谱变更', value: 'MENU' },
  { label: '问卷推送', value: 'SURVEY' }
]

const loadData = async () => {
  loading.value = true
  try {
    const params = { page: pagination.page, pageSize: pagination.pageSize }
    if (searchForm.status !== '') params.status = searchForm.status
    if (searchForm.type) params.type = searchForm.type
    const res = await getNotifications(params)
    tableData.value = res.data.list || []
    pagination.total = res.data.total
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.page = 1; loadData() }
const handleReset = () => { Object.assign(searchForm, { status: '', type: '' }); handleSearch() }

const handleAdd = () => {
  dialogTitle.value = '新增公告'
  Object.assign(form, { id: null, title: '', type: 'SYSTEM', content: '', image: '', isPush: false })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑公告'
  Object.assign(form, { id: row.id, title: row.title, type: row.type, content: row.content, image: row.image || '', isPush: false })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.title) { ElMessage.warning('请输入标题'); return }
  if (!form.content) { ElMessage.warning('请输入内容'); return }
  submitting.value = true
  try {
    const data = { title: form.title, type: form.type, content: form.content, image: form.image, isPush: form.isPush }
    if (form.id) {
      await deleteNotification(form.id)
      await createNotification(data)
      ElMessage.success('更新成功')
    } else {
      await createNotification(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handlePublish = (row) => {
  ElMessageBox.confirm('确定发布该公告吗？', '提示', { type: 'info' }).then(async () => {
    await publishNotification(row.id)
    ElMessage.success('发布成功')
    loadData()
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该公告吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteNotification(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const getTypeText = (type) => {
  const opt = typeOptions.find(o => o.value === type)
  return opt ? opt.label : '系统公告'
}

const handleSizeChange = (val) => { pagination.pageSize = val; loadData() }
const handleCurrentChange = (val) => { pagination.page = val; loadData() }

onMounted(() => loadData())
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header"><span>通知公告</span><el-button type="primary" @click="handleAdd">新增公告</el-button></div>
      </template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:100px">
            <el-option label="草稿" :value="0" /><el-option label="已发布" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.type" placeholder="全部" clearable style="width:120px">
            <el-option v-for="t in typeOptions" :key="t.value" :label="t.label" :value="t.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" empty-text="暂无数据">
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }"><el-tag>{{ getTypeText(row.type) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '已发布' : '草稿' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="publishedAt" label="发布时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status !== 1" type="success" link @click="handlePublish(row)">发布</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题"><el-input v-model="form.title" placeholder="公告标题" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width:100%">
            <el-option v-for="t in typeOptions" :key="t.value" :label="t.label" :value="t.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="5" placeholder="公告内容" /></el-form-item>
        <el-form-item label="图片"><el-input v-model="form.image" placeholder="图片URL（可选）" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
