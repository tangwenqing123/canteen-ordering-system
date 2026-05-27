const app = getApp()

Page({
  data: {
    userInfo: {},
    hasSurvey: false
  },

  onShow() {
    this.setData({ userInfo: app.globalData.userInfo })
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
  }
})