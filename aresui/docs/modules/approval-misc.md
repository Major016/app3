# approval-misc — 审批与杂项业务

## 概述

汇聚相对独立、规模小的业务模块：审批、车辆管理、串线管理、考试、资源管理。

| 项 | 值 |
|----|----|
| 路由 | `src/router/approval-manage.route.ts`、`car-management.route.ts`、`resouce-manage.route.ts`、`repair-manage.route.ts` |

## 审批管理 (approval-manage)

```
pages/approval-manage/
├── approval-apply.vue              # 我的申请
├── approval-task.vue               # 待我审批
├── own-approval.vue                # 我审批的
└── approval-search.vue             # 审批查询
```

通用审批中心，被减免、停催、回案等场景作为审批入口。

## 车辆管理 (car-management)

```
pages/car-management/
├── garage-management.vue              # 车库管理
├── inventory-vehicle.vue              # 在库车辆
└── warehouse-management-approval.vue  # 入库审批
```

针对车贷催收的特定能力。

## 串线管理 (coilin-manage)

```
pages/coilin-manage/
├── coilin-list.vue                 # 串线列表
└── coilin-list-process.vue         # 串线流程
```

> "coilin" 是历史命名（应为 "coilling" 或 "intrusion"），含义为"案件串线"，请保留命名以避免破坏链接。

## 考试 (examination)

```
pages/examination/
├── examination-before.vue          # 考试前置页
├── examination.vue                 # 考试主页
└── examination-result.vue          # 考试结果
```

新员工 / 转岗的合规考试，路由独立挂在登录后的 `/examination*` 路径，未走主菜单。

## 资源管理 (resource_manage)

```
pages/resource_manage/
└── resource-manage.vue
```

> 目录名 `resource_manage` 使用了下划线，与项目主体 kebab-case 风格不符；属历史遗留，新增请保持原路径。

## 注意

- 这些模块大多直接消费 `services/management-service/` 与 `services/common-service/`，没有独立的 server controller。
- 审批中心是跨业务的通用能力，新增审批类型时优先扩展现有 controller，不要新增审批中心。
