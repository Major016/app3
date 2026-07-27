package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.textengine.chat.graph.admin.exp.ConcurrentConflictException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ParseResult;
import cn.caijiajia.textengine.chat.graph.admin.service.FlowVersionCommandService;
import cn.caijiajia.textengine.chat.graph.admin.service.support.FlowVersionConfigSupport;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.CommonValidator;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.FlowValidator;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.VersionValidator;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEnableStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionAction;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.SamplingConfigType;
import cn.caijiajia.textengine.chat.graph.common.constant.TriggerType;
import cn.caijiajia.textengine.chat.graph.common.constant.VersionAction;
import cn.caijiajia.textengine.chat.graph.dao.FlowRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowVersionRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowSamplingConfig;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import cn.caijiajia.textengine.chat.graph.log.event.FlowVersionOperationEvent;
import cn.caijiajia.textengine.chat.graph.log.service.FlowVersionLogService;
import cn.caijiajia.textengine.common.req.api.csflow.VersionCreateReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionDeleteReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionDryRunEndReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionDryRunStartReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionGraySamplingReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionGrayStartReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionPublishReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionRollbackReq;
import cn.caijiajia.textengine.common.req.api.csflow.VersionUpdateReq;
import cn.caijiajia.textengine.common.resp.ResultResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.time.LocalDateTime;

/**
 * 流程版本命令服务实现。
 * <p>
 * 负责所有版本的写操作：创建、删除、更新、状态变更（空跑/灰度/发布/回滚）。
 * 带事务，业务校验。
 * <p>
 * 职责划分：
 * <ul>
 *   <li>数据异常判断（存在性）由 Service 层负责</li>
 *   <li>业务规则校验由 Validator 层负责</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Slf4j
@Service
public class FlowVersionCommandServiceImpl implements FlowVersionCommandService {

    @Autowired
    private FlowVersionRepository flowVersionRepository;

    @Autowired
    private FlowRepository flowRepository;

    @Autowired
    private CommonValidator commonValidator;

    @Autowired
    private FlowValidator flowValidator;

    @Autowired
    private VersionValidator versionValidator;

    @Autowired
    private FlowVersionConfigSupport flowVersionConfigService;

    @Autowired
    private FlowVersionLogService flowVersionLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createVersion(VersionCreateReq req) {
        String operator = commonValidator.requireOperator();

        // 1. 查询 + 数据异常判断
        Flow flow = getFlow(req.getFlowCode());

        // 2. 业务规则校验
        flowValidator.ensureNotDisabled(flow);
        versionValidator.ensureCreateAllowed(req.getFlowCode());

        // 3. 执行
        // 获取已发布版本配置
        FlowVersion publishedVersion = flowVersionRepository.findPublishedVersion(req.getFlowCode());

        // 计算新版本号（使用 MAX 查询，避免加载全部版本）
        int newVersionNum = flowVersionRepository.getMaxVersionNumber(req.getFlowCode()) + 1;
        FlowVersion newVersion = FlowVersion.builder()
                .tenantCode(flow.getTenantCode())
                .flowCode(req.getFlowCode())
                .version(newVersionNum)
                .status(FlowVersionStatus.DRAFT.getCode())
                .configContent(publishedVersion != null ? publishedVersion.getConfigContent() : StringUtils.EMPTY)
                .definitionContent(publishedVersion != null ? publishedVersion.getDefinitionContent() : null)
                .canvasLayout(publishedVersion != null ? publishedVersion.getCanvasLayout() : null)
                .remark(req.getRemark())
                .createdBy(operator)
                .updatedBy(operator)
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();

        try {
            flowVersionRepository.saveVersion(newVersion);
        } catch (DuplicateKeyException e) {
            throw new ConcurrentConflictException();
        }

        // 复制已发布版本的统计数据和引用关系到新版本
        if (publishedVersion != null) {
            flowVersionConfigService.copyMetaData(publishedVersion, newVersionNum, operator);
        }


        // 记录操作日志
        recordVersionLog(newVersion, VersionAction.CREATE,
                null, FlowVersionStatus.DRAFT.getCode(), operator, TriggerType.MANUAL, req.getRemark());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteVersion(VersionDeleteReq req) {

        String operator = commonValidator.requireOperator();

        // 1. 查询 + 数据异常判断
        Flow flow = getFlow(req.getFlowCode());

        // 2. 业务规则校验
        flowValidator.ensureNotDisabled(flow);
        FlowVersion version = getFlowVersion(req.getFlowCode(), req.getVersion());

        versionValidator.ensureDeleteAllowed(version);

        // 3. CAS 删除版本（匹配当前状态，避免并发删除）
        int rows = flowVersionRepository.deleteIfMatch(version.getId(), version.getStatus());
        if (rows == 0) {
            throw new ConcurrentConflictException();
        }

        // 删除统计数据（包含引用信息）
        flowVersionConfigService.clearMetaData(version);

        // 记录操作日志
        recordVersionLog(version, VersionAction.DELETE_VERSION,
                FlowVersionStatus.DRAFT.getCode(), null, operator, TriggerType.MANUAL, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultResp<Void> updateVersion(VersionUpdateReq req) {

        String operator = commonValidator.requireOperator();

        // 1. 查询 + 数据异常判断
        Flow flow = getFlow(req.getFlowCode());

        // 2. 流程未停用校验
        flowValidator.ensureNotDisabled(flow);

        FlowVersion version = getFlowVersion(req.getFlowCode(), req.getVersion());


        // 4. 分开处理：配置内容/画布布局需要 CAS 状态匹配，备注不需要

        // 4.1 如果有配置内容/画布布局更新，使用 CAS 更新（匹配原始状态）
        if (StringUtils.isNotBlank(req.getConfigContent())) {

            versionValidator.ensureUpdateAllowed(version);

            FlowVersion configUpdateVersion = new FlowVersion();
            configUpdateVersion.setId(version.getId());
            configUpdateVersion.setCanvasLayout(req.getCanvasLayout());
            configUpdateVersion.setUpdatedBy(operator);
            configUpdateVersion.setUpdatedAt(new Date());

            ParseResult<FlowVersionConfigSupport.FlowConfigMetaData> parseResult = flowVersionConfigService.parseAndSaveMetadata(
                    version, req.getConfigContent(), operator);

            if (!parseResult.isValid()) {
                return ResultResp.fail(parseResult.formatErrors());
            }

            configUpdateVersion.setConfigContent(req.getConfigContent());
            configUpdateVersion.setDefinitionContent(parseResult.getData().getDefinitionContent());


            int rows = flowVersionRepository.updateIfMatch(configUpdateVersion, version.getStatus());
            if (rows == 0) {
                throw new ConcurrentConflictException();
            }
        }

        // 4.2 备注随时可修改（不需要状态匹配）
        if (req.getRemark() != null) {
            FlowVersion remarkUpdateVersion = new FlowVersion();
            remarkUpdateVersion.setId(version.getId());
            remarkUpdateVersion.setRemark(req.getRemark().trim());
            remarkUpdateVersion.setUpdatedBy(operator);
            remarkUpdateVersion.setUpdatedAt(new Date());

            flowVersionRepository.updateByPrimaryKey(remarkUpdateVersion);
        }

        return ResultResp.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startDryRun(VersionDryRunStartReq req) {
        String operator = commonValidator.requireOperator();

        // 1. 查询 + 数据异常判断
        Flow flow = getFlow(req.getFlowCode());
        flowValidator.ensureNotDisabled(flow);

        FlowVersion version = getFlowVersion(req.getFlowCode(), req.getVersion());

        // 2. 业务规则校验
        versionValidator.ensureStartDryRunAllowed(version);

        // 3. CAS 更新状态（构造新对象，只包含必要字段，避免全字段覆盖）
        String fromStatus = version.getStatus();
        FlowVersion updateVersion = new FlowVersion();
        updateVersion.setId(version.getId());
        updateVersion.setStatus(FlowVersionStatus.DRY_RUN.getCode());
        updateVersion.setUpdatedBy(operator);
        updateVersion.setUpdatedAt(new Date());

        int rows = flowVersionRepository.updateIfMatch(updateVersion, version.getStatus());

        if (rows == 0) {
            throw new ConcurrentConflictException();
        }

        // 保存空跑采样配置
        FlowSamplingConfig dryRunConfig = FlowSamplingConfig.builder()
                .tenantCode(flow.getTenantCode())
                .flowCode(version.getFlowCode())
                .version(version.getVersion())
                .configType(SamplingConfigType.DRY_RUN.getCode())
                .samplingType(req.getSamplingType())
                .samplingValue(req.getSamplingValue())
                .durationDays(req.getDurationDays())
                .build();
        saveSamplingConfig(dryRunConfig, operator);

        // 记录操作日志
        VersionAction action = FlowVersionStatus.DRAFT.getCode().equals(fromStatus)
                ? VersionAction.START_DRY_RUN : VersionAction.RESTART_DRY_RUN;
        recordVersionLog(version, action,
                fromStatus, FlowVersionStatus.DRY_RUN.getCode(), operator, TriggerType.MANUAL, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endDryRun(VersionDryRunEndReq req) {

        String operator = commonValidator.requireOperator();

        Flow flow = getFlow(req.getFlowCode());

        // 1. 查询 + 数据异常判断
        FlowVersion version = getFlowVersion(flow.getFlowCode(), req.getVersion());

        // 2. 业务规则校验
        versionValidator.ensureEndDryRunAllowed(version);

        // 3. CAS 更新状态（构造新对象，只包含必要字段，避免全字段覆盖）
        String fromStatus = version.getStatus();
        FlowVersion updateVersion = new FlowVersion();
        updateVersion.setId(version.getId());
        updateVersion.setStatus(FlowVersionStatus.DRY_RUN_DONE.getCode());
        updateVersion.setUpdatedBy(operator);
        updateVersion.setUpdatedAt(new Date());

        int rows = flowVersionRepository.updateIfMatch(updateVersion, version.getStatus());

        if (rows == 0) {
            throw new ConcurrentConflictException();
        }

        // 更新采样配置结束时间
        FlowSamplingConfig samplingConfig = flowVersionRepository.findSamplingConfig(
                req.getFlowCode(), req.getVersion(), SamplingConfigType.DRY_RUN.getCode());
        if (samplingConfig != null) {
            samplingConfig.setEndAt(new Date());
            samplingConfig.setUpdatedBy(operator);
            samplingConfig.setUpdatedAt(new Date());
            flowVersionRepository.updateSamplingConfig(samplingConfig);
        }

        // 记录操作日志
        recordVersionLog(version, VersionAction.END_DRY_RUN,
                fromStatus, FlowVersionStatus.DRY_RUN_DONE.getCode(), operator, TriggerType.MANUAL, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startGray(VersionGrayStartReq req) {

        String operator = commonValidator.requireOperator();

        // 1. 查询 + 数据异常判断
        Flow flow = getFlow(req.getFlowCode());
        flowValidator.ensureNotDisabled(flow);

        FlowVersion version = getFlowVersion(req.getFlowCode(), req.getVersion());

        // 2. 业务规则校验
        versionValidator.ensureStartGrayAllowed(version);

        // 3. CAS 更新状态（构造新对象，只包含必要字段，避免全字段覆盖）
        String fromStatus = version.getStatus();
        FlowVersion updateVersion = new FlowVersion();
        updateVersion.setId(version.getId());
        updateVersion.setStatus(FlowVersionStatus.GRAY.getCode());
        updateVersion.setUpdatedBy(operator);
        updateVersion.setUpdatedAt(new Date());

        int rows = flowVersionRepository.updateIfMatch(updateVersion, version.getStatus());

        if (rows == 0) {
            throw new ConcurrentConflictException();
        }

        // 保存灰度采样配置
        FlowSamplingConfig grayConfig = FlowSamplingConfig.builder()
                .tenantCode(flow.getTenantCode())
                .flowCode(version.getFlowCode())
                .version(version.getVersion())
                .configType(SamplingConfigType.GRAY.getCode())
                .samplingType(req.getSamplingType())
                .samplingValue(req.getSamplingValue())
                .build();
        saveSamplingConfig(grayConfig, operator);

        // 记录操作日志
        recordVersionLog(version, VersionAction.START_GRAY,
                fromStatus, FlowVersionStatus.GRAY.getCode(), operator, TriggerType.MANUAL, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustGraySampling(VersionGraySamplingReq req) {
        String operator = commonValidator.requireOperator();

        // 1. 查询 + 数据异常判断
        Flow flow = getFlow(req.getFlowCode());
        flowValidator.ensureNotDisabled(flow);

        FlowVersion version = getFlowVersion(req.getFlowCode(), req.getVersion());

        // 2. 业务规则校验
        versionValidator.ensureAdjustGrayAllowed(version);

        // 3. 执行
        // 更新灰度采样配置
        FlowSamplingConfig samplingConfig = flowVersionRepository.findSamplingConfig(
                req.getFlowCode(), req.getVersion(), SamplingConfigType.GRAY.getCode());
        if (samplingConfig != null) {
            samplingConfig.setSamplingType(req.getSamplingType());
            samplingConfig.setSamplingValue(req.getSamplingValue());
            samplingConfig.setUpdatedBy(operator);
            samplingConfig.setUpdatedAt(new Date());
            flowVersionRepository.updateSamplingConfig(samplingConfig);
        }

        // 记录操作日志
        recordVersionLog(version, VersionAction.ADJUST_GRAY,
                version.getStatus(), version.getStatus(), operator, TriggerType.MANUAL, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishVersion(VersionPublishReq req) {
        String operator = commonValidator.requireOperator();

        // 1. 查询 + 数据异常判断
        Flow flow = getFlow(req.getFlowCode());
        flowValidator.ensureNotDisabled(flow);

        FlowVersion version = getFlowVersion(req.getFlowCode(), req.getVersion());

        // 2. 业务规则校验
        versionValidator.ensurePublishAllowed(version);

        // 3. 执行

        // 3.1 CAS 废弃旧的已发布版本（需要状态匹配 PUBLISHED）
        FlowVersion publishedVersion = flowVersionRepository.findPublishedVersion(flow.getFlowCode());
        if (publishedVersion != null) {
            FlowVersion deprecateVersion = new FlowVersion();
            deprecateVersion.setId(publishedVersion.getId());
            deprecateVersion.setStatus(FlowVersionStatus.DEPRECATED.getCode());
            deprecateVersion.setDeprecatedAt(new Date());
            deprecateVersion.setUpdatedBy(operator);
            deprecateVersion.setUpdatedAt(new Date());

            int deprecateRows = flowVersionRepository.updateIfMatch(
                    deprecateVersion,
                    FlowVersionStatus.PUBLISHED.getCode());

            if (deprecateRows == 0) {
                throw new ConcurrentConflictException();
            }

            // 记录旧版本废弃日志
            recordVersionLog(publishedVersion, VersionAction.AUTO_DEPRECATE,
                    FlowVersionStatus.PUBLISHED.getCode(), FlowVersionStatus.DEPRECATED.getCode(),
                    operator, TriggerType.SYSTEM, null);
        }

        // 3.2 CAS 发布当前版本
        String fromStatus = version.getStatus();
        FlowVersion publishVersion = new FlowVersion();
        publishVersion.setId(version.getId());
        publishVersion.setStatus(FlowVersionStatus.PUBLISHED.getCode());
        publishVersion.setPublishedAt(new Date());
        publishVersion.setUpdatedBy(operator);
        publishVersion.setUpdatedAt(new Date());

        int publishRows = flowVersionRepository.updateIfMatch(publishVersion, fromStatus);

        if (publishRows == 0) {
            throw new ConcurrentConflictException();
        }

        // 3.3 更新流程的生效版本（选择性更新，构造新对象，只设置要更新的字段）
        Flow updateFlow = new Flow();
        updateFlow.setId(flow.getId());
        updateFlow.setEffectiveVersion(req.getVersion());
        // 首版本发布时，自动将流程启停状态设为已启用
        if (FlowEnableStatus.INITIALIZED.getCode().equals(flow.getEnableStatus())) {
            updateFlow.setEnableStatus(FlowEnableStatus.ENABLED.getCode());
        }
        updateFlow.setUpdatedBy(operator);
        updateFlow.setUpdatedAt(new Date());
        flowRepository.updateByPrimaryKey(updateFlow);

        // 记录操作日志
        recordVersionLog(version, VersionAction.PUBLISH,
                fromStatus, FlowVersionStatus.PUBLISHED.getCode(), operator, TriggerType.MANUAL, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollbackVersion(VersionRollbackReq req) {
        String operator = commonValidator.requireOperator();

        // 1. 查询 + 数据异常判断
        Flow flow = getFlow(req.getFlowCode());
        // 2. 业务规则校验
        flowValidator.ensureNotDisabled(flow);

        FlowVersion version = getFlowVersion(req.getFlowCode(), req.getVersion());

        versionValidator.ensureRollBackAllowed(version);

        // 3. CAS 更新状态（构造新对象，只包含必要字段，避免全字段覆盖）
        String fromStatus = version.getStatus();
        FlowVersion updateVersion = new FlowVersion();
        updateVersion.setId(version.getId());
        updateVersion.setStatus(FlowVersionStatus.DRAFT.getCode());
        updateVersion.setUpdatedBy(operator);
        updateVersion.setUpdatedAt(new Date());

        int rows = flowVersionRepository.updateIfMatch(updateVersion, version.getStatus());

        if (rows == 0) {
            throw new ConcurrentConflictException();
        }

        // 记录操作日志
        recordVersionLog(version, VersionAction.ROLLBACK,
                fromStatus, FlowVersionStatus.DRAFT.getCode(), operator, TriggerType.MANUAL, null);
    }

    // ==================== 私有方法 ====================

    private Flow getFlow(String flowCode) {
        Flow flow = flowRepository.findByFlowCode(flowCode);
        if (flow == null) {
            throw new CsFlowBizException(CsFlowErrorCode.FLOW_NOT_EXISTS);
        }
        return flow;
    }

    private FlowVersion getFlowVersion(String flowCode, Integer version) {
        FlowVersion flowVersion = flowVersionRepository.findByFlowCodeAndVersion(flowCode, version);
        if (flowVersion == null) {
            throw new CsFlowBizException(CsFlowErrorCode.VERSION_NOT_FOUND);
        }
        return flowVersion;
    }

    /**
     * 保存采样配置。
     * <p>
     * 如果配置已存在则更新，否则新增。
     *
     * @param config 采样配置（包含 tenantCode、flowCode、version、configType、samplingType、samplingValue、durationDays）
     * @param operator 操作人
     */
    private void saveSamplingConfig(FlowSamplingConfig config, String operator) {
        Date now = new Date();
        Date endAt = null;
        if (config.getDurationDays() != null) {
            endAt = new Date(now.getTime() + (long) config.getDurationDays() * 24 * 60 * 60 * 1000);
        }

        FlowSamplingConfig existingConfig = flowVersionRepository.findSamplingConfig(
                config.getFlowCode(), config.getVersion(), config.getConfigType());

        if (existingConfig != null) {
            existingConfig.setSamplingType(config.getSamplingType());
            existingConfig.setSamplingValue(config.getSamplingValue());
            existingConfig.setDurationDays(config.getDurationDays());
            existingConfig.setStartAt(now);
            existingConfig.setEndAt(endAt);
            existingConfig.setUpdatedBy(operator);
            existingConfig.setUpdatedAt(now);
            flowVersionRepository.updateSamplingConfig(existingConfig);
        } else {
            config.setStartAt(now);
            config.setEndAt(endAt);
            config.setCreatedBy(operator);
            config.setUpdatedBy(operator);
            config.setCreatedAt(now);
            config.setUpdatedAt(now);
            flowVersionRepository.saveSamplingConfig(config);
        }
    }

    /**
     * 记录版本操作日志。
     * <p>
     * 使用 FlowVersionLogService 异步写入日志。
     *
     * @param flowVersion 版本实体
     * @param action      操作动作
     * @param fromStatus  变更前状态
     * @param toStatus    变更后状态
     * @param operator    操作人
     * @param triggerType 触发类型
     * @param remark      备注
     */
    private void recordVersionLog(FlowVersion flowVersion,
                                   VersionAction action, String fromStatus, String toStatus,
                                   String operator, TriggerType triggerType, String remark) {
        FlowVersionOperationEvent event = FlowVersionOperationEvent.builder()
                .tenantCode(flowVersion.getTenantCode())
                .flowCode(flowVersion.getFlowCode())
                .version(flowVersion.getVersion())
                .action(FlowVersionAction.fromCode(action.getCode()))
                .fromStatus(fromStatus)
                .toStatus(toStatus)
                .operator(operator)
                .triggerType(triggerType)
                .remark(remark)
                .timestamp(LocalDateTime.now())
                .build();
        flowVersionLogService.submit(event);
    }
}
