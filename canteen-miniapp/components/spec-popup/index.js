Component({
  properties: {
    visible: { type: Boolean, value: false },
    specs: { type: Array, value: [] }
  },
  data: { selectedSpec: null },
  methods: {
    onSelectSpec(e) {
      this.setData({ selectedSpec: this.data.specs[e.currentTarget.dataset.index] })
    },
    onConfirm() {
      if (!this.data.selectedSpec) {
        wx.showToast({ title: '请选择规格', icon: 'none' })
        return
      }
      this.triggerEvent('confirm', { spec: this.data.selectedSpec })
    },
    onClose() {
      this.triggerEvent('close')
    }
  }
})