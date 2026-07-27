# tech-debt — 技术债

> 持续维护中。新增条目时按 ID 递增，状态 `Open` / `Resolved`，严重程度 High/Medium/Low。

| ID | 描述 | 严重程度 | 模块 | 状态 | 备注 |
|----|------|---------|------|------|------|
| TD-001 | 没有前端测试体系（单测 / 集成 / E2E 一律缺失） | High | 全局 | Open | 任何重构都缺少 regression 网；推进方式：先在公共组件（data-box、data-form）补单测 |
| TD-002 | TypeScript 版本停留在 3.5，且大量 `any` | Medium | 全局 | Open | 升级到 4.x 涉及 vue 2 类型生态；建议先迁移到 5.x ts + vue 2.7 |
| TD-003 | Vue 2 → Vue 3 演进路线未规划 | High | 全局 | Open | Vue 2 已 EOL；建议沿 Vue 2.7 → Vue 3 + 组合式 API 渐进 |
| TD-004 | Element UI 2.x（含本地 patch）维护成本上升 | Medium | 全局 | Open | 与 Vue 3 升级联动评估 Element Plus |
| TD-005 | tslint 已废弃 | Medium | 全局 | Open | 迁移到 ESLint + @typescript-eslint，规则参考 prettier |
| TD-006 | `optimization.minimize: false` | Medium | 构建 | Open | bundle 体积大，需要确认是否仍因第三方库兼容性必须；推进：分包验证 minify |
| TD-007 | `services/collection-workbench/case-follow-space.service.ts` 等内联 `server` 对象 | Medium | collection-workbench | Open | 工作手机相关接口未走标准 `config/server/*` 流程，统一时需同时改动两套 service |
| TD-008 | 命名拼写历史遗留：`coilin-manage`、`tatics-manage.route.ts`、`broadcase-carousel`、`resource_manage` 等 | Low | 多模块 | Open | 改名涉及路由破坏，等下次大版本统一处理 |
| TD-009 | `src/pages/bak/` 历史归档残留 | Low | 全局 | Open | 与产品确认确认无引用后整体删除 |
| TD-010 | 分页未重置 page 历史漏洞 | Medium | division-manage | Open | 详见 [pagination-reset-issues](../history/2026-03-25-pagination-reset-issues.md) |
| TD-011 | `axios 0.18` 过旧 | Medium | 全局 | Open | 升级到 1.x 与 NetService 拦截器一并改造 |
| TD-012 | `date-fns 1.30` 远落后于现代版本 | Low | 全局 | Open | 升级到 2.x/3.x 时注意 API breaking |
| TD-013 | webpack 4 + @vue/cli-service 3 | Medium | 构建 | Open | 迁移到 webpack 5 / vite 与 Vue 3 升级合并 |
| TD-014 | RxJS 6 在 service 与组件间使用方式不统一（Promise 与 Observable 混用） | Medium | services / utils | Open | 与组合式 API 改造一起评估 |
| TD-015 | 客户标签 / 案件标签语义重叠 | Low | customer / strategic | Open | UED + 产品对齐命名规范 |
| TD-016 | sessionStorage 持久化策略未文档化 | Low | store | Open | 写到 `docs/modules/common-infrastructure.md` 中明确字段白名单 |
| TD-017 | 安全 / 合规清单缺失 SLA | Medium | standards | Open | 详见 [security.md Gaps](../standards/security.md#gaps) |

## 退役历史

> 当某条 TD 解决后，移动到此小节并附上提交哈希。当前为空。
