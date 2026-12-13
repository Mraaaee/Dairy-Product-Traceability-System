<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useDataStore } from '../stores/data'
import type { Role } from '../types'

const auth = useAuthStore()
const data = useDataStore()

type Quick = { label: string; to: string; roles: Role[] }
const quick: Quick[] = [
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

const visibleQuick = computed(() => {
  if (!auth.role) return []
  return quick.filter((q) => q.roles.includes(auth.role as Role))
})

const stats = computed(() => {
  return [
    { label: '奶源登记', value: data.milkSources.length },
    { label: '运输记录', value: data.transports.length },
    { label: '加工批次', value: data.processingBatches.length },
    { label: '投诉', value: data.complaints.length },
    { label: '未处理预警', value: data.alerts.filter((a) => !a.resolved).length },
  ]
})

const roleText = computed(() => {
  const m: Record<Role, string> = {
    farm: '牧场人员工作台',
    factory: '加工厂管理界面',
    logistics: '物流商追踪界面',
    sales: '销售商商品管理',
    consumer: '消费者查询',
    admin: '管理员仪表板',
  }
  return auth.role ? m[auth.role] : ''
})

onMounted(async () => {
  try {
    await auth.hydrate()
  } catch {}
  const r = auth.role
  try {
    if (r === 'farm' || r === 'admin') {
      await Promise.all([data.loadMilkSources(), data.loadTransports()])
    }
    if (r === 'factory' || r === 'admin') {
      await data.loadProcessing()
    }
    if (r === 'logistics' || r === 'admin') {
      await Promise.all([data.loadWarehouses(), data.loadDeliveries()])
    }
    if (r === 'sales' || r === 'admin') {
      await data.loadSalesLinks()
    }
    if (r === 'admin') {
      await Promise.all([data.loadComplaints(), data.loadAlerts()])
    }
  } catch {}
})
</script>

<template>
  <div class="grid">
    <section class="card panel">
      <div class="panel-title">{{ roleText || '仪表板' }}</div>
      <div class="muted panel-sub">数据仅保存在浏览器本地（演示用）</div>
      <div class="stats">
        <div v-for="s in stats" :key="s.label" class="stat card">
          <div class="muted stat-label">{{ s.label }}</div>
          <div class="stat-value">{{ s.value }}</div>
        </div>
      </div>
    </section>

    <section class="card panel">
      <div class="panel-title">快速入口</div>
      <div class="quick">
        <RouterLink v-for="q in visibleQuick" :key="q.to" class="quick-item card" :to="q.to">
          <div class="quick-label">{{ q.label }}</div>
        </RouterLink>
      </div>
    </section>
  </div>
</template>

<style scoped>
.grid {
  display: grid;
  gap: 12px;
}

.panel {
  padding: 14px;
}

.panel-title {
  font-weight: 800;
}

.panel-sub {
  margin-top: 4px;
  font-size: 12px;
}

.stats {
  margin-top: 12px;
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 10px;
}

.stat {
  padding: 12px;
  border: 1px solid var(--border);
  background: var(--surface);
  box-shadow: none;
}

.stat-label {
  font-size: 12px;
}

.stat-value {
  margin-top: 4px;
  font-size: 22px;
  font-weight: 900;
}

.quick {
  margin-top: 12px;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}

.quick-item {
  padding: 14px;
  border: 1px solid var(--border);
  background: var(--surface);
  box-shadow: none;
  color: var(--text);
}

.quick-item:hover {
  border-color: rgba(37, 99, 235, 0.35);
}

.quick-label {
  font-weight: 800;
}

@media (max-width: 960px) {
  .stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .quick {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
