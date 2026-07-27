package cn.caijiajia.collectioncore.controller.ai.sms;

import cn.caijiajia.collectioncore.Application;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsDoSendRequest;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsSendRequest;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsStrategyTemplateAddRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.config.structmap.aisms.AiSmsStrategyTemplateStructMapper;
import cn.caijiajia.collectioncore.controller.aisms.AiSmsActionController;
import cn.caijiajia.collectioncore.controller.aisms.AiSmsStrategyTemplateController;
import cn.caijiajia.collectioncore.domain.bo.AiSmsReceiptsMsg;
import cn.caijiajia.collectioncore.domain.bo.AiSmsReplyMsg;
import cn.caijiajia.collectioncore.domain.bo.NluFlowControlConfig;
import cn.caijiajia.collectioncore.domain.bo.ReplyNluMqMsg;
import cn.caijiajia.collectioncore.domain.enums.BatchOrSingleEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aisms.AiSmsStrategyTemplateMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsStrategyTemplate;
import cn.caijiajia.collectioncore.listener.AiSmsReceiptsListener;
import cn.caijiajia.collectioncore.listener.AiSmsReplyDelayNluListener;
import cn.caijiajia.collectioncore.listener.AiSmsReplyListener;
import cn.caijiajia.collectioncore.repository.aisms.AiSmsStrategyTemplateBORepository;
import cn.caijiajia.collectioncore.service.aisms.AiSmsStrategyTemplateService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.annotation.Resource;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 交互式短信模板配置
 * @author pengfeng
 * @date 2024/5/22
 * description: AI交互式短信模板配置单侧
 */
public class AiSmsStrategyTemplateTest {
    @InjectMocks
    private AiSmsStrategyTemplateController strategyTemplateController;

    @Mock
    private AiSmsStrategyTemplateStructMapper aiSmsStrategyTemplateStructMapper;

    @Mock
    private AiSmsStrategyTemplateService aiSmsStrategyTemplateService;

    @Mock
    private AiSmsStrategyTemplateBORepository aiSmsStrategyTemplateBORepository;

    @Mock
    private AiSmsStrategyTemplateMapper aiSmsStrategyTemplateMapper;

    AiSmsStrategyTemplateAddRequest addRequest = new AiSmsStrategyTemplateAddRequest();

    @Before
    public void initMocks() {
        MockitoAnnotations.initMocks(this);
        addRequest.setSendTargetCode("SEND_TARGET_CODE_TEST");
        addRequest.setNluCode("MTAwMDAxaFJ5n2CNR4si1hU4fd4Zc");
        addRequest.setStrategyTemplateName("strategyTemplateName_test");
        addRequest.setTenent("postLoan");
        addRequest.setBizKey("bizKey_test");
        addRequest.setComment("comment_test");
        addRequest.setPeriodTime("2024-05-08 14:44:22");
        addRequest.setPeriodType("absolute");
        addRequest.setTimeType("");
        addRequest.setCreatedBy("admin");
        addRequest.setNluName("nluName_test");
    }

    /**
     * 模板新增成功测试
     */
    @Test
    public void TestAddAiSmsStrategyTemplateSuccess() throws InvocationTargetException, IllegalAccessException {
        when(aiSmsStrategyTemplateStructMapper.mapStrategyTemplateBo(any())).thenReturn(AiSmsStrategyTemplate.builder()
                .strategyTemplateName("strategyTemplateName_test")
                .bizKey("bizKey_test")
                .nluCode("MTAwMDAxaFJ5n2CNR4si1hU4fd4Zc")
                .nluName("nluName_test")
                .sendTargetCode("SEND_TARGET_CODE_TEST")
                .periodTime("2024-05-08 14:44:22")
                .periodType("absolute")
                .timeType("")
                .comment("comment_test")
                .createdBy("admin")
                .tenent("postLoan")
                .build());
        when(aiSmsStrategyTemplateService.addAiSmsStrategyTemplate(any())).thenReturn(1);
        ResultDto<String> testResult = strategyTemplateController.addAiSmsStrategyTemplate(addRequest);
        Assert.assertEquals("200",testResult.getCode().toString());
    }

    /**
     * 模板新增失败 10058
     */
    @Test
    public void TestAddAiSmsStrategyTemplateError() {
        ResultDto<String> testResult = strategyTemplateController.addAiSmsStrategyTemplate(addRequest);
        Assert.assertEquals("10058",testResult.getCode().toString());
    }
}
