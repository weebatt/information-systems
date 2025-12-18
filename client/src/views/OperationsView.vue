<template>
  <div style="max-width:1000px;margin:0 auto;display:grid;gap:1rem;">
    <h2>Special Operations</h2>

    <section class="card">
      <h3>Auth</h3>
      <div style="display:flex;gap:.5rem;align-items:center;flex-wrap:wrap;">
        <input v-model="authUser" placeholder="Username" />
        <input v-model="authPass" type="password" placeholder="Password" />
        <button @click="saveAuth">Apply</button>
        <button @click="quickAdmin">Admin</button>
        <button @click="quickUser">User</button>
        <span style="opacity:.8">Defaults: admin/admin or user/user (if server not configured).</span>
      </div>
    </section>

    <section class="card">
      <h3>Bulk Import (JSON)</h3>
      <div style="display:flex;gap:.5rem;align-items:center;">
        <input type="file" accept="application/json,.json" @change="onFile" />
        <button :disabled="!file" @click="doImport">Upload</button>
        <span v-if="importMsg">{{ importMsg }}</span>
      </div>
      <div v-if="importErrors && Object.keys(importErrors).length" style="margin-top:.5rem;">
        <strong>Import validation errors:</strong>
        <table class="table" style="margin-top:.25rem;">
          <thead><tr><th>Item #</th><th>Messages</th></tr></thead>
          <tbody>
            <tr v-for="(msgs, idx) in importErrors" :key="idx">
              <td>{{ idx }}</td>
              <td>{{ Array.isArray(msgs) ? msgs.join('; ') : msgs }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <div style="margin-top:.5rem;">
        <button @click="loadHistory">Refresh History</button>
      </div>
      <div v-if="history && history.length" style="overflow:auto;max-height:240px;margin-top:.5rem;">
        <table class="table">
          <thead>
            <tr><th>ID</th><th>User</th><th>Status</th><th>Created</th><th>Finished</th><th>Added</th><th>Error</th><th>Errors JSON</th><th>File</th></tr>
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
              <td style="max-width:280px;overflow:auto;white-space:pre;">{{ h.errorsJson }}</td>
              <td>
                <button :disabled="!h.fileKey" @click="downloadFile(h)">Download</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      
    </section>

    <section class="card">
      <h3>Count postalAddress.zipCode less than</h3>
      <div style="display:flex;gap:.5rem;align-items:center;">
        <input v-model="zip" placeholder="Zip" />
        <button @click="doCount">Run</button>
        <span v-if="count != null">Result: {{ count }}</span>
      </div>
    </section>

    <section class="card">
      <h3>Find organizations with fullName containing substring</h3>
      <div style="display:flex;gap:.5rem;align-items:center;">
        <input v-model="substr" placeholder="Substring" />
        <button @click="doFind">Search</button>
      </div>
      <div v-if="found && found.length" style="overflow:auto;">
        <table class="table">
          <thead>
            <tr>
              <th>ID</th><th>Name</th><th>Full Name</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="f in found" :key="f.id">
              <td>{{ f.id }}</td>
              <td>{{ f.name }}</td>
              <td>{{ f.fullName }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <section class="card">
      <h3>Unique ratings</h3>
      <button @click="doRatings">Get</button>
      <div v-if="ratings && ratings.length">{{ ratings.join(', ') }}</div>
    </section>

    <section class="card">
      <h3>Average employees for top 10 by turnover</h3>
      <button @click="doAvg">Compute</button>
      <div v-if="avg != null">Average: {{ avg }}</div>
    </section>

    <section class="card">
      <h3>Set postal addresses for top-2 organizations (by turnover)</h3>
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:1rem;margin:.5rem 0;">
        <fieldset>
          <legend>Top #1 Address</legend>
          <label>Street
            <input v-model="addr1.street" placeholder="Street" />
          </label>
          <label>Zip
            <input v-model="addr1.zipCode" placeholder="Zip (<=30 chars)" />
          </label>
        </fieldset>
        <fieldset>
          <legend>Top #2 Address</legend>
          <label>Street
            <input v-model="addr2.street" placeholder="Street" />
          </label>
          <label>Zip
            <input v-model="addr2.zipCode" placeholder="Zip (<=30 chars)" />
          </label>
        </fieldset>
      </div>
      <div style="display:flex;gap:.5rem;align-items:center;">
        <button @click="doSwapWith">Apply Addresses</button>
        <button @click="doSwap">Swap Existing (legacy)</button>
        <span v-if="swapMsg">{{ swapMsg }}</span>
      </div>
    </section>
  </div>
  
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import api from '../services/api'

export default {
  setup() {
    const router = useRouter()
    const zip = ref('')
    const count = ref(null)
    const substr = ref('')
    const found = ref([])
    const ratings = ref([])
    const avg = ref(null)
    const swapMsg = ref('')
    const addr1 = ref({ street: '', zipCode: '' })
    const addr2 = ref({ street: '', zipCode: '' })
    const file = ref(null)
    const importMsg = ref('')
    const importErrors = ref({})
    const history = ref([])
    const authUser = ref('')
    const authPass = ref('')

    const doCount = async () => { count.value = await api.countPostalZipLessThan(zip.value) }
    const doFind = async () => { found.value = await api.findFullNameContains(substr.value) }
    const doRatings = async () => { ratings.value = await api.uniqueRatings() }
    const doAvg = async () => { avg.value = await api.avgEmployeesTop10() }
    const doSwap = async () => {
      try {
        await api.swapAddressesTop2()
        swapMsg.value = 'Swap completed'
      } catch (e) {
        swapMsg.value = (e.response?.data?.error) || e.message || 'Swap failed'
      }
    }
    const doSwapWith = async () => {
      try {
        const res = await api.swapAddressesTop2With(addr1.value, addr2.value)
        const ids = (res && res.updatedIds) ? res.updatedIds.join(', ') : ''
        swapMsg.value = ids ? `Addresses applied to organizations: ${ids}` : 'Addresses applied to top-2'
      } catch (e) {
        swapMsg.value = (e.response?.data?.error) || e.message || 'Apply failed'
      }
    }

    const onFile = (e) => { file.value = e.target.files && e.target.files[0] }
    const doImport = async () => {
      importMsg.value = ''
      importErrors.value = {}
      try {
        const job = await api.importOrganizations(file.value)
        importMsg.value = `Import started (id=${job.id}, status=${job.status})`
        importErrors.value = {}
        await loadHistory()
      } catch (e) {
        importMsg.value = (e.response?.data?.error) || e.message || 'Import failed'
        if (e.response?.data?.errors) importErrors.value = e.response.data.errors
      }
    }
    const loadHistory = async () => { try { history.value = await api.listImports() } catch (e) { /* ignore */ } }
    const downloadFile = async (h) => {
      try {
        const { blob, filename } = await api.downloadImportFile(h.id)
        const url = URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = filename
        document.body.appendChild(a)
        a.click()
        a.remove()
        URL.revokeObjectURL(url)
      } catch (e) {
        alert((e.response?.data?.error) || e.message || 'Download failed')
      }
    }

    const saveAuth = async () => {
      try {
        const { setAuthBasic } = await import('../services/api.js')
        setAuthBasic(authUser.value, authPass.value, true)
        await loadHistory()
        // Try navigate if admin
        try {
          const me = await api.getMe()
          if (me && me.role === 'ADMIN') {
            router.push('/admin')
          }
        } catch (_) { /* ignore */ }
      } catch (e) { /* ignore */ }
    }
    const quickAdmin = async () => { authUser.value = 'admin'; authPass.value = 'admin'; await saveAuth() }
    const quickUser = async () => { authUser.value = 'user'; authPass.value = 'user'; await saveAuth() }

    return { zip, count, substr, found, ratings, avg, swapMsg, addr1, addr2, doCount, doFind, doRatings, doAvg, doSwap, doSwapWith, file, importMsg, importErrors, history, onFile, doImport, loadHistory, downloadFile, authUser, authPass, saveAuth, quickAdmin, quickUser }
  }
}
</script>
