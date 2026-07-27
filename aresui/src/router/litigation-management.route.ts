const PersonManagement = () => import('~/pages/litigation-management/litigation-person-management.vue');
const TeamManagement = () => import('~/pages/litigation-management/litigation-team-management.vue');
const SettleManagement = () => import('~/pages/litigation-management/litigation-settle-management.vue');
export default [
    {
        // 诉讼管理 - 个人案件池
        path: '/litigation-management/litigation-person-management',
        name: 'person-queue',
        component: PersonManagement,
        meta: { keepAlive: true,isBack: true},
    },
    {
        // 团队案件池
        path: '/litigation-management/litigation-team-management',
        name: 'team-queue',
        component: TeamManagement,
        meta: { keepAlive: true,isBack: true},
    },
    {
        // 出崔案件池
        path: '/litigation-management/litigation-settle-management',
        name: 'settle-queue',
        component: SettleManagement,
        meta: { keepAlive: true,isBack: true},
    },
];
