# division-manage — 分案管理

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/pages/division-manage` |
| Server | `src/config/server/division-service/` |
| Service | `src/services/division-service/` |
| Store | `store/modules/case-allot.store.ts` |
| 路由 | `src/router/division-manage.route.ts` |

## 业务定位

负责将案件按规则码（rules-code）分发至不同作业团队 / 经办，以及对分案规则进行配置与试跑（empty-run / test-run）。

## 页面

```
pages/division-manage/
├── allocation-result.vue            # 分配结果
├── assist-rules-code-config.vue     # 协催规则码配置
├── bpo-import.vue                   # BPO 导入
├── empty-run.vue                    # 空跑（不下发，仅生成预览）
├── empty-run-detail.vue             # 空跑详情
├── rules-code-config.vue            # 规则码配置主页
├── rules-code-some.vue              # 部分规则码配置
├── rules-code-upload.vue            # 规则码上传
└── test-run.vue                     # 测试运行
```

## Controller 与 Service

| Controller | 用途 |
|------------|------|
| `allocation-result.controller.ts` | 查询分配结果 |
| `allot-case.controller.ts` | 案件分配执行 |
| `assist-rules-code-config.controller.ts` | 协催规则码 |
| `bpo-import.controller.ts` | BPO 导入 |
| `rules-code-config.controller.ts` | 规则码配置 |

每个 controller 对应同名 `services/division-service/*.service.ts`，规范化程度较高。

## 分案流程

```mermaid
sequenceDiagram
    participant U as 运营
    participant Cfg as rules-code-config.vue
    participant Test as test-run.vue / empty-run.vue
    participant Allot as allot-case.controller
    participant Pool as 案件池

    U->>Cfg: 配置规则码（区域、客群、金额段…）
    U->>Test: 选择规则码 + 案件池触发试跑
    Test->>Allot: emptyRun(params)
    Allot-->>Test: 生成 empty-run-detail（不下发）
    U->>Test: 确认预览结果
    U->>Allot: 正式分配
    Allot->>Pool: 写入新归属
    Allot-->>U: allocation-result.vue 显示
```

## 注意

- `empty-run.vue` / `empty-run-detail.vue` 历史上存在分页未重置 page 的问题，详见 [分页重置问题](../history/2026-03-25-pagination-reset-issues.md)；正确实现参考 `pages/system-manage/phone-account-manage.vue` 或 `components/common/data-box.vue`。
- 规则码上传 (`rules-code-upload.vue`) 使用 `components/common/case-excel-import-new.vue`。
- 协催规则码独立于普通规则码，由 `assist-*` 命名区分；不要复用 controller。
