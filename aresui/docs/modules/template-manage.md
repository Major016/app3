# template-manage — 模板管理

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/pages/template-manage` + `src/pages/template-manage-private` |
| Server | `src/config/server/template-manage-private/` |
| Service | `src/services/template-manage-private/` |
| 路由 | `src/router/template-manage.route.ts` |
| 通用组件 | `src/components/template-manage/` |

## 业务定位

承载公司级 / 私有的模板维护，被催收作业、智能催收、对客提示等模块消费：

- 短信模板（message）
- 邮件模板（mail）
- 信函模板（letter）
- 话术模板（speech）
- Excel 模板（excel，用于导入/导出脚手架）
- 私有模板（template-manage-private）：经办自维护的模板

## 页面

```
pages/template-manage/
├── excel-template.vue
├── letter-template.vue
├── mail-template.vue
├── message-template.vue
└── speech-template.vue

pages/template-manage-private/
└── private-manage-template.vue
```

## Controller

| Controller | 用途 |
|------------|------|
| `private-manage-template.controller.ts` | 私有模板的 CRUD、变量校验、预览 |

公共模板大多走 `common-service` / `management-service` 下的 controller，复用度较高。

## 模板内容渲染

- 模板编辑器使用 `vue-quill-editor`（package.json 依赖），支持富文本与占位符。
- 占位符（如 `${customerName}`）由后端拼装时替换，前端仅校验字段名是否在白名单内。

## 注意

- 模板类型与下游消费模块强耦合，新增类型时需同时改 `smart-collection`、`collection-workbench` 等消费方。
- Excel 模板的下载文件名由 `.env.*` 中的 `VUE_APP_BLFLILENAME` / `VUE_APP_USERFLNAME` 控制。
