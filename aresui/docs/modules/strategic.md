# strategic — 策略管理与智能催收

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/pages/strategic-manage` + `src/pages/labeling-strategy` + `src/pages/smart-collection` |
| Server | `src/config/server/strategic-manage/` |
| 路由 | `src/router/strategic-manage.route.ts`、`labeling-strategy-config.route.ts`、`smart-collection.route.ts`、`tatics-manage.route.ts` |

## 业务定位

围绕案件 / 客户的"分类 + 调度"能力：

- **策略管理**：日期策略、实体 ID 策略、移除规则。
- **打标策略**（labeling-strategy）：案件 / 客户标签的设定与委外结算策略。
- **智能催收**（smart-collection）：智能信函、邮件、短信批量发送。

## 页面

```
pages/strategic-manage/
├── division-date-strategy.vue       # 分案日期策略
├── entity-id.vue                    # 实体ID策略
├── list-removed.vue                 # 移除清单
└── rule-removed.vue                 # 移除规则

pages/labeling-strategy/
├── labeling-strategy-config.vue     # 标签策略配置
├── strategy-config.vue              # 通用策略配置
├── outsource-commission.vue         # 委外佣金策略
└── outsource-settle.vue             # 委外结算策略

pages/smart-collection/
├── letter-collection.vue            # 智能信函催收
├── mail-collection.vue              # 智能邮件催收
└── message-collection.vue           # 智能短信催收
```

## Controller

| Controller | 用途 |
|------------|------|
| `date-strategy.controller.ts` | 日期策略 |
| `entity-id.controller.ts` | 实体 ID 策略 |

智能催收的发送接口主要走 `template-manage` 与 `common-service` 的批量发送 controller。

## 智能催收消息流

```mermaid
sequenceDiagram
    participant Op as 运营
    participant Page as smart-collection/*.vue
    participant Tpl as template-manage
    participant Tactic as 策略
    participant MQ as 消息中心

    Op->>Tpl: 维护短信 / 邮件 / 信函模板
    Op->>Tactic: 配置打标策略（labeling-strategy）
    Op->>Page: 选择标签 + 模板 + 发送时机
    Page->>MQ: 提交批量任务
    MQ-->>Page: 任务状态（在 store/modules/message-collection.store.ts）
```

## Store 关联

- `store/modules/message-collection.store.ts`：智能短信批量任务的进度与列表缓存。

## 注意

- 路由 `tatics-manage.route.ts` 是历史拼写遗留，对应"策略管理"（typo: tactics → tatics），改名涉及发布兼容，待迁移。
- 策略 / 标签创建后通常会被催收作业台与分案管理消费，修改字段时注意下游消费方。
