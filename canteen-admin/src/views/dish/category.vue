<script setup>
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header><span>菜品分类</span></template>
      <el-table :data="[]" empty-text="暂无数据">
        <el-table-column prop="name" label="分类名称" />
        <el-table-column prop="sortOrder" label="排序" />
        <el-table-column prop="status" label="状态" />
        <el-table-column label="操作" />
      </el-table>
    </el-card>
  </div>
</template>