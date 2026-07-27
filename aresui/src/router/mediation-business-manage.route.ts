// 调解作业-路由

const TelPersonCaseManage = () =>
  import("~/pages/mediation-business-manage/personal-case-pool.vue"); //个人案件池
const TelTeamCaseManage = () =>
  import("~/pages/mediation-business-manage/team-case-pool.vue"); //团队案件池
const TelAllCasePool = () =>
  import(`~/pages/mediation-business-manage/all-case-pool.vue`); // 全部案件池

const ConsultPay = () =>
  import(`~/pages/mediation-business-manage/consult-repay/index.vue`); // 协商还款

export default [
  // 个人案件池
  {
    path: "/mediation-business-manage/mediation-person-case-manage",
    name: "mediation-person-case-manage",
    component: TelPersonCaseManage,
    meta: { keepAlive: true, isBack: true }
  },
  // 团队案件池
  {
    path: "/mediation-business-manage/mediation-team-case-manage",
    name: "mediation-team-case-manage",
    component: TelTeamCaseManage,
    meta: { keepAlive: true, isBack: true }
  },
  // 全部案件池
  {
    path: "/mediation-business-manage/mediation-all-case-manage",
    name: "mediation-all-case-manage",
    component: TelAllCasePool,
    meta: { keepAlive: true, isBack: true }
  },
  // 协商还款
  {
    path: "/mediation-business-manage/consult-repay",
    name: "mediation-consult-repay",
    component: ConsultPay
  }
];
