<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrders, markPickup } from '@/api/order'
import { formatMoney } from '@/utils/format'
import { getOrderStatusTag, getMealTypeText } from '@/utils/constants'

interface OrderRow {
  id: number
  orderNo: string
  userName: string
  department: string
  mealType: number
  totalAmount: number
  status: number
  pickupTime: string
  createdAt: string
}

interface SearchForm {
  menuDate: string
  mealType: string
  status: string
  department: string
  keyword: string
}

const loading = ref(false)
const tableData = ref<OrderRow[]>([])
const searchForm = reactive<SearchForm>({ menuDate: '', mealType: '', status: '', department: '', keyword: '' })
const pagination = reactive({ page: 1, pageSize: 20, total: 0 })

const loadData = async () => {
  loading.value = true
  try {
    const params: Record<string, string | number> = { page: pagination.page, pageSize: pagination.pageSize }
    if (searchForm.menuDate) params.menuDate = searchForm.menuDate
    if (searchForm.mealType) params.mealType = searchForm.mealType
    if (searchForm.status !== '') params.status = searchForm.status
    if (searchForm.department) params.department = searchForm.department
    if (searchForm.keyword) params.keyword = searchForm.keyword
    const res = await getOrders(params)
    tableData.value = (res.data.records as OrderRow[]) || []
    pagination.total = res.data.total as number
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.page = 1; loadData() }
const handleReset = () => { Object.assign(searchForm, { menuDate: '', mealType: '', status: '', department: '', keyword: '' }); handleSearch() }

const handlePickup = (row: OrderRow) => {
  ElMessageBox.confirm('确定标记为已取餐吗？', '提示', { type: 'info' }).then(async () => {
    await markPickup(row.id)
    ElMessage.success('已标记取餐')
    loadData()
  }).catch(() => {})
}

const handleSizeChange = (val: number) => { pagination.pageSize = val; loadData() }
const handleCurrentChange = (val: number) => { pagination.page = val; loadData() }

onMounted(() => loadData())
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header><span>预约订单</span></template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="日期">
          <el-date-picker v-model="searchForm.menuDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="餐段">
          <el-select v-model="searchForm.mealType" placeholder="全部" clearable style="width:100px">
            <el-option label="早餐" :value="1" /><el-option label="午餐" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width:100px">
            <el-option label="已预约" :value="1" /><el-option label="已取餐" :value="2" /><el-option label="已取消" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="部门"><el-input v-model="searchForm.department" placeholder="部门" clearable /></el-form-item>
        <el-form-item label="关键词"><el-input v-model="searchForm.keyword" placeholder="姓名/工号" clearable /></el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="tableData" empty-text="暂无数据">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="userName" label="姓名" width="100" />
        <el-table-column prop="department" label="部门" width="120" />
        <el-table-column label="餐段" width="80"><template #default="{ row }">{{ getMealTypeText(row.mealType) }}</template></el-table-column>
        <el-table-column prop="totalAmount" label="金额" width="100"><template #default="{ row }">{{ formatMoney(row.totalAmount) }}</template></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }"><el-tag :type="getOrderStatusTag(row.status).type">{{ getOrderStatusTag(row.status).text }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="pickupTime" label="取餐时间" width="130" />
        <el-table-column prop="createdAt" label="下单时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" type="success" link @click="handlePickup(row)">标记取餐</el-button>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pagination.page" v-model:page-size="pagination.pageSize"
        :total="pagination.total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange" @current-change="handleCurrentChange" style="margin-top:16px;justify-content:flex-end"
      />
    </el-card>
  </div>
</template>
