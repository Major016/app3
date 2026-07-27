package cn.caijiajia.collectioncore.service.aisms;

import cn.caijiajia.bizoperationconf.common.canvas.plan.bo.CanvasBaseDataBo;
import cn.caijiajia.bizoperationconf.common.canvas.plan.resp.CanvasBaseDataResp;
import cn.caijiajia.bizoperationconf.feign.CanvasBaseFeignClient;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsStrategyTemplateAddRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.aisms.AiSmsStrategyTemplateStructMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aisms.AiSmsStrategyTemplateMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsStrategyTemplate;
import cn.caijiajia.collectioncore.repository.aisms.AiSmsStrategyTemplateBORepository;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.InvocationTargetException;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 交互式短信模板配置服务
 * @author pengfeng
 * @date 2024/5/23
 * description: AI交互式短信模板配置服务单侧
 */
public class AiSmsStrategyTemplateServiceTest {
    @InjectMocks
    private AiSmsStrategyTemplateService strategyTemplateService;


    @Mock
    private AiSmsStrategyTemplateBORepository aiSmsStrategyTemplateBORepository;

    @Mock
    private AiSmsStrategyTemplateStructMapper aiSmsStrategyTemplateStructMapper;

    @Mock
    private CanvasBaseFeignClient canvasBaseFeignClient;

    @Mock
    private Configs configs;

    AiSmsStrategyTemplate addRequest = new AiSmsStrategyTemplate();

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
     * 模板新增失败 10057
     */
    @Test
    public void TestAddAiSmsStrategyTemplateError10057() {
        when(aiSmsStrategyTemplateBORepository.getByBizKey(any())).thenReturn(AiSmsStrategyTemplate.builder().build());
        //Integer testResult = strategyTemplateService.addAiSmsStrategyTemplate(addRequest);
        Throwable thrown = catchThrowable(() -> strategyTemplateService.addAiSmsStrategyTemplate(addRequest));
        assertThat(thrown).isInstanceOf(CjjServerException.class);
        assertThat(((CjjServerException) thrown).getCode()).isEqualTo(10057);
        assertThat(thrown.getMessage()).isEqualTo("经营计划编号已存在，请勿重复添加！");
    }

    /**
     * 模板新增失败 10063
     */
    @Test
    public void TestAddAiSmsStrategyTemplateError10063() {
        when(aiSmsStrategyTemplateBORepository.getByBizKey(any())).thenReturn(null);
        Throwable thrown = catchThrowable(() -> strategyTemplateService.addAiSmsStrategyTemplate(addRequest));
        assertThat(thrown).isInstanceOf(CjjServerException.class);
        assertThat(((CjjServerException) thrown).getCode()).isEqualTo(10063);
        assertThat(thrown.getMessage()).isEqualTo("有效期截止时间已过期！");
    }

    /**
     * 模板新增失败 10063
     */
    @Test
    public void TestAddAiSmsStrategyTemplateError10059() {
        Date periodTime = new Date();
        addRequest.setPeriodTime(DateUtil.convertDateToStr(DateUtil.dateAdd(periodTime, 1), "yyyy-MM-dd HH:mm:ss"));
        CanvasBaseDataBo bo = CanvasBaseDataBo.builder().platformCode("123").build();
        when(canvasBaseFeignClient.getCanvasBase(any())).thenReturn(CanvasBaseDataResp.builder().canvasBaseDataBo(bo).build());
        when(configs.getAiSmsPlanCode()).thenReturn("2345");
        Throwable thrown = catchThrowable(() -> strategyTemplateService.addAiSmsStrategyTemplate(addRequest));
        assertThat(thrown).isInstanceOf(CjjServerException.class);
        assertThat(((CjjServerException) thrown).getCode()).isEqualTo(10059);
        assertThat(thrown.getMessage()).isEqualTo("计划编号不属于机器人管理平台");
    }

    /**
     * 模板新增失败 10063
     */
    @Test
    public void TestAddAiSmsStrategyTemplateSuccess() {
        Date periodTime = new Date();
        addRequest.setPeriodTime(DateUtil.convertDateToStr(DateUtil.dateAdd(periodTime, 1), "yyyy-MM-dd HH:mm:ss"));
        CanvasBaseDataBo bo = CanvasBaseDataBo.builder().platformCode("123").build();
        when(canvasBaseFeignClient.getCanvasBase(any())).thenReturn(CanvasBaseDataResp.builder().canvasBaseDataBo(bo).build());
        when(configs.getAiSmsPlanCode()).thenReturn("123");
        when(aiSmsStrategyTemplateBORepository.add(any())).thenReturn(1);
        when(aiSmsStrategyTemplateBORepository.updateStrategyTemplateById(any())).thenReturn(1);
        Integer num = strategyTemplateService.addAiSmsStrategyTemplate(addRequest);
        Assert.assertEquals("1", num.toString());
    }
}
