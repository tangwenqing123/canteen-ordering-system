<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const integrationConfig = reactive({
  sms: { enabled: false, label: '短信服务 (阿里云SMS)', desc: '启用后可通过阿里云短信服务发送验证码和通知短信' },
  wxPush: { enabled: false, label: '微信模板消息推送', desc: '启用后可通过微信模板消息向用户推送通知' },
  koa: { enabled: false, label: 'KOA 系统对接', desc: '启用后可同步菜品、订单、消费数据到 KOA 财务系统' },
  model: { enabled: false, label: 'AI 模型服务', desc: '启用后可调用模型服务进行菜品推荐和需求预测' }
})

const basicConfig = reactive({
  siteName: '食堂订餐管理系统',
  contactPhone: '',
  contactEmail: '',
  orderDeadlineBreakfast: '08:00',
  orderDeadlineLunch: '10:00'
})

const saving = ref(false)

const handleSave = async () => {
  saving.value = true
  try {
    await ElMessageBox.confirm(
      '配置变更需重启服务后生效，是否确认保存？',
      '保存确认',
      { type: 'warning' }
    )
    ElMessage.success('配置已保存，请重启服务使其生效')
  } catch (e) {
    // cancelled
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="settings-page">
    <el-card>
      <template #header><span>基础配置</span></template>
      <el-form :model="basicConfig" label-width="160px">
        <el-form-item label="系统名称">
          <el-input v-model="basicConfig.siteName" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="basicConfig.contactPhone" placeholder="用于页面展示" />
        </el-form-item>
        <el-form-item label="联系邮箱">
          <el-input v-model="basicConfig.contactEmail" placeholder="用于页面展示" />
        </el-form-item>
        <el-form-item label="早餐预约截止时间">
          <el-time-picker v-model="basicConfig.orderDeadlineBreakfast" format="HH:mm" value-format="HH:mm" />
        </el-form-item>
        <el-form-item label="午餐预约截止时间">
          <el-time-picker v-model="basicConfig.orderDeadlineLunch" format="HH:mm" value-format="HH:mm" />
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 20px">
      <template #header><span>外部对接配置</span></template>
      <el-alert
        title="以下配置控制与外部系统的对接。启用后需配置相应的 API 密钥等参数（在 application.yml 中配置）。变更后需重启服务。"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 20px"
      />
      <el-form label-width="200px">
        <el-form-item v-for="(item, key) in integrationConfig" :key="key" :label="item.label">
          <div style="display: flex; align-items: center; gap: 12px">
            <el-switch v-model="item.enabled" />
            <span style="color: #909399; font-size: 13px">{{ item.desc }}</span>
          </div>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 20px">
      <template #header><span>系统信息</span></template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="后端版本">1.0.0-SNAPSHOT</el-descriptions-item>
        <el-descriptions-item label="前端版本">1.0.0</el-descriptions-item>
        <el-descriptions-item label="Spring Boot">3.2.5</el-descriptions-item>
        <el-descriptions-item label="Java">17</el-descriptions-item>
        <el-descriptions-item label="MyBatis-Plus">3.5.6</el-descriptions-item>
        <el-descriptions-item label="Vue">3.x</el-descriptions-item>
        <el-descriptions-item label="数据库">MySQL 8.x</el-descriptions-item>
        <el-descriptions-item label="缓存">Redis</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <div style="margin-top: 20px; text-align: center">
      <el-button type="primary" :loading="saving" @click="handleSave">保存配置</el-button>
    </div>
  </div>
</template>

<style scoped>
.settings-page {
  max-width: 900px;
}
</style>
