import { createRouter, createWebHistory } from 'vue-router'
import OrganizationsView from '../views/OrganizationsView.vue'
import OperationsView from '../views/OperationsView.vue'

const routes = [
  { path: '/', name: 'Organizations', component: OrganizationsView },
  { path: '/operations', name: 'Operations', component: OperationsView }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
