# Amis 框架最佳实践指南

## setValue Action 的正确用法

### 问题背景
在处理 CRUD 组件的 `selectedChange` 事件时，需要正确使用 `setValue` action 来更新表单数据。

### 关键要点

#### 1. args 结构必须使用 `value` 包装
**❌ 错误方式：**
```javascript
{
  actionType: 'setValue',
  componentId: 'formId',
  args: {
    selectedOperators: '${event.data}',
  },
}
```

**✅ 正确方式：**
```javascript
{
  actionType: 'setValue',
  componentId: 'formId',
  args: {
    value: {
      selectedOperators: '${selectedItems}',
    },
  },
}
```

#### 2. 获取 CRUD 选中数据的正确方式
- **CRUD selectedChange 事件**：使用 `${selectedItems}` 获取选中的项数组
- **不要使用**：`${event.data}` 或 `${event.data.selectedItems}`

#### 3. 必须指定 componentId
`setValue` action 必须指定 `componentId` 来告诉 amis 要更新哪个组件的数据。

### 完整示例

```javascript
// CRUD 组件配置
{
  type: 'crud',
  name: 'table',
  pickerMode: true,
  multiple: true,
  // ... 其他配置
  onEvent: {
    selectedChange: {
      actions: [
        {
          actionType: 'setValue',
          componentId: 'manualAssignForm',  // 必须指定
          args: {
            value: {
              selectedOperators: '${selectedItems}',  // 使用 selectedItems
            },
          },
        },
      ],
    },
  },
}

// 表单配置
{
  type: 'form',
  id: 'manualAssignForm',
  api: {
    url: '/api/endpoint',
    data: {
      assignOperators: '${selectedOperators}',  // 使用更新后的数据
    },
  },
  // ... 其他配置
}

// 按钮禁用条件
{
  type: 'button',
  disabledOn: '${!selectedOperators || selectedOperators.length === 0}',
}
```

### 常见错误

| 错误 | 原因 | 后果 |
|------|------|------|
| 缺少 `componentId` | setValue 不知道要更新哪个组件 | 数据不会被更新到表单 |
| 不使用 `value` 包装 | args 结构不正确 | setValue 可能无法正确解析 |
| 使用 `${event.data}` | 事件数据结构不对 | 获取到错误的数据或 undefined |
| 验证和提交使用不同的数据源 | 逻辑不一致 | 按钮禁用条件与实际提交数据不符 |

### 数据流程图

```
CRUD 选中项变化
    ↓
触发 selectedChange 事件
    ↓
setValue action 执行
    ↓
更新表单的 selectedOperators 字段
    ↓
按钮 disabledOn 条件重新计算
    ↓
表单提交时使用 selectedOperators 数据
```

## 相关文件

- `src/pages/myCasePool/components/manualAssignModal.jsx` - 实现示例

## 更新日期

- 2026-01-28：初始版本，记录 setValue action 的正确用法
