# callcenterivr 数据库表设计文档

## 数据库概述

- **数据库名**: callcenterivr
- **字符集**: utf8

## 表关系图

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         callcenterivr 数据库表关系                        │
└─────────────────────────────────────────────────────────────────────────┘

┌──────────────────┐         ┌──────────────────┐
│   ivr_flows      │         │ ivr_called_relations │
│   (流程主表)      │◄────────│   (号码关联表)     │
├──────────────────┤         ├──────────────────┤
│ id               │         │ id               │
│ tenant           │         │ tenant           │
│ flow_key ────────┼─────────│ flow_key         │
│ flow_name        │         │ called_number    │
│ description      │         │ scene            │
│ last_version     │         │ supplier         │
│ type (主/子流程)  │         └──────────────────┘
│ status           │
└────────┬─────────┘
         │ 1:N
         ▼
┌──────────────────┐         ┌──────────────────┐
│ ivr_flow_version │         │ivr_flow_version_work_order│
│   (流程版本表)    │◄───────►│   (版本工单表)     │
├──────────────────┤         ├──────────────────┤
│ id               │         │ id               │
│ flow_key         │         │ name             │
│ flow_version_key │         │ bpm_id           │
│ version          │         │ flow_id          │
│ status           │         │ flow_version_id  │
│ raw_info         │         │ order_no         │
│ oss_address      │         │ status           │
│ grayscale_rate   │         │ ended_at         │
│ description      │         └──────────────────┘
└────────┬─────────┘
         │ 1:N
         ▼
┌──────────────────┐
│  ivr_flow_nodes  │
│   (流程节点表)    │
├──────────────────┤
│ id               │
│ tenant           │
│ flow_version_key │
│ node_key         │
│ node_name        │
│ position         │
│ type             │
│ action           │
│ basic_param      │
└──────────────────┘

┌──────────────────┐
│ivr_flow_instances│
│   (流程实例表)    │
├──────────────────┤
│ id               │
│ tenant           │
│ call_id          │
│ flow_key         │
│ flow_version_key │
│ flow_instance_key│
│ calling_number   │
│ called_number    │
└────────┬─────────┘
         │ 1:N
         ▼
┌──────────────────┐         ┌──────────────────┐
│ivr_flow_instance_steps│    │ivr_flow_function_logs│
│  (实例执行步骤表)   │    │  (函数调用日志表)   │
├──────────────────┤         ├──────────────────┤
│ id               │         │ id               │
│ tenant           │         │ tenant           │
│ call_id          │         │ call_id          │
│ flow_instance_key│         │ function_name    │
│flow_instance_step│         │ input            │
│  _key            │         │ output           │
│ execute_node_key │         └──────────────────┘
│ node_version_key │
│ execute_time     │
│ input            │
│ output           │
└──────────────────┘
```

## 表详细设计

### 1. ivr_flows (流程主表)

流程定义主表，存储 IVR 流程的基本信息。

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 自增主键 |
| tenant | varchar | 租户 |
| flow_key | varchar | 流程唯一标识 |
| flow_name | varchar | 流程名称 |
| description | varchar | 流程描述 |
| last_version | int | 最新正式版本号 |
| type | varchar | 流程类型：main-主流程 / sub-子流程 |
| status | varchar | 流程状态（参见 `FlowStatus` 枚举：GRAY/RUNNING/OFFLINE） |
| created_at | timestamp | 创建时间 |
| updated_at | timestamp | 更新时间 |
| deleted_at | timestamp | 删除时间 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| deleted_by | varchar | 删除者 |
| deleted_flag | int | 删除标识：0-未删除；1-已删除 |

### 2. ivr_called_relations (号码关联表)

被叫号码与 IVR 流程的关联关系表。

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 自增主键 |
| tenant | varchar | 租户 |
| called_number | varchar | 被叫号码 |
| flow_key | varchar | 关联流程 key |
| scene | varchar | 场景 |
| supplier | varchar | 供应商 |
| created_at | timestamp | 创建时间 |
| updated_at | timestamp | 更新时间 |
| deleted_at | timestamp | 删除时间 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| deleted_by | varchar | 删除者 |
| deleted_flag | int | 删除标识：0-未删除；1-已删除 |

### 3. ivr_flow_version (流程版本表)

IVR 流程版本表，存储流程的版本配置信息。

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 自增主键 |
| tenant | varchar | 租户 |
| flow_key | varchar | 流程 key |
| flow_version_key | varchar | 流程版本 key |
| version | int | 版本号 |
| status | varchar | 版本状态（参见 `FlowVersionStatus` 枚举：INIT/GRAY/RUNNING/OFFLINE） |
| description | varchar | 版本描述 |
| grayscale_rate | varchar | 灰度比例 |
| raw_info | text | 原始流程配置信息 (JSON) |
| oss_address | varchar | OSS 存储地址 |
| created_at | timestamp | 创建时间 |
| updated_at | timestamp | 更新时间 |
| deleted_at | timestamp | 删除时间 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| deleted_by | varchar | 删除者 |
| deleted_flag | int | 删除标识：0-未删除；1-已删除 |

### 4. ivr_flow_nodes (流程节点表)

IVR 流程节点定义表，存储流程中的节点配置。

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 自增主键 |
| tenant | varchar | 租户 |
| flow_version_key | varchar | 流程版本 key |
| node_key | varchar | 节点 key |
| node_name | varchar | 节点名称 |
| position | varchar | 节点位置 (坐标) |
| type | varchar | 节点类型 |
| action | varchar | 节点动作 |
| basic_param | text | 节点基础参数 (JSON) |
| created_at | timestamp | 创建时间 |
| updated_at | timestamp | 更新时间 |
| deleted_at | timestamp | 删除时间 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| deleted_by | varchar | 删除者 |
| deleted_flag | int | 删除标识：0-未删除；1-已删除 |

### 5. ivr_flow_version_work_order (版本工单表)

IVR 流程版本变更工单表，记录 BPM 审批流程。

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 自增主键 |
| tenant | varchar | 租户 |
| name | varchar | 创建人姓名 |
| order_no | varchar | 工单号 |
| flow_id | bigint | 流程 ID |
| flow_version_id | bigint | 流程版本 ID |
| bpm_id | varchar | BPM 系统工单 ID |
| status | int | 审批状态（参见 `FlowApproveStatus` 枚举：APPROVAL/REJECTED/FINISH） |
| ended_at | timestamp | 结束时间 |
| created_at | timestamp | 创建时间 |
| updated_at | timestamp | 更新时间 |
| deleted_at | timestamp | 删除时间 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| deleted_by | varchar | 删除者 |
| deleted_flag | int | 删除标识：0-未删除；1-已删除 |

### 6. ivr_flow_instances (流程实例表)

IVR 流程实例表，记录每次通话的流程执行实例。

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 自增主键 |
| tenant | varchar | 租户 |
| call_id | varchar | 会话 ID |
| flow_key | varchar | 流程 key |
| flow_version_key | varchar | 流程版本 key |
| flow_instance_key | varchar | 流程实例 key |
| calling_number | varchar | 主叫号码 |
| called_number | varchar | 被叫号码 |
| created_at | timestamp | 创建时间 |
| updated_at | timestamp | 更新时间 |
| deleted_at | timestamp | 删除时间 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| deleted_by | varchar | 删除者 |
| deleted_flag | int | 删除标识：0-未删除；1-已删除 |

### 7. ivr_flow_instance_steps (实例执行步骤表)

IVR 流程实例执行步骤表，记录实例执行过程中的每个节点。

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 自增主键 |
| tenant | varchar | 租户 |
| call_id | varchar | 会话 ID |
| flow_instance_key | varchar | 流程实例 key |
| flow_instance_step_key | varchar | 实例步骤 key |
| execute_node_key | varchar | 执行节点 key |
| node_version_key | varchar | 节点版本 key |
| execute_time | timestamp | 执行时间 |
| input | text | 输入参数 |
| output | text | 输出结果 |
| created_at | timestamp | 创建时间 |
| updated_at | timestamp | 更新时间 |
| deleted_at | timestamp | 删除时间 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| deleted_by | varchar | 删除者 |
| deleted_flag | int | 删除标识：0-未删除；1-已删除 |

### 8. ivr_flow_function_logs (函数调用日志表)

IVR 流程函数调用记录表，记录流程中函数的调用情况。

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 自增主键 |
| tenant | varchar | 租户 |
| call_id | varchar | 会话 ID |
| function_name | varchar | 函数名 |
| input | text | 输入参数 |
| output | text | 输出结果 |
| created_at | timestamp | 创建时间 |
| updated_at | timestamp | 更新时间 |
| deleted_at | timestamp | 删除时间 |
| created_by | varchar | 创建人 |
| updated_by | varchar | 更新人 |
| deleted_by | varchar | 删除者 |
| deleted_flag | int | 删除标识：0-未删除；1-已删除 |
