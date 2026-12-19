<template>
  <div class="orders-page">
    <div class="orders-head">
      <h2>我的订单</h2>
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="订单号 / 商品名称" clearable style="width: 240px" @keyup.enter="applySearch">
          <template #append>
            <el-button @click="applySearch"><el-icon><Search /></el-icon></el-button>
          </template>
        </el-input>
      </div>
    </div>

    <el-tabs v-model="activeTab" @tab-change="onTabChange">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane label="待付款" name="0" />
      <el-tab-pane label="待发货" name="1" />
      <el-tab-pane label="待收货" name="2" />
      <el-tab-pane label="已完成" name="3" />
      <el-tab-pane label="已取消" name="4" />
      <el-tab-pane label="退款中" name="5" />
    </el-tabs>

    <div v-loading="loading" class="order-list">
      <div v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-top">
          <span class="order-no">订单号：{{ order.no }}</span>
          <span class="order-time">{{ order.createTime }}</span>
          <span class="order-seller">店铺：{{ order.sellerNickname || '-' }}</span>
          <el-tag :type="orderStatusType(order.status)" size="small" class="order-status">
            {{ orderStatusText(order.status) }}
          </el-tag>
        </div>

        <div class="order-body">
          <router-link :to="`/front/goods/${order.goodsId}`" class="goods-cell">
            <AppImage :src="order.goodsImg" class="goods-img" />
            <div>
              <p class="goods-name">{{ order.goodsName }}</p>
              <p class="goods-meta">数量 × {{ order.number }}</p>
            </div>
          </router-link>
          <div class="order-amount">
            <span class="label">实付</span>
            <span class="amount">¥{{ formatMoney(order.payAmount) }}</span>
          </div>
        </div>

        <div class="order-bottom">
          <router-link class="detail-link" :to="`/front/user/orders/${order.id}`">查看详情</router-link>
          <div class="order-actions">
            <template v-if="Number(order.status) === 0">
              <el-button size="small" @click="cancelOrder(order)">取消订单</el-button>
              <el-button size="small" type="danger" @click="router.push(`/front/order/pay/${order.id}`)">去支付</el-button>
            </template>
            <template v-else-if="Number(order.status) === 1">
              <el-button size="small" @click="cancelOrder(order)">取消订单</el-button>
            </template>
            <template v-else-if="Number(order.status) === 2">
              <el-button size="small" @click="cancelOrder(order)">取消订单</el-button>
              <el-button size="small" type="primary" @click="receipt(order)">确认收货</el-button>
            </template>
            <template v-else-if="Number(order.status) === 3">
              <el-button v-if="!order.userRate" size="small" type="primary" @click="openReview(order)">评价</el-button>
              <el-button v-else size="small" @click="openReview(order, true)">查看评价</el-button>
            </template>
            <template v-else-if="Number(order.status) === 5">
              <el-tag size="small" type="danger">退款申请中</el-tag>
            </template>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && !orders.length" description="暂无订单">
        <el-button type="primary" @click="router.push('/front/goods')">去逛逛</el-button>
      </el-empty>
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

    <el-dialog v-model="reviewDialog" :title="readonlyReview ? '我的评价' : '评价商品'" width="480px">
      <div class="review-goods">
        <AppImage :src="reviewTarget?.goodsImg" class="review-img" />
        <span>{{ reviewTarget?.goodsName }}</span>
      </div>
      <el-form label-width="60px">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.userRate" :disabled="readonlyReview" />
        </el-form-item>
        <el-form-item label="评价">
          <el-input
            v-model="reviewForm.userReview"
            type="textarea"
            :rows="4"
            maxlength="200"
            show-word-limit
            :disabled="readonlyReview"
            placeholder="说说这件商品怎么样"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialog = false">关闭</el-button>
        <el-button v-if="!readonlyReview" type="primary" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { pickRows, pickTotal } from '@/utils/page'
import { formatMoney, orderStatusText, orderStatusType } from '@/utils/dict'

const route = useRoute()
const router = useRouter()

const activeTab = ref(route.query.status !== undefined ? String(route.query.status) : 'all')
const keyword = ref('')
const orders = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 5
const loading = ref(false)

const reviewDialog = ref(false)
const readonlyReview = ref(false)
const reviewTarget = ref(null)
const reviewForm = reactive({ id: null, userRate: 5, userReview: '' })

async function loadOrders() {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize, flag: 0 }
    if (activeTab.value !== 'all') params.status = Number(activeTab.value)
    if (keyword.value) {
      // 纯数字按订单号查，其余按商品名查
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
  router.replace({ path: '/front/user/orders', query: activeTab.value === 'all' ? {} : { status: activeTab.value } })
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

function cancelOrder(order) {
  ElMessageBox.confirm('确定要取消该订单吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.get(`/orders/cancel/${order.id}`)
      if (String(res.code) === '200') {
        ElMessage.success('订单已取消')
        loadOrders()
      }
    })
    .catch(() => {})
}

function receipt(order) {
  ElMessageBox.confirm('请确认已收到商品，确认后订单完成。', '确认收货', { type: 'warning' })
    .then(async () => {
      const res = await request.get(`/orders/receipt/${order.id}`)
      if (String(res.code) === '200') {
        ElMessage.success('已确认收货，欢迎评价')
        loadOrders()
      }
    })
    .catch(() => {})
}

function openReview(order, readonly = false) {
  reviewTarget.value = order
  readonlyReview.value = readonly
  reviewForm.id = order.id
  reviewForm.userRate = Number(order.userRate || 5)
  reviewForm.userReview = order.userReview || ''
  reviewDialog.value = true
}

async function submitReview() {
  if (!reviewForm.userRate) {
    ElMessage.warning('请选择评分')
    return
  }
  const res = await request.post('/orders/saveJudge', {
    id: reviewForm.id,
    userRate: reviewForm.userRate,
    userReview: reviewForm.userReview,
  })
  if (String(res.code) === '200') {
    ElMessage.success('评价成功')
    reviewDialog.value = false
    loadOrders()
  }
}

onMounted(loadOrders)
</script>

<style scoped>
.orders-page {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
}
.orders-head {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}
.orders-head h2 {
  margin: 0;
  font-size: 18px;
  color: #111827;
}
.search-bar {
  margin-left: auto;
}
.order-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 120px;
  margin-top: 8px;
}
.order-card {
  border: 1px solid #eef0f3;
  border-radius: 10px;
  overflow: hidden;
}
.order-top {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 10px 16px;
  background: #fafbfc;
  font-size: 12px;
  color: #6b7280;
}
.order-seller {
  margin-left: auto;
}
.order-body {
  display: flex;
  align-items: center;
  padding: 14px 16px;
}
.goods-cell {
  display: flex;
  gap: 12px;
  align-items: center;
  text-decoration: none;
  color: inherit;
  flex: 1;
}
.goods-img {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  object-fit: cover;
  background: #f2f3f5;
}
.goods-name {
  margin: 0 0 6px;
  font-size: 14px;
  color: #1f2937;
}
.goods-meta {
  margin: 0;
  font-size: 12px;
  color: #9ca3af;
}
.order-amount {
  text-align: right;
}
.order-amount .label {
  font-size: 12px;
  color: #9ca3af;
  margin-right: 6px;
}
.order-amount .amount {
  font-size: 17px;
  font-weight: 600;
  color: #ef4444;
}
.order-bottom {
  display: flex;
  align-items: center;
  padding: 10px 16px;
  border-top: 1px dashed #eef0f3;
}
.detail-link {
  font-size: 12px;
  color: #6b7280;
  text-decoration: none;
}
.detail-link:hover {
  color: #4f46e5;
}
.order-actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 18px;
}
.review-goods {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 14px;
  font-size: 13px;
  color: #374151;
}
.review-img {
  width: 46px;
  height: 46px;
  border-radius: 6px;
  object-fit: cover;
  background: #f2f3f5;
}
</style>
