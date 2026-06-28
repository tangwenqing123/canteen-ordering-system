<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()

const menuItems = [
  { path: '/dashboard', title: '首页概览', icon: 'DataAnalysis' },
  { path: '/user/list', title: '人员管理', icon: 'User' },
  {
    title: '菜品管理', icon: 'Food',
    children: [
      { path: '/dish/category', title: '菜品分类' },
      { path: '/dish/list', title: '菜品列表' },
      { path: '/dish/spec', title: '菜品规格' },
      { path: '/dish/menu', title: '发布菜谱' }
    ]
  },
  {
    title: '预约管理', icon: 'Tickets',
    children: [
      { path: '/order/list', title: '预约订单' },
      { path: '/order/date-config', title: '预约日期' }
    ]
  },
  { path: '/feedback/list', title: '意见反馈', icon: 'ChatLineSquare' },
  { path: '/survey/list', title: '调查问卷', icon: 'Edit' },
  { path: '/consumption/list', title: '消费记录', icon: 'Money' },
  { path: '/notification/list', title: '通知公告', icon: 'Bell' },
  { path: '/report/index', title: '数据报表', icon: 'DataAnalysis' },
  { path: '/settings/index', title: '系统设置', icon: 'Setting' }
]

function handleMenuClick(path) {
  router.push(path)
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<template>
  <el-container class="layout-container">
    <el-aside :width="appStore.sidebarCollapsed ? '64px' : '220px'" class="layout-aside">
      <div class="logo">
        <span v-if="!appStore.sidebarCollapsed">食堂管理系统</span>
        <span v-else>食堂</span>
      </div>
      <el-menu
        :default-active="route.path"
        :collapse="appStore.sidebarCollapsed"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        @select="handleMenuClick"
      >
        <template v-for="item in menuItems" :key="item.path || item.title">
          <el-sub-menu v-if="item.children" :index="item.title">
            <template #title>
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item v-for="child in item.children" :key="child.path" :index="child.path">
              {{ child.title }}
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="appStore.toggleSidebar()">
            <Fold v-if="!appStore.sidebarCollapsed" />
            <Expand v-else />
          </el-icon>
        </div>
        <div class="header-right">
          <span class="admin-name">{{ userStore.adminInfo?.realName || '管理员' }}</span>
          <el-button type="danger" text @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout-container {
  height: 100vh;
}
.layout-aside {
  background-color: #304156;
  overflow: hidden;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  background-color: #263445;
}
.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  padding: 0 20px;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.admin-name {
  color: #606266;
}
.layout-main {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>