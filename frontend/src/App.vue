<template>
  <!-- 登录页面 - 不显示侧边栏 -->
  <router-view v-if="isLoginPage" />

  <!-- 主布局 - 登录后显示 -->
  <el-container v-else style="height: 100vh">
    <el-aside width="220px" style="background-color: #304156">
      <div style="height: 60px; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 18px; font-weight: bold; border-bottom: 1px solid #3d4a5a">
        <el-icon style="margin-right: 8px"><Van /></el-icon>
        汽车仓库管理系统
      </div>
      <el-menu
        :default-active="activeMenu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <el-sub-menu index="basic">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>基础信息</span>
          </template>
          <el-menu-item index="/material">物料信息</el-menu-item>
          <el-menu-item index="/packaging">包装信息</el-menu-item>
          <el-menu-item index="/supplier">供应商信息</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/inbound">
          <el-icon><Download /></el-icon>
          <span>入库管理</span>
        </el-menu-item>
        <el-menu-item index="/outbound">
          <el-icon><Upload /></el-icon>
          <span>出库管理</span>
        </el-menu-item>
        <el-menu-item index="/inventory">
          <el-icon><Box /></el-icon>
          <span>库存管理</span>
        </el-menu-item>
        <el-menu-item index="/demand">
          <el-icon><List /></el-icon>
          <span>需求出库记录</span>
        </el-menu-item>
        <el-menu-item index="/threshold">
          <el-icon><Warning /></el-icon>
          <span>高低储管理</span>
        </el-menu-item>
        <el-menu-item index="/kanban">
          <el-icon><Tickets /></el-icon>
          <span>看板浏览</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="background: #fff; border-bottom: 1px solid #e6e6e6; display: flex; align-items: center; justify-content: space-between; padding: 0 20px">
        <span style="font-size: 16px; font-weight: bold; color: #333">汽车仓库管理系统</span>
        <div style="display: flex; align-items: center; gap: 12px">
          <span style="color: #666; font-size: 14px">{{ username }}</span>
          <el-button type="danger" text @click="handleLogout">
            <el-icon><SwitchButton /></el-icon> 退出登录
          </el-button>
        </div>
      </el-header>
      <el-main style="background: #f0f2f5; padding: 20px">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const isLoginPage = computed(() => route.path === '/login')
const activeMenu = computed(() => route.path)
const username = computed(() => localStorage.getItem('username') || '管理员')

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  router.push('/login')
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
body {
  font-family: 'Microsoft YaHei', sans-serif;
}
.el-aside {
  overflow-y: auto;
}
.el-menu {
  border-right: none;
}
</style>
