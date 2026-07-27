# queue-traffic — 队列与流量配置

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/pages/queue-manage` + `src/pages/traffic-settings` |
| Service | `src/services/traffic-settings/` |
| 路由 | `src/router/queue-manage.route.ts`、`traffic-settings.route.ts`、`inrushcase-manage.route.ts`、`flow-manage.route.ts` |

## 业务定位

催收作业的"调度层"配置：

- **队列管理**（queue-manage）：律师函队列、出件队列、精简队列、机器人队列、自催队列。
- **流量设置**（traffic-settings）：AI 参数、AI 支持策略、亿迅电话流量、预测外呼策略。

## 队列页面

```
pages/queue-manage/
├── lawsuit-queue-list.vue            # 律师函队列
├── out-queue-list.vue                # 出件队列
├── pithy-queue-list.vue              # 精简队列
├── robot-queue-list.vue              # 机器人队列
├── zicui-queue-list.vue              # 自催队列
└── common/                           # 公共队列组件
```

## 流量设置页面

```
pages/traffic-settings/
├── ai-parameter-configuration-config/ # AI 参数配置
├── ai-support-strategy-config/        # AI 支持策略
├── duyan-telephone-traffic/           # 亿迅电话流量
├── predictive-outbound-call-add.vue   # 新建预测外呼
├── predictive-outbound-call-addcondition.vue # 新建预测条件
└── predictive-outbound-call-strategy.vue # 预测外呼策略
```

## 注意

- AI 智能催收的对话页面在 `components/workspace/work-ai-call.vue` + `ai-chat-message.vue`，与流量配置的关系是"配置参数 → 作业台生效"。
- 预测外呼号码白名单走 `.env.*` 中的 `VUE_APP_FORECAST_NUMBER`（如 `70018,70029`）。
- 智能催收 iframe 地址：`VUE_APP_AI_IFRAME_URL`。
