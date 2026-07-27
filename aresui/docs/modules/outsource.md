# outsource — 委外管理

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/pages/outsource-manage` |
| Server | `src/config/server/outsource-service/` |
| Service | `src/services/outsource-service/` |
| 路由 | `src/router/outsource-manage.route.ts`、`outsource-collection-manage.route.ts`、`outer-stay.route.ts`、`outer-settle.route.ts` |

## 业务定位

将案件委托给外部催收公司处理，并维护委外的全周期：

- 公司管理 + 客户列表 + 批次管理
- 委外案件池（全量 / 个人 / 团队 / 已和解 / 已收回 / 留案 / 回收 / 回案）
- 委外作业（电催、上门、诉讼）
- 业绩、对账、结算

## 页面分组

```
pages/outsource-manage/
├── outsource-company-manage.vue        # 委外公司管理
├── outsource-client-list.vue           # 委外客户列表
├── outsource-batch-list.vue            # 委外批次列表
├── outsource-case-info.vue             # 委外案件详情
├── outsource-detail.vue                # 委外明细
│
├── all-case-pool.vue                   # 全量委外池
├── person-case-pool.vue                # 个人池
├── team-case-pool.vue                  # 团队池
├── outsource-allot-pool.vue            # 待分配池
│
├── collection-manage.vue               # 委外催收作业
├── commissioned-manage.vue             # 已委派管理
├── recycle-manage.vue                  # 回收管理
├── stay-manage.vue                     # 留案
├── backc-manage.vue                    # 回案
├── settle-manage.vue                   # 结算
│
├── lawsuit-manage.vue                  # 诉讼
├── outsource-lawsuit-manage.vue        # 委外诉讼
├── outsource-lawsuit-back-manage.vue   # 委外诉讼回案
│
├── outsource-performance-manage.vue    # 业绩管理
├── outsource-reconciliation-manage.vue # 对账
└── outsource-settle-manage.vue         # 结算明细
```

## Controller

| Controller | 用途 |
|------------|------|
| `outsource-company.controller.ts` | 委外公司增删改查 |
| `outsource-pool.controller.ts` | 委外案件池操作 |

Service：

- `outsource-company.service.ts`
- `outsource-case.service.ts`

委外作业的接口大量与"催收作业"复用（落到 `collection-workbench` 的 controller），仅页面层差异化。

## 流转

```mermaid
flowchart LR
    All[全量委外池] --> Allot[待分配池] --> Pool[公司/团队池]
    Pool --> Collect[委外作业]
    Collect --> Recycle[回收]
    Collect --> Back[回案]
    Collect --> Settle[结算]
    Collect --> Lawsuit[诉讼]
    Lawsuit --> LawsuitBack[诉讼回案]
    Settle --> Recon[对账]
    Recon --> Perf[业绩]
```

## 注意

- `outer-stay` / `outer-settle` 路由对应"留案/结算"独立路径，需要保持菜单与权限同步。
- 委外公司管理涉及 `services/management-service/company.service.ts`，不要混用。
