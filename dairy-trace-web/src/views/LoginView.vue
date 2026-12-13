<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useThemeStore } from '../stores/theme'

function randCaptcha() {
  return Math.random().toString(36).slice(2, 6).toUpperCase()
}

const auth = useAuthStore()
const theme = useThemeStore()
const router = useRouter()
const route = useRoute()

const identifier = ref('')
const password = ref('')
const remember = ref(true)
const captcha = ref('')
const captchaInput = ref('')
const errorMsg = ref('')

function refreshCaptcha() {
  captcha.value = randCaptcha()
  captchaInput.value = ''
}

refreshCaptcha()

const redirectTo = computed(() => {
  const q = route.query.redirect
  return typeof q === 'string' ? q : '/dashboard'
})

async function onSubmit() {
  errorMsg.value = ''
  try {
    if (!captchaInput.value.trim()) throw new Error('请输入图形验证码')
    if (captchaInput.value.trim().toUpperCase() !== captcha.value) throw new Error('图形验证码错误')
    await auth.login({ identifier: identifier.value, password: password.value })
    await router.push(redirectTo.value)
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '登录失败'
    refreshCaptcha()
  }
}
</script>

<template>
  <div class="page">
    <div class="card box">
      <div class="head">
        <div>
          <div class="title">乳制品溯源系统</div>
          <div class="muted sub">邮箱/手机号 + 密码登录</div>
        </div>
        <button class="btn" type="button" @click="theme.toggle">{{ theme.mode === 'dark' ? '浅色' : '暗色' }}</button>
      </div>

      <form class="form" @submit.prevent="onSubmit">
        <label class="field">
          <span class="label">邮箱/手机号</span>
          <input v-model="identifier" class="input" placeholder="例如：user@example.com" autocomplete="username" />
        </label>

        <label class="field">
          <span class="label">密码</span>
          <input v-model="password" class="input" type="password" placeholder="请输入密码" autocomplete="current-password" />
        </label>

        <div class="field">
          <div class="label-row">
            <span class="label">图形验证码</span>
            <button class="btn link" type="button" @click="refreshCaptcha">换一张</button>
          </div>
          <div class="captcha-row">
            <input v-model="captchaInput" class="input" placeholder="输入验证码" />
            <div class="captcha">{{ captcha }}</div>
          </div>
        </div>

        <div class="row">
          <label class="remember">
            <input v-model="remember" type="checkbox" />
            <span>记住登录状态（7天有效）</span>
          </label>
          <RouterLink to="/forgot" class="muted">忘记密码</RouterLink>
        </div>

        <div v-if="errorMsg" class="error">{{ errorMsg }}</div>

        <button class="btn btn-primary submit" type="submit">登录</button>

        <div class="row bottom">
          <RouterLink to="/register">没有账号？去注册</RouterLink>
          <span class="muted">管理员：admin@demo.com / admin123</span>
        </div>

        <div class="third">
          <button class="btn" type="button" disabled>微信登录（扩展）</button>
          <button class="btn" type="button" disabled>钉钉登录（扩展）</button>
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
  max-width: 520px;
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

.label-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.link {
  padding: 6px 10px;
}

.captcha-row {
  display: grid;
  grid-template-columns: 1fr 140px;
  gap: 10px;
  align-items: center;
}

.captcha {
  height: 42px;
  display: grid;
  place-items: center;
  border-radius: 10px;
  border: 1px dashed var(--border);
  background: var(--surface-2);
  letter-spacing: 6px;
  font-weight: 800;
}

.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.remember {
  display: inline-flex;
  align-items: center;
  gap: 8px;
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

.submit {
  width: 100%;
  padding: 12px;
  font-weight: 700;
}

.bottom {
  font-size: 12px;
}

.third {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}
</style>
