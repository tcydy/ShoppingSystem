<template>
  <div class="search-page">
    <aside class="type-panel">
      <h3>商品分类</h3>
      <ul>
        <li :class="{ active: !filters.typeId }" @click="selectType(null)">全部分类</li>
        <li
          v-for="item in types"
          :key="item.id"
          :class="{ active: Number(filters.typeId) === item.id }"
          @click="selectType(item.id)"
        >
          {{ item.name }}
        </li>
      </ul>
    </aside>

    <section class="list-panel">
      <div class="toolbar">
        <div class="sorts">
          <span
            v-for="item in sortOptions"
            :key="item.value"
            class="sort-item"
            :class="{ active: filters.sortBy === item.value }"
            @click="selectSort(item.value)"
          >
            {{ item.label }}
          </span>
        </div>
        <div class="result-count">共 {{ total }} 件商品</div>
      </div>

      <div v-loading="loading" class="goods-grid">
        <router-link
          v-for="item in goods"
          :key="item.id"
          :to="`/front/goods/${item.id}`"
          class="goods-card"
        >
          <AppImage :src="item.img" class="goods-img" />
          <div class="goods-body">
            <p class="goods-name">{{ item.name }}</p>
            <p class="goods-meta">
              <span>{{ item.place || '全国发货' }}</span>
              <span>浏览 {{ item.pageView || 0 }}</span>
            </p>
            <p class="goods-price">
              <span class="price">¥{{ formatMoney(item.price) }}</span>
              <span v-if="item.rePrice" class="re-price">¥{{ formatMoney(item.rePrice) }}</span>
            </p>
          </div>
        </router-link>
      </div>

      <el-empty v-if="!loading && !goods.length" description="没有找到相关商品" />

      <div v-if="total > pageSize" class="pager">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="pageNum"
          @current-change="changePage"
        />
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '@/utils/request'
import { pickRows, pickTotal } from '@/utils/page'
import { formatMoney } from '@/utils/dict'

const route = useRoute()
const router = useRouter()

const sortOptions = [
  { label: '综合', value: 'all' },
  { label: '最新', value: 'date' },
  { label: '价格从低到高', value: 'price' },
]

const types = ref([])
const goods = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 12
const loading = ref(false)

const filters = reactive({
  keyword: '',
  typeId: null,
  sortBy: 'all',
})

async function loadTypes() {
  const res = await request.get('/type')
  if (String(res.code) === '200') {
    types.value = (res.data || []).filter((item) => item.status !== false)
  }
}

async function loadGoods() {
  loading.value = true
  try {
    // 后端 typeId / sortBy 都是必填参数，未选分类时必须传 0
    const params = {
      pageNum: pageNum.value,
      pageSize,
      keyword: filters.keyword || '',
      typeId: filters.typeId || 0,
      sortBy: filters.sortBy || 'all',
    }

    const res = await request.get('/goods/front/page', { params })
    if (String(res.code) === '200') {
      goods.value = pickRows(res)
      total.value = pickTotal(res)
    }
  } finally {
    loading.value = false
  }
}

function buildQuery() {
  const query = {}
  if (filters.keyword) query.keyword = filters.keyword
  if (filters.typeId) query.typeId = filters.typeId
  if (filters.sortBy && filters.sortBy !== 'all') query.sortBy = filters.sortBy
  if (pageNum.value > 1) query.pageNum = pageNum.value
  return query
}

function apply(resetPage = true) {
  if (resetPage) pageNum.value = 1
  router.push({ path: '/front/goods', query: buildQuery() })
}

function selectType(id) {
  filters.typeId = id
  apply()
}

function selectSort(value) {
  filters.sortBy = value
  apply()
}

function changePage(page) {
  pageNum.value = page
  router.push({ path: '/front/goods', query: buildQuery() })
}

function readQuery() {
  filters.keyword = route.query.keyword ? String(route.query.keyword) : ''
  filters.typeId = route.query.typeId ? Number(route.query.typeId) : null
  filters.sortBy = route.query.sortBy ? String(route.query.sortBy) : 'all'
  pageNum.value = route.query.pageNum ? Number(route.query.pageNum) : 1
}

watch(
  () => route.query,
  () => {
    readQuery()
    loadGoods()
  },
  { immediate: true },
)

loadTypes()
</script>

<style scoped>
.search-page {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}
.type-panel {
  width: 180px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 12px;
  padding: 16px 12px;
}
.type-panel h3 {
  margin: 0 0 10px;
  font-size: 15px;
  color: #111827;
  padding-left: 6px;
}
.type-panel ul {
  list-style: none;
  margin: 0;
  padding: 0;
}
.type-panel li {
  padding: 9px 10px;
  border-radius: 8px;
  font-size: 13px;
  color: #4b5563;
  cursor: pointer;
  margin-bottom: 2px;
}
.type-panel li:hover {
  background: #f5f7fa;
}
.type-panel li.active {
  background: #eef2ff;
  color: #4f46e5;
  font-weight: 600;
}
.list-panel {
  flex: 1;
  min-width: 0;
}
.toolbar {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
  background: #fff;
  border-radius: 12px;
  padding: 12px 16px;
  margin-bottom: 14px;
}
.sorts {
  display: flex;
  gap: 6px;
}
.sort-item {
  font-size: 13px;
  color: #4b5563;
  padding: 5px 12px;
  border-radius: 999px;
  cursor: pointer;
  background: #f5f7fa;
}
.sort-item.active {
  background: #4f46e5;
  color: #fff;
}
.price-filter {
  display: flex;
  align-items: center;
  gap: 6px;
}
.price-input {
  width: 92px;
}
.sep {
  color: #9ca3af;
}
.result-count {
  margin-left: auto;
  font-size: 12px;
  color: #9ca3af;
}
.goods-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  min-height: 80px;
}
.goods-card {
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 10px;
  overflow: hidden;
  text-decoration: none;
  color: inherit;
  border: 1px solid #f0f1f4;
  transition: all 0.2s;
}
.goods-card:hover {
  border-color: #c7d2fe;
  box-shadow: 0 6px 18px rgba(79, 70, 229, 0.12);
  transform: translateY(-2px);
}
.goods-img {
  width: 100%;
  height: 170px;
  object-fit: cover;
  background: #f2f3f5;
  display: block;
}
.goods-body {
  padding: 10px 12px 14px;
}
.goods-name {
  margin: 0 0 8px;
  font-size: 13px;
  line-height: 1.4;
  height: 36px;
  color: #1f2937;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.goods-meta {
  display: flex;
  justify-content: space-between;
  margin: 0 0 8px;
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
  font-size: 16px;
  font-weight: 600;
}
.re-price {
  color: #9ca3af;
  font-size: 12px;
  text-decoration: line-through;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
@media (max-width: 1000px) {
  .goods-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .type-panel {
    display: none;
  }
}
</style>
