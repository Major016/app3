const OwnApproval = () => import('~/pages/approval-manage/own-approval.vue');
const ApprovalTask = () => import('~/pages/approval-manage/approval-task.vue');
const ApprovalSearch = () => import('~/pages/approval-manage/approval-search.vue');
const ApprovalApply=()=>import('~/pages/approval-manage/approval-apply.vue')

export default [
  {
    // 我的审核
    path: '/approval-manage/own-approval',
    name: 'own-approval',
    component: OwnApproval,
  },
  {
    // 审批流程设置
    path: '/approval-manage/approval-task',
    name: 'approval-task',
    component: ApprovalTask,
  },
  {
    // 审批查询
    path: '/approval-manage/approval-search',
    name: 'approval-search',
    component: ApprovalSearch,
  },
  {
    // 我的审批申请
    path: '/approval-manage/approval-apply',
    name: 'approval-apply',
    component: ApprovalApply,
  }
];
