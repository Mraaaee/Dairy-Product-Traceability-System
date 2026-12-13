<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useDataStore } from '../../stores/data'

const data = useDataStore()

const batchNo = ref('')
const receiverInfo = ref('')
const geoInfo = ref('')
const errorMsg = ref('')

const recent = computed(() => data.deliveries.slice(0, 20))

onMounted(async () => {
  try {
    await data.loadDeliveries()
  } catch {}
})

async function submit() {
  errorMsg.value = ''
  try {
    await data.addDelivery({
      batchNo: batchNo.value,
      receiverInfo: receiverInfo.value,
      geoInfo: geoInfo.value,
    })
    batchNo.value = ''
    receiverInfo.value = ''
    geoInfo.value = ''
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '提交失败'
  }
}
</script>

<template>
  <div class="grid">
    <section class="card panel">
      <div class="panel-title">配送信息更新</div>
      <div class="muted panel-sub">记录签收人信息与地理信息（演示：手动输入）</div>

      <div class="form">
        <label class="field full">
          <span class="label">批次号</span>
          <input v-model="batchNo" class="input" placeholder="例如：B20260204-ABCD" />
        </label>
        <label class="field full">
          <span class="label">签收人信息</span>
          <input v-model="receiverInfo" class="input" placeholder="例如：张三 / 138xxxx / 电子签名（可选）" />
        </label>
        <label class="field full">
          <span class="label">物品地理信息</span>
          <input v-model="geoInfo" class="input" placeholder="例如：上海市浦东新区 / 经度纬度（可选）" />
        </label>
        <div v-if="errorMsg" class="error full">{{ errorMsg }}</div>
        <button class="btn btn-primary full" type="button" @click="submit">提交更新</button>
      </div>
    </section>

    <section class="card panel">
      <div class="panel-title">最近更新</div>
      <div class="list">
        <div v-for="r in recent" :key="r.id" class="row">
          <div class="row-title">{{ r.batchNo }}</div>
          <div class="muted row-sub">签收：{{ r.receiverInfo }}｜位置：{{ r.geoInfo }}</div>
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
