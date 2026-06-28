<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getConsumptions } from '@/api/consumption'
import { formatMoney } from '@/utils/format'

const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({ employeeNo: '', department: '', startDate: '', endDate: '' })
const pagination = reactive({ page: 1, pageSize: 20, total: 0 })

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize
    }
    if (searchForm.employeeNo) params.employeeNo = searchForm.employeeNo
    if (searchForm.department) params.department = searchForm.department
    if (searchForm.startDate) params.startDate = searchForm.startDate
    if (searchForm.endDate) params.endDate = searchForm.endDate
    const res = await getConsumptions(params)
    tableData.value = res.data.records
    pagination.total = res.data.total
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.employeeNo = ''
  searchForm.department = ''
  searchForm.startDate = ''
  searchForm.endDate = ''
  handleSearch()
}

const handleSizeChange = (val) => {
  pagination.pageSize = val
  loadData()
}

const handleCurrentChange = (val) => {
  pagination.page = val
  loadData()
}

onMounted(() => loadData())
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header><span>消费记录</span></template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="工号"><el-input v-model="searchForm.employeeNo" placeholder="请输入工号" clearable /></el-form-item>
        <el-form-item label="部门"><el-input v-model="searchForm.department" placeholder="请输入部门" clearable /></el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker v-model="searchForm.startDate" type="date" placeholder="开始日期" value-format="YYYY-MM-DD" />
          <span style="margin:0 8px">-</span>
          <el-date-picker v-model="searchForm.endDate" type="date" placeholder="结束日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" empty-text="暂无数据">
        <el-table-column prop="employeeNo" label="工号" width="120" />
        <el-table-column prop="userName" label="姓名" width="100" />
        <el-table-column prop="department" label="部门" width="120" />
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="amount" label="金额" width="100"><template #default="{ row }">{{ formatMoney(row.amount) }}</template></el-table-column>
        <el-table-column prop="consumptionDate" label="消费日期" width="120" />
        <el-table-column prop="mealTypeName" label="餐段" width="80" />
      </el-table>
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top:16px;justify-content:flex-end"
      />
    </el-card>
  </div>
</template>
