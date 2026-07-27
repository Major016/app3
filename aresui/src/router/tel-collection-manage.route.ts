const AllCasePool = () => import(`~/pages/tel-collection-manage/all-case-pool.vue`);
const PersonalCasePool = () => import(`~/pages/tel-collection-manage/personal-case-pool.vue`);
const TeamCasePool = () => import(`~/pages/tel-collection-manage/team-case-pool.vue`);
const SettleCasePool = () => import(`~/pages/tel-collection-manage/settle-case-pool.vue`);

export default [
  {
    path: '/tel-collection-manage/all-case-pool',
    name: 'all-case-pool',
    component: AllCasePool,
    // meta: { txt: '库存',keepAlive: true,isBack: true},
  }, {
    path: '/tel-collection-manage/personal-case-pool',
    name: 'personal-case-pool',
    component: PersonalCasePool
  }, {
    path: '/tel-collection-manage/team-case-pool',
    name: 'team-case-pool',
    component: TeamCasePool
  }, {
    path: '/tel-collection-manage/settle-case-pool',
    name: 'settle-case-pool',
    component: SettleCasePool
  }
]
