<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getFeedbacks, replyFeedback } from '@/api/feedback'

const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({ status: '', feedbackType: '', keyword: '' })
const pagination = reactive({ page: 1, pageSize: 20, total: 0 })

const replyVisible = ref(false)
const replyForm = reactive({ id: null, replyContent: '' })
const replySubmitting = ref(false)

const loadData = async () => {
  loading.value = true
  try {
    const params = { page: pagination.page, pageSize: pagination.pageSize }
    if (searchForm.status !== '') params.status = searchForm.status
    if (searchForm.feedbackType) params.feedbackType = searchForm.feedbackType
    if (searchForm.keyword) params.keyword = searchForm.keyword
    const res = await getFeedbacks(params)
    tableData.value = res.data.list
    pagination.total = res.data.total
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.page = 1; loadData() }
const handleReset = () => { Object.assign(searchForm, { status: '', feedbackType: '', keyword: '' }); handleSearch() }

const handleReply = (row) => {
  replyForm.id = row.id
  replyForm.replyContent = row.replyContent || ''
  replyVisible.value = true
}

const handleReplySubmit = async () => {
  if (!replyForm.replyContent) { ElMessage.warning('请输入回复内容'); return }
  replySubmitting.value = true
  try {
    await replyFeedback(replyForm.id, { replyContent: replyForm.replyContent })
    ElMessage.success('回复成功')
    replyVisible.value = false
    loadData()
  } finally {
    replySubmitting.value = false
  }
}

const handleSizeChange = (val) => { pagination.pageSize = val; loadData() }
const handleCurrentChange = (val) => { pagination.page = val; loadData() }

onMounted(() => loadData())
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header><span>意见反馈</span></template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:120px">
            <el-option label="待回复" :value="0" /><el-option label="已回复" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-input v-model="searchForm.feedbackType" placeholder="反馈类型" clearable />
        </el-form-item>
        <el-form-item label="关键词"><el-input v-model="searchForm.keyword" placeholder="搜索内容" clearable /></el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" empty-text="暂无数据">
        <el-table-column prop="feedbackType" label="类型" width="120"><template #default="{ row }"><el-tag>{{ row.feedbackType }}</el-tag></template></el-table-column>
        <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="userName" label="提交人" width="100" />
        <el-table-column prop="isAnonymous" label="匿名" width="70"><template #default="{ row }">{{ row.isAnonymous ? '是' : '否' }}</template></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'warning'">{{ row.status === 1 ? '已回复' : '待回复' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleReply(row)">{{ row.status === 1 ? '查看/编辑回复' : '回复' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pagination.page" v-model:page-size="pagination.pageSize"
        :total="pagination.total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange" @current-change="handleCurrentChange" style="margin-top:16px;justify-content:flex-end"
      />
    </el-card>

    <el-dialog v-model="replyVisible" title="回复反馈" width="500px">
      <el-form :model="replyForm">
        <el-form-item label="回复内容">
          <el-input v-model="replyForm.replyContent" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="replySubmitting" @click="handleReplySubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
