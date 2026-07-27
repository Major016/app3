// 客群管理

const LabelCreation = () => import('~/pages/customer-group-management/label-creation.vue')
const accountTagQuery = () => import("~/pages/customer-group-management/account-tag-query.vue")
const CustomerTagQuery = () => import('~/pages/customer-group-management/customer-tag-query.vue')
const CaseAdjustmentTypeSetting = () => import("~/pages/customer-group-management/case-adjustment-type-setting.vue")
const CaseTypeAdjustment = () => import("~/pages/customer-group-management/case-type-adjustment.vue")
const CustomerLabelAdjustment = () => import("~/pages/customer-group-management/customer-label-adjustment.vue")
const AccountTagAdjustment = () => import("~/pages/customer-group-management/account-tag-adjustment.vue")

export default [
  {
    path: '/customer-group-management/label-creation',
    name: 'label-creation',
    component: LabelCreation,
    title: '标签创建'
  },
  {
    path: '/customer-group-management/account-tag-query',
    name: 'account-tag-query',
    title: "账户标签查询",
    component: accountTagQuery
  },
  {
    path: '/customer-group-management/customer-tag-query',
    name: 'customer-tag-query',
    component: CustomerTagQuery,
    title: '客户标签查询'
  },
  {
    path: '/customer-group-management/case-adjustment-type-setting',
    name: 'case-adjustment-type-setting',
    title: "案件类型管理",
    component: CaseAdjustmentTypeSetting
  },
  {
    path: '/customer-group-management/case-type-adjustment',
    name: 'case-type-adjustment',
    title: "案件调整",
    component: CaseTypeAdjustment
  },
  {
    path: '/customer-group-management/customer-label-adjustment',
    name: 'customer-label-adjustment',
    component: CustomerLabelAdjustment,
    title: '客户标签调整'
  },
  {
    path: '/customer-group-management/account-tag-adjustment',
    name: 'account-tag-adjustment',
    title: "账户标签调整",
    component: AccountTagAdjustment
  }
]