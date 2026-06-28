<script setup>
import { ref, onMounted } from 'vue'
import { getOrderStatistics, getOrders } from '@/api/order'
import { formatMoney } from '@/utils/format'
import { getOrderStatusTag, getMealTypeText } from '@/utils/constants'

const stats = ref([
  { label: '今日早餐预定', value: 0, color: '#409EFF' },
  { label: '今日午餐预定', value: 0, color: '#67C23A' },
  { label: '今日合计', value: 0, color: '#E6A23C' }
])

const loading = ref(false)
const tableData = ref([])

const loadData = async () => {
  try {
    const statRes = await getOrderStatistics()
    const s = statRes.data
    stats.value[0].value = s.breakfastCount || 0
    stats.value[1].value = s.lunchCount || 0
    stats.value[2].value = s.totalCount || 0
  } catch (e) { /* ignore */ }

  loading.value = true
  try {
    const today = new Date().toISOString().split('T')[0]
    const res = await getOrders({ menuDate: today, pageSize: 100 })
    tableData.value = res.data.records || []
  } finally {
    loading.value = false
  }
}

onMounted(() => loadData())
</script>

<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="8" v-for="item in stats" :key="item.label">
        <el-card :style="{ borderTop: `3px solid ${item.color}` }">
          <div class="stat-label">{{ item.label }}</div>
          <div class="stat-value">{{ item.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px">
      <template #header><span>今日订单列表</span></template>
      <el-table v-loading="loading" :data="tableData" empty-text="暂无数据">
        <el-table-column prop="userName" label="姓名" width="100" />
        <el-table-column prop="department" label="部门" width="120" />
        <el-table-column label="餐段" width="80"><template #default="{ row }">{{ getMealTypeText(row.mealType) }}</template></el-table-column>
        <el-table-column prop="totalAmount" label="金额" width="100"><template #default="{ row }">{{ formatMoney(row.totalAmount) }}</template></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }"><el-tag :type="getOrderStatusTag(row.status).type">{{ getOrderStatusTag(row.status).text }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="pickupTime" label="取餐时间" width="130" />
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.stat-label { font-size: 14px; color: #909399; }
.stat-value { font-size: 28px; font-weight: bold; margin-top: 8px; }
</style>
