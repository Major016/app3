# 设计 · 流程版本 CRUD + 生命周期

## 1. 概述

本文档定义流程版本基础CRUD功能 + 状态生命周期管理的设计方案。需求来源：《多轮流程管理需求》。

## 2. 功能范围

| 接口 | 路径 | 方法 | 说明 |
|-----|------|------|------|
| 列出版本 | /flow/version/list | POST | 分页查询指定流程的版本列表 |
| 获取版本详情 | /flow/version/get | GET | 获取版本详情 |
| 新建版本 | /flow/version/create | POST | 新建版本 |
| 删除版本 | /flow/version/delete | POST | 删除版本（仅草稿状态） |
| 更新版本 | /flow/version/update | POST | 更新版本YAML配置 |
| 开始空跑 | /flow/version/dry-run/start | POST | 草稿→空跑中 |
| 结束空跑 | /flow/version/dry-run/end | POST | 空跑中→空跑结束 |
| 再次空跑 | /flow/version/dry-run/restart | POST | 空跑结束→空跑中 |
| 开始灰度 | /flow/version/gray/start | POST | 空跑结束→灰度中（需有已发布版本） |
| 调整灰度采样 | /flow/version/gray/sampling | POST | 调整灰度参数（状态不变） |
| 发布版本 | /flow/version/publish | POST | 空跑结束/灰度中→已发布 |
| 回滚版本 | /flow/version/rollback | POST | 空跑结束/灰度中→草稿 |
| 查询采样配置 | /flow/version/sampling/get | GET | 查询采样配置 |

## 3. 版本状态机

```
                    ┌──────────────────────────────────────┐
                    │                                      ▼
[草稿] ──(开始空跑)──► [空跑中] ──(结束空跑)──► [空跑结束]
   ▲                      │                        │
   │                      │                        │
   │                      ▼                        ├──(开始灰度)──► [灰度中] ──(发布)──► [已发布] ──(被替代)──► [已废弃]
   │                 (手动结束)                      │                    │
   │                                               │                    │
   └────────────────────(回滚)◄────────────────────┘                    │
                                                                        │
                                            ◄───────(回滚)───────────────┘
```

### 3.1 状态说明

| 状态 | 状态码 | 含义 |
|-----|-------|------|
| 草稿 | DRAFT | 可自由编辑 YAML 配置 |
| 空跑中 | DRY_RUN | 按采样规则执行空跑验证，配置锁定不可编辑 |
| 空跑结束 | DRY_RUN_DONE | 空跑已完成，可查看空跑结果 |
| 灰度中 | GRAY | 按采样规则接入线上部分流量，可调整灰度参数 |
| 已发布 | PUBLISHED | 全量上线，承接所有流量 |
| 已废弃 | DEPRECATED | 被新版本替代，不再接收流量 |

### 3.2 状态变更规则

| 操作 | 前置状态 | 目标状态 | 二次确认 | 说明 |
|-----|---------|---------|---------|------|
| 新建版本 | - | 草稿 | 否 | 创建流程时系统自动创建v1；后续手动创建 |
| 开始空跑 | 草稿 | 空跑中 | 否 | 需配置空跑参数（空跑时间、采样方式） |
| 结束空跑 | 空跑中 | 空跑结束 | 否 | 手动结束或到期自动结束 |
| 再次空跑 | 空跑结束 | 空跑中 | 否 | 重新执行空跑验证 |
| 回滚 | 空跑结束 | 草稿 | 否 | 退回草稿，可修改配置 |
| 开始灰度 | 空跑结束 | 灰度中 | 否 | 仅当流程已有「已发布」版本时可用 |
| 发布（首版本） | 空跑结束 | 已发布 | **是** | 流程无「已发布」版本时，跳过灰度直接全量发布 |
| 回滚 | 灰度中 | 草稿 | **是** | 退回草稿，可修改配置 |
| 发布 | 灰度中 | 已发布 | **是** | 全量上线；旧「已发布」版本自动变「已废弃」 |
| （自动） | 已发布 | 已废弃 | — | 新版本发布时自动触发，非手动操作 |
| 删除版本 | 草稿 | — | **是** | 仅当该版本不是流程的唯一版本时可删除 |

## 4. 业务校验规则

### 4.1 创建版本

| 校验项 | 规则 | 错误码 |
|-------|------|-------|
| 流程存在性 | 根据flowCode查询Flow表，必须存在 | FLOW_NOT_FOUND |
| 版本号唯一 | 同一flowCode下version不能重复 | VERSION_DUPLICATED |
| 创建条件 | 仅有已发布版本且无进行中版本时可创建新版本 | VERSION_CREATE_NOT_ALLOWED |
| 备注长度 | 备注不少于5个字 | REMARK_TOO_SHORT |

### 4.2 更新版本

| 校验项 | 规则 | 错误码 |
|-------|------|-------|
| 版本存在性 | 根据flowCode和version查询，必须存在 | VERSION_NOT_FOUND |
| 状态限制 | 只能在DRAFT状态下更新 | VERSION_STATUS_NOT_ALLOWED |
| 流程启停 | 流程不能为「已停用」状态 | FLOW_DISABLED |
| configContent格式 | 必须通过YAML语法校验和流程静态结构校验 | INVALID_CONFIG_CONTENT |

### 4.3 删除版本

| 校验项 | 规则 | 错误码 |
|-------|------|-------|
| 版本存在性 | 必须存在 | VERSION_NOT_FOUND |
| 状态限制 | 只能在DRAFT状态下删除 | VERSION_STATUS_NOT_ALLOWED |
| 唯一版本限制 | 不能删除流程的唯一版本 | CANNOT_DELETE_ONLY_VERSION |
| 流程启停 | 流程不能为「已停用」状态 | FLOW_DISABLED |

### 4.4 开始空跑

| 校验项 | 规则 | 错误码 |
|-------|------|-------|
| 版本存在性 | 必须存在 | VERSION_NOT_FOUND |
| 状态限制 | 必须在DRAFT状态 | VERSION_STATUS_NOT_ALLOWED |
| 流程启停 | 流程不能为「已停用」状态 | FLOW_DISABLED |
| 配置有效性 | configContent必须通过校验 | INVALID_CONFIG_CONTENT |

### 4.5 开始灰度

| 校验项 | 规则 | 错误码 |
|-------|------|-------|
| 版本存在性 | 必须存在 | VERSION_NOT_FOUND |
| 状态限制 | 必须在DRY_RUN_DONE状态 | VERSION_STATUS_NOT_ALLOWED |
| 流程启停 | 流程不能为「已停用」状态 | FLOW_DISABLED |
| 已发布版本 | 流程必须有「已发布」版本 | NO_PUBLISHED_VERSION |

### 4.6 发布版本

| 校验项 | 规则 | 错误码 |
|-------|------|-------|
| 版本存在性 | 必须存在 | VERSION_NOT_FOUND |
| 状态限制 | 必须在DRY_RUN_DONE或GRAY状态 | VERSION_STATUS_NOT_ALLOWED |
| 流程启停 | 流程不能为「已停用」状态 | FLOW_DISABLED |

### 4.7 回滚版本

| 校验项 | 规则 | 错误码 |
|-------|------|-------|
| 版本存在性 | 必须存在 | VERSION_NOT_FOUND |
| 状态限制 | 必须是DRY_RUN_DONE或GRAY状态 | VERSION_STATUS_NOT_ALLOWED |
| 流程启停 | 流程不能为「已停用」状态 | FLOW_DISABLED |

## 5. 版本号生成规则

- 创建流程时自动创建版本1（草稿）
- 版本号自然数递增（1, 2, 3...），无需手动指定
- 创建新版本时，YAML配置从生效版本复制

## 6. 采样配置

### 6.1 采样类型

| 类型 | 编码 | 说明 | 采样值含义 |
|-----|------|------|----------|
| 按比例 | PERCENT | 百分比采样 | 0-100，表示百分比 |
| 按条数 | FIXED | 固定采样 | 每天固定条数 |

### 6.2 空跑配置

| 字段 | 类型 | 说明 |
|-----|------|------|
| 空跑时间 | Integer | 空跑持续天数（1-7） |
| 采样类型 | String | PERCENT 或 FIXED |
| 采样值 | Integer | 百分比（0-100）或条数 |

### 6.3 灰度配置

| 字段 | 类型 | 说明 |
|-----|------|------|
| 采样类型 | String | PERCENT 或 FIXED |
| 采样值 | Integer | 百分比（0-100）或条数 |

## 7. 版本操作日志

### 7.1 日志表字段

| 字段 | 类型 | 说明 |
|-----|------|------|
| id | Long | 主键 |
| flowCode | String | 流程编码 |
| version | Integer | 版本号 |
| action | String | 操作名称 |
| fromStatus | String | 变更前状态（新建版本时为空） |
| toStatus | String | 变更后状态 |
| operator | String | 操作人（系统自动操作时记「system」） |
| triggerType | String | 触发方式：manual（手动）、auto（自动）、system（系统联动） |
| remark | String | 操作备注（可选） |
| createdAt | DateTime | 操作时间 |

### 7.2 action取值

| action | fromStatus | toStatus | 触发方式 |
|--------|-----------|----------|---------|
| 新建版本 | — | DRAFT | manual/system |
| 开始空跑 | DRAFT | DRY_RUN | manual |
| 结束空跑 | DRY_RUN | DRY_RUN_DONE | manual/auto |
| 再次空跑 | DRY_RUN_DONE | DRY_RUN | manual |
| 回滚 | DRY_RUN_DONE/GRAY | DRAFT | manual |
| 开始灰度 | DRY_RUN_DONE | GRAY | manual |
| 发布 | DRY_RUN_DONE/GRAY | PUBLISHED | manual |
| 自动废弃 | PUBLISHED | DEPRECATED | system |
| 删除版本 | DRAFT | — | manual |

## 8. 模块设计

### 8.1 新增/修改文件

```
textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/
├── admin/
│   ├── service/
│   │   ├── FlowVersionService.java          # 接口
│   │   └── impl/
│   │       └── FlowVersionServiceImpl.java  # 实现
│   └── controller/
│       └── CsFlowVersionController.java      # 修改 - 接入Service
├── dao/
│   ├── pojo/
│   │   ├── FlowSamplingConfig.java          # 新建 - 采样配置实体
│   │   └── FlowVersionLog.java              # 新建 - 版本日志实体
│   └── mapper/
│       ├── FlowSamplingConfigMapper.java    # 新建
│       └── FlowVersionLogMapper.java        # 新建
```

### 8.2 Service接口方法

```java
public interface FlowVersionService {
    
    // ==================== 基础CRUD ====================
    
    /**
     * 分页查询版本列表
     */
    PageResp<VersionListResp> listVersions(VersionListReq req);

    /**
     * 获取版本详情
     */
    VersionGetResp getVersion(VersionGetReq req);

    /**
     * 新建版本
     */
    void createVersion(VersionCreateReq req);

    /**
     * 删除版本（仅草稿状态）
     */
    void deleteVersion(VersionDeleteReq req);

    /**
     * 更新版本YAML配置（仅草稿状态）
     */
    void updateVersion(VersionUpdateReq req);

    // ==================== 状态变更 ====================

    /**
     * 开始空跑（草稿→空跑中）
     */
    void startDryRun(VersionDryRunStartReq req);

    /**
     * 结束空跑（空跑中→空跑结束）
     */
    void endDryRun(VersionDryRunEndReq req);

    /**
     * 再次空跑（空跑结束→空跑中）
     */
    void restartDryRun(VersionDryRunRestartReq req);

    /**
     * 开始灰度（空跑结束→灰度中，需有已发布版本）
     */
    void startGray(VersionGrayStartReq req);

    /**
     * 调整灰度采样（状态不变）
     */
    void adjustGraySampling(VersionGraySamplingReq req);

    /**
     * 发布版本（空跑结束/灰度中→已发布）
     */
    void publishVersion(VersionPublishReq req);

    /**
     * 回滚版本（空跑结束/灰度中→草稿）
     */
    void rollbackVersion(VersionRollbackReq req);

    /**
     * 查询采样配置
     */
    VersionSamplingGetResp getSamplingConfig(VersionSamplingGetReq req);
}
```

## 9. 开发方式

- TDD（测试驱动开发）：先写测试用例，再写实现代码
- JavaDoc：所有类和方法必须添加完整注释

## 10. 参考资料

- [需求_多轮流程管理](../prd/需求_多轮流程管理.md) - 需求来源
- [需求_多轮对话引擎](../prd/需求_多轮对话引擎.md) - 流程配置校验规则
- [设计_数据库表结构](../design/database/设计_数据库表结构.md) - flow_version表结构

---

**设计日期**：2026-05-09
**设计人**：AI
