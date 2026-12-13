<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useDataStore } from '../../stores/data'

const data = useDataStore()

const batchNo = ref('')
const traceCodesInput = ref('')
const additives = ref('')
const microbeIndex = ref('')
const nutritionIndex = ref('')
const errorMsg = ref('')

const recent = computed(() => data.processingBatches.slice(0, 20))

function parseTraceCodes(v: string) {
  return v
    .split(/[\n,，\s]+/g)
    .map((x) => x.trim())
    .filter(Boolean)
}

function ensureBatchNo() {
  if (!batchNo.value.trim()) batchNo.value = data.createBatchNo()
}

watch(
  () => data.processingBatches.length,
  () => {
    if (!batchNo.value.trim()) ensureBatchNo()
  },
  { immediate: true },
)

onMounted(async () => {
  try {
    await data.loadProcessing()
  } catch {}
})

async function submit() {
  errorMsg.value = ''
  try {
    const traceCodes = parseTraceCodes(traceCodesInput.value)
    await data.addProcessing({
      batchNo: batchNo.value,
      traceCodes,
      additives: additives.value,
      microbeIndex: microbeIndex.value,
      nutritionIndex: nutritionIndex.value,
    })
    batchNo.value = data.createBatchNo()
    traceCodesInput.value = ''
    additives.value = ''
    microbeIndex.value = ''
    nutritionIndex.value = ''
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '提交失败'
  }
}
</script>

<template>
  <div class="grid">
    <section class="card panel">
      <div class="panel-title">生产加工记录</div>
      <div class="muted panel-sub">可关联多个溯源码（批次合并），原奶不合格将禁止进入加工环节</div>

      <div class="form">
        <label class="field">
          <span class="label">批次号</span>
          <div class="row">
            <input v-model="batchNo" class="input" placeholder="自动生成或手工输入" />
            <button class="btn" type="button" @click="batchNo = data.createBatchNo()">生成</button>
          </div>
        </label>
        <label class="field full">
          <span class="label">关联溯源码（多条用换行/逗号分隔）</span>
          <textarea v-model="traceCodesInput" class="textarea" rows="4" placeholder="例如：FARM01-202601011230-ABCD"></textarea>
        </label>
        <label class="field full">
          <span class="label">添加剂使用</span>
          <input v-model="additives" class="input" placeholder="例如：稳定剂、维生素等（可选）" />
        </label>
        <label class="field">
          <span class="label">微生物指标</span>
          <input v-model="microbeIndex" class="input" placeholder="可选" />
        </label>
        <label class="field">
          <span class="label">营养成分</span>
          <input v-model="nutritionIndex" class="input" placeholder="可选" />
        </label>

        <div v-if="errorMsg" class="error full">{{ errorMsg }}</div>
        <button class="btn btn-primary full" type="button" @click="submit">提交批次</button>
      </div>
    </section>

    <section class="card panel">
      <div class="panel-title">最近批次</div>
      <div class="list">
        <div v-for="b in recent" :key="b.id" class="row-item">
          <div class="row-top">
            <div class="row-title">{{ b.batchNo }}</div>
            <span class="badge">{{ b.traceCodes.length }} 条溯源码</span>
          </div>
          <div class="muted row-sub">
            添加剂：{{ b.additives || '-' }}｜微生物：{{ b.microbeIndex || '-' }}｜营养：{{ b.nutritionIndex || '-' }}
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

.row {
  display: flex;
  gap: 10px;
  align-items: center;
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

.row-item {
  padding: 12px;
  border-radius: 12px;
  border: 1px solid var(--border);
  background: var(--surface);
}

.row-top {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  align-items: center;
}

.row-title {
  font-weight: 800;
}

.row-sub {
  margin-top: 6px;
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
