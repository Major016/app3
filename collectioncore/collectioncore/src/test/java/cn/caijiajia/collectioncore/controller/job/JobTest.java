package cn.caijiajia.collectioncore.controller.job;

import cn.caijiajia.collectioncore.Application;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.job.ObtainSendResultJob;
import cn.caijiajia.collectioncore.job.SoundRecordDownLoadJob;
import cn.caijiajia.collectioncore.process.AiCallQueryStatusProcess;
import cn.caijiajia.collectioncore.service.aisms.AiSmsActionService;
import cn.caijiajia.collectioncore.service.callback.AiCallCallBackService;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 0827_optimize
 */
@SpringBootTest(classes = Application.class)
@RunWith(SpringJUnit4ClassRunner.class)
@ActiveProfiles("local")
@Ignore
public class JobTest {

    @Resource
    private ObtainSendResultJob obtainSendResultJob;

    @Resource
    private SoundRecordDownLoadJob soundRecordDownLoadJob;
    @Resource
    private AiCallCallBackService aiCallCallBackService;
    @Resource
    private AiCallQueryStatusProcess aiCallQueryStatusProcess;
    @Resource
    private AiSmsActionService aiSmsActionService;

    @Test
    public void testJob(){
        JobResult execute = obtainSendResultJob.execute(null);
        JobResult execute1 = soundRecordDownLoadJob.execute(null);
        aiCallCallBackService.callBack("{\"bizSerial\":\"42bf58fe-a657-4827-81c2-5912f13d7630\",\"mobile\":\"demoData\",\"status\":1,\"answerStatus\":1,\"callTime\":\"demoData\",\"answerTime\":\"demoData\",\"hangupTime\":\"demoData\",\"duration\":\"demoData\",\"communicationResult\":\"demoData\",\"customTag\":\"demoData\",\"recordUrl\":\"demoData\",\"hangupPoint\":\"demoData\",\"chatLogs\":{\"bizSerial\":\"demoData\",\"conversationId\":\"demoData\",\"role\":\"demoData\",\"beginTime\":\"demoData\",\"endTime\":\"demoData\",\"content\":\"demoData\",\"node\":\"demoData\",\"intention\":\"demoData\",\"callSerial\":\"demoData\"},\"callSerial\":\"demoData\",\"transferType\":1,\"phoneCircuitPrefix\":\"demoData\",\"callingNumber\":\"demoData\"}");
        /*AiCallSendContext aiCallSendContext = new AiCallSendContext();
        aiCallSendContext.setBizSerial("12e3213412");
        AiCallTemplate aiCallTemplate = new AiCallTemplate();
        aiCallTemplate.setTemplateCode("jietongai");
        aiCallTemplate.setChannelCode("jietong");
        aiCallSendContext.setAiCallTemplate(aiCallTemplate);
        aiCallQueryStatusProcess.doProcess(null,aiCallSendContext);*/
        Assert.assertNotNull(execute);

    }

    @Test
    public void test2(){
        AiCallRecord aiCallRecord = new AiCallRecord();
        List<AiCallRecord> allAiCallRecord = new ArrayList<>();
        //allAiCallRecord.add(aiCallRecord);
        Map<String, Long> stringLongMap = aiSmsActionService.buildCommunicateResultMap(allAiCallRecord, "123");
        Assert.assertNotNull(stringLongMap);

    }

}
