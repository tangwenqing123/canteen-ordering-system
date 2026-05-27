Component({
  properties: {
    dish: { type: Object, value: {} }
  },
  methods: {
    onTap() {
      this.triggerEvent('click', { dish: this.data.dish })
    },
    onAdd() {
      this.triggerEvent('add', { dish: this.data.dish })
    }
  }
})