<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="brand">
        <span class="brand-mark">管</span>
        <div class="brand-text">
          <b>{{ projectName }}</b>
          <span>管理后台</span>
        </div>
      </div>

      <el-menu :default-active="route.path" router class="menu">
        <el-menu-item index="/admin/home">
          <el-icon><DataLine /></el-icon><span>数据看板</span>
        </el-menu-item>
        <el-menu-item index="/admin/orders">
          <el-icon><List /></el-icon><span>订单管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/goods">
          <el-icon><Goods /></el-icon><span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/user">
          <el-icon><User /></el-icon><span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/seller">
          <el-icon><Shop /></el-icon><span>商家管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/admin">
          <el-icon><Avatar /></el-icon><span>管理员管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/coupon">
          <el-icon><Ticket /></el-icon><span>优惠券模板</span>
        </el-menu-item>
        <el-menu-item index="/admin/userCoupon">
          <el-icon><Discount /></el-icon><span>用户优惠券</span>
        </el-menu-item>
        <el-menu-item index="/admin/type">
          <el-icon><Menu /></el-icon><span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/banner">
          <el-icon><Picture /></el-icon><span>轮播管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/notice">
          <el-icon><Bell /></el-icon><span>公告管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/orderLog">
          <el-icon><Document /></el-icon><span>操作日志</span>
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
          <el-dropdown trigger="click" @command="onCommand">
            <div class="user-entry">
              <AppAvatar :src="account?.avatarUrl" :size="28" />
              <span class="nickname">{{ account?.nickname || account?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="/admin/person">个人中心</el-dropdown-item>
                <el-dropdown-item command="/admin/password">修改密码</el-dropdown-item>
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
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  ArrowDown,
  Avatar,
  Bell,
  DataLine,
  Discount,
  Document,
  Goods,
  List,
  Menu,
  Picture,
  Shop,
  Ticket,
  User,
} from '@element-plus/icons-vue'
import { clearAccount, getAccount } from '@/utils/request'
import { projectName } from '../../config/config.default.js'

const route = useRoute()
const router = useRouter()
const account = ref(getAccount())

function onCommand(command) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
      .then(() => {
        clearAccount()
        router.replace('/admin/login')
      })
      .catch(() => {})
    return
  }
  router.push(command)
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #f5f7fa;
}
.sidebar {
  width: 210px;
  flex-shrink: 0;
  background: #111827;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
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
  height: 44px;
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
