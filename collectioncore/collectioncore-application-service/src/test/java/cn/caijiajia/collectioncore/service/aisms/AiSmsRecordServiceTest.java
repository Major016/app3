package cn.caijiajia.collectioncore.service.aisms;

import cn.caijiajia.bizoperationconf.common.canvas.plan.bo.CanvasBaseDataBo;
import cn.caijiajia.bizoperationconf.common.canvas.plan.resp.CanvasBaseDataResp;
import cn.caijiajia.bizoperationconf.feign.CanvasBaseFeignClient;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsRecordQueryRequest;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordDetailResp;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordListResp;
import cn.caijiajia.collectioncore.common.resp.aisms.vo.AiSmsSessionDetailVo;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.aisms.AiSmsRecordStructMapper;
import cn.caijiajia.collectioncore.config.structmap.aisms.AiSmsStrategyTemplateStructMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsStrategyTemplate;
import cn.caijiajia.collectioncore.repository.aisms.AiSmsRecordBORepository;
import cn.caijiajia.collectioncore.repository.aisms.AiSmsStrategyTemplateBORepository;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 交互式短信流水服务
 * @author pengfeng
 * @date 2024/5/23
 * description: AI交互式短信流水服务单侧
 */
public class AiSmsRecordServiceTest {
    @InjectMocks
    private AiSmsRecordService aiSmsRecordService;

    @Mock
    private AiSmsRecordBORepository aiSmsRecordBORepository;

    @Mock
    private AiSmsRecordStructMapper aiSmsRecordStructMapper;

    @Mock
    private Configs configs;

    AiSmsRecordQueryRequest condition = new AiSmsRecordQueryRequest();

    @Before
    public void initMocks() {
        MockitoAnnotations.initMocks(this);
        condition.setEndTime(DateUtil.convertStrToDate("2024-04-26 00:00:00", "yyyy-MM-dd HH:mm:ss"));
        condition.setStartTime(DateUtil.convertStrToDate("2024-04-27 00:00:00", "yyyy-MM-dd HH:mm:ss"));
        condition.setPageNo(1);
        condition.setPageSize(10);
        List<String> data = new ArrayList<>();
        data.add("strategyTemplateName_test");
        condition.setStrategyTemplateName(data);
        List<String>  tenant = new ArrayList<>();
        data.add("postLoan");
        condition.setTenent(tenant);
        condition.setUid("uid_test");
        condition.setNluResult("PTP");
    }

    /**
     * 获取短信流水
     */
    @Test
    public void TestGetAiSmsRecord() {
        PageBean<AiSmsRecordListResp> resultPage = new PageBean<>();
        when(aiSmsRecordBORepository.queryAiSmsRecord(any())).thenReturn(resultPage);
        PageBean<AiSmsRecordListResp> rerurnData = aiSmsRecordService.getAiSmsRecord(condition);
        Assert.assertNotNull(rerurnData);
    }

    /**
     * 获取短信流水详情
     */
    @Test
    public void TestGetAiSmsRecordDetail() {
        when(aiSmsRecordBORepository.queryAiSmsRecordDetail(any())).thenReturn(AiSmsRecordDetailResp.builder().sessionId("123456").smsSerial("123").build());
        List<AiSmsSessionDetailVo> data = new ArrayList<>();
        when(aiSmsRecordBORepository.queryAiSmsSessionDetail(any())).thenReturn(data);
        Long id = 1L;
        AiSmsRecordDetailResp rerurnData = aiSmsRecordService.getAiSmsRecordDetail(id);
        Assert.assertNotNull(rerurnData);
    }
}
