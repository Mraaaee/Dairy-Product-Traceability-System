<script setup lang="ts">
import { ref } from 'vue'

const email = ref('')
const msg = ref('')
const errorMsg = ref('')

function submit() {
  msg.value = ''
  errorMsg.value = ''
  try {
    const v = email.value.trim()
    if (!v) throw new Error('请输入邮箱')
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v)) throw new Error('邮箱格式不正确')
    msg.value = '已发送重置链接到邮箱（演示：不实际发送）'
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '提交失败'
  }
}
</script>

<template>
  <div class="page">
    <div class="card box">
      <div class="title">忘记密码</div>
      <div class="muted sub">输入邮箱，获取重置链接（演示）</div>

      <div class="form">
        <label class="field">
          <span class="label">邮箱</span>
          <input v-model="email" class="input" placeholder="user@example.com" />
        </label>
        <div v-if="errorMsg" class="error">{{ errorMsg }}</div>
        <div v-if="msg" class="ok">{{ msg }}</div>
        <button class="btn btn-primary" type="button" @click="submit">发送重置链接</button>
        <RouterLink class="muted back" to="/login">返回登录</RouterLink>
      </div>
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

.back {
  font-size: 12px;
}
</style>

