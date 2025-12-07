<template>
  <div id="app">
    <header>
        <div style="display:flex;justify-content:space-between;align-items:center;gap:1rem;">
          <h1 style="margin:0;font-size:1.25rem;">Information System - Organizations</h1>
          <nav style="display:flex;gap:.5rem;align-items:center;">
            <router-link to="/" style="color:white;text-decoration:none;opacity:.9;">Organizations</router-link>
            <span style="opacity:.3;">|</span>
            <router-link to="/operations" style="color:white;text-decoration:none;opacity:.9;">Operations</router-link>
            <template v-if="isAdmin">
              <span style="opacity:.3;">|</span>
              <router-link to="/admin" style="color:white;text-decoration:none;opacity:.9;">Admin</router-link>
            </template>
          </nav>
        </div>
      </header>
    <main>
      <router-view />
    </main>
  </div>
</template>
<script>
import { ref, onMounted } from 'vue'
import { notifyAuthChanged } from './services/api'
import api from './services/api'

export default {
  setup() {
    const isAdmin = ref(false)
    const refreshMe = async () => {
      try { const me = await api.getMe(); isAdmin.value = me && me.role === 'ADMIN' } catch (_) { isAdmin.value = false }
    }
    onMounted(() => {
      refreshMe()
      if (typeof window !== 'undefined') {
        window.addEventListener('auth-changed', refreshMe)
      }
    })
    return { isAdmin }
  }
}
</script>

<style>
body { font-family: system-ui, -apple-system, 'Segoe UI', Roboto, 'Helvetica Neue', Arial; margin: 0; padding: 0; }
header { background: #0f172a; color: white; padding: 1rem; }
main { padding: 1rem; }
</style>
