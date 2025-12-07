import { createRouter, createWebHistory } from 'vue-router'
import OrganizationsView from '../views/OrganizationsView.vue'
import OperationsView from '../views/OperationsView.vue'
import AdminView from '../views/AdminView.vue'
import api from '../services/api'

const routes = [
  { path: '/', name: 'Organizations', component: OrganizationsView },
  { path: '/operations', name: 'Operations', component: OperationsView },
  { path: '/admin', name: 'Admin', component: AdminView, meta: { requiresAdmin: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  if (to.meta && to.meta.requiresAdmin) {
    try {
      const me = await api.getMe()
      if (me && me.role === 'ADMIN') return next()
    } catch (_) { /* ignore */ }
    return next('/')
  }
  next()
})

export default router
