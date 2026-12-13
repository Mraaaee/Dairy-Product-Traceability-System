<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { useThemeStore } from '../../stores/theme'
import type { Role } from '../../types'

type NavItem = { label: string; to: string; roles: Role[] }

const auth = useAuthStore()
const theme = useThemeStore()
const router = useRouter()
const route = useRoute()

const roleLabel: Record<Role, string> = {
  farm: '牧场',
  factory: '加工厂',
  logistics: '物流商',
  sales: '销售商',
  consumer: '消费者',
  admin: '管理员',
}

const items: NavItem[] = [
  { label: '仪表板', to: '/dashboard', roles: ['farm', 'factory', 'logistics', 'sales', 'consumer', 'admin'] },
  { label: '奶源信息登记', to: '/farm/milk-source', roles: ['farm', 'admin'] },
  { label: '运输批次记录', to: '/farm/transport', roles: ['farm', 'admin'] },
  { label: '生产加工记录', to: '/factory/processing', roles: ['factory', 'admin'] },
  { label: '质检报告上传', to: '/factory/quality', roles: ['factory', 'admin'] },
  { label: '仓储环境监测', to: '/logistics/warehouse', roles: ['logistics', 'admin'] },
  { label: '配送信息更新', to: '/logistics/delivery', roles: ['logistics', 'admin'] },
  { label: '商品信息关联', to: '/sales/link', roles: ['sales', 'admin'] },
  { label: '溯源码溯源', to: '/consumer/trace', roles: ['consumer', 'admin'] },
  { label: '质量问题投诉', to: '/consumer/complaint', roles: ['consumer', 'admin'] },
  { label: '用户管理', to: '/admin/users', roles: ['admin'] },
  { label: '投诉处理', to: '/admin/complaints', roles: ['admin'] },
  { label: '预警中心', to: '/admin/alerts', roles: ['admin'] },
]

const visibleItems = computed(() => {
  const role = auth.role
  if (!role) return []
  return items.filter((i) => i.roles.includes(role))
})

const currentRoleText = computed(() => (auth.role ? roleLabel[auth.role] : ''))

function onLogout() {
  auth.logout()
  router.push({ name: 'login' })
}

const breadcrumb = computed(() => {
  const hit = items.find((i) => i.to === route.path)
  return hit?.label ?? ''
})
</script>

<template>
  <div class="layout">
    <aside class="side card">
      <div class="brand">
        <div class="brand-title">乳制品溯源系统</div>
        <div class="muted brand-sub">{{ currentRoleText }}端</div>
      </div>
      <nav class="nav">
        <RouterLink v-for="it in visibleItems" :key="it.to" class="nav-item" :to="it.to">
          <span>{{ it.label }}</span>
        </RouterLink>
      </nav>
      <div class="side-footer">
        <button class="btn" type="button" @click="theme.toggle">{{ theme.mode === 'dark' ? '浅色模式' : '暗色模式' }}</button>
      </div>
    </aside>

    <main class="main">
      <header class="top card">
        <div class="title">
          <div class="top-title">{{ breadcrumb || '仪表板' }}</div>
          <div class="muted top-sub">
            <span v-if="auth.me">{{ auth.me.email }}</span>
          </div>
        </div>
        <div class="actions">
          <button class="btn btn-danger" type="button" @click="onLogout">退出登录</button>
        </div>
      </header>
      <div class="content">
        <RouterView />
      </div>
    </main>
  </div>
</template>

<style scoped>
.layout {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 16px;
  padding: 16px;
  min-height: 100%;
  box-sizing: border-box;
}

.side {
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.brand-title {
  font-size: 18px;
  font-weight: 700;
}

.brand-sub {
  font-size: 12px;
}

.nav {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.nav-item {
  display: flex;
  align-items: center;
  padding: 10px 10px;
  border-radius: 10px;
  color: var(--text);
  border: 1px solid transparent;
}

.nav-item.router-link-active {
  background: var(--surface-2);
  border-color: var(--border);
}

.side-footer {
  margin-top: auto;
  display: flex;
  gap: 8px;
}

.main {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-width: 0;
}

.top {
  padding: 12px 14px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.top-title {
  font-size: 16px;
  font-weight: 700;
}

.top-sub {
  font-size: 12px;
}

.content {
  min-width: 0;
}

@media (max-width: 960px) {
  .layout {
    grid-template-columns: 1fr;
  }
}
</style>
