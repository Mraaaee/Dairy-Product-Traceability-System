<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useDataStore } from '../../stores/data'

const data = useDataStore()

const cowId = ref('')
const farmId = ref('FARM01')
const milkingTime = ref('')
const fat = ref<number | ''>('')
const protein = ref<number | ''>('')
const bacteria = ref<number | ''>('')
const qualified = ref(true)
const errorMsg = ref('')
const lastTrace = ref('')

const recent = computed(() => data.milkSources.slice(0, 20))

function num(v: number | '') {
  return typeof v === 'number' ? v : Number.NaN
}

async function copy(v: string) {
  try {
    await navigator.clipboard.writeText(v)
  } catch {}
}

function reset() {
  cowId.value = ''
  milkingTime.value = ''
  fat.value = ''
  protein.value = ''
  bacteria.value = ''
  qualified.value = true
}

onMounted(async () => {
  try {
    await data.loadMilkSources()
  } catch {}
})

async function submit() {
  errorMsg.value = ''
  lastTrace.value = ''
  try {
    const record = await data.addMilkSource({
      cowId: cowId.value,
      farmId: farmId.value,
      milkingTime: milkingTime.value,
      fat: num(fat.value),
      protein: num(protein.value),
      bacteria: num(bacteria.value),
      qualified: qualified.value,
    })
    lastTrace.value = record.traceCode
    reset()
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '提交失败'
  }
}
</script>

<template>
  <div class="grid">
    <section class="card panel">
      <div class="panel-title">奶源信息登记</div>
      <div class="muted panel-sub">生成唯一溯源码，原奶不合格将被标记并禁止进入加工环节</div>

      <div class="form">
        <label class="field">
          <span class="label">牧场编号</span>
          <input v-model="farmId" class="input" placeholder="例如：FARM01" />
        </label>
        <label class="field">
          <span class="label">奶牛编号</span>
          <input v-model="cowId" class="input" placeholder="例如：COW-0001" />
        </label>
        <label class="field">
          <span class="label">挤奶时间</span>
          <input v-model="milkingTime" class="input" type="datetime-local" />
        </label>
        <label class="field">
          <span class="label">原奶检测数据（脂肪）</span>
          <input v-model.number="fat" class="input" type="number" step="0.01" placeholder="例如：3.2" />
        </label>
        <label class="field">
          <span class="label">原奶检测数据（蛋白）</span>
          <input v-model.number="protein" class="input" type="number" step="0.01" placeholder="例如：3.0" />
        </label>
        <label class="field">
          <span class="label">原奶检测数据（菌落数）</span>
          <input v-model.number="bacteria" class="input" type="number" step="1" placeholder="例如：18000" />
        </label>
        <label class="field">
          <span class="label">检测结果</span>
          <select v-model="qualified" class="select">
            <option :value="true">合格</option>
            <option :value="false">不合格</option>
          </select>
        </label>

        <div v-if="errorMsg" class="error">{{ errorMsg }}</div>
        <div v-if="lastTrace" class="ok">
          <div>已生成溯源码：<span class="mono">{{ lastTrace }}</span></div>
          <button class="btn" type="button" @click="copy(lastTrace)">复制</button>
        </div>

        <button class="btn btn-primary" type="button" @click="submit">提交登记</button>
      </div>
    </section>

    <section class="card panel">
      <div class="panel-title">最近登记</div>
      <div class="list">
        <div v-for="r in recent" :key="r.id" class="row">
          <div class="left">
            <div class="row-title">
              <span class="mono">{{ r.traceCode }}</span>
            </div>
            <div class="muted row-sub">奶牛：{{ r.cowId }}｜牧场：{{ r.farmId }}｜挤奶：{{ r.milkingTime || '-' }}</div>
          </div>
          <div class="right">
            <span class="badge" :class="r.qualified ? 'badge-success' : 'badge-danger'">{{ r.qualified ? '合格' : '不合格' }}</span>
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
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.label {
  font-size: 12px;
  color: var(--muted);
}

.error {
  grid-column: 1 / -1;
  border: 1px solid rgba(220, 38, 38, 0.35);
  background: rgba(220, 38, 38, 0.08);
  color: var(--danger);
  padding: 10px 12px;
  border-radius: 10px;
  font-size: 13px;
}

.ok {
  grid-column: 1 / -1;
  border: 1px solid rgba(22, 163, 74, 0.35);
  background: rgba(22, 163, 74, 0.08);
  color: var(--success);
  padding: 10px 12px;
  border-radius: 10px;
  font-size: 13px;
  display: flex;
  justify-content: space-between;
  gap: 10px;
  align-items: center;
}

.mono {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, 'Liberation Mono', 'Courier New', monospace;
}

button.btn.btn-primary {
  grid-column: 1 / -1;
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
  .form {
    grid-template-columns: 1fr;
  }
}
</style>
