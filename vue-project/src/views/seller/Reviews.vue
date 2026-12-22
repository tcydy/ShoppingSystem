<template>
  <div class="reviews-page">
    <div class="summary">
      <div class="summary-item">
        <span class="value">{{ statsTotal }}</span>
        <span class="label">累计评价</span>
      </div>
      <div class="summary-item">
        <span class="value">{{ avgRate || '-' }}</span>
        <span class="label">平均评分</span>
      </div>
      <div class="summary-item">
        <span class="value">{{ goodRate }}%</span>
        <span class="label">好评率（≥4 星）</span>
      </div>
    </div>

    <div class="filter-row">
      <el-radio-group v-model="rateFilter" size="small" @change="onFilterChange">
        <el-radio-button value="all">全部</el-radio-button>
        <el-radio-button value="5">5 星</el-radio-button>
        <el-radio-button value="4">4 星</el-radio-button>
        <el-radio-button value="3">3 星</el-radio-button>
        <el-radio-button value="2">2 星</el-radio-button>
        <el-radio-button value="1">1 星</el-radio-button>
      </el-radio-group>
    </div>

    <div v-loading="loading" class="review-list">
      <div v-for="item in list" :key="item.id" class="review-card">
        <AppImage :src="item.goodsImg" class="goods-img" />
        <div class="review-body">
          <div class="review-head">
            <span class="goods-name">{{ item.goodsName }}</span>
            <el-rate :model-value="Number(item.userRate)" disabled size="small" />
            <span class="review-time">{{ item.updateTime || item.createTime }}</span>
          </div>
          <p class="review-text">{{ item.userReview || '买家没有填写评价内容' }}</p>
          <div class="review-footer">
            <AppAvatar :src="item.userAvatarUrl" :size="22" />
            <span class="buyer">{{ item.userNickname || '匿名买家' }}</span>
            <span class="order-no">订单号：{{ item.no }}</span>
            <el-button text type="primary" size="small" @click="router.push(`/seller/orders?orderId=${item.id}`)">
              查看订单
            </el-button>
          </div>
        </div>
      </div>
      <el-empty v-if="!loading && !list.length" description="暂无评价" />
    </div>

    <div class="pager">
      <el-pagination
        v-if="total > pageSize"
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="pageNum"
        @current-change="onPageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()

// 当前筛选 + 分页得到的评价列表（后端分页）
const list = ref([])
const total = ref(0)
const loading = ref(false)
const rateFilter = ref('all')
const pageNum = ref(1)
const pageSize = 5

// 用于顶部汇总的全量评价（一次拉取，不分筛选）
const allReviews = ref([])
const statsTotal = ref(0)

/** 取分页结果里的列表（兼容 records / list / data 几种 PageResult 字段名） */
function pickList(payload) {
  if (Array.isArray(payload)) return payload
  return payload?.records || payload?.list || payload?.data || []
}

/** 加载评价列表：flag=1 卖家，userRate 传 0 表示全部 */
async function loadReviews() {
  loading.value = true
  try {
    const userRate = rateFilter.value === 'all' ? 0 : Number(rateFilter.value)
    const res = await request.get('/orders/findPage', {
      params: {
        pageNum: pageNum.value,
        pageSize,
        flag: 1,
        userRate,
      },
    })
    if (String(res.code) === '200') {
      const payload = res.data || {}
      total.value = Number(payload.total ?? 0)
      list.value = pickList(payload)
    }
  } finally {
    loading.value = false
  }
}

/** 加载全量评价用于汇总统计（不传 status/no/goodsName/goodsId） */
async function loadStats() {
  try {
    const res = await request.get('/orders/findPage', {
      params: {
        pageNum: 1,
        pageSize: 1000,
        flag: 1,
        userRate: 0,
      },
    })
    if (String(res.code) === '200') {
      const payload = res.data || {}
      allReviews.value = pickList(payload)
      statsTotal.value = Number(payload.total ?? allReviews.value.length)
    }
  } catch (e) {
    // 统计失败不影响列表展示
    allReviews.value = []
    statsTotal.value = 0
  }
}

const avgRate = computed(() => {
  if (!allReviews.value.length) return ''
  const sum = allReviews.value.reduce((acc, item) => acc + Number(item.userRate || 0), 0)
  return (sum / allReviews.value.length).toFixed(1)
})

const goodRate = computed(() => {
  if (!allReviews.value.length) return 0
  const good = allReviews.value.filter((item) => Number(item.userRate) >= 4).length
  return Math.round((good / allReviews.value.length) * 100)
})

function onFilterChange() {
  pageNum.value = 1
  loadReviews()
}

function onPageChange(page) {
  pageNum.value = page
  loadReviews()
}

onMounted(() => {
  loadStats()
  loadReviews()
})
</script>

<style scoped>
.reviews-page {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.summary {
  display: flex;
  gap: 16px;
}
.summary-item {
  flex: 1;
  background: #fff;
  border-radius: 12px;
  padding: 18px 22px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.summary-item .value {
  font-size: 24px;
  font-weight: 700;
  color: #111827;
}
.summary-item .label {
  font-size: 12px;
  color: #9ca3af;
}
.filter-row {
  background: #fff;
  border-radius: 12px;
  padding: 12px 20px;
}
.review-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 100px;
}
.review-card {
  display: flex;
  gap: 14px;
  background: #fff;
  border-radius: 12px;
  padding: 16px 20px;
}
.goods-img {
  width: 62px;
  height: 62px;
  border-radius: 8px;
  object-fit: cover;
  background: #f2f3f5;
}
.review-body {
  flex: 1;
  min-width: 0;
}
.review-head {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}
.goods-name {
  font-size: 14px;
  color: #1f2937;
}
.review-time {
  margin-left: auto;
  font-size: 12px;
  color: #9ca3af;
}
.review-text {
  margin: 0 0 10px;
  font-size: 13px;
  color: #4b5563;
  line-height: 1.7;
}
.review-footer {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #9ca3af;
}
.buyer {
  color: #6b7280;
}
.order-no {
  margin-left: auto;
}
.pager {
  display: flex;
  justify-content: center;
}
</style>