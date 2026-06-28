<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getSurveyDetail, createSurvey, updateSurvey } from '@/api/survey'

const route = useRoute()
const router = useRouter()
const surveyId = route.params.id
const isEdit = ref(!!surveyId && surveyId !== 'new')

const loading = ref(false)
const saving = ref(false)
const form = reactive({
  title: '',
  description: '',
  startTime: '',
  endTime: '',
  questions: []
})

const questionTypes = [
  { value: 1, label: '单选题' },
  { value: 2, label: '多选题' },
  { value: 3, label: '填空题' }
]

const loadSurvey = async () => {
  if (!isEdit.value) return
  loading.value = true
  try {
    const detailRes = await getSurveyDetail(surveyId)
    const survey = detailRes.data
    if (survey) {
      form.title = survey.title || ''
      form.description = survey.description || ''
      form.startTime = survey.startTime || ''
      form.endTime = survey.endTime || ''
      if (survey.questions) {
        form.questions = survey.questions.map(q => ({
          id: q.id,
          title: q.title,
          questionType: q.questionType,
          options: q.options || [],
          isRequired: q.isRequired || 1,
          sortOrder: q.sortOrder || 0
        }))
      }
    }
  } finally {
    loading.value = false
  }
}

const addQuestion = () => {
  form.questions.push({
    id: null,
    title: '',
    questionType: 1,
    options: [''],
    isRequired: 1,
    sortOrder: form.questions.length + 1
  })
}

const removeQuestion = (index) => {
  form.questions.splice(index, 1)
}

const addOption = (qIndex) => {
  form.questions[qIndex].options.push('')
}

const removeOption = (qIndex, oIndex) => {
  form.questions[qIndex].options.splice(oIndex, 1)
}

const moveUp = (index) => {
  if (index === 0) return
  const temp = form.questions[index]
  form.questions[index] = form.questions[index - 1]
  form.questions[index - 1] = temp
}

const moveDown = (index) => {
  if (index === form.questions.length - 1) return
  const temp = form.questions[index]
  form.questions[index] = form.questions[index + 1]
  form.questions[index + 1] = temp
}

const handleQuestionTypeChange = (qIndex) => {
  const q = form.questions[qIndex]
  if (q.questionType === 3) {
    q.options = []
  } else if (q.options.length === 0) {
    q.options = ['']
  }
}

const handleSave = async () => {
  if (!form.title) { ElMessage.warning('请输入问卷标题'); return }
  if (form.questions.length === 0) { ElMessage.warning('请至少添加一个题目'); return }
  for (let i = 0; i < form.questions.length; i++) {
    const q = form.questions[i]
    if (!q.title) { ElMessage.warning(`第${i + 1}题标题不能为空`); return }
    if ((q.questionType === 1 || q.questionType === 2) && q.options.filter(o => o).length === 0) {
      ElMessage.warning(`第${i + 1}题至少需要一个选项`)
      return
    }
  }

  saving.value = true
  try {
    const data = {
      title: form.title,
      description: form.description,
      startTime: form.startTime || null,
      endTime: form.endTime || null,
      questions: form.questions.map((q, i) => ({
        title: q.title,
        questionType: q.questionType,
        options: q.questionType === 3 ? [] : q.options.filter(o => o),
        isRequired: q.isRequired,
        sortOrder: i + 1
      }))
    }
    if (isEdit.value) {
      await updateSurvey(surveyId, data)
      ElMessage.success('问卷更新成功')
    } else {
      await createSurvey(data)
      ElMessage.success('问卷创建成功')
    }
    router.push('/survey/list')
  } finally {
    saving.value = false
  }
}

const handleCancel = () => {
  router.push('/survey/list')
}

onMounted(() => loadSurvey())
</script>
<template>
  <div class="page-container">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header"><span>{{ isEdit ? '编辑问卷' : '新增问卷' }}</span></div>
      </template>

      <el-form :model="form" label-width="80px" style="max-width:800px">
        <el-form-item label="标题" required><el-input v-model="form.title" placeholder="问卷标题" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="2" placeholder="问卷描述" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="开始时间"><el-date-picker v-model="form.startTime" type="datetime" placeholder="开始时间" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间"><el-date-picker v-model="form.endTime" type="datetime" placeholder="结束时间" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" /></el-form-item>
          </el-col>
        </el-row>

        <el-divider>问卷题目</el-divider>

        <div v-for="(q, qIndex) in form.questions" :key="qIndex" style="background:#f5f7fa;padding:16px;margin-bottom:12px;border-radius:8px;position:relative">
          <div style="display:flex;gap:12px;align-items:center;margin-bottom:8px">
            <span style="font-weight:bold;color:#409EFF">第{{ qIndex + 1 }}题</span>
            <el-select v-model="q.questionType" style="width:120px" @change="handleQuestionTypeChange(qIndex)">
              <el-option v-for="t in questionTypes" :key="t.value" :label="t.label" :value="t.value" />
            </el-select>
            <el-input v-model="q.title" placeholder="题目标题" style="flex:1" />
            <el-switch v-model="q.isRequired" :active-value="1" :inactive-value="0" active-text="必填" />
            <el-button-group>
              <el-button size="small" :disabled="qIndex === 0" @click="moveUp(qIndex)">上移</el-button>
              <el-button size="small" :disabled="qIndex === form.questions.length - 1" @click="moveDown(qIndex)">下移</el-button>
            </el-button-group>
            <el-button type="danger" size="small" @click="removeQuestion(qIndex)">删除</el-button>
          </div>

          <div v-if="q.questionType !== 3" style="padding-left:24px">
            <div v-for="(opt, oIndex) in q.options" :key="oIndex" style="display:flex;gap:8px;align-items:center;margin-bottom:4px">
              <span style="color:#909399;font-size:13px">选项{{ String.fromCharCode(65 + oIndex) }}</span>
              <el-input v-model="q.options[oIndex]" placeholder="选项内容" style="width:200px" size="small" />
              <el-button type="danger" link size="small" @click="removeOption(qIndex, oIndex)" :disabled="q.options.length <= 1">删除</el-button>
            </div>
            <el-button type="primary" link size="small" @click="addOption(qIndex)">+ 添加选项</el-button>
          </div>
        </div>

        <el-button type="primary" @click="addQuestion" style="width:100%">+ 添加题目</el-button>
      </el-form>

      <div style="margin-top:24px;text-align:right">
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存问卷</el-button>
      </div>
    </el-card>
  </div>
</template>
