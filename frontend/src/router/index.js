import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/LoginPage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    redirect: '/material'
  },
  {
    path: '/material',
    name: 'Material',
    component: () => import('../views/material/MaterialList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/packaging',
    name: 'Packaging',
    component: () => import('../views/packaging/PackagingList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/supplier',
    name: 'Supplier',
    component: () => import('../views/supplier/SupplierList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/inbound',
    name: 'Inbound',
    component: () => import('../views/inbound/InboundList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/outbound',
    name: 'Outbound',
    component: () => import('../views/outbound/OutboundList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/inventory',
    name: 'Inventory',
    component: () => import('../views/inventory/InventoryList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/demand',
    name: 'Demand',
    component: () => import('../views/demand/DemandList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/threshold',
    name: 'Threshold',
    component: () => import('../views/threshold/ThresholdList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/kanban',
    name: 'Kanban',
    component: () => import('../views/kanban/KanbanList.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录用户重定向到登录页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  // 如果目标路由需要认证且没有 token，跳转到登录页
  if (to.meta.requiresAuth !== false && !token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
  } else if (to.path === '/login' && token) {
    // 已登录用户访问登录页，跳转到首页
    next('/')
  } else {
    next()
  }
})

export default router
