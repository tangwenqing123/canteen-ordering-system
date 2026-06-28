export const MEAL_TYPE: Record<number, string> = {
  1: '早餐',
  2: '午餐'
}

export const ORDER_STATUS: Record<number, string> = {
  1: '已预约',
  2: '已取餐',
  3: '已取消'
}

export const SURVEY_STATUS: Record<number, string> = {
  0: '草稿',
  1: '进行中',
  2: '已结束'
}

export const NOTIFICATION_TYPE: Record<string, string> = {
  SYSTEM: '系统公告',
  MENU: '菜谱变更',
  SURVEY: '问卷推送'
}

export const PAGE_SIZE = 20

interface StatusTag {
  text: string
  type: 'primary' | 'success' | 'info' | 'warning' | 'danger'
}

const ORDER_STATUS_TAG_MAP: Record<number, StatusTag> = {
  1: { text: '已预约', type: 'primary' },
  2: { text: '已取餐', type: 'success' },
  3: { text: '已取消', type: 'info' }
}

export function getOrderStatusTag(status: number): StatusTag {
  return ORDER_STATUS_TAG_MAP[status] || { text: '未知', type: 'info' }
}

const SURVEY_STATUS_TAG_MAP: Record<number, StatusTag> = {
  0: { text: '草稿', type: 'info' },
  1: { text: '进行中', type: 'success' },
  2: { text: '已结束', type: 'warning' }
}

export function getSurveyStatusTag(status: number): StatusTag {
  return SURVEY_STATUS_TAG_MAP[status] || { text: '未知', type: 'info' }
}

export function getMealTypeText(type: number): string {
  return MEAL_TYPE[type] || '未知'
}
