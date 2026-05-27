App({
  globalData: {
    token: '',
    userInfo: {
      id: 0,
      name: '',
      department: '',
      phone: '',
      avatar: ''
    },
    cart: {
      menuDate: '',
      mealType: 0,
      items: []
    },
    unreadCount: 0
  },

  onLaunch() {
    const token = wx.getStorageSync('token')
    if (token) {
      this.globalData.token = token
    }
    const userInfo = wx.getStorageSync('userInfo')
    if (userInfo) {
      this.globalData.userInfo = userInfo
    }
  },

  checkLogin() {
    if (!this.globalData.token) {
      wx.navigateTo({ url: '/pages/login/index' })
      return false
    }
    return true
  }
})