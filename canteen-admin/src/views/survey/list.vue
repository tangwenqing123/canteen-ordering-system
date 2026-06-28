<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSurveys, createSurvey, publishSurvey, updateSurvey } from '@/api/survey'
import { getSurveyStatusTag } from '@/utils/constants'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const form = reactive({ id: null, title: '', description: '', beginTime: '', endTime: '' })
const submitting = ref(false)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getSurveys()
    tableData.value = res.data.list || res.data || []
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增问卷'
  isEdit.value = false
  Object.assign(form, { id: null, title: '', description: '', beginTime: '', endTime: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑问卷'
  isEdit.value = true
  Object.assign(form, { id: row.id, title: row.title, description: row.description, beginTime: row.beginTime || '', endTime: row.endTime || '' })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.title) { ElMessage.warning('请输入问卷标题'); return }
  submitting.value = true
  try {
    const data = {
      title: form.title,
      description: form.description,
      beginTime: form.beginTime || null,
      endTime: form.endTime || null
    }
    if (isEdit.value) {
      await updateSurvey(form.id, data)
      ElMessage.success('更新成功')
    } else {
      await createSurvey(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handlePublish = (row) => {
  ElMessageBox.confirm('确定发布该问卷吗？发布后员工端可见。', '提示', { type: 'info' }).then(async () => {
    await publishSurvey(row.id)
    ElMessage.success('发布成功')
    loadData()
  }).catch(() => {})
}

const handleConfig = (row) => {
  router.push(`/survey/config/${row.id}`)
}

const handleStat = (row) => {
  router.push(`/survey/stat/${row.id}`)
}

onMounted(() => loadData())
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header"><span>问卷列表</span><el-button type="primary" @click="handleAdd">新增问卷</el-button></div>
      </template>
      <el-table v-loading="loading" :data="tableData" empty-text="暂无数据">
        <el-table-column prop="title" label="问卷标题" min-width="200" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }"><el-tag :type="getSurveyStatusTag(row.status).type">{{ getSurveyStatusTag(row.status).text }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="beginTime" label="开始时间" width="170" />
        <el-table-column prop="endTime" label="结束时间" width="170" />
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link @click="handleConfig(row)">配置题目</el-button>
            <el-button :type="row.status === 1 ? 'warning' : 'info'" link @click="handleStat(row)">统计</el-button>
            <el-button v-if="row.status !== 1" type="success" link @click="handlePublish(row)">发布</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题"><el-input v-model="form.title" placeholder="问卷标题" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" placeholder="问卷描述" /></el-form-item>
        <el-form-item label="开始时间"><el-date-picker v-model="form.beginTime" type="datetime" placeholder="开始时间" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" /></el-form-item>
        <el-form-item label="结束时间"><el-date-picker v-model="form.endTime" type="datetime" placeholder="结束时间" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
