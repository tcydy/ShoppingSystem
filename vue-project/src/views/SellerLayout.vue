<template>
  <div class="seller-layout">
    <aside class="sidebar">
      <div class="brand">
        <span class="brand-mark">商</span>
        <div class="brand-text">
          <b>{{ projectName }}</b>
          <span>商家中心</span>
        </div>
      </div>

      <el-menu :default-active="route.path" router class="menu">
        <el-menu-item index="/seller/home">
          <el-icon><DataLine /></el-icon><span>工作台</span>
        </el-menu-item>
        <el-menu-item index="/seller/goods">
          <el-icon><Goods /></el-icon><span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/seller/goods/edit">
          <el-icon><Plus /></el-icon><span>发布商品</span>
        </el-menu-item>
        <el-menu-item index="/seller/orders">
          <el-icon><List /></el-icon><span>订单管理</span>
        </el-menu-item>
        <el-menu-item index="/seller/reviews">
          <el-icon><Star /></el-icon><span>评价管理</span>
        </el-menu-item>
        <el-menu-item index="/seller/notices">
          <el-icon><Bell /></el-icon><span>消息中心</span>
        </el-menu-item>
        <el-menu-item index="/seller/chat">
          <el-icon><ChatDotRound /></el-icon><span>客服会话</span>
        </el-menu-item>
        <el-menu-item index="/seller/profile">
          <el-icon><Shop /></el-icon><span>店铺设置</span>
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        <router-link to="/front/home" class="to-mall">返回商城首页</router-link>
      </div>
    </aside>

    <div class="main-area">
      <header class="topbar">
        <div class="page-title">{{ route.meta.title }}</div>
        <div class="top-actions">
          <router-link to="/seller/notices" class="icon-btn">
            <el-badge :value="noticeUnread" :hidden="!noticeUnread" :max="99">
              <el-icon :size="18"><Bell /></el-icon>
            </el-badge>
          </router-link>
          <el-dropdown trigger="click" @command="onCommand">
            <div class="user-entry">
              <AppAvatar :src="account?.avatarUrl" :size="28" />
              <span class="nickname">{{ account?.nickname || account?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="/seller/profile">店铺设置</el-dropdown-item>
                <el-dropdown-item command="/seller/password">修改密码</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Bell, ChatDotRound, DataLine, Goods, List, Plus, Shop, Star } from '@element-plus/icons-vue'
import { clearAccount, getAccount } from '@/utils/request'
import { noticeUnread, refreshNoticeUnread } from '@/utils/store'
import { projectName } from '../../config/config.default.js'

const route = useRoute()
const router = useRouter()
const account = ref(getAccount())

let timer = null

function onCommand(command) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
      .then(() => {
        clearAccount()
        router.replace('/seller/login')
      })
      .catch(() => {})
    return
  }
  router.push(command)
}

onMounted(() => {
  refreshNoticeUnread()
  timer = setInterval(refreshNoticeUnread, 30000)
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.seller-layout {
  display: flex;
  min-height: 100vh;
  background: #f5f7fa;
}
.sidebar {
  width: 210px;
  flex-shrink: 0;
  background: #1f2937;
  display: flex;
  flex-direction: column;
}
.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 18px 16px;
}
.brand-mark {
  width: 34px;
  height: 34px;
  border-radius: 9px;
  background: linear-gradient(140deg, #6366f1, #22d3ee);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
}
.brand-text {
  display: flex;
  flex-direction: column;
  color: #f9fafb;
  font-size: 13px;
}
.brand-text span {
  color: #9ca3af;
  font-size: 11px;
}
.menu {
  border-right: none;
  background: transparent;
  flex: 1;
}
.menu :deep(.el-menu-item) {
  color: #cbd5e1;
  height: 46px;
}
.menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.06);
  color: #fff;
}
.menu :deep(.el-menu-item.is-active) {
  background: #4f46e5;
  color: #fff;
}
.sidebar-footer {
  padding: 14px 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}
.to-mall {
  font-size: 12px;
  color: #9ca3af;
  text-decoration: none;
}
.to-mall:hover {
  color: #fff;
}
.main-area {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}
.topbar {
  height: 58px;
  background: #fff;
  display: flex;
  align-items: center;
  padding: 0 22px;
  box-shadow: 0 1px 6px rgba(15, 23, 42, 0.05);
}
.page-title {
  font-size: 15px;
  font-weight: 600;
  color: #111827;
}
.top-actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 18px;
}
.icon-btn {
  color: #4b5563;
  display: flex;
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
  max-width: 110px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.content {
  flex: 1;
  padding: 18px 22px 32px;
}
</style>
