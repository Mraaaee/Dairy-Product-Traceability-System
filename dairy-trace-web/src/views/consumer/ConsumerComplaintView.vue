<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useDataStore } from '../../stores/data'

const data = useDataStore()
const route = useRoute()

const traceOrBatch = ref('')
const content = ref('')
const errorMsg = ref('')
const okMsg = ref('')
const recent = ref<any[]>([])

watch(
  () => route.query.ref,
  () => {
    const v = route.query.ref
    if (typeof v === 'string') traceOrBatch.value = v
  },
  { immediate: true },
)

watch(
  () => traceOrBatch.value.trim(),
  async (v) => {
    if (!v) {
      recent.value = []
      return
    }
    try {
      recent.value = (await data.listComplaintsByRef(v)).slice(0, 20)
    } catch {}
  },
  { immediate: true },
)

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

async function submit() {
  errorMsg.value = ''
  okMsg.value = ''
  try {
    await data.createComplaint({ traceOrBatch: traceOrBatch.value, content: content.value })
    okMsg.value = '投诉已提交，管理员将跟进处理'
    content.value = ''
    const v = traceOrBatch.value.trim()
    if (v) recent.value = (await data.listComplaintsByRef(v)).slice(0, 20)
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '提交失败'
  }
}
</script>

<template>
  <div class="grid">
    <section class="card panel">
      <div class="panel-title">质量问题投诉</div>
      <div class="muted panel-sub">提交投诉后可在溯源页或此页查看处理状态</div>

      <div class="form">
        <label class="field full">
          <span class="label">溯源码/批次号</span>
          <input v-model="traceOrBatch" class="input" placeholder="例如：FARM01-202601011230-ABCD 或 B20260204-ABCD" />
        </label>
        <label class="field full">
          <span class="label">投诉内容</span>
          <textarea v-model="content" class="textarea" rows="4" placeholder="请描述质量问题"></textarea>
        </label>
        <div v-if="errorMsg" class="error full">{{ errorMsg }}</div>
        <div v-if="okMsg" class="ok full">{{ okMsg }}</div>
        <button class="btn btn-primary full" type="button" @click="submit">提交投诉</button>
      </div>
    </section>

    <section class="card panel">
      <div class="panel-title">最近投诉</div>
      <div class="list">
        <div v-for="c in recent" :key="c.id" class="row">
          <div class="left">
            <div class="row-title">{{ c.traceOrBatch }}</div>
            <div class="muted row-sub">{{ c.content }}</div>
            <div class="muted row-sub">创建：{{ formatTime(c.createdAt) }}｜更新：{{ formatTime(c.updatedAt) }}</div>
          </div>
          <div class="right">
            <span class="badge" :class="c.status === '已解决' ? 'badge-success' : c.status === '待处理' ? 'badge-danger' : ''">
              {{ c.status }}
            </span>
          </div>
        </div>
        <div v-if="recent.length === 0" class="muted empty">暂无数据</div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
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

.form {
  margin-top: 12px;
  display: grid;
  grid-template-columns: 1fr;
  gap: 10px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.field.full {
  grid-column: 1 / -1;
}

.label {
  font-size: 12px;
  color: var(--muted);
}

.error {
  border: 1px solid rgba(220, 38, 38, 0.35);
  background: rgba(220, 38, 38, 0.08);
  color: var(--danger);
  padding: 10px 12px;
  border-radius: 10px;
  font-size: 13px;
}

.ok {
  border: 1px solid rgba(22, 163, 74, 0.35);
  background: rgba(22, 163, 74, 0.08);
  color: var(--success);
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

.empty {
  padding: 12px;
  text-align: center;
  font-size: 12px;
}

@media (max-width: 1100px) {
  .grid {
    grid-template-columns: 1fr;
  }
}
</style>
