package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.CollectionCoreFeignClient;
import cn.fintecher.fplms.service.feign.KnowledgebaseClient;
import cn.fintecher.fplms.service.model.request.AiCallRecordOutRequest;
import cn.fintecher.fplms.service.model.request.AiCallRecordRequest;
import cn.fintecher.fplms.service.model.response.AiCallRecordOutResponse;
import cn.fintecher.fplms.service.model.response.AiCallRecordResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import feign.Response;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mock.web.MockHttpServletResponse;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.LinkedHashMap;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CollectionHistoryServiceTest {

    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private CollectionCoreFeignClient mockCollectionCoreFeignClient;
    @Mock
    private Configs mockConfigs;
    @Mock
    private KnowledgebaseClient mockKnowledgebaseClient;

    @InjectMocks
    private CollectionHistoryService collectionHistoryServiceUnderTest;

    @Test
    public void testGetAiCallRecord() {
        // Setup
        final AiCallRecordRequest aiCallRecordRequest = new AiCallRecordRequest();
        aiCallRecordRequest.setCurrentPage(0L);
        aiCallRecordRequest.setPageSize(0L);
        aiCallRecordRequest.setCollectionStartAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        aiCallRecordRequest.setCollectionEndAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        aiCallRecordRequest.setCustNo("custNo");
        aiCallRecordRequest.setCollectionStatus("collectionStatus");

        final AiCallRecordResponse expectedResult = new AiCallRecordResponse();
        expectedResult.setRecordTotalCount(0L);
        expectedResult.setPageSize(0L);
        final AiCallRecordResponse.Info info = new AiCallRecordResponse.Info();
        info.setCollectionType("语音");
        info.setCollectionStatus("collectionStatus");
        info.setCollectionAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        info.setContactsTelphone("contactsTelphone");
        info.setTag("customTag");
        info.setSourceName("channelName");
        info.setBizSerial("bizSerial");
        info.setIsPlay(false);
        info.setCallSerial("callSerial");
        expectedResult.setInfoList(Arrays.asList(info));

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        when(mockCaseInfoRepository.findByCaseNumber("custNo")).thenReturn(caseInfo);

        // Configure CollectionCoreFeignClient.getAiCallRecord(...).
        final AiCallRecordOutRequest aiCallRecordOutRequest = new AiCallRecordOutRequest();
        aiCallRecordOutRequest.setUid("uid");
        aiCallRecordOutRequest.setCallBeginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        aiCallRecordOutRequest.setCallEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        aiCallRecordOutRequest.setCommunicationResult(Arrays.asList("value"));
        aiCallRecordOutRequest.setStatus(Arrays.asList("value"));
        aiCallRecordOutRequest.setPageNo(0L);
        aiCallRecordOutRequest.setPageSize(0L);
        aiCallRecordOutRequest.setSortCondition("code");
//        when(mockCollectionCoreFeignClient.getAiCallRecord(aiCallRecordOutRequest))
//                .thenReturn(new AiCallRecordOutResponse());

//        when(mockConfigs.getAiCallRecordAnswerStatus()).thenReturn(new LinkedHashMap<>());
//        when(mockConfigs.getAiCallRecordCommunicationResult()).thenReturn(new LinkedHashMap<>());

        // Run the test
        final AiCallRecordResponse result = collectionHistoryServiceUnderTest.getAiCallRecord(aiCallRecordRequest);

    }

}
