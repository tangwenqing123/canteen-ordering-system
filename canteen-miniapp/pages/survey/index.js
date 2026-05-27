const request = require('../../utils/request')
const app = getApp()

Page({
  data: { surveys: [], loading: false },

  onShow() {
    if (!app.checkLogin()) return
    this.loadSurveys()
  },

  async loadSurveys() {
    this.setData({ loading: true })
    try {
      const data = await request.get('/surveys')
      this.setData({ surveys: data.list || [] })
    } catch (e) {} finally { this.setData({ loading: false }) }
  },

  goToFill(e) {
    wx.navigateTo({ url: '/pages/survey/fill?id=' + e.currentTarget.dataset.id })
  }
})
