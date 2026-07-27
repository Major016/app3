package cn.caijiajia.collectionmeasure.application.job.badge;

import cn.caijiajia.collectionmeasure.application.job.AbstractJobHandler;
import cn.caijiajia.collectionmeasure.application.job.context.JobContext;
import cn.caijiajia.collectionmeasure.application.service.badge.BadgeAchieveTaskService;
import cn.caijiajia.collectionmeasure.application.utils.BatchNoUtil;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.infrastructure.dao.*;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * BadgeRunService
 */
@Slf4j
@Service
public class BadgeRunService extends AbstractJobHandler<JobContext> {

    @Resource
    private BadgeAchieveTaskService badgeAchieveTaskService;

    @Resource
    private BadgeAchieveTaskDAO badgeAchieveTaskDAO;

    /**
     * 徽章试跑任务执行
     * @param context context
     */
    @Override
    protected void prepareContext(JobContext context) {
        context.setJobType(JobType.BADGE_TASK_TRY_RUNNING_JOB);
        context.setRedisLockKey(RedisLockKey.BADGE_TASK_TRY_RUNNING_JOB);
        String batchNo = context.getBatchNo();
        if (StringUtils.isBlank(batchNo)) {
            batchNo = BatchNoUtil.getTodayMinBatchNo();
            context.setBatchNo(batchNo);
        }
        // 设置非手动执行Job
        context.setIsExecuteByManual(Boolean.TRUE);
    }

    /**
     * 徽章试跑任务执行条件
     * @param context context
     * @return boolean
     */
    @Override
    protected boolean isExecute(JobContext context) {
        return true;
    }

    /**
     * 徽章试跑任务执行逻辑
     * @param context context
     */
    @Override
    protected void dealData(JobContext context) {
        Date now = new Date();
        log.info("tryRunning start. date:" + DateUtils.convert2Str(now));

        //需要分片 先获取徽章试跑任务中所有的徽章key
        List<String> badgeKeys = badgeAchieveTaskDAO.selectByTryRunTaskType((byte) 1, (byte) 1);
        if (CollectionUtils.isEmpty(badgeKeys)) {
            log.info("tryRunning no badge key.");
            return;
        }
        log.info("tryRunning badge keys. badgeKeys:" + badgeKeys);
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();

        List<String> assignedBadgeKeys = new ArrayList<>();
        for (int i = 0; i < badgeKeys.size(); i++) {
            if (Math.abs(i % shardingTotal) == shardingItem) {
                assignedBadgeKeys.add(badgeKeys.get(i));
            }
        }
        //获取徽章的试跑任务，条件：类型必须为试跑。状态必须为初始化，根据创建时间+id正序
        BadgeAchieveTaskExample badgeAchieveTaskExample = new BadgeAchieveTaskExample();
        badgeAchieveTaskExample.createCriteria().andBadgeKeyIn(assignedBadgeKeys).andTaskStatusEqualTo((byte) 1).andTaskTypeEqualTo((byte) 1);
        badgeAchieveTaskExample.setOrderByClause("created_at ASC, id ASC");
        List<BadgeAchieveTask> badgeAchieveTasks = badgeAchieveTaskDAO.selectByExample(badgeAchieveTaskExample);
        //如果数据为空，就直接结束
        if (CollectionUtils.isEmpty(badgeAchieveTasks)) {
            log.info("tryRunning no badge achieve task.");
            return;
        }
        //有数据就开始
        context.setCurrentShardingDataNum(badgeAchieveTasks.size());
        badgeAchieveTasks.forEach(badgeAchieveTask -> {
            log.info("tryRunning badge achieve task. badgeAchieveTask:" + JSONObject.toJSONString(badgeAchieveTask));
            badgeAchieveTaskService.processingTryBadgeAchieveTask(badgeAchieveTask);
        });
    }

    /**
     * 徽章试跑任务执行完成逻辑
     * @param context 上下文对象
     */
    @Override
    protected void postExecute(JobContext context) {
        //特殊情况，不做完成逻辑
    }


}
