<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="page">
    <div class="card box">
      <div class="title">无权限访问</div>
      <div class="muted sub">当前账号角色不允许访问该页面</div>
      <div class="actions">
        <button class="btn btn-primary" type="button" @click="router.push('/dashboard')">返回仪表板</button>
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
  text-align: center;
}

.title {
  font-size: 20px;
  font-weight: 800;
}

.sub {
  font-size: 12px;
  margin-top: 6px;
}

.actions {
  margin-top: 14px;
  display: flex;
  justify-content: center;
}
</style>

