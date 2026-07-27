package cn.fintecher.fplms.service.service.node;

import cn.caijiajia.infoconverter.common.req.FakeMobileGenerateReq;
import cn.fintecher.fplms.common.enums.MessageType;
import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.common.model.WebSocketMessage;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInMsg;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInSlot;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WorkCallInNoticeNodeTest {

    @Mock
    private MsgNoticeService mockMsgNoticeService;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private MsgNoticeRepository mockMsgNoticeRepository;
    @Mock
    private PersonalContactRepository mockPersonalContactRepository;
    @Mock
    private InfoconverterFeignClient mockInfoconverterFeignClient;
    @Mock
    private Configs mockConfigs;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;

    @InjectMocks
    private WorkCallInNoticeNode workCallInNoticeNodeUnderTest;






    @Test
    public void testThirdCallIn() {
        // Setup
        final WorkCallInMsg workCallInMsg = new WorkCallInMsg();
        workCallInMsg.setDeviceId("deviceId");
        workCallInMsg.setDeviceImei("deviceImei");
        workCallInMsg.setPhone("phone");
        workCallInMsg.setCallId("callId");
        workCallInMsg.setCallInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final WorkCallInSlot workCallInSlot = new WorkCallInSlot();
        workCallInSlot.setCaseNumber("caseNumber");
        workCallInSlot.setCurrentCollectorId(0L);
        workCallInSlot.setAssistCollectorId(0L);
        final User user = new User();
        user.setId(0L);
        workCallInSlot.setUser(user);
        workCallInSlot.setContId(0L);
        workCallInSlot.setContName("contName");
        workCallInSlot.setContRelate("contRelate");
        workCallInSlot.setMsgParam("msgParam");

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Arrays.asList("value"));

        // Configure CaseInfoRecordRepository.queryByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfoRecord.setCaseInfo(caseInfo1);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setDeptId(0L);
        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(caseInfoRecord);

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
        workCallInNoticeNodeUnderTest.thirdCallIn(workCallInMsg, workCallInSlot);


    }

    @Test
    public void testThirdCallIn_ConfigsReturnsNoItems() {
        // Setup
        final WorkCallInMsg workCallInMsg = new WorkCallInMsg();
        workCallInMsg.setDeviceId("deviceId");
        workCallInMsg.setDeviceImei("deviceImei");
        workCallInMsg.setPhone("phone");
        workCallInMsg.setCallId("callId");
        workCallInMsg.setCallInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final WorkCallInSlot workCallInSlot = new WorkCallInSlot();
        workCallInSlot.setCaseNumber("caseNumber");
        workCallInSlot.setCurrentCollectorId(0L);
        workCallInSlot.setAssistCollectorId(0L);
        final User user = new User();
        user.setId(0L);
        workCallInSlot.setUser(user);
        workCallInSlot.setContId(0L);
        workCallInSlot.setContName("contName");
        workCallInSlot.setContRelate("contRelate");
        workCallInSlot.setMsgParam("msgParam");

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Collections.emptyList());

        // Configure CaseInfoRecordRepository.queryByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfoRecord.setCaseInfo(caseInfo1);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setDeptId(0L);
        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(caseInfoRecord);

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
        workCallInNoticeNodeUnderTest.thirdCallIn(workCallInMsg, workCallInSlot);


    }

    @Test
    public void testThirdCallIn_CaseInfoRecordRepositoryReturnsNull() {
        // Setup
        final WorkCallInMsg workCallInMsg = new WorkCallInMsg();
        workCallInMsg.setDeviceId("deviceId");
        workCallInMsg.setDeviceImei("deviceImei");
        workCallInMsg.setPhone("phone");
        workCallInMsg.setCallId("callId");
        workCallInMsg.setCallInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final WorkCallInSlot workCallInSlot = new WorkCallInSlot();
        workCallInSlot.setCaseNumber("caseNumber");
        workCallInSlot.setCurrentCollectorId(0L);
        workCallInSlot.setAssistCollectorId(0L);
        final User user = new User();
        user.setId(0L);
        workCallInSlot.setUser(user);
        workCallInSlot.setContId(0L);
        workCallInSlot.setContName("contName");
        workCallInSlot.setContRelate("contRelate");
        workCallInSlot.setMsgParam("msgParam");

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Arrays.asList("value"));
        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(null);

        // Run the test
        workCallInNoticeNodeUnderTest.thirdCallIn(workCallInMsg, workCallInSlot);

    }

    @Test
    public void testThirdCallIn_MsgNoticeServiceGetAdminMsgReturnsNoItems() {
        // Setup
        final WorkCallInMsg workCallInMsg = new WorkCallInMsg();
        workCallInMsg.setDeviceId("deviceId");
        workCallInMsg.setDeviceImei("deviceImei");
        workCallInMsg.setPhone("phone");
        workCallInMsg.setCallId("callId");
        workCallInMsg.setCallInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final WorkCallInSlot workCallInSlot = new WorkCallInSlot();
        workCallInSlot.setCaseNumber("caseNumber");
        workCallInSlot.setCurrentCollectorId(0L);
        workCallInSlot.setAssistCollectorId(0L);
        final User user = new User();
        user.setId(0L);
        workCallInSlot.setUser(user);
        workCallInSlot.setContId(0L);
        workCallInSlot.setContName("contName");
        workCallInSlot.setContRelate("contRelate");
        workCallInSlot.setMsgParam("msgParam");

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        when(mockConfigs.getAresPersonContactSpecialSymbols()).thenReturn(Arrays.asList("value"));

        // Configure CaseInfoRecordRepository.queryByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfoRecord.setCaseInfo(caseInfo1);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setDeptId(0L);
        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(caseInfoRecord);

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
        workCallInNoticeNodeUnderTest.thirdCallIn(workCallInMsg, workCallInSlot);


    }

    @Test
    public void testSelfCallIn() {
        // Setup
        final WorkCallInMsg workCallInMsg = new WorkCallInMsg();
        workCallInMsg.setDeviceId("deviceId");
        workCallInMsg.setDeviceImei("deviceImei");
        workCallInMsg.setPhone("phone");
        workCallInMsg.setCallId("callId");
        workCallInMsg.setCallInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final WorkCallInSlot workCallInSlot = new WorkCallInSlot();
        workCallInSlot.setCaseNumber("caseNumber");
        workCallInSlot.setCurrentCollectorId(0L);
        workCallInSlot.setAssistCollectorId(0L);
        final User user = new User();
        user.setId(0L);
        workCallInSlot.setUser(user);
        workCallInSlot.setContId(0L);
        workCallInSlot.setContName("contName");
        workCallInSlot.setContRelate("contRelate");
        workCallInSlot.setMsgParam("msgParam");

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure CaseInfoRecordRepository.queryByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfoRecord.setCaseInfo(caseInfo1);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setDeptId(0L);
        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(caseInfoRecord);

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
        workCallInNoticeNodeUnderTest.selfCallIn(workCallInMsg, workCallInSlot);


    }

    @Test
    public void testSelfCallIn_CaseInfoRecordRepositoryReturnsNull() {
        // Setup
        final WorkCallInMsg workCallInMsg = new WorkCallInMsg();
        workCallInMsg.setDeviceId("deviceId");
        workCallInMsg.setDeviceImei("deviceImei");
        workCallInMsg.setPhone("phone");
        workCallInMsg.setCallId("callId");
        workCallInMsg.setCallInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final WorkCallInSlot workCallInSlot = new WorkCallInSlot();
        workCallInSlot.setCaseNumber("caseNumber");
        workCallInSlot.setCurrentCollectorId(0L);
        workCallInSlot.setAssistCollectorId(0L);
        final User user = new User();
        user.setId(0L);
        workCallInSlot.setUser(user);
        workCallInSlot.setContId(0L);
        workCallInSlot.setContName("contName");
        workCallInSlot.setContRelate("contRelate");
        workCallInSlot.setMsgParam("msgParam");

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(null);

        // Run the test
        workCallInNoticeNodeUnderTest.selfCallIn(workCallInMsg, workCallInSlot);

    }

    @Test
    public void testSelfCallIn_MsgNoticeServiceGetAdminMsgReturnsNoItems() {
        // Setup
        final WorkCallInMsg workCallInMsg = new WorkCallInMsg();
        workCallInMsg.setDeviceId("deviceId");
        workCallInMsg.setDeviceImei("deviceImei");
        workCallInMsg.setPhone("phone");
        workCallInMsg.setCallId("callId");
        workCallInMsg.setCallInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final WorkCallInSlot workCallInSlot = new WorkCallInSlot();
        workCallInSlot.setCaseNumber("caseNumber");
        workCallInSlot.setCurrentCollectorId(0L);
        workCallInSlot.setAssistCollectorId(0L);
        final User user = new User();
        user.setId(0L);
        workCallInSlot.setUser(user);
        workCallInSlot.setContId(0L);
        workCallInSlot.setContName("contName");
        workCallInSlot.setContRelate("contRelate");
        workCallInSlot.setMsgParam("msgParam");

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Configure CaseInfoRecordRepository.queryByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfoRecord.setCaseInfo(caseInfo1);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setDeptId(0L);
        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(caseInfoRecord);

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
        workCallInNoticeNodeUnderTest.selfCallIn(workCallInMsg, workCallInSlot);


    }

    @Test
    public void testUnknownCallIn() {
        // Setup
        final WorkCallInMsg workCallInMsg = new WorkCallInMsg();
        workCallInMsg.setDeviceId("deviceId");
        workCallInMsg.setDeviceImei("deviceImei");
        workCallInMsg.setPhone("phone");
        workCallInMsg.setCallId("callId");
        workCallInMsg.setCallInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final WorkCallInSlot workCallInSlot = new WorkCallInSlot();
        workCallInSlot.setCaseNumber("caseNumber");
        workCallInSlot.setCurrentCollectorId(0L);
        workCallInSlot.setAssistCollectorId(0L);
        final User user = new User();
        user.setId(0L);
        workCallInSlot.setUser(user);
        workCallInSlot.setContId(0L);
        workCallInSlot.setContName("contName");
        workCallInSlot.setContRelate("contRelate");
        workCallInSlot.setMsgParam("msgParam");

        // Configure CaseInfoRecordRepository.queryByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setDeptId(0L);
        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(caseInfoRecord);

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
        workCallInNoticeNodeUnderTest.unknownCallIn(workCallInMsg, workCallInSlot);


    }

    @Test
    public void testUnknownCallIn_CaseInfoRecordRepositoryReturnsNull() {
        // Setup
        final WorkCallInMsg workCallInMsg = new WorkCallInMsg();
        workCallInMsg.setDeviceId("deviceId");
        workCallInMsg.setDeviceImei("deviceImei");
        workCallInMsg.setPhone("phone");
        workCallInMsg.setCallId("callId");
        workCallInMsg.setCallInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final WorkCallInSlot workCallInSlot = new WorkCallInSlot();
        workCallInSlot.setCaseNumber("caseNumber");
        workCallInSlot.setCurrentCollectorId(0L);
        workCallInSlot.setAssistCollectorId(0L);
        final User user = new User();
        user.setId(0L);
        workCallInSlot.setUser(user);
        workCallInSlot.setContId(0L);
        workCallInSlot.setContName("contName");
        workCallInSlot.setContRelate("contRelate");
        workCallInSlot.setMsgParam("msgParam");

        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(null);

        // Run the test
        workCallInNoticeNodeUnderTest.unknownCallIn(workCallInMsg, workCallInSlot);

    }

    @Test
    public void testUnknownCallIn_MsgNoticeServiceGetAdminMsgReturnsNoItems() {
        // Setup
        final WorkCallInMsg workCallInMsg = new WorkCallInMsg();
        workCallInMsg.setDeviceId("deviceId");
        workCallInMsg.setDeviceImei("deviceImei");
        workCallInMsg.setPhone("phone");
        workCallInMsg.setCallId("callId");
        workCallInMsg.setCallInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final WorkCallInSlot workCallInSlot = new WorkCallInSlot();
        workCallInSlot.setCaseNumber("caseNumber");
        workCallInSlot.setCurrentCollectorId(0L);
        workCallInSlot.setAssistCollectorId(0L);
        final User user = new User();
        user.setId(0L);
        workCallInSlot.setUser(user);
        workCallInSlot.setContId(0L);
        workCallInSlot.setContName("contName");
        workCallInSlot.setContRelate("contRelate");
        workCallInSlot.setMsgParam("msgParam");

        // Configure CaseInfoRecordRepository.queryByCaseNumber(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setDeptId(0L);
        when(mockCaseInfoRecordRepository.queryByCaseNumber("caseNumber")).thenReturn(caseInfoRecord);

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
        workCallInNoticeNodeUnderTest.unknownCallIn(workCallInMsg, workCallInSlot);


    }


    @Test
    public void testDesePhone() {
         workCallInNoticeNodeUnderTest.desePhone("phone");
    }


}
