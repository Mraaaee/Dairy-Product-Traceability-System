<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useDataStore } from '../../stores/data'
import type { ComplaintStatus } from '../../types'

const data = useDataStore()
const errorMsg = ref('')

const items = computed(() => data.complaints)

onMounted(async () => {
  try {
    await data.loadComplaints()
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

async function setStatus(id: string, status: ComplaintStatus) {
  errorMsg.value = ''
  try {
    await data.updateComplaintStatus(id, status)
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '更新失败'
  }
}
</script>

<template>
  <div class="card panel">
    <div class="panel-title">投诉处理</div>
    <div class="muted panel-sub">状态跟踪：待处理 → 处理中 → 已解决</div>

    <div v-if="errorMsg" class="error">{{ errorMsg }}</div>

    <div class="list">
      <div v-for="c in items" :key="c.id" class="row">
        <div class="left">
          <div class="row-title">{{ c.traceOrBatch }}</div>
          <div class="muted row-sub">{{ c.content }}</div>
          <div class="muted row-sub">创建：{{ formatTime(c.createdAt) }}｜更新：{{ formatTime(c.updatedAt) }}</div>
        </div>
        <div class="right">
          <select class="select" :value="c.status" @change="setStatus(c.id, ($event.target as HTMLSelectElement).value as ComplaintStatus)">
            <option value="待处理">待处理</option>
            <option value="处理中">处理中</option>
            <option value="已解决">已解决</option>
          </select>
        </div>
      </div>
      <div v-if="items.length === 0" class="muted empty">暂无投诉</div>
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

.select {
  min-width: 110px;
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
