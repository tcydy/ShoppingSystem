<template>
  <div class="notice-page">
    <div class="head">
      <h2>消息中心</h2>
      <div class="head-actions">
        <span class="unread-tip">未读 {{ unreadCount }} 条</span>
        <el-button text type="primary" :disabled="!unreadCount" @click="readAll">全部已读</el-button>
      </div>
    </div>

    <el-tabs v-model="activeFilter" @tab-change="reload">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane label="订单通知" name="type0" />
      <el-tab-pane label="系统通知" name="type1" />
      <el-tab-pane label="未读" name="unread" />
    </el-tabs>

    <div v-loading="loading" class="notice-list">
      <div
        v-for="item in list"
        :key="item.id"
        class="notice-item"
        :class="{ unread: !item.isRead }"
        @click="openNotice(item)"
      >
        <span class="dot" v-if="!item.isRead"></span>
        <div class="notice-main">
          <div class="notice-title-row">
            <span class="notice-title">{{ item.title }}</span>
            <el-tag size="small" :type="Number(item.type) === 0 ? 'primary' : 'info'">
              {{ noticeTypeText(item.type) }}
            </el-tag>
          </div>
          <p class="notice-content">{{ item.content }}</p>
          <p class="notice-meta">
            <span>{{ item.createTime }}</span>
            <span v-if="item.orderNo">订单号：{{ item.orderNo }}</span>
          </p>
        </div>
        <div class="notice-actions">
          <el-button
            v-if="item.orderId"
            text
            type="primary"
            size="small"
            @click.stop="goOrder(item)"
          >
            查看订单
          </el-button>
          <el-button text type="danger" size="small" @click.stop="removeNotice(item)">删除</el-button>
        </div>
      </div>

      <el-empty v-if="!loading && !list.length" description="暂无消息" />
    </div>

    <div class="pager">
      <el-pagination
        v-if="total > pageSize"
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="pageNum"
        @current-change="changePage"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="current?.title" width="520px">
      <p class="dialog-content">{{ current?.content }}</p>
      <p class="dialog-meta">{{ current?.createTime }}</p>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button v-if="current?.orderId" type="primary" @click="goOrder(current)">查看订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { pickRows, pickTotal } from '@/utils/page'
import { noticeTypeText } from '@/utils/dict'
import { noticeUnread, refreshNoticeUnread } from '@/utils/store'
import { getAccount } from '@/utils/request'

const router = useRouter()

const activeFilter = ref('all')
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 10
const loading = ref(false)
const dialogVisible = ref(false)
const current = ref(null)

const unreadCount = computed(() => noticeUnread.value)
const account = getAccount()
const isSeller = account?.role === 'ROLE_SELLER'

function buildParams() {
  const params = { pageNum: pageNum.value, pageSize }
  if (activeFilter.value === 'type0') params.type = 0
  if (activeFilter.value === 'type1') params.type = 1
  if (activeFilter.value === 'unread') params.isRead = 0
  return params
}

async function loadList() {
  loading.value = true
  try {
    const res = await request.get('/userNotice/page', { params: buildParams() })
    if (String(res.code) === '200') {
      list.value = pickRows(res)
      total.value = pickTotal(res)
    }
  } finally {
    loading.value = false
  }
}

function reload() {
  pageNum.value = 1
  loadList()
}

function changePage(page) {
  pageNum.value = page
  loadList()
}

async function openNotice(item) {
  current.value = item
  dialogVisible.value = true
  if (!item.isRead) {
    const res = await request.post(`/userNotice/read/${item.id}`)
    if (String(res.code) === '200') {
      item.isRead = true
      refreshNoticeUnread()
    }
  }
}

async function readAll() {
  const res = await request.post('/userNotice/read/all')
  if (String(res.code) === '200') {
    ElMessage.success('已全部标记为已读')
    refreshNoticeUnread()
    loadList()
  }
}

async function removeNotice(item) {
  const res = await request.delete(`/userNotice/${item.id}`)
  if (String(res.code) === '200') {
    ElMessage.success('已删除')
    refreshNoticeUnread()
    loadList()
  }
}

function goOrder(item) {
  if (!item.orderId) return
  dialogVisible.value = false
  if (isSeller) router.push({ path: '/seller/orders', query: { orderId: item.orderId } })
  else router.push(`/front/user/orders/${item.orderId}`)
}

onMounted(() => {
  refreshNoticeUnread()
  loadList()
})
</script>

<style scoped>
.notice-page {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
}
.head {
  display: flex;
  align-items: center;
  margin-bottom: 6px;
}
.head h2 {
  margin: 0;
  font-size: 18px;
  color: #111827;
}
.head-actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 12px;
}
.unread-tip {
  font-size: 12px;
  color: #9ca3af;
}
.notice-list {
  min-height: 120px;
}
.notice-item {
  display: flex;
  gap: 12px;
  padding: 14px 12px;
  border-bottom: 1px solid #f3f4f6;
  cursor: pointer;
  border-radius: 8px;
}
.notice-item:hover {
  background: #fafbfc;
}
.dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #ef4444;
  margin-top: 8px;
  flex-shrink: 0;
}
.notice-main {
  flex: 1;
  min-width: 0;
}
.notice-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}
.notice-title {
  font-size: 14px;
  color: #1f2937;
}
.notice-item.unread .notice-title {
  font-weight: 600;
}
.notice-content {
  margin: 0 0 6px;
  font-size: 13px;
  color: #6b7280;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.notice-meta {
  margin: 0;
  display: flex;
  gap: 18px;
  font-size: 12px;
  color: #9ca3af;
}
.notice-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
.dialog-content {
  margin: 0 0 12px;
  font-size: 14px;
  color: #374151;
  line-height: 1.8;
  white-space: pre-wrap;
}
.dialog-meta {
  margin: 0;
  font-size: 12px;
  color: #9ca3af;
}
</style>
