<template>
  <div class="goods-page">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索商品名称" clearable style="width: 240px" />
      <el-button type="primary" @click="router.push('/seller/goods/edit')">发布商品</el-button>
      <div class="toolbar-right">
        <span class="count">共 {{ filteredList.length }} 件商品</span>
        <el-button
          type="danger"
          plain
          :disabled="!selection.length"
          @click="removeBatch"
        >
          批量删除
        </el-button>
      </div>
    </div>

    <el-table
      v-loading="loading"
      :data="filteredList"
      style="width: 100%"
      @selection-change="(rows) => (selection = rows)"
    >
      <el-table-column type="selection" width="46" />
      <el-table-column label="商品" min-width="280">
        <template #default="{ row }">
          <div class="goods-cell">
            <AppImage :src="row.img" class="goods-img" />
            <div>
              <p class="goods-name">{{ row.name }}</p>
              <p class="goods-meta">ID: {{ row.id }} · {{ typeName(row.typeId) }}</p>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="价格" width="120">
        <template #default="{ row }">¥{{ formatMoney(row.price) }}</template>
      </el-table-column>
      <el-table-column prop="number" label="库存" width="90" />
      <el-table-column prop="pageView" label="浏览" width="90" />
      <el-table-column label="运费" width="110">
        <template #default="{ row }">
          {{ Number(row.shipment) === 1 ? `¥${formatMoney(row.shipPrice)}/件` : '包邮' }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag size="small" :type="Number(row.status) === 0 ? 'success' : 'info'">
            {{ goodsStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="上架时间" width="160" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="edit(row)">编辑</el-button>
          <el-button text size="small" @click="toggleStatus(row)">
            {{ Number(row.status) === 0 ? '下架' : '上架' }}
          </el-button>
          <el-button text type="danger" size="small" @click="removeOne(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && !filteredList.length" description="还没有发布商品">
      <el-button type="primary" @click="router.push('/seller/goods/edit')">去发布</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request, { getAccount } from '@/utils/request'
import { formatMoney, goodsStatusText } from '@/utils/dict'

const router = useRouter()
const account = getAccount()

const list = ref([])
const types = ref([])
const keyword = ref('')
const loading = ref(false)
const selection = ref([])

const filteredList = computed(() =>
  list.value.filter((item) => !keyword.value || item.name.includes(keyword.value)),
)

function typeName(typeId) {
  return types.value.find((item) => item.id === typeId)?.name || '未分类'
}

async function loadTypes() {
  const res = await request.get('/type')
  if (String(res.code) === '200') types.value = res.data || []
}

async function loadList() {
  loading.value = true
  try {
    // 商家只能看自己的商品，必须用 /goods/user/{id}
    const res = await request.get(`/goods/user/${account.id}`)
    if (String(res.code) === '200') list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function edit(row) {
  router.push({ path: '/seller/goods/edit', query: { id: row.id } })
}

async function toggleStatus(row) {
  const nextStatus = Number(row.status) === 0 ? 1 : 0
  const action = nextStatus === 0 ? '上架' : '下架'
  const res = await request.post('/goods', { id: row.id, status: nextStatus })
  if (String(res.code) === '200' && res.data) {
    ElMessage.success(`商品已${action}`)
    loadList()
  }
}

function removeOne(row) {
  ElMessageBox.confirm(`确定删除商品「${row.name}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.delete(`/goods/${row.id}`)
      if (String(res.code) === '200') {
        ElMessage.success('已删除')
        loadList()
      }
    })
    .catch(() => {})
}

function removeBatch() {
  ElMessageBox.confirm(`确定删除选中的 ${selection.value.length} 件商品吗？`, '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.post('/goods/del/batch', selection.value.map((item) => item.id))
      if (String(res.code) === '200') {
        ElMessage.success('已删除')
        selection.value = []
        loadList()
      }
    })
    .catch(() => {})
}

onMounted(() => {
  loadTypes()
  loadList()
})
</script>

<style scoped>
.goods-page {
  background: #fff;
  border-radius: 12px;
  padding: 18px 22px;
}
.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}
.toolbar-right {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 14px;
}
.count {
  font-size: 12px;
  color: #9ca3af;
}
.goods-cell {
  display: flex;
  gap: 12px;
  align-items: center;
}
.goods-img {
  width: 52px;
  height: 52px;
  border-radius: 8px;
  object-fit: cover;
  background: #f2f3f5;
}
.goods-name {
  margin: 0 0 4px;
  font-size: 13px;
  color: #1f2937;
}
.goods-meta {
  margin: 0;
  font-size: 12px;
  color: #9ca3af;
}
</style>
