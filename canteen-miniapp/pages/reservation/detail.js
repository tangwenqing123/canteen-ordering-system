const request = require('../../utils/request')

Page({
  data: {
    order: null,
    loading: true,
    canceling: false
  },

  onLoad(options) {
    this.loadOrder(options.id)
  },

  async loadOrder(id) {
    this.setData({ loading: true })
    try {
      const order = await request.get('/orders/' + id)
      this.setData({ order })
    } catch (e) {
      // Error handled by request
    } finally {
      this.setData({ loading: false })
    }
  },

  async onCancel() {
    if (this.data.canceling) return
    const order = this.data.order
    if (order.status !== 1) return

    wx.showModal({
      title: '确认取消',
      content: '确定要取消此预定吗？',
      success: async (res) => {
        if (!res.confirm) return
        this.setData({ canceling: true })
        try {
          await request.put('/orders/' + order.id + '/cancel')
          wx.showToast({ title: '已取消', icon: 'success' })
          this.loadOrder(order.id)
        } catch (e) {
          // Error handled by request
        } finally {
          this.setData({ canceling: false })
        }
      }
    })
  },

  goBack() {
    wx.navigateBack()
  }
})
