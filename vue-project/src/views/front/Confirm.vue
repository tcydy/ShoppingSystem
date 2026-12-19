<template>
  <div v-loading="loading" class="confirm-page">
    <h2 class="page-title">确认订单</h2>

    <!-- 收货地址 -->
    <section class="card">
      <div class="card-head">
        <h3>收货地址</h3>
        <div>
          <el-button text type="primary" @click="addressDialog = true">
            {{ address ? '更换地址' : '选择地址' }}
          </el-button>
          <el-button text type="primary" @click="openAddAddress">新增地址</el-button>
        </div>
      </div>
      <div v-if="address" class="address-box">
        <div class="address-main">
          <span class="address-name">{{ address.name }}</span>
          <span class="address-phone">{{ address.phone }}</span>
          <el-tag v-if="address.id === defaultAddressId" size="small" type="success">默认</el-tag>
        </div>
        <p class="address-detail">{{ address.address }} {{ address.info }}</p>
      </div>
      <el-empty v-else description="还没有收货地址，请先新增" :image-size="60" />
    </section>

    <!-- 商品清单 -->
    <section class="card">
      <div class="card-head"><h3>商品清单</h3></div>
      <el-table :data="items" style="width: 100%">
        <el-table-column label="商品" min-width="300">
          <template #default="{ row }">
            <div class="goods-cell">
              <AppImage :src="row.goodsImg" class="goods-img" />
              <div>
                <p class="goods-name">{{ row.goodsName }}</p>
                <p class="goods-meta">{{ shipmentText(row.shipment) }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120">
          <template #default="{ row }">¥{{ formatMoney(row.price) }}</template>
        </el-table-column>
        <el-table-column label="数量" width="90" prop="number" />
        <el-table-column label="小计" width="120">
          <template #default="{ row }">¥{{ formatMoney(Number(row.price) * Number(row.number)) }}</template>
        </el-table-column>
        <el-table-column label="运费" width="110">
          <template #default="{ row }">
            {{ Number(row.shipment) === 1 ? `¥${formatMoney(Number(row.shipPrice) * Number(row.number))}` : '包邮' }}
          </template>
        </el-table-column>
      </el-table>
    </section>

    <!-- 优惠券 -->
    <section class="card">
      <div class="card-head">
        <h3>优惠券</h3>
        <span class="head-tip">仅可使用一张优惠券</span>
      </div>
      <el-select
        v-model="selectedCouponId"
        placeholder="选择优惠券（可不使用）"
        clearable
        style="width: 360px"
      >
        <el-option
          v-for="coupon in usableCoupons"
          :key="coupon.id"
          :label="`${coupon.couponName}（${couponValueText(coupon.couponAmount, coupon.couponType)}，满${formatMoney(coupon.couponThreshold)}可用）`"
          :value="coupon.id"
        />
      </el-select>
      <span v-if="!usableCoupons.length" class="head-tip">当前订单没有可用优惠券</span>
    </section>

    <!-- 结算栏 -->
    <section class="summary-bar">
      <div class="summary-lines">
        <p><span>商品总额</span><b>¥{{ formatMoney(goodsAmount) }}</b></p>
        <p><span>运费</span><b>¥{{ formatMoney(shipAmount) }}</b></p>
        <p><span>优惠</span><b class="discount">-¥{{ formatMoney(discountAmount) }}</b></p>
      </div>
      <div class="summary-actions">
        <div class="payable">
          应付：<span>¥{{ formatMoney(payableAmount) }}</span>
        </div>
        <el-button type="danger" size="large" :loading="submitting" @click="submit">提交订单</el-button>
      </div>
    </section>

    <!-- 地址选择 -->
    <el-dialog v-model="addressDialog" title="选择收货地址" width="560px">
      <div v-if="addresses.length" class="address-list">
        <div
          v-for="item in addresses"
          :key="item.id"
          class="address-item"
          :class="{ active: address && address.id === item.id }"
          @click="chooseAddress(item)"
        >
          <div class="address-main">
            <span class="address-name">{{ item.name }}</span>
            <span class="address-phone">{{ item.phone }}</span>
            <el-tag v-if="item.id === defaultAddressId" size="small" type="success">默认</el-tag>
          </div>
          <p class="address-detail">{{ item.address }} {{ item.info }}</p>
        </div>
      </div>
      <el-empty v-else description="暂无地址" :image-size="60" />
      <template #footer>
        <el-button @click="addressDialog = false">关闭</el-button>
        <el-button type="primary" @click="openAddAddress">新增地址</el-button>
      </template>
    </el-dialog>

    <!-- 新增地址 -->
    <el-dialog v-model="addDialog" title="新增收货地址" width="520px">
      <el-form :model="addressForm" label-width="80px">
        <el-form-item label="收货人">
          <el-input v-model="addressForm.name" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="addressForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="所在地区">
          <el-input v-model="addressForm.address" placeholder="如：广东省 广州市 天河区" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="addressForm.info" type="textarea" :rows="2" placeholder="街道、门牌号等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { pickRows } from '@/utils/page'
import { formatMoney, shipmentText } from '@/utils/dict'
import { refreshCartCount } from '@/utils/store'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const items = ref([])
const addresses = ref([])
const address = ref(null)
const defaultAddressId = ref(Number(localStorage.getItem('defaultAddressId') || 0))
const coupons = ref([])
const selectedCouponId = ref(null)

const addressDialog = ref(false)
const addDialog = ref(false)
const addressForm = reactive({ name: '', phone: '', address: '', info: '' })

const fromCart = computed(() => route.query.from === 'cart')

const goodsAmount = computed(() =>
  items.value.reduce((sum, item) => sum + Number(item.price || 0) * Number(item.number || 0), 0),
)

const shipAmount = computed(() =>
  items.value.reduce(
    (sum, item) =>
      sum + (Number(item.shipment) === 1 ? Number(item.shipPrice || 0) * Number(item.number || 0) : 0),
    0,
  ),
)

const usableCoupons = computed(() => {
  const now = Date.now()
  return coupons.value.filter((coupon) => {
    if (Number(coupon.status) !== 1) return false
    if (coupon.startTime && new Date(coupon.startTime).getTime() > now) return false
    if (coupon.endTime && new Date(coupon.endTime).getTime() < now) return false
    return goodsAmount.value >= Number(coupon.couponThreshold || 0)
  })
})

const selectedCoupon = computed(() =>
  usableCoupons.value.find((coupon) => coupon.id === selectedCouponId.value),
)

const discountAmount = computed(() => {
  const coupon = selectedCoupon.value
  if (!coupon) return 0
  const type = Number(coupon.couponType)
  const amount = Number(coupon.couponAmount || 0)
  let discount = 0
  if (type === 2) {
    // 折扣券：amount 为折扣系数，0.85 表示 85 折
    discount = goodsAmount.value * (1 - amount)
  } else {
    discount = amount
  }
  return Math.min(Math.max(discount, 0), goodsAmount.value)
})

const payableAmount = computed(() =>
  Math.max(goodsAmount.value + shipAmount.value - discountAmount.value, 0),
)

function couponValueText(amount, type) {
  if (Number(type) === 2) return `${Number(amount) * 10}折`
  return `¥${formatMoney(amount)}`
}

async function loadAddresses() {
  const res = await request.get('/address')
  if (String(res.code) !== '200') return
  addresses.value = res.data || []
  if (!addresses.value.length) {
    address.value = null
    return
  }
  address.value =
    addresses.value.find((item) => item.id === defaultAddressId.value) || addresses.value[0]
}

async function loadCoupons() {
  const res = await request.get('/userCoupon/page', {
    params: { pageNum: 1, pageSize: 100, isUser: true },
  })
  if (String(res.code) === '200') coupons.value = pickRows(res)
}

async function loadItems() {
  if (fromCart.value) {
    const res = await request.get('/cart/findChecked')
    if (String(res.code) !== '200') return
    const carts = res.data || []
    if (!carts.length) {
      ElMessage.warning('购物车中没有已勾选的商品')
      router.replace('/front/cart')
      return
    }
    const detailList = await Promise.all(
      carts.map(async (cart) => {
        const goodsRes = await request.get(`/goods/${cart.goodsId}`)
        const goods = goodsRes.data || {}
        return {
          goodsId: cart.goodsId,
          cartId: cart.id,
          number: cart.number,
          goodsName: goods.name || `商品 #${cart.goodsId}`,
          goodsImg: goods.img,
          price: goods.price,
          sellerId: goods.sellerId,
          shipment: goods.shipment,
          shipPrice: goods.shipPrice,
          stock: goods.number,
        }
      }),
    )
    items.value = detailList
  } else {
    const goodsId = Number(route.query.goodsId)
    const number = Number(route.query.number || 1)
    if (!goodsId) {
      ElMessage.warning('缺少商品信息')
      router.replace('/front/goods')
      return
    }
    const res = await request.get(`/goods/${goodsId}`)
    if (String(res.code) !== '200' || !res.data) {
      ElMessage.error('商品不存在')
      router.replace('/front/goods')
      return
    }
    const goods = res.data
    if (number > Number(goods.number || 0)) {
      ElMessage.warning('购买数量超过库存')
      router.replace(`/front/goods/${goodsId}`)
      return
    }
    items.value = [
      {
        goodsId: goods.id,
        number,
        goodsName: goods.name,
        goodsImg: goods.img,
        price: goods.price,
        sellerId: goods.sellerId,
        shipment: goods.shipment,
        shipPrice: goods.shipPrice,
        stock: goods.number,
      },
    ]
  }
}

function chooseAddress(item) {
  address.value = item
  addressDialog.value = false
}

function openAddAddress() {
  addressForm.name = ''
  addressForm.phone = ''
  addressForm.address = ''
  addressForm.info = ''
  addDialog.value = true
}

async function saveAddress() {
  if (!addressForm.name || !addressForm.phone || !addressForm.address || !addressForm.info) {
    ElMessage.warning('请填写完整的地址信息')
    return
  }
  const res = await request.post('/address', { ...addressForm })
  if (String(res.code) === '200') {
    ElMessage.success('地址已保存')
    addDialog.value = false
    await loadAddresses()
    addressDialog.value = true
  }
}

async function submit() {
  if (!address.value) {
    ElMessage.warning('请先选择收货地址')
    return
  }
  if (!items.value.length) {
    ElMessage.warning('没有可结算的商品')
    return
  }
  for (const item of items.value) {
    if (Number(item.number) > Number(item.stock ?? 0)) {
      ElMessage.warning(`「${item.goodsName}」库存不足`)
      return
    }
  }

  submitting.value = true
  const created = []
  try {
    let couponUsed = false
    for (const item of items.value) {
      const payload = {
        goodsId: item.goodsId,
        number: item.number,
        addressId: address.value.id,
      }
      // 优惠券只能绑定一个订单，挂到第一笔满足门槛的订单上
      if (!couponUsed && selectedCoupon.value) {
        const itemAmount = Number(item.price) * Number(item.number)
        if (itemAmount >= Number(selectedCoupon.value.couponThreshold || 0)) {
          payload.userCouponId = selectedCoupon.value.id
          couponUsed = true
        }
      }
      const res = await request.post('/orders', payload)
      if (String(res.code) !== '200') return
      // 库存不足时后端仍返回 200，但不会生成订单
      if (!res.data || !res.data.id) {
        ElMessage.error(`「${item.goodsName}」下单失败，可能库存不足`)
        return
      }
      created.push(res.data)
    }

    ElMessage.success(created.length > 1 ? `已生成 ${created.length} 个订单，请分别支付` : '下单成功')
    refreshCartCount()
    if (created.length === 1) {
      router.replace(`/front/order/pay/${created[0].id}`)
    } else {
      router.replace('/front/user/orders')
    }
  } finally {
    submitting.value = false
  }
}

async function init() {
  loading.value = true
  try {
    await loadAddresses()
    await loadCoupons()
    await loadItems()
  } finally {
    loading.value = false
  }
}

onMounted(init)
</script>

<style scoped>
.confirm-page {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.page-title {
  margin: 0;
  font-size: 18px;
  color: #111827;
}
.card {
  background: #fff;
  border-radius: 12px;
  padding: 16px 20px 20px;
}
.card-head {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}
.card-head h3 {
  margin: 0;
  font-size: 15px;
  color: #111827;
}
.card-head > div,
.card-head .head-tip {
  margin-left: auto;
}
.head-tip {
  font-size: 12px;
  color: #9ca3af;
}
.address-box {
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  padding: 12px 14px;
  background: #fafbfc;
}
.address-main {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}
.address-name {
  font-size: 14px;
  font-weight: 600;
  color: #111827;
}
.address-phone {
  font-size: 13px;
  color: #6b7280;
}
.address-detail {
  margin: 0;
  font-size: 13px;
  color: #4b5563;
  line-height: 1.6;
}
.goods-cell {
  display: flex;
  gap: 12px;
  align-items: center;
}
.goods-img {
  width: 56px;
  height: 56px;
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
.summary-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-radius: 12px;
  padding: 16px 20px;
  position: sticky;
  bottom: 0;
  box-shadow: 0 -2px 12px rgba(15, 23, 42, 0.06);
}
.summary-lines {
  display: flex;
  gap: 28px;
  font-size: 13px;
  color: #6b7280;
}
.summary-lines b {
  color: #1f2937;
  margin-left: 6px;
}
.summary-lines b.discount {
  color: #ef4444;
}
.summary-actions {
  display: flex;
  align-items: center;
  gap: 18px;
}
.payable {
  font-size: 13px;
  color: #6b7280;
}
.payable span {
  color: #ef4444;
  font-size: 22px;
  font-weight: 700;
}
.address-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.address-item {
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  padding: 12px 14px;
  cursor: pointer;
}
.address-item.active,
.address-item:hover {
  border-color: #6366f1;
  background: #f5f7ff;
}
</style>
