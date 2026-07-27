# design.md — REQ-34835 运营商查询服务

> 基于 ui-contract.md（grill-status: done）+ api-contract.md（TASK-202606010001）
> 生成日期：2026-06-05

---

## 第一章 页面 / 路由 / 导航入口

| 项 | 说明 |
|----|------|
| 路由变更 | 无（overlay 弹窗，无独立路由） |
| 导航入口 | 顶部工具栏「工作手机」下拉菜单新增「运营商查询服务」，位于「关机（云）」之后 |
| 显示条件 | `workPhoneNumber` 不为空 **且** `v-auth` 权限通过 |
| modify 文件 | `src/components/workspace/work-phone-operate.vue` |
| new 文件 | `src/components/workspace/cloud-phone-operate/carrier-query-service.vue` |

`allOptions` 新增项（追加至末尾）：

```ts
{
  key: 'CARRIER_QUERY_SERVICE',
  name: '运营商查询服务',
  id: 0, // 权限 code 占位值，待产品分配后替换
}
```

`hiddenOptionKeys` 追加 `'CARRIER_QUERY_SERVICE'`，保证手机号为空时该项隐藏。

---

## 第二章 组件树与组件职责

```
work-phone-operate.vue                        (modify)
├── el-dropdown-menu
│   └── el-dropdown-item[CARRIER_QUERY_SERVICE]   (新增)
└── el-dialog#carrier-query-service               (新增宿主)
    └── carrier-query-service.vue                 (new)
        ├── div.info-card（蓝色左边框说明卡片）
        ├── el-tabs（activeTab: 'call' | 'sms'）
        │   ├── el-tab-pane[电话查询]
        │   │   ├── el-alert（type=info，蓝色）
        │   │   ├── el-form#callForm
        │   │   │   └── el-form-item[运营商 select]
        │   │   └── 按钮区：el-button[发起外呼]
        │   └── el-tab-pane[短信查询]
        │       ├── el-alert（type=warning，黄色）
        │       ├── el-form#smsForm
        │       │   ├── el-form-item[运营商 select]
        │       │   └── el-form-item[短信内容 textarea]
        │       └── 按钮区：el-button[发送短信]
```

### `work-phone-operate.vue` 改动汇总

| 项 | 变更 |
|----|------|
| `allOptions` | 追加 `CARRIER_QUERY_SERVICE` 条目 |
| `hiddenOptionKeys` | 追加 `'CARRIER_QUERY_SERVICE'` |
| State | 新增 `carrierQueryVisible = false` |
| `handleClickWorkPhone` | 新增 `case 'CARRIER_QUERY_SERVICE': this.carrierQueryVisible = true` |
| template | 新增 `el-dialog` + `<carrier-query-service>` |
| import | 引入 `CarrierQueryService` 组件 |

### `carrier-query-service.vue` 组件规格

| 项 | 值 |
|----|-----|
| 职责 | 运营商查询服务弹窗内容；不感知外部弹窗状态，通过 `@close` emit 通知父级关闭 |
| Props | 无（数据自取） |
| State | `activeTab`、`carrierCallList`、`carrierSmsList`、`callForm`、`smsForm`、`callLoading`、`smsLoading` |
| 关键方法 | `fetchCarrierList(channel)`、`handleCall()`、`handleSms()` |
| Emit | `close()` |
| 生命周期 | `mounted()` 调用 `fetchCarrierList('CALL')` |

父级 `el-dialog` 配置：

```html
<el-dialog
  title="运营商查询服务"
  :visible.sync="carrierQueryVisible"
  :close-on-click-modal="false"
  :close-on-press-escape="false"
  v-if="carrierQueryVisible"
  destroy-on-close
  append-to-body
  width="700px"
>
  <carrier-query-service @close="carrierQueryVisible = false" />
</el-dialog>
```

---

## 第三章 状态管理与关键交互流程

**无 Vuex**，全部状态局部管理于 `carrier-query-service.vue`。

```ts
private activeTab = 'call'
private carrierCallList: CarrierItem[] = []
private carrierSmsList: CarrierItem[] = []
private callForm = { carrierCode: '' }
private smsForm  = { carrierCode: '', content: '' }
private callLoading = false
private smsLoading  = false

interface CarrierItem {
  carrierCode: string
  carrierName: string
}
```

**computed 禁用态**

```ts
get callDisabled() { return !this.callForm.carrierCode }
get smsDisabled()  { return !this.smsForm.carrierCode || !this.smsForm.content.trim() }
```

**交互流程**

1. **打开弹窗**：`mounted()` → `fetchCarrierList('CALL')` → 填充 `carrierCallList`
2. **切换短信 tab**：`carrierSmsList.length === 0` 时调用 `fetchCarrierList('SMS')`，否则跳过
3. **发起外呼**：form validate → `callLoading = true` → `carrierCall` → 成功 `emit('close')` / 失败 toast + `callLoading = false`
4. **发送短信**：form validate → `smsLoading = true` → `carrierSms` → 成功 `emit('close')` / 失败 toast + `smsLoading = false`（内容不清空）
5. **弹窗关闭**：`v-if + destroy-on-close` 销毁实例，下次打开自动重置

---

## 第四章 Service 与字段 / 接口映射

### 字段映射

| UI 字段 ID | UI 标签 | API 字段名 | API 路径 | 备注 |
|-----------|---------|------------|---------|------|
| field-004 | 运营商（电话查询） | `carrierCode` / `carrierName` | GET `/ares/api/workPhone/carrier/configs?channel=CALL` | label=`carrierName`，value=`carrierCode` |
| field-006 | 运营商（短信查询） | `carrierCode` / `carrierName` | GET `/ares/api/workPhone/carrier/configs?channel=SMS` | 同上 |
| field-007 | 短信内容 | `content` | POST `/ares/api/workPhone/carrier/sms` | 最多 200 字 |

### 接口映射

| UI 操作 | 方法 | 端点 | Service 方法 |
|---------|------|------|-------------|
| 加载运营商列表 | GET | `/ares/api/workPhone/carrier/configs` | `getCarrierConfigs(channel)` |
| action-002 发起外呼 | POST | `/ares/api/workPhone/carrier/call` | `carrierCall(data)` |
| action-003 发送短信 | POST | `/ares/api/workPhone/carrier/sms` | `carrierSms(data)` |

### URL 前缀

`VUE_APP_SERVER=/aresui/ares/`，`isSingleService=true`，NetService 拼接为 `api/{controller}/{action}`。
Inline server 对象：`controller='workPhone/carrier'`，`action='configs'|'call'|'sms'`。

### `CaseFollowSpaceController` 追加方法

```ts
public getCarrierConfigs(channel: 'CALL' | 'SMS') {
  return this.promiseService.send({
    server: {
      service: '',
      controller: 'workPhone/carrier',
      action: 'configs',
      type: requestType.Get,
    },
    data: { channel },
    loading: true,
  });
}

@Debounce()
public carrierCall(data: { carrierCode: string }) {
  return this.promiseService.send({
    server: {
      service: '',
      controller: 'workPhone/carrier',
      action: 'call',
      type: requestType.Post,
    },
    data,
    loading: true,
  });
}

@Debounce()
public carrierSms(data: { carrierCode: string; content: string }) {
  return this.promiseService.send({
    server: {
      service: '',
      controller: 'workPhone/carrier',
      action: 'sms',
      type: requestType.Post,
    },
    data,
    loading: true,
  });
}
```

---

## 第五章 异常态 / 权限 / 加载态 / 空态

### 加载态

| 场景 | 处理 |
|------|------|
| `getCarrierConfigs` 请求中 | `loading: true` 触发全局遮罩 |
| `carrierCall` / `carrierSms` 请求中 | 全局遮罩 + 按钮 `:loading="callLoading"` / `:loading="smsLoading"` |

### 空态

| 场景 | 处理 |
|------|------|
| 电话 tab 运营商列表为空 | select 下方显示：「暂无电话查询运营商配置，请联系管理员」；「发起外呼」保持禁用 |
| 短信 tab 运营商列表为空 | select 下方显示：「暂无短信查询运营商配置，请联系管理员」；「发送短信」保持禁用 |

### 错误态

| 场景 | 处理 |
|------|------|
| `getCarrierConfigs` 失败 | 全局拦截 toast；列表置空，进入空态 |
| `carrierCall` 失败 | `this.$message.error(msg)`；弹窗保持；`callLoading = false` |
| `carrierSms` 失败（含敏感词拦截） | `this.$message.error(msg)`；弹窗保持；`smsLoading = false`；`smsForm.content` 不清空 |

### 权限

| 项 | 处理 |
|----|------|
| 菜单项 | `v-auth="0"` 占位（待产品分配后替换为实际权限 code） |
| 弹窗内 | 无需再做权限判断 |

### 防重复提交

`@Debounce()` 500ms + 按钮 `:loading` 态期间禁止点击（Element UI 默认）。

### 弹窗重置

`v-if + destroy-on-close`，关闭即销毁实例，重新打开由 `mounted()` 重新初始化。

---

## 第六章 — （保留，本需求无 Vuex / 全局状态变更）

---

## 第七章 — （保留，本需求无路由守卫 / 全局副作用）

---

## 第八章 测试用例

### 8.0 覆盖矩阵

| UI Contract 操作 | API 端点 | 8.2 用例 | 8.3 用例 |
|----------------|---------|---------|---------|
| action-001 打开弹窗 | — | TC-FN-01 | TC-E2E-01 |
| action-002 发起外呼（成功） | POST /carrier/call | TC-FN-03 | TC-E2E-01 |
| action-002 发起外呼（失败） | POST /carrier/call | TC-FN-04 | — |
| action-003 发送短信（成功） | POST /carrier/sms | TC-FN-05 | TC-E2E-02 |
| action-003 发送短信（失败/敏感词） | POST /carrier/sms | TC-FN-06 | — |
| action-004 按钮禁用态 | — | TC-FN-07 | — |
| action-005 关闭弹窗重置 | — | TC-FN-08 | — |
| 电话 tab 运营商空态 | GET /carrier/configs | TC-FN-02 | — |

### 8.1 看起来正常（UI 渲染位置）

| ID | 元素名称 | 变更类型 | 所在位置 | 预期位置与形态 |
|----|---------|---------|---------|--------------|
| TC-UI-01 | 「运营商查询服务」菜单项 | 新增 | work-phone-operate 下拉菜单末尾 | 有权限且手机号不为空时可见；位于「关机（云）」之后 |
| TC-UI-02 | 运营商查询服务弹窗 | 新增 | overlay（append-to-body） | 标题「运营商查询服务」；顶部蓝色左边框说明卡片；默认激活「电话查询」tab |
| TC-UI-03 | 电话查询蓝色 alert | 新增 | M4 tab 内容区顶部 | type=info 蓝色，文案与需求一致 |
| TC-UI-04 | 短信查询黄色 alert | 新增 | M5 tab 内容区顶部 | type=warning 黄色，文案与需求一致 |
| TC-UI-05 | 短信内容字数计数 | 新增 | M5 textarea 右下角 | 初始显示 `0/200` |
| TC-UI-06 | 「发起外呼」按钮禁用态 | 新增 | M4 右下角 | 运营商未选时置灰，无 tooltip |
| TC-UI-07 | 「发送短信」按钮禁用态 | 新增 | M5 右下角 | 运营商或短信内容任一为空时置灰，无 tooltip |

### 8.2 用起来正常（功能点流程）

**TC-FN-01**（正向）打开弹窗
- 前置：工作手机号不为空，当前用户有权限
- 步骤：点击工作手机下拉 → 点击「运营商查询服务」
- 断言：弹窗出现；默认激活「电话查询」tab；表单空白；调用了 GET /carrier/configs?channel=CALL

**TC-FN-02**（负向）电话 tab 运营商列表为空
- 前置：GET /carrier/configs?channel=CALL 返回空数组
- 步骤：打开弹窗，停留在电话查询 tab
- 断言：运营商 select 下方显示「暂无电话查询运营商配置，请联系管理员」；「发起外呼」按钮禁用

**TC-FN-03**（正向）发起外呼成功
- 前置：运营商列表有数据
- 步骤：打开弹窗 → 选择运营商 → 点击「发起外呼」
- 断言：POST /carrier/call 携带正确 carrierCode；弹窗关闭；再次打开表单为空白

**TC-FN-04**（负向）发起外呼失败
- 前置：POST /carrier/call 返回错误
- 步骤：选择运营商 → 点击「发起外呼」
- 断言：toast 显示后端错误信息；弹窗保持打开；运营商选择值保留

**TC-FN-05**（正向）发送短信成功
- 前置：运营商列表有数据
- 步骤：切换到短信查询 tab → 选择运营商 → 输入短信内容 → 点击「发送短信」
- 断言：POST /carrier/sms 携带正确 carrierCode 和 content；弹窗关闭；再次打开表单为空白

**TC-FN-06**（负向）发送短信失败（含敏感词拦截）
- 前置：POST /carrier/sms 返回错误
- 步骤：填写运营商和短信内容 → 点击「发送短信」
- 断言：toast 显示错误信息；弹窗保持打开；短信内容不清空

**TC-FN-07**（负向）按钮禁用校验
- 步骤 A：打开弹窗，不选运营商 → 「发起外呼」不可点击
- 步骤 B：切换短信 tab，仅选运营商不填内容 → 「发送短信」不可点击
- 步骤 C：仅填内容不选运营商 → 「发送短信」不可点击
- 断言：三种情况按钮均处于禁用态

**TC-FN-08**（正向）关闭弹窗重置
- 步骤：打开弹窗 → 选择运营商 → 切到短信 tab 填写内容 → 点击关闭
- 断言：弹窗关闭；再次打开两个 tab 表单均为空白；默认激活「电话查询」tab

### 8.3 流程不堵塞（主业务流程）

**TC-E2E-01** 电话查询主流程
- 覆盖：工作手机下拉 → 打开弹窗 → 电话查询发起外呼 → 弹窗关闭
- 步骤：登录进入作业台 → 点击工作手机图标 → 点击「运营商查询服务」→ 电话查询 tab 选择运营商 → 点击「发起外呼」→ 验证弹窗关闭，主业务台界面无异常

**TC-E2E-02** 短信查询主流程
- 覆盖：打开弹窗 → 切换短信查询 → 发送短信 → 弹窗关闭
- 步骤：打开弹窗 → 切换到「短信查询」tab → 选择运营商 → 填写内容 → 点击「发送短信」→ 验证弹窗关闭，主业务台界面无异常
