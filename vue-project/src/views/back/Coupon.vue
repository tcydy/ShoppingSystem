<template>
  <div class="coupon-page">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索优惠券名称" clearable style="width: 220px" @keyup.enter="search" />
      <el-button @click="search">查询</el-button>
      <div class="toolbar-right">
        <el-button type="primary" @click="openDialog()">新增优惠券</el-button>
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
      <el-table-column prop="name" label="券名称" min-width="170" />
      <el-table-column label="类型" width="120">
        <template #default="{ row }">
          <el-tag size="small">{{ couponTypeText(row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="面额/折扣" width="120">
        <template #default="{ row }">{{ couponValueText(row.amount, row.type) }}</template>
      </el-table-column>
      <el-table-column label="使用门槛" width="120">
        <template #default="{ row }">
          {{ Number(row.threshold) > 0 ? `满${formatMoney(row.threshold)}可用` : '无门槛' }}
        </template>
      </el-table-column>
      <el-table-column label="剩余库存" width="100">
        <template #default="{ row }">
          <span :class="{ empty: Number(row.remainCount) <= 0 }">{{ row.remainCount }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="165" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openDialog(row)">编辑</el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && !list.length" description="暂无优惠券模板" :image-size="70" />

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

    <el-dialog v-model="dialog" :title="form.id ? '编辑优惠券' : '新增优惠券'" width="540px">
      <el-form :model="form" label-width="96px">
        <el-form-item label="券名称">
          <el-input v-model="form.name" placeholder="如：新人满100减10" />
        </el-form-item>
        <el-form-item label="券类型">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">满减券</el-radio>
            <el-radio :value="2">折扣券</el-radio>
            <el-radio :value="3">无门槛代金券</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="form.type === 2 ? '折扣系数' : '面额'">
          <el-input-number
            v-model="form.amount"
            :min="0"
            :max="form.type === 2 ? 1 : 100000"
            :step="form.type === 2 ? 0.01 : 1"
            :precision="2"
            controls-position="right"
          />
          <span class="hint">{{ form.type === 2 ? '0.85 表示 85 折' : '单位：元' }}</span>
        </el-form-item>
        <el-form-item label="使用门槛">
          <el-input-number v-model="form.threshold" :min="0" :precision="2" controls-position="right" />
          <span class="hint">0 表示无门槛</span>
        </el-form-item>
        <el-form-item label="发放数量">
          <el-input-number v-model="form.remainCount" :min="0" :precision="0" controls-position="right" />
          <span class="hint">用户每领取一张扣减 1</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { pickRows, pickTotal } from '@/utils/page'
import { couponTypeText, couponValueText, formatMoney } from '@/utils/dict'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 10
const keyword = ref('')
const loading = ref(false)
const selection = ref([])
const dialog = ref(false)
const form = reactive({ id: null, name: '', type: 1, amount: 10, threshold: 100, remainCount: 100 })

async function loadList() {
  loading.value = true
  try {
    const res = await request.get('/coupon/page', {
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

function openDialog(row) {
  form.id = row?.id ?? null
  form.name = row?.name || ''
  form.type = row?.type ?? 1
  form.amount = Number(row?.amount ?? 10)
  form.threshold = Number(row?.threshold ?? 100)
  form.remainCount = Number(row?.remainCount ?? 100)
  dialog.value = true
}

async function save() {
  if (!form.name) {
    ElMessage.warning('请输入券名称')
    return
  }
  const res = await request.post('/coupon', { ...form })
  if (String(res.code) === '200') {
    ElMessage.success('保存成功')
    dialog.value = false
    loadList()
  }
}

function remove(row) {
  ElMessageBox.confirm('删除模板会同时删除用户已领取的该券，确定继续？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.delete(`/coupon/${row.id}`)
      if (String(res.code) === '200') {
        ElMessage.success('已删除')
        loadList()
      }
    })
    .catch(() => {})
}

function removeBatch() {
  ElMessageBox.confirm(`确定删除选中的 ${selection.value.length} 个模板吗？`, '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.post('/coupon/del/batch', selection.value.map((item) => item.id))
      if (String(res.code) === '200') {
        ElMessage.success('已删除')
        selection.value = []
        loadList()
      }
    })
    .catch(() => {})
}

onMounted(loadList)
</script>

<style scoped>
.coupon-page {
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
  gap: 10px;
}
.empty {
  color: #ef4444;
}
.hint {
  margin-left: 10px;
  font-size: 12px;
  color: #9ca3af;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
