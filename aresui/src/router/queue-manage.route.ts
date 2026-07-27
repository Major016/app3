const ZicuiQueueList = () => import('~/pages/queue-manage/zicui-queue-list.vue');
const OutQueueList = () => import('~/pages/queue-manage/out-queue-list.vue');
const RobotQueueList = () => import('~/pages/queue-manage/robot-queue-list.vue');
const LawsuitQueueList = () => import('~/pages/queue-manage/lawsuit-queue-list.vue');
const PithyQueueList = () => import('~/pages/queue-manage/pithy-queue-list.vue');
export default [
    {
        // type 1：自催队列、2：外包队列、3：机器人队列、4：法诉队列、5：轻渠道队列
        path: '/queue-manage/zicui-queue',
        name: 'self-queue',
        component: ZicuiQueueList,
    },
    {
        // 外包队列
        path: '/queue-manage/out-queue',
        name: 'out-queue',
        component: OutQueueList,
    },
    {
        // 机器人队列
        path: '/queue-manage/robot-queue',
        name: 'robot-queue',
        component: RobotQueueList,
    },
    {
        // 法诉队列
        path: '/queue-manage/lawsuit-queue',
        name: 'law-queue',
        component: LawsuitQueueList,
    },
    {
        // 轻渠道队列
        path: '/queue-manage/pithy-queue',
        name: 'light-queue',
        component: PithyQueueList,
    }
];
