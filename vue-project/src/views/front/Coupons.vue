<template>
  <div class="coupon-page">
    <div class="head">
      <h2>优惠券</h2>
      <el-button text type="primary" :loading="refreshing" @click="refreshStatus">刷新券状态</el-button>
    </div>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="领券中心" name="center">
        <div v-loading="loadingCenter" class="coupon-grid">
          <div v-for="item in templates" :key="item.id" class="coupon-card">
            <div class="coupon-value">
              <span class="value">{{ couponValueText(item.amount, item.type) }}</span>
              <span class="type">{{ couponTypeText(item.type) }}</span>
            </div>
            <div class="coupon-info">
              <p class="coupon-name">{{ item.name }}</p>
              <p class="coupon-rule">
                {{ Number(item.threshold) > 0 ? `满 ${formatMoney(item.threshold)} 元可用` : '无门槛使用' }}
              </p>
              <p class="coupon-stock">剩余 {{ item.remainCount }} 张</p>
            </div>
            <el-button
              class="claim-btn"
              type="danger"
              size="small"
              plain
              :disabled="claimedIds.includes(item.id) || Number(item.remainCount) <= 0"
              @click="claim(item)"
            >
              {{ claimedIds.includes(item.id) ? '已领取' : '领取' }}
            </el-button>
          </div>
          <el-empty v-if="!loadingCenter && !templates.length" description="暂无可领取的优惠券" />
        </div>
      </el-tab-pane>

      <el-tab-pane label="我的优惠券" name="mine">
        <div class="filter-row">
          <el-radio-group v-model="statusFilter" size="small" @change="loadMine">
            <el-radio-button value="all">全部</el-radio-button>
            <el-radio-button value="1">可使用</el-radio-button>
            <el-radio-button value="2">已使用</el-radio-button>
            <el-radio-button value="3">已过期</el-radio-button>
          </el-radio-group>
        </div>

        <div v-loading="loadingMine" class="coupon-grid">
          <div
            v-for="item in mine"
            :key="item.id"
            class="coupon-card"
            :class="{ disabled: Number(item.status) !== 1 }"
          >
            <div class="coupon-value">
              <span class="value">{{ couponValueText(item.couponAmount, item.couponType) }}</span>
              <span class="type">{{ couponTypeText(item.couponType) }}</span>
            </div>
            <div class="coupon-info">
              <p class="coupon-name">{{ item.couponName }}</p>
              <p class="coupon-rule">
                {{ Number(item.couponThreshold) > 0 ? `满 ${formatMoney(item.couponThreshold)} 元可用` : '无门槛使用' }}
              </p>
              <p class="coupon-stock">{{ item.startTime }} ~ {{ item.endTime }}</p>
            </div>
            <div class="mine-actions">
              <el-tag size="small" :type="userCouponStatusType(item.status)">
                {{ userCouponStatusText(item.status) }}
              </el-tag>
              <el-button
                v-if="Number(item.status) !== 1"
                text
                type="danger"
                size="small"
                @click="removeCoupon(item)"
              >
                删除
              </el-button>
            </div>
          </div>
          <el-empty v-if="!loadingMine && !mine.length" description="还没有优惠券">
            <el-button type="primary" @click="activeTab = 'center'">去领券</el-button>
          </el-empty>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { pickRows } from '@/utils/page'
import {
  couponTypeText,
  couponValueText,
  formatMoney,
  userCouponStatusText,
  userCouponStatusType,
} from '@/utils/dict'
import { getAccount } from '@/utils/request'

const activeTab = ref('center')
const statusFilter = ref('all')
const templates = ref([])
const mine = ref([])
const loadingCenter = ref(false)
const loadingMine = ref(false)
const refreshing = ref(false)
const account = getAccount()

const claimedIds = computed(() => mine.value.map((item) => item.couponId))

async function loadTemplates() {
  loadingCenter.value = true
  try {
    const res = await request.get('/coupon')
    if (String(res.code) === '200') templates.value = res.data || []
  } finally {
    loadingCenter.value = false
  }
}

function normalizeStatus(item) {
  const now = Date.now()
  if (item.endTime && new Date(item.endTime).getTime() < now && Number(item.status) === 1) return 3
  if (item.startTime && new Date(item.startTime).getTime() > now && Number(item.status) === 1) return 0
  return Number(item.status)
}

async function loadMine() {
  loadingMine.value = true
  try {
    const res = await request.get('/userCoupon/page', {
      params: { pageNum: 1, pageSize: 100, isUser: true },
    })
    if (String(res.code) === '200') {
      const all = pickRows(res).map((item) => ({ ...item, status: normalizeStatus(item) }))
      mine.value =
        statusFilter.value === 'all' ? all : all.filter((item) => Number(item.status) === Number(statusFilter.value))
    }
  } finally {
    loadingMine.value = false
  }
}

function formatTime(date) {
  const pad = (n) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(
    date.getMinutes(),
  )}:${pad(date.getSeconds())}`
}

async function claim(item) {
  if (!account) return
  // 券模板没有有效期字段，领取时按“领取即刻生效、30 天有效”写入
  const start = new Date()
  const end = new Date(start.getTime() + 30 * 24 * 60 * 60 * 1000)
  const res = await request.post('/userCoupon', {
    userId: account.id,
    couponId: item.id,
    status: 1,
    startTime: formatTime(start),
    endTime: formatTime(end),
  })
  if (String(res.code) === '200') {
    ElMessage.success('领取成功')
    await loadMine()
    await loadTemplates()
  }
}

async function removeCoupon(item) {
  const res = await request.delete(`/userCoupon/${item.id}`)
  if (String(res.code) === '200') {
    ElMessage.success('已删除')
    loadMine()
  }
}

async function refreshStatus() {
  refreshing.value = true
  try {
    const res = await request.post('/userCoupon/refresh')
    if (String(res.code) === '200') {
      ElMessage.success('券状态已刷新')
      await loadMine()
    }
  } finally {
    refreshing.value = false
  }
}

watch(activeTab, (val) => {
  if (val === 'mine') loadMine()
})

onMounted(() => {
  loadTemplates()
  loadMine()
})
</script>

<style scoped>
.coupon-page {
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
.head .el-button {
  margin-left: auto;
}
.coupon-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
  min-height: 100px;
}
.coupon-card {
  display: flex;
  align-items: center;
  gap: 16px;
  border: 1px solid #fde2e2;
  background: linear-gradient(120deg, #fff7f7, #fffdf7);
  border-radius: 10px;
  padding: 16px;
}
.coupon-card.disabled {
  filter: grayscale(0.85);
  opacity: 0.75;
}
.coupon-value {
  width: 116px;
  flex-shrink: 0;
  text-align: center;
  border-right: 1px dashed #f3c9c9;
  padding-right: 12px;
}
.coupon-value .value {
  display: block;
  font-size: 24px;
  font-weight: 700;
  color: #ef4444;
}
.coupon-value .type {
  font-size: 12px;
  color: #f59e0b;
}
.coupon-info {
  flex: 1;
  min-width: 0;
}
.coupon-name {
  margin: 0 0 6px;
  font-size: 14px;
  font-weight: 600;
  color: #111827;
}
.coupon-rule {
  margin: 0 0 4px;
  font-size: 12px;
  color: #6b7280;
}
.coupon-stock {
  margin: 0;
  font-size: 12px;
  color: #9ca3af;
}
.claim-btn {
  flex-shrink: 0;
}
.mine-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 6px;
}
.filter-row {
  margin-bottom: 14px;
}
@media (max-width: 800px) {
  .coupon-grid {
    grid-template-columns: 1fr;
  }
}
</style>
