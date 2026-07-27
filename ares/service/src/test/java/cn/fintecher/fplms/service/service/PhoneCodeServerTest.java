package cn.fintecher.fplms.service.service;

import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.common.enums.State;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.PhoneCode;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.PhoneCodeModel;
import cn.fintecher.fplms.service.model.request.PhoneCodeRequest;
import cn.fintecher.fplms.service.model.response.PhoneCodesResponse;
import cn.fintecher.fplms.service.model.result.ResEntity;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PhoneCodeServerTest {

    @Mock
    private PhoneCodeRepository mockPhoneCodeRepository;
    @Mock
    private DistributedLock mockDistributedLock;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private MsgNoticeService mockMsgNoticeService;
    @Mock
    private RedisTemplate<String, Object> mockJacksonObjectRedisTemplate;
    @Mock
    private Configs mockConfigs;
    @Mock
    private ModelMapper mockModelMapper;
    @Mock
    private CaseInfoRecordExtRepository mockCaseInfoRecordExtRepository;
    @Mock
    private RecordExtendPendingRepository mockRecordExtendPendingRepository;

    @InjectMocks
    private PhoneCodeServer phoneCodeServerUnderTest;

    @Test
    public void testPhoneCodesList() {
        // Setup
        final List<PhoneCodesResponse> expectedResult = Arrays.asList(PhoneCodesResponse.builder()
                .phoneCode("phoneCode")
                .phoneCodeParaphrase("phoneCodeParaphrase")
                .build());

        // Configure PhoneCodeRepository.findAll(...).
        final PhoneCode phoneCode = new PhoneCode();
        phoneCode.setId(0L);
        phoneCode.setTelephoneCode("phoneCode");
        phoneCode.setPhoneCodeParaphrase("phoneCodeParaphrase");
        phoneCode.setIsCanContactSelf(State.YES);
        phoneCode.setPtpStatus(State.YES);
        final Iterable<PhoneCode> phoneCodes = Arrays.asList(phoneCode);
        when(mockPhoneCodeRepository.findAll(any(Predicate.class))).thenReturn(phoneCodes);

        // Run the test
        final List<PhoneCodesResponse> result = phoneCodeServerUnderTest.phoneCodesList(Arrays.asList("value"));

    }

    @Test
    public void testPhoneCodesList_PhoneCodeRepositoryReturnsNoItems() {
        // Setup
        when(mockPhoneCodeRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        final List<PhoneCodesResponse> result = phoneCodeServerUnderTest.phoneCodesList(Arrays.asList("value"));

    }

    @Test
    public void testSaveCaseInfoExtend() {
        // Setup
        // Configure CaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc(...).
        final PlcCaseInfoRecordExt plcCaseInfoRecordExt = new PlcCaseInfoRecordExt();
        plcCaseInfoRecordExt.setCaseNumber("caseNumber");
        plcCaseInfoRecordExt.setPtpCode("phoneCode");
        plcCaseInfoRecordExt.setPtpUpdateAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setCaseInfoRecordId(0L);
        plcCaseInfoRecordExt.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setCaseRemark("caseRemark");
        when(mockCaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc("caseNumber"))
                .thenReturn(plcCaseInfoRecordExt);

        // Run the test
        phoneCodeServerUnderTest.saveCaseInfoExtend("caseNumber", "phoneCode",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0L);


    }

    @Test
    public void testSaveCaseInfoExtend_CaseInfoRecordExtRepositoryFindFirstByCaseNumberOrderByCreatedAtDescReturnsNull() {
        // Setup
        when(mockCaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc("caseNumber")).thenReturn(null);

        // Run the test
        phoneCodeServerUnderTest.saveCaseInfoExtend("caseNumber", "phoneCode",
                new Date(), 0L);


    }

    @Test
    public void testGetUpdatePhoneCodeRedisKey() {
        phoneCodeServerUnderTest.getUpdatePhoneCodeRedisKey("caseNumber");
    }

    @Test
    public void testSaveCaseInfoExtendByMq() {
        // Setup
        // Configure PhoneCodeRepository.queryPhoneCodeByStatus(...).
        final PhoneCode phoneCode = new PhoneCode();
        phoneCode.setId(0L);
        phoneCode.setTelephoneCode("phoneCode");
        phoneCode.setPhoneCodeParaphrase("phoneCodeParaphrase");
        phoneCode.setIsCanContactSelf(State.YES);
        phoneCode.setPtpStatus(State.YES);
//        when(mockPhoneCodeRepository.queryPhoneCodeByStatus("phoneCode")).thenReturn(phoneCode);

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setPhoneCode("phoneCode");
        caseInfo.setCustomerName("customerName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        when(mockCaseInfoRepository.findByUid("uid")).thenReturn(caseInfo);

        // Configure CaseInfoRecordRepository.queryByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setPhoneCode("phoneCode");
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo1);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
//        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(caseInfoRecord);

        // Configure CaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc(...).
        final PlcCaseInfoRecordExt plcCaseInfoRecordExt = new PlcCaseInfoRecordExt();
        plcCaseInfoRecordExt.setCaseNumber("caseNumber");
        plcCaseInfoRecordExt.setPtpCode("phoneCode");
        plcCaseInfoRecordExt.setPtpUpdateAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setCaseInfoRecordId(0L);
        plcCaseInfoRecordExt.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setCaseRemark("caseRemark");
//        when(mockCaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc("caseNumber"))
//                .thenReturn(plcCaseInfoRecordExt);
        // Run the test
        phoneCodeServerUnderTest.saveCaseInfoExtendByMq("uid", "phoneCode",
                new Date());


    }

    @Test
    public void testSaveCaseInfoExtendByMq_PhoneCodeRepositoryReturnsNull() {
        // Setup
        when(mockPhoneCodeRepository.queryPhoneCodeByStatus("phoneCode")).thenReturn(null);

        // Run the test
        phoneCodeServerUnderTest.saveCaseInfoExtendByMq("uid", "phoneCode",
                new Date());

    }

    @Test
    public void testSaveCaseInfoExtendByMq_CaseInfoRepositoryFindByUidReturnsNull() {
        // Setup
        // Configure PhoneCodeRepository.queryPhoneCodeByStatus(...).
        final PhoneCode phoneCode = new PhoneCode();
        phoneCode.setId(0L);
        phoneCode.setTelephoneCode("phoneCode");
        phoneCode.setPhoneCodeParaphrase("phoneCodeParaphrase");
        phoneCode.setIsCanContactSelf(State.YES);
        phoneCode.setPtpStatus(State.YES);
        when(mockPhoneCodeRepository.queryPhoneCodeByStatus("phoneCode")).thenReturn(phoneCode);

        CaseInfo caseInfo = new CaseInfo();
        when(mockCaseInfoRepository.findByUid("uid")).thenReturn(caseInfo);

        // Run the test
        phoneCodeServerUnderTest.saveCaseInfoExtendByMq("uid", "phoneCode",
                new Date());

    }

    @Test
    public void testSaveCaseInfoExtendByMq_CaseInfoRecordRepositoryReturnsNull() {
        // Setup
        // Configure PhoneCodeRepository.queryPhoneCodeByStatus(...).
        final PhoneCode phoneCode = new PhoneCode();
        phoneCode.setId(0L);
        phoneCode.setTelephoneCode("phoneCode");
        phoneCode.setPhoneCodeParaphrase("phoneCodeParaphrase");
        phoneCode.setIsCanContactSelf(State.YES);
        phoneCode.setPtpStatus(State.YES);
//        when(mockPhoneCodeRepository.queryPhoneCodeByStatus("phoneCode")).thenReturn(phoneCode);

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setPhoneCode("phoneCode");
        caseInfo.setCustomerName("customerName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        when(mockCaseInfoRepository.findByUid("uid")).thenReturn(caseInfo);

//        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(null);

        // Configure CaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc(...).
        final PlcCaseInfoRecordExt plcCaseInfoRecordExt = new PlcCaseInfoRecordExt();
        plcCaseInfoRecordExt.setCaseNumber("caseNumber");
        plcCaseInfoRecordExt.setPtpCode("phoneCode");
        plcCaseInfoRecordExt.setPtpUpdateAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setCaseInfoRecordId(0L);
        plcCaseInfoRecordExt.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setCaseRemark("caseRemark");
//        when(mockCaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc("caseNumber"))
//                .thenReturn(plcCaseInfoRecordExt);

        // Run the test
        phoneCodeServerUnderTest.saveCaseInfoExtendByMq("uid", "phoneCode",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());


    }

    @Test
    public void testSaveCaseInfoExtendByMq_CaseInfoRecordExtRepositoryFindFirstByCaseNumberOrderByCreatedAtDescReturnsNull() {
        // Setup
        // Configure PhoneCodeRepository.queryPhoneCodeByStatus(...).
        final PhoneCode phoneCode = new PhoneCode();
        phoneCode.setId(0L);
        phoneCode.setTelephoneCode("phoneCode");
        phoneCode.setPhoneCodeParaphrase("phoneCodeParaphrase");
        phoneCode.setIsCanContactSelf(State.YES);
        phoneCode.setPtpStatus(State.YES);
//        when(mockPhoneCodeRepository.queryPhoneCodeByStatus("phoneCode")).thenReturn(phoneCode);

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setPhoneCode("phoneCode");
        caseInfo.setCustomerName("customerName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        when(mockCaseInfoRepository.findByUid("uid")).thenReturn(caseInfo);

        // Configure CaseInfoRecordRepository.queryByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setPhoneCode("phoneCode");
        caseInfo1.setCustomerName("customerName");
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo1);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
//        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(caseInfoRecord);

//        when(mockCaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc("caseNumber")).thenReturn(null);

        // Run the test
        phoneCodeServerUnderTest.saveCaseInfoExtendByMq("uid", "phoneCode",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());


    }

    @Test
    public void testSaveMsgNotice() {
        // Setup
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setPhoneCode("phoneCode");
        caseInfo.setCustomerName("customerName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setAssistCollectorId(0L);

        // Run the test
        phoneCodeServerUnderTest.saveMsgNotice(caseInfoRecord,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());


    }

    @Test
    public void testBulidMsgNotice() {
        // Setup
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setPhoneCode("phoneCode");
        caseInfo.setCustomerName("customerName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setAssistCollectorId(0L);

        final MsgNotice expectedResult = new MsgNotice();
        expectedResult.setUid("uid");
        expectedResult.setNoticeType(MsgNoticeType.TASK);
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setCustomerName("customerName");
        expectedResult.setMsgType(NoticeMsgType.APPROVE);
        expectedResult.setMsgName(NoticeMsgName.PAUSE_CASE);
        expectedResult.setMsgContent("msgContent");
        expectedResult.setUserId(0L);
        expectedResult.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Run the test
        final MsgNotice result = phoneCodeServerUnderTest.bulidMsgNotice(caseInfoRecord,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

    }

    @Test
    public void testMatchCaseInfoRecord() {
        // Setup
        when(mockConfigs.getPhoneCodeMaxNum()).thenReturn(0);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

        // Configure RecordExtendPendingRepository.queryCaseNumberByLimit(...).
        final PlcRecordExtendPending plcRecordExtendPending = new PlcRecordExtendPending();
        plcRecordExtendPending.setId(0L);
        plcRecordExtendPending.setCaseNumber("caseNumber");
        plcRecordExtendPending.setType("PTP");
        plcRecordExtendPending.setCaseParam("{}");
        plcRecordExtendPending.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PlcRecordExtendPending> plcRecordExtendPendings = Arrays.asList(plcRecordExtendPending);
        when(mockRecordExtendPendingRepository.queryCaseNumberByLimit(0)).thenReturn(plcRecordExtendPendings);

        // Configure RecordExtendPendingRepository.queryCaseNumberById(...).
        final PlcRecordExtendPending plcRecordExtendPending1 = new PlcRecordExtendPending();
        plcRecordExtendPending1.setId(0L);
        plcRecordExtendPending1.setCaseNumber("caseNumber");
        plcRecordExtendPending1.setType("PTP");
        plcRecordExtendPending1.setCaseParam("{}");
        plcRecordExtendPending1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PlcRecordExtendPending> plcRecordExtendPendings1 = Arrays.asList(plcRecordExtendPending1);
//        when(mockRecordExtendPendingRepository.queryCaseNumberById(anyLong(), anyInt())).thenReturn(plcRecordExtendPendings1);

        // Configure CaseInfoRecordRepository.queryByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setPhoneCode("phoneCode");
        caseInfo.setCustomerName("customerName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
//        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(caseInfoRecord);

        // Configure CaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc(...).
        final PlcCaseInfoRecordExt plcCaseInfoRecordExt = new PlcCaseInfoRecordExt();
        plcCaseInfoRecordExt.setCaseNumber("caseNumber");
        plcCaseInfoRecordExt.setPtpCode("phoneCode");
        plcCaseInfoRecordExt.setPtpUpdateAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setCaseInfoRecordId(0L);
        plcCaseInfoRecordExt.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setCaseRemark("caseRemark");
//        when(mockCaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc("caseNumber"))
//                .thenReturn(plcCaseInfoRecordExt);

        // Run the test
        phoneCodeServerUnderTest.matchCaseInfoRecord();


    }

    @Test
    public void testMatchCaseInfoRecord_RecordExtendPendingRepositoryQueryCaseNumberByLimitReturnsNoItems() {
        // Setup
        when(mockConfigs.getPhoneCodeMaxNum()).thenReturn(0);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mockRecordExtendPendingRepository.queryCaseNumberByLimit(0)).thenReturn(Collections.emptyList());

        // Configure CaseInfoRecordRepository.queryByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setPhoneCode("phoneCode");
        caseInfo.setCustomerName("customerName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
//        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(caseInfoRecord);

        // Configure CaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc(...).
        final PlcCaseInfoRecordExt plcCaseInfoRecordExt = new PlcCaseInfoRecordExt();
        plcCaseInfoRecordExt.setCaseNumber("caseNumber");
        plcCaseInfoRecordExt.setPtpCode("phoneCode");
        plcCaseInfoRecordExt.setPtpUpdateAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setCaseInfoRecordId(0L);
        plcCaseInfoRecordExt.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setCaseRemark("caseRemark");
//        when(mockCaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc("caseNumber"))
//                .thenReturn(plcCaseInfoRecordExt);

        // Run the test
        phoneCodeServerUnderTest.matchCaseInfoRecord();


    }

    @Test
    public void testMatchCaseInfoRecord_RecordExtendPendingRepositoryQueryCaseNumberByIdReturnsNoItems() {
        // Setup
        when(mockConfigs.getPhoneCodeMaxNum()).thenReturn(0);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);
//        when(mockRecordExtendPendingRepository.queryCaseNumberById(0L, 0)).thenReturn(Collections.emptyList());

        // Configure CaseInfoRecordRepository.queryByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setPhoneCode("phoneCode");
        caseInfo.setCustomerName("customerName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
//        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(caseInfoRecord);

        // Configure CaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc(...).
        final PlcCaseInfoRecordExt plcCaseInfoRecordExt = new PlcCaseInfoRecordExt();
        plcCaseInfoRecordExt.setCaseNumber("caseNumber");
        plcCaseInfoRecordExt.setPtpCode("phoneCode");
        plcCaseInfoRecordExt.setPtpUpdateAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setCaseInfoRecordId(0L);
        plcCaseInfoRecordExt.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCaseInfoRecordExt.setCaseRemark("caseRemark");
//        when(mockCaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc("caseNumber"))
//                .thenReturn(plcCaseInfoRecordExt);

        // Run the test
        phoneCodeServerUnderTest.matchCaseInfoRecord();


    }

    @Test
    public void testMatchCaseInfoRecord_CaseInfoRecordRepositoryReturnsNull() {
        // Setup
        when(mockConfigs.getPhoneCodeMaxNum()).thenReturn(0);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

        // Configure RecordExtendPendingRepository.queryCaseNumberByLimit(...).
        final PlcRecordExtendPending plcRecordExtendPending = new PlcRecordExtendPending();
        plcRecordExtendPending.setId(0L);
        plcRecordExtendPending.setCaseNumber("caseNumber");
        plcRecordExtendPending.setType("PTP");
        plcRecordExtendPending.setCaseParam("{}");
        plcRecordExtendPending.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PlcRecordExtendPending> plcRecordExtendPendings = Arrays.asList(plcRecordExtendPending);
        when(mockRecordExtendPendingRepository.queryCaseNumberByLimit(0)).thenReturn(plcRecordExtendPendings);

//        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(null);

        // Run the test
        phoneCodeServerUnderTest.matchCaseInfoRecord();

    }

    @Test
    public void testMatchCaseInfoRecord_CaseInfoRecordExtRepositoryFindFirstByCaseNumberOrderByCreatedAtDescReturnsNull() {
        // Setup
        when(mockConfigs.getPhoneCodeMaxNum()).thenReturn(0);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

        // Configure RecordExtendPendingRepository.queryCaseNumberByLimit(...).
        final PlcRecordExtendPending plcRecordExtendPending = new PlcRecordExtendPending();
        plcRecordExtendPending.setId(0L);
        plcRecordExtendPending.setCaseNumber("caseNumber");
        plcRecordExtendPending.setType("PTP");
        plcRecordExtendPending.setCaseParam("{}");
        plcRecordExtendPending.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PlcRecordExtendPending> plcRecordExtendPendings = Arrays.asList(plcRecordExtendPending);
        when(mockRecordExtendPendingRepository.queryCaseNumberByLimit(0)).thenReturn(plcRecordExtendPendings);

        // Configure CaseInfoRecordRepository.queryByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setPhoneCode("phoneCode");
        caseInfo.setCustomerName("customerName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
//        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(caseInfoRecord);

//        when(mockCaseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc("caseNumber")).thenReturn(null);

        // Run the test
        phoneCodeServerUnderTest.matchCaseInfoRecord();


    }

    @Test
    public void testBuildMsgNotice() {
        // Setup
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setLatelyFollowupTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setPhoneCode("phoneCode");
        caseInfo.setCustomerName("customerName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setAssistCollectorId(0L);

        final MsgNotice msgNotice = new MsgNotice();
        msgNotice.setUid("uid");
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCaseNumber("caseNumber");
        msgNotice.setCustomerName("customerName");
        msgNotice.setMsgType(NoticeMsgType.APPROVE);
        msgNotice.setMsgName(NoticeMsgName.PAUSE_CASE);
        msgNotice.setMsgContent("msgContent");
        msgNotice.setUserId(0L);
        msgNotice.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<MsgNotice> expectedResult = Arrays.asList(msgNotice);

        // Run the test
        final List<MsgNotice> result = phoneCodeServerUnderTest.buildMsgNotice(caseInfoRecord,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

    }

    @Test
    public void testGetPhoneCodeList() {
        // Setup
        final PhoneCodeRequest phoneCodeRequest = new PhoneCodeRequest();
        phoneCodeRequest.setId(0L);
        phoneCodeRequest.setTelephoneCode("telephoneCode");
        phoneCodeRequest.setPhoneCodeParaphrase("phoneCodeParaphrase");
        phoneCodeRequest.setActionCode("actionCode");
        phoneCodeRequest.setCaseNumber("caseNumber");

        // Configure PhoneCodeRepository.findAll(...).
        final PhoneCode phoneCode = new PhoneCode();
        phoneCode.setId(0L);
        phoneCode.setTelephoneCode("phoneCode");
        phoneCode.setPhoneCodeParaphrase("phoneCodeParaphrase");
        phoneCode.setIsCanContactSelf(State.YES);
        phoneCode.setPtpStatus(State.YES);
        final Iterable<PhoneCode> phoneCodes = Arrays.asList(phoneCode);
//        when(mockPhoneCodeRepository.findAll(new BooleanBuilder(null),
//                new Sort(Sort.Direction.ASC, "priority"))).thenReturn(phoneCodes);

        // Configure ModelMapper.map(...).
        final PhoneCodeModel phoneCodeModel = new PhoneCodeModel();
        phoneCodeModel.setId(0L);
        phoneCodeModel.setTelephoneCode("telephoneCode");
        phoneCodeModel.setPhoneCodeParaphrase("phoneCodeParaphrase");
        phoneCodeModel.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        phoneCodeModel.setSystemTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<PhoneCodeModel> phoneCodeModels = Arrays.asList(phoneCodeModel);
        final PhoneCode phoneCode1 = new PhoneCode();
        phoneCode1.setId(0L);
        phoneCode1.setTelephoneCode("phoneCode");
        phoneCode1.setPhoneCodeParaphrase("phoneCodeParaphrase");
        phoneCode1.setIsCanContactSelf(State.YES);
        phoneCode1.setPtpStatus(State.YES);
        final List<PhoneCode> source = Arrays.asList(phoneCode1);
//        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(phoneCodeModels);

//        when(mockCaseInfoRecordRepository.exists(any(Predicate.class))).thenReturn(false);

        // Run the test
        final ResEntity result = phoneCodeServerUnderTest.getPhoneCodeList(phoneCodeRequest);

    }

    @Test
    public void testGetPhoneCodeList_PhoneCodeRepositoryReturnsNoItems() {
        // Setup
        final PhoneCodeRequest phoneCodeRequest = new PhoneCodeRequest();
        phoneCodeRequest.setId(0L);
        phoneCodeRequest.setTelephoneCode("telephoneCode");
        phoneCodeRequest.setPhoneCodeParaphrase("phoneCodeParaphrase");
        phoneCodeRequest.setActionCode("actionCode");
        phoneCodeRequest.setCaseNumber("caseNumber");

//        when(mockPhoneCodeRepository.findAll(new BooleanBuilder(null),
//                new Sort(Sort.Direction.ASC, "priority"))).thenReturn(Collections.emptyList());

        // Run the test
        final ResEntity result = phoneCodeServerUnderTest.getPhoneCodeList(phoneCodeRequest);

    }

    @Test
    public void testGetPhoneCodeList_ModelMapperReturnsNoItems() {
        // Setup
        final PhoneCodeRequest phoneCodeRequest = new PhoneCodeRequest();
        phoneCodeRequest.setId(0L);
        phoneCodeRequest.setTelephoneCode("telephoneCode");
        phoneCodeRequest.setPhoneCodeParaphrase("phoneCodeParaphrase");
        phoneCodeRequest.setActionCode("actionCode");
        phoneCodeRequest.setCaseNumber("caseNumber");

        // Configure PhoneCodeRepository.findAll(...).
        final PhoneCode phoneCode = new PhoneCode();
        phoneCode.setId(0L);
        phoneCode.setTelephoneCode("phoneCode");
        phoneCode.setPhoneCodeParaphrase("phoneCodeParaphrase");
        phoneCode.setIsCanContactSelf(State.YES);
        phoneCode.setPtpStatus(State.YES);
        final Iterable<PhoneCode> phoneCodes = Arrays.asList(phoneCode);
//        when(mockPhoneCodeRepository.findAll(new BooleanBuilder(null),
//                new Sort(Sort.Direction.ASC, "priority"))).thenReturn(phoneCodes);

        // Configure ModelMapper.map(...).
        final PhoneCode phoneCode1 = new PhoneCode();
        phoneCode1.setId(0L);
        phoneCode1.setTelephoneCode("phoneCode");
        phoneCode1.setPhoneCodeParaphrase("phoneCodeParaphrase");
        phoneCode1.setIsCanContactSelf(State.YES);
        phoneCode1.setPtpStatus(State.YES);
        final List<PhoneCode> source = Arrays.asList(phoneCode1);
//        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(Collections.emptyList());

//        when(mockCaseInfoRecordRepository.exists(any(Predicate.class))).thenReturn(false);

        // Run the test
        final ResEntity result = phoneCodeServerUnderTest.getPhoneCodeList(phoneCodeRequest);

    }
}
