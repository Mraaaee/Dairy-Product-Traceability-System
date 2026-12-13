<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useDataStore } from '../../stores/data'

const data = useDataStore()

const traceCode = ref('')
const coldChainTemp = ref<number | ''>('')
const vehicleInfo = ref('')
const errorMsg = ref('')

const recent = computed(() => data.transports.slice(0, 20))

function num(v: number | '') {
  return typeof v === 'number' ? v : Number.NaN
}

onMounted(async () => {
  try {
    await data.loadTransports()
  } catch {}
})

async function submit() {
  errorMsg.value = ''
  try {
    await data.addTransport({
      traceCode: traceCode.value,
      coldChainTemp: num(coldChainTemp.value),
      vehicleInfo: vehicleInfo.value,
    })
    traceCode.value = ''
    coldChainTemp.value = ''
    vehicleInfo.value = ''
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '提交失败'
  }
}
</script>

<template>
  <div class="grid">
    <section class="card panel">
      <div class="panel-title">运输批次记录</div>
      <div class="muted panel-sub">冷链温度异常将生成预警并通知管理员（演示：写入预警中心）</div>

      <div class="form">
        <label class="field">
          <span class="label">溯源码</span>
          <input v-model="traceCode" class="input" placeholder="从奶源登记复制" />
        </label>
        <label class="field">
          <span class="label">冷链温度（°C）</span>
          <input v-model.number="coldChainTemp" class="input" type="number" step="0.1" placeholder="建议 0~8" />
        </label>
        <label class="field full">
          <span class="label">运输车辆信息</span>
          <input v-model="vehicleInfo" class="input" placeholder="例如：车牌、司机、线路" />
        </label>
        <div v-if="errorMsg" class="error full">{{ errorMsg }}</div>
        <button class="btn btn-primary full" type="button" @click="submit">提交记录</button>
      </div>
    </section>

    <section class="card panel">
      <div class="panel-title">最近记录</div>
      <div class="list">
        <div v-for="r in recent" :key="r.id" class="row">
          <div class="left">
            <div class="row-title">{{ r.traceCode }}</div>
            <div class="muted row-sub">车辆：{{ r.vehicleInfo }}</div>
          </div>
          <div class="right">
            <span class="badge" :class="r.coldChainTemp < 0 || r.coldChainTemp > 8 ? 'badge-danger' : 'badge-success'">
              {{ r.coldChainTemp }}°C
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
  grid-template-columns: 1fr 1fr;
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
