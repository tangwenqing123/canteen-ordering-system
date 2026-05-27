const request = require('../../utils/request')
const util = require('../../utils/util')

Page({
  data: {
    weekStart: '',
    menusByDate: []
  },

  onLoad() {
    const today = new Date()
    const dayOfWeek = today.getDay() || 7
    const monday = new Date(today)
    monday.setDate(today.getDate() - dayOfWeek + 1)
    this.setData({ weekStart: util.formatDate(monday) })
    this.loadWeekly()
  },

  async loadWeekly() {
    try {
      const data = await request.get('/menus/weekly', { weekStart: this.data.weekStart })
      this.setData({ menusByDate: data.list || [] })
    } catch (e) {}
  },

  prevWeek() {
    const d = new Date(this.data.weekStart)
    d.setDate(d.getDate() - 7)
    this.setData({ weekStart: util.formatDate(d) })
    this.loadWeekly()
  },

  nextWeek() {
    const d = new Date(this.data.weekStart)
    d.setDate(d.getDate() + 7)
    this.setData({ weekStart: util.formatDate(d) })
    this.loadWeekly()
  }
})
