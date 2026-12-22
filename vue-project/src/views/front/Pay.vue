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

            <div class="method-list">
              <!-- 支付宝 -->
              <div
                class="method-item"
                :class="{ active: payType === 1 }"
                @click="payType = 1"
              >
                <svg class="method-logo alipay-logo" viewBox="0 0 96 36" aria-hidden="true">
                  <rect x="0" y="2" width="32" height="32" rx="7" fill="#1677ff" />
                  <path
                    d="M9.5 11.2h13M16 7.5v6.5M10.8 15.8h10.4M20.6 15.8c-1.2 4.6-5 8.2-10.2 9.6M12.2 19.6c3.3 3.1 7.1 5.1 11.6 6.2"
                    fill="none"
                    stroke="#fff"
                    stroke-width="2.2"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                  />
                  <text x="38" y="18" font-size="15" font-weight="700" fill="#1f2937" font-family="PingFang SC, Microsoft YaHei, sans-serif">支付宝</text>
                  <text x="38.5" y="27.5" font-size="7" font-weight="700" letter-spacing="1.8" fill="#6b7280" font-family="Arial, sans-serif">ALIPAY</text>
                </svg>
              </div>

              <!-- 微信支付 -->
              <div
                class="method-item"
                :class="{ active: payType === 0 }"
                @click="payType = 0"
              >
                <svg class="method-logo wechat-logo" viewBox="0 0 120 36" aria-hidden="true">
                  <path
                    d="M18 3C10.8 3 5 8 5 14.2c0 3.4 1.8 6.4 4.7 8.5l-1.2 3.7 4.3-2.1c1.6.5 3.4.8 5.2.8 7.2 0 13-5 13-11.3S25.2 3 18 3z"
                    fill="#07c160"
                  />
                  <path
                    d="M12.6 14.8l3.6 3.6 7.3-7.3"
                    fill="none"
                    stroke="#fff"
                    stroke-width="2.6"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                  />
                  <text x="40" y="23" font-size="15" font-weight="500" fill="#6b7280" font-family="PingFang SC, Microsoft YaHei, sans-serif">微信支付</text>
                </svg>
              </div>

              <!-- 银行卡 -->
              <div
                class="method-item"
                :class="{ active: payType === 2 }"
                @click="payType = 2"
              >
                <svg class="method-logo bank-logo" viewBox="0 0 120 36" aria-hidden="true">
                  <rect x="4" y="6" width="28" height="22" rx="4" fill="#f59e0b" />
                  <rect x="4" y="11.5" width="28" height="4" fill="#1f2937" opacity="0.85" />
                  <rect x="8" y="20" width="9" height="2.5" rx="1" fill="#fff" opacity="0.95" />
                  <text x="40" y="23" font-size="15" font-weight="500" fill="#6b7280" font-family="PingFang SC, Microsoft YaHei, sans-serif">银行卡</text>
                </svg>
              </div>
            </div>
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
const payType = ref(1) // 默认支付宝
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
  margin: 0 0 12px;
  font-size: 14px;
  color: #374151;
}
.pay-methods {
  margin-bottom: 24px;
}

/* 纵向卡片式支付方式，匹配截图 */
.method-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.method-item {
  display: flex;
  align-items: center;
  min-height: 64px;
  padding: 10px 18px;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  background: #fff;
  cursor: pointer;
  transition: border-color 0.2s, box-shadow 0.2s;
  box-sizing: border-box;
}
.method-item:hover {
  border-color: #cbd5e1;
}
.method-item.active {
  border: 2px solid #111827;
  padding: 9px 17px; /* 补偿 2px 边框，避免选中时抖动 */
}
.method-logo {
  height: 36px;
  width: auto;
  display: block;
}
.alipay-logo {
  width: 96px;
}
.wechat-logo {
  width: 118px;
}
.bank-logo {
  width: 108px;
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