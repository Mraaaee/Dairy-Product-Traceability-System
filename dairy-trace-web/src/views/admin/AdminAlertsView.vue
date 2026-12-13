<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useDataStore } from '../../stores/data'

const data = useDataStore()
const errorMsg = ref('')

const items = computed(() => {
  const unresolved = data.alerts.filter((a) => !a.resolved)
  const resolved = data.alerts.filter((a) => a.resolved)
  return [...unresolved, ...resolved].slice(0, 50)
})

onMounted(async () => {
  try {
    await data.loadAlerts()
  } catch {}
})

function formatTime(t: number) {
  const d = new Date(t)
  if (Number.isNaN(d.getTime())) return '-'
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${day} ${h}:${min}`
}

async function resolve(id: string) {
  errorMsg.value = ''
  try {
    await data.resolveAlert(id)
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '处理失败'
  }
}
</script>

<template>
  <div class="card panel">
    <div class="panel-title">预警中心</div>
    <div class="muted panel-sub">异常类型：原奶不合格 / 运输温度异常 / 仓储环境异常</div>

    <div v-if="errorMsg" class="error">{{ errorMsg }}</div>

    <div class="list">
      <div v-for="a in items" :key="a.id" class="row">
        <div class="left">
          <div class="row-top">
            <div class="row-title">{{ a.type }}</div>
            <span class="badge" :class="a.resolved ? 'badge-success' : 'badge-danger'">{{ a.resolved ? '已处理' : '未处理' }}</span>
          </div>
          <div class="muted row-sub">关联：{{ a.ref }}</div>
          <div class="muted row-sub">{{ a.message }}</div>
          <div class="muted row-sub">时间：{{ formatTime(a.createdAt) }}</div>
        </div>
        <div class="right">
          <button class="btn btn-primary" type="button" :disabled="a.resolved" @click="resolve(a.id)">标记已处理</button>
        </div>
      </div>
      <div v-if="items.length === 0" class="muted empty">暂无预警</div>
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

.error {
  margin-top: 10px;
  border: 1px solid rgba(220, 38, 38, 0.35);
  background: rgba(220, 38, 38, 0.08);
  color: var(--danger);
  padding: 10px 12px;
  border-radius: 10px;
  font-size: 13px;
}

.list {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.row {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  padding: 12px;
  border-radius: 12px;
  border: 1px solid var(--border);
  background: var(--surface);
}

.row-top {
  display: flex;
  align-items: center;
  gap: 10px;
}

.row-title {
  font-weight: 800;
}

.row-sub {
  margin-top: 4px;
  font-size: 12px;
}

.right {
  display: flex;
  align-items: center;
}

.empty {
  padding: 12px;
  text-align: center;
  font-size: 12px;
}

@media (max-width: 960px) {
  .row {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
