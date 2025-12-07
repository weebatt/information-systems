<template>
  <div style="max-width:1000px;margin:0 auto;display:grid;gap:1rem;">
    <h2>Admin Console</h2>
    <section class="card">
      <h3>Import History</h3>
      <div style="margin:.5rem 0; display:flex; gap:.5rem; align-items:center;">
        <button @click="loadHistory">Refresh</button>
        <span v-if="error" style="color:#b91c1c;">{{ error }}</span>
      </div>
      <div v-if="history && history.length" style="overflow:auto;max-height:480px;">
        <table class="table">
          <thead>
            <tr><th>ID</th><th>User</th><th>Status</th><th>Created</th><th>Finished</th><th>Added</th><th>Error</th><th>Errors JSON</th></tr>
          </thead>
          <tbody>
            <tr v-for="h in history" :key="h.id">
              <td>{{ h.id }}</td>
              <td>{{ h.username }}</td>
              <td>{{ h.status }}</td>
              <td>{{ h.createdAt }}</td>
              <td>{{ h.finishedAt }}</td>
              <td>{{ h.itemsAdded }}</td>
              <td>{{ h.errorMessage }}</td>
              <td style="max-width:360px;white-space:pre;overflow:auto;">{{ h.errorsJson }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <p v-else>No import history available.</p>
    </section>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from '../services/api'

export default {
  setup() {
    const history = ref([])
    const error = ref('')
    const loadHistory = async () => {
      error.value = ''
      try {
        const data = await api.listImports()
        history.value = Array.isArray(data) ? data : (data ? [data] : [])
      } catch (e) { error.value = e.response?.data?.error || e.message }
    }
    onMounted(loadHistory)
    return { history, error, loadHistory }
  }
}
</script>
