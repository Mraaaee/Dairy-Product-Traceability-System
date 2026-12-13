<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { apiRequest } from '../../lib/api'

const roleLabel: Record<string, string> = {
  farm: '牧场',
  factory: '加工厂',
  logistics: '物流商',
  sales: '销售商',
  consumer: '消费者',
  admin: '管理员',
}

const users = ref<Array<{ id: string; email: string; role: string; enterprise?: string; createdAt: number; phone?: string }>>([])

onMounted(async () => {
  try {
    users.value = await apiRequest('/api/admin/users')
  } catch {}
})

function formatTime(t: number) {
  const d = new Date(t)
  if (Number.isNaN(d.getTime())) return '-'
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}
</script>

<template>
  <div class="card panel">
    <div class="panel-title">用户管理</div>
    <div class="muted panel-sub">演示：仅展示本地注册用户，管理员账号自动初始化</div>

    <div class="table">
      <div class="thead">
        <div>邮箱</div>
        <div>角色</div>
        <div>企业</div>
        <div>创建日期</div>
      </div>
      <div v-for="u in users" :key="u.id" class="tr">
        <div class="cell">
          <div class="main">{{ u.email }}</div>
          <div v-if="u.phone" class="muted sub">{{ u.phone }}</div>
        </div>
        <div class="cell">
          <span class="badge">{{ roleLabel[u.role] }}</span>
        </div>
        <div class="cell">
          <span class="muted">{{ u.enterprise || '-' }}</span>
        </div>
        <div class="cell">
          <span class="muted">{{ formatTime(u.createdAt) }}</span>
        </div>
      </div>
      <div v-if="users.length === 0" class="empty muted">暂无用户</div>
    </div>
  </div>
</template>

<style scoped>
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

.table {
  margin-top: 12px;
  border: 1px solid var(--border);
  border-radius: 12px;
  overflow: hidden;
  background: var(--surface);
}

.thead,
.tr {
  display: grid;
  grid-template-columns: 1.6fr 0.7fr 1fr 0.7fr;
  gap: 10px;
  padding: 10px 12px;
  align-items: center;
}

.thead {
  background: var(--surface-2);
  color: var(--muted);
  font-size: 12px;
  font-weight: 700;
}

.tr {
  border-top: 1px solid var(--border);
}

.main {
  font-weight: 800;
}

.sub {
  margin-top: 2px;
  font-size: 12px;
}

.empty {
  padding: 12px;
  text-align: center;
  font-size: 12px;
}

@media (max-width: 960px) {
  .thead {
    display: none;
  }
  .tr {
    grid-template-columns: 1fr;
  }
}
</style>
