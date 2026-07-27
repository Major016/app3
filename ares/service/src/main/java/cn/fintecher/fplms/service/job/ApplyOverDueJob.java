package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.service.repository.CaseApplyRecordRepository;
import cn.fintecher.fplms.service.service.approval.Approval;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author admin
 */
@Slf4j
@JobInfo
@Component
public class ApplyOverDueJob extends JobExecutor {
    private static final Logger logger = LoggerFactory.getLogger(ApplyOverDueJob.class);
    @Autowired
    private CaseApplyRecordRepository caseApplyRecordRepository;

    @Override
    public JobResult execute(String externalData) {
        logger.info("开始执行审批过期处理,{}", ZwDateUtil.getDateTime());
        List<String> applyNoList = caseApplyRecordRepository.queryOverdueApplyNo();
        logger.info("未处理的审批,{}", applyNoList);
        applyNoList.forEach(this::executeOverdue);
        logger.info("结束执行审批过期处理,{}", ZwDateUtil.getDateTime());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 审批过期处理
     *
     * @param applyNo 审批号
     */
    private void executeOverdue(String applyNo) {
        ApplyCategory applyCategory = caseApplyRecordRepository.queryApplyCategoryByApplyNo(applyNo);
        if (applyCategory == null) {
            logger.info("applyCategory is null,applyNo:{}", applyNo);
            return;
        }
        Approval approval = Approval.ApplyCategory2Strategy.get(applyCategory);
        if (approval == null) {
            logger.info("approval is null,applyNo:{}", applyNo);
            return;
        }
        approval.overdue(applyNo);
    }

}
