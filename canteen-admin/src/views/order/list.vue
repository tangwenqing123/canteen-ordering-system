<script setup>
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header><span>预约订单</span></template>
      <el-table :data="[]" empty-text="暂无数据">
        <el-table-column prop="orderNo" label="订单号" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="department" label="部门" />
        <el-table-column prop="mealType" label="餐段" />
        <el-table-column prop="totalAmount" label="金额" />
        <el-table-column prop="status" label="状态" />
        <el-table-column label="操作" />
      </el-table>
    </el-card>
  </div>
</template>