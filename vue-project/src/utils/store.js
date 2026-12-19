import { ref } from 'vue'
import request from '@/utils/request'
import { getAccount } from '@/utils/request'

/* 布局层与页面层共享的轻量状态，避免引入 pinia */
export const cartCount = ref(0)
export const noticeUnread = ref(0)

export async function refreshCartCount() {
  const account = getAccount()
  if (!account || account.role !== 'ROLE_USER') {
    cartCount.value = 0
    return
  }
  try {
    // 注意：后端 isUser 默认值是拼错的 "ture"，必须显式传 true
    const res = await request.get('/cart/findPage', {
      params: { pageNum: 1, pageSize: 1, isUser: true },
    })
    cartCount.value = Number(res.data?.total || 0)
  } catch (e) {
    cartCount.value = 0
  }
}

export async function refreshNoticeUnread() {
  const account = getAccount()
  if (!account) {
    noticeUnread.value = 0
    return
  }
  try {
    const res = await request.get('/userNotice/unread/count')
    noticeUnread.value = Number(res.data || 0)
  } catch (e) {
    noticeUnread.value = 0
  }
}
