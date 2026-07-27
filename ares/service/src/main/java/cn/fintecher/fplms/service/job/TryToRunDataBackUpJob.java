package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.service.service.HandleStockCaseInfoService;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

/**  试跑数据备份
 *    1.月度分案
 *    2.经办名下逾期案件金额
 * @Author: chenyuhu
 * @Date: 2021/7/14 10:53
 * @Description:
 */
@Slf4j
@JobInfo
@Component
public class TryToRunDataBackUpJob extends JobExecutor {

    private final  Logger logger = LoggerFactory.getLogger(TryToRunDataBackUpJob.class);

    @Autowired
    private HandleStockCaseInfoService handleStockCaseInfoService;

    @Override
    public JobResult execute(String externalData) {
        logger.info("开始执行试跑数据JOB,开始时间:{}", LocalDateUtils.getDateStr());
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        //先清除月度分案记录和经办名下存量案件备份信息
        truncateData();
        // 经办名下存量案件数据备份
        handleStockCaseInfoService.insertHandleStockInfo();
        // 月度分案记录数据备份
//        monthAllotRecBackUpService.insertMonthAllotBackUp();
        stopWatch.stop();
        logger.info("已完成试跑数据JOB,耗时：{}",stopWatch.getTotalTimeSeconds());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void truncateData(){
        handleStockCaseInfoService.truncateHandleStockInfo();
//        monthAllotRecBackUpService.truncateMonthAllotRecBackUp();
    }

}
