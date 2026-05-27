const request = require('../../utils/request')
const app = getApp()

Page({
  data: {
    cart: { items: [], totalPrice: 0 },
    mealTypeName: '',
    pickupTimeList: ['11:30-12:00', '12:00-12:30', '12:30-13:00'],
    pickupTime: '12:00-12:30',
    submitting: false
  },

  onShow() {
    const cart = app.globalData.cart
    const totalPrice = (cart.items || []).reduce(
      (sum, item) => sum + item.price * item.quantity, 0
    )
    this.setData({
      cart: { ...cart, totalPrice: totalPrice.toFixed(2) },
      mealTypeName: cart.mealType === 1 ? '早餐' : '午餐'
    })
  },

  onSelectPickup(e) {
    this.setData({ pickupTime: e.currentTarget.dataset.time })
  },

  async onSubmit() {
    if (this.data.submitting) return
    const cart = this.data.cart
    if (!cart.items || cart.items.length === 0) {
      wx.showToast({ title: '购物车为空', icon: 'none' })
      return
    }

    this.setData({ submitting: true })
    wx.showLoading({ title: '提交中...', mask: true })

    try {
      const orderData = {
        menuDate: cart.menuDate,
        mealType: cart.mealType,
        pickupTime: this.data.pickupTime,
        items: cart.items.map(item => ({
          dishId: item.dishId,
          specId: item.specId || 0,
          quantity: item.quantity
        }))
      }

      const result = await request.post('/orders', orderData)

      // Clear cart
      app.globalData.cart = { menuDate: '', mealType: 0, items: [] }

      wx.hideLoading()
      wx.redirectTo({ url: '/pages/order/success?orderNo=' + result.orderNo })
    } catch (e) {
      this.setData({ submitting: false })
      wx.hideLoading()
    }
  }
})
