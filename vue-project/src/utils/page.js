/**
 * 后端分页结构不统一：
 * - MyBatis-Plus 的 page() 返回 records / total
 * - PageResult 返回 rows / total
 * 页面统一用这两个方法取值，避免每处都写兼容代码。
 */
export function pickRows(res) {
  const data = res && res.data
  if (!data) return []
  if (Array.isArray(data)) return data
  return data.records || data.rows || []
}

export function pickTotal(res) {
  const data = res && res.data
  if (!data || Array.isArray(data)) return Array.isArray(data) ? data.length : 0
  return Number(data.total || 0)
}
