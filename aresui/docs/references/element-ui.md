# element-ui — Element UI 2.15.6 使用约定

## 版本

- `element-ui@2.15.6`
- 含本地 `patches/` 中的补丁；任何修改 Element UI 行为必须以 patch-package 方式提交。

## 全局注册

`src/extension/plugin/index.ts` 中 `Vue.use(ElementUI)`（按需校验，少量组件按需引入）。

## 常用模式

### 表单 + 校验

```vue
<el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
  <el-form-item label="姓名" prop="name">
    <el-input v-model="form.name" />
  </el-form-item>
</el-form>
```

校验规则统一在 `data()` / `created()` 中声明；复杂规则提取到 `utils/validator.service.ts`。

### 表格

> ❗ **不要直接用 `el-table`**：项目已封装 `components/common/data-box.vue` / `data-box-v2.vue`，包含分页、排序、空态、loading。

```vue
<data-box v-model="page" :data="list" @refresh="refresh">
  <el-table-column prop="caseNo" label="案件号" />
  <el-table-column prop="status" label="状态" />
</data-box>
```

### 弹窗

```vue
<el-dialog title="确认" :visible.sync="visible" @close="onClose">
  <!-- 内容 -->
  <span slot="footer">
    <el-button @click="visible = false">取消</el-button>
    <el-button type="primary" @click="onSubmit">确认</el-button>
  </span>
</el-dialog>
```

按钮文案统一"确认 / 取消"。二次确认走 `MessageBox.confirm`。

### Loading

- 全屏 loading：`Loading.service({ ... })`。
- 区域 loading：`v-loading="bool"`。
- NetService 已自带请求级 loading，避免重复。

### 通知

- `Notification`：右上角弹窗。
- `Message`：顶部小条。
- 统一封装在 `extension/plugin/message.plugin.ts`，业务代码优先用插件而非直接 import。

## 自定义主题

- 没有改 SCSS 变量；少量定制样式放在页面 `<style scoped lang="less">`。
- 主题色受 Element UI 默认主题约束（参见 [design.md Gaps](../standards/design.md)）。

## Patch 内容

`patches/` 下补丁主要修复了若干历史 bug，详见 patch 文件本身。修改 Element UI 行为请：

1. 直接改 `node_modules/element-ui/...`。
2. 运行 `npx patch-package element-ui`。
3. 提交生成的 `patches/element-ui+2.15.6.patch`。

## 官方参考

- Element UI 2.x：https://element.eleme.cn/
