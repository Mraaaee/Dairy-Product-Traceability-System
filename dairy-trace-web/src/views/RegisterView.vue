<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import type { Role } from '../types'

const auth = useAuthStore()
const router = useRouter()

const step = ref<1 | 2 | 3>(1)
const email = ref('')
const phone = ref('')
const password = ref('')
const password2 = ref('')
const agreed = ref(false)
const role = ref<Role>('consumer')
const enterpriseName = ref('')
const licenseName = ref('')
const errorMsg = ref('')

const roleOptions: Array<{ key: Role; label: string; desc: string }> = [
  { key: 'farm', label: '牧场', desc: '奶源信息登记、运输批次记录' },
  { key: 'factory', label: '加工厂', desc: '生产加工记录、质检报告上传' },
  { key: 'logistics', label: '物流商', desc: '仓储环境监测、配送信息更新' },
  { key: 'sales', label: '销售商', desc: '商品信息关联、促销与货架管理' },
  { key: 'consumer', label: '消费者', desc: '溯源码溯源、质量问题投诉' },
]

const passwordStrength = computed(() => {
  const v = password.value
  let score = 0
  if (v.length >= 6) score += 1
  if (/[A-Z]/.test(v) || /[a-z]/.test(v)) score += 1
  if (/\d/.test(v)) score += 1
  if (/[^A-Za-z0-9]/.test(v)) score += 1
  if (score <= 1) return { text: '弱', level: 1 }
  if (score <= 3) return { text: '中', level: 2 }
  return { text: '强', level: 3 }
})

function goNext() {
  errorMsg.value = ''
  try {
    if (step.value === 1) {
      if (!email.value.trim()) throw new Error('请输入邮箱')
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value.trim())) throw new Error('邮箱格式不正确')
      if (!password.value || password.value.length < 6) throw new Error('密码至少 6 位')
      if (password.value !== password2.value) throw new Error('两次密码不一致')
      if (!agreed.value) throw new Error('请先勾选用户协议')
      step.value = 2
      return
    }
    if (step.value === 2) {
      if (role.value === 'consumer') {
        onSubmit()
        return
      }
      step.value = 3
      return
    }
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '校验失败'
  }
}

function goBack() {
  errorMsg.value = ''
  if (step.value === 2) step.value = 1
  else if (step.value === 3) step.value = 2
}

function onPickLicense(evt: Event) {
  const input = evt.target as HTMLInputElement
  const f = input.files?.[0]
  licenseName.value = f?.name ?? ''
}

async function onSubmit() {
  errorMsg.value = ''
  try {
    if (role.value !== 'consumer' && !enterpriseName.value.trim()) throw new Error('请输入企业名称')
    await auth.register({
      email: email.value,
      phone: phone.value || undefined,
      password: password.value,
      role: role.value,
      enterpriseName: enterpriseName.value || undefined,
      licenseName: licenseName.value || undefined,
    })
    await auth.login({ identifier: email.value, password: password.value })
    await router.push('/dashboard')
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '注册失败'
  }
}
</script>

<template>
  <div class="page">
    <div class="card box">
      <div class="head">
        <div>
          <div class="title">注册账号</div>
          <div class="muted sub">邮箱验证 → 角色选择 → 信息完善</div>
        </div>
        <RouterLink class="muted" to="/login">返回登录</RouterLink>
      </div>

      <div class="steps">
        <div class="step" :class="{ on: step === 1 }">1 账户信息</div>
        <div class="step" :class="{ on: step === 2 }">2 角色选择</div>
        <div class="step" :class="{ on: step === 3 }">3 企业信息</div>
      </div>

      <form class="form" @submit.prevent="goNext">
        <template v-if="step === 1">
          <label class="field">
            <span class="label">邮箱</span>
            <input v-model="email" class="input" placeholder="user@example.com" autocomplete="email" />
          </label>
          <label class="field">
            <span class="label">手机号（可选）</span>
            <input v-model="phone" class="input" placeholder="可不填" autocomplete="tel" />
          </label>
          <label class="field">
            <span class="label">密码</span>
            <input v-model="password" class="input" type="password" placeholder="至少 6 位" autocomplete="new-password" />
            <div class="muted hint">密码强度：{{ passwordStrength.text }}</div>
          </label>
          <label class="field">
            <span class="label">确认密码</span>
            <input v-model="password2" class="input" type="password" placeholder="再次输入密码" autocomplete="new-password" />
          </label>
          <label class="agree">
            <input v-model="agreed" type="checkbox" />
            <span>我已阅读并同意用户协议</span>
          </label>
        </template>

        <template v-else-if="step === 2">
          <div class="roles">
            <button
              v-for="r in roleOptions"
              :key="r.key"
              type="button"
              class="role card"
              :class="{ active: role === r.key }"
              @click="role = r.key"
            >
              <div class="role-title">{{ r.label }}</div>
              <div class="muted role-desc">{{ r.desc }}</div>
            </button>
          </div>
        </template>

        <template v-else>
          <label class="field">
            <span class="label">企业名称</span>
            <input v-model="enterpriseName" class="input" placeholder="例如：某某乳业有限公司" />
          </label>
          <div class="field">
            <span class="label">营业执照上传（示例）</span>
            <input class="input" type="file" accept=".jpg,.png,.pdf" @change="onPickLicense" />
            <div v-if="licenseName" class="muted hint">已选择：{{ licenseName }}</div>
          </div>
        </template>

        <div v-if="errorMsg" class="error">{{ errorMsg }}</div>

        <div class="actions">
          <button v-if="step !== 1" class="btn" type="button" @click="goBack">上一步</button>
          <button v-if="step !== 3" class="btn btn-primary" type="submit">{{ step === 2 && role === 'consumer' ? '完成注册' : '下一步' }}</button>
          <button v-else class="btn btn-primary" type="button" @click="onSubmit">完成注册</button>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.page {
  min-height: 100%;
  display: grid;
  place-items: center;
  padding: 24px;
  box-sizing: border-box;
}

.box {
  width: 100%;
  max-width: 720px;
  padding: 18px;
}

.head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: flex-start;
}

.title {
  font-size: 20px;
  font-weight: 800;
}

.sub {
  font-size: 12px;
  margin-top: 4px;
}

.steps {
  margin-top: 12px;
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 8px;
}

.step {
  padding: 10px 12px;
  border-radius: 12px;
  border: 1px solid var(--border);
  background: var(--surface-2);
  color: var(--muted);
  font-size: 12px;
}

.step.on {
  color: var(--text);
  background: var(--surface);
}

.form {
  margin-top: 14px;
  display: flex;
  flex-direction: column;
  gap: 12px;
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

.hint {
  font-size: 12px;
}

.agree {
  display: inline-flex;
  gap: 8px;
  align-items: center;
  font-size: 12px;
  color: var(--muted);
}

.roles {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.role {
  text-align: left;
  padding: 14px;
  cursor: pointer;
  border: 1px solid var(--border);
  background: var(--surface);
}

.role.active {
  border-color: rgba(37, 99, 235, 0.5);
  box-shadow: 0 0 0 4px rgba(37, 99, 235, 0.12);
}

.role-title {
  font-weight: 800;
}

.role-desc {
  margin-top: 4px;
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

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 720px) {
  .roles {
    grid-template-columns: 1fr;
  }
}
</style>
