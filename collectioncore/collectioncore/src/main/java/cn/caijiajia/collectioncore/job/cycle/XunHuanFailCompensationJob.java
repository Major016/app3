package cn.caijiajia.collectioncore.job.cycle;

import cn.caijiajia.collectioncore.common.req.cycle.ExternalCallCompensationLogRequest;
import cn.caijiajia.collectioncore.common.req.cycle.XunHuanCompensationJobExtra;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.cycle.ExternalCallCompensationLogStructMapper;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleStatusIntEnum;
import cn.caijiajia.collectioncore.common.resp.cycle.ExternalCallCompensationLogResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.ExternalCallCompensationLog;
import cn.caijiajia.collectioncore.repository.cycle.ExceptionCompensationSuccessBORepository;
import cn.caijiajia.collectioncore.repository.cycle.ExternalCallCompensationLogBORepository;
import cn.caijiajia.collectioncore.service.cycle.AbstractXunHuanCompensationService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.CountDownLatch;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/02
 */
@Slf4j
@JobInfo(jobName = "xunHuanFailCompensationJob")
public class XunHuanFailCompensationJob extends JobExecutor implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    private static final Integer LIMIT_NUM = 10;

    @Autowired
    private ExternalCallCompensationLogStructMapper externalCallCompensationLogStructMapper;

    @Autowired
    private ExternalCallCompensationLogBORepository externalCallCompensationLogBORepository;

    @Autowired
    private ExceptionCompensationSuccessBORepository exceptionCompensationSuccessBORepository;

    @Autowired
    private Configs configs;

    @Resource(name = "compensationExecutor")
    private ThreadPoolTaskExecutor taskExecutor;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    @Override
    public JobResult execute(String externalData) {
        XunHuanCompensationJobExtra jobExtra = new XunHuanCompensationJobExtra();
        if (StringUtils.isNotEmpty(externalData)) {
            jobExtra = JSON.parseObject(externalData, XunHuanCompensationJobExtra.class);
        }
        Integer comNumlimt = configs.getComNumlimt() == null ? LIMIT_NUM : configs.getComNumlimt();
        ExternalCallCompensationLogRequest externalCallCompensationLogRequest = externalCallCompensationLogStructMapper.mapExternalCallCompensationLogRequest(jobExtra);
        List<ExternalCallCompensationLogResp> externalCallCompensationLogRespList =
                externalCallCompensationLogBORepository.queryExternalCallCompensationLog(externalCallCompensationLogRequest);
        if (CollectionUtils.isEmpty(externalCallCompensationLogRespList)) {
            log.info("externalCallCompensationLogResps size is zero");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        CountDownLatch countDownLatch = new CountDownLatch(externalCallCompensationLogRespList.size());
        for (ExternalCallCompensationLogResp externalCallCompensationLogResp : externalCallCompensationLogRespList) {
            taskExecutor.execute(() -> {
                try {
                    if (externalCallCompensationLogResp.getCompensationNum() < comNumlimt) {
                        //已补偿成功，无需继续补偿, 加入补偿成功表
                        if (externalCallCompensationLogResp.getStatus() == CycleStatusIntEnum.COMPENSATION_SUCCESS.getCode()) {
                            ExternalCallCompensationLog externalCallCompensationLog = externalCallCompensationLogStructMapper.mapExternalCallCompensationLog(externalCallCompensationLogResp);
                            exceptionCompensationSuccessBORepository.afterCompensationSuccess(externalCallCompensationLog);
                        } else {
                            AbstractXunHuanCompensationService xunHuanCompensationService = (AbstractXunHuanCompensationService) applicationContext.getBean(externalCallCompensationLogResp.getBeanName());
                            xunHuanCompensationService.excuteCompensation(externalCallCompensationLogResp);
                        }
                    } else {
                        //TODO 预警
                    }
                } catch (Exception e) {
                    log.error("compensation fail,param:[{}]", JSON.toJSONString(externalCallCompensationLogResp));
                } finally {
                    countDownLatch.countDown();
                }
            });
        }
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error("compensation countDown error", e);
            Thread.currentThread().interrupt();
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
