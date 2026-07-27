const OutsourceTeamManage = () =>
  import(`~/pages/outsource-manage/team-case-pool.vue`);
const OutsourcePersonManage = () =>
  import(`~/pages/outsource-manage/person-case-pool.vue`);
const OutsourceAllManage = () =>
  import(`~/pages/outsource-manage/all-case-pool.vue`);

export default [
  {
    path: "/outsource-collection-manage/out-team-case-manage",
    name: "outsource-tel-team-case-manage",
    title: "团队案件池",
    component: OutsourceTeamManage,
    meta: { keepAlive: true, isBack: true }
  },
  {
    path: "/outsource-collection-manage/out-person-case-manage",
    name: "outsource-tel-person-case-manage",
    title: "个人案件池",
    component: OutsourcePersonManage,
    meta: { keepAlive: true, isBack: true }
  },
  {
    path: "/outsource-collection-manage/out-all-case-manage",
    name: "outsource-tel-all-case-manage",
    title: "全部案件池",
    component: OutsourceAllManage,
    meta: { keepAlive: true, isBack: true }
  }
];
