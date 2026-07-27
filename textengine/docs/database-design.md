# TextEngine 数据库设计文档

> 基于实际代码Entity生成 - 最后更新: 2026-03-05

## 一、数据库概述

**数据库名**: `textengine`  
**字符集**: `utf8mb4`  
**存储引擎**: `InnoDB`  
**核心表数量**: 4张主表

## 二、数据库表设计

### 2.1 text_engine_accessor (接入方表)

**实体类**: `TextEngineAccessor`  
**用途**: 管理接入方信息和API Key认证

```sql
CREATE TABLE `text_engine_accessor` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `accessor_code` VARCHAR(64) NOT NULL COMMENT '接入方编码(唯一标识)',
  `accessor_name` VARCHAR(128) NOT NULL COMMENT '接入方名称',
  `api_key` VARCHAR(128) NOT NULL COMMENT 'API密钥',
  `status` VARCHAR(16) NOT NULL COMMENT '状态: ENABLED-启用, DISABLED-禁用',
  `remark` VARCHAR(512) DEFAULT NULL COMMENT '备注',
  `is_deleted` INT(11) NOT NULL DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
  `created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
  `updated_by` VARCHAR(64) DEFAULT NULL COMMENT '修改人',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_accessor_code` (`accessor_code`),
  UNIQUE KEY `uk_api_key` (`api_key`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='接入方管理表';
```

**字段说明:**

| 字段 | 类型 | 说明 | 示例 |
|-----|------|------|------|
| accessor_code | VARCHAR(64) | 接入方编码，唯一标识 | "my_accessor" |
| accessor_name | VARCHAR(128) | 接入方名称 | "第三方系统A" |
| api_key | VARCHAR(128) | API密钥，用于认证 | "sk-myaccessor_abc123" |
| status | VARCHAR(16) | ENABLED/DISABLED | "ENABLED" |
| is_deleted | INT | 逻辑删除标记 | 0 |

**索引说明:**
- `uk_accessor_code`: 唯一索引，快速查询
- `uk_api_key`: 唯一索引，认证时使用
- `idx_status`: 普通索引，筛选启用的接入方

### 2.2 text_engine_accessor_robot_auth (授权关系表)

**实体类**: `TextEngineAccessorRobotAuth`  
**用途**: 管理接入方与机器人的授权关系

```sql
CREATE TABLE `text_engine_accessor_robot_auth` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `accessor_code` VARCHAR(64) NOT NULL COMMENT '接入方编码',
  `robot_uuid` VARCHAR(64) NOT NULL COMMENT '机器人UUID',
  `status` VARCHAR(16) NOT NULL DEFAULT 'ENABLED' COMMENT '状态: ENABLED-启用, DISABLED-禁用',
  `is_deleted` INT(11) NOT NULL DEFAULT 0 COMMENT '是否删除: 0-否, 1-是',
  `created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
  `updated_by` VARCHAR(64) DEFAULT NULL COMMENT '修改人',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_accessor_robot` (`accessor_code`, `robot_uuid`),
  KEY `idx_robot_uuid` (`robot_uuid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='接入方机器人授权表';
```

**字段说明:**

| 字段 | 类型 | 说明 |
|-----|------|------|
| accessor_code | VARCHAR(64) | 接入方编码 (外键) |
| robot_uuid | VARCHAR(64) | 机器人UUID (外键) |
| status | VARCHAR(16) | 授权状态 |

**授权逻辑:**
- 接入方需要在此表中有对应robot_uuid的记录才能调用该机器人
- `AuthService.checkModelAuth()` 查询此表验证权限
- `CacheService.getAccessorAuthCache()` 缓存授权信息

### 2.3 text_engine_robot (机器人配置表)

**实体类**: `TextEngineRobot`  
**用途**: 存储机器人配置信息

```sql
CREATE TABLE `text_engine_robot` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `robot_uuid` VARCHAR(64) NOT NULL COMMENT '机器人UUID',
  `robot_name` VARCHAR(128) DEFAULT NULL COMMENT '机器人名称',
  `robot_type` VARCHAR(32) NOT NULL COMMENT '机器人类型 (对应RobotExecutor)',
  `robot_config` TEXT COMMENT '机器人配置(JSON)',
  `status` VARCHAR(16) NOT NULL DEFAULT 'ENABLED' COMMENT '状态',
  `is_deleted` INT(11) NOT NULL DEFAULT 0 COMMENT '是否删除',
  `created_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
  `updated_by` VARCHAR(64) DEFAULT NULL COMMENT '修改人',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_robot_uuid` (`robot_uuid`),
  KEY `idx_robot_type` (`robot_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='机器人配置表';
```

**字段说明:**

| 字段 | 类型 | 说明 | 示例 |
|-----|------|------|------|
| robot_uuid | VARCHAR(64) | 机器人唯一标识 (即API中的model字段) | "robot-001" |
| robot_type | VARCHAR(32) | 机器人类型，对应RobotExecutor实现 | "intention" |
| robot_config | TEXT | JSON配置 | {"param1": "value"} |

**robot_type说明:**
- 对应 `RobotExecutor.getRobotType()` 返回值
- 运行时通过此字段选择对应的执行器
- 现有实现: `IntentionRobotExecutor`

### 2.4 text_engine_message (消息记录表)

**实体类**: `TextEngineMessage`  
**用途**: 存储完整的对话消息记录

```sql
CREATE TABLE `text_engine_message` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `greeting_uuid` VARCHAR(64) NOT NULL COMMENT '开场白UUID',
  `robot_uuid` VARCHAR(64) NOT NULL COMMENT '机器人UUID',
  `session_id` VARCHAR(64) NOT NULL COMMENT '会话ID',
  `message_id` VARCHAR(64) NOT NULL COMMENT '消息ID',
  `uid` VARCHAR(64) NOT NULL COMMENT '用户ID',
  `robot_chat_uuid` VARCHAR(64) NOT NULL COMMENT '机器人对话UUID (OpenAI返回的id)',
  `robot_content` TEXT NOT NULL COMMENT '机器人回复内容 (最终展示给用户的)',
  `user_content` TEXT NOT NULL COMMENT '用户输入内容',
  `model_content` TEXT NOT NULL COMMENT '模型原始输出内容',
  `emotion` VARCHAR(64) NOT NULL COMMENT '情绪',
  `intention` VARCHAR(64) NOT NULL COMMENT '意图',
  `accessor_code` VARCHAR(64) NOT NULL COMMENT '接入方编码',
  `extended_data` TEXT COMMENT '扩展数据(JSON)',
  `is_deleted` INT(11) NOT NULL DEFAULT 0 COMMENT '是否删除',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_message_id` (`message_id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_robot_uuid` (`robot_uuid`),
  KEY `idx_accessor_code` (`accessor_code`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对话消息表';
```

**字段说明:**

| 字段 | 类型 | 说明 |
|-----|------|------|
| session_id | VARCHAR(64) | 会话ID，关联同一会话的多条消息 |
| message_id | VARCHAR(64) | 消息ID，唯一标识 |
| robot_chat_uuid | VARCHAR(64) | 机器人对话UUID (OpenAI响应中的id字段) |
| user_content | TEXT | 用户输入的原始内容 |
| model_content | TEXT | 模型输出的原始内容 (无情绪模板) |
| robot_content | TEXT | 最终回复内容 (可能包含情绪模板) |
| emotion | VARCHAR(64) | 检测到的情绪 (如: happy, neutral) |
| intention | VARCHAR(64) | 检测到的意图 |
| extended_data | TEXT | 扩展数据JSON (来自请求的extendData.userData) |

**索引说明:**
- `uk_message_id`: 唯一索引，快速查询
- `idx_session_id`: 查询会话历史消息
- `idx_robot_uuid`: 按机器人统计
- `idx_accessor_code`: 按接入方统计
- `idx_created_at`: 时间范围查询

**内容字段区别:**
- `user_content`: 原始用户输入
- `model_content`: 模型输出 (流式时异步更新)
- `robot_content`: 加工后的内容 (可能添加情绪模板)

## 三、数据关系

```
text_engine_accessor (1) ─┐
                           ├─> (N) text_engine_accessor_robot_auth
text_engine_robot (1) ─────┘

text_engine_accessor (1) ──> (N) text_engine_message
text_engine_robot (1) ──────> (N) text_engine_message
```

**关系说明:**
- 一个接入方可以有多个机器人授权
- 一个机器人可以被多个接入方使用
- 消息记录关联到接入方和机器人

## 四、查询模式

### 4.1 认证查询 (高频)

```java
// AccessorRepository.findByAccessorCode()
SELECT * FROM text_engine_accessor
WHERE accessor_code = ? AND status = 'ENABLED' AND is_deleted = 0
LIMIT 1
```

### 4.2 授权查询 (高频)

```java
// AccessorRepository.findAuthByAccessorCode()
SELECT * FROM text_engine_accessor_robot_auth
WHERE accessor_code = ? AND robot_uuid = ?
  AND status = 'ENABLED' AND is_deleted = 0
LIMIT 1
```

### 4.3 历史消息查询

```java
// MessageService.chatContent()
SELECT * FROM text_engine_message
WHERE session_id = ? AND is_deleted = 0
ORDER BY created_at ASC
LIMIT 50
```

## 五、缓存策略

### 5.1 Caffeine本地缓��

**CacheService实现:**

```java
// 1. 接入方信息缓存
Key: "accessor:" + accessorCode
Value: AccessorInfo对象
来源: AccessorRepository.findByAccessorCode()

// 2. 授权关系缓存
Key: "auth:" + accessorCode + ":" + robotUuid
Value: AccessorRobotAuthInfo对象
来源: AccessorRepository.findAuthByAccessorCode()

// 3. 机器人配置缓存
Key: "robot:" + robotUuid
Value: RobotInfo对象
来源: RobotRepository
```

**配置**: `CaffeineConfig` + `CaffeineProperties`

### 5.2 缓存更新策略

- **写入**: 数据库更新后，不主动刷新缓存 (依赖TTL过期)
- **读取**: 先查缓存，未命中查数据库并写入缓存
- **失效**: Caffeine自动过期 (配置TTL)

## 六、数据初始化

### 6.1 接入方示例数据

```sql
INSERT INTO text_engine_accessor
(accessor_code, accessor_name, api_key, status, created_by)
VALUES
('test_accessor', '测试接入方', 'sk-test_accessor_apikey123', 'ENABLED', 'admin');
```

### 6.2 机器人示例数据

```sql
INSERT INTO text_engine_robot
(robot_uuid, robot_name, robot_type, status, created_by)
VALUES
('robot-intention-001', '意图识别机器人', 'intention', 'ENABLED', 'admin');
```

### 6.3 授权关系示例

```sql
INSERT INTO text_engine_accessor_robot_auth
(accessor_code, robot_uuid, status, created_by)
VALUES
('test_accessor', 'robot-intention-001', 'ENABLED', 'admin');
```

## 七、扩展字段设计

### 7.1 extended_data (JSON)

**TextEngineMessage.extendedData字段:**

```json
{
  "customField1": "value1",
  "customField2": "value2",
  "userData": {
    "fromAPI": true
  }
}
```

**来源**: 请求参数中的`extendData.userData`

### 7.2 robot_config (JSON)

**TextEngineRobot.robotConfig字段:**

```json
{
  "maxTokens": 2000,
  "temperature": 0.7,
  "systemPrompt": "你是一个智能助手"
}
```

## 八、性能优化建议

### 8.1 索引优化

- ✅ 已建立: 唯一索引 (accessor_code, api_key, message_id)
- ✅ 已建立: 外键索引 (robot_uuid, session_id)
- ✅ 已建立: 时间索引 (created_at)
- ⚠️ 建议: 复合索引 (session_id, created_at) 用于分页查询

### 8.2 分区建议

**message表按月分区 (数据量大时):**

```sql
ALTER TABLE text_engine_message PARTITION BY RANGE (TO_DAYS(created_at)) (
    PARTITION p202603 VALUES LESS THAN (TO_DAYS('2026-04-01')),
    PARTITION p202604 VALUES LESS THAN (TO_DAYS('2026-05-01')),
    ...
);
```

### 8.3 归档策略

| 表 | 归档周期 | 策略 |
|---|---------|------|
| text_engine_message | 90天 | 迁移到归档表或对象存储 |
| text_engine_accessor | 永久保留 | 仅逻辑删除 |
| text_engine_robot | 永久保留 | 仅逻辑删除 |
| text_engine_accessor_robot_auth | 永久保留 | 仅逻辑删除 |

## 九、注意事项

1. **逻辑删除**: 所有表使用`is_deleted`字段软删除，查询时需过滤
2. **状态枚举**: status字段使用字符串枚举 (ENABLED/DISABLED)，对应`CommonStatus`枚举
3. **时间戳**: 使用`DATETIME`类型，Java实体使用`Date`类型
4. **字符集**: 统一使用`utf8mb4`支持emoji和特殊字符
5. **TEXT字段**: content相关字段使用TEXT类型，支持长文本
6. **UUID生成**: robotChatUuid等UUID字段由Java代码生成 (`OpenAiIdGeneratorUtils`)
7. **事务管理**: 使用公司内部事务管理器 `textengineTransactionManager`
