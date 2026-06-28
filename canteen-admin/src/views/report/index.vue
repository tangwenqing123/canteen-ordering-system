<script setup>
import { ref, computed, onMounted } from 'vue'
import { getDailyReport, getWeeklyReport, getCustomReport, exportReport } from '@/api/report'
import { formatMoney } from '@/utils/format'
import { ElMessage } from 'element-plus'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, BarChart, LineChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'

use([CanvasRenderer, PieChart, BarChart, LineChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const rangeType = ref('today')
const customStart = ref('')
const customEnd = ref('')
const loading = ref(false)
const report = ref({ totalOrders: 0, totalAmount: 0, categoryBreakdown: [], dailyTrend: [], departmentContribution: [] })

const today = computed(() => new Date().toISOString().split('T')[0])

const monday = computed(() => {
  const d = new Date()
  d.setDate(d.getDate() - d.getDay() + 1)
  return d.toISOString().split('T')[0]
})

const loadReport = async () => {
  loading.value = true
  try {
    let res
    if (rangeType.value === 'today') {
      res = await getDailyReport(today.value)
    } else if (rangeType.value === 'week') {
      res = await getWeeklyReport(monday.value)
    } else {
      if (!customStart.value || !customEnd.value) {
        ElMessage.warning('请选择日期范围')
        return
      }
      res = await getCustomReport(customStart.value, customEnd.value)
    }
    report.value = res.data
  } finally {
    loading.value = false
  }
}

const handleExport = async () => {
  try {
    let start, end
    if (rangeType.value === 'today') {
      start = end = today.value
    } else if (rangeType.value === 'week') {
      start = monday.value
      const d = new Date(start)
      d.setDate(d.getDate() + 6)
      end = d.toISOString().split('T')[0]
    } else {
      start = customStart.value
      end = customEnd.value
    }
    const res = await exportReport(start, end)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `报表_${start}_${end}.xlsx`
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error('导出失败')
  }
}

const categoryPieOption = computed(() => {
  const data = report.value.categoryBreakdown.map(item => ({
    name: item.categoryName,
    value: item.count
  }))
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c}份 ({d}%)' },
    legend: { orient: 'vertical', right: 10, top: 'center' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['40%', '50%'],
      data,
      emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.5)' } }
    }]
  }
})

const trendBarOption = computed(() => {
  const dates = report.value.dailyTrend.map(p => p.date)
  const counts = report.value.dailyTrend.map(p => p.orderCount)
  const amounts = report.value.dailyTrend.map(p => p.amount)
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['订单数', '金额'] },
    xAxis: { type: 'category', data: dates, axisLabel: { rotate: 30 } },
    yAxis: [
      { type: 'value', name: '订单数', minInterval: 1 },
      { type: 'value', name: '金额' }
    ],
    series: [
      { name: '订单数', type: 'bar', data: counts, itemStyle: { color: '#409EFF' } },
      { name: '金额', type: 'line', yAxisIndex: 1, data: amounts, itemStyle: { color: '#67C23A' } }
    ]
  }
})

const deptBarOption = computed(() => {
  const names = report.value.departmentContribution.map(d => d.department)
  const values = report.value.departmentContribution.map(d => d.count)
  return {
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: names, axisLabel: { rotate: 30 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{ type: 'bar', data: values, itemStyle: { color: '#E6A23C' } }]
  }
})

onMounted(() => loadReport())
</script>

<template>
  <div class="report-page" v-loading="loading">
    <div class="toolbar">
      <el-radio-group v-model="rangeType" @change="loadReport">
        <el-radio-button value="today">今日</el-radio-button>
        <el-radio-button value="week">本周</el-radio-button>
        <el-radio-button value="custom">自定义</el-radio-button>
      </el-radio-group>
      <template v-if="rangeType === 'custom'">
        <el-date-picker v-model="customStart" type="date" placeholder="开始日期" style="margin-left: 12px" />
        <el-date-picker v-model="customEnd" type="date" placeholder="结束日期" style="margin-left: 8px" />
        <el-button type="primary" @click="loadReport" style="margin-left: 8px">查询</el-button>
      </template>
      <el-button type="success" @click="handleExport" style="margin-left: auto">导出Excel</el-button>
    </div>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="8">
        <el-card>
          <div class="stat-label">总订单数</div>
          <div class="stat-value">{{ report.totalOrders }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <div class="stat-label">总金额</div>
          <div class="stat-value">{{ formatMoney(report.totalAmount) }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <div class="stat-label">周期</div>
          <div class="stat-value" style="font-size: 14px">{{ report.period?.start }} ~ {{ report.period?.end }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header><span>品类占比</span></template>
          <v-chart :option="categoryPieOption" style="height: 350px" autoresize />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header><span>部门贡献</span></template>
          <v-chart :option="deptBarOption" style="height: 350px" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px">
      <template #header><span>每日趋势</span></template>
      <v-chart :option="trendBarOption" style="height: 350px" autoresize />
    </el-card>
  </div>
</template>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}
.stat-label {
  font-size: 14px;
  color: #909399;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  margin-top: 8px;
}
</style>
