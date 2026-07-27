package cn.fintecher.fplms.service.service;

import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.model.request.AddCallRecordRequest;
import cn.fintecher.fplms.service.model.request.CallNoAnswerRequest;
import cn.fintecher.fplms.service.model.request.CallRecordListRequest;
import cn.fintecher.fplms.service.model.response.CallRecordListResponse;
import cn.fintecher.fplms.service.repository.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PlcCallNoAnswerServiceTest {

    @Mock
    private CallRecordService mockCallRecordService;
    @Mock
    private PlcCallNoAnswerRecordRepository mockPlcCallNoAnswerRecordRepository;
    @Mock
    private PlcCallRecordExtRepository mockPlcCallRecordExtRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private PersonalContactRepository mockPersonalContactRepository;
    @Mock
    private CaseFollowupRecordRepository mockCaseFollowupRecordRepository;
    @Mock
    private PlcCaseDaycallRepository mockPlcCaseDaycallRepository;
    @Mock
    private LoanInfoRepository mockLoanInfoRepository;
    @Mock
    private PlcCallRecordServer mockPlcCallRecordServer;
    @Mock
    private MsgNoticeService mockMsgNoticeService;
    @Mock
    private MsgNoticeRepository mockMsgNoticeRepository;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private PlcCallRecordServer plcCallRecordServer;
    @Mock
    private PlcCallRecordExtendRepository plcCallRecordExtendRepository;
    @Mock
    private ConstantConfigRepository constantConfigRepository;

    @InjectMocks
    private PlcCallNoAnswerService plcCallNoAnswerServiceUnderTest;
    @Mock
    private DistributedLock distributedLock;
    @Mock
    private PlcCallRecordReposittory plcCallRecordReposittory;
    @Test
    public void testDealNoAnswerCallback() {
        // Setup
        final CallNoAnswerRequest request = new CallNoAnswerRequest();
        request.setConnId("connId");
        request.setCaseNumber("caseNumber");
        request.setContId(0L);
        request.setCallType(0);
        request.setAni("ani");
        request.setDnis("dnis");
        request.setUid("uid");

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
//        when(mockCaseInfoRepository.findByUid("uid")).thenReturn(caseInfo);

        // Configure PersonalContactRepository.findByCaseNumber(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setCustomerName("customerName");
        personalContact.setContName("contactName");
        personalContact.setContValue("contValue");
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
//        when(mockPersonalContactRepository.findByCaseNumber("caseNumber")).thenReturn(personalContacts);

        // Configure PlcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals(...).
        final PlcCallNoAnswerRecord plcCallNoAnswerRecord1 = new PlcCallNoAnswerRecord();
        plcCallNoAnswerRecord1.setCallId("callId");
        plcCallNoAnswerRecord1.setCaseNumber("caseNumber");
        plcCallNoAnswerRecord1.setUid("uid");
        plcCallNoAnswerRecord1.setAni("ani");
        plcCallNoAnswerRecord1.setDnis("dnis");
        plcCallNoAnswerRecord1.setConnId("connId");
        plcCallNoAnswerRecord1.setContactId(0L);
        plcCallNoAnswerRecord1.setContactName("contactName");
        plcCallNoAnswerRecord1.setCallType(0);
        plcCallNoAnswerRecord1.setRecallStatus((byte) 0b0);
        plcCallNoAnswerRecord1.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecord1.setRecallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PlcCallNoAnswerRecord> plcCallNoAnswerRecord = Optional.of(plcCallNoAnswerRecord1);
//        when(mockPlcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals("callId"))
//                .thenReturn(plcCallNoAnswerRecord);

        // Run the test
        plcCallNoAnswerServiceUnderTest.dealNoAnswerCallback(request);


    }

    @Test
    public void testDealNoAnswerCallback_PersonalContactRepositoryFindByCaseNumberReturnsNoItems() {
        // Setup
        final CallNoAnswerRequest request = new CallNoAnswerRequest();
        request.setConnId("connId");
        request.setCaseNumber("caseNumber");
        request.setContId(0L);
        request.setCallType(0);
        request.setAni("ani");
        request.setDnis("dnis");
        request.setUid("uid");

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
//        when(mockCaseInfoRepository.findByUid("uid")).thenReturn(caseInfo);

//        when(mockPersonalContactRepository.findByCaseNumber("caseNumber")).thenReturn(Collections.emptyList());

        // Configure PlcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals(...).
        final PlcCallNoAnswerRecord plcCallNoAnswerRecord1 = new PlcCallNoAnswerRecord();
        plcCallNoAnswerRecord1.setCallId("callId");
        plcCallNoAnswerRecord1.setCaseNumber("caseNumber");
        plcCallNoAnswerRecord1.setUid("uid");
        plcCallNoAnswerRecord1.setAni("ani");
        plcCallNoAnswerRecord1.setDnis("dnis");
        plcCallNoAnswerRecord1.setConnId("connId");
        plcCallNoAnswerRecord1.setContactId(0L);
        plcCallNoAnswerRecord1.setContactName("contactName");
        plcCallNoAnswerRecord1.setCallType(0);
        plcCallNoAnswerRecord1.setRecallStatus((byte) 0b0);
        plcCallNoAnswerRecord1.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecord1.setRecallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PlcCallNoAnswerRecord> plcCallNoAnswerRecord = Optional.of(plcCallNoAnswerRecord1);
//        when(mockPlcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals("callId"))
//                .thenReturn(plcCallNoAnswerRecord);

        // Run the test
        plcCallNoAnswerServiceUnderTest.dealNoAnswerCallback(request);


    }

    @Test
    public void testDealNoAnswerCallback_PlcCallNoAnswerRecordRepositoryFindPlcCallNoAnswerRecordByCallIdEqualsReturnsAbsent() {
        // Setup
        final CallNoAnswerRequest request = new CallNoAnswerRequest();
        request.setConnId("connId");
        request.setCaseNumber("caseNumber");
        request.setContId(0L);
        request.setCallType(0);
        request.setAni("ani");
        request.setDnis("dnis");
        request.setUid("uid");

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
//        when(mockCaseInfoRepository.findByUid("uid")).thenReturn(caseInfo);

        // Configure PersonalContactRepository.findByCaseNumber(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setCustomerName("customerName");
        personalContact.setContName("contactName");
        personalContact.setContValue("contValue");
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
//        when(mockPersonalContactRepository.findByCaseNumber("caseNumber")).thenReturn(personalContacts);

//        when(mockPlcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals("callId"))
//                .thenReturn(Optional.empty());

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setCustomerName("customerName");
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
//        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo1);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setCustomerName("customerName");
        personalContact1.setContName("contactName");
        personalContact1.setContValue("contValue");
        final Optional<PersonalContact> optional = Optional.of(personalContact1);
//        when(mockPersonalContactRepository.findById(0L)).thenReturn(optional);

        // Configure MsgNoticeService.getAdminMsg(...).
        final MsgNotice msgNotice = new MsgNotice();
        msgNotice.setId(0L);
        msgNotice.setUid("uid");
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCaseNumber("caseNumber");
        msgNotice.setCustomerName("customerName");
        msgNotice.setMsgType(NoticeMsgType.APPROVE);
        msgNotice.setMsgName(NoticeMsgName.PAUSE_CASE);
        msgNotice.setMsgContent("msgContent");
        msgNotice.setUserId(0L);
        msgNotice.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        msgNotice.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<MsgNotice> msgNotices = Arrays.asList(msgNotice);
        final MsgNotice msgNotice1 = new MsgNotice();
        msgNotice1.setId(0L);
        msgNotice1.setUid("uid");
        msgNotice1.setNoticeType(MsgNoticeType.TASK);
        msgNotice1.setCaseNumber("caseNumber");
        msgNotice1.setCustomerName("customerName");
        msgNotice1.setMsgType(NoticeMsgType.APPROVE);
        msgNotice1.setMsgName(NoticeMsgName.PAUSE_CASE);
        msgNotice1.setMsgContent("msgContent");
        msgNotice1.setUserId(0L);
        msgNotice1.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        msgNotice1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        when(mockMsgNoticeService.getAdminMsg(msgNotice1, 0L)).thenReturn(msgNotices);

        // Run the test
        plcCallNoAnswerServiceUnderTest.dealNoAnswerCallback(request);


    }

    @Test
    public void testDealNoAnswerCallback_PersonalContactRepositoryFindByIdReturnsAbsent() {
        // Setup
        final CallNoAnswerRequest request = new CallNoAnswerRequest();
        request.setConnId("connId");
        request.setCaseNumber("caseNumber");
        request.setContId(0L);
        request.setCallType(0);
        request.setAni("ani");
        request.setDnis("dnis");
        request.setUid("uid");

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
//        when(mockCaseInfoRepository.findByUid("uid")).thenReturn(caseInfo);

        // Configure PersonalContactRepository.findByCaseNumber(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setCustomerName("customerName");
        personalContact.setContName("contactName");
        personalContact.setContValue("contValue");
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
//        when(mockPersonalContactRepository.findByCaseNumber("caseNumber")).thenReturn(personalContacts);

//        when(mockPlcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals("callId"))
//                .thenReturn(Optional.empty());

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setCustomerName("customerName");
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
//        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo1);

//        when(mockPersonalContactRepository.findById(0L)).thenReturn(Optional.empty());

        // Configure MsgNoticeService.getAdminMsg(...).
        final MsgNotice msgNotice = new MsgNotice();
        msgNotice.setId(0L);
        msgNotice.setUid("uid");
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCaseNumber("caseNumber");
        msgNotice.setCustomerName("customerName");
        msgNotice.setMsgType(NoticeMsgType.APPROVE);
        msgNotice.setMsgName(NoticeMsgName.PAUSE_CASE);
        msgNotice.setMsgContent("msgContent");
        msgNotice.setUserId(0L);
        msgNotice.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        msgNotice.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<MsgNotice> msgNotices = Arrays.asList(msgNotice);
        final MsgNotice msgNotice1 = new MsgNotice();
        msgNotice1.setId(0L);
        msgNotice1.setUid("uid");
        msgNotice1.setNoticeType(MsgNoticeType.TASK);
        msgNotice1.setCaseNumber("caseNumber");
        msgNotice1.setCustomerName("customerName");
        msgNotice1.setMsgType(NoticeMsgType.APPROVE);
        msgNotice1.setMsgName(NoticeMsgName.PAUSE_CASE);
        msgNotice1.setMsgContent("msgContent");
        msgNotice1.setUserId(0L);
        msgNotice1.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        msgNotice1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        when(mockMsgNoticeService.getAdminMsg(msgNotice1, 0L)).thenReturn(msgNotices);

        // Run the test
        plcCallNoAnswerServiceUnderTest.dealNoAnswerCallback(request);


    }

    @Test
    public void testDealNoAnswerCallback_MsgNoticeServiceGetAdminMsgReturnsNoItems() {
        // Setup
        final CallNoAnswerRequest request = new CallNoAnswerRequest();
        request.setConnId("connId");
        request.setCaseNumber("caseNumber");
        request.setContId(0L);
        request.setCallType(0);
        request.setAni("ani");
        request.setDnis("dnis");
        request.setUid("uid");

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
//        when(mockCaseInfoRepository.findByUid("uid")).thenReturn(caseInfo);

        // Configure PersonalContactRepository.findByCaseNumber(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setCustomerName("customerName");
        personalContact.setContName("contactName");
        personalContact.setContValue("contValue");
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
//        when(mockPersonalContactRepository.findByCaseNumber("caseNumber")).thenReturn(personalContacts);

//        when(mockPlcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals("callId"))
//                .thenReturn(Optional.empty());

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfo1.setCustomerName("customerName");
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
//        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo1);

        // Configure PersonalContactRepository.findById(...).
        final PersonalContact personalContact1 = new PersonalContact();
        personalContact1.setId(0L);
        personalContact1.setCaseNumber("caseNumber");
        personalContact1.setCustomerName("customerName");
        personalContact1.setContName("contactName");
        personalContact1.setContValue("contValue");
        final Optional<PersonalContact> optional = Optional.of(personalContact1);
//        when(mockPersonalContactRepository.findById(0L)).thenReturn(optional);

        // Configure MsgNoticeService.getAdminMsg(...).
        final MsgNotice msgNotice = new MsgNotice();
        msgNotice.setId(0L);
        msgNotice.setUid("uid");
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCaseNumber("caseNumber");
        msgNotice.setCustomerName("customerName");
        msgNotice.setMsgType(NoticeMsgType.APPROVE);
        msgNotice.setMsgName(NoticeMsgName.PAUSE_CASE);
        msgNotice.setMsgContent("msgContent");
        msgNotice.setUserId(0L);
        msgNotice.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        msgNotice.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        when(mockMsgNoticeService.getAdminMsg(msgNotice, 0L)).thenReturn(Collections.emptyList());

        // Run the test
        plcCallNoAnswerServiceUnderTest.dealNoAnswerCallback(request);


    }

    @Test
    public void testQueryNoAnswerList() {
        // Setup
        final CallRecordListRequest request = new CallRecordListRequest();
        request.setCaseNumber("caseNumber");
        request.setUid("uid");
        request.setOrderNo("orderNo");
        request.setPageNumber(1L);
        request.setPageSize(10L);

        PlcCallNoAnswerRecordExt ext = new PlcCallNoAnswerRecordExt();
        ext.setCaseNumber("123");

        // Configure LoanInfoRepository.findByLoanNo(...).
        final LoanInfo loanInfo = new LoanInfo();
        loanInfo.setId(0L);
        loanInfo.setLoanNo("loanNo");
        loanInfo.setCaseNumber("caseNumber");
        loanInfo.setAccountNo("accountNo");
        loanInfo.setOverdueDays(0);
        final List<LoanInfo> loanInfos = Arrays.asList(loanInfo);
        when(mockLoanInfoRepository.findByLoanNo(anyString())).thenReturn(loanInfos);

        // Configure PlcCallRecordExtRepository.selectNoAnswerListByPage(...).
        final PlcCallNoAnswerRecordExt plcCallNoAnswerRecordExt = new PlcCallNoAnswerRecordExt();
        plcCallNoAnswerRecordExt.setCallId("callId");
        plcCallNoAnswerRecordExt.setCaseNumber("caseNumber");
        plcCallNoAnswerRecordExt.setUid("uid");
        plcCallNoAnswerRecordExt.setAni("ani");
        plcCallNoAnswerRecordExt.setDnis("dnis");
        plcCallNoAnswerRecordExt.setContactId(0L);
        plcCallNoAnswerRecordExt.setContactName("contactName");
        plcCallNoAnswerRecordExt.setCallType(0);
        plcCallNoAnswerRecordExt.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecordExt.setCustomerName("customerName");
        final Page<PlcCallNoAnswerRecordExt> plcCallNoAnswerRecordExts = new PageImpl<>(
                Arrays.asList(plcCallNoAnswerRecordExt));
        final CallRecordListRequest request1 = new CallRecordListRequest();
        request1.setCaseNumber("caseNumber");
        request1.setUid("uid");
        request1.setOrderNo("orderNo");
        request1.setPageNumber(1L);
        request1.setPageSize(10L);


        when(mockPlcCallRecordExtRepository.selectNoAnswerListByPageNew(any(CallRecordListRequest.class), anyString(),
                anyList(), any(Pageable.class),anyString(),anyList())).thenReturn(plcCallNoAnswerRecordExts);

        // Configure CaseInfoRecordRepository.findAllByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        caseInfo.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        final List<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);
//        when(mockCaseInfoRecordRepository.findAllByCaseNumber(Arrays.asList("value"))).thenReturn(caseInfoRecords);

        // Configure PlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setId(0L);
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        final List<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
//        when(mockPlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(Arrays.asList("value"),
//                "today")).thenReturn(plcCaseDaycalls);

        // Configure CaseFollowupRecordRepository.findByCallIdIn(...).
        final CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setCallId("callId");
        caseFollowupRecord.setCaseNumber("caseNumber");
        caseFollowupRecord.setTargetPhone("ani");
        caseFollowupRecord.setPhoneCode("HRWJT");
        caseFollowupRecord.setFollowAmount(0.0);
        caseFollowupRecord.setCheckTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setFollowContent("呼入未接听");
        caseFollowupRecord.setCheckAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorId(0L);
        caseFollowupRecord.setOperatorRealName("system");
        caseFollowupRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setCallType(0);
        final List<CaseFollowupRecord> caseFollowupRecords = Arrays.asList(caseFollowupRecord);
        when(mockCaseFollowupRecordRepository.findByCallIdIn(anyList())).thenReturn(caseFollowupRecords);
        UserModel userModel = new UserModel();
        List<String> caseNumbs = new ArrayList<>();
        caseNumbs.add("caseNumber");
//        when(plcCallRecordServer.findCaseNumberByRequest(anyString(),anyString(),anyString(),anyString())).thenReturn(caseNumbs);

        List<PlcCallRecordExt> exts = new ArrayList<>();
        when(plcCallRecordExtendRepository.findPlcCallRecordExtendCaseCallId(anyList())).thenReturn(exts);
        List<ConstantConfig> constantConfigs = new ArrayList<>();
        when(constantConfigRepository.findByParentParamCode("ibRouteCode")).thenReturn(constantConfigs);

        // Run the test
        final Page<CallRecordListResponse> result = plcCallNoAnswerServiceUnderTest.queryNoAnswerList(request,userModel);

    }

    @Test
    public void testQueryNoAnswerList_LoanInfoRepositoryReturnsNoItems() {
        // Setup
        final CallRecordListRequest request = new CallRecordListRequest();
        request.setCaseNumber("caseNumber");
        request.setUid("uid");
        request.setOrderNo("orderNo");
        request.setPageNumber(1L);
        request.setPageSize(10L);

        when(mockLoanInfoRepository.findByLoanNo("orderNo")).thenReturn(Collections.emptyList());
        UserModel userModel = new UserModel();
        // Run the test
        final Page<CallRecordListResponse> result = plcCallNoAnswerServiceUnderTest.queryNoAnswerList(request,userModel);

        // Verify the results
    }

    @Test
    public void testQueryNoAnswerList_PlcCallRecordExtRepositoryReturnsNoItems() {
        // Setup
        final CallRecordListRequest request = new CallRecordListRequest();
        request.setCaseNumber("caseNumber");
        request.setUid("uid");
        request.setOrderNo("orderNo");
        request.setPageNumber(1L);
        request.setPageSize(10L);

        // Configure LoanInfoRepository.findByLoanNo(...).
        final LoanInfo loanInfo = new LoanInfo();
        loanInfo.setId(0L);
        loanInfo.setLoanNo("loanNo");
        loanInfo.setCaseNumber("caseNumber");
        loanInfo.setAccountNo("accountNo");
        loanInfo.setOverdueDays(0);
        final List<LoanInfo> loanInfos = Arrays.asList(loanInfo);
        when(mockLoanInfoRepository.findByLoanNo("orderNo")).thenReturn(loanInfos);

        // Configure PlcCallRecordExtRepository.selectNoAnswerListByPage(...).
        final CallRecordListRequest request1 = new CallRecordListRequest();
        request1.setCaseNumber("caseNumber");
        request1.setUid("uid");
        request1.setOrderNo("orderNo");
        request1.setPageNumber(1L);
        request1.setPageSize(10L);
        when(mockPlcCallRecordExtRepository.selectNoAnswerListByPageNew(any(CallRecordListRequest.class), anyString(),
                anyList(), any(Pageable.class),anyString(),anyList())).thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure CaseInfoRecordRepository.findAllByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        caseInfo.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        final List<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);
//        when(mockCaseInfoRecordRepository.findAllByCaseNumber(Arrays.asList("value"))).thenReturn(caseInfoRecords);

        // Configure PlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setId(0L);
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        final List<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
//        when(mockPlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(Arrays.asList("value"),
//                "today")).thenReturn(plcCaseDaycalls);

        // Configure CaseFollowupRecordRepository.findByCallIdIn(...).
        final CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setCallId("callId");
        caseFollowupRecord.setCaseNumber("caseNumber");
        caseFollowupRecord.setTargetPhone("ani");
        caseFollowupRecord.setPhoneCode("HRWJT");
        caseFollowupRecord.setFollowAmount(0.0);
        caseFollowupRecord.setCheckTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setFollowContent("呼入未接听");
        caseFollowupRecord.setCheckAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorId(0L);
        caseFollowupRecord.setOperatorRealName("system");
        caseFollowupRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setCallType(0);
        final List<CaseFollowupRecord> caseFollowupRecords = Arrays.asList(caseFollowupRecord);
//        when(mockCaseFollowupRecordRepository.findByCallIdIn(Arrays.asList("value"))).thenReturn(caseFollowupRecords);
        UserModel userModel = new UserModel();
        List<String> caseNumbs = new ArrayList<>();
        caseNumbs.add("caseNumber");
//        when(plcCallRecordServer.findCaseNumberByRequest(anyString(),anyString(),anyString(),anyString())).thenReturn(caseNumbs);
        List<PlcCallRecordExt> exts = new ArrayList<>();
//        when(plcCallRecordExtendRepository.findPlcCallRecordExtendCaseCallId(anyList())).thenReturn(exts);
        List<ConstantConfig> constantConfigs = new ArrayList<>();
//        when(constantConfigRepository.findByParentParamCode("ibRouteCode")).thenReturn(constantConfigs);
        // Run the test
        final Page<CallRecordListResponse> result = plcCallNoAnswerServiceUnderTest.queryNoAnswerList(request,userModel);

    }

    @Test
    public void testQueryNoAnswerList_CaseInfoRecordRepositoryReturnsNoItems() {
        // Setup
        final CallRecordListRequest request = new CallRecordListRequest();
        request.setCaseNumber("caseNumber");
        request.setUid("uid");
        request.setOrderNo("orderNo");
        request.setPageNumber(1L);
        request.setPageSize(10L);

        // Configure LoanInfoRepository.findByLoanNo(...).
        final LoanInfo loanInfo = new LoanInfo();
        loanInfo.setId(0L);
        loanInfo.setLoanNo("loanNo");
        loanInfo.setCaseNumber("caseNumber");
        loanInfo.setAccountNo("accountNo");
        loanInfo.setOverdueDays(0);
        final List<LoanInfo> loanInfos = Arrays.asList(loanInfo);
        when(mockLoanInfoRepository.findByLoanNo("orderNo")).thenReturn(loanInfos);

        // Configure PlcCallRecordExtRepository.selectNoAnswerListByPage(...).
        final PlcCallNoAnswerRecordExt plcCallNoAnswerRecordExt = new PlcCallNoAnswerRecordExt();
        plcCallNoAnswerRecordExt.setCallId("callId");
        plcCallNoAnswerRecordExt.setCaseNumber("caseNumber");
        plcCallNoAnswerRecordExt.setUid("uid");
        plcCallNoAnswerRecordExt.setAni("ani");
        plcCallNoAnswerRecordExt.setDnis("dnis");
        plcCallNoAnswerRecordExt.setContactId(0L);
        plcCallNoAnswerRecordExt.setContactName("contactName");
        plcCallNoAnswerRecordExt.setCallType(0);
        plcCallNoAnswerRecordExt.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecordExt.setCustomerName("customerName");
        final Page<PlcCallNoAnswerRecordExt> plcCallNoAnswerRecordExts = new PageImpl<>(
                Arrays.asList(plcCallNoAnswerRecordExt));
        final CallRecordListRequest request1 = new CallRecordListRequest();
        request1.setCaseNumber("caseNumber");
        request1.setUid("uid");
        request1.setOrderNo("orderNo");
        request1.setPageNumber(0L);
        request1.setPageSize(0L);
        when(mockPlcCallRecordExtRepository.selectNoAnswerListByPageNew(any(CallRecordListRequest.class), anyString(),
                anyList(), any(Pageable.class),anyString(),anyList())).thenReturn(plcCallNoAnswerRecordExts);

//        when(mockCaseInfoRecordRepository.findAllByCaseNumber(Arrays.asList("value")))
//                .thenReturn(Collections.emptyList());

        // Configure PlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setId(0L);
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        final List<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
//        when(mockPlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(Arrays.asList("value"),
//                "today")).thenReturn(plcCaseDaycalls);

        // Configure CaseFollowupRecordRepository.findByCallIdIn(...).
        final CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setCallId("callId");
        caseFollowupRecord.setCaseNumber("caseNumber");
        caseFollowupRecord.setTargetPhone("ani");
        caseFollowupRecord.setPhoneCode("HRWJT");
        caseFollowupRecord.setFollowAmount(0.0);
        caseFollowupRecord.setCheckTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setFollowContent("呼入未接听");
        caseFollowupRecord.setCheckAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorId(0L);
        caseFollowupRecord.setOperatorRealName("system");
        caseFollowupRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setCallType(0);
        final List<CaseFollowupRecord> caseFollowupRecords = Arrays.asList(caseFollowupRecord);
//        when(mockCaseFollowupRecordRepository.findByCallIdIn(Arrays.asList("value"))).thenReturn(caseFollowupRecords);
        UserModel userModel = new UserModel();

        List<String> caseNumbs = new ArrayList<>();
        caseNumbs.add("caseNumber");
//        when(plcCallRecordServer.findCaseNumberByRequest(anyString(),anyString(),anyString(),anyString())).thenReturn(caseNumbs);

        List<PlcCallRecordExt> exts = new ArrayList<>();
        when(plcCallRecordExtendRepository.findPlcCallRecordExtendCaseCallId(anyList())).thenReturn(exts);
        List<ConstantConfig> constantConfigs = new ArrayList<>();
        when(constantConfigRepository.findByParentParamCode("ibRouteCode")).thenReturn(constantConfigs);

        // Run the test
        final Page<CallRecordListResponse> result = plcCallNoAnswerServiceUnderTest.queryNoAnswerList(request,userModel);

    }

    @Test
    public void testQueryNoAnswerList_PlcCaseDaycallRepositoryReturnsNoItems() {
        // Setup
        final CallRecordListRequest request = new CallRecordListRequest();
        request.setCaseNumber("caseNumber");
        request.setUid("uid");
        request.setOrderNo("orderNo");
        request.setPageNumber(1L);
        request.setPageSize(10L);

        // Configure LoanInfoRepository.findByLoanNo(...).
        final LoanInfo loanInfo = new LoanInfo();
        loanInfo.setId(0L);
        loanInfo.setLoanNo("loanNo");
        loanInfo.setCaseNumber("caseNumber");
        loanInfo.setAccountNo("accountNo");
        loanInfo.setOverdueDays(0);
        final List<LoanInfo> loanInfos = Arrays.asList(loanInfo);
        when(mockLoanInfoRepository.findByLoanNo("orderNo")).thenReturn(loanInfos);

        // Configure PlcCallRecordExtRepository.selectNoAnswerListByPage(...).
        final PlcCallNoAnswerRecordExt plcCallNoAnswerRecordExt = new PlcCallNoAnswerRecordExt();
        plcCallNoAnswerRecordExt.setCallId("callId");
        plcCallNoAnswerRecordExt.setCaseNumber("caseNumber");
        plcCallNoAnswerRecordExt.setUid("uid");
        plcCallNoAnswerRecordExt.setAni("ani");
        plcCallNoAnswerRecordExt.setDnis("dnis");
        plcCallNoAnswerRecordExt.setContactId(0L);
        plcCallNoAnswerRecordExt.setContactName("contactName");
        plcCallNoAnswerRecordExt.setCallType(0);
        plcCallNoAnswerRecordExt.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecordExt.setCustomerName("customerName");
        final Page<PlcCallNoAnswerRecordExt> plcCallNoAnswerRecordExts = new PageImpl<>(
                Arrays.asList(plcCallNoAnswerRecordExt));
        final CallRecordListRequest request1 = new CallRecordListRequest();
        request1.setCaseNumber("caseNumber");
        request1.setUid("uid");
        request1.setOrderNo("orderNo");
        request1.setPageNumber(0L);
        request1.setPageSize(0L);
        when(mockPlcCallRecordExtRepository.selectNoAnswerListByPageNew(any(CallRecordListRequest.class), anyString(),
                anyList(), any(Pageable.class),anyString(),anyList())).thenReturn(plcCallNoAnswerRecordExts);

        // Configure CaseInfoRecordRepository.findAllByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        caseInfo.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        final List<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);
//        when(mockCaseInfoRecordRepository.findAllByCaseNumber(Arrays.asList("value"))).thenReturn(caseInfoRecords);

//        when(mockPlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(Arrays.asList("value"),
//                "today")).thenReturn(Collections.emptyList());

        // Configure CaseFollowupRecordRepository.findByCallIdIn(...).
        final CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setCallId("callId");
        caseFollowupRecord.setCaseNumber("caseNumber");
        caseFollowupRecord.setTargetPhone("ani");
        caseFollowupRecord.setPhoneCode("HRWJT");
        caseFollowupRecord.setFollowAmount(0.0);
        caseFollowupRecord.setCheckTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setFollowContent("呼入未接听");
        caseFollowupRecord.setCheckAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorId(0L);
        caseFollowupRecord.setOperatorRealName("system");
        caseFollowupRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setCallType(0);
        final List<CaseFollowupRecord> caseFollowupRecords = Arrays.asList(caseFollowupRecord);
//        when(mockCaseFollowupRecordRepository.findByCallIdIn(Arrays.asList("value"))).thenReturn(caseFollowupRecords);
        UserModel userModel = new UserModel();
        List<String> caseNumbs = new ArrayList<>();
        caseNumbs.add("caseNumber");
//        when(plcCallRecordServer.findCaseNumberByRequest(anyString(),anyString(),anyString(),anyString())).thenReturn(caseNumbs);

        List<PlcCallRecordExt> exts = new ArrayList<>();
        when(plcCallRecordExtendRepository.findPlcCallRecordExtendCaseCallId(anyList())).thenReturn(exts);
        List<ConstantConfig> constantConfigs = new ArrayList<>();
        when(constantConfigRepository.findByParentParamCode("ibRouteCode")).thenReturn(constantConfigs);

        // Run the test
        final Page<CallRecordListResponse> result = plcCallNoAnswerServiceUnderTest.queryNoAnswerList(request,userModel);

    }

    @Test
    public void testQueryNoAnswerList_CaseFollowupRecordRepositoryReturnsNoItems() {
        // Setup
        final CallRecordListRequest request = new CallRecordListRequest();
        request.setCaseNumber("caseNumber");
        request.setUid("uid");
        request.setOrderNo("orderNo");
        request.setPageNumber(1L);
        request.setPageSize(10L);

        // Configure LoanInfoRepository.findByLoanNo(...).
        final LoanInfo loanInfo = new LoanInfo();
        loanInfo.setId(0L);
        loanInfo.setLoanNo("loanNo");
        loanInfo.setCaseNumber("caseNumber");
        loanInfo.setAccountNo("accountNo");
        loanInfo.setOverdueDays(0);
        final List<LoanInfo> loanInfos = Arrays.asList(loanInfo);
        when(mockLoanInfoRepository.findByLoanNo("orderNo")).thenReturn(loanInfos);

        // Configure PlcCallRecordExtRepository.selectNoAnswerListByPage(...).
        final PlcCallNoAnswerRecordExt plcCallNoAnswerRecordExt = new PlcCallNoAnswerRecordExt();
        plcCallNoAnswerRecordExt.setCallId("callId");
        plcCallNoAnswerRecordExt.setCaseNumber("caseNumber");
        plcCallNoAnswerRecordExt.setUid("uid");
        plcCallNoAnswerRecordExt.setAni("ani");
        plcCallNoAnswerRecordExt.setDnis("dnis");
        plcCallNoAnswerRecordExt.setContactId(0L);
        plcCallNoAnswerRecordExt.setContactName("contactName");
        plcCallNoAnswerRecordExt.setCallType(0);
        plcCallNoAnswerRecordExt.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecordExt.setCustomerName("customerName");
        final Page<PlcCallNoAnswerRecordExt> plcCallNoAnswerRecordExts = new PageImpl<>(
                Arrays.asList(plcCallNoAnswerRecordExt));
        final CallRecordListRequest request1 = new CallRecordListRequest();
        request1.setCaseNumber("caseNumber");
        request1.setUid("uid");
        request1.setOrderNo("orderNo");
        request1.setPageNumber(1L);
        request1.setPageSize(10L);
        when(mockPlcCallRecordExtRepository.selectNoAnswerListByPageNew(any(CallRecordListRequest.class), anyString(),
                anyList(), any(Pageable.class),anyString(),anyList())).thenReturn(plcCallNoAnswerRecordExts);

        // Configure CaseInfoRecordRepository.findAllByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        caseInfo.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        final List<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);
//        when(mockCaseInfoRecordRepository.findAllByCaseNumber(Arrays.asList("value"))).thenReturn(caseInfoRecords);

        // Configure PlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setId(0L);
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        final List<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
//        when(mockPlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(Arrays.asList("value"),
//                "today")).thenReturn(plcCaseDaycalls);

//        when(mockCaseFollowupRecordRepository.findByCallIdIn(Arrays.asList("value")))
//                .thenReturn(Collections.emptyList());
        UserModel userModel = new UserModel();

        List<String> caseNumbs = new ArrayList<>();
        caseNumbs.add("caseNumber");
//        when(plcCallRecordServer.findCaseNumberByRequest(anyString(),anyString(),anyString(),anyString())).thenReturn(caseNumbs);

        List<PlcCallRecordExt> exts = new ArrayList<>();
        when(plcCallRecordExtendRepository.findPlcCallRecordExtendCaseCallId(anyList())).thenReturn(exts);
        List<ConstantConfig> constantConfigs = new ArrayList<>();
        when(constantConfigRepository.findByParentParamCode("ibRouteCode")).thenReturn(constantConfigs);


        // Run the test
        final Page<CallRecordListResponse> result = plcCallNoAnswerServiceUnderTest.queryNoAnswerList(request,userModel);

    }

    @Test
    public void testGenCallRecordResponse() {
        // Setup
        final PlcCallNoAnswerRecordExt plcCallNoAnswerRecordExt = new PlcCallNoAnswerRecordExt();
        plcCallNoAnswerRecordExt.setCallId("callId");
        plcCallNoAnswerRecordExt.setCaseNumber("caseNumber");
        plcCallNoAnswerRecordExt.setUid("uid");
        plcCallNoAnswerRecordExt.setAni("ani");
        plcCallNoAnswerRecordExt.setDnis("dnis");
        plcCallNoAnswerRecordExt.setContactId(0L);
        plcCallNoAnswerRecordExt.setContactName("contactName");
        plcCallNoAnswerRecordExt.setCallType(0);
        plcCallNoAnswerRecordExt.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecordExt.setCustomerName("customerName");
        final Page<PlcCallNoAnswerRecordExt> pageResult = new PageImpl<>(Arrays.asList(plcCallNoAnswerRecordExt));

        // Configure CaseInfoRecordRepository.findAllByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        caseInfo.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        final List<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);
//        when(mockCaseInfoRecordRepository.findAllByCaseNumber(Arrays.asList("value"))).thenReturn(caseInfoRecords);

        // Configure PlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setId(0L);
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        final List<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
//        when(mockPlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(Arrays.asList("value"),
//                "today")).thenReturn(plcCaseDaycalls);

        // Configure CaseFollowupRecordRepository.findByCallIdIn(...).
        final CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setCallId("callId");
        caseFollowupRecord.setCaseNumber("caseNumber");
        caseFollowupRecord.setTargetPhone("ani");
        caseFollowupRecord.setPhoneCode("HRWJT");
        caseFollowupRecord.setFollowAmount(0.0);
        caseFollowupRecord.setCheckTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setFollowContent("呼入未接听");
        caseFollowupRecord.setCheckAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorId(0L);
        caseFollowupRecord.setOperatorRealName("system");
        caseFollowupRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setCallType(0);
        final List<CaseFollowupRecord> caseFollowupRecords = Arrays.asList(caseFollowupRecord);
//        when(mockCaseFollowupRecordRepository.findByCallIdIn(Arrays.asList("value"))).thenReturn(caseFollowupRecords);

        // Run the test
        final Page<CallRecordListResponse> result = plcCallNoAnswerServiceUnderTest.genCallRecordResponse(pageResult,
                PageRequest.of(0, 1));

        // Verify the results
    }

    @Test
    public void testGenCallRecordResponse_CaseInfoRecordRepositoryReturnsNoItems() {
        // Setup
        final PlcCallNoAnswerRecordExt plcCallNoAnswerRecordExt = new PlcCallNoAnswerRecordExt();
        plcCallNoAnswerRecordExt.setCallId("callId");
        plcCallNoAnswerRecordExt.setCaseNumber("caseNumber");
        plcCallNoAnswerRecordExt.setUid("uid");
        plcCallNoAnswerRecordExt.setAni("ani");
        plcCallNoAnswerRecordExt.setDnis("dnis");
        plcCallNoAnswerRecordExt.setContactId(0L);
        plcCallNoAnswerRecordExt.setContactName("contactName");
        plcCallNoAnswerRecordExt.setCallType(0);
        plcCallNoAnswerRecordExt.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecordExt.setCustomerName("customerName");
        final Page<PlcCallNoAnswerRecordExt> pageResult = new PageImpl<>(Arrays.asList(plcCallNoAnswerRecordExt));
//        when(mockCaseInfoRecordRepository.findAllByCaseNumber(Arrays.asList("value")))
//                .thenReturn(Collections.emptyList());

        // Configure PlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setId(0L);
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        final List<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
//        when(mockPlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(Arrays.asList("value"),
//                "today")).thenReturn(plcCaseDaycalls);

        // Configure CaseFollowupRecordRepository.findByCallIdIn(...).
        final CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setCallId("callId");
        caseFollowupRecord.setCaseNumber("caseNumber");
        caseFollowupRecord.setTargetPhone("ani");
        caseFollowupRecord.setPhoneCode("HRWJT");
        caseFollowupRecord.setFollowAmount(0.0);
        caseFollowupRecord.setCheckTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setFollowContent("呼入未接听");
        caseFollowupRecord.setCheckAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorId(0L);
        caseFollowupRecord.setOperatorRealName("system");
        caseFollowupRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setCallType(0);
        final List<CaseFollowupRecord> caseFollowupRecords = Arrays.asList(caseFollowupRecord);
//        when(mockCaseFollowupRecordRepository.findByCallIdIn(Arrays.asList("value"))).thenReturn(caseFollowupRecords);

        // Run the test
        final Page<CallRecordListResponse> result = plcCallNoAnswerServiceUnderTest.genCallRecordResponse(pageResult,
                PageRequest.of(0, 1));

        // Verify the results
    }

    @Test
    public void testGenCallRecordResponse_PlcCaseDaycallRepositoryReturnsNoItems() {
        // Setup
        final PlcCallNoAnswerRecordExt plcCallNoAnswerRecordExt = new PlcCallNoAnswerRecordExt();
        plcCallNoAnswerRecordExt.setCallId("callId");
        plcCallNoAnswerRecordExt.setCaseNumber("caseNumber");
        plcCallNoAnswerRecordExt.setUid("uid");
        plcCallNoAnswerRecordExt.setAni("ani");
        plcCallNoAnswerRecordExt.setDnis("dnis");
        plcCallNoAnswerRecordExt.setContactId(0L);
        plcCallNoAnswerRecordExt.setContactName("contactName");
        plcCallNoAnswerRecordExt.setCallType(0);
        plcCallNoAnswerRecordExt.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecordExt.setCustomerName("customerName");
        final Page<PlcCallNoAnswerRecordExt> pageResult = new PageImpl<>(Arrays.asList(plcCallNoAnswerRecordExt));

        // Configure CaseInfoRecordRepository.findAllByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        caseInfo.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        final List<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);
//        when(mockCaseInfoRecordRepository.findAllByCaseNumber(Arrays.asList("value"))).thenReturn(caseInfoRecords);

//        when(mockPlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(Arrays.asList("value"),
//                "today")).thenReturn(Collections.emptyList());

        // Configure CaseFollowupRecordRepository.findByCallIdIn(...).
        final CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setCallId("callId");
        caseFollowupRecord.setCaseNumber("caseNumber");
        caseFollowupRecord.setTargetPhone("ani");
        caseFollowupRecord.setPhoneCode("HRWJT");
        caseFollowupRecord.setFollowAmount(0.0);
        caseFollowupRecord.setCheckTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setFollowContent("呼入未接听");
        caseFollowupRecord.setCheckAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorId(0L);
        caseFollowupRecord.setOperatorRealName("system");
        caseFollowupRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setOperatorTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseFollowupRecord.setCallType(0);
        final List<CaseFollowupRecord> caseFollowupRecords = Arrays.asList(caseFollowupRecord);
//        when(mockCaseFollowupRecordRepository.findByCallIdIn(Arrays.asList("value"))).thenReturn(caseFollowupRecords);

        // Run the test
        final Page<CallRecordListResponse> result = plcCallNoAnswerServiceUnderTest.genCallRecordResponse(pageResult,
                PageRequest.of(0, 1));

        // Verify the results
    }

    @Test
    public void testGenCallRecordResponse_CaseFollowupRecordRepositoryReturnsNoItems() {
        // Setup
        final PlcCallNoAnswerRecordExt plcCallNoAnswerRecordExt = new PlcCallNoAnswerRecordExt();
        plcCallNoAnswerRecordExt.setCallId("callId");
        plcCallNoAnswerRecordExt.setCaseNumber("caseNumber");
        plcCallNoAnswerRecordExt.setUid("uid");
        plcCallNoAnswerRecordExt.setAni("ani");
        plcCallNoAnswerRecordExt.setDnis("dnis");
        plcCallNoAnswerRecordExt.setContactId(0L);
        plcCallNoAnswerRecordExt.setContactName("contactName");
        plcCallNoAnswerRecordExt.setCallType(0);
        plcCallNoAnswerRecordExt.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecordExt.setCustomerName("customerName");
        final Page<PlcCallNoAnswerRecordExt> pageResult = new PageImpl<>(Arrays.asList(plcCallNoAnswerRecordExt));

        // Configure CaseInfoRecordRepository.findAllByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        caseInfo.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        final List<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);
//        when(mockCaseInfoRecordRepository.findAllByCaseNumber(Arrays.asList("value"))).thenReturn(caseInfoRecords);

        // Configure PlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(...).
        final PlcCaseDaycall plcCaseDaycall = new PlcCaseDaycall();
        plcCaseDaycall.setId(0L);
        plcCaseDaycall.setCaseNumber("caseNumber");
        plcCaseDaycall.setPhone("phone");
        plcCaseDaycall.setTodayDial(0L);
        plcCaseDaycall.setTodayAccepted(0L);
        final List<PlcCaseDaycall> plcCaseDaycalls = Arrays.asList(plcCaseDaycall);
//        when(mockPlcCaseDaycallRepository.findByCaseNumberInAndTodayDateEquals(Arrays.asList("value"),
//                "today")).thenReturn(plcCaseDaycalls);

//        when(mockCaseFollowupRecordRepository.findByCallIdIn(Arrays.asList("value")))
//                .thenReturn(Collections.emptyList());

        // Run the test
        final Page<CallRecordListResponse> result = plcCallNoAnswerServiceUnderTest.genCallRecordResponse(pageResult,
                PageRequest.of(0, 1));

        // Verify the results
    }

    @Test
    public void testDealRecallWithoutCaseNumber() {
        // Setup
        // Configure PlcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals(...).
        final PlcCallNoAnswerRecord plcCallNoAnswerRecord1 = new PlcCallNoAnswerRecord();
        plcCallNoAnswerRecord1.setCallId("callId");
        plcCallNoAnswerRecord1.setCaseNumber("caseNumber");
        plcCallNoAnswerRecord1.setUid("uid");
        plcCallNoAnswerRecord1.setAni("ani");
        plcCallNoAnswerRecord1.setDnis("dnis");
        plcCallNoAnswerRecord1.setConnId("connId");
        plcCallNoAnswerRecord1.setContactId(0L);
        plcCallNoAnswerRecord1.setContactName("contactName");
        plcCallNoAnswerRecord1.setCallType(0);
        plcCallNoAnswerRecord1.setRecallStatus((byte) 0b0);
        plcCallNoAnswerRecord1.setCallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecord1.setRecallTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCallNoAnswerRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<PlcCallNoAnswerRecord> plcCallNoAnswerRecord = Optional.of(plcCallNoAnswerRecord1);
        when(mockPlcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals("noAnswerCallId"))
                .thenReturn(plcCallNoAnswerRecord);

        // Run the test
        plcCallNoAnswerServiceUnderTest.dealRecallWithoutCaseNumber("noAnswerCallId");


    }

    @Test
    public void testDealRecallWithoutCaseNumber_PlcCallNoAnswerRecordRepositoryFindPlcCallNoAnswerRecordByCallIdEqualsReturnsAbsent() {
        // Setup
        when(mockPlcCallNoAnswerRecordRepository.findPlcCallNoAnswerRecordByCallIdEquals("noAnswerCallId"))
                .thenReturn(Optional.empty());

        // Run the test
        plcCallNoAnswerServiceUnderTest.dealRecallWithoutCaseNumber("noAnswerCallId");

        // Verify the results
    }

    @Test
    public void testSendMessage() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));

        // Configure MsgNoticeService.getAdminMsg(...).
        final MsgNotice msgNotice = new MsgNotice();
        msgNotice.setId(0L);
        msgNotice.setUid("uid");
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCaseNumber("caseNumber");
        msgNotice.setCustomerName("customerName");
        msgNotice.setMsgType(NoticeMsgType.APPROVE);
        msgNotice.setMsgName(NoticeMsgName.PAUSE_CASE);
        msgNotice.setMsgContent("msgContent");
        msgNotice.setUserId(0L);
        msgNotice.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        msgNotice.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<MsgNotice> msgNotices = Arrays.asList(msgNotice);
        final MsgNotice msgNotice1 = new MsgNotice();
        msgNotice1.setId(0L);
        msgNotice1.setUid("uid");
        msgNotice1.setNoticeType(MsgNoticeType.TASK);
        msgNotice1.setCaseNumber("caseNumber");
        msgNotice1.setCustomerName("customerName");
        msgNotice1.setMsgType(NoticeMsgType.APPROVE);
        msgNotice1.setMsgName(NoticeMsgName.PAUSE_CASE);
        msgNotice1.setMsgContent("msgContent");
        msgNotice1.setUserId(0L);
        msgNotice1.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        msgNotice1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        when(mockMsgNoticeService.getAdminMsg(msgNotice1, 0L)).thenReturn(msgNotices);

        // Run the test
        plcCallNoAnswerServiceUnderTest.sendMessage(caseInfo,null,null);


    }

    @Test
    public void testSendMessage_MsgNoticeServiceGetAdminMsgReturnsNoItems() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setCustomerName("customerName");
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));

        // Configure MsgNoticeService.getAdminMsg(...).
        final MsgNotice msgNotice = new MsgNotice();
        msgNotice.setId(0L);
        msgNotice.setUid("uid");
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCaseNumber("caseNumber");
        msgNotice.setCustomerName("customerName");
        msgNotice.setMsgType(NoticeMsgType.APPROVE);
        msgNotice.setMsgName(NoticeMsgName.PAUSE_CASE);
        msgNotice.setMsgContent("msgContent");
        msgNotice.setUserId(0L);
        msgNotice.setNoticeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        msgNotice.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        when(mockMsgNoticeService.getAdminMsg(msgNotice, 0L)).thenReturn(Collections.emptyList());

        // Run the test
        plcCallNoAnswerServiceUnderTest.sendMessage(caseInfo,null,null);


    }
}
