/* 全局字典：所有状态文案/标签颜色只在统一出处维护 */

export const ORDER_STATUS = {
  0: { text: '待付款', type: 'warning' },
  1: { text: '待发货', type: 'primary' },
  2: { text: '待收货', type: 'info' },
  3: { text: '已完成', type: 'success' },
  4: { text: '已取消', type: 'info' },
  5: { text: '待退款', type: 'danger' },
  6: { text: '已退款', type: 'info' },
}

export function orderStatusText(status) {
  return ORDER_STATUS[status]?.text || '未知'
}

export function orderStatusType(status) {
  return ORDER_STATUS[status]?.type || 'info'
}

export const PAY_TYPE = {
  1: '支付宝',
  2: '微信',
}

export function payTypeText(payType) {
  return PAY_TYPE[payType] || '未支付'
}

export const COUPON_TYPE = {
  1: '满减券',
  2: '折扣券',
  3: '无门槛券',
}

export function couponTypeText(type) {
  return COUPON_TYPE[type] || '优惠券'
}

export function couponValueText(amount, type) {
  if (amount === null || amount === undefined) return ''
  if (Number(type) === 2) {
    // 0.85 表示 85 折
    return `${Number(amount) * 10}折`
  }
  return `¥${Number(amount)}`
}

export const USER_COUPON_STATUS = {
  0: { text: '未生效', type: 'info' },
  1: { text: '可使用', type: 'success' },
  2: { text: '已使用', type: 'info' },
  3: { text: '已过期', type: 'info' },
}

export function userCouponStatusText(status) {
  return USER_COUPON_STATUS[status]?.text || '未知'
}

export function userCouponStatusType(status) {
  return USER_COUPON_STATUS[status]?.type || 'info'
}

export const GOODS_SHIPMENT = {
  0: '包邮',
  1: '按件计费',
}

export function shipmentText(shipment) {
  return GOODS_SHIPMENT[shipment] ?? '包邮'
}

export function goodsStatusText(status) {
  return Number(status) === 0 ? '上架中' : '已下架'
}

export const NOTICE_TYPE = {
  0: '订单通知',
  1: '系统通知',
}

export function noticeTypeText(type) {
  return NOTICE_TYPE[type] || '通知'
}

export function formatMoney(value) {
  const num = Number(value || 0)
  return num.toFixed(2)
}
