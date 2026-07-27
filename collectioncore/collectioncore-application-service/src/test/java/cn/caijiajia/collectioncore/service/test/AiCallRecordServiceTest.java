package cn.caijiajia.collectioncore.service.test;

import cn.caijiajia.collectioncore.common.req.AiCallRecordQueryRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallChannelAccountResp;
import cn.caijiajia.collectioncore.common.resp.AiCallRecordResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.AiCallRecordInputVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.constants.RedisConstants;
import cn.caijiajia.collectioncore.domain.enums.cycle.SwitchEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallChatLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChatLog;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplateParams;
import cn.caijiajia.collectioncore.repository.AiCallRecordBORepository;
import cn.caijiajia.collectioncore.repository.AiCallTemplateParamsBoRepository;
import cn.caijiajia.collectioncore.service.aicall.AiCallChannelAccountService;
import cn.caijiajia.collectioncore.service.aicall.AiCallRecordService;
import cn.caijiajia.redis.client.RedisClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;

import java.util.*;
import java.util.concurrent.TimeUnit;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AiCallRecordServiceTest {
    @InjectMocks
    private AiCallRecordService aiCallRecordService;

    @Mock
    private AiCallRecordBORepository aiCallRecordBORepository;

    @Mock
    private AiCallTemplateParamsBoRepository aiCallTemplateParamsBoRepository;

    @Mock
    private AiCallChannelAccountService aiCallChannelAccountService;
    @Mock
    private AiCallRecordMapper aiCallRecordMapper;
    @Mock
    private AiCallRecordBORepository collectionCoreService;
    @Mock
    private AiCallChatLogMapper aiCallChatLogMapper;
    private AiCallRecord aiCallRecordAdd;
    private List<AiCallChatLog> chatLogs;
    @Mock
    private Configs configs;
    @Mock
    private RedisClient redisClient;
    @BeforeEach
    void setUp() {
        // 初始化测试数据
        aiCallRecordAdd = AiCallRecord.builder()
                // 设置 AiCallRecord 属性
                .build();
        chatLogs = Arrays.asList(
                // 创建 AiCallChatLog 实例并设置属性
                AiCallChatLog.builder()
                        .content("Chat Content 1")
                        .node("Node 1")
                        .build(),
                AiCallChatLog.builder()
                        .content("Chat Content 2")
                        .node("Node 2")
                        .build()
        );
    }

    @Test
    void testGetAiCallRecord() {
        // Arrange
        AiCallRecordQueryRequest queryRequest = AiCallRecordQueryRequest.builder().build();
        List<AiCallRecordResp> mockResponseList = new ArrayList<>();
        AiCallRecordResp mockResponse = new AiCallRecordResp();
        mockResponse.setParam("{\"key\":\"value\"}");
        mockResponse.setChannelCode("渠道代码");
        mockResponseList.add(mockResponse);

        PageBean<AiCallRecordResp> mockPageBean = new PageBean<>(mockResponseList, 1L);
        when(aiCallRecordBORepository.queryAiCallRecord(any(AiCallRecordQueryRequest.class))).thenReturn(mockPageBean);

        List<AiCallTemplateParams> templateParamsList = Collections.singletonList(new AiCallTemplateParams());
        when(aiCallTemplateParamsBoRepository.queryTemplateParamsByNames(anyString())).thenReturn(templateParamsList);
        List<AiCallChannelAccountResp> channelAccountList = Collections.singletonList(new AiCallChannelAccountResp());
        when(aiCallChannelAccountService.getAccountByChannelCode(anyString())).thenReturn(channelAccountList);
        // Act
        PageBean<AiCallRecordResp> result = aiCallRecordService.getAiCallRecord(queryRequest);
        // Assert
        assertNotNull(result);
        assertEquals(mockPageBean.getTotal(), result.getTotal());
        assertEquals(mockPageBean.getList().size(), result.getList().size());
        verify(aiCallRecordBORepository).queryAiCallRecord(any(AiCallRecordQueryRequest.class));
        verify(aiCallTemplateParamsBoRepository, atLeastOnce()).queryTemplateParamsByNames(anyString());
        verify(aiCallChannelAccountService, atLeastOnce()).getAccountByChannelCode(anyString());
    }

    @Test
    public void testGetRecordResultByBizserial() {
        // Arrange
        String bizSerials = "biz1,biz2,biz3";
        List<AiCallRecord> mockRecords = Arrays.asList(
                new AiCallRecord(), // Mock AiCallRecord instances as needed
                new AiCallRecord(),
                new AiCallRecord()
        );
        when(aiCallRecordMapper.findAllByCondition(any(Condition.class))).thenReturn(mockRecords);
        // Act
        aiCallRecordService.getRecordResultByBizserial(bizSerials);
        // Assert
        verify(aiCallRecordMapper).findAllByCondition(any(Condition.class));
    }

    @Test
    void whenSaveAiCallRecord() {
        // 执行测试方法
        aiCallRecordService.save(aiCallRecordAdd, chatLogs);
        // 验证 AiCallRecord 是否保存
        verify(aiCallRecordMapper).save(aiCallRecordAdd);
        // 验证 AiCallChatLog 是否保存
        for (AiCallChatLog chatLog : chatLogs) {
            verify(aiCallChatLogMapper).save(chatLog);
        }
    }

    @Test
    void testQueryAiCallRecordByUid() {
        // Arrange
        String uid = "testUid";
        Date now = new Date();
        AiCallRecord record = new AiCallRecord();
        record.setUid(uid);
        record.setAnswerStatus(1);
        record.setOutboundObject("outboundObject");
        record.setCommunicationResult("communicationResult");
        record.setTransferType(1);
        record.setUserRelation("userRelation");
        record.setCreatedAt(now);
        List<AiCallRecord> records = new ArrayList<>();
        records.add(record);
        when(aiCallRecordMapper.findAllByCondition(any(Condition.class))).thenReturn(records);
        // Act
        List<AiCallRecordInputVo> result = aiCallRecordService.queryAiCallRecordByUid(uid);
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(record.getAnswerStatus(), result.get(0).getAnswerStatus());
        assertEquals(record.getOutboundObject(), result.get(0).getOutboundObject());
        assertEquals(record.getCommunicationResult(), result.get(0).getCommunicationResult());
        assertEquals(record.getTransferType(), result.get(0).getTransferType());
        assertEquals(record.getUserRelation(), result.get(0).getUserRelation());
        verify(aiCallRecordMapper, times(1)).findAllByCondition(any(Condition.class));
    }

    @Test
    public void testGetAiCallCircuitPrefixCnt_whenCacheIsHit() {
        // Arrange
        String cacheValue = "{\"123\":10, \"456\":20}";
        when(configs.getAiCallCntInputSwitch()).thenReturn(SwitchEnum.ON.name());
        when(redisClient.getRedisOps().opsForValue().get(RedisConstants.INPUT_AI_CALL_RECORD_PHONE_CIRCUIT_PREFIX_CNT)).thenReturn(cacheValue);
        // Act
        Map<String, Long> result = aiCallRecordService.getAiCallCircuitPrefixCnt();
        // Assert
        assertEquals(2, result.size());
        assertEquals(Long.valueOf(10), result.get("123"));
        assertEquals(Long.valueOf(20), result.get("456"));
        verify(redisClient.getRedisOps().opsForValue(), never()).set(anyString(), anyString(), anyLong(), any(TimeUnit.class));
    }

    @Test
    public void testGetAiCallCircuitPrefixCnt_whenCacheMiss() {
        // Arrange
        when(configs.getAiCallCntInputSwitch()).thenReturn(SwitchEnum.ON.name());
        when(redisClient.getRedisOps().opsForValue().get(RedisConstants.INPUT_AI_CALL_RECORD_PHONE_CIRCUIT_PREFIX_CNT)).thenReturn(null);
        Map<String, Long> expectedMap = new HashMap<>();
        expectedMap.put("123", 1L);
        expectedMap.put("456", 2L);
        when(aiCallRecordService.getTotalCallCnt()).thenReturn(expectedMap);
        when(configs.getAiCallCntInputRedisTimeout()).thenReturn(60L);
        // Act
        Map<String, Long> result = aiCallRecordService.getAiCallCircuitPrefixCnt();
        // Assert
        assertEquals(2, result.size());
        assertEquals(Long.valueOf(1), result.get("123"));
        assertEquals(Long.valueOf(2), result.get("456"));
        verify(redisClient.getRedisOps().opsForValue()).set(eq(RedisConstants.INPUT_AI_CALL_RECORD_PHONE_CIRCUIT_PREFIX_CNT), anyString(), eq(60L), eq(TimeUnit.SECONDS));
    }

    @Test
    public void testGetAiCallCircuitPrefixCnt_whenSwitchIsOff() {
        // Arrange
        when(configs.getAiCallCntInputSwitch()).thenReturn(SwitchEnum.OFF.name());
        // Act
        Map<String, Long> result = aiCallRecordService.getAiCallCircuitPrefixCnt();
        // Assert
        // Here we assume that getTotalCallCnt returns a predefined expectedMap when switch is off
        Map<String, Long> expectedMap = new HashMap<>();
        expectedMap.put("123", 1L);
        expectedMap.put("456", 2L);
        assertEquals(expectedMap, result);
        verify(redisClient.getRedisOps().opsForValue(), never()).get(anyString());
        verify(redisClient.getRedisOps().opsForValue(), never()).set(anyString(), anyString(), anyLong(), any(TimeUnit.class));
    }
}


