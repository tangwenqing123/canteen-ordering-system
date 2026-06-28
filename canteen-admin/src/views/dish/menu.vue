<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminDishes, getCategories, getAdminMenus, createMenu, updateMenu } from '@/api/dish'
import { formatMoney } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const configDate = ref(new Date().toISOString().split('T')[0])
const mealType = ref(2)
const menuId = ref(null)
const menuExists = ref(false)

const categories = ref([])
const allDishes = ref([])
const selectedDishIds = ref([])

const loadCategories = async () => {
  const res = await getCategories()
  categories.value = res.data || []
}

const loadDishes = async () => {
  const res = await getAdminDishes({ pageSize: 999, status: 1 })
  allDishes.value = res.data.records || []
}

const loadMenu = async () => {
  loading.value = true
  try {
    const res = await getAdminMenus({ menuDate: configDate.value, mealType: mealType.value, pageSize: 100 })
    const menus = res.data.records || []
    const existing = menus.find(m => m.menuDate === configDate.value && m.mealType === mealType.value)
    if (existing) {
      menuId.value = existing.id
      menuExists.value = true
      selectedDishIds.value = (existing.items || []).map(item => item.dishId)
    } else {
      menuId.value = null
      menuExists.value = false
      selectedDishIds.value = []
    }
  } finally {
    loading.value = false
  }
}

const toggleDish = (dishId) => {
  const idx = selectedDishIds.value.indexOf(dishId)
  if (idx >= 0) {
    selectedDishIds.value.splice(idx, 1)
  } else {
    selectedDishIds.value.push(dishId)
  }
}

const handleSave = async () => {
  saving.value = true
  try {
    const data = {
      menuDate: configDate.value,
      mealType: mealType.value,
      status: 1,
      dishIds: selectedDishIds.value
    }
    if (menuExists.value) {
      await updateMenu(menuId.value, data)
      ElMessage.success('菜谱更新成功')
    } else {
      await createMenu(data)
      ElMessage.success('菜谱发布成功')
    }
    loadMenu()
  } finally {
    saving.value = false
  }
}

// Group dishes by category
const groupedDishes = () => {
  const map = {}
  allDishes.value.forEach(d => {
    const catName = d.categoryName || '未分类'
    if (!map[catName]) map[catName] = []
    map[catName].push(d)
  })
  return Object.entries(map).map(([name, dishes]) => ({ name, dishes }))
}

watch([configDate, mealType], () => loadMenu())

onMounted(() => { loadCategories(); loadDishes(); loadMenu() })
</script>
<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header"><span>发布菜谱</span><el-button type="primary" :loading="saving" @click="handleSave">{{ menuExists ? '更新菜谱' : '发布菜谱' }}</el-button></div>
      </template>
      <el-row :gutter="16" style="margin-bottom:16px">
        <el-col :span="8">
          <el-form-item label="选择日期">
            <el-date-picker v-model="configDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width:100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="餐段">
            <el-radio-group v-model="mealType">
              <el-radio-button :value="1">早餐</el-radio-button>
              <el-radio-button :value="2">午餐</el-radio-button>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>

      <el-divider />

      <div v-loading="loading">
        <div v-for="group in groupedDishes()" :key="group.name" style="margin-bottom:16px">
          <h4 style="margin:0 0 8px;padding:8px 0;border-bottom:1px solid #eee;color:#606266">{{ group.name }}</h4>
          <el-row :gutter="12">
            <el-col v-for="dish in group.dishes" :key="dish.id" :span="6" style="margin-bottom:12px">
              <el-card
                shadow="hover"
                :class="{ 'dish-selected': selectedDishIds.includes(dish.id) }"
                :style="selectedDishIds.includes(dish.id) ? 'border:2px solid #409EFF;cursor:pointer' : 'cursor:pointer'"
                @click="toggleDish(dish.id)"
              >
                <div style="display:flex;align-items:center;gap:8px">
                  <el-image v-if="dish.image" :src="dish.image" style="width:48px;height:48px;border-radius:4px" fit="cover" />
                  <div style="flex:1;overflow:hidden">
                    <div style="font-weight:bold;font-size:14px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">{{ dish.name }}</div>
                    <div style="color:#E6A23C;font-size:13px">{{ formatMoney(dish.price) }}</div>
                  </div>
                  <el-icon v-if="selectedDishIds.includes(dish.id)" color="#409EFF" size="20"><i class="el-icon-check" /></el-icon>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
        <el-empty v-if="allDishes.length === 0" description="暂无可用菜品" />
      </div>

      <el-divider />

      <div style="text-align:right">
        <span style="margin-right:16px;color:#606266">已选 <b style="color:#409EFF">{{ selectedDishIds.length }}</b> 个菜品</span>
        <el-button type="primary" :loading="saving" @click="handleSave">{{ menuExists ? '更新菜谱' : '发布菜谱' }}</el-button>
      </div>
    </el-card>
  </div>
</template>
<style scoped>
.dish-selected { background-color: #ecf5ff; }
</style>
