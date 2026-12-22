<template>
  <div class="chat-page">
    <aside class="contact-panel">
      <h3>
        <span>会话列表</span>
        <el-button text type="primary" size="small" @click="openPicker">发起聊天</el-button>
      </h3>
      <div class="contact-list">
        <div
          v-for="item in contacts"
          :key="`${item.role}:${item.id}`"
          class="contact-item"
          :class="{ active: current && current.id === item.id && current.role === item.role }"
          @click="selectContact(item)"
        >
          <AppAvatar :src="item.avatarUrl" :size="40" />
          <div class="contact-info">
            <span class="contact-name">{{ item.nickname || `用户 #${item.id}` }}</span>
            <span class="contact-online">{{ item.online ? '在线' : '离线' }}</span>
          </div>
          <el-badge v-if="Number(item.count) > 0" :value="item.count" />
        </div>
        <el-empty v-if="!contacts.length" description="暂无会话" :image-size="60" />
      </div>
    </aside>

    <section class="chat-panel">
      <div class="chat-head">
        <span class="chat-title">{{ current ? current.nickname || `用户 #${current.id}` : '请选择会话' }}</span>
        <el-tag v-if="wsConnected" size="small" type="success">实时连接</el-tag>
        <el-tag v-else size="small" type="info">未连接</el-tag>
        <el-button text @click="loadContacts">刷新会话</el-button>
      </div>

      <div ref="messageBox" v-loading="loadingMessages" class="message-box">
        <div v-if="!current" class="chat-empty">从左侧选择一位联系人开始聊天</div>
        <template v-else>
          <div
            v-for="msg in messages"
            :key="msg.id || msg.tempId"
            class="message-row"
            :class="{ mine: msg.fromUserId === myId && Number(msg.fromUserRole) === myRole }"
          >
            <AppAvatar
              :src="msg.fromUserId === myId && Number(msg.fromUserRole) === myRole ? myAvatar : current.avatarUrl"
              :size="34"
            />
            <div class="bubble-wrap">
              <div class="bubble">{{ msg.text }}</div>
              <span class="time">{{ msg.time || '' }}</span>
            </div>
          </div>
          <div v-if="!messages.length" class="chat-empty">还没有聊天记录，打个招呼吧</div>
        </template>
      </div>

      <div class="input-area">
        <el-input
          v-model="text"
          type="textarea"
          :rows="3"
          maxlength="300"
          show-word-limit
          resize="none"
          :disabled="!current"
          placeholder="输入消息，Enter 发送，Shift+Enter 换行"
          @keydown.enter.exact.prevent="send"
        />
        <div class="input-actions">
          <el-button v-if="current" text type="danger" size="small" @click="clearHistory">清空聊天记录</el-button>
          <el-button type="primary" :disabled="!current || !text.trim()" @click="send">发送</el-button>
        </div>
      </div>
    </section>

    <el-dialog v-model="picker" :title="isSeller ? '选择买家' : '选择商家'" width="440px">
      <el-input v-model="pickerKeyword" placeholder="搜索昵称" clearable style="margin-bottom: 10px" />
      <div class="picker-list">
        <div v-for="item in filteredPool" :key="item.id" class="picker-item" @click="startChat(item)">
          <AppAvatar :src="item.avatarUrl" :size="36" />
          <div class="picker-info">
            <span class="picker-name">{{ item.nickname || `${isSeller ? '买家' : '商家'} #${item.id}` }}</span>
            <span class="picker-sub">{{ item.username || '' }}</span>
          </div>
        </div>
        <el-empty
          v-if="!filteredPool.length"
          :description="isSeller ? '暂无买家，请先在商城注册买家账号' : '暂无商家，请先在管理端创建商家账号'"
          :image-size="50"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request, { getAccount } from '@/utils/request'

const route = useRoute()
const account = getAccount()
const myId = account?.id
const myAvatar = account?.avatarUrl
const isSeller = account?.role === 'ROLE_SELLER'
// 0-买家 1-商家 2-管理员，与后端 chat.from_user_role / to_user_role 一致。
// userId 在三张账号表里各自自增，必须配合 role 才能定位一个人。
const myRole = isSeller ? 1 : 0
// 买家的对话对象是商家(1)，商家的对话对象是买家(0)
const peerRole = isSeller ? 0 : 1

const contacts = ref([])
const current = ref(null)
const messages = ref([])
const text = ref('')
const loadingMessages = ref(false)
const wsConnected = ref(false)
const messageBox = ref(null)

// 空会话时用于主动发起聊天：买家选商家，商家选买家
const picker = ref(false)
const pickerKeyword = ref('')
const pool = ref([])

const filteredPool = computed(() => {
  const keyword = pickerKeyword.value.trim()
  if (!keyword) return pool.value
  return pool.value.filter(
    (item) => (item.nickname || '').includes(keyword) || (item.username || '').includes(keyword),
  )
})

let socket = null
let reconnectTimer = null
let manualClose = false

function formatTime(date = new Date()) {
  const pad = (n) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(
    date.getMinutes(),
  )}:${pad(date.getSeconds())}`
}

// 后端 /chat/user 只查 sys_user，商家不在其中，这里用本地缓存补全会话列表
const contactCacheKey = `chatContacts_${myId}`

function readCachedContacts() {
  try {
    return JSON.parse(localStorage.getItem(contactCacheKey) || '[]')
  } catch (e) {
    return []
  }
}

function contactKey(item) {
  return `${Number(item.role ?? peerRole)}:${Number(item.id)}`
}

function cacheContact(item) {
  if (!item?.id) return
  const key = contactKey(item)
  const list = readCachedContacts().filter((it) => contactKey(it) !== key)
  list.unshift({
    id: item.id,
    role: Number(item.role ?? peerRole),
    nickname: item.nickname,
    avatarUrl: item.avatarUrl,
  })
  localStorage.setItem(contactCacheKey, JSON.stringify(list.slice(0, 50)))
}

async function loadContacts() {
  const res = await request.get('/chat/user')
  const remote = String(res.code) === '200' ? res.data || [] : []
  const remoteKeys = new Set(remote.map((item) => contactKey(item)))
  const cached = readCachedContacts()
    .filter((item) => !remoteKeys.has(contactKey(item)))
    .map((item) => ({ ...item, count: 0, online: false }))
  contacts.value = [...remote, ...cached]
}

async function openPicker() {
  if (!pool.value.length) {
    const res = await request.get(isSeller ? '/user' : '/seller')
    if (String(res.code) === '200') pool.value = res.data || []
  }
  pickerKeyword.value = ''
  picker.value = true
}

async function startChat(item) {
  picker.value = false
  if (Number(item.id) === Number(myId) && Number(item.role ?? peerRole) === myRole) {
    ElMessage.warning('不能和自己聊天')
    return
  }
  current.value = {
    id: item.id,
    role: Number(item.role ?? peerRole),
    nickname: item.nickname,
    avatarUrl: item.avatarUrl,
    count: 0,
    online: false,
  }
  cacheContact(current.value)
  await loadMessages()
}

async function loadMessages() {
  if (!current.value) return
  loadingMessages.value = true
  const peer = { toUserId: current.value.id, toRole: Number(current.value.role ?? peerRole) }
  try {
    // 打开会话即把对方发来的消息标记为已读
    await request.get('/chat/clear', {
      params: { fromUserId: myId, fromRole: myRole, ...peer },
    })
    const res = await request.get('/chat/messagehistory', {
      params: { fromUserId: myId, fromRole: myRole, ...peer },
    })
    if (String(res.code) === '200') messages.value = res.data || []
    scrollToBottom()
    loadContacts()
  } finally {
    loadingMessages.value = false
  }
}

async function selectContact(item) {
  current.value = item
  await loadMessages()
}

async function send() {
  const content = text.value.trim()
  if (!content || !current.value) return
  const time = formatTime()
  const peer = { toUserId: current.value.id, toUserRole: Number(current.value.role ?? peerRole) }
  const payload = {
    fromUserId: myId,
    ...peer,
    text: content,
    type: 'text',
    time,
    isRead: false,
  }
  const res = await request.post('/chat', payload)
  if (String(res.code) !== '200') return

  messages.value.push({ ...payload, fromUserRole: myRole, tempId: `local-${Date.now()}` })
  text.value = ''
  scrollToBottom()

  if (socket && socket.readyState === WebSocket.OPEN) {
    socket.send(JSON.stringify({ ...peer, text: content, type: 'text', time }))
  }
}

function clearHistory() {
  ElMessageBox.confirm('确定清空与当前联系人的聊天记录吗？此操作不可恢复。', '提示', { type: 'warning' })
    .then(async () => {
      const ids = messages.value.filter((msg) => msg.id).map((msg) => msg.id)
      if (!ids.length) {
        ElMessage.info('没有可清空的消息')
        return
      }
      const res = await request.post('/chat/del/batch', ids)
      if (String(res.code) === '200') {
        ElMessage.success('聊天记录已清空')
        messages.value = []
        loadContacts()
      }
    })
    .catch(() => {})
}

function scrollToBottom() {
  nextTick(() => {
    if (messageBox.value) messageBox.value.scrollTop = messageBox.value.scrollHeight
  })
}

function connectWs() {
  if (!myId) return
  const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
  const url = `${protocol}://${window.location.host}/chatServer/${myRole}/${myId}`
  try {
    socket = new WebSocket(url)
  } catch (e) {
    return
  }
  socket.onopen = () => {
    wsConnected.value = true
  }
  socket.onmessage = (event) => {
    let data = null
    try {
      data = JSON.parse(event.data)
    } catch (e) {
      return
    }
    if (
      current.value &&
      Number(data.fromUserId) === Number(current.value.id) &&
      Number(data.fromUserRole) === Number(current.value.role ?? peerRole)
    ) {
      messages.value.push({
        ...data,
        tempId: `ws-${Date.now()}`,
      })
      scrollToBottom()
      request.get('/chat/clear', {
        params: {
          fromUserId: myId,
          fromRole: myRole,
          toUserId: current.value.id,
          toRole: Number(current.value.role ?? peerRole),
        },
      })
    }
    loadContacts()
  }
  socket.onclose = () => {
    wsConnected.value = false
    if (!manualClose) {
      reconnectTimer = setTimeout(connectWs, 3000)
    }
  }
  socket.onerror = () => {
    wsConnected.value = false
  }
}

async function openFromQuery() {
  const toUserId = route.query.toUserId ? Number(route.query.toUserId) : null
  if (!toUserId) return
  const res = await request.get(isSeller ? `/user/${toUserId}` : `/seller/${toUserId}`)
  const data = String(res.code) === '200' ? res.data : null
  current.value = {
    id: toUserId,
    role: peerRole,
    nickname: data?.nickname || `${isSeller ? '买家' : '商家'} #${toUserId}`,
    avatarUrl: data?.avatarUrl || '',
    count: 0,
    online: false,
  }
  cacheContact(current.value)
  await loadMessages()
}

onMounted(async () => {
  await loadContacts()
  await openFromQuery()
  connectWs()
})

onBeforeUnmount(() => {
  manualClose = true
  if (reconnectTimer) clearTimeout(reconnectTimer)
  if (socket) socket.close()
})
</script>

<style scoped>
.chat-page {
  display: flex;
  gap: 14px;
  height: calc(100vh - 180px);
  min-height: 480px;
}
.contact-panel {
  width: 240px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 12px;
  padding: 14px 12px;
  display: flex;
  flex-direction: column;
}
.contact-panel h3 {
  margin: 0 0 10px;
  font-size: 15px;
  color: #111827;
  padding-left: 6px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.picker-list {
  max-height: 340px;
  overflow-y: auto;
}
.picker-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 6px;
  border-radius: 8px;
  cursor: pointer;
}
.picker-item:hover {
  background: #f5f7fa;
}
.picker-info {
  display: flex;
  flex-direction: column;
}
.picker-name {
  font-size: 13px;
  color: #1f2937;
}
.picker-sub {
  font-size: 12px;
  color: #9ca3af;
}
.contact-list {
  flex: 1;
  overflow-y: auto;
}
.contact-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 8px;
  border-radius: 8px;
  cursor: pointer;
}
.contact-item:hover {
  background: #f5f7fa;
}
.contact-item.active {
  background: #eef2ff;
}
.contact-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}
.contact-name {
  font-size: 13px;
  color: #1f2937;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.contact-online {
  font-size: 12px;
  color: #9ca3af;
}
.chat-panel {
  flex: 1;
  min-width: 0;
  background: #fff;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.chat-head {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 18px;
  border-bottom: 1px solid #f0f1f4;
}
.chat-title {
  font-size: 15px;
  font-weight: 600;
  color: #111827;
}
.chat-head .el-button {
  margin-left: auto;
}
.message-box {
  flex: 1;
  overflow-y: auto;
  padding: 18px;
  background: #fafbfc;
}
.chat-empty {
  text-align: center;
  color: #9ca3af;
  font-size: 13px;
  padding: 40px 0;
}
.message-row {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
  align-items: flex-start;
}
.message-row.mine {
  flex-direction: row-reverse;
}
.bubble-wrap {
  max-width: 60%;
  display: flex;
  flex-direction: column;
}
.message-row.mine .bubble-wrap {
  align-items: flex-end;
}
.bubble {
  background: #fff;
  border-radius: 10px;
  padding: 10px 14px;
  font-size: 13px;
  color: #1f2937;
  line-height: 1.6;
  word-break: break-word;
  box-shadow: 0 1px 3px rgba(15, 23, 42, 0.06);
}
.message-row.mine .bubble {
  background: #4f46e5;
  color: #fff;
}
.time {
  font-size: 11px;
  color: #9ca3af;
  margin-top: 4px;
}
.input-area {
  border-top: 1px solid #f0f1f4;
  padding: 12px 16px;
}
.input-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 10px;
}
@media (max-width: 800px) {
  .contact-panel {
    width: 180px;
  }
}
</style>
