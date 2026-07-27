package cn.caijiajia.collectionmeasure.job.badge;

import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.domain.enums.BadgeBaseStatusEnum;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeBaseInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeRuleConfigDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeBaseInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeBaseInfoExample;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeRuleConfig;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeRuleConfigExample;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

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
public class BadgeConfigEndJob extends JobExecutor {

    @Resource
    private BadgeBaseInfoDAO badgeBaseInfoDAO;

    @Resource
    private BadgeRuleConfigDAO badgeRuleConfigDAO;

    @Override
    public JobResult execute(String externalData) {
        // 以 externalData(yyyyMMdd) 或 系统当前日 作为“今天”的日期（取当天 00:00:00）
        Date anchor = StringUtils.isNotBlank(externalData)
                ? DateUtils.parseDateTime(externalData, DateUtils.YMD)
                : new Date();
        Date todayDateOnly = DateUtils.getTimeAtStartOfDay(anchor);

        log.info("[BadgeConfigEndJob] start, anchorDateOnly={}, externalData={}",
                DateUtils.convert2Str(todayDateOnly, DateUtils.YMD2), externalData);

        // 1) 查询所有【运行中】徽章
        BadgeBaseInfoExample ex = new BadgeBaseInfoExample();
        ex.createCriteria().andStatusEqualTo(Byte.valueOf(BadgeBaseStatusEnum.RUNNING.getCode()));
        List<BadgeBaseInfo> running = badgeBaseInfoDAO.selectByExample(ex);
        if (running == null || running.isEmpty()) {
            log.info("[BadgeConfigEndJob] 沒有【运行中】徽章");
            return JobResult.success();
        }

        int checked = 0, ended = 0, skipped = 0, errors = 0;

        for (BadgeBaseInfo badge : running) {
            checked++;
            final String badgeKey = badge.getBadgeKey();
            final String tenantCode = badge.getTenantCode();
            try {
                // 2) 读取规则
                BadgeRuleConfigExample rex = new BadgeRuleConfigExample();
                rex.createCriteria().andBadgeKeyEqualTo(badgeKey)
                        .andTenantCodeEqualTo(tenantCode);
                List<BadgeRuleConfig> rules = badgeRuleConfigDAO.selectByExample(rex);
                if (rules == null || rules.isEmpty()) {
                    skipped++;
                    log.warn("[BadgeConfigEndJob] 找不到徽章规则 badgeKey={}, tenantCode={}", badgeKey, tenantCode);
                    continue;
                }
                BadgeRuleConfig rule = rules.get(0);
                Integer vt = rule.getValidType() == null ? null : rule.getValidType().intValue();

                // 长期(1) 不受限；仅短期(2) 才看过期
                if (vt == null || vt == 1) {
                    skipped++;
                    continue;
                }

                Date expire = rule.getExpireTime();
                if (expire == null) {
                    // 短期但无失效时间，保守跳过
                    skipped++;
                    log.warn("[BadgeConfigEndJob] 徽章有效类型为短期但无失效时间 badgeKey={}", badgeKey);
                    continue;
                }

                // —— 核心判断：today(date-only) > expire(date-only) 才过期
                Date expireDateOnly = DateUtils.getTimeAtStartOfDay(expire);
                if (todayDateOnly.after(expireDateOnly)) {
                    BadgeBaseInfo upd = new BadgeBaseInfo();
                    upd.setId(badge.getId());
                    upd.setStatus(Byte.valueOf(BadgeBaseStatusEnum.END.getCode()));
                    upd.setUpdatedBy("system");
                    upd.setUpdatedAt(new Date());

                    int r = badgeBaseInfoDAO.updateByPrimaryKeySelective(upd);
                    if (r == 1) {
                        ended++;
                        log.info("[BadgeConfigEndJob] 徽章态变更为”运行结束“ badgeKey={}, expireDate={}, today={}",
                                badgeKey,
                                DateUtils.convert2Str(expireDateOnly, DateUtils.YMD2),
                                DateUtils.convert2Str(todayDateOnly, DateUtils.YMD2));
                    } else {
                        errors++;
                        log.warn("[BadgeConfigEndJob] 徽章态变更为”运行结束“失败 (update affected {} rows). badgeKey={}", r, badgeKey);
                    }
                } else {
                    // 未到期
                    skipped++;
                }
            } catch (Exception e) {
                errors++;
                log.error("[BadgeConfigEndJob] Job运行失败 badgeKey={}", badgeKey, e);
            }
        }

        log.info("[BadgeConfigEndJob] Job运行成功 checked={}, ended={}, skipped={}, errors={}",
                checked, ended, skipped, errors);
        return JobResult.success();
    }
}
