package cn.caijiajia.textengine.chat.graph.admin.job;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEnableStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.SamplingConfigType;
import cn.caijiajia.textengine.chat.graph.common.constant.TriggerType;
import cn.caijiajia.textengine.chat.graph.dao.FlowRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowVersionRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowSamplingConfig;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import cn.caijiajia.textengine.chat.graph.log.service.FlowVersionLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 空跑到期自动结束定时任务。
 * <p>
 * 定期扫描空跑中且已过期的版本，自动将其状态更新为空跑结束。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
@Slf4j
@Component
public class DryRunExpireJob {

    /** 每次处理的最大数量 */
    private static final int BATCH_SIZE = 100;

    /** 系统操作人 */
    private static final String SYSTEM_OPERATOR = "system";

    @Autowired
    private FlowVersionRepository flowVersionRepository;

    @Autowired
    private FlowRepository flowRepository;

    @Autowired
    private FlowVersionLogService flowVersionLogService;

    /**
     * 执行空跑到期检查。
     * <p>
     * 每5分钟执行一次，扫描空跑中且已过期的版本。
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void checkExpiredDryRuns() {
        log.debug("开始执行空跑到期检查任务");

        try {
            Date now = new Date();
            List<FlowVersion> expiredVersions = flowVersionRepository.findExpiredDryRunVersions(now);

            if (expiredVersions.isEmpty()) {
                log.debug("没有过期的空跑版本");
                return;
            }

            int processed = 0;
            int success = 0;
            int failed = 0;

            for (FlowVersion version : expiredVersions) {
                if (processed >= BATCH_SIZE) {
                    log.info("已达到批量处理上限 {}，本次任务结束", BATCH_SIZE);
                    break;
                }

                try {
                    processExpiredVersion(version, now);
                    success++;
                } catch (Exception e) {
                    log.error("处理过期空跑版本失败, flowCode={}, version={}",
                            version.getFlowCode(), version.getVersion(), e);
                    failed++;
                }
                processed++;
            }

            log.info("空跑到期检查任务完成, 共处理 {}, 成功 {}, 失败 {}",
                    processed, success, failed);

        } catch (Exception e) {
            log.error("空跑到期检查任务执行异常", e);
        }
    }

    /**
     * 处理单个过期版本。
     *
     * @param version 过期版本
     * @param now     当前时间
     */
    private void processExpiredVersion(FlowVersion version, Date now) {
        // 查询流程
        Flow flow = flowRepository.findByFlowCode(version.getFlowCode());
        if (flow == null) {
            log.warn("流程不存在, flowCode={}", version.getFlowCode());
            return;
        }

        // 检查流程是否已停用
        if (FlowEnableStatus.DISABLED.getCode().equals(flow.getEnableStatus())) {
            log.info("流程已停用，跳过自动结束, flowCode={}", version.getFlowCode());
            return;
        }

        // 更新版本状态
        String fromStatus = version.getStatus();
        version.setStatus(FlowVersionStatus.DRY_RUN_DONE.getCode());
        version.setUpdatedAt(now);
        version.setUpdatedBy(SYSTEM_OPERATOR);
        flowVersionRepository.updateVersion(version);

        // 结束空跑采样配置
        FlowSamplingConfig samplingConfig = flowVersionRepository.findSamplingConfig(
                version.getFlowCode(), version.getVersion(), SamplingConfigType.DRY_RUN.getCode());
        if (samplingConfig != null) {
            samplingConfig.setEndAt(now);
            samplingConfig.setUpdatedBy(SYSTEM_OPERATOR);
            flowVersionRepository.updateSamplingConfig(samplingConfig);
        }

        // 记录操作日志
        flowVersionLogService.submit(cn.caijiajia.textengine.chat.graph.log.event.FlowVersionOperationEvent.builder()
                .tenantCode(flow.getTenantCode())
                .flowCode(version.getFlowCode())
                .version(version.getVersion())
                .action(cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionAction.END_DRY_RUN)
                .fromStatus(fromStatus)
                .toStatus(FlowVersionStatus.DRY_RUN_DONE.getCode())
                .operator(SYSTEM_OPERATOR)
                .triggerType(TriggerType.AUTO)
                .remark("空跑到期自动结束")
                .timestamp(LocalDateTime.now())
                .build());

        log.info("空跑到期自动结束成功, flowCode={}, version={}",
                version.getFlowCode(), version.getVersion());
    }
}
