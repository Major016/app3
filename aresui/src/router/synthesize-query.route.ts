const QueryCaseTurnRecord = () => import('~/pages/synthesize-query-manage/query-case-turn-record.vue');
const QueryCaseOutRecord = () => import('~/pages/synthesize-query-manage/query-case-out-record.vue');
const InBoundQuery = () => import('~/pages/synthesize-query-manage/inbound-query.vue');
const MessageSendRecordQuery = () => import('~/pages/synthesize-query-manage/message-send-record-query.vue');
const RepaymentRecordQuery = () => import('~/pages/synthesize-query-manage/repayment-record-query.vue');
const RecordQuery = () => import('~/pages/synthesize-query-manage/record-query.vue');
const StrategyAllotRecordQuery = () => import('~/pages/synthesize-query-manage/strategy-allot-record-query.vue');
const CaseInfoQuery = () => import('~/pages/synthesize-query-manage/case-info-query.vue');
const CaseReturnQuery = () => import('~/pages/synthesize-query-manage/case-return-query.vue')
const FlowReport = () => import('~/pages/synthesize-query-manage/flow-report.vue')
const HistoricalTrackQuery = () => import('~/pages/synthesize-query-manage/historical-track-query.vue')
const CaseRecordQuery = () => import('~/pages/synthesize-query-manage/case-record-query.vue')
const CaseRecordBackQuery = () => import('~/pages/synthesize-query-manage/case-record-back-query.vue')
const AccountTagTrackQuery = () => import('~/pages/synthesize-query-manage/account-tag-track-query.vue')
const CustomerTagTrackQuery = () => import('~/pages/synthesize-query-manage/customer-tag-track-query.vue')
const MessageRecordQuery = () => import('~/pages/synthesize-query-manage/message-record-query.vue');
const AppRecordQuery = () => import('~/pages/synthesize-query-manage/app-record-query.vue');
const EmailRecordQuery=()=>import('~/pages/synthesize-query-manage/email-record-query.vue')
const WeChatRecordQuery=()=>import('~/pages/synthesize-query-manage/weChat-record-query.vue')

export default [
  {
    path: '/synthesize-query-manage/query-case-turn-record',
    name: 'query-case-turn-record',
    title: '',
    component: QueryCaseTurnRecord,
  },
  {
    path: '/synthesize-query-manage/query-case-out-record',
    name: 'query-case-out-record',
    title: '委外记录查询',
    component: QueryCaseOutRecord,
  },
  {
    path: '/synthesize-query-manage/inbound-query',
    name: 'inbound-query',
    title: '呼入案件查询',
    component: InBoundQuery,
  },
  {
    path: '/synthesize-query-manage/message-send-record-query',
    name: 'message-send-record-query',
    title: '短信发----送查询',
    component: MessageSendRecordQuery,
  },
  {
    path: '/synthesize-query-manage/repayment-record-query',
    name: 'repayment-record-query',
    title: '实施还款查询',
    component: RepaymentRecordQuery,
  },
  {
    path: '/synthesize-query-manage/record-query',
    name: 'record-query',
    title: '还款查询',
    component: RecordQuery,
  },
  {
    path: '/synthesize-query-manage/strategy-allot-record-query',
    name: 'strategy-allot-record-query',
    title: '策略分案查询',
    component: StrategyAllotRecordQuery,
  },
  {
    path: '/synthesize-query-manage/case-info-query',
    name: 'case-info-query',
    title: '案件查询',
    component: CaseInfoQuery,
  },
  {
    path: '/synthesize-query-manage/case-return-query',
    name: 'case-return-query',
    title: '案件流转查询',
    component: CaseReturnQuery,
  },
  {
    path: '/synthesize-query-manage/flow-report',
    name: 'flow-report',
    title: '流水报表',
    component: FlowReport,
  },
  {
    path: '/synthesize-query-manage/historical-track-query',
    name: 'historical-track-query',
    title: '历史轨迹查询',
    component: HistoricalTrackQuery,
  },
  {
    path: '/synthesize-query-manage/case-record-query',
    name: 'case-record-query',
    title: '留案记录查询',
    component: CaseRecordQuery,
  },
  {
    path: '/synthesize-query-manage/case-record-back-query',
    name: 'case-record-back-query',
    title: '退案记录查询',
    component: CaseRecordBackQuery,
  },
  {
    path: '/synthesize-query-manage/account-tag-track-query',
    name: 'account-tag-track-query',
    title: '账户标签轨迹查询',
    component: AccountTagTrackQuery,
  },
  {
    path: '/synthesize-query-manage/customer-tag-track-query',
    name: 'customer-tag-track-query',
    title: '客户标签轨迹查询',
    component: CustomerTagTrackQuery,
  },
  {
    path: '/synthesize-query-manage/message-record-query',
    name: 'message-record-query',
    title: '短信记录查询',
    component: MessageRecordQuery,
  },
  {
    path: '/synthesize-query-manage/app-record-query',
    name: 'app-record-query',
    title: 'APP记录查询',
    component: AppRecordQuery,
  },
  {
    path: '/synthesize-query-manage/email-record-query',
    name: 'email-record-query',
    title: '邮件记录查询',
    component: EmailRecordQuery,
  },
  {
    path: '/synthesize-query-manage/weChat-record-query',
    name: 'weChat-record-query',
    title: '微信记录查询',
    component: WeChatRecordQuery,
  }
];
