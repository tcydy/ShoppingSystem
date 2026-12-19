<template>
  <div class="orders-page">
    <div class="toolbar">
      <el-tabs v-model="activeTab" class="tabs" @tab-change="onTabChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待付款" name="0" />
        <el-tab-pane label="待发货" name="1" />
        <el-tab-pane label="待收货" name="2" />
        <el-tab-pane label="已完成" name="3" />
        <el-tab-pane label="已取消" name="4" />
        <el-tab-pane label="待退款" name="5" />
        <el-tab-pane label="已退款" name="6" />
      </el-tabs>
      <div class="search">
        <el-input v-model="keyword" placeholder="订单号 / 商品名称" clearable style="width: 230px" @keyup.enter="applySearch">
          <template #append>
            <el-button @click="applySearch"><el-icon><Search /></el-icon></el-button>
          </template>
        </el-input>
      </div>
    </div>

    <el-table v-loading="loading" :data="list" style="width: 100%">
      <el-table-column prop="no" label="订单号" min-width="170" />
      <el-table-column label="商品" min-width="200">
        <template #default="{ row }">
          <div class="goods-cell">
            <AppImage :src="row.goodsImg" class="goods-img" />
            <span class="goods-name">{{ row.goodsName }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="userNickname" label="买家" width="110" />
      <el-table-column prop="sellerNickname" label="商家" width="110" />
      <el-table-column label="实付" width="105">
        <template #default="{ row }">¥{{ formatMoney(row.payAmount) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="96">
        <template #default="{ row }">
          <el-tag size="small" :type="orderStatusType(row.status)">{{ orderStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="下单时间" width="160" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && !list.length" description="暂无订单" :image-size="70" />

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

    <el-drawer v-model="drawer" title="订单详情" size="500px">
      <template v-if="current">
        <div class="block">
          <h4>订单信息</h4>
          <p><span>订单号</span>{{ current.no }}</p>
          <p><span>状态</span>
            <el-tag size="small" :type="orderStatusType(current.status)">
              {{ orderStatusText(current.status) }}
            </el-tag>
          </p>
          <p><span>下单时间</span>{{ current.createTime }}</p>
          <p><span>支付方式</span>{{ payTypeText(current.payType) }}</p>
          <p><span>支付时间</span>{{ current.payTime || '-' }}</p>
          <p><span>快递单号</span>{{ current.expressNo || '-' }}</p>
        </div>

        <div class="block">
          <h4>买卖双方</h4>
          <p><span>买家</span>{{ current.userNickname || '-' }}（ID {{ current.userId }}）</p>
          <p><span>商家</span>{{ current.sellerNickname || '-' }}（ID {{ current.sellerId }}）</p>
          <p><span>收货人</span>{{ current.addressName || '-' }} {{ current.addressPhone || '' }}</p>
          <p><span>地址</span>{{ current.addressAddress }}{{ current.addressInfo }}</p>
        </div>

        <div class="block">
          <h4>金额</h4>
          <p><span>商品总价</span>¥{{ formatMoney(current.totalAmount) }}</p>
          <p><span>运费</span>¥{{ formatMoney(current.shipPrice) }}</p>
          <p><span>实付</span><b class="pay">¥{{ formatMoney(current.payAmount) }}</b></p>
        </div>

        <div class="block">
          <h4>操作流水</h4>
          <el-timeline v-if="logs.length">
            <el-timeline-item
              v-for="(log, index) in logs"
              :key="log.id"
              :timestamp="log.createTime"
              :type="log.undone ? 'info' : 'primary'"
            >
              <div class="log-row">
                <span>{{ log.actionName }}</span>
                <el-tag v-if="log.undone" size="small" type="info">已撤销</el-tag>
                <el-button
                  v-else-if="index === 0"
                  text
                  type="danger"
                  size="small"
                  @click="undo(log)"
                >
                  撤销此操作
                </el-button>
              </div>
              <div class="log-meta">
                {{ roleText(log.operatorRole) }} · 状态 {{ orderStatusText(log.beforeStatus) }} →
                {{ orderStatusText(log.afterStatus) }}
              </div>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无操作记录" :image-size="50" />
          <p v-if="logs.length > 1" class="undo-tip">仅支持撤销最近一次可撤销的操作</p>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { pickRows, pickTotal } from '@/utils/page'
import { formatMoney, orderStatusText, orderStatusType, payTypeText } from '@/utils/dict'

const activeTab = ref('all')
const keyword = ref('')
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 10
const loading = ref(false)

const drawer = ref(false)
const current = ref(null)
const logs = ref([])

function roleText(role) {
  if (role === 'ROLE_SELLER') return '商家'
  if (role === 'ROLE_ADMIN') return '管理员'
  return '买家'
}

async function loadList() {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize }
    if (activeTab.value !== 'all') params.status = Number(activeTab.value)
    if (keyword.value) {
      if (/^\d+$/.test(keyword.value)) params.no = keyword.value
      else params.goodsName = keyword.value
    }
    const res = await request.get('/orders/findPage', { params })
    if (String(res.code) === '200') {
      list.value = pickRows(res)
      total.value = pickTotal(res)
    }
  } finally {
    loading.value = false
  }
}

function onTabChange() {
  pageNum.value = 1
  loadList()
}

function applySearch() {
  pageNum.value = 1
  loadList()
}

function changePage(page) {
  pageNum.value = page
  loadList()
}

async function loadLogs(orderId) {
  const res = await request.get(`/orderLog/list/${orderId}`)
  logs.value = String(res.code) === '200' ? res.data || [] : []
}

async function openDetail(row) {
  current.value = row
  drawer.value = true
  await loadLogs(row.id)
}

function undo(log) {
  ElMessageBox.confirm(
    `确定撤销「${log.actionName}」吗？撤销后订单将回到操作前状态，并通知买家。`,
    '撤销操作',
    { type: 'warning' },
  )
    .then(async () => {
      const res = await request.post(`/orderLog/undo/${log.id}`)
      if (String(res.code) === '200') {
        ElMessage.success('已撤销')
        await loadList()
        const detail = await request.get(`/orders/${current.value.id}`)
        if (String(detail.code) === '200') current.value = detail.data
        await loadLogs(current.value.id)
      }
    })
    .catch(() => {})
}

onMounted(loadList)
</script>

<style scoped>
.orders-page {
  background: #fff;
  border-radius: 12px;
  padding: 12px 22px 20px;
}
.toolbar {
  display: flex;
  align-items: center;
  gap: 16px;
}
.tabs {
  flex: 1;
}
.search {
  padding-top: 8px;
}
.goods-cell {
  display: flex;
  gap: 10px;
  align-items: center;
}
.goods-img {
  width: 44px;
  height: 44px;
  border-radius: 6px;
  object-fit: cover;
  background: #f2f3f5;
}
.goods-name {
  font-size: 13px;
  color: #1f2937;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
.block {
  margin-bottom: 20px;
}
.block h4 {
  margin: 0 0 10px;
  font-size: 14px;
  color: #111827;
}
.block p {
  margin: 0 0 8px;
  font-size: 13px;
  color: #4b5563;
  display: flex;
  gap: 12px;
}
.block p span {
  width: 76px;
  flex-shrink: 0;
  color: #9ca3af;
}
.block .pay {
  color: #ef4444;
  font-size: 16px;
}
.log-row {
  display: flex;
  align-items: center;
  gap: 8px;
}
.log-meta {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 4px;
}
.undo-tip {
  margin: 8px 0 0;
  font-size: 12px;
  color: #9ca3af;
}
</style>
