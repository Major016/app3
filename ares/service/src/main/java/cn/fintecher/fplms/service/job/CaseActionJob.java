package cn.fintecher.fplms.service.job;


import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.CaseAction;
import cn.fintecher.fplms.service.repository.CaseActionRepository;
import cn.fintecher.fplms.service.repository.CaseFollowupRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;

/**
 * @author admin
 */
@Slf4j
@JobInfo
@Component
public class CaseActionJob extends JobExecutor {

    private static Logger logger = LoggerFactory.getLogger(CaseActionJob.class);


    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;
    @Autowired
    private CaseActionRepository caseActionRepository;

    @Override
    public JobResult execute(String externalData) {
        logger.info("开始执行行动码统计,{}", ZwDateUtil.getDateTime());
        long startTime = System.currentTimeMillis();
        List<String> caseInfos = caseFollowupRecordRepository.findCaseNumber(DateUtil.beginOfDay(new Date()).toString(), DateUtil.endOfDay(new Date()).toString());
        long endTime = System.currentTimeMillis();
        logger.info("查询当天所有催记过的客户号耗时,{}ms", (endTime - startTime));
        for (String caseNumber : caseInfos) {
            List<Object[]> objects = caseFollowupRecordRepository.queryTopOne(caseNumber);
            if(!objects.isEmpty()){
                CaseAction caseAction = new CaseAction();
                caseAction.setCaseNumber((String)objects.get(0)[0]);
                caseAction.setRemark((String)objects.get(0)[1]);
                caseAction.setOperatorId(((BigInteger)objects.get(0)[2]).longValue());
                caseAction.setOperatorRealName((String)objects.get(0)[3]);
                caseAction.setActionCode((String)objects.get(0)[4]);
                caseAction.setCreatedAt((Date)objects.get(0)[6]);
                caseAction.setActionCodeParaphrase((String)objects.get(0)[7]);
                caseAction.setUpdatedAt(new Date());
                int exists = caseActionRepository.isExists(caseNumber);
                if(exists<1){
                    caseActionRepository.save(caseAction);
                }
            }
        }
        logger.info("结束执行行动码统计,{}", ZwDateUtil.getDateTime());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


}
