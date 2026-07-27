package cn.caijiajia.textengine.chat.graph.admin.service.validator;

import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import cn.caijiajia.textengine.chat.graph.dao.FlowVersionRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 版本校验器。
 * <p>
 * 提供流程版本相关的业务规则校验逻辑。
 * 封装领域业务规则，通过 Repository 查询数据进行校验。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Component
public class VersionValidator {

    @Autowired
    private FlowVersionRepository flowVersionRepository;

    // ==================== 业务规则校验方法 ====================

    /**
     * 确保可以创建新版本。
     * <p>
     * 业务规则：
     * <ul>
     *   <li>流程必须有已发布版本</li>
     *   <li>流程无进行中版本（草稿、空跑中、空跑结束、灰度中）</li>
     * </ul>
     *
     * @param flowCode 流程编码
     * @throws CsFlowBizException 不满足创建条件时抛出
     */
    public void ensureCreateAllowed(String flowCode) {
        boolean exists = flowVersionRepository.existsByFlowCodeAndStatus(
                flowCode, FlowVersionStatus.PUBLISHED.getCode());
        if (!exists) {
            throw new CsFlowBizException(CsFlowErrorCode.NO_PUBLISHED_VERSION.getCode(),
                    "没有已发布版本，无法创建新版本");
        }
        List<String> activeStatuses = Arrays.asList(
                FlowVersionStatus.DRAFT.getCode(),
                FlowVersionStatus.DRY_RUN.getCode(),
                FlowVersionStatus.DRY_RUN_DONE.getCode(),
                FlowVersionStatus.GRAY.getCode());
        long count = flowVersionRepository.countByFlowCodeAndStatuses(flowCode, activeStatuses);
        if (count > 0) {
            throw new CsFlowBizException(CsFlowErrorCode.HAS_IN_PROGRESS_VERSION.getCode(),
                    "存在进行中的版本，无法创建新版本");
        }
    }

    /**
     * 确保可以删除版本。
     * <p>
     * 业务规则：
     * <ul>
     *   <li>版本状态必须为草稿</li>
     *   <li>版本不能是流程的唯一版本</li>
     * </ul>
     *
     * @param version  版本
     * @throws CsFlowBizException 不满足删除条件时抛出
     */
    public void ensureDeleteAllowed(FlowVersion version) {

        ensureStatus(version, Set.of(FlowVersionStatus.DRAFT), "执行此操作");
        long count = flowVersionRepository.countByFlowCode(version.getFlowCode());
        if (count <= 1) {
            throw new CsFlowBizException(CsFlowErrorCode.VERSION_DELETE_ONLY_VERSION);
        }
    }

    /**
     * 确保可以开始灰度。
     * <p>
     * 业务规则：
     * <ul>
     *   <li>版本状态必须为空跑结束</li>
     *   <li>流程必须有其他已发布版本（首版本无需灰度，可直接发布）</li>
     * </ul>
     *
     * @param version 版本实体
     * @throws CsFlowBizException 不满足灰度条件时抛出
     */
    public void ensureStartGrayAllowed(FlowVersion version) {
        ensureConfigNotEmpty(version);
        ensureStatus(version, Set.of(FlowVersionStatus.DRY_RUN_DONE), "开始灰度");
        int count = flowVersionRepository.countOtherPublishedVersions(version.getFlowCode(), version.getVersion());
        if (count == 0) {
            throw new CsFlowBizException(CsFlowErrorCode.NO_PUBLISHED_VERSION.getCode(),
                    "没有已发布版本，无法开始灰度");
        }
    }

    public void ensureUpdateAllowed(FlowVersion version) {
        ensureStatus(version, Set.of(FlowVersionStatus.DRAFT), "更新");
    }

    public void ensureStartDryRunAllowed(FlowVersion version) {
        ensureConfigNotEmpty(version);
        ensureStatus(version,
                Set.of(FlowVersionStatus.DRAFT, FlowVersionStatus.DRY_RUN_DONE),
                "开始空跑");
    }

    /**
     * 确保版本状态为空跑中。
     *
     * @param version 版本实体
     * @throws CsFlowBizException 版本状态不是空跑中时抛出
     */
    public void ensureEndDryRunAllowed(FlowVersion version) {
        ensureStatus(version, Set.of(FlowVersionStatus.DRY_RUN), "结束空跑");
    }

    /**
     * 确保版本状态为灰度中。
     *
     * @param version 版本实体
     * @throws CsFlowBizException 版本状态不是灰度中时抛出
     */
    public void ensureAdjustGrayAllowed(FlowVersion version) {
        ensureStatus(version, Set.of(FlowVersionStatus.GRAY), "调整灰度采样");
    }

    /**
     * 确保可以发布。
     * <p>
     * 业务规则：
     * <ul>
     *   <li>首版本（无其他已发布版本）：可从空跑结束直接发布</li>
     *   <li>普通版本（有其他已发布版本）：只能从灰度中发布</li>
     * </ul>
     *
     * @param version 版本实体
     * @throws CsFlowBizException 版本状态不符合发布条件时抛出
     */
    public void ensurePublishAllowed(FlowVersion version) {

        if (version.getVersion() == 1) {
            // 首版本：可从空跑结束直接发布
            ensureStatus(version, Set.of(FlowVersionStatus.DRY_RUN_DONE), "发布");
        } else {
            // 普通版本：只能从灰度中发布
            ensureStatus(version, Set.of(FlowVersionStatus.GRAY), "发布");
        }
    }

    // ==================== 状态校验方法 ====================

    /**
     * 确保版本状态允许执行指定操作。
     *
     * @param version         版本实体
     * @param allowedStatuses 允许的状态集合
     * @param operationDesc   操作描述（用于错误提示）
     * @throws CsFlowBizException 状态不允许时抛出
     */
    private void ensureStatus(FlowVersion version, Set<FlowVersionStatus> allowedStatuses, String operationDesc) {
        FlowVersionStatus flowVersionStatus = FlowVersionStatus.fromCode(version.getStatus());
        
        if (!allowedStatuses.contains(flowVersionStatus)) {
            throw new CsFlowBizException(CsFlowErrorCode.VERSION_STATUS_NOT_ALLOWED.getCode(),
                    String.format("只有%s的版本可以%s，当前状态: %s",
                            describeStatuses(allowedStatuses), operationDesc, flowVersionStatus.getDesc()));
        }
    }

    private String describeStatuses(Set<FlowVersionStatus> allowedStatuses) {
        return allowedStatuses.stream().map(FlowVersionStatus::getDesc)
                .collect(Collectors.joining("/"));
    }

    /**
     * 确保版本配置内容不为空。
     *
     * @param version 版本实体
     * @throws CsFlowBizException 配置内容为空时抛出
     */
    private void ensureConfigNotEmpty(FlowVersion version) {
        if (version.getDefinitionContent() == null || version.getDefinitionContent().trim().isEmpty()) {
            throw new CsFlowBizException(CsFlowErrorCode.VERSION_CONFIG_EMPTY.getCode(),
                    "版本配置内容为空，请先配置流程");
        }
    }
    

    public void ensureRollBackAllowed(FlowVersion version) {
        ensureStatus(version, Set.of(FlowVersionStatus.GRAY, FlowVersionStatus.DRY_RUN_DONE), "回滚");
    }
}
