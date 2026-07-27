# legal-collection — 法务催收、诉讼、协催

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/pages/legally-collection-manage` + `src/pages/litigation-management` + `src/pages/customer-litigation` + `src/pages/mediation-business-manage` + `src/pages/assist-manage` |
| 路由 | `legal-collection-manage.route.ts`、`litigation-management.route.ts`、`customer-litigation.route.ts`、`mediation-business-manage.route.ts`、`assist-manage.route.ts`、`assist-stay.route.ts`、`assist-fraud.route.ts`、`judicial-acc.route.ts` |
| 通用组件 | `src/components/lawsuit-follow/`、`assist-manage/` |

## 业务定位

催收的"司法 + 协催"通道：

- **法务催收**（legally-collection-manage）：法务条线下案件池（待催 / 个人 / 团队 / 已和解 / 已收回 / 已停催 / 已退案）。
- **诉讼管理**（litigation-management）：诉讼条线案件池（个人 / 团队 / 已和解）。
- **客户诉讼**（customer-litigation）：客户维度诉讼信息。
- **调解业务管理**（mediation-business-manage）：调解条线业务运营。
- **协催管理**（assist-manage）：电催、上门、法催的协催留案、反欺诈、待分配等。

## 页面

```
pages/legally-collection-manage/
├── legal-person-case-manage.vue
├── legal-team-case-manage.vue
├── legal-recover-case-manage.vue
├── legal-settle-case-manage.vue
├── legal-stop-case-manage.vue
├── legal-returnc-case-manage.vue
└── legal-waiting-collect-case-manage.vue

pages/litigation-management/
├── litigation-person-management.vue
├── litigation-team-management.vue
└── litigation-settle-management.vue

pages/customer-litigation/
└── customer-litigation.vue

pages/assist-manage/
├── assist-case.vue                          # 协催主页
├── assist-tel-collection.vue                # 电催协催
├── assist-tel-team-collection.vue
├── assist-tel-wait-distribution.vue
├── assist-visit-collection.vue              # 上门协催
├── assist-visit-team-collection.vue
├── assist-visit-stay.vue
├── assist-visit-wait-distribution.vue
├── assist-legal-collection.vue              # 法催协催
├── assist-legal-team-collection.vue
├── assist-legal-wait-distribution.vue
├── assist-anti-fraud-case-stay.vue          # 反欺诈留案
└── assist-anti-fraud-survey-case.vue        # 反欺诈调查
```

## 关联组件

- `src/components/lawsuit-follow/`：诉讼跟进表单
- `src/components/assist-manage/`：协催留案弹窗

## 路由组合

法务作业台的路由命名分散，常用入口：

| 路由文件 | 业务 |
|----------|------|
| `legal-collection-manage.route.ts` | 法催整体 |
| `judicial-acc.route.ts` | 司法账号管理 |
| `assist-acc.route.ts` / `assist-stay.route.ts` / `assist-fraud.route.ts` | 协催各域 |
| `call-acc.route.ts` / `letter-acc.route.ts` / `email-acc.route.ts` / `message-acc.route.ts` / `remind-acc.route.ts` / `visit-acc.route.ts` | 跟进作业的账号路由 |

## 注意

- 法催与电催、上门催的页面命名按 `*-{person|team|settle|recover|stop|returnc|waiting-collect}-case-manage.vue` 严格对齐，命名约定务必保持，便于跨条线对照。
- "协催"在不同位置含义不同：`assist-manage` = 同公司内部协催；`co-urging-management` = 案件级协催归集；不要混用 controller。
