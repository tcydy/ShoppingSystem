<template>
  <div class="log-page">
    <div class="toolbar">
      <el-input v-model="orderNo" placeholder="按订单号搜索" clearable style="width: 220px" @keyup.enter="search" />
      <el-button @click="search">查询</el-button>
      <span class="tip">操作日志记录所有订单状态变更，可撤销最近一次操作</span>
    </div>

    <el-table v-loading="loading" :data="list" style="width: 100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="orderNo" label="订单号" min-width="170" />
      <el-table-column prop="actionName" label="操作" width="140" />
      <el-table-column label="状态变化" width="180">
        <template #default="{ row }">
          {{ orderStatusText(row.beforeStatus) }} → {{ orderStatusText(row.afterStatus) }}
        </template>
      </el-table-column>
      <el-table-column label="操作人" width="110">
        <template #default="{ row }">{{ roleText(row.operatorRole) }} #{{ row.operatorId }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag size="small" :type="row.undone ? 'info' : 'primary'">
            {{ row.undone ? '已撤销' : '有效' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="操作时间" width="165" />
      <el-table-column label="操作" width="110" fixed="right">
        <template #default="{ row }">
          <el-button v-if="!row.undone" text type="danger" size="small" @click="undo(row)">撤销</el-button>
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && !list.length" description="暂无操作日志" :image-size="70" />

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
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { pickRows, pickTotal } from '@/utils/page'
import { orderStatusText } from '@/utils/dict'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 10
const orderNo = ref('')
const loading = ref(false)

function roleText(role) {
  if (role === 'ROLE_SELLER') return '商家'
  if (role === 'ROLE_ADMIN') return '管理员'
  return '买家'
}

async function loadList() {
  loading.value = true
  try {
    const res = await request.get('/orderLog/page', {
      params: { pageNum: pageNum.value, pageSize, orderNo: orderNo.value },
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

function undo(row) {
  ElMessageBox.confirm(
    `确定撤销订单 ${row.orderNo} 的「${row.actionName}」操作吗？`,
    '撤销操作',
    { type: 'warning' },
  )
    .then(async () => {
      const res = await request.post(`/orderLog/undo/${row.id}`)
      if (String(res.code) === '200') {
        ElMessage.success('已撤销')
        loadList()
      }
    })
    .catch(() => {})
}

onMounted(loadList)
</script>

<style scoped>
.log-page {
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
.tip {
  font-size: 12px;
  color: #9ca3af;
  margin-left: auto;
}
.muted {
  color: #c0c4cc;
  font-size: 12px;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
