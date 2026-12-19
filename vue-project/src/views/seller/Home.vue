<template>
  <div class="workbench">
    <div class="welcome">
      <div>
        <h2>你好，{{ account?.nickname || account?.username }}</h2>
        <p>这里是商家工作台，待发货订单请及时处理。</p>
      </div>
      <el-button type="primary" @click="router.push('/seller/goods/edit')">发布商品</el-button>
    </div>

    <div v-loading="loading" class="stat-grid">
      <div class="stat-card">
        <span class="stat-label">在售商品</span>
        <span class="stat-value">{{ stats.onSale }}</span>
        <span class="stat-sub">全部商品 {{ stats.goodsTotal }} 件</span>
      </div>
      <div class="stat-card warning">
        <span class="stat-label">待付款</span>
        <span class="stat-value">{{ stats.unpaid }}</span>
        <span class="stat-sub">提醒买家付款</span>
      </div>
      <div class="stat-card primary">
        <span class="stat-label">待发货</span>
        <span class="stat-value">{{ stats.toShip }}</span>
        <span class="stat-sub">尽快填写快递单号</span>
      </div>
      <div class="stat-card success">
        <span class="stat-label">已完成订单</span>
        <span class="stat-value">{{ stats.finished }}</span>
        <span class="stat-sub">累计销售额 ¥{{ formatMoney(stats.amount) }}</span>
      </div>
    </div>

    <div class="panel">
      <div class="panel-head">
        <h3>最近订单</h3>
        <el-button text type="primary" @click="router.push('/seller/orders')">查看全部</el-button>
      </div>
      <el-table :data="recentOrders" style="width: 100%">
        <el-table-column prop="no" label="订单号" min-width="180" />
        <el-table-column prop="goodsName" label="商品" min-width="180" show-overflow-tooltip />
        <el-table-column prop="userNickname" label="买家" width="120" />
        <el-table-column label="实付" width="110">
          <template #default="{ row }">¥{{ formatMoney(row.payAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="orderStatusType(row.status)">{{ orderStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="160" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button
              v-if="Number(row.status) === 1"
              text
              type="primary"
              size="small"
              @click="router.push({ path: '/seller/orders', query: { orderId: row.id } })"
            >
              去发货
            </el-button>
            <el-button v-else text size="small" @click="router.push({ path: '/seller/orders', query: { orderId: row.id } })">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !recentOrders.length" description="还没有订单" :image-size="70" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { pickRows, pickTotal } from '@/utils/page'
import { formatMoney, orderStatusText, orderStatusType } from '@/utils/dict'
import { getAccount } from '@/utils/request'

const router = useRouter()
const account = getAccount()
const loading = ref(false)
const recentOrders = ref([])
const stats = reactive({ onSale: 0, goodsTotal: 0, unpaid: 0, toShip: 0, finished: 0, amount: 0 })

async function countOrders(status) {
  const res = await request.get('/orders/findPage', {
    params: { pageNum: 1, pageSize: 1, flag: 1, status },
  })
  return pickTotal(res)
}

async function loadStats() {
  loading.value = true
  try {
    const goodsRes = await request.get(`/goods/user/${account.id}`)
    const goods = goodsRes.data || []
    stats.goodsTotal = goods.length
    stats.onSale = goods.filter((item) => Number(item.status) === 0).length

    stats.unpaid = await countOrders(0)
    stats.toShip = await countOrders(1)
    stats.finished = await countOrders(3)

    const finishedRes = await request.get('/orders/findPage', {
      params: { pageNum: 1, pageSize: 500, flag: 1, status: 3 },
    })
    stats.amount = pickRows(finishedRes).reduce((sum, item) => sum + Number(item.payAmount || 0), 0)

    const recentRes = await request.get('/orders/findPage', {
      params: { pageNum: 1, pageSize: 5, flag: 1 },
    })
    recentOrders.value = pickRows(recentRes)
  } finally {
    loading.value = false
  }
}

onMounted(loadStats)
</script>

<style scoped>
.workbench {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.welcome {
  display: flex;
  align-items: center;
  background: linear-gradient(120deg, #eef2ff, #fff);
  border-radius: 12px;
  padding: 22px 26px;
}
.welcome h2 {
  margin: 0 0 6px;
  font-size: 18px;
  color: #111827;
}
.welcome p {
  margin: 0;
  font-size: 13px;
  color: #6b7280;
}
.welcome .el-button {
  margin-left: auto;
}
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  min-height: 90px;
}
.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 18px 20px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  border-left: 4px solid #94a3b8;
}
.stat-card.warning {
  border-left-color: #f59e0b;
}
.stat-card.primary {
  border-left-color: #4f46e5;
}
.stat-card.success {
  border-left-color: #10b981;
}
.stat-label {
  font-size: 13px;
  color: #6b7280;
}
.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: #111827;
}
.stat-sub {
  font-size: 12px;
  color: #9ca3af;
}
.panel {
  background: #fff;
  border-radius: 12px;
  padding: 18px 22px 22px;
}
.panel-head {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}
.panel-head h3 {
  margin: 0;
  font-size: 15px;
  color: #111827;
}
.panel-head .el-button {
  margin-left: auto;
}
@media (max-width: 1000px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
