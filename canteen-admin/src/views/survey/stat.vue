<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { getSurveyStatistics } from '@/api/survey'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, BarChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent } from 'echarts/components'

use([CanvasRenderer, PieChart, BarChart, TitleComponent, TooltipComponent, LegendComponent])

const route = useRoute()
const surveyId = route.params.id

const loading = ref(false)
const stats = ref({ totalCount: 0, questions: [] })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getSurveyStatistics(surveyId)
    stats.value = res.data
  } finally {
    loading.value = false
  }
}

const getPieOption = (distribution) => {
  const data = Object.entries(distribution || {}).map(([name, value]) => ({ name, value }))
  return {
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', right: 10, top: 'center' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['40%', '50%'],
      data,
      emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.5)' } }
    }]
  }
}

const getBarOption = (distribution) => {
  const keys = Object.keys(distribution || {})
  const values = Object.values(distribution || {})
  return {
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: keys, axisLabel: { rotate: 30 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{ type: 'bar', data: values, itemStyle: { color: '#409EFF' } }]
  }
}

const getQuestionTypeLabel = (q) => {
  // We don't have questionType in stats, infer from data
  if (q.distribution) return '选择题'
  if (q.textAnswers) return '填空题'
  return '未知'
}

onMounted(() => loadData())
</script>
<template>
  <div class="page-container">
    <el-card v-loading="loading">
      <template #header><span>问卷统计</span></template>
      <div style="margin-bottom:20px">
        <el-tag type="success" size="large">总提交人数: {{ stats.totalCount }}</el-tag>
      </div>

      <div v-if="stats.questions && stats.questions.length > 0">
        <el-card v-for="(q, index) in stats.questions" :key="q.questionId" style="margin-bottom:20px">
          <template #header>
            <span>第{{ index + 1 }}题: {{ q.title }}</span>
            <el-tag size="small" style="margin-left:8px">{{ getQuestionTypeLabel(q) }}</el-tag>
          </template>
          <div v-if="q.distribution" style="height:320px">
            <v-chart :option="getPieOption(q.distribution)" autoresize style="height:100%" />
          </div>
          <div v-else-if="q.textAnswers && q.textAnswers.length > 0">
            <el-table :data="q.textAnswers.map((a, i) => ({ index: i + 1, answer: a }))" max-height="300">
              <el-table-column prop="index" label="#" width="60" />
              <el-table-column prop="answer" label="回答内容" />
            </el-table>
          </div>
          <div v-else>
            <el-empty description="暂无回答" :image-size="60" />
          </div>
        </el-card>
      </div>
      <el-empty v-else description="暂无数据" />
    </el-card>
  </div>
</template>
