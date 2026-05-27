const app = getApp()
const auth = require('../../utils/auth')

Page({
  data: {
    userInfo: {},
    unreadCount: 0
  },

  onShow() {
    this.setData({
      userInfo: app.globalData.userInfo,
      unreadCount: app.globalData.unreadCount
    })
  },

  goToNotification() {
    if (!app.checkLogin()) return
    wx.navigateTo({ url: '/pages/mine/notification' })
  },

  goToConsumption() {
    if (!app.checkLogin()) return
    wx.navigateTo({ url: '/pages/mine/consumption' })
  },

  handleLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          auth.logout()
          wx.reLaunch({ url: '/pages/login/index' })
        }
      }
    })
  }
})