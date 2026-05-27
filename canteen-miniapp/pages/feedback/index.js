const request = require('../../utils/request')
const { FEEDBACK_TYPES } = require('../../utils/constants')
const app = getApp()

Page({
  data: {
    feedbackTypes: FEEDBACK_TYPES,
    feedbackType: '菜品质量',
    typeIndex: 0,
    content: '',
    images: [],
    isAnonymous: false,
    submitting: false
  },

  onTypeChange(e) {
    const idx = e.detail.value
    this.setData({ typeIndex: idx, feedbackType: FEEDBACK_TYPES[idx] })
  },

  onContentInput(e) {
    this.setData({ content: e.detail.value })
  },

  onToggleAnonymous() {
    this.setData({ isAnonymous: !this.data.isAnonymous })
  },

  onChooseImage() {
    const len = this.data.images.length
    if (len >= 3) {
      wx.showToast({ title: '最多上传3张图片', icon: 'none' })
      return
    }
    wx.chooseMedia({
      count: 3 - len,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const paths = res.tempFiles.map(f => f.tempFilePath)
        this.setData({ images: this.data.images.concat(paths) })
      }
    })
  },

  onDeleteImage(e) {
    const idx = e.currentTarget.dataset.index
    const images = [...this.data.images]
    images.splice(idx, 1)
    this.setData({ images })
  },

  async onSubmit() {
    if (!this.data.content.trim()) {
      wx.showToast({ title: '请输入反馈内容', icon: 'none' })
      return
    }
    if (!app.checkLogin()) return
    this.setData({ submitting: true })
    try {
      await request.post('/feedbacks', {
        feedbackType: this.data.feedbackType,
        content: this.data.content,
        isAnonymous: this.data.isAnonymous,
        images: this.data.images
      })
      wx.showToast({ title: '提交成功', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 1500)
    } catch (e) {} finally { this.setData({ submitting: false }) }
  }
})
