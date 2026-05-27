const util = require('../../utils/util')

Page({
  data: {
    weekDates: [],
    activeDate: '',
    mealType: 2,
    dishes: [],
    cart: { items: [], totalPrice: 0 },
    loading: false
  },

  onLoad() {
    const dates = util.getWeekDates()
    this.setData({
      weekDates: dates,
      activeDate: dates.find(d => d.isToday)?.date || dates[0].date
    })
  },

  onShow() {
    this.syncCart()
  },

  onPullDownRefresh() {
    this.loadDishes().then(() => wx.stopPullDownRefresh())
  },

  selectDate(e) {
    this.setData({ activeDate: e.currentTarget.dataset.date })
  },

  selectMeal(e) {
    this.setData({ mealType: e.currentTarget.dataset.type })
  },

  loadDishes() {
    return Promise.resolve()
  },

  syncCart() {
    const app = getApp()
    this.setData({ cart: app.globalData.cart })
  },

  goToConfirm() {
    const app = getApp()
    if (!app.checkLogin()) return
    if (!app.globalData.cart.items.length) {
      wx.showToast({ title: '请先选择菜品', icon: 'none' })
      return
    }
    wx.navigateTo({ url: '/pages/order/confirm' })
  }
})