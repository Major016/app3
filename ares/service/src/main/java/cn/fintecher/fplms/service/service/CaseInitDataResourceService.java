package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.Personal;
import cn.fintecher.fplms.entity.domain.PlcPushRecord;
import cn.fintecher.fplms.service.repository.PushRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.util.Date;
import java.util.Map;
import java.util.Optional;


/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/12/29 22:42
 */
@Service("caseInitDataResourceService")
public class CaseInitDataResourceService {

    private static final Logger logger = LoggerFactory.getLogger(CaseInitDataResourceService.class);

    @Autowired
    private PersonalSyncService personalSyncService;
    @Autowired
    private PersonalContactSyncService contactSyncService;
    @Autowired
    private LoanSyncService loanSyncService;
    @Autowired
    private CaseSyncService caseSyncService;

    @Autowired
    private DecisionEngineService decisionEngineService;
    @Autowired
    private PushRecordRepository pushRecordRepository;


    public void doOverdueCaseUpdate() {
        logger.info("开始获取中间表数据");
        Date currentDate = ZwDateUtil.getNowDate();
        pushRecordRepository
                .findFirstByCreatedTimeAfterOrderByCreatedTimeDesc(currentDate);
            logger.info("获取中间表数据成功,催收数据整合开始");
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            //整合借据层信息
            loanSyncService.initLoanInfo();
            //整合客户电话地址信息
            Map<String, String> personalPhone = contactSyncService.initPersonalContact();
            //整合客户层信息
            Map<String, Personal> allPersonalMap = personalSyncService.initPersonalInfo(personalPhone);
            //整合账户层信息
            caseSyncService.initCaseInfo(allPersonalMap);

            //归并客户层计算
            personalSyncService.mergeStat(allPersonalMap);

            //决策引擎打队列标识
            stopWatch.stop();
            logger.info("催收数据整合结束,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
    }

    public void repeatHandle() {
        decisionEngineService.repeatHandle();
    }
}
