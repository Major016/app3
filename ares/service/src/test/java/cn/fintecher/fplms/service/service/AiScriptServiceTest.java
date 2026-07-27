package cn.fintecher.fplms.service.service;

import cn.caijiajia.copilot.common.req.AIScriptDetailReq;
import cn.caijiajia.copilot.common.req.AIScriptQueryReq;
import cn.caijiajia.copilot.feignclient.SummaryFeignClient;
import cn.fintecher.fplms.common.model.request.AIScriptPointDetailReq;
import cn.fintecher.fplms.common.model.request.ScriptRecommendQueryReq;
import cn.fintecher.fplms.common.model.response.AIScriptListResp;
import cn.fintecher.fplms.common.model.response.AIScriptPointDetailResp;
import cn.fintecher.fplms.common.model.response.AIScriptStatusResp;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * AiScriptService单元测试类覆盖所有方法
 *
 * @author Vinson
 * @date 2025/12/03
 */
@RunWith(MockitoJUnitRunner.class)
public class AiScriptServiceTest {

    @Mock
    private SummaryFeignClient summaryFeignClient;

    @InjectMocks
    private AiScriptService aiScriptService;

    private ScriptRecommendQueryReq queryReq;
    private AIScriptPointDetailReq detailReq;

    @Before
    public void setUp() {
        // 初始化测试数据
        queryReq = ScriptRecommendQueryReq.builder()
                .uid("test-uid-001")
                .build();

        detailReq = AIScriptPointDetailReq.builder()
                .uid("test-uid-001")
                .serialId("serial-001")
                .point("压力点1")
                .build();
    }

    // ==================== queryAiScriptSummary 测试场景 ====================

    /**
     * 测试场景1：generateStatus为SUCCESS且超过30分钟，应返回OLD
     */
    @Test
    public void testQueryAiScriptSummary_SuccessAndOver30Minutes_ShouldReturnOLD() {
        // 准备mock数据 - 31分钟前
        cn.caijiajia.copilot.common.req.AIScriptSummaryResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptSummaryResp.builder()
                .generateStatus("SUCCESS")
                .generateTime(new Date(System.currentTimeMillis() - 31 * 60 * 1000))
                .uid("test-uid-001")
                .source("postLoan")
                .build();

        when(summaryFeignClient.queryAiScriptSummary(any(AIScriptQueryReq.class))).thenReturn(mockResp);

        // 执行测试
        AIScriptStatusResp result = aiScriptService.queryAiScriptSummary(queryReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("OLD", result.getStatus());

        // 验证方法调用
        ArgumentCaptor<AIScriptQueryReq> captor = ArgumentCaptor.forClass(AIScriptQueryReq.class);
        verify(summaryFeignClient, times(1)).queryAiScriptSummary(captor.capture());

        AIScriptQueryReq capturedReq = captor.getValue();
        assertEquals("test-uid-001", capturedReq.getUid());
        assertEquals("postLoan", capturedReq.getSource());
    }

    /**
     * 测试场景2：generateStatus为SUCCESS且未超过30分钟，应返回NEW
     */
    @Test
    public void testQueryAiScriptSummary_SuccessAndWithin30Minutes_ShouldReturnNEW() {
        // 准备mock数据 - 29分钟前
        cn.caijiajia.copilot.common.req.AIScriptSummaryResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptSummaryResp.builder()
                .generateStatus("SUCCESS")
                .generateTime(new Date(System.currentTimeMillis() - 29 * 60 * 1000))
                .uid("test-uid-001")
                .source("postLoan")
                .build();

        when(summaryFeignClient.queryAiScriptSummary(any(AIScriptQueryReq.class))).thenReturn(mockResp);

        // 执行测试
        AIScriptStatusResp result = aiScriptService.queryAiScriptSummary(queryReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("NEW", result.getStatus());
        verify(summaryFeignClient, times(1)).queryAiScriptSummary(any(AIScriptQueryReq.class));
    }

    /**
     * 测试场景3：generateStatus为SUCCESS但刚好30分钟（边界值），应返回NEW
     */
    @Test
    public void testQueryAiScriptSummary_SuccessAndExactly30Minutes_ShouldReturnNEW() {
        // 准备mock数据 - 正好30分钟
        cn.caijiajia.copilot.common.req.AIScriptSummaryResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptSummaryResp.builder()
                .generateStatus("SUCCESS")
                .generateTime(new Date(System.currentTimeMillis() - 30 * 60 * 1000))
                .uid("test-uid-001")
                .source("postLoan")
                .build();

        when(summaryFeignClient.queryAiScriptSummary(any(AIScriptQueryReq.class))).thenReturn(mockResp);

        // 执行测试
        AIScriptStatusResp result = aiScriptService.queryAiScriptSummary(queryReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("NEW", result.getStatus());
    }

    /**
     * 测试场景4：generateStatus为SUCCESS但generateTime为null，应返回NULL
     */
    @Test
    public void testQueryAiScriptSummary_SuccessButGenerateTimeIsNull_ShouldReturnNULL() {
        // 准备mock数据
        cn.caijiajia.copilot.common.req.AIScriptSummaryResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptSummaryResp.builder()
                .generateStatus("SUCCESS")
                .generateTime(null)
                .uid("test-uid-001")
                .source("postLoan")
                .build();

        when(summaryFeignClient.queryAiScriptSummary(any(AIScriptQueryReq.class))).thenReturn(mockResp);

        // 执行测试
        AIScriptStatusResp result = aiScriptService.queryAiScriptSummary(queryReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("NULL", result.getStatus());
    }

    /**
     * 测试场景5：generateStatus为PROCESSING，应返回NULL
     */
    @Test
    public void testQueryAiScriptSummary_StatusIsProcessing_ShouldReturnNULL() {
        // 准备mock数据
        cn.caijiajia.copilot.common.req.AIScriptSummaryResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptSummaryResp.builder()
                .generateStatus("PROCESSING")
                .generateTime(new Date())
                .uid("test-uid-001")
                .source("postLoan")
                .build();

        when(summaryFeignClient.queryAiScriptSummary(any(AIScriptQueryReq.class))).thenReturn(mockResp);

        // 执行测试
        AIScriptStatusResp result = aiScriptService.queryAiScriptSummary(queryReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("NULL", result.getStatus());
    }

    /**
     * 测试场景6：generateStatus为FAILURE，应返回NULL
     */
    @Test
    public void testQueryAiScriptSummary_StatusIsFailure_ShouldReturnNULL() {
        // 准备mock数据
        cn.caijiajia.copilot.common.req.AIScriptSummaryResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptSummaryResp.builder()
                .generateStatus("FAILURE")
                .generateTime(new Date())
                .uid("test-uid-001")
                .source("postLoan")
                .build();

        when(summaryFeignClient.queryAiScriptSummary(any(AIScriptQueryReq.class))).thenReturn(mockResp);

        // 执行测试
        AIScriptStatusResp result = aiScriptService.queryAiScriptSummary(queryReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("NULL", result.getStatus());
    }

    /**
     * 测试场景7：copilot返回null，应返回status为NULL的对象
     */
    @Test
    public void testQueryAiScriptSummary_CopilotReturnsNull_ShouldReturnNULL() {
        when(summaryFeignClient.queryAiScriptSummary(any(AIScriptQueryReq.class))).thenReturn(null);

        // 执行测试
        AIScriptStatusResp result = aiScriptService.queryAiScriptSummary(queryReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("NULL", result.getStatus());
    }

    /**
     * 测试场景8：generateStatus为null，应返回NULL
     */
    @Test
    public void testQueryAiScriptSummary_GenerateStatusIsNull_ShouldReturnNULL() {
        // 准备mock数据
        cn.caijiajia.copilot.common.req.AIScriptSummaryResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptSummaryResp.builder()
                .generateStatus(null)
                .generateTime(new Date())
                .uid("test-uid-001")
                .source("postLoan")
                .build();

        when(summaryFeignClient.queryAiScriptSummary(any(AIScriptQueryReq.class))).thenReturn(mockResp);

        // 执行测试
        AIScriptStatusResp result = aiScriptService.queryAiScriptSummary(queryReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("NULL", result.getStatus());
    }

    // ==================== queryAiScriptList 测试场景 ====================

    /**
     * 测试场景1：正常返回数据，包含压力点列表
     */
    @Test
    public void testQueryAiScriptList_WithPressurePoints_ShouldReturnCorrectData() {
        // 准备mock数据
        cn.caijiajia.copilot.common.req.AIScriptListResp.PressurePointSummary point1 =
            cn.caijiajia.copilot.common.req.AIScriptListResp.PressurePointSummary.builder()
                .point("压力点1")
                .scriptSummary(Arrays.asList("话术1...", "话术2..."))
                .build();

        cn.caijiajia.copilot.common.req.AIScriptListResp.PressurePointSummary point2 =
            cn.caijiajia.copilot.common.req.AIScriptListResp.PressurePointSummary.builder()
                .point("压力点2")
                .scriptSummary(Arrays.asList("话术3...", "话术4..."))
                .build();

        Date generateTime = new Date();
        cn.caijiajia.copilot.common.req.AIScriptListResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptListResp.builder()
                .generateStatus("SUCCESS")
                .uid("test-uid-001")
                .serialId("serial-001")
                .generateTime(generateTime)
                .source("postLoan")
                .character("催收员")
                .target("借款人")
                .pressurePoints(Arrays.asList(point1, point2))
                .build();

        when(summaryFeignClient.queryAiScriptList(any(AIScriptQueryReq.class))).thenReturn(mockResp);

        // 执行测试
        AIScriptListResp result = aiScriptService.queryAiScriptList(queryReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("SUCCESS", result.getGenerateStatus());
        assertEquals("test-uid-001", result.getUid());
        assertEquals("serial-001", result.getSerialId());
        assertEquals(generateTime, result.getGenerateTime());
        assertEquals("postLoan", result.getSource());
        assertEquals("催收员", result.getCharacter());
        assertEquals("借款人", result.getTarget());

        assertNotNull(result.getPressurePoints());
        assertEquals(2, result.getPressurePoints().size());

        assertEquals("压力点1", result.getPressurePoints().get(0).getPoint());
        assertEquals(2, result.getPressurePoints().get(0).getScriptSummary().size());
        assertEquals("话术1...", result.getPressurePoints().get(0).getScriptSummary().get(0));

        assertEquals("压力点2", result.getPressurePoints().get(1).getPoint());
        assertEquals(2, result.getPressurePoints().get(1).getScriptSummary().size());

        // 验证方法调用
        verify(summaryFeignClient, times(1)).queryAiScriptList(any(AIScriptQueryReq.class));
    }

    /**
     * 测试场景2：返回数据但pressurePoints为null
     */
    @Test
    public void testQueryAiScriptList_WithNullPressurePoints_ShouldHandleGracefully() {
        // 准备mock数据
        Date generateTime = new Date();
        cn.caijiajia.copilot.common.req.AIScriptListResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptListResp.builder()
                .generateStatus("SUCCESS")
                .uid("test-uid-001")
                .serialId("serial-001")
                .generateTime(generateTime)
                .source("postLoan")
                .character("催收员")
                .target("借款人")
                .pressurePoints(null)
                .build();

        when(summaryFeignClient.queryAiScriptList(any(AIScriptQueryReq.class))).thenReturn(mockResp);

        // 执行测试
        AIScriptListResp result = aiScriptService.queryAiScriptList(queryReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("SUCCESS", result.getGenerateStatus());
        assertNull(result.getPressurePoints());
    }

    /**
     * 测试场景3：返回数据但pressurePoints为空列表
     */
    @Test
    public void testQueryAiScriptList_WithEmptyPressurePoints_ShouldReturnEmptyList() {
        // 准备mock数据
        Date generateTime = new Date();
        cn.caijiajia.copilot.common.req.AIScriptListResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptListResp.builder()
                .generateStatus("SUCCESS")
                .uid("test-uid-001")
                .serialId("serial-001")
                .generateTime(generateTime)
                .source("postLoan")
                .character("催收员")
                .target("借款人")
                .pressurePoints(Arrays.asList())
                .build();

        when(summaryFeignClient.queryAiScriptList(any(AIScriptQueryReq.class))).thenReturn(mockResp);

        // 执行测试
        AIScriptListResp result = aiScriptService.queryAiScriptList(queryReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("SUCCESS", result.getGenerateStatus());
        assertNotNull(result.getPressurePoints());
        assertTrue(result.getPressurePoints().isEmpty());
    }

    /**
     * 测试场景4：copilot返回null
     */
    @Test
    public void testQueryAiScriptList_CopilotReturnsNull_ShouldReturnEmptyObject() {
        when(summaryFeignClient.queryAiScriptList(any(AIScriptQueryReq.class))).thenReturn(null);

        // 执行测试
        AIScriptListResp result = aiScriptService.queryAiScriptList(queryReq);

        // 验证结果
        assertNotNull(result);
        assertNull(result.getGenerateStatus());
        assertNull(result.getUid());
        assertNull(result.getPressurePoints());
    }

    /**
     * 测试场景5：generateStatus为PROCESSING
     */
    @Test
    public void testQueryAiScriptList_StatusIsProcessing_ShouldReturnProcessingData() {
        // 准备mock数据
        cn.caijiajia.copilot.common.req.AIScriptListResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptListResp.builder()
                .generateStatus("PROCESSING")
                .uid("test-uid-001")
                .source("postLoan")
                .build();

        when(summaryFeignClient.queryAiScriptList(any(AIScriptQueryReq.class))).thenReturn(mockResp);

        // 执行测试
        AIScriptListResp result = aiScriptService.queryAiScriptList(queryReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("PROCESSING", result.getGenerateStatus());
    }

    // ==================== queryAiScriptDetail 测试场景 ====================

    /**
     * 测试场景1：正常返回数据，包含完整话术列表
     */
    @Test
    public void testQueryAiScriptDetail_WithScripts_ShouldReturnCorrectData() {
        // 准备mock数据
        List<String> scripts = Arrays.asList(
            "完整话术1：您好，我是XX催收公司的工作人员...",
            "完整话术2：关于您的贷款逾期情况，我想和您沟通一下...",
            "完整话术3：请问您什么时候可以还款？"
        );

        cn.caijiajia.copilot.common.req.AIScriptDetailResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptDetailResp.builder()
                .uid("test-uid-001")
                .source("postLoan")
                .point("压力点1")
                .scripts(scripts)
                .build();

        when(summaryFeignClient.queryAiScriptDetail(any(AIScriptDetailReq.class))).thenReturn(mockResp);

        // ��行测试
        AIScriptPointDetailResp result = aiScriptService.queryAiScriptPointDetail(detailReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("test-uid-001", result.getUid());
        assertEquals("postLoan", result.getSource());
        assertEquals("压力点1", result.getPoint());
        assertNotNull(result.getScripts());
        assertEquals(3, result.getScripts().size());
        assertEquals("完整话术1：您好，我是XX催收公司的工作人员...", result.getScripts().get(0));
        assertEquals("完整话术2：关于您的贷款逾期情况，我想和您沟通一下...", result.getScripts().get(1));
        assertEquals("完整话术3：请问您什么时候可以还款？", result.getScripts().get(2));

        // 验证方法调用
        ArgumentCaptor<AIScriptDetailReq> captor = ArgumentCaptor.forClass(AIScriptDetailReq.class);
        verify(summaryFeignClient, times(1)).queryAiScriptDetail(captor.capture());

        AIScriptDetailReq capturedReq = captor.getValue();
        assertEquals("test-uid-001", capturedReq.getUid());
        assertEquals("serial-001", capturedReq.getSerialId());
        assertEquals("postLoan", capturedReq.getSource());
        assertEquals("压力点1", capturedReq.getPoint());
    }

    /**
     * 测试场景2：返回数据但scripts为null
     */
    @Test
    public void testQueryAiScriptDetail_WithNullScripts_ShouldHandleGracefully() {
        // 准备mock数据
        cn.caijiajia.copilot.common.req.AIScriptDetailResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptDetailResp.builder()
                .uid("test-uid-001")
                .source("postLoan")
                .point("压力点1")
                .scripts(null)
                .build();

        when(summaryFeignClient.queryAiScriptDetail(any(AIScriptDetailReq.class))).thenReturn(mockResp);

        // 执行测试
        AIScriptPointDetailResp result = aiScriptService.queryAiScriptPointDetail(detailReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("test-uid-001", result.getUid());
        assertNull(result.getScripts());
    }

    /**
     * 测试场景3：返回数据但scripts为空列表
     */
    @Test
    public void testQueryAiScriptDetail_WithEmptyScripts_ShouldReturnEmptyList() {
        // 准备mock数据
        cn.caijiajia.copilot.common.req.AIScriptDetailResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptDetailResp.builder()
                .uid("test-uid-001")
                .source("postLoan")
                .point("压力点1")
                .scripts(Arrays.asList())
                .build();

        when(summaryFeignClient.queryAiScriptDetail(any(AIScriptDetailReq.class))).thenReturn(mockResp);

        // 执行测试
        AIScriptPointDetailResp result = aiScriptService.queryAiScriptPointDetail(detailReq);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getScripts());
        assertTrue(result.getScripts().isEmpty());
    }

    /**
     * 测试场景4：copilot返回null
     */
    @Test
    public void testQueryAiScriptDetail_CopilotReturnsNull_ShouldReturnEmptyObject() {
        when(summaryFeignClient.queryAiScriptDetail(any(AIScriptDetailReq.class))).thenReturn(null);

        // 执行测试
        AIScriptPointDetailResp result = aiScriptService.queryAiScriptPointDetail(detailReq);

        // 验证结果
        assertNotNull(result);
        assertNull(result.getUid());
        assertNull(result.getSource());
        assertNull(result.getPoint());
        assertNull(result.getScripts());
    }

    /**
     * 测试场景5：不同的source参数
     */
    @Test
    public void testQueryAiScriptDetail_DifferentSource_ShouldPassCorrectly() {
        // 准备测试数据 - electricPin
        AIScriptPointDetailReq electricPinReq =
            AIScriptPointDetailReq.builder()
                .uid("test-uid-002")
                .serialId("serial-002")
                .point("压力点2")
                .build();

        cn.caijiajia.copilot.common.req.AIScriptDetailResp mockResp =
            cn.caijiajia.copilot.common.req.AIScriptDetailResp.builder()
                .uid("test-uid-002")
                .source("electricPin")
                .point("压力点2")
                .scripts(Arrays.asList("电销话术1", "电销话术2"))
                .build();

        when(summaryFeignClient.queryAiScriptDetail(any(AIScriptDetailReq.class))).thenReturn(mockResp);

        // 执行测试
        AIScriptPointDetailResp result = aiScriptService.queryAiScriptPointDetail(electricPinReq);

        // 验证结果
        assertNotNull(result);
        assertEquals("electricPin", result.getSource());
        assertEquals(2, result.getScripts().size());

        // 验证传递的参数
        ArgumentCaptor<AIScriptDetailReq> captor = ArgumentCaptor.forClass(AIScriptDetailReq.class);
        verify(summaryFeignClient, times(1)).queryAiScriptDetail(captor.capture());
        assertEquals("electricPin", captor.getValue().getSource());
    }
}
