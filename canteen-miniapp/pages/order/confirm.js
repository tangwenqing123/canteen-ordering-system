Page({
  data: { cart: { items: [] } },
  onShow() {
    const app = getApp()
    this.setData({ cart: app.globalData.cart })
  }
})