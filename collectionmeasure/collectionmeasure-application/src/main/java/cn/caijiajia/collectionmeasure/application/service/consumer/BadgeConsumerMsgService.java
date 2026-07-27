package cn.caijiajia.collectionmeasure.application.service.consumer;

import cn.caijiajia.collectionmeasure.application.service.badge.BadgeAchieveTaskService;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.message.PerformanceTaskCompleteMsg;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeBaseInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeAchieveTask;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 消费消息
 */
@Service
@Slf4j
public class BadgeConsumerMsgService {

    @Resource
    private BadgeBaseInfoDAO badgeBaseInfoDAO;

    @Resource
    private BadgeAchieveTaskService badgeAchieveTaskService;

    /**
     * 消息处理
     * @param msg PerformanceTaskCompleteMsg 绩效任务完成消息体
     */
    public void processBadgeMeasureMsg(PerformanceTaskCompleteMsg msg){
        if(Objects.isNull(msg)){
            log.warn("徽章方案结果消息数据返回为空");
            return;
        }
        //方案编码
        String planCode = msg.getPlanCode();
        String tenantCode = msg.getTenantCode();
        Date completeTime = msg.getCompleteTime();
        //如果为空 直接跳过
        if(StringUtils.isBlank(planCode) || StringUtils.isBlank(tenantCode) || completeTime == null){
            log.warn("徽章方案结果消息，planCode或tenantCode，completeTime为空，msg：{}", msg);
            return;
        }

        // 如果有完成时间，就以完成时间为准，否则默认以当前时间为准
        Date now =  DateUtils.currentDay();
        //先根据planCode获取徽章信息，长期有效或者短期有效且在有效范围内的，还需要在运行中
        List<String> keys = badgeBaseInfoDAO.getBadgeShowDataByEffectiveTimeAndPlanAndTenant(now, tenantCode, planCode);
        if(CollectionUtils.isEmpty(keys)){
            log.warn("方案编码:{}, 业务线:{},当天没有符合的徽章", planCode, tenantCode);
            return;
        }
        //循环
        for (String key : keys) {
            //把now改成时分秒 毫秒都剔除
            now = DateUtils.getTimeAtStartOfDay(now);
            //如果有实跑记录，就直接跳过
            boolean res = badgeAchieveTaskService.checkRealRun(key, tenantCode, now);
            if (res) {
                log.warn("方案编码:{}, 业务线:{}, key:{}, 徽章方案当天已经有了实跑记录", planCode, tenantCode, key);
                return;
            }
            //然后调用实跑接口
            BadgeAchieveTask badgeAchieveTask = badgeAchieveTaskService.insertRealRunBadgeAchieveTask(key, tenantCode, Constants.SYSTEM, completeTime);
            //如果为空就跳过
            if(Objects.isNull(badgeAchieveTask)){
                log.warn("方案编码:{}, 业务线:{},测算时间, 实跑任务插入失败", planCode, tenantCode);
                return;
            }
            badgeAchieveTaskService.processingRealBadgeAchieveTask(badgeAchieveTask, planCode);
        }
    }

}
