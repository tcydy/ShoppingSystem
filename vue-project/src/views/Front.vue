<template>
  <div class="front-layout">
    <header class="app-header">
      <div class="header-inner">
        <router-link to="/front/home" class="logo">
          <span class="logo-mark">商</span>
          <span class="logo-text">{{ projectName }}</span>
        </router-link>

        <nav class="nav">
          <router-link to="/front/home">首页</router-link>
          <router-link to="/front/goods">全部商品</router-link>
          <router-link to="/front/user/coupons">我的优惠券</router-link>
          <router-link to="/front/chat">在线客服</router-link>
        </nav>

        <div class="search-box">
          <el-input
            v-model="keyword"
            placeholder="搜索商品名称"
            clearable
            @keyup.enter="doSearch"
          >
            <template #append>
              <el-button @click="doSearch">
                <el-icon><Search /></el-icon>
              </el-button>
            </template>
          </el-input>
        </div>

        <div class="actions">
          <router-link to="/front/cart" class="action-item">
            <el-badge :value="cartCount" :hidden="!cartCount" :max="99">
              <el-icon :size="20"><ShoppingCart /></el-icon>
            </el-badge>
            <span>购物车</span>
          </router-link>
          <router-link to="/front/user/notices" class="action-item">
            <el-badge :value="noticeUnread" :hidden="!noticeUnread" :max="99">
              <el-icon :size="20"><Bell /></el-icon>
            </el-badge>
            <span>消息</span>
          </router-link>

          <el-dropdown trigger="click" @command="onCommand">
            <div class="user-entry">
              <AppAvatar :src="account?.avatarUrl" :size="30" />
              <span class="nickname">{{ account?.nickname || account?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="/front/person">个人中心</el-dropdown-item>
                <el-dropdown-item command="/front/user/orders">我的订单</el-dropdown-item>
                <el-dropdown-item command="/front/user/address">收货地址</el-dropdown-item>
                <el-dropdown-item command="/front/user/coupons">我的优惠券</el-dropdown-item>
                <el-dropdown-item command="/front/password" divided>修改密码</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <main class="app-main">
      <router-view />
    </main>

    <footer class="app-footer">© {{ year }} {{ projectName }} · 购物系统演示</footer>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Bell, Search, ShoppingCart } from '@element-plus/icons-vue'
import request, { clearAccount, getAccount, setAccount } from '@/utils/request'
import { cartCount, noticeUnread, refreshCartCount, refreshNoticeUnread } from '@/utils/store'
import { projectName } from '../../config/config.default.js'

const route = useRoute()
const router = useRouter()
const year = new Date().getFullYear()
const account = ref(getAccount())
const keyword = ref('')

function doSearch() {
  router.push({ path: '/front/goods', query: keyword.value ? { keyword: keyword.value } : {} })
}

function onCommand(command) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
      .then(() => {
        clearAccount()
        ElMessage.success('已退出登录')
        router.replace('/login')
      })
      .catch(() => {})
    return
  }
  router.push(command)
}

async function loadUserInfo() {
  try {
    const res = await request.get('/web/userInfo')
    if (String(res.code) === '200' && res.data) {
      const next = {
        ...account.value,
        id: res.data.id,
        username: res.data.username,
        nickname: res.data.nickname,
        avatarUrl: res.data.avatarUrl,
        role: res.data.role || account.value.role,
      }
      setAccount(next)
      account.value = next
    }
  } catch (e) {
    // 401 已由拦截器统一处理
  }
}

let timer = null

onMounted(() => {
  loadUserInfo()
  refreshCartCount()
  refreshNoticeUnread()
  timer = setInterval(() => {
    refreshCartCount()
    refreshNoticeUnread()
  }, 30000)
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})

watch(
  () => route.fullPath,
  () => {
    keyword.value = route.query.keyword ? String(route.query.keyword) : ''
  },
  { immediate: true },
)
</script>

<style scoped>
.front-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}
.app-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #fff;
  box-shadow: 0 1px 8px rgba(15, 23, 42, 0.06);
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 64px;
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 0 16px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  color: #4338ca;
  font-weight: 700;
  font-size: 17px;
  white-space: nowrap;
}
.logo-mark {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: linear-gradient(140deg, #6366f1, #22d3ee);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}
.nav {
  display: flex;
  gap: 20px;
  font-size: 14px;
  white-space: nowrap;
}
.nav a {
  color: #4b5563;
  text-decoration: none;
  padding: 4px 0;
  border-bottom: 2px solid transparent;
}
.nav a.router-link-active {
  color: #4f46e5;
  border-bottom-color: #4f46e5;
}
.search-box {
  flex: 1;
  max-width: 380px;
  margin-left: auto;
}
.actions {
  display: flex;
  align-items: center;
  gap: 18px;
}
.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  color: #6b7280;
  text-decoration: none;
}
.action-item:hover {
  color: #4f46e5;
}
.user-entry {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 13px;
  color: #374151;
}
.nickname {
  max-width: 96px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.app-main {
  flex: 1;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 16px 40px;
  box-sizing: border-box;
}
.app-footer {
  padding: 18px 16px;
  text-align: center;
  font-size: 12px;
  color: #9ca3af;
  background: #fff;
  border-top: 1px solid #eef0f3;
}
@media (max-width: 900px) {
  .nav,
  .nickname {
    display: none;
  }
  .search-box {
    max-width: none;
  }
}
</style>
