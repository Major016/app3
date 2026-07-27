package cn.caijiajia.textengine.chat.graph.admin.service.validator;

import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEnableStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowReferenceType;
import cn.caijiajia.textengine.chat.graph.dao.FlowReferenceRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 流程校验器。
 * <p>
 * 提供流程相关的业务规则校验逻辑，包括：
 * <ul>
 *   <li>编码格式校验（仅允许英文字母和数字，驼峰命名，必须以业务域编码为前缀）</li>
 *   <li>唯一性校验（编码、名称）</li>
 *   <li>状态校验（启用、停用、删除前置条件）</li>
 * </ul>
 * 只做校验，不查询数据库，不包含存在性校验（存在性由 Service 层负责）。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Component
public class FlowValidator {

    @Autowired
    private FlowRepository flowRepository;

    @Autowired
    private FlowReferenceRepository flowReferenceRepository;

    // ==================== 格式校验 ====================

    /**
     * 确保流程编码合法且唯一。
     * <p>
     * 校验顺序：
     * <ol>
     *   <li>编码格式校验（仅字母数字、驼峰命名、业务域前缀）</li>
     *   <li>编码唯一性校验（数据库不存在）</li>
     * </ol>
     *
     * @param flowCode  流程编码
     * @param bizDomain 业务域编码（可为空）
     * @throws CsFlowBizException 编码格式不合法或已存在时抛出
     */
    public void ensureCodeValid(String flowCode, String bizDomain) {
        ensureCodeFormat(flowCode, bizDomain);
        ensureCodeUnique(flowCode);
    }

    /**
     * 确保编码格式合法。
     * <p>
     * 规则：
     * <ul>
     *   <li>仅允许英文字母和数字</li>
     *   <li>驼峰命名（首字母小写）</li>
     *   <li>必须以业务域编码为前缀</li>
     * </ul>
     *
     * @param flowCode  流程编码
     * @param bizDomain 业务域编码（可为空，为空时跳过前缀校验）
     * @throws CsFlowBizException 编码格式不合法时抛出
     */
    public void ensureCodeFormat(String flowCode, String bizDomain) {
        if (flowCode == null || flowCode.isEmpty()) {
            throw new CsFlowBizException(CsFlowErrorCode.INVALID_FLOW_CODE_FORMAT.getCode(),
                    "流程编码不能为空");
        }

        // 1. 仅允许英文字母和数字
        if (!flowCode.matches("[a-zA-Z0-9]+")) {
            throw new CsFlowBizException(CsFlowErrorCode.INVALID_FLOW_CODE_FORMAT.getCode(),
                    "流程编码仅允许英文字母和数字");
        }

        // 2. 驼峰命名（首字母必须小写）
        if (!Character.isLowerCase(flowCode.charAt(0))) {
            throw new CsFlowBizException(CsFlowErrorCode.INVALID_FLOW_CODE_FORMAT.getCode(),
                    "流程编码必须采用驼峰命名（首字母小写）");
        }

        // 3. 必须以业务域编码为前缀（业务域不为空时校验）
        if (bizDomain != null && !bizDomain.isEmpty()) {
            if (!flowCode.startsWith(bizDomain)) {
                throw new CsFlowBizException(CsFlowErrorCode.INVALID_FLOW_CODE_FORMAT.getCode(),
                        "流程编码必须以业务域编码为前缀 ");
            }
        }
    }

    // ==================== 唯一性校验 ====================

    /**
     * 确保编码唯一。
     *
     * @param flowCode 流程编码
     * @throws CsFlowBizException 流程编码已存在时抛出
     */
    public void ensureCodeUnique(String flowCode) {
        Flow existing = flowRepository.findByFlowCode(flowCode);
        if (existing != null) {
            throw new CsFlowBizException(CsFlowErrorCode.FLOW_CODE_EXISTS);
        }
    }

    /**
     * 确保名称唯一（排除自身）。
     *
     * @param flowName        流程名称
     * @param excludeFlowCode 排除的流程编码
     * @throws CsFlowBizException 流程名称已存在时抛出
     */
    public void ensureNameUnique(String flowName, String excludeFlowCode) {
        Flow existing = flowRepository.findByFlowNameExcluding(flowName, excludeFlowCode);
        if (existing != null) {
            throw new CsFlowBizException(CsFlowErrorCode.FLOW_NAME_ALREADY_EXISTS);
        }
    }

    // ==================== 状态校验 ====================

    /**
     * 确保状态为初始化。
     * <p>
     * 只有初始化状态的流程才能删除。
     *
     * @param flow 流程实体
     * @throws CsFlowBizException 流程状态不是初始化时抛出
     */
    public void ensureDeleteAllowed(Flow flow) {
        if (!FlowEnableStatus.INITIALIZED.getCode().equals(flow.getEnableStatus())) {
            throw new CsFlowBizException(CsFlowErrorCode.FLOW_NOT_INITIALIZED.getCode(), "流程非初始化状态，无法删除");
        }
    }

    /**
     * 确保允许启用。
     * <p>
     * 只有停用状态的流程才能启用。
     *
     * @param flow 流程实体
     * @throws CsFlowBizException 流程状态不是停用时抛出
     */
    public void ensureEnableAllowed(Flow flow) {
        if (!FlowEnableStatus.DISABLED.getCode().equals(flow.getEnableStatus())) {
            throw new CsFlowBizException(CsFlowErrorCode.FLOW_NOT_DISABLED.getCode(), "流程非停用状态，无法启用");
        }
    }

    /**
     * 确保允许停用。
     * <p>
     * 只有启用状态的流程才能停用。
     * 同时会检查是否被已启用的主流程引用（子流程场景）。
     *
     * @param flow 流程实体
     * @throws CsFlowBizException 流程状态不是启用或被已启用主流程引用时抛出
     */
    public void ensureDisableAllowed(Flow flow) {
        if (!FlowEnableStatus.ENABLED.getCode().equals(flow.getEnableStatus())) {
            throw new CsFlowBizException(CsFlowErrorCode.FLOW_NOT_ENABLED.getCode(), "流程非启用状态，无法停用");
        }
        // 检查是否被已启用的主流程引用
        ensureSubFlowNotReferencedByEnabledMainFlow(flow.getTenantCode(), flow.getFlowCode());
    }

    /**
     * 确保未停用。
     * <p>
     * 流程停用后，无法执行版本操作等。
     *
     * @param flow 流程实体
     * @throws CsFlowBizException 流程已停用时抛出
     */
    public void ensureNotDisabled(Flow flow) {
        if (FlowEnableStatus.DISABLED.getCode().equals(flow.getEnableStatus())) {
            throw new CsFlowBizException(CsFlowErrorCode.FLOW_IS_DISABLED);
        }
    }

    // ==================== 子流程约束校验 ====================

    /**
     * 确保子流程未被已启用的主流程引用。
     * <p>
     * 停用子流程前需校验是否存在已启用的主流程引用该子流程，
     * 若存在则拒绝停用并提示用户。
     *
     * @param tenantCode 租户编码
     * @param flowCode   流程编码（子流程）
     * @throws CsFlowBizException 存在已启用主流程引用时抛出
     */
    public void ensureSubFlowNotReferencedByEnabledMainFlow(String tenantCode, String flowCode) {
        // 查询引用该子流程的所有主流程
        List<FlowReference> references = flowReferenceRepository.findByTenantCodeAndTargetCode(
                tenantCode, FlowReferenceType.SUB_FLOW, flowCode);

        if (references.isEmpty()) {
            return; // 无引用，允许停用
        }

        // 检查是否有已启用的主流程引用该子流程
        List<String> enabledMainFlowCodes = new ArrayList<>();
        for (FlowReference ref : references) {
            Flow mainFlow = flowRepository.findByFlowCode(ref.getSourceCode());
            if (mainFlow != null && FlowEnableStatus.ENABLED.getCode().equals(mainFlow.getEnableStatus())) {
                enabledMainFlowCodes.add(ref.getSourceCode());
            }
        }

        if (!enabledMainFlowCodes.isEmpty()) {
            throw new CsFlowBizException(CsFlowErrorCode.SUB_FLOW_REFERENCED_BY_ENABLED_MAIN.getCode(),
                    "子流程被已启用的主流程引用，无法停用。引用的主流程: " + String.join(", ", enabledMainFlowCodes));
        }
    }
}
