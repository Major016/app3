# ARCHITECTURE.md

## 项目定位

AresUI 是阿瑞斯贷后催收管理系统（前身 pangolin-web）的运营端 Web 应用，承载电催 / 调解 / 委外 / 法务催收等多个作业台，
以及配套的案件管理、策略、模板、客户、报表、系统配置、监控等运营子系统。

## 顶层目录布局

```
aresui/
├── src/                    # 应用源码（详见下方）
├── public/                 # 静态资源，含外部化 app.config.js
├── extends/                # webpack 扩展（别名、路由、SVG、Sentry、ARMS）
├── patches/                # patch-package 生成的补丁
├── dev/ sit/ pre/ prod/    # 各环境构建产物（约定目录，构建后由 CI 同步）
├── public/                 # 不参与 webpack 压缩的资源（含 app.config.js 等大文件）
├── vue.config.js           # 构建配置（webpack chain）
├── tsconfig.json           # TS 配置 (~ → src/ 别名、strictNullChecks)
├── tslint.json             # tslint（项目仍使用 tslint，未迁移 eslint）
├── .env.*                  # 多环境配置
├── nginx.conf              # 注意：部署使用 master 分支版本
└── docs/                   # 文档体系
```

## src/ 目录布局

```
src/
├── main.ts                 # 入口：TraceSdk → bootstrap → mixins → globalRegister → Sentry/ARMS → mount #app
├── App.vue                 # 根组件
├── core/
│   ├── bootstrap/
│   │   ├── index.ts        # 串联 base.init 与 plugin.init
│   │   ├── base.init.ts    # 注册 vue-inject、过滤器、指令、插件
│   │   ├── plugin.init.ts  # 启动级数据：字典、用户、资源
│   │   └── store.init.ts   # updateUserData / getDictData / updateBusinessData
│   ├── decorator.ts        # @Inject / @Dependencies / @Debounce / @Layout / @Auth / @Extend
│   ├── service.ts          # Service 基类（单例 getInstance）
│   ├── mixins.ts           # 全局 mixin
│   └── provide.ts          # 依赖提供器
├── router/
│   ├── index.ts            # 路由总装、登录守卫、NProgress、菜单权限
│   └── *.route.ts          # 按业务域拆分的路由模块
├── pages/                  # 菜单可达的整页（按业务域命名子目录）
├── components/             # 子页面 / 可复用业务组件（按业务域命名）
├── layouts/                # default.layout.vue / workspace.layout.vue
├── store/
│   ├── index.ts            # vuex Store + vuex-persistedstate（sessionStorage）
│   ├── state.ts / mutations.ts / actions.ts / getters.ts
│   └── modules/            # 按业务域拆分的子 store
├── services/               # 业务 Service 类，按后端 service 名分目录
├── config/
│   ├── server/             # 后端 API 声明：service/controller/action
│   ├── enum.config.ts      # 枚举与静态数据
│   └── app.config.ts       # 应用级配置（读取 public/app.config.js）
├── utils/                  # 全局工具：net、filter、storage、page、city、sort、softphone…
├── extension/
│   ├── filter.ts           # 全局过滤器注册
│   ├── directive.ts        # 全局指令注册
│   ├── directives.js
│   ├── global-register.ts  # 全局组件注册
│   └── plugin/             # Element UI 插件、字典、城市、消息等
├── assets/                 # 图片、字体等
├── icon/                   # SVG icon
├── mixins/                 # 业务级 mixin
└── types/                  # 全局类型声明
```

## 业务模块划分

以业务作业台为核心，向外延伸为配置、监控与报表：

```mermaid
flowchart LR
    subgraph 作业台
        CW[催收工作台<br/>collection-workbench]
        MW[调解工作台<br/>mediation-workbench]
    end
    subgraph 案件流
        CI[案件导入]
        DM[分案管理]
        CVM[案件核查]
        STOP[停催 / 回案]
    end
    subgraph 配套子系统
        TPL[模板管理]
        STR[策略 / 智能催收]
        OUT[委外管理]
        LEG[法务催收]
        WO[工单 / 客诉]
        CUST[客户域]
    end
    subgraph 系统层
        SM[系统管理]
        MON[系统监控]
        RPT[报表 / 仪表盘]
    end

    CI --> DM --> CW
    DM --> MW
    CW --> STOP
    MW --> STOP
    CW --> CVM
    STR --> CW
    TPL --> CW
    OUT --> LEG
    SM -.- ALL((所有模块))
    MON -.- ALL
    RPT -.- ALL
```

模块详情见 `docs/modules/*.md`。

## 关键技术栈

| 关注点 | 选型 |
|--------|------|
| 框架 | Vue 2.6.10（仍使用 Options/Class 双形态） |
| 语言 | TypeScript 3.5（`strictNullChecks: true`，target ES5） |
| 类组件 | vue-class-component 7.x + vue-property-decorator 8.x |
| UI 组件 | Element UI 2.15.6（含 patch-package 补丁） |
| 状态 | Vuex 3 + vuex-class 0.3 + vuex-module-decorators 0.9 + vuex-persistedstate（session）|
| 响应式 | RxJS 6（Service 多数返回 Observable） |
| HTTP | Axios 0.18（统一封装在 `NetService`） |
| 路由 | Vue Router 3 |
| 依赖注入 | vue-inject 2.1 |
| 软电话 | 亿迅 sockjs-client + stompjs |
| 监控 | @sentry/vue 6.14 + @arms/rum-browser 0.1 + @shuhejs/tracesdk |
| 图表 | echarts 4 + v-charts 1.19 |
| 工具 | date-fns 1.30、qs、lodash.*、bignumber.js、jsencrypt、crypto-js、md5、uuid |

## HTTP 请求链路

```mermaid
sequenceDiagram
    participant Comp as Vue 组件
    participant Svc as Service (services/*)
    participant Net as NetService (utils/net.service.ts)
    participant Server as 后端

    Comp->>Svc: this.someSvc.method(params)
    Note over Svc: @Debounce() 防抖<br/>引用 config/server/* 的 server 定义
    Svc->>Net: netService.send({ server, data })
    Net->>Net: generateRequestUrl()<br/>拼接 service/api/controller/action
    Net->>Net: 注入 token、p_u 等 query
    Net->>Server: axios.request()
    Server-->>Net: response
    Net->>Net: 拦截器：错误码、登录失效、统一 toast
    Net-->>Svc: Observable / Promise
    Svc-->>Comp: 结果
```

URL 拼接规则（见 `NetService.generateRequestUrl`）：

- 默认（`isSingleService = true`，sit/pre/prod 走 nginx 单服务）路径形如 `/api/{controller}/{action}` + 可选 `?p_u={uid}`。
- 软电话或 `isSingleService=false` 时携带 `{service}` 前缀。
- 排序参数走 `SortService.stringify`。

## 模块依赖方向

```
pages / components
       │
       ▼
   services
       │
       ▼
   utils/net.service.ts ──► axios ──► 后端
       │
       ▼
  config/server (controller 声明)

  core (bootstrap / decorator / service / mixins) ◄── 所有层
  store ◄── 大部分模块（vuex 单例）
  extension (filter / directive / plugin) ◄── 全局注入，组件直接使用
```

**规则**

- 反向依赖禁止：`utils` 不依赖 `services`；`services` 不依赖 `pages/components`。
- `config/server/*` 只放声明，禁止包含运行时逻辑。
- 跨模块复用组件请放 `components/common`、`components/business-component` 等公共目录，不要互相 import 业务页面。

## 构建管线

```
npm install
  └─ postinstall: patch-package（应用 patches/）

npm run build                              （读取 UI_RUNTIME_ENV）
  └─ vue-cli-service build --mode $UI_RUNTIME_ENV
     ├─ 读取 .env.{UI_RUNTIME_ENV}
     ├─ webpack chain
     │   ├─ extends/alias.extend  → 别名 ~/* → src/*
     │   ├─ extends/route.extend  → 路由相关链
     │   ├─ extends/svg.extend    → SVG sprite
     │   ├─ extends/sentry.extend → Sentry plugin + sourcemap 上传
     │   └─ extends/arms.extend   → ARMS plugin
     ├─ splitChunks: vendors / chunk-elementUI / chunk-commons
     ├─ externals: app-config = window.appConfig
     └─ 输出 dist/{BUILD_VERSION}/，publicPath = /aresui/{BUILD_VERSION}/
```

注意点：

- `productionSourceMap: true` + 条件 `devtool: source-map`，仅上传不下发（由 sentry plugin 控制）。
- `optimization.minimize: false`（历史决策，详见 `docs/backlog/tech-debt.md`）。
- `public/app.config.js` 在运行时通过 `<script>` 加载，配置外部化，便于跨环境无需重打包。

## 跨切面（Cross-cutting）

- **埋点 / 性能监控**: TraceSdk + ARMS RUM 在 `main.ts` 启动初始化；详见 [docs/references/monitoring-stack.md](./docs/references/monitoring-stack.md)。
- **错误上报**: Sentry 仅在 `NODE_ENV !== 'development'` 启用。
- **权限**: `@Auth(code)` 装饰器 + 路由守卫读取 `store.resourcesData.controlResourceResponses`，详见 [docs/modules/system-manage.md](./docs/modules/system-manage.md)。
- **字典**: 启动期 `getDictData()` 拉取，统一通过 `~/utils/dict.service.ts` 与 `dict.plugin.ts` 暴露给组件。
- **登录态**: `bootstrap/store.init.ts` 通过 `userToken` 自动恢复用户数据；登录失效统一走 `updateTokenExpire` mutation。
