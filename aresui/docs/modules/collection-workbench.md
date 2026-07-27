# collection-workbench — 催收 / 调解作业台

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/pages/collection-workbench` + `src/pages/mediation-workbench` + `src/components/workspace` |
| 依赖服务 | `collection-workbench` / `mediation-workbench`（同名 controller 与 service） |
| 路由 | `/collection-workbench`、`/mediation-workbench/:id` 等 |
| 布局 | `workspace.layout.vue` |
| Store | `store/modules/collection-workbench.store.ts`、`mediation-workbench.store.ts`、`workspace.store.ts`、`work-call.store.ts` |
| 入口组件 | `pages/collection-workbench/collection-workbench.vue`、`pages/mediation-workbench/mediation-workbench.vue` |

## 业务定位

催收 / 调解作业台是一线经办的核心作业页面，承担：

- 案件信息浏览（基本信息、还款、联系人、卡片、协议、留言等模块）
- 跟进作业（电话、短信、邮件、信函、上门）
- 软电话（亿迅 + 云手机）外呼与振铃
- 减免申请、代扣登记、协商还款
- 公告 / 任务 / 提醒 / AI 智能对话
- 工作手机 / SIM 卡槽状态（详见历史 [REQ-4811 双卡双待](../history/2026-02-27-REQ-4811-dual-sim-workphone/)）

催收（collection）与调解（mediation）共用同一套作业组件骨架；两个目录下结构高度对称，业务规则在 service 层差异化。

## 关键目录

```
src/pages/collection-workbench/
├── collection-workbench.vue        # 入口
├── case-info-module/               # 案件信息子模块（联系人、协议、留言…）
├── components/                     # 作业台内部组件
├── dialog/                         # 作业相关弹窗
├── contact-info.vue                # 联系人录入
├── cloud-phone-sms.vue             # 云手机短信
└── count-down.vue                  # 通话计时

src/pages/mediation-workbench/
├── mediation-workbench.vue
├── case-info-module/
├── components/
├── dialog/
├── flowing-module/                 # 流转模块（含分页相关 size-change 复用）
├── send-phone-sms.vue / send-sms.vue
├── sms-phone-customer-stop-manage.vue
└── loading-page.vue

src/components/workspace/           # 跨作业台共享的“工位”组件
├── work-header.vue                 # 顶部栏（用户、消息、卡槽）
├── work-phone-operate.vue          # 工作手机弹窗（含双卡双待 SIM 切换）
├── work-call.vue / work-call-modal.vue / work-incoming-call.vue
├── work-message.vue / work-newmessage.vue / work-message-legal.vue
├── work-task.vue / work-reminder.vue
├── work-seater.vue                 # 坐席状态
├── cloud-phone-operate/            # 云手机操作
├── badge / my-badge.vue            # 角标 / 我的徽章
├── ai-chat-message.vue / work-ai-call.vue
├── manual-payment-deduction.vue    # 手动代扣
├── derate-user-info.vue            # 减免用户信息
└── system-broadcase-carousel.vue   # 系统公告轮播
```

## Service 列表

`src/services/collection-workbench/` 与 `src/services/mediation-workbench/` 镜像组织，主要服务：

| Service | 职责 |
|---------|------|
| `collection-workbench.service.ts` / `mediation-workbench.service.ts` | 作业台主流程（载入案件、提交跟进等） |
| `case-info-space.service.ts` | 案件信息空间（左侧信息区） |
| `case-follow-space.service.ts` | 跟进作业空间（电话/短信/邮件等记录），含工作手机 / SIM 卡槽相关接口（部分接口在 service 内联 `server` 对象） |
| `history-workbench.service.ts` | 历史作业台（已结案件回看） |
| `person-workbench.service.ts` | 个人维度数据 |
| `consult-repay.service.ts` | 协商还款 |
| `lifecycle-pressure-modal.service.ts` | 生命周期压力弹窗 |
| `derate-apply-modal.service.ts`（mediation） | 减免申请 |
| `risk-info.service.ts`（mediation） | 风险信息 |
| `strengthen-notary-service.ts`（mediation） | 公证强化 |

## 外围作业页（非作业台但归属同业务域）

| 路径 | 业务 |
|------|------|
| `pages/telephone-collection-manage/*.vue` | 电催各案件池（个人 / 团队 / 已收回 / 已和解 / 已停催 / 待催收 / 已退案） |
| `pages/tel-collection-manage/*.vue` | 电催公共案件池（全量 / 个人 / 已和解 / 团队） |
| `pages/visit-collection-manage/*.vue` | 上门催收各案件池 + `visit-monitor.vue` 监控 |
| `pages/legally-collection-manage/*.vue` | 法务催收（同上结构，详见 [legal-collection.md](./legal-collection.md)） |

## 工作手机 / SIM 卡槽

- 工作手机弹窗组件：`components/workspace/work-phone-operate.vue`。
- 现状：催收与调解两套 `case-follow-space.service.ts` 各持有一份 SIM 接口实现，**接口配置内联在 service 方法内**（非 `config/server/` 标准做法，属历史决策）。
- 双卡双待方案：见 [history/2026-02-27-REQ-4811-dual-sim-workphone/03-design.md](../history/2026-02-27-REQ-4811-dual-sim-workphone/03-design.md)。
- 封停状态由 `/ares/api/workPhone/isSuspend` 5 分钟轮询（`work-phone-operate.vue:707-711`）。

## 软电话与云手机

```mermaid
flowchart LR
    Comp[作业台组件] -- 外呼 --> Call[work-call.vue]
    Comp -- 振铃 --> InCall[work-incoming-call.vue]
    Call -->|softphone.service.ts| Softphone[亿迅 sockjs+stompjs]
    Call -->|cloud-phone-operate| CloudPhone[云手机服务]
    Comp -- 状态 --> WorkCall[work-call.store.ts]
    Comp -- 当前手机号 --> UserData[store.userData.workPhoneNumber]
    UserData -.被 Watch--> Comp
```

- 软电话：`utils/softphone.service.ts` + `store/modules/softphone.store.ts`，地址走 `VUE_APP_SOFTPHONE_SERVER`。
- 云手机：`store/modules/cloud-phone.store.ts` + `components/workspace/cloud-phone-operate/`。
- 呼叫中心 WebSocket：`VUE_APP_CALLCENTER_SOCKET`。

## 状态管理

`workspace.store.ts` 维护作业台开屏所需的"工位"状态（提醒、任务、消息、当前案件等），登录后由 `bootstrap/store.init.ts` 触发刷新。`workCall` / `cloudPhone` / `softphone` 各持有通话相关状态，跨作业台共享。

## 常见任务

- **新增跟进作业类型**：在 `case-follow-space.controller.ts` 增加 action → 对应 service 方法 → 接入 `case-info-module/` 或 `dialog/` 里的子组件。
- **修改外呼逻辑**：先看 `work-call.vue` / `work-phone-operate.vue`；判断当前 SIM 卡槽用 `store.userData.workPhoneNumber`。
- **新增弹窗**：放 `dialog/` 下，命名按业务动词；优先复用 `components/common/data-form.vue`。
- **作业台跨催收/调解差异**：注意两边 service 同名但实现不同，需同步修改。
