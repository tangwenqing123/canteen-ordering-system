Page({
  data: { surveys: [] },
  onShow() { getApp().checkLogin() },
  goToFill(e) {
    wx.navigateTo({ url: '/pages/survey/fill?id=' + e.currentTarget.dataset.id })
  }
})