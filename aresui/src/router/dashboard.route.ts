const Admin = () => import('~/pages/dashboard/admin.vue')
const TelAdmin = () => import('~/pages/dashboard/tel-admin.vue')
const VisitAdmin = () => import('~/pages/dashboard/visit-admin.vue')
const LegalAdmin = () => import('~/pages/dashboard/legal-admin.vue')

export default [
  {
    path: '/dashboard/admin',
    name: 'admin',
    title: '管理员首页',
    component: Admin
  },
  {
    path: '/dashboard/tel-admin',
    name: 'tel-admin',
    title: '电催员首页',
    component: TelAdmin
  },
  {
    path: '/dashboard/visit-admin',
    name: 'visit-admin',
    title: '外访员首页',
    component: VisitAdmin
  },
  {
    path: '/dashboard/legal-admin',
    name: 'legal-admin',
    title: '法务员首页',
    component: LegalAdmin
  },
]
