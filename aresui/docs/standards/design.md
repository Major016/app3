# design — UI / 样式约定

## UI 库

- Element UI 2.15.6（含 `patches/` 中的本地补丁）。
- 不引入新的 UI 框架；扩展能力优先封装在 `components/common/`。
- 图表库：v-charts（基于 echarts 4），不混用其他图表库。

## 样式

- 使用 Less（`less-loader` 5.x），通过 `<style lang="less" scoped>`。
- 不全局污染：99% 的样式必须 scoped；公共变量放 `src/assets/` 下的 less 文件。
- 不使用 CSS Modules / styled-components。

## 颜色 / 排版

> **Gaps**：当前没有完整的 design tokens 文件。颜色、字号、间距以 Element UI 默认主题为准，调整时需要 UED 评审。
> 推进方式：UED 输出主题色板与 token 表 → 在 `src/assets/styles/` 沉淀变量 → 替换硬编码颜色。

## 响应式

- 后台系统默认按 `1440 × 900` 视口设计。
- 不引入 px-to-viewport；超大屏幕（>1920）通过容器最大宽度限制。

## 布局

- 两种 layout：`default.layout.vue`（标准菜单 + 内容）、`workspace.layout.vue`（作业台沉浸式）。
- 页面通过 `@Layout('workspace')` 装饰器声明所属布局；未声明默认 `default`。

## 列表与表单

- 表格：使用 `components/common/data-box.vue` / `data-box-v2.vue`，必带分页、排序、空态。
- 表单：使用 `data-form.vue` 收敛筛选条件。
- 弹窗：标题、按钮文案统一"确认 / 取消"；二次确认弹窗使用 `MessageBox.confirm`。

## Iconfont

- SVG sprite 通过 `extends/svg.extend.js` + `components/common/svg-icon.vue` 注入。
- 新 icon 放到 `src/icon/` 目录，命名 kebab-case。

## 富文本

- 编辑器：`vue-quill-editor`（package.json 已固定 3.0.5）。
- 富文本字段提交时务必做 size 校验，避免后端拒绝。

## 反馈一致性

- Toast / Notification：统一通过 `extension/plugin/message.plugin.ts`。
- Loading：使用 Element UI `v-loading` 指令；NetService 自带请求级 loading 不要再额外加。
- 错误提示：交由 NetService 拦截器，**业务代码不要重复弹**。

## 国际化

- 当前仅中文，无 i18n。
- 文案直接写在模板 / TS 字符串中。若未来引入 i18n，统一走 `vue-i18n`。
