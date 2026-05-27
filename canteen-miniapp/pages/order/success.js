Page({
  data: {
    orderNo: ''
  },

  onLoad(options) {
    this.setData({ orderNo: options.orderNo || '' })
  },

  goToReservation() {
    wx.switchTab({ url: '/pages/reservation/index' })
  },

  goToHome() {
    wx.switchTab({ url: '/pages/home/index' })
  }
})
