<template>
  <div class="user-coupon-page">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索券名称 / 用户" clearable style="width: 230px" @keyup.enter="search" />
      <el-button @click="search">查询</el-button>
      <el-radio-group v-model="sort" size="small" @change="search">
        <el-radio-button :value="0">按领取时间</el-radio-button>
        <el-radio-button :value="1">按到期时间</el-radio-button>
      </el-radio-group>
      <div class="toolbar-right">
        <el-button type="primary" @click="openGrant">发放优惠券</el-button>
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
      <el-table-column label="用户" min-width="140">
        <template #default="{ row }">{{ userName(row.userId) }}</template>
      </el-table-column>
      <el-table-column prop="couponName" label="券名称" min-width="160" />
      <el-table-column label="类型" width="110">
        <template #default="{ row }">
          <el-tag size="small">{{ couponTypeText(row.couponType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="面额/折扣" width="110">
        <template #default="{ row }">{{ couponValueText(row.couponAmount, row.couponType) }}</template>
      </el-table-column>
      <el-table-column label="门槛" width="110">
        <template #default="{ row }">
          {{ Number(row.couponThreshold) > 0 ? `满${formatMoney(row.couponThreshold)}` : '无门槛' }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag size="small" :type="userCouponStatusType(row.status)">
            {{ userCouponStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="startTime" label="生效时间" width="165" />
      <el-table-column prop="endTime" label="到期时间" width="165" />
      <el-table-column label="操作" width="90" fixed="right">
        <template #default="{ row }">
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && !list.length" description="暂无用户优惠券" :image-size="70" />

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

    <el-dialog v-model="dialog" title="发放优惠券" width="520px">
      <el-form :model="form" label-width="96px">
        <el-form-item label="选择用户">
          <el-select v-model="form.userId" filterable placeholder="选择用户" style="width: 100%">
            <el-option
              v-for="user in users"
              :key="user.id"
              :label="`${user.nickname || user.username}（ID ${user.id}）`"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="选择券">
          <el-select v-model="form.couponId" placeholder="选择优惠券" style="width: 100%" @change="onCouponChange">
            <el-option
              v-for="coupon in coupons"
              :key="coupon.id"
              :label="`${coupon.name}（剩余 ${coupon.remainCount}）`"
              :value="coupon.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="生效时间">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="开始时间"
          />
        </el-form-item>
        <el-form-item label="到期时间">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="结束时间"
          />
        </el-form-item>
        <el-form-item label="初始状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="未到使用时间" :value="0" />
            <el-option label="可使用" :value="1" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="grant">确认发放</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { pickRows, pickTotal } from '@/utils/page'
import {
  couponTypeText,
  couponValueText,
  formatMoney,
  userCouponStatusText,
  userCouponStatusType,
} from '@/utils/dict'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 10
const keyword = ref('')
const sort = ref(0)
const loading = ref(false)
const selection = ref([])
const dialog = ref(false)
const users = ref([])
const coupons = ref([])
const form = reactive({ userId: null, couponId: null, startTime: '', endTime: '', status: 1 })

function userName(id) {
  const user = users.value.find((item) => item.id === id)
  return user ? `${user.nickname || user.username}（${id}）` : `用户 #${id}`
}

async function loadMeta() {
  const [userRes, couponRes] = await Promise.all([request.get('/user'), request.get('/coupon')])
  if (String(userRes.code) === '200') users.value = userRes.data || []
  if (String(couponRes.code) === '200') coupons.value = couponRes.data || []
}

async function loadList() {
  loading.value = true
  try {
    const res = await request.get('/userCoupon/page', {
      params: {
        pageNum: pageNum.value,
        pageSize,
        isUser: false,
        sort: sort.value,
        keyword: keyword.value,
      },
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

function openGrant() {
  form.userId = null
  form.couponId = null
  form.startTime = ''
  form.endTime = ''
  form.status = 1
  dialog.value = true
}

function onCouponChange() {
  if (!form.startTime) {
    const d = new Date()
    const pad = (n) => String(n).padStart(2, '0')
    form.startTime = `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} 00:00:00`
  }
  if (!form.endTime) {
    const d = new Date()
    d.setMonth(d.getMonth() + 1)
    const pad = (n) => String(n).padStart(2, '0')
    form.endTime = `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} 23:59:59`
  }
}

async function grant() {
  if (!form.userId || !form.couponId || !form.startTime || !form.endTime) {
    ElMessage.warning('请完整选择用户、优惠券与有效期')
    return
  }
  const res = await request.post('/userCoupon', { ...form })
  if (String(res.code) === '200') {
    ElMessage.success('发放成功')
    dialog.value = false
    loadMeta()
    loadList()
  }
}

function remove(row) {
  ElMessageBox.confirm('确定回收该用户的这张优惠券吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.delete(`/userCoupon/${row.id}`)
      if (String(res.code) === '200') {
        ElMessage.success('已删除')
        loadList()
      }
    })
    .catch(() => {})
}

function removeBatch() {
  ElMessageBox.confirm(`确定删除选中的 ${selection.value.length} 张优惠券吗？`, '提示', { type: 'warning' })
    .then(async () => {
      const res = await request.post('/userCoupon/del/batch', selection.value.map((item) => item.id))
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
.user-coupon-page {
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
.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
