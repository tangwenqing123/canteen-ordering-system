<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getDateConfig, updateDateConfig } from '@/api/order'

const loading = ref(false)
const configList = ref([])
const saving = ref(false)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getDateConfig()
    configList.value = res.data
  } finally {
    loading.value = false
  }
}

const handleSave = async () => {
  saving.value = true
  try {
    const data = []
    groupedConfig.value.forEach(g => {
      data.push({ date: g.date, mealType: 1, isOpen: g.breakfast })
      data.push({ date: g.date, mealType: 2, isOpen: g.lunch })
    })
    await updateDateConfig(data)
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}

// Group by date for display
const groupedConfig = computed(() => {
  const map = {}
  configList.value.forEach(item => {
    if (!map[item.date]) map[item.date] = { date: item.date, breakfast: true, lunch: true }
    if (item.mealType === 1) map[item.date].breakfast = item.isOpen
    if (item.mealType === 2) map[item.date].lunch = item.isOpen
  })
  return Object.values(map)
})

onMounted(() => loadData())
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header"><span>预约日期配置</span><el-button type="primary" :loading="saving" @click="handleSave">保存配置</el-button></div>
      </template>
      <el-table :data="groupedConfig" empty-text="暂无数据" v-loading="loading">
        <el-table-column prop="date" label="日期" width="150" />
        <el-table-column label="早餐" width="120">
          <template #default="{ row }"><el-switch v-model="row.breakfast" /></template>
        </el-table-column>
        <el-table-column label="午餐" width="120">
          <template #default="{ row }"><el-switch v-model="row.lunch" /></template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>
