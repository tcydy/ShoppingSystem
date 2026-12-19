<template>
  <div class="cart-page">
    <div class="cart-head">
      <h2>我的购物车</h2>
      <div class="head-actions">
        <el-button text type="danger" :disabled="!list.length" @click="clearCart">清空购物车</el-button>
      </div>
    </div>

    <div v-loading="loading" class="cart-body">
      <el-table v-if="list.length" :data="list" style="width: 100%">
        <el-table-column width="52">
          <template #header>
            <el-checkbox :model-value="allChecked" :indeterminate="indeterminate" @change="toggleAll" />
          </template>
          <template #default="{ row }">
            <el-checkbox :model-value="Boolean(row.checked)" @change="toggleChecked(row)" />
          </template>
        </el-table-column>
        <el-table-column label="商品" min-width="320">
          <template #default="{ row }">
            <div class="goods-cell">
              <router-link :to="`/front/goods/${row.goodsId}`">
                <AppImage :src="row.goodsImg" class="goods-img" />
              </router-link>
              <div class="goods-info">
                <router-link :to="`/front/goods/${row.goodsId}`" class="goods-name">
                  {{ row.goodsName || '商品已下架' }}
                </router-link>
                <p class="seller-name">店铺：{{ row.userNickname || '未知商家' }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120">
          <template #default="{ row }">¥{{ formatMoney(row.goodsPrice) }}</template>
        </el-table-column>
        <el-table-column label="数量" width="170">
          <template #default="{ row }">
            <el-input-number
              :model-value="row.number"
              :min="1"
              size="small"
              @change="(val) => changeNumber(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120">
          <template #default="{ row }">
            <span class="subtotal">¥{{ formatMoney(Number(row.goodsPrice) * Number(row.number)) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90">
          <template #default="{ row }">
            <el-button text type="danger" @click="removeOne(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-else-if="!loading" description="购物车还是空的">
        <el-button type="primary" @click="router.push('/front/goods')">去逛逛</el-button>
      </el-empty>
    </div>

    <div v-if="list.length" class="cart-footer">
      <div class="footer-left">
        <el-checkbox :model-value="allChecked" :indeterminate="indeterminate" @change="toggleAll">全选</el-checkbox>
        <el-button text type="danger" :disabled="!selectedIds.length" @click="removeSelected">删除选中</el-button>
      </div>
      <div class="footer-right">
        <div class="summary">
          <span>已选 {{ selectedCount }} 件，合计（不含运费和优惠）</span>
          <span class="total">¥{{ formatMoney(summary) }}</span>
        </div>
        <el-button type="danger" size="large" :disabled="!selectedIds.length" @click="checkout">
          去结算
        </el-button>
      </div>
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
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { pickRows, pickTotal } from '@/utils/page'
import { formatMoney } from '@/utils/dict'
import { refreshCartCount } from '@/utils/store'

const router = useRouter()

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 10
const loading = ref(false)
const summary = ref(0)

const selectedIds = computed(() => list.value.filter((item) => item.checked).map((item) => item.id))
const selectedCount = computed(() =>
  list.value.filter((item) => item.checked).reduce((sum, item) => sum + Number(item.number || 0), 0),
)
const allChecked = computed(() => list.value.length > 0 && list.value.every((item) => item.checked))
const indeterminate = computed(() => selectedIds.value.length > 0 && !allChecked.value)

async function loadList() {
  loading.value = true
  try {
    // isUser 必须显式传 true，后端默认值拼写错误为 "ture"
    const res = await request.get('/cart/findPage', {
      params: { pageNum: pageNum.value, pageSize, isUser: true },
    })
    if (String(res.code) === '200') {
      list.value = pickRows(res)
      total.value = pickTotal(res)
      // 当前页没有数据则回退一页
      if (!list.value.length && pageNum.value > 1) {
        pageNum.value -= 1
        await loadList()
        return
      }
    }
    await loadSummary()
    refreshCartCount()
  } finally {
    loading.value = false
  }
}

async function loadSummary() {
  const res = await request.get('/cart/summary')
  if (String(res.code) === '200') summary.value = Number(res.data || 0)
}

async function toggleChecked(row) {
  const res = await request.put(`/cart/updateChecked/${row.id}`)
  if (String(res.code) === '200') {
    row.checked = Boolean(res.data)
    loadSummary()
  }
}

async function toggleAll(value) {
  const targets = list.value.filter((item) => Boolean(item.checked) !== value)
  for (const item of targets) {
    const res = await request.put(`/cart/updateChecked/${item.id}`)
    if (String(res.code) === '200') item.checked = Boolean(res.data)
  }
  loadSummary()
}

async function changeNumber(row, value) {
  if (!value) {
    row.number = 1
    return
  }
  const res = await request.put('/cart/updateNumber', null, {
    params: { id: row.id, flag: 0, number: value },
  })
  if (String(res.code) === '200') {
    row.number = value
    loadSummary()
  } else {
    loadList()
  }
}

async function removeOne(row) {
  const res = await request.delete(`/cart/${row.id}`)
  if (String(res.code) === '200') {
    ElMessage.success('已删除')
    loadList()
  }
}

function removeSelected() {
  ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 项商品吗？`, '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.post('/cart/del/batch', selectedIds.value)
      if (String(res.code) === '200') {
        ElMessage.success('已删除')
        loadList()
      }
    })
    .catch(() => {})
}

function clearCart() {
  ElMessageBox.confirm('确定清空购物车吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.delete('/cart/clear')
      if (String(res.code) === '200') {
        ElMessage.success('购物车已清空')
        pageNum.value = 1
        loadList()
      }
    })
    .catch(() => {})
}

function checkout() {
  if (!selectedIds.value.length) {
    ElMessage.warning('请先勾选要结算的商品')
    return
  }
  router.push({ path: '/front/order/confirm', query: { from: 'cart' } })
}

function changePage(page) {
  pageNum.value = page
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.cart-page {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
}
.cart-head {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}
.cart-head h2 {
  margin: 0;
  font-size: 18px;
  color: #111827;
}
.head-actions {
  margin-left: auto;
}
.goods-cell {
  display: flex;
  gap: 12px;
  align-items: center;
}
.goods-img {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  object-fit: cover;
  background: #f2f3f5;
}
.goods-info {
  min-width: 0;
}
.goods-name {
  display: block;
  font-size: 14px;
  color: #1f2937;
  text-decoration: none;
  margin-bottom: 4px;
}
.goods-name:hover {
  color: #4f46e5;
}
.seller-name {
  margin: 0;
  font-size: 12px;
  color: #9ca3af;
}
.subtotal {
  color: #ef4444;
  font-weight: 600;
}
.cart-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 16px;
  padding: 14px 16px;
  background: #fafbfc;
  border-radius: 10px;
}
.footer-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.footer-right {
  display: flex;
  align-items: center;
  gap: 18px;
}
.summary {
  font-size: 13px;
  color: #6b7280;
}
.total {
  color: #ef4444;
  font-size: 20px;
  font-weight: 700;
  margin-left: 8px;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 18px;
}
</style>
