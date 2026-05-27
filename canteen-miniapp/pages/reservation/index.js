Page({
  data: { orders: [], loading: false },
  onShow() {
    getApp().checkLogin()
  }
})