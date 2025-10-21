<template>
  <div style="max-width:1000px;margin:0 auto;display:grid;gap:1rem;">
    <h2>Special Operations</h2>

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
import api from '../services/api'

export default {
  setup() {
    const zip = ref('')
    const count = ref(null)
    const substr = ref('')
    const found = ref([])
    const ratings = ref([])
    const avg = ref(null)
    const swapMsg = ref('')
    const addr1 = ref({ street: '', zipCode: '' })
    const addr2 = ref({ street: '', zipCode: '' })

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

    return { zip, count, substr, found, ratings, avg, swapMsg, addr1, addr2, doCount, doFind, doRatings, doAvg, doSwap, doSwapWith }
  }
}
</script>
