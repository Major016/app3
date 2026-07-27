package cn.caijiajia.collectioncore.service.test;

import cn.caijiajia.collectioncore.common.req.QualityOrderCreateReq;
import cn.caijiajia.collectioncore.common.req.QualityOrderInfoQueryReq;
import cn.caijiajia.collectioncore.common.req.QualityOrderInfoSaveReq;
import cn.caijiajia.collectioncore.common.req.QualityOrderReq;
import cn.caijiajia.collectioncore.common.resp.QualityOrderInfoQueryResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.*;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.exception.CjjClientException;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityItemBindSelfParamMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityOrderInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityItemDefineInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityOrderInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualitySelfParamDefine;
import cn.caijiajia.collectioncore.repository.QualityItemDefineBoRepository;
import cn.caijiajia.collectioncore.repository.QualityOrderInfoBoRepository;
import cn.caijiajia.collectioncore.service.quality.QualityBpmFlowService;
import cn.caijiajia.collectioncore.service.quality.QualityIllegalClassifyService;
import cn.caijiajia.collectioncore.service.quality.QualityIllegalItemService;
import cn.caijiajia.collectioncore.service.quality.QualityOrderInfoService;
import cn.caijiajia.collectioncore.util.DateUtil;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;
import java.util.concurrent.Executor;

import static junit.framework.TestCase.assertEquals;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class QualityOrderInfoServiceTest {
    @Mock
    private QualityOrderInfoBoRepository orderInfoBoRepository;
    @InjectMocks
    private QualityIllegalClassifyService qualityIllegalClassifyService;
    @InjectMocks
    private QualityOrderInfoService qualityOrderInfoService;
    @Mock
    private QualityOrderInfoMapper orderInfoMapper;
    @InjectMocks
    private QualityOrderInfoBoRepository repository;
    @Mock
    private QualityItemBindSelfParamMapper selfParamMapper;
    @Mock
    private QualityItemDefineBoRepository qualityItemDefineBoRepository;
    @Mock
    private Executor taskExecutor;
    @Mock
    private QualityBpmFlowService qualityBpmFlowService;
    @Mock
    private QualityIllegalItemService qualityIllegalItemService;
    @Mock
    private Configs configs;

    @BeforeEach
    void setUp() {
        // 设置 DateUtil 的 mock 行为，如果需要
        Mockito.when(DateUtil.dateAdd(any(Date.class), any(Integer.class))).thenAnswer(invocation -> {
            Date date = invocation.getArgument(0);
            Integer days = invocation.getArgument(1);
            // 这里实现 dateAdd 的逻辑，或者直接返回一个模拟的 Date 对象
            return new Date();
        });
        //MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testResponsibleList() {
        // Arrange
        List<String> bizSceneCodes = new ArrayList<>();
        bizSceneCodes.add("BIZ_CODE_1");
        QualityOrderReq qualityOrderReq = QualityOrderReq.builder().bizSceneCode(bizSceneCodes).build();

        QualityOrderInfoQueryVo mockedOrderInfoQueryVo = new QualityOrderInfoQueryVo();
        mockedOrderInfoQueryVo.setItemDefines(new ArrayList<>());

        when(orderInfoBoRepository.responsibleList(qualityOrderReq)).thenReturn(mockedOrderInfoQueryVo);

        List<QualityIllegalClassifyVo> classifyVoList = new ArrayList<>();
        QualityIllegalClassifyVo classifyVo = new QualityIllegalClassifyVo();
        classifyVo.setBizSceneCode("BIZ_CODE_1");
        classifyVo.setClassifyName("Illegal Classify 1");
        classifyVoList.add(classifyVo);
        when(qualityIllegalClassifyService.queryIllegalClassifyTree(any())).thenReturn(classifyVoList);
        // Act
        QualityOrderInfoQueryVo result = qualityOrderInfoService.responsibleList(qualityOrderReq);
        // Assert
        assertNotNull(result);
        assertEquals(mockedOrderInfoQueryVo.getItemDefines(), result.getItemDefines());
        assertEquals(classifyVoList, result.getClassifyVoList());
    }

    @Test
    public void qualityOrderInfoList() {
        // Arrange
        QualityOrderInfoQueryReq queryReq = new QualityOrderInfoQueryReq();
        queryReq.setPageNum(1);
        queryReq.setPageSize(10);

        List<QualityOrderInfoQueryResp> mockedList = new ArrayList<>();
        QualityOrderInfoQueryResp resp1 = QualityOrderInfoQueryResp.builder()
                .qualityOrderNo("QO123")
                .build();
        QualityOrderInfoQueryResp resp2 = QualityOrderInfoQueryResp.builder()
                .qualityOrderNo("QO456")
                .build();
        mockedList.add(resp1);
        mockedList.add(resp2);

        PageBean<QualityOrderInfoQueryResp> mockPage = new PageBean<>();
        mockPage.setTotal(2L);
        mockPage.setList(mockedList);
        when(orderInfoMapper.selectByConditions(queryReq)).thenReturn(mockPage.getList());
        // Act
        PageBean<QualityOrderInfoQueryResp> result = repository.qualityOrderInfoList(queryReq);
        // Assert
        assertNotNull(result);
        assertEquals(2, result.getTotal());
        assertEquals(2, result.getList().size());
        verify(orderInfoMapper).selectByConditions(queryReq);
    }

    @Test
    public void queryItemBindSelfParam() {
        // Arrange
        String qualityItemCode = "ITEM_CODE";
        when(selfParamMapper.getQualityItemCode(qualityItemCode)).thenReturn(Arrays.asList());

        // Act
        List<QualitySelfParamVo> result = repository.queryItemBindSelfParam(qualityItemCode);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(selfParamMapper).getQualityItemCode(qualityItemCode);
    }

    @Test
    public void queryItemBindSelfParam_ShouldReturnParamList() {
        // Arrange
        String qualityItemCode = "ITEM_CODE";
        QualitySelfParamDefine paramDefine1 = QualitySelfParamDefine.builder()
                .selfParamCode("PARAM1")
                .selfParamName("Parameter 1")
                .selfParamType("ENUMERATION")
                .selfParamValues("[{\"value\":\"Value 1\",\"label\":\"Label 1\"},{\"value\":\"Value 2\",\"label\":\"Label 2\"}]")
                .build();
        QualitySelfParamDefine paramDefine2 = QualitySelfParamDefine.builder()
                .selfParamCode("PARAM2")
                .selfParamName("Parameter 2")
                .selfParamType("STRING")
                .build();
        List<QualitySelfParamDefine> paramDefines = Arrays.asList(paramDefine1, paramDefine2);
        when(selfParamMapper.getQualityItemCode(qualityItemCode)).thenReturn(paramDefines);

        // Act
        List<QualitySelfParamVo> result = repository.queryItemBindSelfParam(qualityItemCode);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("PARAM1", result.get(0).getSelfParamCode());
        assertEquals("Parameter 1", result.get(0).getSelfParamName());
        assertEquals("ENUMERATION", result.get(0).getSelfParamType());
        assertNotNull(result.get(0).getParamValuesList());
        assertEquals(2, result.get(0).getParamValuesList().size());
        assertEquals("PARAM2", result.get(1).getSelfParamCode());
        assertEquals("Parameter 2", result.get(1).getSelfParamName());
        assertEquals("STRING", result.get(1).getSelfParamType());
        assertNull(result.get(1).getParamValuesList());
        verify(selfParamMapper).getQualityItemCode(qualityItemCode);
    }
    @Test
    public void testSaveQualityOrderInfo() {
        // Arrange
        QualityItemDefineInfo mockItemDefineInfo = new QualityItemDefineInfo();
        mockItemDefineInfo.setBpmProcessKey("bpmProcessKey");

        QualityOrderInfoSaveReq mockSaveReq = QualityOrderInfoSaveReq.builder()
                .qualityItemCode("qualityItemCode")
                .illegalItems(Collections.singletonList("illegalItemCode"))
                .paramReqList(Collections.emptyList())
                .build();

        when(qualityItemDefineBoRepository.getQualityItemDefineByCode(any(String.class))).thenReturn(mockItemDefineInfo);
        when(orderInfoBoRepository.saveQualityOrderInfo(any(QualityOrderInfo.class), any(List.class), any(List.class))).thenReturn(Collections.emptyList());
        // Act
        qualityOrderInfoService.saveQualityOrderInfo(mockSaveReq);
        // Assert
        verify(qualityItemDefineBoRepository, times(1)).getQualityItemDefineByCode(any(String.class));
        verify(orderInfoBoRepository, times(1)).saveQualityOrderInfo(any(QualityOrderInfo.class), any(List.class), any(List.class));
        verify(taskExecutor, times(1)).execute(any(Runnable.class));
    }

    @Test
    public void testSaveQualityOrderInfoWithMissingQualityItem() {
        // Arrange
        QualityOrderInfoSaveReq mockSaveReq = QualityOrderInfoSaveReq.builder()
                .qualityItemCode("missingQualityItemCode")
                .illegalItems(Collections.singletonList("illegalItemCode"))
                .paramReqList(Collections.emptyList())
                .build();

        when(qualityItemDefineBoRepository.getQualityItemDefineByCode(any(String.class))).thenReturn(null);

        // Act & Assert
        CjjClientException exception = assertThrows(CjjClientException.class, () -> {
            qualityOrderInfoService.saveQualityOrderInfo(mockSaveReq);
        });

        verify(qualityItemDefineBoRepository, times(1)).getQualityItemDefineByCode(any(String.class));
        verify(orderInfoBoRepository, never()).saveQualityOrderInfo(any(), any(), any());
        verify(taskExecutor, never()).execute(any(Runnable.class));

        // Check if the expected exception message is thrown
        String expectedMessage = "新建质检单时未找到对应的质检项记录，请检查后再试";
        assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    public void createQualityOrderTest() {
        // Arrange
        QualityOrderCreateReq req = QualityOrderCreateReq.builder()
                .taskId("taskId")
                .qualityItemCode("qualityItemCode")
                .illegalItems(Collections.singletonList("illegalItem"))
                .bizSerial("bizSerial")
                .actionSerial("actionSerial")
                .liableStaffId("liableStaffId")
                .remark("remark")
                .unionPagePkValue("unionPagePkValue")
                .selfParamData("{\"paramCode\":\"paramValue\"}")
                .build();

        QualityItemDefineInfo itemDefineInfo = QualityItemDefineInfo.builder()
                .qualityItemCode("qualityItemCode")
                .bpmProcessKey("bpmProcessKey")
                .bizSceneCode("bizSceneCode")
                .unionPageCode("unionPageCode")
                .build();

        when(qualityItemDefineBoRepository.getQualityItemDefineByCode(any(String.class))).thenReturn(itemDefineInfo);
        when(orderInfoBoRepository.saveQualityOrderInfo(any(QualityOrderInfo.class), any(List.class), any(List.class))).thenReturn(Collections.emptyList());
        when(qualityIllegalItemService.checkIllegalItem(any(String.class), any(List.class))).thenReturn(1L);

        Map<String, QualityProcessKeyVo> bpmProcessKeyConfig = new HashMap<>();
        when(configs.getQualityBpmProcessKeyConfig()).thenReturn(bpmProcessKeyConfig);
        // Act
        qualityOrderInfoService.createQualityOrder(req);
        // Assert
        verify(qualityItemDefineBoRepository, times(1)).getQualityItemDefineByCode(any(String.class));
        verify(orderInfoBoRepository, times(1)).saveQualityOrderInfo(any(QualityOrderInfo.class), any(List.class), any(List.class));
        verify(taskExecutor, times(1)).execute(any(Runnable.class));
    }

    @Test
    public void testRetryInitQualityOrderStartBpm() {
        // Arrange
        int days = 5;
        int nums = 10;
        Date baseDate = new Date();
        // 创建模拟的 QualityOrderInfo 对象
        QualityOrderInfo orderInfo = QualityOrderInfo.builder()
                .qualityOrderNo("orderNo123")
                .qualityItemCode("itemCode123")
                .createdAt(baseDate)
                .build();
        // 创建模拟的 QualityItemDefineInfo 对象
        QualityItemDefineInfo itemDefineInfo = QualityItemDefineInfo.builder()
                .qualityItemCode("itemCode123")
                .qualityItemName("Item Name")
                .bpmProcessKey("bpmProcessKey123")
                .build();

        // 创建模拟的 QualityIllegalItemVo 对象
        QualityIllegalItemVo illegalItemVo = QualityIllegalItemVo.builder()
                .illegalItemCode("illegalCode123")
                .illegalItemName("Illegal Item Name")
                .illegalLevel(1)
                .qualityOrderNo("orderNo123")
                .build();

        // Mock 相关的 repository 方法
        Mockito.when(orderInfoBoRepository.getInitOrdersByOrderStatus(eq(baseDate), eq(nums)))
                .thenReturn(Arrays.asList(orderInfo));

        Mockito.when(qualityItemDefineBoRepository.getQualityItemDefineByCode(eq("itemCode123")))
                .thenReturn(itemDefineInfo);

        Mockito.when(orderInfoBoRepository.getBindIllegalItemsByOrderNo(eq("orderNo123")))
                .thenReturn(Arrays.asList(illegalItemVo));
        // Act
        qualityOrderInfoService.retryInitQualityOrderStartBpm(days, nums);
        // Assert
        Mockito.verify(qualityBpmFlowService).startQualityOrderBpmProcess(eq(orderInfo), eq(itemDefineInfo),
                any(List.class), eq(null));
    }

    @Test
    public void testGetIllegalClassifyTree() {
        // 准备输入数据
        List<String> bizSceneCodes = Arrays.asList("SCENE1", "SCENE2");
        QualityOrderReq orderReq = QualityOrderReq.builder().bizSceneCode(bizSceneCodes).build();

        // 准备期望输出数据
        QualityIllegalClassifyVo classifyVo1 = QualityIllegalClassifyVo.builder()
                .bizSceneCode("SCENE1")
                .classifyName("违规分类1")
                .build();
        QualityIllegalClassifyVo classifyVo2 = QualityIllegalClassifyVo.builder()
                .bizSceneCode("SCENE2")
                .classifyName("违规分类2")
                .build();
        List<QualityIllegalClassifyVo> expectedList = Arrays.asList(classifyVo1, classifyVo2);
        // 配置Mock行为
        when(qualityIllegalClassifyService.queryIllegalClassifyTree(any())).thenReturn(expectedList);
        // 执行测试方法
        List<QualityIllegalClassifyVo> resultList = qualityOrderInfoService.getIllegalClassifyTree(orderReq);
        // 验证结果
        assertNotNull(resultList, "返回结果不应为空");
        assertEquals(String.valueOf(expectedList.size()), resultList.size(), "返回结果大小应与期望结果大小相同");
        assertTrue(resultList.containsAll(expectedList), "返回结果应包含所有期望结果");
        // 验证是否调用了mocked服务的方法
        verify(qualityIllegalClassifyService, times(1)).queryIllegalClassifyTree(any());
    }
}
