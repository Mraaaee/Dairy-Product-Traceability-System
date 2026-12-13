<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useDataStore } from '../../stores/data'

const data = useDataStore()

const batchId = ref('')
const reportName = ref('')
const microbeIndex = ref('')
const nutritionIndex = ref('')
const errorMsg = ref('')
const okMsg = ref('')

const batches = computed(() => data.processingBatches)
const selected = computed(() => batches.value.find((b) => b.id === batchId.value) ?? null)

watch(
  () => selected.value?.id,
  () => {
    const s = selected.value
    if (!s) return
    microbeIndex.value = s.microbeIndex
    nutritionIndex.value = s.nutritionIndex
    reportName.value = s.reportName ?? ''
    okMsg.value = ''
    errorMsg.value = ''
  },
)

watch(
  () => batches.value.length,
  () => {
    if (!batchId.value && batches.value[0]) batchId.value = batches.value[0].id
  },
  { immediate: true },
)

onMounted(async () => {
  try {
    await data.loadProcessing()
  } catch {}
})

function onPickFile(evt: Event) {
  const input = evt.target as HTMLInputElement
  const f = input.files?.[0]
  reportName.value = f?.name ?? ''
}

function simulateOcr() {
  if (!reportName.value) return
  microbeIndex.value = microbeIndex.value || '菌落总数：合格'
  nutritionIndex.value = nutritionIndex.value || '蛋白：合格，脂肪：合格'
}

async function submit() {
  okMsg.value = ''
  errorMsg.value = ''
  try {
    if (!selected.value) throw new Error('请选择批次')
    if (!reportName.value.trim()) throw new Error('请上传质检报告')
    await data.uploadProcessingReport({
      batchId: selected.value.id,
      reportName: reportName.value,
      microbeIndex: microbeIndex.value,
      nutritionIndex: nutritionIndex.value,
    })
    okMsg.value = '已更新质检信息'
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '提交失败'
  }
}
</script>

<template>
  <div class="grid">
    <section class="card panel">
      <div class="panel-title">质检报告上传</div>
      <div class="muted panel-sub">支持 PDF/JPG/PNG（演示：仅记录文件名，可模拟 OCR 识别关键指标）</div>

      <div class="form">
        <label class="field full">
          <span class="label">选择批次</span>
          <select v-model="batchId" class="select">
            <option v-for="b in batches" :key="b.id" :value="b.id">{{ b.batchNo }}</option>
          </select>
        </label>

        <div class="field full">
          <span class="label">上传报告</span>
          <input class="input" type="file" accept=".pdf,.jpg,.png" @change="onPickFile" />
          <div v-if="reportName" class="muted hint">已选择：{{ reportName }}</div>
          <button class="btn" type="button" :disabled="!reportName" @click="simulateOcr">模拟 OCR 识别</button>
        </div>

        <label class="field">
          <span class="label">微生物指标</span>
          <input v-model="microbeIndex" class="input" placeholder="可选" />
        </label>
        <label class="field">
          <span class="label">营养成分</span>
          <input v-model="nutritionIndex" class="input" placeholder="可选" />
        </label>

        <div v-if="errorMsg" class="error full">{{ errorMsg }}</div>
        <div v-if="okMsg" class="ok full">{{ okMsg }}</div>
        <button class="btn btn-primary full" type="button" @click="submit">保存</button>
      </div>
    </section>

    <section class="card panel">
      <div class="panel-title">批次质检状态</div>
      <div class="list">
        <div v-for="b in batches.slice(0, 20)" :key="b.id" class="row-item">
          <div class="row-top">
            <div class="row-title">{{ b.batchNo }}</div>
            <span class="badge" :class="b.reportName ? 'badge-success' : ''">{{ b.reportName ? '已上传' : '未上传' }}</span>
          </div>
          <div class="muted row-sub">报告：{{ b.reportName || '-' }}</div>
        </div>
        <div v-if="batches.length === 0" class="muted empty">暂无批次数据，请先录入加工批次</div>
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

.hint {
  font-size: 12px;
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
