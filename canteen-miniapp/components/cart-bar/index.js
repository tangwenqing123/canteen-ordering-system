Component({
  properties: {
    count: { type: Number, value: 0 },
    totalPrice: { type: Number, value: 0 }
  },
  methods: {
    onCheckout() {
      this.triggerEvent('checkout')
    }
  }
})