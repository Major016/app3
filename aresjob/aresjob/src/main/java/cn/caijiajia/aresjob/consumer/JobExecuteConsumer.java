package cn.caijiajia.aresjob.consumer;

import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.JobContext;
import cn.caijiajia.aresjob.service.CaseNeedSendSmsGenerateService;
import cn.caijiajia.aresjob.util.INameConvertEnumUtils;
import cn.caijiajia.aresjob.util.JsonUtil;
import cn.caijiajia.collectionbase.req.JobExecReq;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.nio.charset.Charset;

/**
 * JobExecuteConsumer
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class JobExecuteConsumer implements MessageListener {
    @Resource
    private CaseNeedSendSmsGenerateService caseNeedSendSmsGenerateService;

    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("job execute message:{}", messageBody);
        JobExecReq req = JsonUtil.readValue(messageBody, new TypeReference<JobExecReq>() {
        });
        if (req == null) {
            log.error("job execute read json error:{}", messageBody);
            return;
        }
        try {
            // Job类型
            String jobType = req.getJobType();
            // 转化枚举
            CollectionJobEnum collectionJobEnum = INameConvertEnumUtils.convertToEnum(CollectionJobEnum.class, jobType);
            if (collectionJobEnum == null) {
                log.warn("job execute,jobType:{} not exist", jobType);
                return;
            }
            // 按照Job执行
            if (CollectionJobEnum.CASE_NEED_SEND_SMS_GENERATE.equals(collectionJobEnum)) {
                // 短信文件生成
                JobContext context = new JobContext();
                context.setBatchNo(req.getJobExecId());
                caseNeedSendSmsGenerateService.tryGenerateCaseSmsFile(context);
            } else {
                log.warn("job execute,jobType:{} not exist", jobType);
            }
        } catch (Exception e) {
            log.error("job execute error,req:{}", req, e);
        }
    }

}
