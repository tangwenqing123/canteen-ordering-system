<script setup>
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header><span>通知公告</span></template>
      <el-table :data="[]" empty-text="暂无数据">
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="notifyType" label="类型" />
        <el-table-column prop="status" label="状态" />
        <el-table-column prop="publishTime" label="发布时间" />
        <el-table-column label="操作" />
      </el-table>
    </el-card>
  </div>
</template>