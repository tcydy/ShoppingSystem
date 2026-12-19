<template>
  <div class="orders-page">
    <div class="toolbar">
      <el-tabs v-model="activeTab" class="tabs" @tab-change="onTabChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待付款" name="0" />
        <el-tab-pane label="待发货" name="1" />
        <el-tab-pane label="待收货" name="2" />
        <el-tab-pane label="已完成" name="3" />
        <el-tab-pane label="退款中" name="5" />
        <el-tab-pane label="已取消" name="4" />
      </el-tabs>
      <div class="search">
        <el-input v-model="keyword" placeholder="订单号 / 商品名称" clearable style="width: 230px" @keyup.enter="applySearch">
          <template #append>
            <el-button @click="applySearch"><el-icon><Search /></el-icon></el-button>
          </template>
        </el-input>
      </div>
    </div>

    <el-table v-loading="loading" :data="orders" style="width: 100%">
      <el-table-column prop="no" label="订单号" min-width="170" />
      <el-table-column label="商品" min-width="240">
        <template #default="{ row }">
          <div class="goods-cell">
            <AppImage :src="row.goodsImg" class="goods-img" />
            <div>
              <p class="goods-name">{{ row.goodsName }}</p>
              <p class="goods-meta">× {{ row.number }}</p>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="userNickname" label="买家" width="120" />
      <el-table-column label="实付" width="110">
        <template #default="{ row }">¥{{ formatMoney(row.payAmount) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag size="small" :type="orderStatusType(row.status)">{{ orderStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="下单时间" width="160" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button v-if="Number(row.status) === 1" text type="primary" size="small" @click="openShip(row)">
            发货
          </el-button>
          <el-button text size="small" @click="openDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && !orders.length" description="暂无订单" :image-size="70" />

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

    <!-- 发货 -->
    <el-dialog v-model="shipDialog" title="订单发货" width="440px">
      <p class="ship-tip">订单号：{{ currentOrder?.no }}</p>
      <el-form label-width="80px">
        <el-form-item label="快递单号">
          <el-input v-model="expressNo" placeholder="请输入快递单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipDialog = false">取消</el-button>
        <el-button type="primary" :loading="shipping" @click="confirmShip">确认发货</el-button>
      </template>
    </el-dialog>

    <!-- 详情 -->
    <el-drawer v-model="detailDrawer" title="订单详情" size="480px">
      <template v-if="currentOrder">
        <div class="detail-block">
          <h4>订单信息</h4>
          <p><span>订单号</span>{{ currentOrder.no }}</p>
          <p><span>状态</span>
            <el-tag size="small" :type="orderStatusType(currentOrder.status)">
              {{ orderStatusText(currentOrder.status) }}
            </el-tag>
          </p>
          <p><span>下单时间</span>{{ currentOrder.createTime }}</p>
          <p><span>支付方式</span>{{ payTypeText(currentOrder.payType) }}</p>
          <p><span>支付时间</span>{{ currentOrder.payTime || '-' }}</p>
          <p><span>快递单号</span>{{ currentOrder.expressNo || '-' }}</p>
        </div>

        <div class="detail-block">
          <h4>买家与收货信息</h4>
          <p><span>买家</span>{{ currentOrder.userNickname || '-' }}</p>
          <p><span>收货人</span>{{ currentOrder.addressName || '-' }}</p>
          <p><span>电话</span>{{ currentOrder.addressPhone || '-' }}</p>
          <p><span>地址</span>{{ currentOrder.addressAddress }}{{ currentOrder.addressInfo }}</p>
        </div>

        <div class="detail-block">
          <h4>商品与金额</h4>
          <div class="goods-line">
            <AppImage :src="currentOrder.goodsImg" class="goods-img" />
            <div>
              <p class="goods-name">{{ currentOrder.goodsName }}</p>
              <p class="goods-meta">单价 ¥{{ formatMoney(currentOrder.goodsPrice) }} × {{ currentOrder.number }}</p>
            </div>
          </div>
          <p><span>商品总价</span>¥{{ formatMoney(currentOrder.totalAmount) }}</p>
          <p><span>运费</span>¥{{ formatMoney(currentOrder.shipPrice) }}</p>
          <p><span>实付</span><b class="pay">¥{{ formatMoney(currentOrder.payAmount) }}</b></p>
        </div>

        <div class="detail-block">
          <h4>操作流水</h4>
          <el-timeline v-if="logs.length">
            <el-timeline-item
              v-for="log in logs"
              :key="log.id"
              :timestamp="log.createTime"
              :type="log.undone ? 'info' : 'primary'"
            >
              {{ log.actionName }}
              <span class="log-role">{{ roleText(log.operatorRole) }}</span>
              <el-tag v-if="log.undone" size="small" type="info">已撤销</el-tag>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无操作记录" :image-size="50" />
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import request, { requestGetWithBody } from '@/utils/request'
import { pickRows, pickTotal } from '@/utils/page'
import { formatMoney, orderStatusText, orderStatusType, payTypeText } from '@/utils/dict'

const route = useRoute()
const router = useRouter()

const activeTab = ref('all')
const keyword = ref('')
const orders = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 10
const loading = ref(false)

const shipDialog = ref(false)
const shipping = ref(false)
const currentOrder = ref(null)
const expressNo = ref('')
const detailDrawer = ref(false)
const logs = ref([])

function roleText(role) {
  if (role === 'ROLE_SELLER') return '（商家）'
  if (role === 'ROLE_ADMIN') return '（管理员）'
  return '（买家）'
}

async function loadOrders() {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize, flag: 1 }
    if (activeTab.value !== 'all') params.status = Number(activeTab.value)
    if (keyword.value) {
      if (/^\d+$/.test(keyword.value)) params.no = keyword.value
      else params.goodsName = keyword.value
    }
    const res = await request.get('/orders/findPage', { params })
    if (String(res.code) === '200') {
      orders.value = pickRows(res)
      total.value = pickTotal(res)
    }
  } finally {
    loading.value = false
  }
}

function onTabChange() {
  pageNum.value = 1
  loadOrders()
}

function applySearch() {
  pageNum.value = 1
  loadOrders()
}

function changePage(page) {
  pageNum.value = page
  loadOrders()
}

function openShip(row) {
  currentOrder.value = row
  expressNo.value = ''
  shipDialog.value = true
}

async function confirmShip() {
  if (!expressNo.value) {
    ElMessage.warning('请输入快递单号')
    return
  }
  shipping.value = true
  try {
    // 后端是 GET + JSON 请求体，浏览器发不了 GET body，交由开发代理转换
    const res = await requestGetWithBody('/orders/shipment', {
      id: currentOrder.value.id,
      expressNo: expressNo.value,
    })
    if (String(res.code) === '200') {
      ElMessage.success('发货成功')
      shipDialog.value = false
      loadOrders()
    }
  } finally {
    shipping.value = false
  }
}

async function openDetail(row) {
  currentOrder.value = row
  detailDrawer.value = true
  const res = await request.get(`/orderLog/list/${row.id}`)
  logs.value = String(res.code) === '200' ? res.data || [] : []
}

async function openFromQuery() {
  const orderId = route.query.orderId ? Number(route.query.orderId) : null
  if (!orderId) return
  const res = await request.get(`/orders/${orderId}`)
  if (String(res.code) === '200' && res.data) {
    openDetail(res.data)
    router.replace('/seller/orders')
  }
}

onMounted(async () => {
  await loadOrders()
  await openFromQuery()
})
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
  width: 48px;
  height: 48px;
  border-radius: 6px;
  object-fit: cover;
  background: #f2f3f5;
}
.goods-name {
  margin: 0 0 4px;
  font-size: 13px;
  color: #1f2937;
}
.goods-meta {
  margin: 0;
  font-size: 12px;
  color: #9ca3af;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
.ship-tip {
  margin: 0 0 14px;
  font-size: 13px;
  color: #6b7280;
}
.detail-block {
  margin-bottom: 20px;
}
.detail-block h4 {
  margin: 0 0 10px;
  font-size: 14px;
  color: #111827;
}
.detail-block p {
  margin: 0 0 8px;
  font-size: 13px;
  color: #4b5563;
  display: flex;
  gap: 12px;
}
.detail-block p span {
  width: 76px;
  flex-shrink: 0;
  color: #9ca3af;
}
.detail-block .pay {
  color: #ef4444;
  font-size: 16px;
}
.goods-line {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 12px;
}
.log-role {
  color: #9ca3af;
  font-size: 12px;
}
</style>
