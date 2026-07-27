# common-infrastructure — 通用基建

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/core/` + `src/utils/` + `src/extension/` + `src/store/` + `src/router/` + `src/layouts/` + `src/components/common/` |

聚合一切跨业务模块的能力：依赖注入、HTTP、路由、布局、Store、过滤器、指令、插件、公共组件。

## core/

| 文件 | 说明 |
|------|------|
| `core/bootstrap/index.ts` | 启动入口：先 base.init → 后 plugin.init |
| `core/bootstrap/base.init.ts` | 注册 vue-inject、过滤器、指令、插件 |
| `core/bootstrap/plugin.init.ts` | 启动期数据：字典、用户、资源 |
| `core/bootstrap/store.init.ts` | `updateUserData / getDictData / updateBusinessData` |
| `core/decorator.ts` | 装饰器集：`@Inject` `@Dependencies` `@Debounce` `@Layout` `@Auth` `@Extend` |
| `core/service.ts` | Service 基类（含单例 `getInstance()`） |
| `core/provide.ts` | 依赖提供器 |
| `core/mixins.ts` | 全局 mixin |

`@Debounce(500)`：通过 `setTimeout` 实现的简单防抖；触发期间返回 `rxjs.empty()`，要求被装饰的方法返回 Observable。

## utils/

HTTP 与跨业务工具：

| 工具 | 用途 |
|------|------|
| `net.service.ts` | HTTP 统一入口，URL 拼接见 ARCHITECTURE.md |
| `request.ts` | axios 底层封装 |
| `storage.service.ts` | localStorage / sessionStorage 抽象 |
| `filter.service.ts` | 过滤器服务（金额、时间、字典翻译） |
| `dict.service.ts` | 数据字典查询 |
| `city.service.ts` / `coordinate.service.ts` | 城市与坐标 |
| `sort.service.ts` / `sort.ts` | 表头排序参数序列化 |
| `page.service.ts` / `page.services.ts` | 分页参数工具 |
| `date-range.utils.ts` / `datetable.service.ts` | 时间范围处理 |
| `helper.service.ts` / `common.service.ts` | 通用工具 |
| `validator.service.ts` | 表单校验 |
| `softphone.service.ts` | 软电话 |
| `websocket.service.ts` | WebSocket 工具 |
| `sentry.services.ts` | Sentry 初始化 |
| `arms.service.ts` | 阿里 ARMS 初始化 |
| `logReport.ts` | 自定义日志上报，挂载到 `window.$logReport` |
| `duyan.service.ts` | beforeunload 处理 |
| `fileDownload.ts` | 文件下载 |
| `nullStringToUndefined.ts` | 字符串 null 转 undefined（提交表单常用） |
| `contact-info-utils.ts` | 联系人信息处理 |
| `case-pool.ts` / `collection.service.ts` | 案件池与催收通用 |
| `directives.service.ts` | 指令服务 |
| `lodash.service.ts` | lodash 局部封装 |
| `getUserLocalIP.ts` | 获取本机 IP |
| `observeNetworkChange.ts` | 网络变化监听 |
| `options.ts` | 选项常量 |
| `devtoolsDetector/` | 防 DevTools |
| `authControl/` | 权限工具 |
| `reminder.service.ts` | 提醒 |
| `mediation-workbench/` | 调解工作台工具 |

## extension/

| 文件 | 用途 |
|------|------|
| `filter.ts` | 全局过滤器导出（如 `currencyFormat`、`dateFormat`） |
| `directive.ts` / `directives.js` | 全局指令（如 `v-auth`、`v-loading-text`） |
| `global-register.ts` | 全局组件注册（公共业务组件） |
| `plugin/index.ts` | 插件聚合 |
| `plugin/dict.plugin.ts` | 字典插件 |
| `plugin/city.plugin.ts` / `coordinate.plugin.ts` | 城市、坐标 |
| `plugin/filter.plugin.ts` / `helper.plugin.ts` / `validator.plugin.ts` | 过滤器、辅助、校验 |
| `plugin/message.plugin.ts` / `reminder.plugin.ts` | 全局消息、提醒 |
| `plugin/common.plugin.ts` / `reset.plugin.ts` | 通用、重置 |

## store/

```
store/
├── index.ts                    # Vuex Store + vuex-persistedstate(session)
├── state.ts                    # 根 state：userToken、userData、ready、layout、resourcesData…
├── mutations.ts / actions.ts / getters.ts
└── modules/
    ├── workspace.store.ts       # 作业台“工位”状态
    ├── system-manage.store.ts
    ├── case-manage.store.ts
    ├── case-allot.store.ts
    ├── case-back.store.ts
    ├── collection-execution.store.ts
    ├── call-center.store.ts
    ├── collection-workbench.store.ts
    ├── mediation-workbench.store.ts
    ├── softphone.store.ts
    ├── workCall.store.ts (work-call)
    ├── message-collection.store.ts
    ├── sort.store.ts
    └── cloud-phone.store.ts
```

- 持久化：除 `ready` / `layout` 之外的 mutation 都会被持久化到 `sessionStorage`，key=`vuex`。
- 跨标签页：sessionStorage 不跨标签，新窗口需要重新登录。

## router/

`router/index.ts` 总装；按业务域拆分到 `*.route.ts`：
- 登录守卫读取 `store.state.userToken`。
- NProgress 进度条。
- 启动时 `bootstrap` 会先初始化 store，再 mount。

## layouts/

- `default.layout.vue`：普通页面（含菜单、面包屑、header）。
- `workspace.layout.vue`：作业台沉浸式布局。
- 组件通过 `@Layout('workspace')` 装饰器声明使用的布局。

## components/common/

跨业务共用组件，重点：

| 组件 | 用途 |
|------|------|
| `data-form.vue` | 通用筛选表单 |
| `data-box.vue` / `data-box-v2.vue` / `data-box-page-pick.vue` / `data-box-page-pick-queueList.vue` | 通用列表 + 分页 + 排序（**首选**） |
| `data-selection.vue` / `data-tree.vue` / `data-tree-node.vue` | 选择器、树 |
| `case-excel-import.vue` / `case-excel-import-new.vue` | Excel 导入 |
| `case-marker.vue` / `case-total-info.vue` | 案件标记、汇总 |
| `file-upload.vue` / `view-attach-list.vue` | 上传 / 附件列表 |
| `time-search.vue` / `date-range`-related | 时间筛选 |
| `area-selection.vue` / `map.vue` | 地区、地图 |
| `money-input.vue` / `number-range.vue` | 金额、数字范围 |
| `label-container.vue` / `label-item.vue` / `shuttle-box.vue` | 标签容器、穿梭框 |
| `svg-icon.vue` | SVG icon（搭配 `extends/svg.extend.js`） |
| `verify-code.vue` | 验证码 |
| `common-title.vue` | 通用标题 |

`DataTree.md` 是 `data-tree.vue` 的使用说明文档（保留）。

## 启动顺序

```mermaid
sequenceDiagram
    participant Main as main.ts
    participant TraceSdk as TraceSdk
    participant Boot as bootstrap
    participant Base as base.init
    participant Plugin as plugin.init
    participant Sentry as Sentry/ARMS
    participant Vue as new Vue()

    Main->>TraceSdk: new TraceSdk('aresui','ares',false,true).init()
    Main->>Boot: bootstrap({store, router})
    Boot->>Base: 注册 vue-inject + 过滤器 + 指令 + 插件
    Boot->>Plugin: 拉取用户/字典/资源
    Main->>Sentry: NODE_ENV !== development 时初始化
    Main->>Sentry: initArms()
    Main->>Vue: new Vue({...}).$mount("#app")
```
