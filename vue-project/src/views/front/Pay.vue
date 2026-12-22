<template>
  <div v-loading="loading" class="pay-page">
    <template v-if="order">
      <div class="pay-card">
        <div class="pay-head">
          <el-icon class="pay-icon"><Wallet /></el-icon>
          <div>
            <h2>订单收银台</h2>
            <p class="order-no">订单号：{{ order.no }}</p>
          </div>
          <el-tag :type="orderStatusType(order.status)" class="status-tag">{{ orderStatusText(order.status) }}</el-tag>
        </div>

        <div class="amount-box">
          <span class="amount-label">应付金额</span>
          <span class="amount">¥{{ formatMoney(order.payAmount) }}</span>
        </div>

        <div class="goods-line">
          <AppImage :src="order.goodsImg" class="goods-img" />
          <div>
            <p class="goods-name">{{ order.goodsName }}</p>
            <p class="goods-meta">数量 × {{ order.number }} · 店铺 {{ order.sellerNickname || '-' }}</p>
          </div>
        </div>

        <template v-if="Number(order.status) === 0">
          <div class="pay-methods">
            <p class="section-title">选择支付方式</p>
            <el-radio-group v-model="payType" class="method-group">
              <el-radio-button :value="0">微信支付</el-radio-button>
              <el-radio-button :value="1">支付宝</el-radio-button>
              <el-radio-button :value="2">银行卡</el-radio-button>
            </el-radio-group>
          </div>

          <div class="pay-actions">
            <el-button type="danger" size="large" :loading="paying" @click="pay">确认支付</el-button>
            <el-button size="large" @click="cancelOrder">取消订单</el-button>
            <el-button text @click="router.push('/front/user/orders')">稍后支付</el-button>
          </div>
        </template>

        <div v-else class="paid-tip">
          该订单当前状态为「{{ orderStatusText(order.status) }}」，无需重复支付。
          <el-button text type="primary" @click="router.push('/front/user/orders')">查看我的订单</el-button>
        </div>
      </div>
    </template>

    <el-empty v-else-if="!loading" description="订单不存在">
      <el-button type="primary" @click="router.push('/front/user/orders')">返回订单列表</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Wallet } from '@element-plus/icons-vue'
import request, { requestGetWithBody } from '@/utils/request'
import { formatMoney, orderStatusText, orderStatusType } from '@/utils/dict'

const route = useRoute()
const router = useRouter()

const order = ref(null)
const payType = ref(1)
const loading = ref(false)
const paying = ref(false)

async function loadOrder() {
  loading.value = true
  try {
    const res = await request.get(`/orders/${route.params.id}`)
    if (String(res.code) === '200') order.value = res.data
  } finally {
    loading.value = false
  }
}

async function pay() {
  paying.value = true
  try {
    // 后端是 GET + JSON 请求体，浏览器发不了 GET body，交由开发代理转换
    const res = await requestGetWithBody('/orders/pay', { id: order.value.id, payType: payType.value })
    if (String(res.code) === '200') {
      ElMessage.success('支付成功，等待商家发货')
      router.replace('/front/user/orders?status=1')
    }
  } finally {
    paying.value = false
  }
}

function cancelOrder() {
  ElMessageBox.confirm('确定要取消该订单吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.get(`/orders/cancel/${order.value.id}`)
      if (String(res.code) === '200') {
        ElMessage.success('订单已取消')
        loadOrder()
      }
    })
    .catch(() => {})
}

onMounted(loadOrder)
</script>

<style scoped>
.pay-page {
  max-width: 760px;
  margin: 0 auto;
}
.pay-card {
  background: #fff;
  border-radius: 14px;
  padding: 24px 28px 28px;
}
.pay-head {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-bottom: 18px;
  border-bottom: 1px dashed #e5e7eb;
}
.pay-icon {
  font-size: 30px;
  color: #4f46e5;
}
.pay-head h2 {
  margin: 0 0 4px;
  font-size: 18px;
  color: #111827;
}
.order-no {
  margin: 0;
  font-size: 12px;
  color: #9ca3af;
}
.status-tag {
  margin-left: auto;
}
.amount-box {
  text-align: center;
  padding: 26px 0 18px;
}
.amount-label {
  display: block;
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 8px;
}
.amount {
  font-size: 34px;
  font-weight: 700;
  color: #ef4444;
}
.goods-line {
  display: flex;
  gap: 12px;
  align-items: center;
  background: #fafbfc;
  border-radius: 10px;
  padding: 12px 14px;
  margin-bottom: 22px;
}
.goods-img {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  object-fit: cover;
  background: #f2f3f5;
}
.goods-name {
  margin: 0 0 4px;
  font-size: 14px;
  color: #1f2937;
}
.goods-meta {
  margin: 0;
  font-size: 12px;
  color: #9ca3af;
}
.section-title {
  margin: 0 0 10px;
  font-size: 14px;
  color: #374151;
}
.pay-methods {
  margin-bottom: 24px;
}
.method-group :deep(.el-radio-button__inner) {
  padding: 10px 28px;
}
.pay-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}
.paid-tip {
  font-size: 13px;
  color: #6b7280;
}
</style>
