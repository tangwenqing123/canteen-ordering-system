const request = require('../../utils/request')
const app = getApp()

Page({
  data: {
    orders: [],
    loading: false,
    statusFilter: 0,
    tabs: [
      { label: '全部', value: 0 },
      { label: '已预约', value: 1 },
      { label: '已取餐', value: 2 },
      { label: '已取消', value: 3 }
    ],
    page: 1,
    hasMore: true
  },

  onShow() {
    if (!app.checkLogin()) return
    this.setData({ page: 1, orders: [], hasMore: true })
    this.loadOrders()
  },

  onPullDownRefresh() {
    this.setData({ page: 1, orders: [], hasMore: true })
    this.loadOrders().then(() => wx.stopPullDownRefresh())
  },

  onReachBottom() {
    if (this.data.hasMore) {
      this.setData({ page: this.data.page + 1 })
      this.loadOrders()
    }
  },

  onStatusTap(e) {
    this.setData({
      statusFilter: e.currentTarget.dataset.value,
      page: 1,
      orders: [],
      hasMore: true
    })
    this.loadOrders()
  },

  async loadOrders() {
    this.setData({ loading: true })
    try {
      const params = { page: this.data.page, pageSize: 20 }
      if (this.data.statusFilter > 0) {
        params.status = this.data.statusFilter
      }
      const data = await request.get('/orders', params)
      const newOrders = this.data.page === 1
        ? data.list
        : this.data.orders.concat(data.list)
      this.setData({
        orders: newOrders,
        hasMore: newOrders.length < data.total
      })
    } catch (e) {
      // Error handled by request
    } finally {
      this.setData({ loading: false })
    }
  },

  goToDetail(e) {
    wx.navigateTo({ url: '/pages/reservation/detail?id=' + e.currentTarget.dataset.id })
  },

  statusClass(status) {
    return 'status-' + status
  }
})
