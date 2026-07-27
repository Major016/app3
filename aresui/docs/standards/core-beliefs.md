# core-beliefs — 核心信念与编码原则

## 1. Agent-first 文档

- CLAUDE.md = 入口索引；细节进 `docs/`。
- 路径、文件、命令一律可点击 / 可复制粘贴。
- 任何 agent 通过 CLAUDE.md 5 分钟内能找到相关代码或运行手册。

## 2. 单文件单职责

- `services/*` 不写 UI；`pages/*` 不写 HTTP；`config/server/*` 不写运行时逻辑。
- 出现"哪里都行"的工具，归到 `utils/` 并按业务收敛到子目录。

## 3. TypeScript 严格度

- `strictNullChecks: true`，所有可能为 `null` 的返回必须显式处理。
- 不使用 `any` 作为函数签名；内部状态可以暂时 `any: any`，但需注释 TODO。
- 实体类型放在 `types/` 或就近文件，禁止跨文件复制粘贴 interface。

## 4. 状态最小化

- 优先 props / 局部 state；只有跨页面 / 跨组件场景才进 Vuex。
- Store 模块以业务域命名，禁止"全局共享数据池"。
- 任何持久化字段都要明确生命周期（sessionStorage 即用即丢）。

## 5. 接口调用唯一路径

- 必走 `Service.method() → NetService.send({ server, data })`，禁止直接 `axios.request`。
- 写操作统一 `@Debounce()` 装饰器；不要在组件内 `setTimeout(submit, 500)`。
- 异常处理走 NetService 的拦截器统一弹 toast，**业务代码不要重复 catch + 弹窗**。

## 6. 组件复用优先

- 列表分页 / 表格 — 用 `components/common/data-box.vue` 系列。
- 筛选表单 — 用 `data-form.vue`。
- 弹窗 — 优先 Element UI Dialog；命名按业务动词放到对应模块的 `dialog/`。
- 上传 / 附件 — 用 `file-upload.vue` / `view-attach-list.vue`。

## 7. 类组件风格

- `vue-class-component` + `vue-property-decorator`；不使用 Options API。
- 变量只声明，在 `created()` 中初始化；特殊对象可声明时赋空 `{}` / `[]`。
- `@Inject(Svc)` 注入；`@Watch` 监听；`@Debounce(ms)` 防抖；`@Auth(code)` 权限。

## 8. 命名约定

- 目录、文件、变量、CSS class — kebab-case。
- 接口名 / 类型 / 类 — PascalCase。
- 常量 — UPPER_SNAKE。
- 路由 path — kebab-case，懒加载组件用 `() => import(...)`。

## 9. 提交规范

- Conventional Commits：`feat(REQ-xxxxx):`、`fix(BUG-xxxxx):`、`refactor:` 等。
- pre-commit 自动执行 `npm run lint`，禁止 `--no-verify` 跳过。
- 一个 PR 一个意图，避免"顺手改"。

## 10. 文档同步

- 改动结构性能力（新增模块 / 通用组件 / 装饰器）必须同步更新对应 `docs/modules/*.md`。
- 需求级变更走 `docs/history/YYYY-MM-DD-REQ-XXXX*`。
- 不要在代码里写"为什么这样做"的长注释，进 `docs/`。
