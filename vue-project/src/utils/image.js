const IMAGE_BASE_URL = import.meta.env.VITE_IMAGE_BASE_URL || ''

/* 本地占位图，避免外链失效导致整页破图 */
const FALLBACK =
  'data:image/svg+xml;charset=utf-8,' +
  encodeURIComponent(
    `<svg xmlns="http://www.w3.org/2000/svg" width="200" height="200"><rect width="200" height="200" fill="#f2f3f5"/><text x="100" y="105" font-size="14" fill="#c0c4cc" text-anchor="middle">暂无图片</text></svg>`,
  )

/**
 * 给图片相对路径加前缀
 * - 空值返回占位图
 * - 已是 http/https 的完整地址直接返回
 */
export function resolveImageUrl(url, fallback = FALLBACK) {
  if (!url) return fallback
  if (/^(https?:)?\/\//.test(url) || url.startsWith('data:')) return url
  return `${IMAGE_BASE_URL}${url}`
}

export { FALLBACK }

/* 头像占位图（灰色人像轮廓） */
export const FALLBACK_AVATAR =
  'data:image/svg+xml;charset=utf-8,' +
  encodeURIComponent(
    `<svg xmlns="http://www.w3.org/2000/svg" width="120" height="120"><rect width="120" height="120" fill="#e5e7eb"/><circle cx="60" cy="45" r="20" fill="#c0c4cc"/><path d="M20 108c4-22 20-32 40-32s36 10 40 32z" fill="#c0c4cc"/></svg>`,
  )

