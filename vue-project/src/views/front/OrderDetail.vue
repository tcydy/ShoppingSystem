<template>
  <div v-loading="loading" class="detail-page">
    <template v-if="order">
      <div class="card">
        <div class="head">
          <h2>订单详情</h2>
          <el-tag :type="orderStatusType(order.status)">{{ orderStatusText(order.status) }}</el-tag>
          <span class="order-no">订单号：{{ order.no }}</span>
        </div>

        <el-steps v-if="![4, 5, 6].includes(Number(order.status))" :active="stepActive" align-center class="steps">
          <el-step title="提交订单" :description="order.createTime" />
          <el-step title="付款成功" :description="order.payTime || '待付款'" />
          <el-step title="商家发货" :description="order.expressNo ? '已发货' : '待发货'" />
          <el-step title="确认收货" :description="Number(order.status) >= 3 ? order.updateTime : '待收货'" />
          <el-step title="交易完成" :description="Number(order.status) === 3 ? '已完成' : '未完成'" />
        </el-steps>
        <el-alert
          v-else
          :title="`该订单${orderStatusText(order.status)}`"
          :type="Number(order.status) === 5 ? 'warning' : 'info'"
          :closable="false"
          show-icon
          class="steps"
        />
      </div>

      <div class="card">
        <h3>收货信息</h3>
        <div class="info-grid">
          <p><span>收货人</span>{{ order.addressName || '-' }}</p>
          <p><span>联系电话</span>{{ order.addressPhone || '-' }}</p>
          <p class="full"><span>收货地址</span>{{ order.addressAddress }}{{ order.addressInfo }}</p>
          <p><span>快递单号</span>{{ order.expressNo || '暂无' }}</p>
          <p><span>支付方式</span>{{ payTypeText(order.payType) }}</p>
        </div>
      </div>

      <div class="card">
        <h3>商品信息</h3>
        <div class="goods-row">
          <router-link :to="`/front/goods/${order.goodsId}`" class="goods-cell">
            <AppImage :src="order.goodsImg" class="goods-img" />
            <div>
              <p class="goods-name">{{ order.goodsName }}</p>
              <p class="goods-meta">店铺：{{ order.sellerNickname || '-' }}</p>
            </div>
          </router-link>
          <div class="price-cell">
            <p>单价 <b>¥{{ formatMoney(order.goodsPrice) }}</b></p>
            <p>数量 <b>× {{ order.number }}</b></p>
          </div>
        </div>

        <div class="amount-list">
          <p><span>商品总价</span><b>¥{{ formatMoney(order.totalAmount) }}</b></p>
          <p><span>运费</span><b>¥{{ formatMoney(order.shipPrice) }}</b></p>
          <p><span>优惠金额</span><b class="discount">-¥{{ formatMoney(discount) }}</b></p>
          <p class="payable"><span>实付金额</span><b>¥{{ formatMoney(order.payAmount) }}</b></p>
        </div>
      </div>

      <div v-if="Number(order.status) === 3" class="card">
        <h3>我的评价</h3>
        <div v-if="order.userRate" class="review-box">
          <el-rate :model-value="Number(order.userRate)" disabled />
          <p>{{ order.userReview || '未填写评价内容' }}</p>
        </div>
        <div v-else class="review-empty">
          <span>还没有评价这件商品</span>
          <el-button size="small" type="primary" @click="reviewDialog = true">去评价</el-button>
        </div>
      </div>

      <div class="action-bar">
        <template v-if="Number(order.status) === 0">
          <el-button @click="cancelOrder">取消订单</el-button>
          <el-button type="danger" @click="router.push(`/front/order/pay/${order.id}`)">去支付</el-button>
        </template>
        <template v-else-if="Number(order.status) === 1">
          <el-button @click="cancelOrder">取消订单</el-button>
        </template>
        <template v-else-if="Number(order.status) === 2">
          <el-button @click="cancelOrder">申请退款</el-button>
          <el-button type="primary" @click="receipt">确认收货</el-button>
        </template>
        <el-button v-if="![0, 5].includes(Number(order.status))" text @click="contactSeller">
          联系商家
        </el-button>
      </div>
    </template>

    <el-empty v-else-if="!loading" description="订单不存在">
      <el-button type="primary" @click="router.push('/front/user/orders')">返回订单列表</el-button>
    </el-empty>

    <el-dialog v-model="reviewDialog" title="评价商品" width="460px">
      <el-form label-width="60px">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.userRate" />
        </el-form-item>
        <el-form-item label="评价">
          <el-input v-model="reviewForm.userReview" type="textarea" :rows="4" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { formatMoney, orderStatusText, orderStatusType, payTypeText } from '@/utils/dict'

const route = useRoute()
const router = useRouter()

const order = ref(null)
const loading = ref(false)
const reviewDialog = ref(false)
const reviewForm = reactive({ userRate: 5, userReview: '' })

const discount = computed(() => {
  if (!order.value) return 0
  return (
    Number(order.value.totalAmount || 0) +
    Number(order.value.shipPrice || 0) -
    Number(order.value.payAmount || 0)
  )
})

const stepActive = computed(() => {
  const status = Number(order.value?.status)
  if (status === 0) return 1
  if (status === 1) return 2
  if (status === 2) return 3
  return 5
})

async function loadOrder() {
  loading.value = true
  try {
    const res = await request.get(`/orders/${route.params.id}`)
    if (String(res.code) === '200') order.value = res.data
  } finally {
    loading.value = false
  }
}

function cancelOrder() {
  ElMessageBox.confirm('确定要取消该订单吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.get(`/orders/cancel/${order.value.id}`)
      if (String(res.code) === '200') {
        ElMessage.success('操作成功')
        loadOrder()
      }
    })
    .catch(() => {})
}

function receipt() {
  ElMessageBox.confirm('请确认已收到商品。', '确认收货', { type: 'warning' })
    .then(async () => {
      const res = await request.get(`/orders/receipt/${order.value.id}`)
      if (String(res.code) === '200') {
        ElMessage.success('已确认收货')
        loadOrder()
      }
    })
    .catch(() => {})
}

function contactSeller() {
  router.push({ path: '/front/chat', query: { toUserId: order.value.sellerId } })
}

async function submitReview() {
  if (!reviewForm.userRate) {
    ElMessage.warning('请选择评分')
    return
  }
  const res = await request.post('/orders/saveJudge', {
    id: order.value.id,
    userRate: reviewForm.userRate,
    userReview: reviewForm.userReview,
  })
  if (String(res.code) === '200') {
    ElMessage.success('评价成功')
    reviewDialog.value = false
    loadOrder()
  }
}

onMounted(loadOrder)
</script>

<style scoped>
.detail-page {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.card {
  background: #fff;
  border-radius: 12px;
  padding: 18px 22px;
}
.head {
  display: flex;
  align-items: center;
  gap: 12px;
}
.head h2 {
  margin: 0;
  font-size: 18px;
  color: #111827;
}
.order-no {
  margin-left: auto;
  font-size: 12px;
  color: #9ca3af;
}
.steps {
  margin-top: 20px;
}
.card h3 {
  margin: 0 0 14px;
  font-size: 15px;
  color: #111827;
}
.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px 20px;
  font-size: 13px;
  color: #4b5563;
}
.info-grid p {
  margin: 0;
}
.info-grid p.full {
  grid-column: span 2;
}
.info-grid span {
  display: inline-block;
  width: 76px;
  color: #9ca3af;
}
.goods-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding-bottom: 16px;
  border-bottom: 1px dashed #eef0f3;
}
.goods-cell {
  display: flex;
  gap: 12px;
  align-items: center;
  flex: 1;
  text-decoration: none;
  color: inherit;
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
.price-cell {
  text-align: right;
  font-size: 13px;
  color: #6b7280;
}
.price-cell p {
  margin: 0 0 4px;
}
.price-cell b {
  color: #1f2937;
  margin-left: 4px;
}
.amount-list {
  margin-top: 14px;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 6px;
  font-size: 13px;
  color: #6b7280;
}
.amount-list p {
  margin: 0;
  display: flex;
  gap: 16px;
}
.amount-list b {
  color: #1f2937;
  min-width: 90px;
  text-align: right;
}
.amount-list b.discount {
  color: #ef4444;
}
.amount-list .payable b {
  color: #ef4444;
  font-size: 18px;
}
.review-box {
  font-size: 13px;
  color: #4b5563;
}
.review-box p {
  margin: 8px 0 0;
  line-height: 1.7;
}
.review-empty {
  display: flex;
  align-items: center;
  gap: 14px;
  font-size: 13px;
  color: #9ca3af;
}
.action-bar {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  background: #fff;
  border-radius: 12px;
  padding: 14px 22px;
}
</style>
