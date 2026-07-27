# case-management — 案件管理

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/pages/case-import` + `src/pages/case-verify-manage` + `src/pages/common-casespool-manage` + `src/pages/stop-collection-manage` + `src/pages/cancellation-management` + `src/pages/co-urging-management` |
| 关联 Service | `services/dataimp-service`、`services/management-service`（部分） |
| Store | `store/modules/case-manage.store.ts`、`case-allot.store.ts`、`case-back.store.ts` |
| 通用组件 | `components/case-import/`、`components/case-verify-manage/`、`components/case-back/`、`components/common/case-excel-import.vue`、`case-marker.vue`、`case-total-info.vue` |

## 业务定位

围绕案件的全生命周期管理：

- **案件导入**：客户管理、引入案件、未分配案件池、已收回案件、还款确认、剔回池、自定义催收池、导出明细。
- **案件核查**：案件核查页面 `case-verify.vue`。
- **公共案件池**：信用修复案件、强抢回案件。
- **停催管理**：客户级停催、电话停催、短信停催。
- **协催管理**（co-urging）：催收中案件、调查案件、诉讼案件、留案管理、调查留案、诉讼留案。
- **注销管理**：注销案件。

## 关键页面

```
pages/case-import/
├── client-manage.vue                # 客户管理
├── introduction-case.vue            # 引入案件
├── undistributed-case.vue           # 未分配案件池
├── recovered-case.vue               # 已收回案件
├── repayment-confirmation.vue       # 还款确认
├── cull-pool.vue                    # 剔回池
├── custom-case-collection.vue       # 自定义催收池
└── export-detail.vue                # 导出明细

pages/case-verify-manage/
└── case-verify.vue                  # 案件核查

pages/common-casespool-manage/
├── credit-repair-case.vue           # 信用修复案件
└── robbery-case.vue                 # 强抢回案件

pages/stop-collection-manage/
├── customer-stop-manage.vue         # 客户停催
├── phone-stop-manage.vue            # 电话停催
├── sms-stop-manage.vue              # 短信停催
└── components/                      # 停催专用子组件

pages/cancellation-management/
└── cancellation-case.vue            # 注销案件

pages/co-urging-management/
├── collecting-cases.vue             # 催收中案件
├── investigation-case.vue           # 调查案件
├── investigation-stay-manage.vue    # 调查留案
├── lawsuit-case.vue                 # 诉讼案件
├── litigation-stay-manage.vue       # 诉讼留案
└── stay-manage.vue                  # 留案管理
```

## 案件流转

```mermaid
flowchart LR
    Imp[案件导入] --> Pool[未分配案件池]
    Pool --> Div[分案管理<br/>division-manage]
    Div --> Tel[电催池] & Visit[上门池] & Legal[法务池]
    Tel & Visit & Legal --> Verify[案件核查]
    Verify --> Stop[停催 / 留案]
    Verify --> Back[回案 / 收回]
    Back --> Repay[还款确认]
    Stop --> Cancel[注销]
```

## 常见操作

- **导入 Excel**：复用 `components/common/case-excel-import-new.vue`（新版）或 `case-excel-import.vue`（旧版）。
- **案件标记 / 信息汇总**：`components/common/case-marker.vue` + `case-total-info.vue`。
- **数据列表**：统一通过 `components/common/data-box.vue` / `data-box-v2.vue` 渲染，内置分页与 size-change 重置逻辑（参见历史 [分页重置问题](../history/2026-03-25-pagination-reset-issues.md)）。
- **跨阶段跳转**：通过 `case-manage.store.ts` 中的 `currentCase` 等字段在多个页面间传递案件上下文。

## 注意

- 命名混乱遗留：`stop-collection-manage` 与 `co-urging-management/stay-manage.vue` 都涉及"停催/留案"概念，业务上对应不同环节，修改时务必先看页面用途。
- `bak/` 目录中的页面是历史归档，**不要往里加新代码**。
