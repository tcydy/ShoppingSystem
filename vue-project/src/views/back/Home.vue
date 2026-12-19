<template>
  <div class="dashboard">
    <div class="stat-grid">
      <div v-for="item in statCards" :key="item.label" class="stat-card" :class="item.color">
        <span class="label">{{ item.label }}</span>
        <span class="value">{{ item.value }}</span>
        <span class="sub">{{ item.sub }}</span>
      </div>
    </div>

    <div class="charts">
      <div class="chart-card">
        <h3>各分类在售商品数</h3>
        <div ref="pieRef" class="chart"></div>
      </div>
      <div class="chart-card">
        <h3>订单状态分布</h3>
        <div ref="barRef" class="chart"></div>
      </div>
    </div>

    <div class="chart-card">
      <h3>最近订单</h3>
      <el-table :data="recentOrders" style="width: 100%">
        <el-table-column prop="no" label="订单号" min-width="170" />
        <el-table-column prop="goodsName" label="商品" min-width="180" show-overflow-tooltip />
        <el-table-column prop="userNickname" label="买家" width="110" />
        <el-table-column prop="sellerNickname" label="商家" width="110" />
        <el-table-column label="实付" width="110">
          <template #default="{ row }">¥{{ formatMoney(row.payAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="orderStatusType(row.status)">{{ orderStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="160" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'
import { pickRows, pickTotal } from '@/utils/page'
import { formatMoney, ORDER_STATUS, orderStatusText, orderStatusType } from '@/utils/dict'

const userTotal = ref(0)
const sellerTotal = ref(0)
const goodsTotal = ref(0)
const orderTotal = ref(0)
const amount = ref(0)
const statusCounts = ref({})
const recentOrders = ref([])
const pieRef = ref(null)
const barRef = ref(null)

let pieChart = null
let barChart = null

const statCards = computed(() => [
  { label: '注册用户', value: userTotal.value, sub: '买家账号总数' },
  { label: '入驻商家', value: sellerTotal.value, sub: '商家账号总数', color: 'primary' },
  { label: '商品总数', value: goodsTotal.value, sub: '含已下架商品', color: 'warning' },
  { label: '订单总数', value: orderTotal.value, sub: `已完成成交额 ¥${formatMoney(amount.value)}`, color: 'success' },
])

async function loadTotals() {
  const [userRes, sellerRes, goodsRes, orderRes] = await Promise.all([
    request.get('/user/page', { params: { pageNum: 1, pageSize: 1, keyword: '' } }),
    request.get('/seller/page', { params: { pageNum: 1, pageSize: 1, keyword: '' } }),
    request.get('/goods/page', { params: { pageNum: 1, pageSize: 1, keyword: '' } }),
    request.get('/orders/findPage', { params: { pageNum: 1, pageSize: 1 } }),
  ])
  userTotal.value = pickTotal(userRes)
  sellerTotal.value = pickTotal(sellerRes)
  goodsTotal.value = pickTotal(goodsRes)
  orderTotal.value = pickTotal(orderRes)
}

async function loadStatusCounts() {
  const entries = Object.keys(ORDER_STATUS)
  const results = await Promise.all(
    entries.map(async (status) => {
      const res = await request.get('/orders/findPage', {
        params: { pageNum: 1, pageSize: 1, status: Number(status) },
      })
      return [status, pickTotal(res)]
    }),
  )
  statusCounts.value = Object.fromEntries(results)
}

async function loadAmount() {
  const res = await request.get('/orders/findPage', {
    params: { pageNum: 1, pageSize: 500, status: 3 },
  })
  amount.value = pickRows(res).reduce((sum, item) => sum + Number(item.payAmount || 0), 0)
}

async function loadRecent() {
  const res = await request.get('/orders/findPage', { params: { pageNum: 1, pageSize: 8 } })
  recentOrders.value = pickRows(res)
}

async function renderPie() {
  const res = await request.get('/echarts/count')
  const data = String(res.code) === '200' ? res.data || [] : []
  if (!pieRef.value) return
  pieChart = echarts.init(pieRef.value)
  pieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, type: 'scroll' },
    series: [
      {
        type: 'pie',
        radius: ['42%', '68%'],
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        data,
      },
    ],
  })
}

function renderBar() {
  if (!barRef.value) return
  const labels = Object.keys(ORDER_STATUS).map((status) => ORDER_STATUS[status].text)
  const values = Object.keys(ORDER_STATUS).map((status) => statusCounts.value[status] || 0)
  barChart = echarts.init(barRef.value)
  barChart.setOption({
    grid: { left: 40, right: 20, top: 24, bottom: 40 },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: labels, axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        type: 'bar',
        data: values,
        barWidth: 26,
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#6366f1' },
            { offset: 1, color: '#a5b4fc' },
          ]),
        },
      },
    ],
  })
}

function resize() {
  pieChart?.resize()
  barChart?.resize()
}

onMounted(async () => {
  await Promise.all([loadTotals(), loadStatusCounts(), loadAmount(), loadRecent()])
  await renderPie()
  renderBar()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  pieChart?.dispose()
  barChart?.dispose()
})
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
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
.stat-card.primary {
  border-left-color: #4f46e5;
}
.stat-card.warning {
  border-left-color: #f59e0b;
}
.stat-card.success {
  border-left-color: #10b981;
}
.stat-card .label {
  font-size: 13px;
  color: #6b7280;
}
.stat-card .value {
  font-size: 26px;
  font-weight: 700;
  color: #111827;
}
.stat-card .sub {
  font-size: 12px;
  color: #9ca3af;
}
.charts {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}
.chart-card {
  background: #fff;
  border-radius: 12px;
  padding: 18px 20px;
}
.chart-card h3 {
  margin: 0 0 12px;
  font-size: 15px;
  color: #111827;
}
.chart {
  height: 280px;
}
@media (max-width: 1100px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .charts {
    grid-template-columns: 1fr;
  }
}
</style>
