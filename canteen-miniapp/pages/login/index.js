const request = require('../../utils/request')
const auth = require('../../utils/auth')

Page({
  data: {
    phone: '',
    code: '',
    countdown: 0,
    loading: false
  },

  onPhoneInput(e) {
    this.setData({ phone: e.detail.value })
  },

  onCodeInput(e) {
    this.setData({ code: e.detail.value })
  },

  sendSmsCode() {
    const { phone, countdown } = this.data
    if (countdown > 0) return
    if (!/^1\d{10}$/.test(phone)) {
      wx.showToast({ title: '请输入正确的手机号', icon: 'none' })
      return
    }
    request.post('/auth/sms/send', { phone }).then(() => {
      wx.showToast({ title: '验证码发送成功', icon: 'success' })
      this.startCountdown()
    }).catch(() => {
      // request.js already shows error toast
    })
  },

  startCountdown() {
    this.setData({ countdown: 60 })
    const timer = setInterval(() => {
      const countdown = this.data.countdown - 1
      if (countdown <= 0) {
        clearInterval(timer)
        this.setData({ countdown: 0 })
      } else {
        this.setData({ countdown })
      }
    }, 1000)
  },

  handleLogin() {
    const { phone, code, loading } = this.data
    if (loading) return
    if (!phone) {
      wx.showToast({ title: '请输入手机号', icon: 'none' })
      return
    }
    if (!code) {
      wx.showToast({ title: '请输入验证码', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    wx.login({
      success: (wxRes) => {
        request.post('/auth/login', {
          phone,
          code,
          wxCode: wxRes.code || ''
        }).then((data) => {
          auth.setToken(data.token)
          auth.setUserInfo(data.user)
          wx.showToast({ title: '登录成功', icon: 'success' })
          setTimeout(() => {
            wx.switchTab({ url: '/pages/home/index' })
          }, 500)
        }).catch(() => {
          // request.js already shows error toast
        }).finally(() => {
          this.setData({ loading: false })
        })
      },
      fail: () => {
        request.post('/auth/login', { phone, code }).then((data) => {
          auth.setToken(data.token)
          auth.setUserInfo(data.user)
          wx.switchTab({ url: '/pages/home/index' })
        }).catch(() => {
          // request.js already shows error toast
        }).finally(() => {
          this.setData({ loading: false })
        })
      }
    })
  }
})