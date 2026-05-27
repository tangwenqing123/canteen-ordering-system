<script setup>
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header><span>意见反馈</span></template>
      <el-table :data="[]" empty-text="暂无数据">
        <el-table-column prop="feedbackType" label="类型" />
        <el-table-column prop="content" label="内容" />
        <el-table-column prop="status" label="状态" />
        <el-table-column prop="createTime" label="提交时间" />
        <el-table-column label="操作" />
      </el-table>
    </el-card>
  </div>
</template>