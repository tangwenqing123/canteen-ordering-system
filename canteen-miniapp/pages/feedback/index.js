Page({
  data: {
    feedbackType: '菜品质量',
    feedbackTypes: ['菜品质量', '服务态度', '环境卫生', '其他'],
    content: '',
    images: [],
    isAnonymous: false
  },
  onSelectType(e) {
    this.setData({ feedbackType: this.data.feedbackTypes[e.detail.value] })
  },
  onContentInput(e) {
    this.setData({ content: e.detail.value })
  },
  onToggleAnonymous() {
    this.setData({ isAnonymous: !this.data.isAnonymous })
  },
  onSubmit() {
    if (!this.data.content) {
      wx.showToast({ title: '请输入反馈内容', icon: 'none' })
      return
    }
    wx.showToast({ title: '提交成功', icon: 'success' })
  }
})