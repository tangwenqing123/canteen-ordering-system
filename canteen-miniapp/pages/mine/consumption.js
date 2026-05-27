Page({
  data: { records: [], loading: false },

  onShow() {
    this.setData({
      records: [
        { date: '2026-05-26', time: '12:05', amount: '15.00', balance: '185.00' },
        { date: '2026-05-25', time: '12:10', amount: '12.00', balance: '200.00' },
        { date: '2026-05-24', time: '17:35', amount: '18.00', balance: '212.00' }
      ]
    })
  }
})
