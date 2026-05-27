function formatDate(date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function formatDateTime(date) {
  const dateStr = formatDate(date)
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${dateStr} ${hours}:${minutes}`
}

function getWeekDates() {
  const dates = []
  const today = new Date()
  const dayOfWeek = today.getDay() || 7
  const monday = new Date(today)
  monday.setDate(today.getDate() - dayOfWeek + 1)

  for (let i = 0; i < 7; i++) {
    const date = new Date(monday)
    date.setDate(monday.getDate() + i)
    dates.push({
      date: formatDate(date),
      dayOfWeek: ['日', '一', '二', '三', '四', '五', '六'][date.getDay()],
      isToday: formatDate(date) === formatDate(today)
    })
  }
  return dates
}

function showLoading(title = '加载中') {
  wx.showLoading({ title, mask: true })
}

function hideLoading() {
  wx.hideLoading()
}

function showToast(title, icon = 'none') {
  wx.showToast({ title, icon, duration: 2000 })
}

module.exports = {
  formatDate,
  formatDateTime,
  getWeekDates,
  showLoading,
  hideLoading,
  showToast
}