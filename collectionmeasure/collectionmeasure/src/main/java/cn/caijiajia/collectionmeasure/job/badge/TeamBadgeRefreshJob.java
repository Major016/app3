package cn.caijiajia.collectionmeasure.job.badge;

import cn.caijiajia.collectionmeasure.application.feignClient.AresPlusFeignClient;
import cn.caijiajia.collectionmeasure.application.service.badge.BadgeTransactionalService;
import cn.caijiajia.collectionmeasure.domain.enums.RedisLockKey;
import cn.caijiajia.collectionmeasure.dto.req.OrgUserQueryReq;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeAchieveRecordDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeWearRecordDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeWearRecord;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.UserTenantPair;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.*;

/**
 * TeamBadgeRefreshJob
 * 定时检查团队徽章佩戴有效性，自动取消不符合条件的佩戴
 * 1) 分页获取所有团队徽章佩戴人（去重）
 * 2) 调 aresplus：拿该用户组织范围下的员工用户名集合
 * 3) 该佩戴人的所有“团队佩戴”记录
 * 4) 遍历每条记录，检查其对应的徽章是否有员工已领取
 * 5) 若无，则自动取消该团队佩戴并记录日志
 *
 * @author wukaiho
 */
@Slf4j
@JobInfo
public class TeamBadgeRefreshJob extends JobExecutor {

    private static final int PAGE_SIZE = 500;

    @Resource
    private BadgeWearRecordDAO badgeWearRecordDAO;

    @Resource
    private BadgeAchieveRecordDAO badgeAchieveRecordDAO;

    @Resource
    private BadgeTransactionalService badgeTransactionalService;

    @Resource
    private DistributedLock distributedLock;

    @Resource
    private AresPlusFeignClient aresPlusFeignClient;

    @Override
    public JobResult execute(String externalData) {
        int offset = 0;
        long wearerCount = 0, checked = 0, canceled = 0, filled = 0, errors = 0;

        // RECEIVED 状态
        final Byte RECEIVED = Byte.valueOf(
                cn.caijiajia.collectionmeasure.domain.enums.BadgeAchieveRecordStatusEnum.RECEIVED.getCode()
        );

        while (true) {
            // 1) 获取团队徽章佩戴人（去重，分页）
            List<UserTenantPair> wearers = badgeWearRecordDAO.pageDistinctTeamWearers(offset, PAGE_SIZE);
            if (wearers == null || wearers.isEmpty()) break;
            offset += wearers.size();
            wearerCount += wearers.size();

            for (UserTenantPair w : wearers) {
                try {
                    // 3) 该佩戴人的所有“团队佩戴”记录
                    List<BadgeWearRecord> teamWears =
                            badgeWearRecordDAO.listTeamWearByUser(w.getUserName(), w.getTenantCode());
                    if (teamWears == null || teamWears.isEmpty()) {
                        continue;
                    }

                    // 2') 先问 aresplus：当前是否仍为机构负责人
                    Map<String, String> leaderReq = new HashMap<>();
                    leaderReq.put("userName", w.getUserName());

                    boolean stillLeader = Optional.ofNullable(
                            aresPlusFeignClient.isLeaderByUser(leaderReq).getBody()
                    ).orElse(false);

                    log.info(
                            "[TeamBadgeRefreshJob] wearer check: user={}, tenant={}, teamWearCount={}, stillLeader={}",
                            w.getUserName(),
                            w.getTenantCode(),
                            teamWears.size(),
                            stillLeader
                    );

                    // 如果已经不是负责人 => 直接移除所有团队佩戴，无需看下属领取情况
                    if (!stillLeader) {
                        log.info(
                                "[TeamBadgeRefreshJob] wearer is NOT leader, will remove ALL team badges: user={}, tenant={}",
                                w.getUserName(),
                                w.getTenantCode()
                        );
                        for (BadgeWearRecord rec : teamWears) {
                            checked++;
                            String lockKey = RedisLockKey.USER_BADGE_WEAR_UPDATE.getCode()
                                    + rec.getId()
                                    + ":"
                                    + rec.getUserName()
                                    + ":"
                                    + rec.getWearType()
                                    + ":"
                                    + rec.getBadgeKey();

                            try {
                                distributedLock.lock(lockKey);
                                try {
                                    badgeTransactionalService.removeWearBadge(rec);
                                    canceled++;
                                    log.info("auto-remove team badge (no longer leader): wearer={}, tenant={}, badgeKey={}, recId={}",
                                            w.getUserName(), w.getTenantCode(), rec.getBadgeKey(), rec.getId());
                                } finally {
                                    distributedLock.unlock(lockKey);
                                }
                            } catch (Exception e) {
                                errors++;
                                log.warn("process team wear (no longer leader) failed, wearer={}, tenant={}, badgeKey={}, recId={}",
                                        w.getUserName(), w.getTenantCode(), rec.getBadgeKey(), rec.getId(), e);
                            }
                        }
                        // 这个 wearer 的团队佩戴已经处理完，进入下一个 wearer
                        continue;
                    }

                    // 仍然是负责人 => 走原来的「有无下属领取」逻辑

                    // 2) 调 aresplus：拿该用户组织范围下的员工用户名集合
                    OrgUserQueryReq req = new OrgUserQueryReq();
                    req.setUserName(w.getUserName());
                    req.setTenantCode(w.getTenantCode());
                    // 三个布尔默认 true

                    List<String> underlings = Optional.ofNullable(
                            aresPlusFeignClient.usersUnderTree(req).getBody()
                    ).orElse(Collections.emptyList());

                    log.info("aresPlusFeignClient usersUnderTree resp = {}", JSON.toJSONString(underlings));

                    for (BadgeWearRecord rec : teamWears) {
                        checked++;
                        try {
                            String lockKey = RedisLockKey.USER_BADGE_WEAR_UPDATE.getCode()
                                    + rec.getId()
                                    + ":"
                                    + rec.getUserName()
                                    + ":"
                                    + rec.getWearType()
                                    + ":"
                                    + rec.getBadgeKey();

                            // 4) 直接查“最早的”RECEIVED 领取记录的 achieve_no
                            String earliestAchieveNo = (underlings.isEmpty())
                                    ? null
                                    : badgeAchieveRecordDAO.selectEarliestAchieveNoByBadgeAndUsers(
                                    rec.getBadgeKey(),
                                    rec.getTenantCode(),
                                    underlings,
                                    RECEIVED
                            );

                            if (earliestAchieveNo == null || earliestAchieveNo.isEmpty()) {
                                // 无下属领取 => 自动移除团队佩戴（状态 4）
                                distributedLock.lock(lockKey);
                                try {
                                    badgeTransactionalService.removeWearBadge(rec);
                                    canceled++;
                                    log.info("auto-cancel team badge: wearer={}, tenant={}, badgeKey={}, recId={}",
                                            w.getUserName(), w.getTenantCode(), rec.getBadgeKey(), rec.getId());
                                } finally {
                                    distributedLock.unlock(lockKey);
                                }
                            } else {
                                // 有下属领取 => 回填最早领取记录的 achieve_no（为空或不一致时）
                                if (rec.getAchieveNo() == null || rec.getAchieveNo().isEmpty()
                                        || !earliestAchieveNo.equals(rec.getAchieveNo())) {
                                    distributedLock.lock(lockKey);
                                    try {
                                        int n = badgeWearRecordDAO.fillAchieveNoIfBlank(
                                                rec.getId(), earliestAchieveNo, "TeamBadgeRefreshJob"
                                        );
                                        if (n > 0) {
                                            filled++;
                                            log.info("filled team wear achieve_no: recId={}, badgeKey={}, achieveNo={}",
                                                    rec.getId(), rec.getBadgeKey(), earliestAchieveNo);
                                        }
                                    } finally {
                                        distributedLock.unlock(lockKey);
                                    }
                                }
                            }
                        } catch (Exception e) {
                            errors++;
                            log.warn("process team wear failed, wearer={}, tenant={}, badgeKey={}, recId={}",
                                    w.getUserName(), w.getTenantCode(), rec.getBadgeKey(), rec.getId(), e);
                        }
                    }
                } catch (Exception e) {
                    errors++;
                    log.warn("wearer process failed, wearer={}, tenant={}", w.getUserName(), w.getTenantCode(), e);
                }
            }

        }

        String msg = String.format("wearers=%d, checked=%d, filled=%d, canceled=%d, errors=%d",
                wearerCount, checked, filled, canceled, errors);
        log.info("teamBadgeRefreshJob finished: {}", msg);
        return JobResult.success();
    }
}
