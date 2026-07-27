# monitoring-stack — Sentry + 阿里 ARMS + TraceSdk

## 三个监控通道

| 通道 | 用途 | 初始化位置 | 启用条件 |
|------|------|------------|----------|
| **Sentry** (`@sentry/vue 6.14.1`) | 异常上报 | `src/utils/sentry.services.ts`，`main.ts` 中调 | `NODE_ENV !== 'development'` |
| **ARMS RUM** (`@arms/rum-browser 0.1.2`) | 前端性能 + 异常监控 | `src/utils/arms.service.ts`，`main.ts` 中调 | `ARMS_ENABLED !== 'false'` |
| **TraceSdk** (`@shuhejs/tracesdk 1.0.2`) | 自定义业务 trace 与日志 | `main.ts` 中 `new TraceSdk('aresui', 'ares', false, true).init()` | 始终启用 |

## Sentry

### Webpack plugin

`vue.config.js` → `extends/sentry.extend.js`：

- 生产构建并满足 sourcemap 条件时，注入 `@sentry/webpack-plugin` 上传 sourcemap。
- 控制环境变量：`SENTRY_ENABLED`。

### Runtime

```typescript
// utils/sentry.services.ts（节选）
import * as Sentry from '@sentry/vue'

export default function initSentry(Vue, router) {
  Sentry.init({
    Vue,
    dsn: '...',
    integrations: [...],
    tracesSampleRate: ...,
  })
}
```

注意：

- 仅非 dev 启用。
- 业务代码**不要**额外 try/catch 后吞掉错误。

## ARMS RUM

### Webpack plugin

`extends/arms.extend.js` 通过 `@arms/rum-webpack-plugin` 上报 sourcemap 与构建元信息。

### Runtime

```typescript
// utils/arms.service.ts（节选）
import BrowserLogger from '@arms/rum-browser'

export default function initArms() {
  BrowserLogger.singleton({
    pid: 'aresui',
    sample: Number(process.env.VUE_APP_ARMS_SAMPLE_RATE),
    ...
  })
}
```

控制变量：

| 变量 | 默认 | 说明 |
|------|------|------|
| `ARMS_ENABLED` | `true` | 是否启用 |
| `ARMS_SAMPLE_RATE` | （由 .env 配置） | 采样率 |

## TraceSdk

```typescript
// main.ts
const traceSdkIns = new TraceSdk('aresui', 'ares', false, true)
traceSdkIns.init()
window.$$TraceSdk = TraceSdk
window.$logReport = logReport // src/utils/logReport.ts
```

业务侧通过 `window.$logReport(...)` 上报关键节点（如外呼成功 / 失败、案件流转、SIM 切换）。

## 排错指南

- **Sentry 没有上报**：检查 `SENTRY_ENABLED` + `NODE_ENV`；DevTools Network 看 `sentry.io` 请求。
- **ARMS 没有数据**：检查 `ARMS_SAMPLE_RATE` 是否为 0；确认域名在 ARMS 控制台配置。
- **Sourcemap 错误堆栈乱码**：构建期 sourcemap 上传失败；查 CI 日志。

## 引用代码

- `src/main.ts:13-23, 36-42`
- `src/utils/sentry.services.ts`
- `src/utils/arms.service.ts`
- `src/utils/logReport.ts`
- `extends/sentry.extend.js`
- `extends/arms.extend.js`
