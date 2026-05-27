const util = require('../../utils/util')
const request = require('../../utils/request')
const app = getApp()

Page({
  data: {
    weekDates: [],
    activeDate: '',
    mealType: 2,
    dishes: [],
    categories: [],
    cart: { items: [], totalPrice: 0 },
    loading: false,
    specVisible: false,
    specDish: null
  },

  onLoad() {
    const dates = util.getWeekDates()
    this.setData({
      weekDates: dates,
      activeDate: dates.find(d => d.isToday)?.date || dates[0].date
    })
  },

  onShow() {
    this.syncCart()
    this.loadDishes()
  },

  onPullDownRefresh() {
    this.loadDishes().then(() => wx.stopPullDownRefresh())
  },

  selectDate(e) {
    const activeDate = e.currentTarget.dataset.date
    this.setData({ activeDate })
    this.loadDishes()
  },

  selectMeal(e) {
    const mealType = e.currentTarget.dataset.type
    this.setData({ mealType })
    this.loadDishes()
  },

  async loadDishes() {
    this.setData({ loading: true })
    try {
      const data = await request.get('/dishes', {
        menuDate: this.data.activeDate,
        mealType: this.data.mealType
      })
      this.setData({ dishes: data.list || [] })
    } catch (e) {
      // Error toast handled by request util
    } finally {
      this.setData({ loading: false })
    }
  },

  syncCart() {
    const cart = app.globalData.cart
    const totalPrice = (cart.items || []).reduce(
      (sum, item) => sum + item.price * item.quantity, 0
    )
    this.setData({ cart: { ...cart, totalPrice: totalPrice.toFixed(2) } })
  },

  onDishAdd(e) {
    const dish = e.detail.dish
    if (dish.specs && dish.specs.length > 0) {
      this.setData({ specVisible: true, specDish: dish })
    } else {
      this.addToCart(dish, null)
    }
  },

  onSpecConfirm(e) {
    const spec = e.detail.spec
    this.setData({ specVisible: false })
    this.addToCart(this.data.specDish, spec)
  },

  onSpecClose() {
    this.setData({ specVisible: false, specDish: null })
  },

  addToCart(dish, spec) {
    const price = spec ? spec.price : dish.price
    const specId = spec ? spec.id : 0
    const specName = spec ? spec.name : ''

    const cart = app.globalData.cart
    cart.menuDate = this.data.activeDate
    cart.mealType = this.data.mealType

    const key = dish.id + '_' + specId
    const exist = (cart.items || []).find(
      item => item.dishId + '_' + item.specId === key
    )
    if (exist) {
      exist.quantity++
    } else {
      cart.items.push({
        dishId: dish.id,
        dishName: dish.name,
        specId: specId,
        specName: specName,
        price: price,
        quantity: 1,
        image: dish.image || ''
      })
    }
    app.globalData.cart = cart
    this.syncCart()
    wx.showToast({ title: '已加入', icon: 'success', duration: 800 })
  },

  goToConfirm() {
    if (!app.checkLogin()) return
    const cart = app.globalData.cart
    if (!cart.items || !cart.items.length) {
      wx.showToast({ title: '请先选择菜品', icon: 'none' })
      return
    }
    wx.navigateTo({ url: '/pages/order/confirm' })
  }
})
