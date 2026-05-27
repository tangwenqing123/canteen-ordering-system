const request = require('../../utils/request')
const app = getApp()

Page({
  data: { survey: null, answers: [], loading: true, submitting: false },

  onLoad(options) {
    this.loadSurvey(options.id)
  },

  async loadSurvey(id) {
    this.setData({ loading: true })
    try {
      const survey = await request.get('/surveys/' + id)
      this.setData({
        survey,
        answers: (survey.questions || []).map(q => ({ questionId: q.id, answer: '' }))
      })
    } catch (e) {} finally { this.setData({ loading: false }) }
  },

  onRadioChange(e) {
    this.updateAnswer(Number(e.currentTarget.dataset.qid), e.detail.value)
  },

  onCheckboxChange(e) {
    this.updateAnswer(Number(e.currentTarget.dataset.qid), e.detail.value.join(','))
  },

  onTextInput(e) {
    this.updateAnswer(Number(e.currentTarget.dataset.qid), e.detail.value)
  },

  updateAnswer(questionId, value) {
    const answers = this.data.answers.map(a =>
      a.questionId === questionId ? { ...a, answer: value } : a
    )
    this.setData({ answers })
  },

  async onSubmit() {
    const survey = this.data.survey
    const questions = survey.questions || []
    for (const q of questions) {
      if (q.isRequired) {
        const ans = this.data.answers.find(a => a.questionId === q.id)
        if (!ans || !ans.answer) {
          wx.showToast({ title: '请完成必填题目: ' + q.title, icon: 'none' })
          return
        }
      }
    }

    this.setData({ submitting: true })
    try {
      await request.post('/surveys/' + survey.id + '/submit', { answers: this.data.answers })
      wx.redirectTo({ url: '/pages/survey/success' })
    } catch (e) {} finally { this.setData({ submitting: false }) }
  }
})
