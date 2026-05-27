<script setup>
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header><span>人员管理</span></template>
      <el-table :data="[]" empty-text="暂无数据">
        <el-table-column prop="employeeNo" label="工号" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="department" label="部门" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="status" label="状态" />
        <el-table-column label="操作" />
      </el-table>
    </el-card>
  </div>
</template>