<template>
  <div class="goods-page">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索商品名称" clearable style="width: 220px" @keyup.enter="search" />
      <el-button @click="search">查询</el-button>
      <div class="toolbar-right">
        <span class="count">共 {{ total }} 件商品</span>
        <el-button type="danger" plain :disabled="!selection.length" @click="removeBatch">批量删除</el-button>
      </div>
    </div>

    <el-table
      v-loading="loading"
      :data="list"
      style="width: 100%"
      @selection-change="(rows) => (selection = rows)"
    >
      <el-table-column type="selection" width="46" />
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="商品" min-width="260">
        <template #default="{ row }">
          <div class="goods-cell">
            <AppImage :src="row.img" class="goods-img" />
            <div>
              <p class="goods-name">{{ row.name }}</p>
              <p class="goods-meta">{{ typeName(row.typeId) }}</p>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="商家" width="120">
        <template #default="{ row }">{{ sellerName(row.sellerId) }}</template>
      </el-table-column>
      <el-table-column label="价格" width="110">
        <template #default="{ row }">¥{{ formatMoney(row.price) }}</template>
      </el-table-column>
      <el-table-column prop="number" label="库存" width="80" />
      <el-table-column prop="pageView" label="浏览" width="80" />
      <el-table-column label="状态" width="96">
        <template #default="{ row }">
          <el-tag size="small" :type="Number(row.status) === 0 ? 'success' : 'info'">
            {{ goodsStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="上架时间" width="160" />
      <el-table-column label="操作" width="190" fixed="right">
        <template #default="{ row }">
          <div class="action-btns">
            <el-button text type="primary" size="small" @click="router.push(`/front/goods/${row.id}`)">
              查看
            </el-button>
            <el-button text size="small" @click="toggleStatus(row)">
              {{ Number(row.status) === 0 ? '强制下架' : '恢复上架' }}
            </el-button>
            <el-button text type="danger" size="small" @click="removeOne(row)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && !list.length" description="暂无商品" :image-size="70" />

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
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { pickRows, pickTotal } from '@/utils/page'
import { formatMoney, goodsStatusText } from '@/utils/dict'

const router = useRouter()

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 10
const keyword = ref('')
const loading = ref(false)
const selection = ref([])
const sellers = ref([])
const types = ref([])

function sellerName(id) {
  return sellers.value.find((item) => item.id === id)?.nickname || `商家 #${id}`
}

function typeName(id) {
  return types.value.find((item) => item.id === id)?.name || '未分类'
}

async function loadMeta() {
  const [sellerRes, typeRes] = await Promise.all([
    request.get('/seller'),
    request.get('/type'),
  ])
  if (String(sellerRes.code) === '200') sellers.value = sellerRes.data || []
  if (String(typeRes.code) === '200') types.value = typeRes.data || []
}

async function loadList() {
  loading.value = true
  try {
    const res = await request.get('/goods/page', {
      params: { pageNum: pageNum.value, pageSize, keyword: keyword.value },
    })
    if (String(res.code) === '200') {
      list.value = pickRows(res)
      total.value = pickTotal(res)
    }
  } finally {
    loading.value = false
  }
}

function search() {
  pageNum.value = 1
  loadList()
}

function changePage(page) {
  pageNum.value = page
  loadList()
}

async function toggleStatus(row) {
  const nextStatus = Number(row.status) === 0 ? 1 : 0
  const res = await request.post('/goods', { id: row.id, status: nextStatus })
  if (String(res.code) === '200' && res.data) {
    ElMessage.success(nextStatus === 0 ? '已恢复上架' : '已强制下架')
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

onMounted(async () => {
  await loadMeta()
  await loadList()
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
  gap: 10px;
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
  width: 50px;
  height: 50px;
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
.action-btns {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  gap: 6px;
}
.action-btns .el-button + .el-button {
  margin-left: 0;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>