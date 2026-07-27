package cn.fintecher.fplms.service.service;

import cn.caijiajia.messageengine.common.response.MessageRecordResp;
import cn.caijiajia.messageengine.common.response.PageResp;
import cn.caijiajia.messageengine.common.response.sms.SmsInboundResp;
import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.SmsRecord;
import cn.fintecher.fplms.service.feign.MessageengineClient;
import cn.fintecher.fplms.service.job.sendmessage.TemplateCodeSendCount;
import cn.fintecher.fplms.service.model.request.SmsReplyRecordRequest;
import cn.fintecher.fplms.service.model.request.SmsSendQueryLogRequest;
import cn.fintecher.fplms.service.model.request.SmsSendRecordRequest;
import cn.fintecher.fplms.service.model.response.SmsReplyRecordResponse;
import cn.fintecher.fplms.service.model.response.SmsSendQueryLogResponse;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.repository.PersonalRepository;
import cn.fintecher.fplms.service.repository.SmsRecordRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigInteger;
import java.util.*;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

/**
 * @author
 */
@RunWith(MockitoJUnitRunner.class)
public class SmsServiceTest {
    @Mock
    CaseOperatorPageService caseOperatorPageService;
    @Mock
    SmsRecordRepository smsRecordRepository;
    @Mock
    PersonalRepository personalRepository;
    @InjectMocks
    SmsService smsService;

    @Mock
    MessageengineClient messageengineFeignClient;
    @Mock
    PersonalContactRepository personalContactRepository;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testQuerySmsRecord() throws Exception {

        Page<SmsRecord> smsRecords = Page.empty();
        when(smsRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(smsRecords);

        SmsSendRecordRequest request = new SmsSendRecordRequest();
        request.setCaseNumber("1");
        Page<SmsRecord> result = smsService.querySmsRecord(request, PageRequest.of(1, 1));
    }

    @Test
    public void testSmsSendQueryLog() throws Exception {
        List<Object[]> objectList = new ArrayList<>();
        Object[] objects = new Object[1];
        objectList.add(objects);
        SmsSendQueryLogRequest request = new SmsSendQueryLogRequest();
        request.setCaseNumber("1");
        Page<SmsSendQueryLogResponse> result = smsService.smsSendQueryLog(new SmsSendQueryLogRequest(),
                new UserModel(), PageRequest.of(1, 1));
    }

    @Test
    public void testObjectCastEntity() throws Exception {
        List<Object[]> objectList = new ArrayList<>();
        Object[] objects = new Object[23];
        objects[0] = "1";
        objects[1] = BigInteger.ONE;
        objects[2] = "1";
        objects[3] = "1";
        objects[4] = "1";
        objects[5] = "1";
        objects[6] = "1";
        objects[7] = "1";
        objects[8] = "1";
        objects[9] = "1";
        objects[10] = "1";
        objects[12] = "1";
        objects[13] = new Date();
        objects[14] = 1;
        objectList.add(objects);
        List<SmsSendQueryLogResponse> result = smsService.objectCastEntity(objectList);
    }

    @Test
    public void testSmsReplyRecord() {
        when(messageengineFeignClient.querySmsInbounds(anyString(), anyString(), anyString(), anyInt(), anyInt())).thenReturn(new PageResp<SmsInboundResp>(0L, 0, 0, Arrays.<SmsInboundResp>asList(new SmsInboundResp(Long.valueOf(1), "mobile", "content", new GregorianCalendar(2024, Calendar.JULY, 23, 20, 38).getTime(), "extNo", "channel", "bizType", "msgId", "thirdMsgId", new GregorianCalendar(2024, Calendar.JULY, 23, 20, 38).getTime(), new GregorianCalendar(2024, Calendar.JULY, 23, 20, 38).getTime()))));
        when(personalContactRepository.findPersonalByIdsAndCaseNumber(any(List.class), anyString())).thenReturn(Arrays.<String>asList("findPersonalByIdsAndCaseNumberResponse"));

        SmsReplyRecordRequest smsReplyRecordRequest = new SmsReplyRecordRequest();
        smsReplyRecordRequest.setCaseNumber("1111");
        smsReplyRecordRequest.setIds(Arrays.<Long>asList(Long.valueOf(1)));
        smsReplyRecordRequest.setPage(1);
        smsReplyRecordRequest.setSize(1);
        smsReplyRecordRequest.setTimeEnd("2024-07-23 20:38:00");
        smsReplyRecordRequest.setTimeStart("2024-07-23 20:38:00");
        SmsReplyRecordResponse result = smsService.smsReplyRecord(smsReplyRecordRequest, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testCountSmsSendSucByUid() {
        // arrange
        String uid = "1";
        String phone = "1";

        // when
        PageResp<MessageRecordResp> pageResp = new PageResp<>();
        MessageRecordResp messageRecordResp = new MessageRecordResp();
        messageRecordResp.setMsgId("");
        messageRecordResp.setUid("");
        messageRecordResp.setTemplateCode("");
        pageResp.setList(Collections.singletonList(messageRecordResp));
        pageResp.setTotal(1);
        pageResp.setPageSize(1);
        when(messageengineFeignClient.queryMessageChannelTasksByPage(any(String.class), any(String.class), any(String.class),
                any(String.class), any(String.class), any(String.class), any(Integer.class), any(Integer.class))).thenReturn(pageResp);

        // act
        List<TemplateCodeSendCount> result = smsService.countSmsSendSucByUid(uid, phone);
        assert result != null;
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme