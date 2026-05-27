<script setup>
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header><span>菜品规格</span></template>
      <el-table :data="[]" empty-text="暂无数据">
        <el-table-column prop="dishName" label="菜品" />
        <el-table-column prop="name" label="规格名称" />
        <el-table-column prop="price" label="价格" />
        <el-table-column prop="stock" label="库存" />
        <el-table-column label="操作" />
      </el-table>
    </el-card>
  </div>
</template>