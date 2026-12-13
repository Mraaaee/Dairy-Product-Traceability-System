<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useDataStore } from '../../stores/data'

const data = useDataStore()

const batchNo = ref('')
const temperature = ref<number | ''>('')
const humidity = ref<number | ''>('')
const errorMsg = ref('')

const recent = computed(() => data.warehouses.slice(0, 20))

function num(v: number | '') {
  return typeof v === 'number' ? v : Number.NaN
}

onMounted(async () => {
  try {
    await data.loadWarehouses()
  } catch {}
})

async function submit() {
  errorMsg.value = ''
  try {
    await data.addWarehouse({
      batchNo: batchNo.value,
      temperature: num(temperature.value),
      humidity: num(humidity.value),
    })
    batchNo.value = ''
    temperature.value = ''
    humidity.value = ''
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '提交失败'
  }
}
</script>

<template>
  <div class="grid">
    <section class="card panel">
      <div class="panel-title">仓储环境监测</div>
      <div class="muted panel-sub">温湿度异常将生成预警并通知管理员（演示：写入预警中心）</div>

      <div class="form">
        <label class="field full">
          <span class="label">批次号</span>
          <input v-model="batchNo" class="input" placeholder="例如：B20260204-ABCD" />
        </label>
        <label class="field">
          <span class="label">仓内温度（°C）</span>
          <input v-model.number="temperature" class="input" type="number" step="0.1" placeholder="建议 0~8" />
        </label>
        <label class="field">
          <span class="label">仓内湿度（%）</span>
          <input v-model.number="humidity" class="input" type="number" step="1" placeholder="建议 30~80" />
        </label>
        <div v-if="errorMsg" class="error full">{{ errorMsg }}</div>
        <button class="btn btn-primary full" type="button" @click="submit">提交监测</button>
      </div>
    </section>

    <section class="card panel">
      <div class="panel-title">最近记录</div>
      <div class="list">
        <div v-for="r in recent" :key="r.id" class="row">
          <div class="left">
            <div class="row-title">{{ r.batchNo }}</div>
            <div class="muted row-sub">温度：{{ r.temperature }}°C｜湿度：{{ r.humidity }}%</div>
          </div>
          <div class="right">
            <span
              class="badge"
              :class="r.temperature < 0 || r.temperature > 8 || r.humidity < 30 || r.humidity > 80 ? 'badge-danger' : 'badge-success'"
            >
              {{ r.temperature < 0 || r.temperature > 8 || r.humidity < 30 || r.humidity > 80 ? '异常' : '正常' }}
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
