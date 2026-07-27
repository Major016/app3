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
  {
    path: '/',
    component: '@/appLayout',
    routes: [
      { path: '/', redirect: '/default' },
      // { path: '/amislist', name: 'amis实现页', component: '@/pages/AmisList' },
      { path: '/default', name: '默认页', component: '@/pages/Default' },
      {
        path: '/*',
        name: '404',
        component: '@/pages/404',
      },
      {
        path: '/statementsManage',
        name: '结算单管理',
        component: '@/pages/statementsManage',
      },
      {
        path: '/statementsManage/add',
        name: '新增',
        component: '@/pages/statementsManage/add',
      },
      {
        path: '/statementsManage/edit',
        name: '编辑',
        component: '@/pages/statementsManage/edit',
      },
      {
        path: '/statementsManage/detail',
        name: '结算详情',
        component: '@/pages/statementsManage/detail',
      },
      {
        path: '/statementOfAccount',
        name: '对账单管理',
        component: '@/pages/statementOfAccount',
      },
      {
        path: '/supplierManage',
        name: '供应商管理',
        component: '@/pages/supplierManage',
      },
      {
        path: '/supplierManage/action',
        name: '供应商管理配置',
        component: '@/pages/supplierManage/action',
      },
      {
        path: '/feeTypeManage',
        name: '费用类型管理',
        component: '@/pages/feeTypeManage',
      },
      {
        path: '/billingDetails',
        name: '账单明细',
        component: '@/pages/billingDetails',
      },
      {
        path: '/univalenceManage',
        name: '单价管理',
        component: '@/pages/univalenceManage',
      },
      {
        path: '/performanceBaseManage',
        name: '绩效base管理',
        component: '@/pages/performanceBaseManage',
      },
      {
        path: '/compatableManage',
        name: '系数管理',
        component: '@/pages/compatableManage',
      },
      {
        path: '/rewardPunishment',
        name: '奖励/扣罚',
        component: '@/pages/rewardPunishment',
      },
      {
        path: '/schemeManage',
        name: '方案管理',
        component: '@/pages/schemeManage',
      },
      {
        path: '/targetManage',
        name: '指标管理',
        component: '@/pages/targetManage',
      },
      {
        path: '/performanceDetails',
        name: '绩效详单',
        component: '@/pages/performanceDetails',
      },
      {
        path: '/badgeConfig',
        name: '徽章配置',
        component: '@/pages/badgeConfig',
      },
      {
        path: '/badgeRecord',
        name: '徽章记录',
        component: '@/pages/badgeRecord',
      },
    ],
  },
];
