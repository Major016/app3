# 分页重置问题统计

> 统计时间：2026-03-25
> 统计范围：src 目录下所有 Vue 文件

## 问题说明

### 场景一：点击表格搜索按钮没有重置 page

当用户在非第一页进行搜索时，如果没有重置 page 为 1，搜索结果可能显示为空或数据不正确。

### 场景二：size-change 改变没有重置 page

当用户改变每页显示条数时，如果没有重置 page 为 1，可能导致数据越界或显示不正确。

---

## 问题统计总表

| 序号 | 文件路径 | 页面路由 | 搜索未重置 page | size-change 未重置 page |
|:---:|---------|---------|:---:|:---:|
| 1 | src/pages/division-manage/empty-run.vue | /division-manage/empty-run | 是 | 是 |
| 2 | src/pages/division-manage/empty-run-detail.vue | /division-manage/empty-run-detail/:id | - | 是 |

---

## 详细问题记录

### 1. src/pages/division-manage/empty-run.vue

**页面路由：** `/division-manage/empty-run`

**问题类型：** 搜索未重置 page + size-change 未重置 page

**搜索问题代码（模板）：**
```html
<data-form :model="rulesModel" @onSearch="refreshData" ...>
```

**refreshData 方法（第 185 行）：**
```typescript
private refreshData() {
  // 问题：没有重置 this.page = 1
  let beginTime: any = null;
  // ...
}
```

**size-change 问题代码（第 340-343 行）：**
```typescript
private pageSizeChange(val) {
  this.size = val;
  this.refreshData();  // 问题：没有重置 this.page = 1
}
```

**是否修改：** 是

---

### 2. src/pages/division-manage/empty-run-detail.vue

**页面路由：** `/division-manage/empty-run-detail/:id`

**问题类型：** size-change 未重置 page

**问题代码（第 159-162 行）：**
```typescript
private pageSizeChange(val) {
  this.size = val;  // 问题：缺少 this.page = 1
  this.refreshData();
}
```

**是否修改：** 是

---

## 正确实现示例（供参考）

### 示例 1：src/pages/system-manage/phone-account-manage.vue

**页面路由：** `/system-manage/phone-account-manage`

**搜索时重置 page（第 319-322 行）：**
```typescript
private handleSearch() {
  this.page = 1;  // 正确
  this.refreshData();
}
```

**size-change 时重置 page（第 450-455 行）：**
```typescript
private pageSizeChange(val) {
  this.size = val;
  this.page = 1;  // 正确
  this.refreshData();
}
```

### 示例 2：src/components/common/data-box.vue（公共组件）

**size-change 时重置 page（第 318-322 行）：**
```typescript
private pageSizeChange(value) {
  this.page.pageIndex = 1;  // 正确：公共组件中已处理
  this.page.pageSize = value;
  this.pageConfigChange(this.page);
}
```

### 示例 3：src/pages/mediation-workbench/flowing-module/tele-flowing-tab.vue

**页面路由：** `/mediation-workbench/:id`

**size-change 时重置 page（第 359-363 行）：**
```typescript
private pageSizeChange(val) {
  this.pageIndex = 1;  // 正确
  this.pageSize = val;
  this.refresh(true);
}
```

---

## 统计汇总

| 问题类型 | 文件数量 |
|---------|:---:|
| 搜索未重置 page | 1 |
| size-change 未重置 page | 1 |
| **存在问题文件总计** | **2** |

> 注：src/pages/division-manage/empty-run.vue 同时存在两种问题

---

## 备注

- 使用 `data-box` 公共组件的页面，size-change 事件由组件内部处理，已正确重置 page
- 部分文件（如 offline-repayment-management 组件）通过 `$emit` 传递分页参数，由父组件统一处理，已正确重置 page