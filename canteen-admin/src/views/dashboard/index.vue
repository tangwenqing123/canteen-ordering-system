<script setup>
import { ref } from 'vue'

const stats = ref([
  { label: '今日早餐预定', value: 0, color: '#409EFF' },
  { label: '今日午餐预定', value: 0, color: '#67C23A' },
  { label: '今日合计', value: 0, color: '#E6A23C' }
])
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
      <template #header>
        <span>今日订单列表</span>
      </template>
      <el-table :data="[]" empty-text="暂无数据">
        <el-table-column prop="employeeNo" label="工号" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="department" label="部门" />
        <el-table-column prop="mealType" label="餐段" />
        <el-table-column prop="totalAmount" label="金额" />
        <el-table-column prop="status" label="状态" />
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.stat-label {
  font-size: 14px;
  color: #909399;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  margin-top: 8px;
}
</style>