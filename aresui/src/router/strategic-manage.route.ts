const Entity = () => import('~/pages/strategic-manage/entity-id.vue')
const Division = () => import('~/pages/strategic-manage/division-date-strategy.vue')
const ListRemoved = () => import('~/pages/strategic-manage/list-removed.vue')
const RuleRemoved = () => import('~/pages/strategic-manage/rule-removed.vue')

export default [
  {
    // 实体ID策略
    path: '/strategic-manage/entity-id',
    name: 'entity-id',
    component: Entity
  },
  {
    // 分案日期策略
    path: '/strategic-manage/division-date-strategy',
    name: 'division-date-strategy',
    component: Division
  },
  {
    // 规则剔除
    path: '/strategic-manage/rule-removed',
    name: 'rule-removed',
    component: RuleRemoved
  },
  {
    // 名单剔除
    path: '/strategic-manage/list-removed',
    name: 'list-removed',
    component: ListRemoved
  },
]