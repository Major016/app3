# integrated-query — 综合管理与综合查询

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/pages/integrated-management` + `src/pages/synthesize-query-manage` |
| Service | `src/services/integrated-management/` |
| 路由 | `src/router/integrated-management.route.ts`、`synthesize-query.route.ts`、`case-search.route.ts`、`my-page.route.ts` |

## 业务定位

跨域查询入口，用于运营 / 风控 / 客服快速定位案件、跟进、流水：

- **综合管理**（integrated-management）：账单、扩展、外访、客户标签轨迹、历史客户、历史工作台、入呼、综合查询、律师函流水、线下还款、短信流水、用户控制、wb 树形选择。
- **综合查询**（synthesize-query-manage）：案件 / 跟进记录 / 还款 / 短信 / 邮件 / 微信 / 入呼 / 历史轨迹 / APP / 策略 / 标签等记录查询。

## 综合管理页面

```
pages/integrated-management/
├── bank-statement-query/             # 账单查询
├── case-flow-inquiry.vue             # 案件流转查询
├── customer-label-track-query.vue    # 客户标签轨迹
├── extension-query/                  # 扩展查询
├── history-client.vue                # 历史客户
├── history-workbench/                # 历史工作台
├── inbound-query.vue                 # 入呼查询
├── integrated-query.vue              # 综合查询入口
├── lawyer-letter-flow-inquiry.vue    # 律师函流水
├── offline-repayment-management/     # 线下还款
├── sms-flow-inquiry.vue              # 短信流水
├── user-control.vue                  # 用户控制
└── wb-tree-select/                   # 工作台树形选择
```

## 综合查询页面

```
pages/synthesize-query-manage/
├── case-info-query.vue               # 案件信息查询
├── case-record-query.vue             # 案件跟进记录
├── case-record-back-query.vue        # 案件跟进回查
├── case-return-query.vue             # 案件回案查询
├── query-case-out-record.vue         # 案件外发记录
├── query-case-turn-record.vue        # 案件流转记录
├── repayment-record-query.vue        # 还款记录
├── message-record-query.vue          # 短信记录
├── message-send-record-query.vue     # 短信发送记录
├── email-record-query.vue            # 邮件记录
├── weChat-record-query.vue           # 微信记录
├── inbound-query.vue                 # 入呼查询
├── historical-track-query.vue        # 历史轨迹
├── app-record-query.vue              # APP 记录
├── strategy-allot-record-query.vue   # 策略分配记录
├── account-tag-track-query.vue       # 账户标签轨迹
├── customer-tag-track-query.vue      # 客户标签轨迹
├── flow-report.vue                   # 流水报表
├── record-query.vue                  # 通用记录查询
└── common/                           # 公共查询组件
```

## 注意

- 综合查询是 IO 密集型页面，所有列表都依赖 `components/common/data-box.vue` 提供分页排序，**新加页面必须复用 data-box 以避免分页重置漏洞**（参见 [pagination-reset-issues](../history/2026-03-25-pagination-reset-issues.md)）。
- 账户标签轨迹和客户标签轨迹在两个模块都有入口，业务规则一致，注意不要重复实现。
