Component({
  properties: {
    visible: { type: Boolean, value: false },
    dishName: { type: String, value: '' },
    specs: { type: Array, value: [] }
  },
  data: { selectedSpec: null },
  observers: {
    'visible'(val) {
      if (!val) this.setData({ selectedSpec: null })
    }
  },
  methods: {
    onSelectSpec(e) {
      this.setData({ selectedSpec: e.currentTarget.dataset.spec })
    },
    onConfirm() {
      if (!this.data.selectedSpec) {
        wx.showToast({ title: '请选择规格', icon: 'none' })
        return
      }
      this.triggerEvent('confirm', { spec: this.data.selectedSpec })
      this.setData({ selectedSpec: null })
    },
    onClose() {
      this.triggerEvent('close')
    }
  }
})