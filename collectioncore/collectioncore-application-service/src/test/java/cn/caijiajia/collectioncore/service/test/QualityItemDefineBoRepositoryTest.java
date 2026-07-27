package cn.caijiajia.collectioncore.service.test;

import cn.caijiajia.collectioncore.common.req.QualityItemDefineQueryReq;
import cn.caijiajia.collectioncore.common.resp.QualityIllegalItemResp;
import cn.caijiajia.collectioncore.common.resp.QualityItemDefineResp;
import cn.caijiajia.collectioncore.common.vo.QualityBindSelfParamVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.QualityItemDefineStructMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityItemBindIllegalItemMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityItemBindSelfParamMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityItemDefineInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalItemDefine;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityItemDefineInfo;
import cn.caijiajia.collectioncore.repository.QualityIllegalItemBoRepository;
import cn.caijiajia.collectioncore.repository.QualityItemDefineBoRepository;
import com.github.pagehelper.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;

import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class QualityItemDefineBoRepositoryTest {
    @Mock
    private QualityItemBindIllegalItemMapper qualityItemBindIllegalItemMapper;
    @Mock
    private QualityIllegalItemBoRepository qualityIllegalItemBoRepository;
    @InjectMocks
    private QualityItemDefineBoRepository qualityItemDefineBoRepository;
    @Mock
    private QualityItemBindSelfParamMapper qualityItemBindSelfParamMapper;
    @InjectMocks
    private QualityItemDefineBoRepository repository;
    @Mock
    private QualityItemDefineInfoMapper qualityItemDefineInfoMapper;
    @Mock
    private Configs configs;
    @Mock
    private QualityItemDefineStructMapper qualityItemDefineStructMapper;

    private final String qualityItemCode = "testItemCode";
    private QualityItemDefineInfo qualityItemInfo;

    @BeforeEach
    void setUp() {
        qualityItemInfo = QualityItemDefineInfo.builder()
                .qualityItemCode("TEST_CODE")
                .qualityItemName("Test Item")
                .enabledStatus(1)
                .build();
//        MockitoAnnotations.openMocks(this);
//        PageHelper.startPage(1, 10);
    }

    @Test
    void getItemBindIllegalItemRespList_ShouldReturnResponses() {
        // Arrange
        String qualityItemCode = "ITEM_CODE_1";
        List<QualityIllegalItemDefine> illegalItemDefines = new ArrayList<>();
        QualityIllegalItemDefine define1 = QualityIllegalItemDefine.builder()
                .illegalItemCode("ILLEGAL_CODE_1")
                .illegalItemName("Illegal Item 1")
                .classifyCode("CLASSIFY_CODE_1")
                .bizSceneCode("BIZ_CODE_1")
                .illegalLevel(1)
                .createdAt(new Date())
                .createdBy("User1")
                .updatedAt(new Date())
                .updatedBy("User1")
                .enabledStatus(1)
                .delFlag(false)
                .id(1L)
                .build();
        illegalItemDefines.add(define1);

        when(qualityItemBindIllegalItemMapper.selectByQualityItemCode(qualityItemCode)).thenReturn(illegalItemDefines);
        List<QualityIllegalItemResp> expectedResponses = new ArrayList<>();
        QualityIllegalItemResp resp1 = QualityIllegalItemResp.builder()
                .illegalItemName("Illegal Item 1")
                .delFlag("0")
                .bizSceneNamePath("Business Scene Path 1")
                .classifyName("Classify Name Path 1")
                .createdAt(define1.getCreatedAt())
                .id(define1.getId())
                .illegalItemCode(define1.getIllegalItemCode())
                .updatedBy(define1.getUpdatedBy())
                .createdBy(define1.getCreatedBy())
                .updatedAt(define1.getUpdatedAt())
                .enabledStatus(define1.getEnabledStatus())
                .bizSceneCode(define1.getTenant())
                .classifyCode(define1.getClassifyCode())
                .illegalLevel(define1.getIllegalLevel())
                .build();
        expectedResponses.add(resp1);

        when(qualityIllegalItemBoRepository.getIllegalItemRespListByItemCode(illegalItemDefines)).thenReturn(expectedResponses);
        // Act
        List<QualityIllegalItemResp> actualResponses = qualityItemDefineBoRepository.getItemBindIllegalItemRespList(qualityItemCode);
        // Assert
        assertNotNull(actualResponses);
        assertEquals(expectedResponses.size(), actualResponses.size());
        assertEquals(expectedResponses.get(0).getIllegalItemName(), actualResponses.get(0).getIllegalItemName());
        // Verify interactions
        verify(qualityItemBindIllegalItemMapper).selectByQualityItemCode(qualityItemCode);
        verify(qualityIllegalItemBoRepository).getIllegalItemRespListByItemCode(illegalItemDefines);
    }

    @Test
    void getItemBindIllegalItemRespList_ShouldReturnNull() {
        // Arrange
        String qualityItemCode = "ITEM_CODE_2";
        when(qualityItemBindIllegalItemMapper.selectByQualityItemCode(qualityItemCode)).thenReturn(new ArrayList<>());
        // Act
        List<QualityIllegalItemResp> actualResponses = qualityItemDefineBoRepository.getItemBindIllegalItemRespList(qualityItemCode);
        // Assert
        assertNull(actualResponses);
        // Verify interactions
        verify(qualityItemBindIllegalItemMapper).selectByQualityItemCode(qualityItemCode);
        verify(qualityIllegalItemBoRepository, never()).getIllegalItemRespListByItemCode(anyList());
    }

    @Test
    void testGetItemBindSelfParamList() {
        QualityBindSelfParamVo paramVo1 = QualityBindSelfParamVo.builder()
                .selfParamCode("param1")
                .selfParamName("Parameter 1")
                .enabledStatus(true)
                .createdAt(new Date())
                .createdBy("user1")
                .build();
        QualityBindSelfParamVo paramVo2 = QualityBindSelfParamVo.builder()
                .selfParamCode("param2")
                .selfParamName("Parameter 2")
                .enabledStatus(true)
                .createdAt(new Date())
                .createdBy("user2")
                .build();
        List<QualityBindSelfParamVo> mockList = Arrays.asList(paramVo1, paramVo2);
        when(qualityItemBindSelfParamMapper.selectByQualityItemCode(qualityItemCode)).thenReturn(mockList);
        // Execute the method to be tested
        List<QualityBindSelfParamVo> result = qualityItemDefineBoRepository.getItemBindSelfParamList(qualityItemCode);
        // Verify the results
        assertEquals(2, result.size());
        assertEquals("param1", result.get(0).getSelfParamCode());
        assertEquals("Parameter 1", result.get(0).getSelfParamName());
        assertEquals(true, result.get(0).getEnabledStatus());
        assertEquals("param2", result.get(1).getSelfParamCode());
        assertEquals("Parameter 2", result.get(1).getSelfParamName());
        assertEquals(true, result.get(1).getEnabledStatus());
    }

    @Test
    public void testGetQualityItemSampleList() {
        // 创建请求对象并设置查询条件
        QualityItemDefineQueryReq req = QualityItemDefineQueryReq.builder()
                .qualityItemCode("CODE_123")
                .qualityItemName("Name Sample")
                .enabledStatus(1)
                .bizSceneCodes(Arrays.asList("BIZ_1", "BIZ_2"))
                .build();
        // 创建模拟数据
        QualityItemDefineInfo mockItemDefineInfo1 = QualityItemDefineInfo.builder()
                .qualityItemCode("CODE_123")
                .qualityItemName("Name Sample")
                .bizSceneCode("BIZ_1")
                .enabledStatus(1)
                .build();

        QualityItemDefineResp mockItemDefineResp1 = QualityItemDefineResp.builder()
                .qualityItemCode(mockItemDefineInfo1.getQualityItemCode())
                .qualityItemName(mockItemDefineInfo1.getQualityItemName())
                .bizSceneCode(mockItemDefineInfo1.getBizSceneCode())
                .enabledStatus(mockItemDefineInfo1.getEnabledStatus())
                .build();
        // 设置质量项定义结构映射器的行为
        when(qualityItemDefineStructMapper.mapItemDefineResp(any(QualityItemDefineInfo.class)))
                .thenReturn(mockItemDefineResp1);
        // 设置模拟返回数据
        List<QualityItemDefineInfo> mockItemList = new ArrayList<>();
        mockItemList.add(mockItemDefineInfo1);
        when(qualityItemDefineInfoMapper.findAllByConditionHints(any(), any()))
                .thenReturn(mockItemList);
        // 执行测试方法
        List<QualityItemDefineResp> resultList = repository.getQualityItemSampleList(req);
        // 验证结果
        assertEquals(1, resultList.size());
        assertEquals(mockItemDefineResp1, resultList.get(0));
        // 验证质量项定义结构映射器被正确调用
        verify(qualityItemDefineStructMapper, times(1)).mapItemDefineResp(any(QualityItemDefineInfo.class));
    }

    @Test
    public void testQueryItemDefinePageBean() {
        // Arrange
        QualityItemDefineQueryReq req = QualityItemDefineQueryReq.builder()
                .qualityItemName("Test Item")
                .enabledStatus(1)
                .pageNum(1)
                .pageSize(10)
                .build();

        List<QualityItemDefineInfo> mockInfoList = new ArrayList<>();
        QualityItemDefineInfo mockInfo = QualityItemDefineInfo.builder()
                .id(1L)
                .qualityItemCode("ITEM001")
                .qualityItemName("Test Item")
                .bizSceneCode("BIZ001")
                .enabledStatus(1)
                .build();
        mockInfoList.add(mockInfo);

        // Mock database operations
        when(qualityItemDefineInfoMapper.findAllByConditionHints(any(Condition.class), any())).thenReturn(new Page<>());

        QualityItemDefineResp mockResp = QualityItemDefineResp.builder()
                .id(mockInfo.getId())
                .qualityItemCode(mockInfo.getQualityItemCode())
                .qualityItemName(mockInfo.getQualityItemName())
                .bizSceneCode(mockInfo.getBizSceneCode())
                .enabledStatus(mockInfo.getEnabledStatus())
                .build();

        when(qualityItemDefineStructMapper.mapItemDefineResp(mockInfo)).thenReturn(mockResp);
        // Mock business scene resolution
        PageBean<QualityItemDefineResp> result = repository.queryItemDefinePageBean(req);
        // Assert
        assertEquals("Test Item", result.getList().get(0).getQualityItemName());
        assertEquals("/BIZ001", result.getList().get(0).getBizSceneNamePath());
    }

    @Test
    public void testQueryQualityItemCode_ExistingCode() {
        // Arrange: Set up the mock behavior
        String testCode = "TEST_CODE";
        when(qualityItemDefineInfoMapper.findOne(any(Condition.class)))
                .thenReturn(qualityItemInfo);
        // Act: Call the method to test
        QualityItemDefineInfo result = qualityItemDefineBoRepository.queryQualityItemCode(testCode);
        // Assert: Verify the result
        assertNotNull(result);
        assertEquals(testCode, result.getQualityItemCode());
        assertEquals("Test Item", result.getQualityItemName());
        // Verify that the mapper's findOne method was called with the correct condition
        verify(qualityItemDefineInfoMapper).findOne(any(Condition.class));
    }

    @Test
    public void testQueryQualityItemCode_NonExistingCode() {
        // Arrange: Set up the mock behavior for a non-existing code
        String nonExistingCode = "NON_EXISTING_CODE";
        when(qualityItemDefineInfoMapper.findOne(any(Condition.class)))
                .thenReturn(null);
        // Act: Call the method to test
        QualityItemDefineInfo result = qualityItemDefineBoRepository.queryQualityItemCode(nonExistingCode);
        // Assert: Verify the result is null
        assertNull(result);
        // Verify that the mapper's findOne method was called with the correct condition
        verify(qualityItemDefineInfoMapper).findOne(any(Condition.class));
    }
    @Test
    public void testQueryQualityItemName_ExistingItem() {
       QualityItemDefineInfo qualityItemDefineInfo = QualityItemDefineInfo.builder()
                .id(1L)
                .qualityItemCode("ITEM_CODE")
                .qualityItemName("ITEM_NAME")
                .bizSceneCode("BIZ_CODE")
                .bpmProcessKey("BPM_KEY")
                .unionPageCode("UNION_CODE")
                .createdAt(new Date())
                .createdBy("ADMIN")
                .enabledStatus(1)
                .updatedAt(new Date())
                .updatedBy("ADMIN")
                .build();
        // Arrange
        String itemName = "ITEM_NAME";
        when(qualityItemDefineInfoMapper.findOne(any(Condition.class)))
                .thenReturn(qualityItemDefineInfo);
        // Act
        QualityItemDefineInfo result = qualityItemDefineBoRepository.queryQualityItemName(itemName);
        // Assert
        assertNotNull(result);
        assertEquals(itemName, result.getQualityItemName());
        verify(qualityItemDefineInfoMapper, times(1)).findOne(any(Condition.class));
    }

    @Test
    public void testQueryQualityItemName_NonExistingItem() {
        // Arrange
        String itemName = "NON_EXISTING_ITEM";
        when(qualityItemDefineInfoMapper.findOne(any(Condition.class)))
                .thenReturn(null);
        // Act
        QualityItemDefineInfo result = qualityItemDefineBoRepository.queryQualityItemName(itemName);
        // Assert
        assertNull(result);
        verify(qualityItemDefineInfoMapper, times(1)).findOne(any(Condition.class));
    }
}
