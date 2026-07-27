package cn.fintecher.fplms.service.job.caseinit;

import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 每天清理任务
 */
@Service
public class EverDayResourceClear {
    protected final Logger logger = LoggerFactory.getLogger(EverDayResourceClear.class);

    @Autowired
    private CaseInfoRepository  caseInfoRepository;

    @Autowired
    private PlcCaseDaycallRepository plcCaseDaycallRepository;

    @Autowired
    private PlcCollectionAchievementInfoRepository plcCollectionAchievementInfoRepository;

    public void initTodayMoney(){
        try {
            caseInfoRepository.updateTodayMoney();
        }catch (Exception e){
            logger.error("重置当天客户还款金额异常");
        }
        try {
            plcCaseDaycallRepository.deleteAll();
        }catch (Exception e){
            logger.error("重置每日每个电话外呼次数为0异常");
        }
        try {
            caseInfoRepository.updateFollowupStatus();
        }catch (Exception e){
            logger.error("更新最近联系状态为NO");
        }
        try {
            plcCollectionAchievementInfoRepository.deleteAllByTime(DateUtils.currentDayClear());
        }catch (Exception e){
            logger.error("催收达成表清空异常");
        }
    }
}
