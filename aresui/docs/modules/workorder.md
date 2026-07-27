# workorder — 工单与消息

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/pages/workorder-manage` + `src/pages/message-notice` |
| 路由 | `src/router/workorder-manage.route.ts`、`message-notice.route.ts` |
| 通用组件 | `src/components/workorder-component/` |

## 业务定位

- **工单管理**（workorder-manage）：处理客户投诉、内部协同工单的派发、跟进、关闭。
- **消息通知**（message-notice）：系统公告广播管理。

## 页面

```
pages/workorder-manage/
└── workorder-list.vue              # 工单列表（含详情抽屉）

pages/message-notice/
└── system-broadcast.vue            # 系统公告广播
```

## 通知流转

```mermaid
sequenceDiagram
    participant Op as 运营
    participant Bcast as system-broadcast.vue
    participant Backend as 后端
    participant Workspace as 作业台 noticeBar / system-broadcase-carousel

    Op->>Bcast: 编辑公告内容 + 生效时间
    Bcast->>Backend: 保存广播
    Backend-->>Workspace: 作业台启动期拉取 + 轮询
    Workspace-->>用户: 顶部 NoticeBar / 轮播展示
```

## 注意

- `system-broadcase-carousel.vue`（`components/workspace/`）拼写遗留为 `broadcase`，不要改，避免破坏引用。
- 工单详情中使用 `vue-quill-editor`，保存时注意富文本字段 size 限制。
