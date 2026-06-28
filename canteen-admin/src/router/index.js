import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layouts/DefaultLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页概览' }
      },
      {
        path: 'user/list',
        name: 'UserList',
        component: () => import('@/views/user/list.vue'),
        meta: { title: '人员管理' }
      },
      {
        path: 'dish/category',
        name: 'DishCategory',
        component: () => import('@/views/dish/category.vue'),
        meta: { title: '菜品分类' }
      },
      {
        path: 'dish/list',
        name: 'DishList',
        component: () => import('@/views/dish/list.vue'),
        meta: { title: '菜品列表' }
      },
      {
        path: 'dish/spec',
        name: 'DishSpec',
        component: () => import('@/views/dish/spec.vue'),
        meta: { title: '菜品规格' }
      },
      {
        path: 'dish/menu',
        name: 'DishMenu',
        component: () => import('@/views/dish/menu.vue'),
        meta: { title: '发布菜谱' }
      },
      {
        path: 'order/list',
        name: 'OrderList',
        component: () => import('@/views/order/list.vue'),
        meta: { title: '预约订单' }
      },
      {
        path: 'order/date-config',
        name: 'OrderDateConfig',
        component: () => import('@/views/order/date-config.vue'),
        meta: { title: '预约日期' }
      },
      {
        path: 'feedback/list',
        name: 'FeedbackList',
        component: () => import('@/views/feedback/list.vue'),
        meta: { title: '意见反馈' }
      },
      {
        path: 'survey/list',
        name: 'SurveyList',
        component: () => import('@/views/survey/list.vue'),
        meta: { title: '问卷列表' }
      },
      {
        path: 'survey/config/:id',
        name: 'SurveyConfig',
        component: () => import('@/views/survey/config.vue'),
        meta: { title: '问卷配置' }
      },
      {
        path: 'survey/stat/:id',
        name: 'SurveyStat',
        component: () => import('@/views/survey/stat.vue'),
        meta: { title: '问卷统计' }
      },
      {
        path: 'notification/list',
        name: 'NotificationList',
        component: () => import('@/views/notification/list.vue'),
        meta: { title: '通知公告' }
      },
      {
        path: 'consumption/list',
        name: 'ConsumptionList',
        component: () => import('@/views/consumption/list.vue'),
        meta: { title: '消费记录' }
      },
      {
        path: 'report/index',
        name: 'ReportIndex',
        component: () => import('@/views/report/index.vue'),
        meta: { title: '数据报表' }
      },
      {
        path: 'settings/index',
        name: 'SettingsIndex',
        component: () => import('@/views/settings/index.vue'),
        meta: { title: '系统设置' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.path === '/login' && userStore.token && userStore.adminInfo) {
    next('/dashboard')
    return
  }
  if (to.path !== '/login') {
    if (!userStore.token || !userStore.adminInfo) {
      userStore.logout()
      next('/login')
      return
    }
  }
  next()
})

export default router