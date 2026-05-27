const request = require('../../utils/request')
const app = getApp()

Page({
  data: {
    notifications: [],
    loading: false,
    typeFilter: 0,
    types: [
      { label: '全部', value: 0 },
      { label: '系统公告', value: 1 },
      { label: '菜品变动', value: 2 },
      { label: '问卷推送', value: 3 }
    ]
  },

  onShow() {
    if (!app.checkLogin()) return
    this.loadNotifications()
  },

  onTypeTap(e) {
    this.setData({ typeFilter: e.currentTarget.dataset.value })
    this.loadNotifications()
  },

  async loadNotifications() {
    this.setData({ loading: true })
    try {
      const params = {}
      if (this.data.typeFilter > 0) params.type = this.data.typeFilter
      const data = await request.get('/notifications', params)
      this.setData({ notifications: data.list || [] })
    } catch (e) {} finally { this.setData({ loading: false }) }
  },

  async onRead(e) {
    const id = e.currentTarget.dataset.id
    const item = this.data.notifications.find(n => n.id === id)
    if (item && item.isRead) return
    try {
      await request.put('/notifications/' + id + '/read')
      const list = this.data.notifications.map(n =>
        n.id === id ? { ...n, isRead: true } : n
      )
      this.setData({ notifications: list })
    } catch (e) {}
  }
})
