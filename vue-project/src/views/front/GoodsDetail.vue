<template>
  <div v-loading="loading" class="detail-page">
    <template v-if="goods">
      <div class="detail-main">
        <div class="gallery" :class="{ 'has-thumbs': galleryImages.length > 1 }">
          <!-- 左侧缩略图列表：高度跟随主图，超出遮盖，滚轮滚动 -->
          <div
            v-if="galleryImages.length > 1"
            ref="thumbListRef"
            class="thumb-list"
            @wheel.prevent="onThumbWheel"
          >
            <div
              v-for="(img, index) in galleryImages"
              :key="`${img}-${index}`"
              class="thumb-item"
              :class="{ active: img === activeImg }"
              @click="activeImg = img"
            >
              <AppImage :src="img" class="thumb-img" />
            </div>
          </div>

          <div class="main-img-wrap">
            <AppImage :src="activeImg || goods.img" class="main-img" />
          </div>
        </div>

        <div class="info">
          <h1 class="title">{{ goods.name }}</h1>

          <div class="price-box">
            <span class="price-label">售价</span>
            <span class="price">¥{{ formatMoney(goods.price) }}</span>
            <span v-if="goods.rePrice" class="re-price">原价 ¥{{ formatMoney(goods.rePrice) }}</span>
          </div>

          <div class="meta-grid">
            <div class="meta-item"><span>发货地</span><b>{{ goods.place || '全国' }}</b></div>
            <div class="meta-item"><span>运费</span><b>{{ shipmentText(goods.shipment) }}<template v-if="Number(goods.shipment) === 1"> ¥{{ formatMoney(goods.shipPrice) }}</template></b></div>
            <div class="meta-item"><span>库存</span><b>{{ goods.number ?? 0 }} 件</b></div>
            <div class="meta-item"><span>浏览量</span><b>{{ goods.pageView || 0 }}</b></div>
            <div class="meta-item"><span>上架时间</span><b>{{ goods.createTime || '-' }}</b></div>
            <div class="meta-item"><span>状态</span><b :class="Number(goods.status) === 0 ? 'ok' : 'off'">{{ goodsStatusText(goods.status) }}</b></div>
          </div>

          <div class="buy-row">
            <span class="buy-label">数量</span>
            <el-input-number v-model="number" :min="1" :max="Math.max(Number(goods.number) || 1, 1)" />
            <span class="stock-tip">库存 {{ goods.number ?? 0 }} 件</span>
          </div>

          <div class="action-row">
            <el-button
              type="warning"
              size="large"
              plain
              :disabled="Number(goods.status) !== 0"
              :loading="cartLoading"
              @click="addCart"
            >
              加入购物车
            </el-button>
            <el-button type="danger" size="large" :disabled="Number(goods.status) !== 0" @click="buyNow">
              立即购买
            </el-button>
            <el-button v-if="seller" text type="primary" @click="contactSeller">联系商家</el-button>
          </div>
        </div>
      </div>

      <div class="detail-body">
        <div class="goods-desc card">
          <h3>商品详情</h3>
          <div class="desc-content" v-html="goods.content || '<p>商家暂未填写图文详情</p>'"></div>
        </div>

        <aside class="seller-card card">
          <h3>店铺信息</h3>
          <div v-if="seller" class="seller-info">
            <AppAvatar :src="seller.avatarUrl" :size="48" />
            <div class="seller-text">
              <p class="seller-name">{{ seller.nickname }}</p>
              <p class="seller-meta">{{ seller.info || '暂无店铺简介' }}</p>
            </div>
          </div>
          <el-empty v-else description="商家信息不存在" :image-size="60" />
          <el-button class="seller-btn" @click="goSellerHome" :disabled="!seller">进入店铺</el-button>
        </aside>
      </div>

      <div class="card reviews">
        <h3>商品评价 <span class="review-count">({{ reviewTotal }})</span></h3>
        <div v-if="reviews.length" class="review-list">
          <div v-for="item in reviews" :key="item.id" class="review-item">
            <AppAvatar :src="item.userAvatarUrl" :size="36" />
            <div class="review-body">
              <div class="review-head">
                <span class="review-user">{{ item.userNickname || '匿名用户' }}</span>
                <el-rate :model-value="Number(item.userRate) || 0" disabled size="small" />
                <span class="review-time">{{ item.updateTime || item.createTime }}</span>
              </div>
              <p class="review-text">{{ item.userReview || '该用户没有填写评价内容' }}</p>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无评价" :image-size="70" />
      </div>
    </template>

    <el-empty v-else-if="!loading" description="商品不存在或已删除" />
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { formatMoney, goodsStatusText, shipmentText } from '@/utils/dict'
import { pickRows, pickTotal } from '@/utils/page'
import { refreshCartCount } from '@/utils/store'

const route = useRoute()
const router = useRouter()

const goods = ref(null)
const seller = ref(null)
const reviews = ref([])
const reviewTotal = ref(0)
const number = ref(1)
const loading = ref(false)
const cartLoading = ref(false)

const thumbListRef = ref(null)
const activeImg = ref('')

const goodsId = computed(() => Number(route.params.id))

// 兼容 imgList 为数组 / 逗号分隔字符串 / JSON 字符串
function normalizeImgList(imgList) {
  if (!imgList) return []
  if (Array.isArray(imgList)) return imgList.filter(Boolean)
  const str = String(imgList).trim()
  if (!str) return []
  if (str.startsWith('[')) {
    try {
      const arr = JSON.parse(str)
      if (Array.isArray(arr)) return arr.filter(Boolean)
    } catch (e) {
      // ignore
    }
  }
  return str.split(',').map((s) => s.trim()).filter(Boolean)
}

// 预览图列表：主图 + imgList，去重
const galleryImages = computed(() => {
  if (!goods.value) return []
  const list = [goods.value.img, ...normalizeImgList(goods.value.imgList)]
  return Array.from(new Set(list.filter(Boolean)))
})

// 缩略图列表滚轮滚动
function onThumbWheel(e) {
  const el = thumbListRef.value
  if (!el) return
  el.scrollTop += e.deltaY
}

async function loadGoods() {
  loading.value = true
  try {
    const res = await request.get(`/goods/${goodsId.value}`)
    if (String(res.code) !== '200' || !res.data) {
      goods.value = null
      activeImg.value = ''
      return
    }
    goods.value = res.data
    activeImg.value = res.data.img || normalizeImgList(res.data.imgList)[0] || ''
    number.value = 1
    if (res.data.sellerId) {
      loadSeller(res.data.sellerId)
    }
    // 浏览量 +1，失败不影响页面
    request.post(`/goods/addView/${goodsId.value}`).catch(() => {})
    loadReviews()
  } finally {
    loading.value = false
  }
}

async function loadSeller(id) {
  const res = await request.get(`/seller/${id}`)
  if (String(res.code) === '200') seller.value = res.data
}

async function loadReviews() {
  const res = await request.get('/orders/findPage', {
    params: { pageNum: 1, pageSize: 5, goodsId: goodsId.value },
  })
  if (String(res.code) === '200') {
    reviews.value = pickRows(res)
    reviewTotal.value = pickTotal(res)
  }
}

async function addCart() {
  if (number.value > Number(goods.value.number || 0)) {
    ElMessage.warning('购买数量超过库存')
    return
  }
  cartLoading.value = true
  try {
    const res = await request.post('/cart', {
      goodsId: goods.value.id,
      number: number.value,
    })
    if (String(res.code) === '200') {
      ElMessage.success('已加入购物车')
      refreshCartCount()
    }
  } finally {
    cartLoading.value = false
  }
}

function buyNow() {
  if (number.value > Number(goods.value.number || 0)) {
    ElMessage.warning('购买数量超过库存')
    return
  }
  router.push({
    path: '/front/order/confirm',
    query: { goodsId: goods.value.id, number: number.value },
  })
}

function contactSeller() {
  router.push({ path: '/front/chat', query: { toUserId: goods.value.sellerId } })
}

function goSellerHome() {
  router.push(`/front/seller/${goods.value.sellerId}`)
}

onMounted(loadGoods)
watch(goodsId, loadGoods)
</script>

<style scoped>
.detail-page {
  min-height: 200px;
}
.card {
  background: #fff;
  border-radius: 12px;
  padding: 18px 20px;
}
.detail-main {
  display: flex;
  gap: 24px;
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  align-items: stretch; /* 让右侧 info 与画廊等高 */
}

/* 画廊：默认宽 380（只有主图），有多图时 454 = 64 缩略图 + 10 间距 + 380 主图 */
.gallery {
  width: 380px;
  height: 380px;
  flex-shrink: 0;
  display: flex;
  gap: 10px;
  align-items: stretch;
}
.gallery.has-thumbs {
  width: 454px;
}

/* 左侧缩略图列表：高度跟随画廊，超出遮盖，隐藏滚动条 */
.thumb-list {
  width: 64px;
  height: 100%;
  flex-shrink: 0;
  overflow-y: auto;
  overflow-x: hidden;
  display: flex;
  flex-direction: column;
  gap: 8px;
  scrollbar-width: none;
}
.thumb-list::-webkit-scrollbar {
  display: none;
}

.thumb-item {
  width: 64px;
  height: 64px;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
  border: 2px solid transparent;
  box-sizing: border-box;
  background: #f2f3f5;
  cursor: pointer;
  transition: border-color 0.2s;
}
.thumb-item.active {
  border-color: #ef4444;
}

.thumb-img,
.thumb-img :deep(img) {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

/* 右侧主图容器 */
.main-img-wrap {
  flex: 1;
  min-width: 0;
  height: 100%;
  border-radius: 10px;
  overflow: hidden;
  background: #f2f3f5;
}

.main-img,
.main-img :deep(img) {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 10px;
  display: block;
}

/* 右侧信息区：纵向均匀分布，撑满与画廊相同的高度 */
.info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 14px; /* 最小间距兜底，剩余空间由 space-between 均分 */
}

.title {
  margin: 0;
  font-size: 22px;
  color: #111827;
  line-height: 1.35;
}
.subtitle {
  margin: 0;
  font-size: 13px;
  color: #6b7280;
  line-height: 1.6;
}
.price-box {
  display: flex;
  align-items: baseline;
  gap: 10px;
  background: linear-gradient(90deg, #fff1f2, #fff7ed);
  border-radius: 10px;
  padding: 14px 16px;
  margin: 0;
}
.price-label {
  font-size: 13px;
  color: #9ca3af;
}
.price {
  font-size: 28px;
  font-weight: 700;
  color: #ef4444;
}
.re-price {
  font-size: 13px;
  color: #9ca3af;
  text-decoration: line-through;
}
.meta-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px 16px;
  margin: 0;
}
.meta-item {
  font-size: 13px;
  color: #6b7280;
  display: flex;
  gap: 6px;
}
.meta-item b {
  color: #1f2937;
  font-weight: 500;
}
.meta-item b.ok {
  color: #059669;
}
.meta-item b.off {
  color: #dc2626;
}
.buy-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 0;
}
.buy-label {
  font-size: 13px;
  color: #6b7280;
}
.stock-tip {
  font-size: 12px;
  color: #9ca3af;
}
.action-row {
  display: flex;
  gap: 12px;
  align-items: center;
  margin: 0;
}
.detail-body {
  display: flex;
  gap: 16px;
  margin-top: 16px;
  align-items: flex-start;
}
.goods-desc {
  flex: 1;
  min-width: 0;
}
.goods-desc h3,
.seller-card h3,
.reviews h3 {
  margin: 0 0 14px;
  font-size: 16px;
  color: #111827;
}
.desc-content {
  font-size: 18px;
  color: #374151;
  line-height: 1.8;
}
.desc-content :deep(img) {
  max-width: 100%;
}
.seller-card {
  width: 260px;
  flex-shrink: 0;
}
.seller-info {
  display: flex;
  gap: 12px;
  align-items: center;
}
.seller-name {
  margin: 0 0 4px;
  font-size: 14px;
  font-weight: 600;
  color: #111827;
}
.seller-meta {
  margin: 0;
  font-size: 12px;
  color: #9ca3af;
  line-height: 1.5;
}
.seller-btn {
  width: 100%;
  margin-top: 14px;
}
.reviews {
  margin-top: 16px;
}
.review-count {
  font-size: 13px;
  color: #9ca3af;
  font-weight: 400;
}
.review-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.review-item {
  display: flex;
  gap: 12px;
  padding-bottom: 14px;
  border-bottom: 1px solid #f3f4f6;
}
.review-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}
.review-body {
  flex: 1;
}
.review-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}
.review-user {
  font-size: 13px;
  color: #374151;
  font-weight: 500;
}
.review-time {
  margin-left: auto;
  font-size: 12px;
  color: #9ca3af;
}
.review-text {
  margin: 0;
  font-size: 13px;
  color: #4b5563;
  line-height: 1.7;
}
@media (max-width: 900px) {
  .detail-main {
    flex-direction: column;
    align-items: stretch;
  }
  .gallery,
  .gallery.has-thumbs {
    width: 100%;
    height: 260px;
  }
  .thumb-list {
    width: 52px;
  }
  .thumb-item {
    width: 52px;
    height: 52px;
  }
  .main-img {
    height: 100%;
  }
  /* 小屏改为自然流式，不再强制撑满高度 */
  .info {
    justify-content: flex-start;
  }
  .detail-body {
    flex-direction: column;
  }
  .seller-card {
    width: 100%;
  }
  .meta-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>