# quality-score — 模块质量评分

> 评分维度：代码质量 / 类型安全 / 测试覆盖 / 文档完整度。等级 A（优）→ F（不及格）。
> 本次评分基于代码结构与既有问题盘点的快速判断，**仅作改造优先级参考**，不代表绝对优劣。
> 评分时间：2026-05-12。

| 模块 | 代码质量 | 类型安全 | 测试覆盖 | 文档 | 备注 |
|------|:--------:|:--------:|:--------:|:----:|------|
| collection-workbench | C | C | F | B | SIM 接口内联在 service 内（历史），多块状态管理；详见 [模块文档](../modules/collection-workbench.md) |
| mediation-workbench | C | C | F | B | 与催收作业台高度对称，但部分 service 命名不一致 |
| case-management | B | C | F | B | 命名混乱（stop-collection vs stay-manage） |
| division-manage | B | B | F | B | 标准化程度较高；empty-run 历史分页 bug 已盘点 |
| outsource | C | C | F | B | 页面数量多，命名约定较好 |
| strategic | C | C | F | C | `tatics-manage.route.ts` typo 遗留 |
| template-manage | B | B | F | B | 模板编辑器依赖 vue-quill-editor |
| legal-collection | C | C | F | B | 路由命名分散，跨条线对照难度大 |
| customer | C | C | F | C | 客户标签 / 案件标签易混淆 |
| system-manage | B | B | F | B | controller 拆分清晰，子目录页面规范 |
| system-monitoring | B | B | F | B | 规模小；服务名 `day-of-monitoring-service.ts` 命名不规范 |
| report-dashboard | C | C | F | B | echarts + v-charts 混用 |
| workorder | C | B | F | B | 规模小 |
| integrated-query | C | C | F | B | 列表多，必须复用 data-box |
| queue-traffic | C | C | F | C | 预测外呼相关字段散落 |
| approval-misc | D | C | F | C | 跨业务杂项；coilin-manage 拼写遗留 |
| common-infrastructure | B | B | F | A | 核心基建，本次文档化最完整 |

## 整体观察

- **测试覆盖：F**（项目目前未引入前端测试体系）。推进方式见 [tech-debt](../backlog/tech-debt.md)。
- **类型安全：B-C**：大部分组件 `model: any = {}` 起步，存在改造空间。
- **历史包袱**：拼写遗留 (`coilin`, `tatics`, `broadcase`, `resource_manage`) 需保留以免破坏路由。

## Gaps

- 缺少单元 / 集成 / E2E 测试评分依据，目前一律 F。
- 模块边界划分目前是文档作者主观判断，未与团队对齐。
