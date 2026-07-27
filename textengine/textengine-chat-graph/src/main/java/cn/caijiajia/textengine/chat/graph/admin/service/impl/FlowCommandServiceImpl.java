package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.textengine.chat.graph.admin.exp.ConcurrentConflictException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.admin.service.FlowCommandService;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.CommonValidator;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.FlowValidator;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEnableStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionAction;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.TriggerType;
import cn.caijiajia.textengine.chat.graph.dao.FlowRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowStatisticRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowVersionRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import cn.caijiajia.textengine.chat.graph.log.event.FlowVersionOperationEvent;
import cn.caijiajia.textengine.chat.graph.log.service.FlowVersionLogService;
import cn.caijiajia.textengine.common.req.api.csflow.FlowCreateReq;
import cn.caijiajia.textengine.common.req.api.csflow.FlowDeleteReq;
import cn.caijiajia.textengine.common.req.api.csflow.FlowDisableReq;
import cn.caijiajia.textengine.common.req.api.csflow.FlowEnableReq;
import cn.caijiajia.textengine.common.req.api.csflow.FlowUpdateReq;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 流程命令服务实现。
 * <p>
 * 负责所有流程的写操作：创建、删除、启停、修改。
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
@Service
public class FlowCommandServiceImpl implements FlowCommandService {

    @Autowired
    private FlowRepository flowRepository;
    @Autowired
    private FlowVersionRepository flowVersionRepository;
    @Autowired
    private FlowStatisticRepository flowStatisticRepository;
    @Autowired
    private CommonValidator commonValidator;
    @Autowired
    private FlowValidator flowValidator;
    @Autowired
    private FlowVersionLogService flowVersionLogService;

    /**
     * 创建新的业务流程及其初始草稿版本。
     * <p>
     * 该方法执行以下操作：
     * 1. 校验租户代码、操作人及流程编码的唯一性。
     * 2. 构建并保存流程主实体，状态初始化为"已初始化"。
     * 3. 自动创建该流程的第一个版本（版本号为1），状态为"草稿"，配置内容为空。
     * </p>
     *
     * @param req 流程创建请求对象，包含流程编码、名称、类型、层级、业务域及描述等信息
     */
    @Override
    @Transactional
    public void createFlow(FlowCreateReq req) {
        String tenantCode = req.getTenantCode();
        String operator = commonValidator.requireOperator();
        flowValidator.ensureCodeValid(req.getFlowCode(), req.getBizDomain());

        Date now = new Date();

        // 构建流程主实体并设置默认值
        Flow flow = Flow.builder()
                .tenantCode(tenantCode)
                .flowCode(req.getFlowCode())
                .flowName(req.getFlowName())
                .flowType(StringUtils.defaultIfBlank(req.getFlowType(), FlowType.MAIN.getCode()))
                .flowLevel(req.getFlowLevel())
                .bizDomain(req.getBizDomain())
                .description(req.getDescription())
                .enableStatus(FlowEnableStatus.INITIALIZED.getCode())
                .effectiveVersion(null)
                .createdBy(operator)
                .updatedBy(operator)
                .createdAt(now)
                .updatedAt(now)
                .build();

        flowRepository.save(flow);

        // 自动创建初始草稿版本（版本1）
        FlowVersion version1 = FlowVersion.builder()
                .tenantCode(tenantCode)
                .flowCode(req.getFlowCode())
                .version(1)
                .remark(flow.getDescription())
                .status(FlowVersionStatus.DRAFT.getCode())
                .configContent(StringUtils.EMPTY)
                .createdBy(operator)
                .updatedBy(operator)
                .createdAt(now)
                .updatedAt(now)
                .build();
        flowVersionRepository.saveVersion(version1);

        // 记录版本创建日志
        recordVersionLog(version1, FlowVersionAction.CREATE,
                null, FlowVersionStatus.DRAFT.getCode(), operator, TriggerType.MANUAL, version1.getRemark());
    }

    @Override
    @Transactional
    public void deleteFlow(FlowDeleteReq req) {
        // 1. 查询 + 数据异常判断
        Flow flow = getFlow(req.getFlowCode());

        // 2. 业务规则校验：只有初始化状态才能删除
        flowValidator.ensureDeleteAllowed(flow);

        // 3. CAS 删除（匹配当前状态，避免并发删除）
        int rows = flowRepository.deleteIfMatch(flow.getId(), flow.getEnableStatus());
        if (rows == 0) {
            throw new ConcurrentConflictException();
        }

        // 删除所有版本
        flowVersionRepository.deleteByFlowCode(req.getFlowCode());

        // 删除关联的统计数据
        flowStatisticRepository.deleteByFlowCode(req.getFlowCode());
    }

    @Override
    @Transactional
    public void enableFlow(FlowEnableReq req) {
        String operator = commonValidator.requireOperator();

        Flow flow = getFlow(req.getFlowCode());

        // 2. 业务规则校验：只有停用状态才能启用
        flowValidator.ensureEnableAllowed(flow);

        // 3. CAS 更新（传入原始状态，避免并发覆盖）
        Flow updateFlow = new Flow();
        updateFlow.setId(flow.getId());
        updateFlow.setEnableStatus(FlowEnableStatus.ENABLED.getCode());
        updateFlow.setUpdatedBy(operator);
        updateFlow.setUpdatedAt(new Date());

        int rows = flowRepository.updateIfMatch(updateFlow, flow.getEnableStatus());
        if (rows == 0) {
            throw new ConcurrentConflictException();
        }
    }

    @Override
    @Transactional
    public void disableFlow(FlowDisableReq req) {
        String operator = commonValidator.requireOperator();

        // 1. 查询 + 数据异常判断
        Flow flow = getFlow(req.getFlowCode());

        // 2. 业务规则校验：只有启用状态才能停用（包含子流程引用检查）
        flowValidator.ensureDisableAllowed(flow);

        // 3. CAS 更新（传入原始状态，避免并发覆盖）
        Flow updateFlow = new Flow();
        updateFlow.setId(flow.getId());
        updateFlow.setEnableStatus(FlowEnableStatus.DISABLED.getCode());
        updateFlow.setUpdatedBy(operator);
        updateFlow.setUpdatedAt(new Date());

        int rows = flowRepository.updateIfMatch(updateFlow, flow.getEnableStatus());
        if (rows == 0) {
            throw new ConcurrentConflictException();
        }
    }

    @Override
    @Transactional
    public void updateFlowBasicInfo(FlowUpdateReq req) {
        String operator = commonValidator.requireOperator();

        // 1. 查询 + 数据异常判断
        Flow flow = getFlow(req.getFlowCode());

        // 2. 业务规则校验（流程名称唯一性）
        flowValidator.ensureNameUnique(req.getFlowName(), req.getFlowCode());

        // 3. 选择性更新（构造新对象，只设置要更新的字段，updateByPrimaryKey 自动忽略 null）
        Flow updateFlow = new Flow();
        updateFlow.setId(flow.getId());
        updateFlow.setFlowName(req.getFlowName());
        updateFlow.setFlowLevel(req.getFlowLevel());
        updateFlow.setBizDomain(req.getBizDomain());
        updateFlow.setDescription(req.getDescription());
        updateFlow.setUpdatedBy(operator);
        updateFlow.setUpdatedAt(new Date());

        flowRepository.updateByPrimaryKey(updateFlow);
    }

    // ==================== 私有方法 ====================

    private Flow getFlow(String req) {
        // 1. 查询 + 数据异常判断
        Flow flow = flowRepository.findByFlowCode(req);
        if (flow == null) {
            throw new CsFlowBizException(CsFlowErrorCode.FLOW_NOT_EXISTS);
        }
        return flow;
    }

    /**
     * 记录版本操作日志。
     *
     * @param flowVersion 流程版本
     * @param action      操作类型
     * @param fromStatus  变更前状态
     * @param toStatus    变更后状态
     * @param operator    操作人
     * @param triggerType 触发类型
     * @param remark      操作备注
     */
    private void recordVersionLog(FlowVersion flowVersion,
                                   FlowVersionAction action, String fromStatus, String toStatus,
                                   String operator, TriggerType triggerType, String remark) {
        FlowVersionOperationEvent event = FlowVersionOperationEvent.builder()
                .tenantCode(flowVersion.getTenantCode())
                .flowCode(flowVersion.getFlowCode())
                .version(flowVersion.getVersion())
                .action(action)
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
