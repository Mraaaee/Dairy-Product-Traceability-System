<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useDataStore } from '../../stores/data'

const data = useDataStore()
const router = useRouter()

const code = ref('')
const errorMsg = ref('')

const timeline = ref<Array<{ time: number; title: string; detail: string }>>([])
const relatedComplaints = ref<any[]>([])
const hasResult = computed(() => timeline.value.length > 0)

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

async function query() {
  errorMsg.value = ''
  const v = code.value.trim()
  if (!v) {
    errorMsg.value = '请输入溯源码或批次号'
    return
  }
  try {
    const res = await data.traceLifecycle(v)
    timeline.value = res.timeline
    relatedComplaints.value = (res.complaintList || []).slice(0, 20)
    if (timeline.value.length === 0) errorMsg.value = '未查到相关数据，可先在各环节录入演示数据'
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '查询失败'
  }
}

function goComplaint() {
  router.push({ name: 'consumer-complaint', query: { ref: code.value.trim() } })
}
</script>

<template>
  <div class="wrap">
    <section class="card panel">
      <div class="panel-title">溯源码溯源</div>
      <div class="muted panel-sub">输入溯源码或批次号，查看全生命周期信息（时间轴）</div>

      <div class="query">
        <input v-model="code" class="input" placeholder="输入溯源码或批次号" />
        <button class="btn btn-primary" type="button" @click="query">查询</button>
        <button class="btn" type="button" :disabled="!code.trim()" @click="goComplaint">我要投诉</button>
      </div>

      <div v-if="errorMsg" class="error">{{ errorMsg }}</div>

      <div v-if="hasResult" class="timeline">
        <div v-for="(e, idx) in timeline" :key="idx" class="node">
          <div class="dot"></div>
          <div class="body">
            <div class="row-top">
              <div class="title">{{ e.title }}</div>
              <div class="muted time">{{ formatTime(e.time) }}</div>
            </div>
            <div class="muted detail">{{ e.detail }}</div>
          </div>
        </div>
      </div>
    </section>

    <section class="card panel">
      <div class="panel-title">相关投诉</div>
      <div class="muted panel-sub">同一溯源码/批次号的投诉状态跟踪：待处理 → 处理中 → 已解决</div>
      <div class="list">
        <div v-for="c in relatedComplaints" :key="c.id" class="row">
          <div class="left">
            <div class="row-title">{{ c.content }}</div>
            <div class="muted row-sub">创建：{{ formatTime(c.createdAt) }}｜更新：{{ formatTime(c.updatedAt) }}</div>
          </div>
          <div class="right">
            <span class="badge" :class="c.status === '已解决' ? 'badge-success' : c.status === '待处理' ? 'badge-danger' : ''">
              {{ c.status }}
            </span>
          </div>
        </div>
        <div v-if="relatedComplaints.length === 0" class="muted empty">暂无投诉记录</div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.wrap {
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

.query {
  margin-top: 12px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  align-items: center;
}

.query .input {
  flex: 1;
  min-width: 240px;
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

.timeline {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.node {
  display: grid;
  grid-template-columns: 16px 1fr;
  gap: 12px;
}

.dot {
  width: 12px;
  height: 12px;
  border-radius: 999px;
  background: var(--primary);
  margin-top: 8px;
}

.body {
  padding: 12px;
  border-radius: 12px;
  border: 1px solid var(--border);
  background: var(--surface);
}

.row-top {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  align-items: baseline;
}

.title {
  font-weight: 800;
}

.time {
  font-size: 12px;
}

.detail {
  margin-top: 6px;
  font-size: 12px;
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
</style>
