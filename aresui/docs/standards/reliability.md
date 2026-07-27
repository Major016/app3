# reliability — 可靠性要求

## 目标设备

- Chromium 内核（Chrome / Edge），版本由 `.browserslistrc` 控制。
- 不支持 IE；不再为 IE 兜底。
- 设备：PC 端为主，分辨率 ≥ 1366 × 768。

## 性能策略

- 路由懒加载：`const X = () => import('~/pages/...')`。
- 大组件按需引入；表格列定义提到 `data()` 之外，避免每次重渲染重建。
- 字典数据启动时拉取（`bootstrap/store.init.ts`），运行期不重复请求。
- `hacktimer/HackTimer.min.js`：解决浏览器最小化定时器降频问题（已在 `main.ts` 引入）。

## 错误处理

- 业务异常由 NetService 拦截器统一弹 toast；组件代码不重复 catch。
- 系统级错误上报 Sentry；非生产环境不上报。
- 关键路径（外呼、SIM 切换、案件分配）必须有 fail-safe：失败保留原状态、Toast 提示。

## 兼容性

- 部署 publicPath: `/aresui/{BUILD_VERSION}/`，旧版本资源由 nginx 保留以兼容 active 会话。
- 灰度发布期间，前端会在 nginx 同时存在多版本目录（详见 [build-deploy](../runbooks/build-deploy.md)）。

## 监控

- **TraceSdk**: 自定义 trace 日志，挂载在 `window.$$TraceSdk` / `window.$logReport`。
- **Sentry**: 全局异常上报，仅非 dev 环境。
- **ARMS RUM**: 阿里前端性能与异常监控；采样率走 `ARMS_SAMPLE_RATE`。
- 详见 [monitoring-stack](../references/monitoring-stack.md)。

## 网络监控

- `utils/observeNetworkChange.ts` 监听 navigator.onLine 状态。
- 软电话 / WebSocket 连接由 `utils/websocket.service.ts` + `softphone.service.ts` 内部重连。

## SLA / 性能预算

> **Gaps**：当前未有明确的页面加载 SLA 与 bundle size budget。
> 推进方式：与产品 + SRE 对齐首屏加载 / 切换页面的 SLA，结合 ARMS RUM 数据定基线。

## 关键路径回归

每次发布前确认：

- [ ] 登录（用户名密码 + 人脸）
- [ ] 进入催收作业台、调解作业台
- [ ] 工作手机弹窗 + 卡槽切换
- [ ] 软电话外呼 + 振铃
- [ ] 案件分案空跑 + 实际分配
- [ ] 系统监控日批查询
