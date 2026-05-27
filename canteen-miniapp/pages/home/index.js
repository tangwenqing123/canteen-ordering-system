const request = require('../../utils/request')
const util = require('../../utils/util')
const app = getApp()

Page({
  data: {
    userInfo: {},
    hasSurvey: false,
    todayOrder: null,
    unreadCount: 0,
    todayDate: ''
  },

  onShow() {
    const userInfo = app.globalData.userInfo
    if (userInfo && userInfo.name) {
      this.setData({ userInfo })
      this.loadTodayOrder()
      this.loadUnreadCount()
    }
    this.setData({ todayDate: util.formatDate(new Date()) })
  },

  async loadTodayOrder() {
    try {
      const today = util.formatDate(new Date())
      const data = await request.get('/orders', { page: 1, pageSize: 10 })
      // Find today's lunch order (mealType=2)
      const todayOrders = (data.list || []).filter(
        o => o.menuDate === today && o.status !== 3
      )
      this.setData({ todayOrder: todayOrders.length > 0 ? todayOrders[0] : null })
    } catch (e) {
      // Non-critical, silence errors
    }
  },

  async loadUnreadCount() {
    try {
      const data = await request.get('/notifications/unread-count')
      this.setData({ unreadCount: data.count || 0 })
      app.globalData.unreadCount = data.count || 0
    } catch (e) {
      // Non-critical
    }
  },

  goToOrder() {
    if (!app.checkLogin()) return
    wx.switchTab({ url: '/pages/order/index' })
  },

  goToReservation() {
    if (!app.checkLogin()) return
    wx.switchTab({ url: '/pages/reservation/index' })
  },

  goToFeedback() {
    if (!app.checkLogin()) return
    wx.navigateTo({ url: '/pages/feedback/index' })
  },

  goToMenu() {
    wx.navigateTo({ url: '/pages/menu/index' })
  },

  goToSurvey() {
    if (!app.checkLogin()) return
    wx.navigateTo({ url: '/pages/survey/index' })
  },

  goToMine() {
    wx.switchTab({ url: '/pages/mine/index' })
  }
})
