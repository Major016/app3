package cn.caijiajia.collectionmeasure.job.badge;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.domain.enums.BadgeAchieveRecordStatusEnum;
import cn.caijiajia.collectionmeasure.domain.enums.BadgeBaseStatusEnum;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeAchieveRecordDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeBaseInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeRuleConfigDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeBaseInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeBaseInfoExample;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeRuleConfig;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeRuleConfigExample;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 徽章配置结束运行 Job
 * 扫描所有【运行中】的徽章：
 * - 若规则为短期(valid_type=2) 且 today(date-only) > expire_date(date-only)，则置为【运行结束】。
 * - 支持 externalData=yyyyMMdd 作为“今天”运行日期（用于补跑）。
 */
@Slf4j
@JobInfo
public class BadgeReviewExpireJob extends JobExecutor {

    private static final String SYSTEM_AUDITOR = "system";
    private static final String LOCK_KEY = "job:badgeReviewExpire";

    @Resource
    Configs configs;

    @Resource
    private DistributedLock distributedLock;

    @Resource
    private BadgeAchieveRecordDAO badgeAchieveRecordDAO;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    public JobResult execute(String externalData) {

        boolean locked = false;
        try {
            // 防并发重入
            locked = distributedLock.tryLock(LOCK_KEY, 5, 120);
            if (!locked) {
                log.warn("BadgeReviewExpireJob skipped: another instance running.");
                return JobResult.fail("another instance running.");
            }

            Date deadline = new Date(System.currentTimeMillis() - configs.getBadgeExpireJobExpireDays() * 24L * 3600_000L);
            log.info("BadgeReviewExpireJob start. expireDays={}, deadline={}", configs.getBadgeExpireJobExpireDays(), deadline);

            long totalAffected = 0L;
            Long lastId = 0L;

            while (true) {
                // 1) 拉取一页符合条件的 id（待审核 & created_at < deadline）
                List<Long> pageIds = badgeAchieveRecordDAO.selectExpiredPendingIds(deadline, lastId, configs.getBadgeExpireJobBatchSize());
                if (pageIds == null || pageIds.isEmpty()) break;

                // 2) 事务内批量更新（WHERE status=待审核），写审计字段
                Integer updated = transactionTemplate.execute(status -> {
                    return badgeAchieveRecordDAO.batchApproveRejectExpired(
                            pageIds,
                            Byte.valueOf(BadgeAchieveRecordStatusEnum.TERMINATE_THE_ISSUANCE.getCode()),
                            Byte.valueOf(BadgeAchieveRecordStatusEnum.TO_BE_REVIEWED.getCode()),
                            SYSTEM_AUDITOR
                    );
                });

                totalAffected += (updated == null ? 0 : updated);

                // 3) 推进游标（按 id 升序）
                lastId = pageIds.get(pageIds.size() - 1);
                if (pageIds.size() < configs.getBadgeExpireJobBatchSize()) break;
            }
            log.info("BadgeReviewExpireJob done. affected={}", totalAffected);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            log.error("BadgeReviewExpireJob interrupted", ie);
        } catch (Exception e) {
            log.error("BadgeReviewExpireJob failed", e);
            // 视任务框架是否需要抛出以便告警/重试
        } finally {
            if (locked) {
                distributedLock.unlock(LOCK_KEY);
            }
        }
        return JobResult.success();
    }
}
