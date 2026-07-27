# report-dashboard — 报表与仪表盘

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/pages/report-manage` + `src/pages/dashboard` + `src/pages/dashboard.vue` |
| 路由 | `src/router/report-manage.route.ts`、`dashboard.route.ts` |
| 通用组件 | `src/components/dashboard/` |
| 图表库 | echarts 4 + v-charts 1.19 |

## 业务定位

- **仪表盘**：按角色细分的工作概览（管理员 / 电催 / 上门 / 法催）。
- **报表**：催收日报、提成、绩效、还款、车辆入库。

## 页面

```
pages/dashboard/
├── admin.vue                       # 管理员仪表盘
├── tel-admin.vue                   # 电催管理员
├── visit-admin.vue                 # 上门管理员
└── legal-admin.vue                 # 法催管理员

pages/dashboard.vue                 # 仪表盘入口（按角色路由）

pages/report-manage/
├── collect-days-report.vue         # 催收日报
├── commission-report.vue           # 提成
├── performance-report.vue          # 绩效
├── repayment-report.vue            # 还款
└── warehousing-vehicle-report.vue  # 车辆入库
```

## 图表使用约定

- 优先使用 `v-charts`（基于 echarts 封装），需要复杂交互时再降级到 `vue-echarts` / 原生 echarts。
- 大数据量列表导出走后端，避免前端聚合。

## 注意

- 仪表盘加载时机：登录后由路由根据角色重定向到对应 admin 页，菜单为权限子集。
- 报表导出文件大小：服务端有上限，前端不要再做 client-side 切分。
