const app = getApp()

function isLoggedIn() {
  return !!app.globalData.token
}

function getToken() {
  return app.globalData.token
}

function setToken(token) {
  app.globalData.token = token
  wx.setStorageSync('token', token)
}

function setUserInfo(userInfo) {
  app.globalData.userInfo = userInfo
  wx.setStorageSync('userInfo', userInfo)
}

function getUserInfo() {
  return app.globalData.userInfo
}

function logout() {
  app.globalData.token = ''
  app.globalData.userInfo = { id: 0, name: '', department: '', phone: '', avatar: '' }
  wx.removeStorageSync('token')
  wx.removeStorageSync('userInfo')
}

module.exports = {
  isLoggedIn,
  getToken,
  setToken,
  setUserInfo,
  getUserInfo,
  logout
}