import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import type { Role } from '../types'

type RoleMeta = {
  requiresAuth?: boolean
  roles?: Role[]
}

const routes: RouteRecordRaw[] = [
  { path: '/', redirect: '/dashboard' },
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/LoginView.vue'),
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('../views/RegisterView.vue'),
  },
  {
    path: '/forgot',
    name: 'forgot',
    component: () => import('../views/ForgotPasswordView.vue'),
  },
  {
    path: '/forbidden',
    name: 'forbidden',
    component: () => import('../views/ForbiddenView.vue'),
  },
  {
    path: '/',
    component: () => import('../views/layout/AppLayout.vue'),
    meta: { requiresAuth: true } satisfies RoleMeta,
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('../views/DashboardView.vue'),
        meta: { requiresAuth: true } satisfies RoleMeta,
      },
      {
        path: 'farm/milk-source',
        name: 'farm-milk',
        component: () => import('../views/farm/FarmMilkSourceView.vue'),
        meta: { requiresAuth: true, roles: ['farm', 'admin'] } satisfies RoleMeta,
      },
      {
        path: 'farm/transport',
        name: 'farm-transport',
        component: () => import('../views/farm/FarmTransportView.vue'),
        meta: { requiresAuth: true, roles: ['farm', 'admin'] } satisfies RoleMeta,
      },
      {
        path: 'factory/processing',
        name: 'factory-processing',
        component: () => import('../views/factory/FactoryProcessingView.vue'),
        meta: { requiresAuth: true, roles: ['factory', 'admin'] } satisfies RoleMeta,
      },
      {
        path: 'factory/quality',
        name: 'factory-quality',
        component: () => import('../views/factory/FactoryQualityView.vue'),
        meta: { requiresAuth: true, roles: ['factory', 'admin'] } satisfies RoleMeta,
      },
      {
        path: 'logistics/warehouse',
        name: 'logistics-warehouse',
        component: () => import('../views/logistics/LogisticsWarehouseView.vue'),
        meta: { requiresAuth: true, roles: ['logistics', 'admin'] } satisfies RoleMeta,
      },
      {
        path: 'logistics/delivery',
        name: 'logistics-delivery',
        component: () => import('../views/logistics/LogisticsDeliveryView.vue'),
        meta: { requiresAuth: true, roles: ['logistics', 'admin'] } satisfies RoleMeta,
      },
      {
        path: 'sales/link',
        name: 'sales-link',
        component: () => import('../views/sales/SalesLinkView.vue'),
        meta: { requiresAuth: true, roles: ['sales', 'admin'] } satisfies RoleMeta,
      },
      {
        path: 'consumer/trace',
        name: 'consumer-trace',
        component: () => import('../views/consumer/ConsumerTraceView.vue'),
        meta: { requiresAuth: true, roles: ['consumer', 'admin'] } satisfies RoleMeta,
      },
      {
        path: 'consumer/complaint',
        name: 'consumer-complaint',
        component: () => import('../views/consumer/ConsumerComplaintView.vue'),
        meta: { requiresAuth: true, roles: ['consumer', 'admin'] } satisfies RoleMeta,
      },
      {
        path: 'admin/users',
        name: 'admin-users',
        component: () => import('../views/admin/AdminUsersView.vue'),
        meta: { requiresAuth: true, roles: ['admin'] } satisfies RoleMeta,
      },
      {
        path: 'admin/complaints',
        name: 'admin-complaints',
        component: () => import('../views/admin/AdminComplaintsView.vue'),
        meta: { requiresAuth: true, roles: ['admin'] } satisfies RoleMeta,
      },
      {
        path: 'admin/alerts',
        name: 'admin-alerts',
        component: () => import('../views/admin/AdminAlertsView.vue'),
        meta: { requiresAuth: true, roles: ['admin'] } satisfies RoleMeta,
      },
    ],
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  await auth.hydrate()

  const meta = to.meta as RoleMeta
  if (meta.requiresAuth && !auth.isAuthed) return { name: 'login', query: { redirect: to.fullPath } }

  if (to.name === 'login' || to.name === 'register' || to.name === 'forgot') {
    if (auth.isAuthed) return { name: 'dashboard' }
  }

  if (meta.roles && meta.roles.length > 0) {
    const role = auth.role
    if (!role) return { name: 'login', query: { redirect: to.fullPath } }
    if (!meta.roles.includes(role)) return { name: 'forbidden' }
  }

  return true
})

export default router
