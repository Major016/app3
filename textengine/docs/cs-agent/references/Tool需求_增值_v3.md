# Tool需求清单 — 增值业务 v2

## 目录

- [概述](#概述)
- [Tool总览](#tool总览)
- [一、查询类（4个）](#一查询类4个)
  - [T01 r_query_order_list](#t01-r_query_order_list)
  - [T02 r_query_user_tags](#t02-r_query_user_tags)
  - [T03 r_query_rights_usage](#t03-r_query_rights_usage)
  - [T04 r_check_refund_eligibility](#t04-r_check_refund_eligibility)
- [二、操作类（4个）](#二操作类4个)
  - [T05 submit_refund](#t05-submit_refund)
  - [T06 w_submit_refund_with_class1_whitelist](#t06-w_submit_refund_with_class1_whitelist)
  - [T07 w_submit_refund_with_super_whitelist](#t07-w_submit_refund_with_super_whitelist)
  - [T08 w_close_membership](#t08-w_close_membership)
- [三、工单类（4个）](#三工单类4个)
  - [T09 w_create_agreement_ticket](#t09-w_create_agreement_ticket)
  - [T10 w_create_refund_diff_ticket](#t10-w_create_refund_diff_ticket)
  - [T11 w_create_supplier_callback_ticket](#t11-w_create_supplier_callback_ticket)
  - [T12 w_create_invoice_ticket](#t12-w_create_invoice_ticket)

---

## 概述

本文档基于2026-03-02会议白板讨论结果，整理增值域AI客服机器人需要调用的Tool清单。

**设计原则**：
- 还款操作与加白名单合并为3个独立Tool（直接退款/一类白名单退款/超级无敌白名单退款），简化调用链路
- 工单按业务场景拆分为4个独立Tool（对应增值工单需求分析中的场景1/2/5/7）
- 查询类Tool包含用户特征查询，覆盖挽留分组、黑产标记等标签判断

**权限等级定义**：
- **查询**：机器人自动调用，获取用户/订单/权益等信息
- **办理**：执行业务操作前需用户明确确认

**接口合并说明**：

- T05/T06/T07 三个退款Tool在接口层合并为一个统一接口 `POST /ai/tool/submit-refund`，通过 `whitelistType` 参数区分
- T09/T10/T11/T12 四个工单Tool在接口层合并为一个统一接口 `POST /ai/tool/create-ticket`，通过 `ticketType` 参数区分

---

## Tool总览

| 编号  | Tool名称                              | 中文说明           | 类别 | 权限等级 | 接口映射                                                          |
|-----|-------------------------------------|----------------|----|------|---------------------------------------------------------------|
| T01 | r_query_order_list                    | 查订单/订单列表       | 查询 | L0   | `POST /ai/tool/query-order-list`                              |
| T02 | r_query_user_tags                     | 用户特征查询         | 查询 | L0   | `POST /ai/tool/query-user-tags`                               |
| T03 | r_query_rights_usage                  | 查权益使用情况        | 查询 | L0   | `POST /ai/tool/query-rights-usage`                            |
| T04 | r_check_refund_eligibility            | 查退款资格          | 查询 | L1   | `POST /ai/tool/check-refund-eligibility`                      |
| T05 | submit_refund                       | 直接退款           | 操作 | L2   | `POST /ai/tool/submit-refund`（whitelistType 不填）               |
| T06 | w_submit_refund_with_class1_whitelist | 加一类白名单退款       | 操作 | L2   | `POST /ai/tool/submit-refund`（whitelistType=CLASS1）           |
| T07 | w_submit_refund_with_super_whitelist  | 加超级无敌白名单退款     | 操作 | L2   | `POST /ai/tool/submit-refund`（whitelistType=SUPER）            |
| T08 | w_close_membership                    | 关闭会员并停止续费（不退款） | 操作 | L2   | `POST /ai/tool/close-membership`                              |
| T09 | w_create_agreement_ticket             | 协议下载工单         | 工单 | L2   | `POST /ai/tool/create-ticket`（ticketType=AGREEMENT_DOWNLOAD）  |
| T10 | w_create_refund_diff_ticket           | 退款差额工单         | 工单 | L2   | `POST /ai/tool/create-ticket`（ticketType=REFUND_DIFF）         |
| T11 | w_create_supplier_callback_ticket     | 资方回电工单         | 工单 | L2   | `POST /ai/tool/create-ticket`（ticketType=SUPPLIER_CALLBACK）   |
| T12 | w_create_invoice_ticket               | 发票申请工单         | 工单 | L2   | `POST /ai/tool/create-ticket`（ticketType=INVOICE_APPLICATION） |

---

## 一、查询类（4个）

### T01 r_query_order_list

| 字段               | 内容                                                                                 |
|------------------|------------------------------------------------------------------------------------|
| **Tool名称**       | `r_query_order_list`                                                                 |
| **中文说明**         | 查询用户的订单/订单列表，支持按状态、类型过滤                                                            |
| **接口映射**         | `POST /ai/tool/query-order-list`                                                   |
| **下游接口**         | `/vipship/userVipDetails/{idParam}`（获取订单详情，内存过滤 vipDetailCollectList、vipDetailList） |
| **Request DTO**  | `QueryOrderListRequest`                                                            |
| **Response DTO** | `CommonResult<QueryOrderListResponse>`                                             |
| **触发场景**         | 1. 用户咨询具体某笔订单的扣款/退款情况<br>2. 退款操作前确认订单信息<br>3. 查询会员或权益的扣款记录（分期扣款场景）<br>4. 查询优享权益包订单 |
| **权限等级**         | L0（自动调用）                                                                           |

**输入参数**：

| 参数名          | 类型     | 必填 | 说明                                                                                               |
|--------------|--------|----|--------------------------------------------------------------------------------------------------|
| uid          | string | 是  | 用户uid或手机号                                                                                        |
| productClass | string | 否  | 订单类型过滤：VIPSHIP-会员、ENJOY_PAY-还享花权益卡、INSURE-权益卡、LIFE-生活权益卡、FEE_PACKAGE-息费包                         |
| orderStatus  | string | 否  | 订单状态过滤：INIT-开通中、WAIT-待开通、OPEN-已开通、EXPIRED-已过期、CLOSED-已关闭、REFUNDING-退款中、REFUND-已退款、TERMINATED-已终止 |
| orderNo      | string | 否  | 指定订单号（精确查询）                                                                                      |

**输出字段**：

| 字段名                                      | 类型     | 说明                                                                                             |
|------------------------------------------|--------|------------------------------------------------------------------------------------------------|
| orders                                   | list   | 订单列表                                                                                           |
| orders[].orderNo                         | string | 订单号                                                                                            |
| orders[].productClassName                | string | 产品名称                                                                                           |
| orders[].productClass                    | string | 产品类型：VIPSHIP/ENJOY_PAY/INSURE/LIFE/FEE_PACKAGE                                                 |
| orders[].orderStatus                     | string | 订单状态：INIT-开通中、WAIT-待开通、OPEN-已开通、EXPIRED-已过期、CLOSED-已关闭、REFUNDING-退款中、REFUND-已退款、TERMINATED-已终止 |
| orders[].productAmountStr                | string | 最后一期实付金额                                                                                       |
| orders[].payAt                           | string | 最后一期支付时间                                                                                       |
| orders[].payChannel                      | string | 最后一期支付方式                                                                                       |
| orders[].renewalStatus                   | string | 续期状态：DOING-进行中、END-已结束                                                                         |
| orders[].installmentInfo                 | object | 分期扣款信息（月付专用）                                                                                   |
| orders[].installmentInfo.period          | int    | 期限                                                                                             |
| orders[].installmentInfo.paidPeriods     | int    | 已扣期数                                                                                           |
| orders[].installmentInfo.nextRenewalDate | string | 下次续期日期（yyyy-MM-dd）                                                                             |
| orders[].refundAmountStr                 | string | 已退款金额                                                                                          |
| orders[].refundTime                      | string | 退款时间（yyyy-MM-dd HH:mm:ss）                                                                      |
| orders[].autoRenew                       | int    | 是否自动续期：0-否、1-是                                                                                 |

---

### T02 r_query_user_tags

| 字段               | 内容                                                                                                                        |
|------------------|---------------------------------------------------------------------------------------------------------------------------|
| **Tool名称**       | `r_query_user_tags`                                                                                                         |
| **中文说明**         | 按特征名称批量查询用户对应的特征值，包括挽留分组、黑产标记、设备异常、敏感词等                                                                                   |
| **接口映射**         | `POST /ai/tool/query-user-tags`                                                                                           |
| **下游接口**         | 无                                                                                                                       |
| **Request DTO**  | `QueryUserTagsRequest`                                                                                                    |
| **Response DTO** | `CommonResult<List<QueryUserTagsResponse>>`                                                                               |
| **触发场景**         | 1. 用户要求退款时，根据标签判断走实验组还是对照组规则<br>2. 判断是否命中"未动支会员不挽留"标签<br>3. 判断是否命中"疑似黑产进线"/"设备异常"<br>4. 判断是否已挽留2次<br>5. 判断是否提及投诉敏感词/特殊敏感词 |
| **权限等级**         | L0（自动调用）                                                                                                                  |

**输入参数**：

| 参数名      | 类型             | 必填 | 说明                              |
|----------|----------------|----|---------------------------------|
| uid      | string         | 是  | 用户uid                           |
| tagNames | list\<string\> | 是  | 要查询的特征名称列表（支持批量查询），可选值见下方特征名称列表 |

**特征名称列表**：

| tagNames 值         | 含义                         | 返回值示例            |
|--------------------|----------------------------|------------------|
| refund_group       | 挽留客群分组                     | 实验组 / 对照组        |
| is_unborrowed      | 是否授信未动支                    | true / false     |
| is_suspected_fraud | 是否疑似黑产进线                   | true / false     |
| is_device_abnormal | 是否设备异常                     | true / false     |
| is_second_refund   | 是否已挽留2次                    | true / false     |
| is_complaint       | 是否提及投诉敏感词                  | true / false     |
| is_special         | 是否提及特殊敏感词                  | true / false     |
| is_long_session    | 是否长会话（在线≥15min / 电话≥10min） | true / false     |
| loan_status        | 授信/借款状态                    | 授信失败 / 借款失败 / 正常 |

**输出字段**（返回 List，每个元素对应一个查询的特征）：

| 字段名      | 类型     | 说明      |
|----------|--------|---------|
| tagName  | string | 查询的特征名称 |
| tagValue | string | 对应的特征值  |

---

### T03 r_query_rights_usage

| 字段               | 内容                                                                                                                |
|------------------|-------------------------------------------------------------------------------------------------------------------|
| **Tool名称**       | `r_query_rights_usage`                                                                                              |
| **中文说明**         | 查询用户的权益使用/核销状态，判断是否已行权                                                                                            |
| **接口映射**         | `POST /ai/tool/query-rights-usage`                                                                                |
| **下游接口**         | 1. `/vipship/userVipDetails/{idParam}`（取 vipChangeRecordList 中 changeTypeEnum=OPEN_VIP 的记录ID）<br>2. `/vipship/queryEquityIssuePlan/{changeLogId}`（查权益发放计划）<br>3. `/vipship/queryEquityIssueLog/{issuePlanId}`（查权益发放日志） |
| **Request DTO**  | `QueryRightsUsageRequest`                                                                                         |
| **Response DTO** | `CommonResult<List<QueryRightsUsageResponse>>`                                                                    |
| **触发场景**         | 1. 退款流程中判断"是否已行权"（已行权影响退款金额）<br>2. 判断白名单类型时需知道"是否使用内部权益""是否领取外部权益"<br>3. 查询提额卡是否已行权（提额是否成功）<br>4. 判断是否支持部分退款/全额退款 |
| **权限等级**         | L0（自动调用）                                                                                                          |

**输入参数**：

| 参数名     | 类型     | 必填 | 说明    |
|---------|--------|----|-------|
| uid     | string | 是  | 用户uid |
| orderNo | string | 是  | 指定订单号 |

**输出字段**（返回 List，每个元素对应一种权益类型）：

| 字段名                       | 类型      | 说明                                                                                                                                                                                                                                                                                                                                              |
|---------------------------|---------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| equityType                | string  | 权益类型：COUPON-券类、INCREASE_LIMIT-提额类、TIPS-提示类、TAKE_PLACE-占位类、INCREASE_RADAR-提额雷达、CREDIT_EXAMINATION-信用体检、VIP_MALL-会员商城、BORROWING_BACK-借款返现、REPAYING_BACK-还款返现、POINT-积分、OUT_EQUITY-外部权益、REFUSE_BACK_EQUITY-拒就赔权益、EXCLUSIVE_LOANS_EQUITY-专属贷款权益、CREDIT_QUERY_EQUITY-信用查询权益、EXPEDITE-加速权益、COMPENSATION-赔退权益、INCREASE_LIMIT_V2-提额、INTEREST_MARGIN-息差优惠 |
| equityName                | string  | 权益名称                                                                                                                                                                                                                                                                                                                                            |
| issueRule                 | string  | 发放规则                                                                                                                                                                                                                                                                                                                                            |
| usedValue                 | string  | 实际价值/元                                                                                                                                                                                                                                                                                                                                          |
| totalValue                | string  | 已使用价值/元                                                                                                                                                                                                                                                                                                                                         |
| internalRightsUsed        | boolean | 是否使用内部权益（利息券、现金券、商城券、话费券）                                                                                                                                                                                                                                                                                                                       |
| externalRightsClaimed     | boolean | 是否领取外部权益（美食券、电影券、生活大礼包）                                                                                                                                                                                                                                                                                                                         |
| isCreditIncreased         | boolean | 是否已通过会员提额                                                                                                                                                                                                                                                                                                                                       |
| userStatus                | string  | 使用状态：ALL-已使用、PART-部分使用、NO_USE-未使用                                                                                                                                                                                                                                                                                                               |
| rightsDetail              | list    | 权益明细列表                                                                                                                                                                                                                                                                                                                                          |
| rightsDetail[].equityName | string  | 权益名称                                                                                                                                                                                                                                                                                                                                            |
| rightsDetail[].useStatus  | string  | 使用状态：UNUSE-未使用、USED-已使用、LOCK-已锁定、REFUND-已退款                                                                                                                                                                                                                                                                                                     |

---

### T04 r_check_refund_eligibility

| 字段               | 内容                                                                  |
|------------------|---------------------------------------------------------------------|
| **Tool名称**       | `r_check_refund_eligibility`                                          |
| **中文说明**         | 综合校验退款资格，返回是否可退、可退类型、可退金额及不可退原因                                     |
| **接口映射**         | `POST /ai/tool/check-refund-eligibility`                            |
| **下游接口**         | 1. `/vipship/userVipDetails/{idParam}`（取 vipChangeRecordList 中 changeTypeEnum=OPEN_VIP 的记录ID）<br>2. `/vipship/refund/refundCheckInfo/{changeLogId}`（查退款资格/部分退） |
| **Request DTO**  | `CheckRefundEligibilityRequest`                                     |
| **Response DTO** | `CommonResult<CheckRefundEligibilityResponse>`                      |
| **触发场景**         | 1. 用户要求退款时，综合判断退款方案<br>2. 7天无忧退款资格校验<br>3. 优享权益包退款判断（区分首月/第2月/后续月份） |
| **权限等级**         | L1（告知用户）                                                            |

**输入参数**：

| 参数名     | 类型     | 必填 | 说明      |
|---------|--------|----|---------|
| uid     | string | 是  | 用户uid   |
| orderNo | string | 是  | 要退款的订单号 |

**输出字段**：

| 字段名             | 类型             | 说明                                  |
|-----------------|----------------|-------------------------------------|
| refundMark      | boolean        | 是否可退款                               |
| refundTransType | string         | 可退类型：FULL-全额退款、REBATES-部分退款。不可退时不返回 |
| refundAmountStr | string         | 可退金额                                |
| reason          | list\<string\> | 不可退款原因列表（不可退时返回）                    |

---

## 二、操作类（4个）

> **设计说明**：退款操作将原来的"退款"和"加白名单"两步合并为3个独立Tool，每个Tool内部自动完成"开白名单→执行退款"
> 的完整流程，简化调用链路。另含关闭会员/续费权操作。
>
> **接口合并说明**：T05/T06/T07 在接口层合并为统一接口 `POST /ai/tool/submit-refund`，对应 `SubmitRefundUnifiedRequest`，通过
`whitelistType` 字段区分退款类型：
> - `whitelistType` 不填 → 直接退款（T05）
> - `whitelistType = "CLASS1"` → 加一类白名单退款（T06）
> - `whitelistType = "SUPER"` → 加超级无敌白名单退款（T07）

### T05 submit_refund

| 字段               | 内容                                              |
|------------------|-------------------------------------------------|
| **Tool名称**       | `submit_refund`                                 |
| **中文说明**         | 直接退款（无需白名单，系统直接支持退款的场景）                         |
| **接口映射**         | `POST /ai/tool/submit-refund`（whitelistType 不填） |
| **下游接口**         | 直接调用 `POST /vipship/refund/applyAndRenew` |
| **Request DTO**  | `SubmitRefundUnifiedRequest`                    |
| **Response DTO** | `CommonResult<RefundOperationResponse>`         |
| **触发场景**         | r_check_refund_eligibility 返回可退款且无需白名单            |
| **权限等级**         | L2（需用户确认）                                       |

**输入参数**：

| 参数名             | 类型     | 必填 | 说明                          |
|-----------------|--------|----|-----------------------------|
| uid             | string | 是  | 用户uid                       |
| orderNo         | string | 是  | 要退款的订单号                     |
| refundTransType | string | 是  | 退款类型：FULL-全额退款、REBATES-部分退款 |
| refundAmountStr | string | 否  | 退款金额（部分退款时必填）               |
| whitelistType   | string | 否  | **不填**，表示直接退款               |
| period          | string | 是  | 期数                          |
| cardNo          | string | 否  | 银行卡号（支付宝超90天退款时必填）          |
| operator        | string | 是  | 操作人                         |

**输出字段**：

| 字段名           | 类型      | 说明       |
|---------------|---------|----------|
| success       | boolean | 操作是否成功   |
| failureReason | string  | 失败原因（如有） |

---

### T06 w_submit_refund_with_class1_whitelist

| 字段               | 内容                                                  |
|------------------|-----------------------------------------------------|
| **Tool名称**       | `w_submit_refund_with_class1_whitelist`               |
| **中文说明**         | 加一类白名单退款（开一类无敌白名单 + 执行部分/折价退款）                      |
| **接口映射**         | `POST /ai/tool/submit-refund`（whitelistType=CLASS1） |
| **下游接口**         | 1. `POST /vipship/refund/white/add`（whiteType=CLASS1，添加一类白名单）<br>2. `POST /vipship/refund/applyAndRenew`（执行退款） |
| **Request DTO**  | `SubmitRefundUnifiedRequest`                        |
| **Response DTO** | `CommonResult<RefundOperationResponse>`             |
| **触发场景**         | 1. 未超期+未使用内部权益+未领取外部权益，客户同意部分退<br>2. 优享权益包第1个月部分退款  |
| **权限等级**         | L2（需用户确认）                                           |

**输入参数**：

| 参数名             | 类型     | 必填 | 说明                          |
|-----------------|--------|----|-----------------------------|
| uid             | string | 是  | 用户uid                       |
| orderNo         | string | 是  | 要退款的订单号                     |
| refundTransType | string | 是  | 退款类型：FULL-全额退款、REBATES-部分退款 |
| refundAmountStr | string | 是  | 退款金额（部分退/折价退）               |
| whitelistType   | string | 是  | 固定值 **CLASS1**              |
| period          | string | 是  | 期数                          |
| cardNo          | string | 否  | 银行卡号（支付宝超90天退款时必填）          |
| operator        | string | 是  | 操作人                         |

**输出字段**：

| 字段名           | 类型      | 说明       |
|---------------|---------|----------|
| success       | boolean | 操作是否成功   |
| failureReason | string  | 失败原因（如有） |

---

### T07 w_submit_refund_with_super_whitelist

| 字段               | 内容                                                                             |
|------------------|--------------------------------------------------------------------------------|
| **Tool名称**       | `w_submit_refund_with_super_whitelist`                                           |
| **中文说明**         | 加超级无敌白名单退款（开超级无敌白名单 + 执行全额退款）                                                  |
| **接口映射**         | `POST /ai/tool/submit-refund`（whitelistType=SUPER）                             |
| **下游接口**         | 1. `POST /vipship/refund/white/add`（whiteType=SUPER，添加超级无敌白名单）<br>2. `POST /vipship/refund/applyAndRenew`（执行全额退款） |
| **Request DTO**  | `SubmitRefundUnifiedRequest`                                                   |
| **Response DTO** | `CommonResult<RefundOperationResponse>`                                        |
| **触发场景**         | 1. 部分退款未达成一致，用户坚持全额退款<br>2. 已过期会员订单退款<br>3. 月付会员当期订单已过期<br>4. 优享权益包第2个月及后续月份退款 |
| **权限等级**         | L2（需用户确认）                                                                      |

**输入参数**：

| 参数名             | 类型     | 必填 | 说明                 |
|-----------------|--------|----|--------------------|
| uid             | string | 是  | 用户uid              |
| orderNo         | string | 是  | 要退款的订单号            |
| refundTransType | string | 否  | 退款类型（超级白名单默认全额退款）  |
| refundAmountStr | string | 否  | 退款金额               |
| whitelistType   | string | 是  | 固定值 **SUPER**      |
| period          | string | 是  | 期数                 |
| cardNo          | string | 否  | 银行卡号（支付宝超90天退款时必填） |
| operator        | string | 是  | 操作人                |

**输出字段**：

| 字段名           | 类型      | 说明       |
|---------------|---------|----------|
| success       | boolean | 操作是否成功   |
| failureReason | string  | 失败原因（如有） |

---

### T08 w_close_membership

| 字段               | 内容                                          |
|------------------|---------------------------------------------|
| **Tool名称**       | `w_close_membership`                          |
| **中文说明**         | 关闭会员并停止续费（不退款）                              |
| **接口映射**         | `POST /ai/tool/close-membership`            |
| **下游接口**         | `GET /vipship/close/closeVipOrEquityCard`（关闭会员或权益卡） |
| **Request DTO**  | `CloseMembershipRequest`                    |
| **Response DTO** | `CommonResult<CloseMembershipResponse>`     |
| **触发场景**         | 1. 用户要求取消月付会员的自动续费（不退款，仅停续期）<br>2. 关闭会员续费权限 |
| **权限等级**         | L2（需用户确认）                                   |

**输入参数**：

| 参数名 | 类型     | 必填 | 说明    |
|-----|--------|----|-------|
| uid | string | 是  | 用户uid |

**输出字段**：

| 字段名           | 类型      | 说明       |
|---------------|---------|----------|
| success       | boolean | 操作是否成功   |
| failureReason | string  | 失败原因（如有） |

---

## 三、工单类（4个）

> **设计说明**：工单按业务场景拆分为4个独立Tool，对应[增值工单需求分析](增值工单需求分析.md)
> 中的场景1、2、5、7。每个Tool对应一种工单类型，输入参数按场景定制。
>
> **接口合并说明**：T09/T10/T11/T12 在接口层合并为统一接口 `POST /ai/tool/create-ticket`，对应 `CreateTicketRequest`，通过
`ticketType` 字段区分工单类型：
> - `ticketType = "AGREEMENT_DOWNLOAD"` → 协议下载工单（T09）
> - `ticketType = "REFUND_DIFF"` → 退款差额工单（T10）
> - `ticketType = "SUPPLIER_CALLBACK"` → 资方回电工单（T11）
> - `ticketType = "INVOICE_APPLICATION"` → 发票申请工单（T12）
>
> 各类型工单的差异化参数通过 `attachments`（Map\<String, Object\>）字段传递。

### T09 w_create_agreement_ticket

| 字段               | 内容                                                           |
|------------------|--------------------------------------------------------------|
| **Tool名称**       | `w_create_agreement_ticket`                                    |
| **中文说明**         | 创建协议下载工单                                                     |
| **接口映射**         | `POST /ai/tool/create-ticket`（ticketType=AGREEMENT_DOWNLOAD） |
| **下游接口**         | 工单系统接口（无）                                                   |
| **Request DTO**  | `CreateTicketRequest`                                        |
| **Response DTO** | `CommonResult<TicketOperationResponse>`                      |
| **对应场景**         | 增值工单需求分析 > 场景1：协议下载工单                                        |
| **触发场景**         | 客户借款后APP无法查询「还呗优享权益服务协议」，要求人工提供协议文件                          |
| **权限等级**         | L2（需用户确认）                                                    |

**输入参数**：

| 参数名         | 类型     | 必填 | 说明                         |
|-------------|--------|----|----------------------------|
| ticketType  | string | 是  | 固定值 **AGREEMENT_DOWNLOAD** |
| uid         | string | 是  | 用户uid                      |
| orderNo     | string | 是  | 关联订单号                      |
| attachments | map    | 否  | 工单附加信息                     |

**输出字段**：

| 字段名      | 类型      | 说明       |
|----------|---------|----------|
| success  | boolean | 工单创建是否成功 |
| ticketId | string  | 工单号      |

---

### T10 w_create_refund_diff_ticket

| 字段               | 内容                                                    |
|------------------|-------------------------------------------------------|
| **Tool名称**       | `w_create_refund_diff_ticket`                           |
| **中文说明**         | 创建退款差额工单                                              |
| **接口映射**         | `POST /ai/tool/create-ticket`（ticketType=REFUND_DIFF） |
| **下游接口**         | 工单系统接口（无）                                            |
| **Request DTO**  | `CreateTicketRequest`                                 |
| **Response DTO** | `CommonResult<TicketOperationResponse>`               |
| **对应场景**         | 增值工单需求分析 > 场景2：退款差额工单                                 |
| **触发场景**         | 客户已进行部分退款，再次进线要求退还差额（全额 - 已退金额）                       |
| **权限等级**         | L2（需用户确认）                                             |

**输入参数**：

| 参数名                      | 类型     | 必填 | 说明                  |
|--------------------------|--------|----|---------------------|
| ticketType               | string | 是  | 固定值 **REFUND_DIFF** |
| uid                      | string | 是  | 用户uid               |
| orderNo                  | string | 是  | 关联订单号               |
| attachments.bankCardNo   | string | 是  | 客户银行卡号              |
| attachments.bankName     | string | 是  | 所属银行                |
| attachments.bankBranch   | string | 是  | 开户行信息               |
| attachments.refundAmount | string | 是  | 需退款金额（差额）           |

**输出字段**：

| 字段名      | 类型      | 说明       |
|----------|---------|----------|
| success  | boolean | 工单创建是否成功 |
| ticketId | string  | 工单号      |

---

### T11 w_create_supplier_callback_ticket

| 字段               | 内容                                                          |
|------------------|-------------------------------------------------------------|
| **Tool名称**       | `w_create_supplier_callback_ticket`                           |
| **中文说明**         | 创建资方回电工单                                                    |
| **接口映射**         | `POST /ai/tool/create-ticket`（ticketType=SUPPLIER_CALLBACK） |
| **下游接口**         | 工单系统接口（无）                                                  |
| **Request DTO**  | `CreateTicketRequest`                                       |
| **Response DTO** | `CommonResult<TicketOperationResponse>`                     |
| **对应场景**         | 增值工单需求分析 > 场景5：资方回电工单                                       |
| **触发场景**         | 1. 查信用退费，客户不愿联系供应商客服<br>2. 洋钱罐权益卡退款，客户不接受联系资方               |
| **权限等级**         | L2（需用户确认）                                                   |

**输入参数**：

| 参数名                       | 类型     | 必填 | 说明                        |
|---------------------------|--------|----|---------------------------|
| ticketType                | string | 是  | 固定值 **SUPPLIER_CALLBACK** |
| uid                       | string | 是  | 用户uid                     |
| orderNo                   | string | 否  | 关联订单号                     |
| attachments.customerName  | string | 是  | 客户姓名                      |
| attachments.customerPhone | string | 是  | 客户手机号                     |
| attachments.transactionId | string | 是  | 交易号/TC订单号                 |
| attachments.description   | string | 是  | 客户问题或诉求                   |

**输出字段**：

| 字段名      | 类型      | 说明       |
|----------|---------|----------|
| success  | boolean | 工单创建是否成功 |
| ticketId | string  | 工单号      |

---

### T12 w_create_invoice_ticket

| 字段               | 内容                                                            |
|------------------|---------------------------------------------------------------|
| **Tool名称**       | `w_create_invoice_ticket`                                       |
| **中文说明**         | 创建发票申请工单                                                      |
| **接口映射**         | `POST /ai/tool/create-ticket`（ticketType=INVOICE_APPLICATION） |
| **下游接口**         | 工单系统接口（无）                                                    |
| **Request DTO**  | `CreateTicketRequest`                                         |
| **Response DTO** | `CommonResult<TicketOperationResponse>`                       |
| **对应场景**         | 增值工单需求分析 > 场景7：发票申请工单                                         |
| **触发场景**         | 客户要求对优享权益包或会员订单开具发票                                           |
| **权限等级**         | L2（需用户确认）                                                     |

**输入参数**：

| 参数名                     | 类型     | 必填 | 说明                          |
|-------------------------|--------|----|-----------------------------|
| ticketType              | string | 是  | 固定值 **INVOICE_APPLICATION** |
| uid                     | string | 是  | 用户uid                       |
| orderNo                 | string | 是  | 关联订单号                       |
| attachments.invoiceInfo | object | 是  | 开票信息（抬头、税号等）                |

**输出字段**：

| 字段名      | 类型      | 说明       |
|----------|---------|----------|
| success  | boolean | 工单创建是否成功 |
| ticketId | string  | 工单号      |

---

## 附录：与v1版本的差异

| 变更项    | v1（Tool需求_增值-修改版）                       | v2（本文档）                            |
|--------|-----------------------------------------|------------------------------------|
| Tool总数 | 12个                                     | 12个                                |
| 退款操作   | submit_refund + submit_whitelist 分离     | 合并为3个：直接退款/一类白名单退款/超白退款            |
| 工单     | 1个通用 create_crm_ticket                  | 拆分为4个独立工单Tool（场景1/2/5/7）           |
| 用户查询   | query_member_info + query_member_tag 分离 | r_query_order_list + r_query_user_tags |
| 黑名单查询  | query_blacklist_status 独立Tool           | 移除（合并到用户特征查询中）                     |
| 转人工    | transfer_to_human 独立Tool                | 移除（非Tool，由系统路由处理）                  |
| 供应商查询  | query_supplier_contact 独立Tool           | 移除（信息内置到知识库中）                      |
