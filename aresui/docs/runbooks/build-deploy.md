# build-deploy — 构建与发布

## 命令对照

| 场景 | 命令 |
|------|------|
| 构建（由 CI 指定环境） | `npm run build`（读取 `UI_RUNTIME_ENV`） |
| 构建到 dev | `npm run build:dev` |
| 构建到 sit | `npm run build:sit` |
| 构建到 pre | `npm run build:pre` |
| 构建到 prod | `npm run build:prod` |
| Bundle 报告 | `npm run build:report` |

## 输出

- 目录：`dist/{BUILD_VERSION}/`，`BUILD_VERSION = {pkg.version}_{PRODUCT_VERSION}`
- publicPath：`/aresui/{BUILD_VERSION}/`（生产）/ `/`（dev 模式）
- Source map：满足 `(SENTRY_ENABLED='true' OR ARMS_ENABLED='true') AND NODE_ENV='production' AND UI_RUNTIME_ENV !== 'dev'` 时生成 `source-map`，并由 Sentry/ARMS plugin 上传。

## 环境变量

| 变量 | 说明 |
|------|------|
| `UI_RUNTIME_ENV` | 决定 `vue-cli-service` 的 mode（`dev`/`sit`/`pre`/`prod`） |
| `NODE_ENV` | 构建生产产物时必须为 `production` |
| `PRODUCT_VERSION` | 产品版本号，参与 `BUILD_VERSION` |
| `SENTRY_ENABLED` | 是否启用 Sentry plugin |
| `ARMS_ENABLED` | 是否启用 ARMS plugin（默认 `true`） |
| `ARMS_SAMPLE_RATE` | 采样率 |

## 构建流程

```mermaid
flowchart LR
    CI[CI 触发] --> Set[设置 UI_RUNTIME_ENV / NODE_ENV / PRODUCT_VERSION]
    Set --> NPM[npm install --production=false]
    NPM --> Patch[patch-package 应用补丁]
    Patch --> Build[vue-cli-service build --mode $UI_RUNTIME_ENV]
    Build --> Bundle[输出 dist/{BUILD_VERSION}/]
    Bundle --> Sentry{Sentry 启用?}
    Sentry -->|是| Up[上传 sourcemap 到 Sentry]
    Sentry -->|否| Skip[跳过]
    Build --> ARMS{ARMS 启用?}
    ARMS -->|是| ARMSUP[ARMS plugin 上报]
    Bundle --> Deploy[由 BCDS 平台部署到 nginx]
```

## 部署目标

- 静态资源托管在 nginx，目录结构按 `BUILD_VERSION` 隔离。
- 多版本目录共存可支持灰度回滚（前后两个版本同时存在，登录态用户使用其原版本）。
- 入口 HTML 由后端路由根据当前 active 版本指向。

## Nginx 配置

> ⚠️ **重要**：部署时 BCDS 平台拉取的是 **master 分支** 的 `nginx.conf`，仓库其它分支的修改无效。
>
> 修改方式：
> 1. 推荐：联系应用运维直接改服务器上的 nginx.conf。
> 2. 备选：把改动合并到 master。

## 灰度发布

1. 构建生成新 `BUILD_VERSION` 目录。
2. nginx 同时保留新旧两个版本的子目录。
3. 入口 HTML 切换到新版本（少量用户灰度）。
4. 监控 Sentry / ARMS 错误率与业务指标。
5. 全量切换或回滚。

## 回滚

- 入口 HTML 切回旧 `BUILD_VERSION`。
- 通常无需触碰 nginx 配置；前提是旧版本目录仍存在。

## 上线前检查清单（参考）

- [ ] `package.json` 版本号已 +1
- [ ] `PRODUCT_VERSION` 已由 CI 注入
- [ ] CHANGELOG / 历史需求文档已更新
- [ ] 关键路径回归通过（详见 [reliability.md](../standards/reliability.md)）
- [ ] Sentry sourcemap 上传成功
- [ ] 灰度计划与回滚方案已对齐

## Gaps

- 当前缺少 CI 配置文件的本地副本（CI 在 BCDS 平台维护）。
- 推进方式：导出当前 BCDS pipeline 配置，沉淀到 `.gitlab-ci.yml` 或本仓库的 CI 目录，便于本地预演。
