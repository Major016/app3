# system-monitoring — 系统监控

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/pages/system-monitoring` |
| Server | `src/config/server/system-monitoring/` |
| Service | `src/services/system-monitoring/` |
| 路由 | `src/router/system-monitoring.route.ts` |

## 业务定位

为运维 / 产品提供后台批处理与异常状态的查看：

- 日批 / 任务执行状态
- 人工处理日批异常的能力（重跑、跳过、补偿）
- 人员管理任务的进度

## 页面

```
pages/system-monitoring/
├── day-of-monitoring.vue            # 日批监控
├── daily-batch-manual-processing.vue # 日批人工处理
├── person-management-task.vue       # 人员管理任务
└── components/                      # 监控页内部组件
```

## Service

- `services/system-monitoring/day-of-monitoring-service.ts` — 日批查询、状态变更。

## 监控数据来源

- 业务侧的监控由 `day-of-monitoring-service` 取自后端聚合接口。
- 前端运行时监控走 [Sentry + ARMS](../references/monitoring-stack.md)，与本模块不同。
