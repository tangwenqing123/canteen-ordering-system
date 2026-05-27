<script setup>
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header><span>问卷列表</span></template>
      <el-table :data="[]" empty-text="暂无数据">
        <el-table-column prop="title" label="问卷标题" />
        <el-table-column prop="status" label="状态" />
        <el-table-column prop="beginTime" label="开始时间" />
        <el-table-column prop="endTime" label="结束时间" />
        <el-table-column label="操作" />
      </el-table>
    </el-card>
  </div>
</template>