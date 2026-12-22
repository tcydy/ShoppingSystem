<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { ArrowRight, Bell, Menu } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { formatMoney } from '@/utils/dict'
import AppImage from '@/components/AppImage.vue'

const banners = ref([])
const notices = ref([])
const types = ref([])
const hotTypes = ref([])
const hotGoods = ref([])
const loadingHot = ref(false)

const heroSideRef = ref(null)
const noticeCarouselRef = ref(null)
const carouselHeight = ref('360px')
let resizeObserver = null

// 公告详情弹窗
const noticeDialogVisible = ref(false)
const activeNotice = ref(null)

function updateCarouselHeight() {
  if (typeof window === 'undefined') return
  // 小屏堆叠布局时不再跟随右侧高度，使用固定高度
  if (window.innerWidth <= 1000) {
    carouselHeight.value = '300px'
    return
  }
  const el = heroSideRef.value
  if (!el) return
  const h = Math.max(Math.round(el.offsetHeight), 300)
  carouselHeight.value = `${h}px`
}

// 鼠标悬停在公告卡片上时，滚轮切换公告
function onNoticeWheel(e) {
  const carousel = noticeCarouselRef.value
  if (!carousel) return
  if (e.deltaY > 0) {
    carousel.next()
  } else {
    carousel.prev()
  }
}

// 点击公告打开弹窗
function openNotice(item) {
  activeNotice.value = item
  noticeDialogVisible.value = true
}

async function loadBanner() {
  const res = await request.get('/banner')
  if (String(res.code) === '200') {
    banners.value = res.data || []
  }
}

async function loadNotice() {
  const res = await request.get('/notice')
  if (String(res.code) === '200') notices.value = (res.data || []).slice(0, 5)
}

async function loadTypes() {
  const res = await request.get('/type')
  if (String(res.code) === '200') {
    types.value = (res.data || []).filter((item) => item.status !== false)
  }
}

async function loadHotTypes() {
  const res = await request.get('/type/hot')
  if (String(res.code) !== '200') return
  // 后端楼层里可能混入已下架商品，前端兜底过滤
  hotTypes.value = (res.data || [])
    .map((item) => ({
      ...item,
      goodsList: (item.goodsList || []).filter((g) => Number(g.status) === 0),
    }))
    .filter((item) => item.goodsList.length)
}

async function loadHotGoods() {
  loadingHot.value = true
  try {
    const res = await request.get('/goods/hot')
    if (String(res.code) === '200') {
      // listHot 未过滤上下架状态，这里必须只保留上架商品
      hotGoods.value = (res.data || []).filter((item) => Number(item.status) === 0)
    }
  } finally {
    loadingHot.value = false
  }
}

onMounted(async () => {
  loadBanner()
  loadNotice()
  loadTypes()
  loadHotTypes()
  loadHotGoods()

  await nextTick()
  updateCarouselHeight()

  if (heroSideRef.value && typeof ResizeObserver !== 'undefined') {
    resizeObserver = new ResizeObserver(() => {
      updateCarouselHeight()
    })
    resizeObserver.observe(heroSideRef.value)
  }
  window.addEventListener('resize', updateCarouselHeight)
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
  window.removeEventListener('resize', updateCarouselHeight)
})
</script>

<template>
  <div class="home-page">
    <!-- 轮播 + 公告 -->
    <section class="hero">
      <div class="hero-banner" :style="{ height: carouselHeight }">
        <el-carousel
          v-if="banners.length"
          class="banner-carousel"
          :height="carouselHeight"
          :interval="4000"
          arrow="hover"
        >
          <el-carousel-item v-for="item in banners" :key="item.id">
            <div class="banner-slide">
              <AppImage class="banner-img" :src="item.img" />
              <div class="banner-mask">
                <div class="banner-caption">{{ item.name }}</div>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
        <div v-else class="banner-placeholder">暂无轮播图</div>
      </div>

      <aside ref="heroSideRef" class="hero-side">
        <div class="side-card notice-card">
          <div class="side-title">
            <el-icon><Bell /></el-icon>
            <span>平台公告</span>
            <router-link to="/front/user/notices" class="more">更多</router-link>
          </div>

          <!-- 公告：垂直轮播，不显示指示器，悬停暂停，滚轮切换 -->
          <el-carousel
            v-if="notices.length"
            ref="noticeCarouselRef"
            class="notice-carousel"
            direction="vertical"
            height="92px"
            :interval="3000"
            :pause-on-hover="true"
            indicator-position="none"
            arrow="never"
            @wheel.prevent="onNoticeWheel"
          >
            <el-carousel-item v-for="item in notices" :key="item.id">
              <div class="notice-line" :title="item.info" @click="openNotice(item)">
                <span class="dot"></span>
                <span class="notice-name">{{ item.name }}</span>
                <span class="notice-content">{{ item.info }}</span>
              </div>
            </el-carousel-item>
          </el-carousel>
          <div v-else class="empty">暂无公告</div>
        </div>

        <div class="side-card quick-card">
          <div class="side-title">
            <el-icon><Menu /></el-icon>
            <span>商品分类</span>
          </div>
          <div class="type-grid">
            <router-link
              v-for="item in types"
              :key="item.id"
              class="type-item"
              :to="{ path: '/front/goods', query: { typeId: item.id } }"
            >
              <AppImage v-if="item.icon" :src="item.icon" class="type-icon" />
              <span>{{ item.name }}</span>
            </router-link>
            <span v-if="!types.length" class="empty">暂无分类</span>
          </div>
        </div>
      </aside>
    </section>

    <!-- 分类楼层 -->
    <section v-for="floor in hotTypes" :key="floor.id" class="floor">
      <div class="floor-head">
        <h3>{{ floor.name }}</h3>
        <span class="floor-info">{{ floor.info }}</span>
        <router-link class="more" :to="{ path: '/front/goods', query: { typeId: floor.id } }">
          查看全部 <el-icon><ArrowRight /></el-icon>
        </router-link>
      </div>
      <div class="goods-row">
        <router-link
          v-for="goods in floor.goodsList"
          :key="goods.id"
          :to="`/front/goods/${goods.id}`"
          class="goods-card"
        >
          <AppImage :src="goods.img" class="goods-img" />
          <div class="goods-body">
            <p class="goods-name">{{ goods.name }}</p>
            <p class="goods-meta">{{ goods.place || '全国发货' }}</p>
            <p class="goods-price">
              <span class="price">¥{{ formatMoney(goods.price) }}</span>
              <span v-if="goods.rePrice" class="re-price">¥{{ formatMoney(goods.rePrice) }}</span>
            </p>
          </div>
        </router-link>
        <el-empty v-if="!floor.goodsList || !floor.goodsList.length" description="该分类暂无商品" :image-size="70" />
      </div>
    </section>

    <!-- 热门推荐 -->
    <section class="floor">
      <div class="floor-head">
        <h3>热门推荐</h3>
        <span class="floor-info">按浏览量排序</span>
        <router-link class="more" to="/front/goods">查看全部 <el-icon><ArrowRight /></el-icon></router-link>
      </div>
      <div v-loading="loadingHot" class="goods-grid">
        <router-link
          v-for="goods in hotGoods"
          :key="goods.id"
          :to="`/front/goods/${goods.id}`"
          class="goods-card grid-card"
        >
          <AppImage :src="goods.img" class="goods-img" />
          <div class="goods-body">
            <p class="goods-name">{{ goods.name }}</p>
            <p class="goods-meta">浏览 {{ goods.pageView || 0 }} 次</p>
            <p class="goods-price">
              <span class="price">¥{{ formatMoney(goods.price) }}</span>
              <span v-if="goods.rePrice" class="re-price">¥{{ formatMoney(goods.rePrice) }}</span>
            </p>
          </div>
        </router-link>
      </div>
      <el-empty v-if="!loadingHot && !hotGoods.length" description="暂无热门商品" />
    </section>

    <!-- 公告详情弹窗 -->
    <el-dialog
      v-model="noticeDialogVisible"
      :title="activeNotice?.name || '公告详情'"
      width="520px"
    >
      <div
        style="
          white-space: pre-wrap;
          line-height: 1.8;
          color: #374151;
          font-size: 14px;
          word-break: break-word;
        "
      >
        {{ activeNotice?.info }}
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.hero {
  display: flex;
  gap: 16px;
  align-items: flex-start; /* 不互相拉伸，避免高度循环 */
}

.hero-banner {
  flex: 1;
  min-width: 0;
  min-height: 300px;
  border-radius: 12px;
  overflow: hidden;
  background: #e5e7eb;
}

.banner-slide {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.banner-img,
.banner-img :deep(img) {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  display: block;
}

.banner-mask {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 36px 24px 34px;
  background: linear-gradient(
    to top,
    rgba(0, 0, 0, 0.72) 0%,
    rgba(0, 0, 0, 0.38) 55%,
    transparent 100%
  );
  text-align: center;
  pointer-events: none;
}

.banner-caption {
  color: #fff;
  font-size: 15px;
  font-weight: 500;
  line-height: 1.4;
  letter-spacing: 0.5px;
  text-shadow: 0 1px 4px rgba(0, 0, 0, 0.5);
}

:deep(.el-carousel__item) {
  height: 100%;
}

:deep(.el-carousel__indicators) {
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(0, 0, 0, 0.32);
  backdrop-filter: blur(4px);
}

:deep(.el-carousel__indicator) {
  padding: 0;
}

:deep(.el-carousel__indicator .el-carousel__button) {
  width: 14px;
  height: 4px;
  border-radius: 999px;
  background-color: rgba(255, 255, 255, 0.55);
  opacity: 1;
  transition: all 0.25s ease;
}

:deep(.el-carousel__indicator.is-active .el-carousel__button) {
  width: 24px;
  background-color: #fff;
  opacity: 1;
}

.banner-placeholder {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  background: #fff;
}

.hero-side {
  width: 300px;
  min-height: 300px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  flex-shrink: 0;
}

.side-card {
  background: #fff;
  border-radius: 12px;
  padding: 14px 16px;
}

.notice-card {
  flex: 1;
  min-height: 0;
}

.side-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 600;
  color: #111827;
  margin-bottom: 10px;
}

.side-title .more {
  margin-left: auto;
  font-size: 12px;
  font-weight: 400;
  color: #9ca3af;
  text-decoration: none;
}

/* 公告轮播 */
.notice-carousel {
  width: 100%;
  height: 92px;
}

/* 每一行公告：标题 + 3行内容，上下排列左对齐 */
.notice-line {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  justify-content: flex-start;
  gap: 4px;
  height: 100%;
  padding: 4px 0 4px 14px;
  box-sizing: border-box;
  font-size: 13px;
  color: #4b5563;
  overflow: hidden;
  cursor: pointer;
  text-align: left;
}

.notice-line:hover .notice-name {
  color: #4f46e5;
}

/* 圆点绝对定位，不占用文字对齐空间 */
.dot {
  position: absolute;
  left: 0;
  top: 9px;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #a5b4fc;
  flex-shrink: 0;
}

.notice-line .notice-name {
  width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 500;
  color: #374151;
  line-height: 20px;
}

/* 内容最多显示3行，超出省略号 */
.notice-line .notice-content {
  width: 100%;
  font-size: 12px;
  line-height: 18px;
  color: #6b7280;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 隐藏公告轮播的指示器（双保险） */
.notice-carousel :deep(.el-carousel__indicators) {
  display: none;
}

/* 公告轮播内部 item 高度占满 */
.notice-carousel :deep(.el-carousel__item) {
  height: 100%;
}

.empty {
  color: #9ca3af;
  font-size: 13px;
}

.type-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

.type-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 8px 4px;
  border-radius: 8px;
  font-size: 12px;
  color: #4b5563;
  text-decoration: none;
  background: #f8fafc;
}

.type-item:hover {
  background: #eef2ff;
  color: #4f46e5;
}

.type-icon {
  width: 26px;
  height: 26px;
  object-fit: cover;
  border-radius: 6px;
}

.floor {
  background: #fff;
  border-radius: 12px;
  padding: 18px 20px 20px;
}

.floor-head {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin-bottom: 14px;
}

.floor-head h3 {
  margin: 0;
  font-size: 17px;
  color: #111827;
}

.floor-info {
  font-size: 12px;
  color: #9ca3af;
}

.floor-head .more {
  margin-left: auto;
  font-size: 13px;
  color: #6b7280;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  gap: 2px;
}

.goods-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
}

.goods-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 14px;
  min-height: 60px;
}

.goods-card {
  display: flex;
  flex-direction: column;
  border: 1px solid #f0f1f4;
  border-radius: 10px;
  overflow: hidden;
  text-decoration: none;
  color: inherit;
  transition: all 0.2s;
  background: #fff;
}

.goods-card:hover {
  border-color: #c7d2fe;
  box-shadow: 0 6px 18px rgba(79, 70, 229, 0.12);
  transform: translateY(-2px);
}

.goods-img {
  width: 100%;
  height: 150px;
  object-fit: cover;
  display: block;
  background: #f2f3f5;
}

.grid-card .goods-img {
  height: 130px;
}

.goods-body {
  padding: 10px 10px 12px;
}

.goods-name {
  margin: 0 0 6px;
  font-size: 13px;
  color: #1f2937;
  line-height: 1.4;
  height: 36px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.goods-meta {
  margin: 0 0 6px;
  font-size: 12px;
  color: #9ca3af;
}

.goods-price {
  margin: 0;
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.price {
  color: #ef4444;
  font-size: 15px;
  font-weight: 600;
}

.re-price {
  color: #9ca3af;
  font-size: 12px;
  text-decoration: line-through;
}

@media (max-width: 1000px) {
  .hero {
    flex-direction: column;
  }
  .hero-side {
    width: 100%;
    min-height: 0;
  }
  .goods-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  .goods-row {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>