<script setup>
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header><span>菜品列表</span></template>
      <el-table :data="[]" empty-text="暂无数据">
        <el-table-column prop="name" label="菜品名称" />
        <el-table-column prop="categoryName" label="分类" />
        <el-table-column prop="price" label="价格" />
        <el-table-column prop="status" label="状态" />
        <el-table-column label="操作" />
      </el-table>
    </el-card>
  </div>
</template>