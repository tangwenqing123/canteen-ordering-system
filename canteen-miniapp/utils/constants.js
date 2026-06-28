// 环境切换：开发时用本地，上线改为生产域名
const ENV = {
  dev: 'http://localhost:8080/api/v1',
  prod: 'https://your-domain.com/api/v1'
}

const accountInfo = wx.getAccountInfoSync();
const isDev = accountInfo.miniProgram.envVersion === 'develop'
           || accountInfo.miniProgram.envVersion === 'trial';

module.exports = {
  BASE_URL: isDev ? ENV.dev : ENV.prod,

  MEAL_TYPE: {
    1: '早餐',
    2: '午餐'
  },

  ORDER_STATUS: {
    1: '已预约',
    2: '已取餐',
    3: '已取消'
  },

  FEEDBACK_TYPES: ['菜品质量', '服务态度', '环境卫生', '其他'],

  SURVEY_QUESTION_TYPE: {
    1: '单选',
    2: '多选',
    3: '填空'
  },

  NOTIFICATION_TYPES: {
    SYSTEM: '系统公告',
    MENU: '菜谱变更',
    SURVEY: '问卷推送'
  },

  PAGE_SIZE: 20
}