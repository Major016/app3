# security — 安全清单

## 输入与输出

- **不信任前端校验**：表单 `validator.service.ts` 校验只作用户体验，后端必须再次校验。
- **XSS 防御**：禁止使用 `v-html` 渲染用户输入；如果必须渲染富文本，先在后端做白名单清洗。
- **URL 注入**：所有跳转 URL 必须固定来源（路由 / 配置），不要把 query 参数直接拼到 `window.location.href`。

## 敏感数据

- **加密**：`crypto-js` / `jsencrypt` / `md5` 已引入；身份证、银行卡、手机号等敏感字段在传输与展示前按需脱敏。
- **本地存储**：仅可存放短期、可重新获取的状态（sessionStorage）；**禁止存放明文密码、银行卡、身份证号**。
- **Token**：`store.state.userToken` 通过 sessionStorage 持久化，token 失效由 NetService 统一处理后跳登录。

## 依赖

- **patch-package**：所有修改第三方库的行为都必须用 patch；禁止直接改 `node_modules/`。
- **审计**：定期跑 `npm audit`；新增大型依赖前必须 review。
- **CDN**：项目所有静态资源走 publicPath（`/aresui/{BUILD_VERSION}/`），不要在代码里硬编码外网 CDN。

## API

- **CSRF**：当前由后端通过 `p_u={uid}` + token 校验完成，前端不要自行绕过。
- **接口枚举**：`config/server/*` 是唯一接口声明地；禁止在组件内拼接 URL。

## 日志与监控

- 日志上报通过 `window.$logReport` / `TraceSdk`，**禁止 console.log 敏感数据**。
- Sentry 在非 dev 环境启用，errorContext 不要包含密码 / token。
- ARMS 上报采样率由 `ARMS_SAMPLE_RATE` 控制。

## 代码 review 检查

- [ ] 是否引入了未声明的 `axios` 直接调用？
- [ ] 是否在模板用 `v-html` 渲染了不可信内容？
- [ ] 是否在 localStorage / sessionStorage 写了明文敏感字段？
- [ ] 是否在 console.log 留下 token / 用户信息？
- [ ] 是否硬编码 IP / 域名？应走 `.env.*`。
- [ ] 是否将后端错误信息原样弹给用户？应走 NetService 统一处理。

## Gaps

- 缺少正式的依赖审计流程文档与 SLA。
- 缺少接口风险等级矩阵（哪些接口必须二次确认、哪些必须 MFA）。

> 推进方式：补充安全 / 合规团队提供的清单与 SLA 后写入本文件。
