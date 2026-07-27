# local-dev — 本地开发

## 前置

- Node.js：`.nvmrc` 指定的版本（package.json 要求 `>=6.11.5`，实际项目运行建议 14+）。
- npm（建议 6 或 7）。
- 内网访问权限：能通到 sit / pre / prod 的 `*.caijj.net` 地址。

## 安装

```bash
git clone <repo>
cd aresui
npm install      # 末尾会自动 patch-package 应用 patches/*
```

> 安装失败时优先看 patch-package 是否成功；如果 patches 被破坏，先排查 `node_modules` 版本是否与 `package-lock.json` 一致。

## 启动开发服务器

| 命令 | 模式 | 接口指向 |
|------|------|----------|
| `npm run dev` | development | `.env.development`，默认代理 sit |
| `npm run dev:sit` | sit | `.env.sit` |
| `npm run dev:pre` | pre | `.env.pre` |
| `npm run dev:prod` | prod | `.env.prod` |

默认地址：`http://localhost:8080`（vue-cli-service 默认）。

## 切换后端代理

`.env.development` 中：

```
VUE_APP_SERVER_PROXY=http://moka.dmz.dev.caijj.net/
```

临时切换：

```bash
server=192.168.x.x:9000 npm run dev
```

`server` 环境变量会拼成 `http://192.168.x.x:9000` 覆盖默认代理（见 `vue.config.js`）。

## 常见地址

| 路径 | 说明 |
|------|------|
| `/` | 登录页 |
| `/dashboard` | 仪表盘（按角色） |
| `/collection-workbench` | 催收作业台 |
| `/mediation-workbench/:id` | 调解作业台 |
| `/system-manage/user-manage` | 用户管理 |

完整路由表见 `src/router/*.route.ts`。

## 调试技巧

- **请求**：DevTools Network 看 `/api/...`；NetService 默认全部拦截。
- **存储**：DevTools Application > Session Storage，key 为 `vuex`，可清空触发重新登录。
- **dict 字典**：`store.state.dictData`。
- **登录态**：`store.state.userData` / `store.state.userToken`。
- **Webpack 配置导出**：`npm run inspect`（输出到 `output.js`）。
- **Bundle 分析**：`npm run build:report`。
- **DevTools 阻断**：`utils/devtoolsDetector/` 在某些环境会做检测；本地开发不会触发。

## 常见问题

| 现象 | 排查 |
|------|------|
| 启动后白屏 | 检查 `public/app.config.js` 是否存在且配置正确；该文件由 `externals: app-config` 引入 |
| 接口 401 → 跳登录 | 检查 token 是否过期 / 后端代理是否能通 |
| patch-package 失败 | 删除 `node_modules/` 后重新 `npm install` |
| Element UI 样式异常 | 检查是否启用了 `chunk-elementUI` splitChunk；强制刷新 |
| 工作手机 / 软电话不通 | 配置 `VUE_APP_SOFTPHONE_SERVER` / `VUE_APP_CALLCENTER_SOCKET` 指向可达地址 |
