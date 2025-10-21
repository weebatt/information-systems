<template>
  <div>
    <div style="display:flex;gap:1rem;align-items:center;margin-bottom:1rem;">
      <button @click="openCreate">Create Organization</button>
      <label>Column
        <select v-model="filterColumn">
          <option value="name">Name</option>
          <option value="fullName">Full Name</option>
          <option value="type">Type</option>
          <option value="officialAddress.street">Official Street</option>
          <option value="officialAddress.zipCode">Official Zip</option>
          <option value="postalAddress.street">Postal Street</option>
          <option value="postalAddress.zipCode">Postal Zip</option>
        </select>
      </label>
      <input v-model="filter" placeholder="Exact match filter" />
    </div>

    <OrganizationsTable
  :items="filtered"
  @view="openView"
  @edit="openEdit"
  @delete="remove"
  @sort="setSort"
    />

    <div style="margin-top:8px;display:flex;gap:8px;align-items:center;">
      <button @click="prev">Prev</button>
      <div>Page: {{ page }}</div>
      <button @click="next">Next</button>
      <select v-model.number="size">
        <option :value="10">10</option>
        <option :value="20">20</option>
        <option :value="50">50</option>
      </select>
    </div>

    <OrgForm v-if="showForm" :model="editing" @close="closeForm" @saved="onSaved" />
    <OrgView v-if="showView" :model="viewing" @close="closeView" @edit="openEdit" />
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import OrganizationsTable from '../components/OrganizationsTable.vue'
import OrgForm from '../components/OrgForm.vue'
import OrgView from '../components/OrgView.vue'
import api from '../services/api'

export default {
  components: { OrganizationsTable, OrgForm, OrgView },
  setup() {
    const items = ref([])
    const filter = ref('')
    const filterColumn = ref('name')
    const sortColumn = ref('id')
    const sortAsc = ref(true)
    const showForm = ref(false)
    const editing = ref(null)
    const showView = ref(false)
    const viewing = ref(null)

    const page = ref(0)
    const size = ref(20)

    const fetchAll = async () => {
      items.value = await api.getOrganizations(page.value, size.value)
    }

    let unsubscribe = null
    onMounted(() => {
      fetchAll()
      unsubscribe = api.subscribeEvents(async event => {
        // handle created/updated/deleted events granularly
        try {
          if (event.type === 'created') {
            const id = Number(event.data.split(':')[1])
            const o = await api.getOrganization(id)
            items.value.unshift(o)
          } else if (event.type === 'updated') {
            const id = Number(event.data.split(':')[1])
            const o = await api.getOrganization(id)
            const idx = items.value.findIndex(x => x.id === o.id)
            if (idx >= 0) items.value.splice(idx, 1, o)
            else items.value.unshift(o)
          } else if (event.type === 'deleted') {
            const id = Number(event.data.split(':')[1])
            const idx = items.value.findIndex(x => x.id === id)
            if (idx >= 0) items.value.splice(idx, 1)
          } else {
            // fallback: full refresh
            await fetchAll()
          }
        } catch (err) {
          // on any problem, fallback to full reload
          await fetchAll()
        }
      })
    })

    onUnmounted(() => {
      if (unsubscribe) unsubscribe()
    })

    const openCreate = () => { editing.value = null; showForm.value = true }
    const openEdit = (item) => { editing.value = JSON.parse(JSON.stringify(item)); showForm.value = true }
    const openView = (item) => { viewing.value = item; showView.value = true }
    const closeForm = () => { showForm.value = false }
    const closeView = () => { showView.value = false }
    const onSaved = () => { showForm.value = false; fetchAll() }
    const remove = async id => {
      try {
        await api.deleteOrganization(id)
        fetchAll()
      } catch (e) {
        alert((e.response && (e.response.data?.error || JSON.stringify(e.response.data))) || e.message || 'Delete failed')
      }
    }

    const getByPath = (obj, path) => {
      if (!path) return undefined
      const parts = path.split('.')
      let cur = obj
      for (const p of parts) {
        if (cur == null) return undefined
        cur = cur[p]
      }
      return cur
    }

    const filtered = computed(() => {
      let arr = items.value.slice()
      // exact-match filtering on selected column
      if (filter.value) {
        const q = filter.value
        arr = arr.filter(i => ((getByPath(i, filterColumn.value) || '') + '') === q)
      }
      // sorting
      arr.sort((a,b) => {
        const av = getByPath(a, sortColumn.value)
        const bv = getByPath(b, sortColumn.value)
        if (av == null && bv == null) return 0
        if (av == null) return sortAsc.value ? -1 : 1
        if (bv == null) return sortAsc.value ? 1 : -1
        if (av < bv) return sortAsc.value ? -1 : 1
        if (av > bv) return sortAsc.value ? 1 : -1
        return 0
      })
      return arr
    })

    const setFilterColumn = (c) => { filterColumn.value = c }
    const setSort = (c) => { if (sortColumn.value === c) sortAsc.value = !sortAsc.value; else { sortColumn.value = c; sortAsc.value = true } }

    const next = async () => { page.value++; await fetchAll() }
    const prev = async () => { if (page.value>0) { page.value--; await fetchAll() } }

    // auto refresh when page size changes: reset to first page and refetch
    watch(size, async () => { page.value = 0; await fetchAll() })

    return { items, filter, filtered, openCreate, openEdit, openView, remove, showForm, editing, closeForm, onSaved, page, size, next, prev, filterColumn, setFilterColumn, sortColumn, setSort, showView, viewing, closeView }
  }
}
</script>
