const CaseFlowInquiry = () => import('~/pages/integrated-management/case-flow-inquiry.vue')
const CustomerLabelTrackQuery = () => import('~/pages/integrated-management/customer-label-track-query.vue')
const InboundQuery = () => import('~/pages/integrated-management/inbound-query.vue')
const IntegratedQuery = () => import('~/pages/integrated-management/integrated-query.vue')
const UserControl = () => import('~/pages/integrated-management/user-control.vue')
const LawyerLetterFlowInquiry = () => import('~/pages/integrated-management/lawyer-letter-flow-inquiry.vue')
const SmsFlowInquiry = () => import('~/pages/integrated-management/sms-flow-inquiry.vue')
const HistoryClient = () => import('~/pages/integrated-management/history-client.vue')
const ExtensionQuery = () => import('~/pages/integrated-management/extension-query/index.vue')
const BankStatementQuery = () => import('~/pages/integrated-management/bank-statement-query/index.vue')
const OfflineRepaymentManagement = () => import('~/pages/integrated-management/offline-repayment-management/index.vue')

export default [
  //  线下还款管理
  {
    path: "/integrated-management/offline-repayment-management",
    name: "offline-repayment-management",
    component: OfflineRepaymentManagement,
  },
  //  银行流水查询
   {
    path: "/integrated-management/bank-statement-query",
    name: "bank-statement-query",
    component: BankStatementQuery,
  },
  // 协商还款查询
  {
    path: "/integrated-management/extension-query",
    name: "extension-query",
    component: ExtensionQuery
  },
  // 案件流水查询
  {
    path: '/integrated-management/case-flow-inquiry',
    name: 'case-flow-inquiry',
    component: CaseFlowInquiry
  },
  // 客户标签轨迹查询
  {
    path: '/integrated-management/customer-label-track-query',
    name: 'customer-label-track-query',
    component: CustomerLabelTrackQuery
  },
  // Inbound查询
  {
    path: '/integrated-management/inbound-query',
    name: 'integrated-inbound-query',
    component: InboundQuery,
    meta: { keepAlive: true,isBack: true},
  },
  // 综合查询
  {
    path: '/integrated-management/integrated-query',
    name: 'integrated-query',
    component: IntegratedQuery
  },
  // 用户监控
  {
    path: '/integrated-management/user-control',
    name: 'user-control',
    component: UserControl
  },
  // 律师函流水查询
  {
    path: '/integrated-management/lawyer-letter-flow-inquiry',
    name: 'lawyer-letter-flow-inquiry',
    component: LawyerLetterFlowInquiry
  },
  // 短信流水查询
  {
    path: '/integrated-management/sms-flow-inquiry',
    name: 'sms-flow-inquiry',
    component: SmsFlowInquiry
  },
  
]
