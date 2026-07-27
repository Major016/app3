package cn.fintecher.fplms.service.aspect;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.fintecher.fplms.entity.domain.CaseFollowupRecord;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.job.sendmessage.CaseFollowUpRecordMsg;
import cn.fintecher.fplms.service.service.CaseFollowupRecordService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

/**
 * CaseFollowUpAop
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/4/3
 */
@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class CaseFollowUpAop {
    @Resource
    private EventProducer eventProducer;
    @Autowired
    private Configs configs;
    @Autowired
    private CaseFollowupRecordService caseFollowupRecordService;
    @Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor sendMessageExecutor;

    @Pointcut("execution(* cn.fintecher.fplms.service.repository.CaseFollowupRecordRepository.save(..))")
    public void saveFollowupRecord() {
    }

    @Around( "saveFollowupRecord()")
    public Object sendmessage(ProceedingJoinPoint jp) throws Throwable{
        sendMessageExecutor.execute(()->{
            try {
                CaseFollowupRecord caseFollowupRecord = (CaseFollowupRecord) jp.getArgs()[0];
                log.info("【CaseFollowUpAop】保存的caseFollowupRecord.callid:{},phoneCode:{}",caseFollowupRecord.getCallId(), caseFollowupRecord.getPhoneCode());
                CaseFollowUpRecordMsg caseFollowUpRecordMsg = caseFollowupRecordService.generateCaseFollowUpRecordMsg(caseFollowupRecord);
                if(configs.getSendSaveFollowupRecordEvent().equals("open") && Objects.nonNull(caseFollowUpRecordMsg)){
                    log.debug("【CaseFollowUpAop】发送催记消息{}", JSON.toJSONString(caseFollowUpRecordMsg));
                    eventProducer.send(configs.getSaveFollowupRecordEventCode(), (new Date()).getTime(), caseFollowUpRecordMsg.getUid(), caseFollowUpRecordMsg);
                }
            }catch (Exception e){
                log.error("【CaseFollowUpAop】发送催记消息异常",e.getCause());
            }
        });
        return jp.proceed();
    }



}
