<template>
  <div v-loading="loading" class="seller-page">
    <div class="seller-header">
      <AppAvatar :src="seller?.avatarUrl" :size="72" />
      <div class="seller-main">
        <h2>{{ seller?.nickname || '商家主页' }}</h2>
        <p class="seller-meta">
          <span>在售商品 {{ onSaleGoods.length }} 件</span>
          <span>累计评价 {{ reviews.length }} 条</span>
          <span v-if="avgRate">平均评分 {{ avgRate }} 分</span>
        </p>
      </div>
      <el-button type="primary" plain @click="contactSeller">联系商家</el-button>
    </div>

    <div class="goods-section">
      <div class="section-head">
        <h3>在售商品</h3>
        <el-radio-group v-model="sortBy" size="small">
          <el-radio-button value="all">综合</el-radio-button>
          <el-radio-button value="price">价格</el-radio-button>
          <el-radio-button value="hot">浏览量</el-radio-button>
        </el-radio-group>
      </div>

      <div class="goods-grid">
        <router-link
          v-for="item in sortedGoods"
          :key="item.id"
          :to="`/front/goods/${item.id}`"
          class="goods-card"
        >
          <AppImage :src="item.img" class="goods-img" />
          <div class="goods-body">
            <p class="goods-name">{{ item.name }}</p>
            <p class="goods-price">¥{{ formatMoney(item.price) }}</p>
          </div>
        </router-link>
      </div>
      <el-empty v-if="!loading && !sortedGoods.length" description="该店铺暂无在售商品" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '@/utils/request'
import { formatMoney } from '@/utils/dict'

const route = useRoute()
const router = useRouter()

const seller = ref(null)
const goodsList = ref([])
const reviews = ref([])
const loading = ref(false)
const sortBy = ref('all')

const sellerId = computed(() => Number(route.params.id))

const onSaleGoods = computed(() => goodsList.value.filter((item) => Number(item.status) === 0))

const sortedGoods = computed(() => {
  const list = [...onSaleGoods.value]
  if (sortBy.value === 'price') return list.sort((a, b) => Number(a.price) - Number(b.price))
  if (sortBy.value === 'hot') return list.sort((a, b) => Number(b.pageView || 0) - Number(a.pageView || 0))
  return list
})

const avgRate = computed(() => {
  const rated = reviews.value.filter((item) => item.userRate)
  if (!rated.length) return ''
  const sum = rated.reduce((acc, item) => acc + Number(item.userRate), 0)
  return (sum / rated.length).toFixed(1)
})

async function loadData() {
  loading.value = true
  try {
    const [sellerRes, goodsRes, reviewRes] = await Promise.all([
      request.get(`/seller/${sellerId.value}`),
      request.get(`/goods/user/${sellerId.value}`),
      request.get(`/orders/seller/${sellerId.value}`),
    ])
    if (String(sellerRes.code) === '200') seller.value = sellerRes.data
    if (String(goodsRes.code) === '200') goodsList.value = goodsRes.data || []
    if (String(reviewRes.code) === '200') reviews.value = reviewRes.data || []
  } finally {
    loading.value = false
  }
}

function contactSeller() {
  router.push({ path: '/front/chat', query: { toUserId: sellerId.value } })
}

onMounted(loadData)
watch(sellerId, loadData)
</script>

<style scoped>
.seller-page {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.seller-header {
  display: flex;
  align-items: center;
  gap: 20px;
  background: linear-gradient(120deg, #eef2ff, #fff);
  border-radius: 12px;
  padding: 24px 28px;
}
.seller-main {
  flex: 1;
}
.seller-main h2 {
  margin: 0 0 8px;
  font-size: 20px;
  color: #111827;
}
.seller-meta {
  margin: 0;
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #6b7280;
}
.goods-section {
  background: #fff;
  border-radius: 12px;
  padding: 18px 22px 22px;
}
.section-head {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}
.section-head h3 {
  margin: 0;
  font-size: 16px;
  color: #111827;
}
.section-head .el-radio-group {
  margin-left: auto;
}
.goods-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 14px;
}
.goods-card {
  border: 1px solid #f0f1f4;
  border-radius: 10px;
  overflow: hidden;
  text-decoration: none;
  color: inherit;
  transition: all 0.2s;
}
.goods-card:hover {
  border-color: #c7d2fe;
  box-shadow: 0 6px 18px rgba(79, 70, 229, 0.12);
}
.goods-img {
  width: 100%;
  height: 150px;
  object-fit: cover;
  background: #f2f3f5;
  display: block;
}
.goods-body {
  padding: 10px 12px 14px;
}
.goods-name {
  margin: 0 0 6px;
  font-size: 13px;
  color: #1f2937;
  height: 36px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.goods-price {
  margin: 0;
  color: #ef4444;
  font-size: 15px;
  font-weight: 600;
}
@media (max-width: 1000px) {
  .goods-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
