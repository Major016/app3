package cn.caijiajia.collectioncore.controller.ai.sms;

import cn.caijiajia.collectioncore.Application;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsDoSendRequest;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsSendRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.controller.aisms.AiSmsActionController;
import cn.caijiajia.collectioncore.domain.bo.AiSmsReceiptsMsg;
import cn.caijiajia.collectioncore.domain.bo.AiSmsReplyMsg;
import cn.caijiajia.collectioncore.domain.bo.NluFlowControlConfig;
import cn.caijiajia.collectioncore.domain.bo.ReplyNluMqMsg;
import cn.caijiajia.collectioncore.domain.enums.BatchOrSingleEnum;
import cn.caijiajia.collectioncore.listener.AiSmsReceiptsListener;
import cn.caijiajia.collectioncore.listener.AiSmsReplyDelayNluListener;
import cn.caijiajia.collectioncore.listener.AiSmsReplyListener;
import cn.caijiajia.collectioncore.service.aisms.AiSmsActionService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * @author liuxiang2640
 * @date 2024/5/6
 * description: AI交互式短信发送单元测试
 */
@SpringBootTest(classes = Application.class)
@RunWith(SpringJUnit4ClassRunner.class)
@Slf4j
@ActiveProfiles("local")
@Ignore
public class AiSmsActionTest {

    @Resource
    private AiSmsActionController aiSmsActionController;
    @Resource
    private AiSmsReceiptsListener aiSmsReceiptsListener;
    @Resource
    private AiSmsReplyListener aiSmsReplyListener;
    @Resource
    private AiSmsReplyDelayNluListener aiSmsReplyDelayNluListener;
    @Resource
    private AiSmsActionService aiSmsActionService;


    /**
     * 测试短信触发send接口
     */
    @Test
    @Ignore
    public void test1() {
        AiSmsSendRequest request = new AiSmsSendRequest();
        request.setSystemSource("ARES");
        request.setStrategyTemplateCode("AI_SMS_16");
        request.setTemplateCode("test_templateCode");
        request.setUid("liuxiang123456");
        request.setPhone("18744876799");
        request.setSendTargetCode("self");
        request.setSendTargetName("本人");
        request.setOperator("liuxiang2640");
        ResultDto<String> sendResult = aiSmsActionController.send(request);
        Assert.assertNotNull(sendResult);
    }

    /**
     * 测试短信发送dosend接口
     */
    @Test
    @Ignore
    public void test2() {
        HashMap<String, Object> params = new HashMap<>();
        params.put("CustomerOvdDay", 40);
        params.put("CustomerOvdAmt", 40);

        AiSmsDoSendRequest doSendRequest = AiSmsDoSendRequest.builder()
                .bizSerial(UUID.randomUUID().toString())
                .actionSerial(UUID.randomUUID().toString())
                .taskId(UUID.randomUUID().toString().substring(10))
                .sessionId("bed14d6a-517b-4bc5-8e1e-1d7d026715d1")
                .templateCode("templateCode_test1")
                .smsContentParam(params).build();

        ResultDto sendResult = aiSmsActionController.doSend(doSendRequest);
        Assert.assertNotNull(sendResult);

    }

    /**
     * 测试短信回执
     */
    @Test
    @Ignore
    public void test3() {
        AiSmsReceiptsMsg receiptsMsg = AiSmsReceiptsMsg.builder()
                .transSerial("4436d833-f086-4991-89ae-46d619568981")
                .content("快还钱")
                .status("SUCCESS")
                .sentAt(new Date())
                .channelCode("liantong01").build();
        Assert.assertNull(receiptsMsg);
        aiSmsReceiptsListener.aiSmsReceipts(receiptsMsg);

    }

    /**
     * 测试短信回复
     */
    @Test
    @Ignore
    public void test4() {
        AiSmsReplyMsg aiSmsReplyMsg = AiSmsReplyMsg.builder().inboundId(UUID.randomUUID().toString())
                .content("好的，马上还钱")
                .mobile("18744876799").channel("liantong01").deliverAt(new Date()).build();
        Assert.assertNull(aiSmsReplyMsg);

        aiSmsReplyListener.aiSmsReply(aiSmsReplyMsg);

    }

    /**
     * 测试短信nlu
     */
    @Test
    @Ignore
    public void test5() {
        ReplyNluMqMsg replyNluMqMsg = ReplyNluMqMsg.builder().smsSerial("4436d833-f086-4991-89ae-46d619568981")
                .replyNluConfig(NluFlowControlConfig.builder()
                        .invokeNluType(BatchOrSingleEnum.SINGLE.name())
                        .nluLimitCount(3)
                        .build()).build();
        Assert.assertNotNull(replyNluMqMsg);

        aiSmsReplyDelayNluListener.aiSmsReplyDelayNlu(replyNluMqMsg);

    }
    /**
     * 测试回复策略输入项
     */
    @Test
    public void test6() {

        List<String> nluResults = new ArrayList<>();
        nluResults.add("承诺还款");
        Assert.assertNotNull(nluResults);

        aiSmsActionService.reply("a8c56b7a-c705-4a45-ae82-55c27c8b84f0","8ac9b5e6-15c0-40a9-946e-f5d01713ec3d","789",nluResults,"");

    }

}
