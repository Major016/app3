# [REQ-34835] 运营商查询服务 实现计划

**目标:** 在工作手机下拉菜单新增「运营商查询服务」入口，打开含电话/短信查询两 tab 的弹窗
**架构:** 新增子组件 `carrier-query-service.vue`；Service 追加 3 个方法至 `CaseFollowSpaceController`；`work-phone-operate.vue` 追加菜单项 + el-dialog 宿主

---

- [x] ### Task 1: 追加 Service 方法 — getCarrierConfigs / carrierCall / carrierSms
  **文件:** `src/services/collection-workbench/case-follow-space.service.ts` (modify)
  **要点:**
  - 追加 `getCarrierConfigs(channel: 'CALL' | 'SMS')` — GET，controller=`workPhone/carrier`，action=`configs`，data={channel}，loading:true
  - 追加 `carrierCall(data: { carrierCode: string })` — POST，controller=`workPhone/carrier`，action=`call`，loading:true，加 `@Debounce()`
  - 追加 `carrierSms(data: { carrierCode: string; content: string })` — POST，controller=`workPhone/carrier`，action=`sms`，loading:true，加 `@Debounce()`
  - 三个方法均使用 `promiseService.send`（与现有 workPhoneSimSendMsg 等保持一致）
  - inline server 对象格式与现有方法一致，不新增 config 文件
  **测试用例:** TC-FN-01, TC-FN-03, TC-FN-05

- [x] ### Task 2: 新建 carrier-query-service.vue 子组件
  **文件:** `src/components/workspace/cloud-phone-operate/carrier-query-service.vue` (create)
  **要点:**
  - 组件类使用 `@Component` + `vue-property-decorator`，与同目录 `cloud-phone-card-test.vue` 风格一致
  - State：`activeTab='call'`，`carrierCallList: CarrierItem[]`，`carrierSmsList: CarrierItem[]`，`callForm={carrierCode:''}`，`smsForm={carrierCode:'',content:''}`，`callLoading=false`，`smsLoading=false`
  - computed：`callDisabled`（!callForm.carrierCode），`smsDisabled`（!carrierCode || !content.trim()）
  - `mounted()` 调用 `fetchCarrierList('CALL')`；切换短信 tab 时若 `carrierSmsList.length===0` 则调用 `fetchCarrierList('SMS')`
  - `handleCall()`：validate callForm → callLoading=true → carrierCall → 成功 emit('close') / 失败 $message.error + callLoading=false
  - `handleSms()`：validate smsForm → smsLoading=true → carrierSms → 成功 emit('close') / 失败 $message.error + smsLoading=false（不清空 content）
  - template 结构：头部蓝色左边框 div.info-card → el-tabs → 电话 tab（蓝色 el-alert + callForm + 右下角发起外呼按钮）→ 短信 tab（黄色 el-alert + smsForm + 右下角发送短信按钮）
  - 运营商列表为空时在 select 下方显示对应提示文字
  - `@Emit('close')` 声明 close 方法
  - `@Dependencies(CaseFollowSpaceController)` 注入 Service
  **测试用例:** TC-UI-01~07, TC-FN-01~08, TC-E2E-01, TC-E2E-02

- [x] ### Task 3: 修改 work-phone-operate.vue — 新增菜单项 + el-dialog 宿主
  **文件:** `src/components/workspace/work-phone-operate.vue` (modify)
  **要点:**
  - `allOptions` 数组末尾追加 `{ key: 'CARRIER_QUERY_SERVICE', name: '运营商查询服务', id: 0 }`
  - `hiddenOptionKeys` 数组追加 `'CARRIER_QUERY_SERVICE'`（手机号为空时隐藏）
  - State 新增 `private carrierQueryVisible = false`
  - `handleClickWorkPhone` switch 新增 `case 'CARRIER_QUERY_SERVICE': this.carrierQueryVisible = true; break`
  - template 在最后一个 el-dialog 之后追加：`<el-dialog title="运营商查询服务" :visible.sync="carrierQueryVisible" v-if="carrierQueryVisible" destroy-on-close append-to-body width="700px" :close-on-click-modal="false" :close-on-press-escape="false"><carrier-query-service @close="carrierQueryVisible = false" /></el-dialog>`
  - 下拉菜单的菜单项 `v-auth="0"` 占位（与 el-dropdown-item 的 :command="item.key" 已有 v-auth="item.id" 机制兼容）
  - import + components 注册 `CarrierQueryService`
  **测试用例:** TC-UI-01, TC-UI-02, TC-FN-01, TC-FN-08, TC-E2E-01, TC-E2E-02
