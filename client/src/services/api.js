import axios from 'axios'

const runtimeBase = typeof window !== 'undefined' && window.API_BASE
const BASE = (import.meta.env && import.meta.env.VITE_API_BASE) || runtimeBase || (import.meta.env && import.meta.env.DEV ? '' : '/~s408116/api')

const api = axios.create({ baseURL: BASE })

// attach basic auth header from env for dev convenience
const API_USER = import.meta.env.VITE_API_USER
const API_PASS = import.meta.env.VITE_API_PASS
if (API_USER && API_PASS) {
  const token = btoa(`${API_USER}:${API_PASS}`)
  api.defaults.headers.common['Authorization'] = `Basic ${token}`
}

// runtime basic auth (no rebuild): window.API_BASIC or localStorage
function applyRuntimeAuth() {
  const runtime = (typeof window !== 'undefined' && window.API_BASIC) || (typeof localStorage !== 'undefined' && localStorage.getItem('api_basic'))
  if (runtime) {
    api.defaults.headers.common['Authorization'] = `Basic ${runtime}`
  }
}
applyRuntimeAuth()

export function setAuthBasic(user, pass, persist = true) {
  const token = btoa(`${user}:${pass}`)
  api.defaults.headers.common['Authorization'] = `Basic ${token}`
  if (persist && typeof localStorage !== 'undefined') localStorage.setItem('api_basic', token)
  notifyAuthChanged()
}

export function notifyAuthChanged() {
  if (typeof window !== 'undefined') window.dispatchEvent(new Event('auth-changed'))
}

// no UI auth; rely on server/public or env-provided basic auth

const methods = {
  async getOrganizations(page = 0, size = 20) {
    const res = await api.get(`/organizations?page=${page}&size=${size}`)
    return res.data
  },
  async importOrganizations(file) {
    // Fallback: send JSON body instead of multipart for broader server compat
    const text = await file.text()
    const res = await api.post('/organizations/import', text, { headers: { 'Content-Type': 'application/json' } })
    return res.data
  },
  async listImports() {
    const res = await api.get('/organizations/imports')
    return res.data
  },
  async countPostalZipLessThan(zip) {
    const res = await api.get(`/organizations/countPostalLessThan?zip=${encodeURIComponent(zip)}`)
    return res.data
  },
  async findFullNameContains(sub) {
    const res = await api.get(`/organizations/findFullNameContains?q=${encodeURIComponent(sub)}`)
    return res.data
  },
  async uniqueRatings() {
    const res = await api.get('/organizations/ratings/unique')
    return res.data
  },
  async avgEmployeesTop10() {
    const res = await api.get('/organizations/avgEmployeesTop10')
    return res.data
  },
  async swapAddressesTop2() {
    const res = await api.post('/organizations/swapAddressesTop2')
    return res.data
  },
  async swapAddressesTop2With(addr1, addr2) {
    const res = await api.post('/organizations/swapAddressesTop2With', { addr1, addr2 }, { headers: { 'Content-Type': 'application/json' } })
    return res.data // { updatedIds: [id1, id2] }
  },
  async createOrganization(org) {
    const res = await api.post('/organizations', org, { headers: { 'Content-Type': 'application/json' } })
    return res.data
  },
  async updateOrganization(org) {
    const res = await api.put('/organizations', org, { headers: { 'Content-Type': 'application/json' } })
    return res.data
  },
  async deleteOrganization(id) {
    await api.delete(`/organizations/${id}`)
  },
  async getOrganization(id) {
    const res = await api.get(`/organizations/${id}`)
    return res.data
  },
  async getMe() {
    const res = await api.get('/auth/me')
    return res.data // { authenticated, username, role }
  },
  subscribeEvents(onEvent) {
    try {
      const es = new EventSource(`${BASE}/organizations/events`)
      es.addEventListener('created', e => onEvent({ type: 'created', data: e.data }))
      es.addEventListener('updated', e => onEvent({ type: 'updated', data: e.data }))
      es.addEventListener('deleted', e => onEvent({ type: 'deleted', data: e.data }))
      es.onmessage = e => onEvent({ type: 'message', data: e.data })
      es.onerror = () => { es.close() }
      return () => es.close()
    } catch (err) {
      console.warn('SSE not available', err)
      return () => {}
    }
  }
}

export default methods
 
