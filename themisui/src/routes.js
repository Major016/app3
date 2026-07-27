// https://umijs.org/zh-CN/docs/config
/*
  UMI路由有两种生成方式：
  1、约定式：文件系统，其中layouts/index.js是布局，会自动生成
  2、配置式：就是当前配置文件

  问题：UMI@4如果存在约定是目录，就会多生成一个layout
  解决方案：https://github.com/umijs/umi/issues/10392
    1、不要写layouts/index.js，改名字，例如pages/CustomLayout
    2、配置文件中，为顶级路由增加layout: false参数
    path: '/',
    component: '@/pages/CustomLayout',
    layout: false
*/
export const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', name: '登录页', component: '@/pages/login' },
  { path: '/loginLoading', name: '登录页', component: '@/pages/loginLoading' },
  {
    path: '/',
    component: '@/appLayout',
    routes: [
      {
        path: '/work-order-manage/work-order-list',
        name: '工单管理/工单处理',
        component: '@/pages/workOrderList',
      },
      {
        path: '/asset-case-manage/batch-list',
        name: '资处案件管理/资产包管理',
        component: '@/pages/assetBatchList',
      },
      {
        path: '/asset-case-manage/wait-case-pool',
        name: '资处案件管理/待出让案件池',
        component: '@/pages/assetWaitCasePool',
      },
      {
        path: '/asset-case-manage/wait-case-pool/:orderNo',
        name: '资处案件管理/待出让案件池/案件详情',
        component: '@/pages/assetWaitCasePool/detail',
        meta: { refreshMenu: false },
      },
      {
        path: '/asset-case-manage/my-case-pool',
        name: '资处案件管理/我的案件池',
        component: '@/pages/assetMyCasePool',
      },
      {
        path: '/asset-case-manage/my-case-pool/:orderNo',
        name: '资处案件管理/待出让案件池/案件详情',
        component: '@/pages/assetMyCasePool/detail',
        meta: { refreshMenu: false },
      },
      {
        path: '/asset-case-manage/all-case-pool',
        name: '资处案件管理/全部案件池',
        component: '@/pages/assetAllCasePool',
      },
      {
        path: '/asset-case-manage/all-case-pool/:orderNo',
        name: '资处案件管理/全部案件池/案件详情',
        component: '@/pages/assetAllCasePool/detail',
        meta: { refreshMenu: false },
      },
      {
        path: '/report-manage/dashboard',
        name: '驾驶舱',
        component: '@/pages/dashboard',
      },
      {
        path: '/case-manage/wait-case-pool',
        name: '待分配案件池',
        component: '@/pages/waitCasePool',
        keepAlive: true,
      },
      {
        path: '/case-manage/wait-case-pool/:id',
        name: '待分配案件池详情',
        component: '@/pages/waitCasePool/detail',
        meta: { refreshMenu: false },
      },
      {
        path: '/approval-manage/my-application',
        name: '我的申请',
        component: '@/pages/myApplication',
      },
      {
        path: '/case-manage/batch-list',
        name: '批次列表',
        component: '@/pages/batchList',
      },
      {
        path: '/case-manage/adminicular-evidence',
        name: '补充证据',
        component: '@/pages/adminicularEvidence',
      },
      {
        path: '/case-manage/all-case-pool',
        name: '全部案件池',
        component: '@/pages/allCasePool',
        keepAlive: true,
      },
      {
        path: '/case-manage/all-case-pool/:id',
        name: '全部案件池详情',
        component: '@/pages/allCasePool/detail',
        meta: { refreshMenu: false },
      },
      {
        path: '/case-manage/my-case-pool',
        name: '我的案件池',
        component: '@/pages/myCasePool',
        keepAlive: true,
      },
      {
        path: '/case-manage/my-case-pool/:id',
        name: '我的案件池详情',
        component: '@/pages/myCasePool/detail',
        meta: { refreshMenu: false },
      },
      {
        path: '/case-manage/adminicular-evidence-download',
        name: '补充证据下载',
        component: '@/pages/adminicularEvidenceDownload',
      },
      {
        path: '/case-manage/consult-repay',
        name: '协商还款',
        component: '@/pages/consultRepay',
      },
      {
        path: '/case-manage/repay-flow',
        name: '还款流水',
        component: '@/pages/repayFlow',
      },
      {
        path: '/synthesis-manage/law-company-manage',
        name: '法诉公司管理',
        component: '@/pages/lawCompanyManage',
      },
      {
        path: '/synthesis-manage/law-company-manage-edit/:id',
        name: '法诉公司管理编辑',
        component: '@/pages/lawCompanyManage/edit',
        meta: { refreshMenu: false },
      },
      {
        path: '/synthesis-manage/law-company-manage-config/:id',
        name: '法诉公司管理查看配置',
        component: '@/pages/lawCompanyManage/config',
        meta: { refreshMenu: false },
      },
      {
        path: '/synthesis-manage/protocol-manage',
        name: '协议管理',
        component: '@/pages/protocolManage',
      },
      {
        path: '/synthesis-manage/sms-send-record',
        name: '短信发送记录',
        component: '@/pages/smsSendRecord',
      },
      /** 调解业务管理-调解案件池 */
      {
        path: '/mediation-business-manage/mediation-case-pool',
        name: '调解案件池',
        component: '@/pages/mediationCasePool',
      },
      /** 调解业务管理-调解员管理 */
      {
        path: '/mediation-business-manage/mediator-manage',
        name: '调解员管理',
        component: '@/pages/mediatorManage',
      },

      { path: '/welcome', name: '欢迎页', component: '@/pages/welcome' },
      { path: '/default', name: '默认页', component: '@/pages/default' },
      { path: '/*', name: '404', component: '@/pages/404' },
    ],
  },
];
