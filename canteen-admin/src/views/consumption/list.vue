<script setup>
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header><span>消费记录</span></template>
      <el-table :data="[]" empty-text="暂无数据">
        <el-table-column prop="employeeNo" label="工号" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="department" label="部门" />
        <el-table-column prop="amount" label="金额" />
        <el-table-column prop="consumptionDate" label="消费日期" />
        <el-table-column prop="mealType" label="餐段" />
      </el-table>
    </el-card>
  </div>
</template>