<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useDataStore } from '../../stores/data'

const data = useDataStore()

const batchNo = ref('')
const shelfLocation = ref('')
const promotion = ref('')
const errorMsg = ref('')

const recent = computed(() => data.salesLinks.slice(0, 20))

onMounted(async () => {
  try {
    await data.loadSalesLinks()
  } catch {}
})

async function submit() {
  errorMsg.value = ''
  try {
    await data.addSales({
      batchNo: batchNo.value,
      shelfLocation: shelfLocation.value,
      promotion: promotion.value,
    })
    batchNo.value = ''
    shelfLocation.value = ''
    promotion.value = ''
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '提交失败'
  }
}
</script>

<template>
  <div class="grid">
    <section class="card panel">
      <div class="panel-title">商品信息关联</div>
      <div class="muted panel-sub">将批次号与超市货架位置、促销活动关联（演示：手动输入）</div>

      <div class="form">
        <label class="field full">
          <span class="label">批次号</span>
          <input v-model="batchNo" class="input" placeholder="例如：B20260204-ABCD" />
        </label>
        <label class="field">
          <span class="label">货架位置</span>
          <input v-model="shelfLocation" class="input" placeholder="例如：A区-2排-3层" />
        </label>
        <label class="field">
          <span class="label">促销活动（可选）</span>
          <input v-model="promotion" class="input" placeholder="例如：满 99 减 20" />
        </label>
        <div v-if="errorMsg" class="error full">{{ errorMsg }}</div>
        <button class="btn btn-primary full" type="button" @click="submit">保存关联</button>
      </div>
    </section>

    <section class="card panel">
      <div class="panel-title">最近关联</div>
      <div class="list">
        <div v-for="r in recent" :key="r.id" class="row">
          <div class="row-title">{{ r.batchNo }}</div>
          <div class="muted row-sub">位置：{{ r.shelfLocation }}｜促销：{{ r.promotion || '-' }}</div>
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
  .form {
    grid-template-columns: 1fr;
  }
}
</style>
