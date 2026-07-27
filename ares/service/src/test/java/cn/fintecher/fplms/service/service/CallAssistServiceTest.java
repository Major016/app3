package cn.fintecher.fplms.service.service;

import cn.caijiajia.callassist.feignclient.CallAssistFeignClient;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.bo.CallAssistBo;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.BizScenesEnum;
import cn.fintecher.fplms.common.enums.OutboundSceneEnum;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.MobileAccountRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.repository.PlcAlarmLogRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.FutureTask;

import static cn.fintecher.fplms.common.enums.OutboundSceneEnum.DIAL_ONE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
@SpringBootTest
public class CallAssistServiceTest {

    @InjectMocks
    private CallAssistService callAssistService;

    @Mock
    private CallAssistFeignClient callAssistFeignClient;

    @Mock
    private PlcAlarmLogRepository plcAlarmLogRepository;
    @Mock
    private CaseInfoRepository caseInfoRepository;
    @Mock
    private PersonalContactRepository personalContactRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private Configs configs;
    @Mock
    private PlcRedAlertService plcRedAlertService;
    @Mock
    private RedisService redisService;
    @Mock
    private MobileAccountRepository mobileAccountRepository;

    private CallAssistBo callAssistBo;
    @Mock
    ThreadPoolTaskExecutor callAssisTaskExecutor = new ThreadPoolTaskExecutor();

    @Mock
    ThreadPoolTaskExecutor callAssisInputTaskExecutor = new ThreadPoolTaskExecutor();



    @Before
    public void setUp() {
        callAssistBo =  CallAssistBo.builder()
                .bizSerial("111")
                .phone("13761036954")
                .operator("1")
                .outBoundScenes( DIAL_ONE.name() )
                .caseNumber("123123")
                .bizScenes(BizScenesEnum.TEL.name()).build();
    }

    @Test
    public void testCallOutFrequencyControlWhenHttpClientExceptionCode2001ThenCjjServerException() {

        List<CallAssistBo> callAssistBos = new ArrayList<>();
        System.out.println(JSON.toJSONString(callAssistBo));
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setCode(2001);
        when(callAssistFeignClient.outBoundAssist(any())).thenThrow(new HttpClientException(422,errorResponse));
        Throwable thrown = catchThrowable(() -> callAssistService.callOutFrequencyControl(callAssistBos, "test"));
        assertThat(thrown).isInstanceOf(CjjServerException.class);
        assertThat(((CjjServerException) thrown).getCode()).isEqualTo(ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_FUSE_CODE);
        assertThat(thrown.getMessage()).isEqualTo(ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_FUSE_MSG);
        verify(plcAlarmLogRepository, times(1)).save(any());
    }

    @Test
    public void testCallOutFrequencyControlWhenHttpClientExceptionCodeNot2001ThenCjjServerException() {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setCode(2000);
        List<CallAssistBo> callAssistBos = new ArrayList<>();

        when(callAssistFeignClient.outBoundAssist(any())).thenThrow(new HttpClientException(422,errorResponse));
        Throwable thrown = catchThrowable(() -> callAssistService.callOutFrequencyControl(callAssistBos, "test"));
        assertThat(thrown).isInstanceOf(CjjServerException.class);
        assertThat(((CjjServerException) thrown).getCode()).isEqualTo(ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_CODE);
        assertThat(thrown.getMessage()).isEqualTo(ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_MSG);
        verify(plcAlarmLogRepository, times(1)).save(any());
    }

    @Test
    public void testCallOutFrequencyControlWhenExceptionThenCjjServerException() {
        List<CallAssistBo> callAssistBos = new ArrayList<>();
        when(callAssistFeignClient.outBoundAssist(any())).thenThrow(new RuntimeException("error"));
        Throwable thrown = catchThrowable(() -> callAssistService.callOutFrequencyControl(callAssistBos, "test"));
        assertThat(thrown).isInstanceOf(CjjServerException.class);
        assertThat(((CjjServerException) thrown).getCode()).isEqualTo(ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_CODE);
        assertThat(thrown.getMessage()).isEqualTo(ErrorResponseConstant.CALL_ASSIST_CALL_OUT_FREQUENCY_ERROR_MSG);
        verify(plcAlarmLogRepository, times(1)).save(any());
    }

    @Test
    public void testSetExtendInfo_WorkPhoneSceneAddsCurrentSimPhone() {
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(callAssisTaskExecutor).execute(any(Runnable.class));
        doAnswer(invocation -> {
            FutureTask<?> futureTask = invocation.getArgument(0);
            futureTask.run();
            return futureTask;
        }).when(callAssisInputTaskExecutor).submit(any(FutureTask.class));

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setUid("uid");
        when(caseInfoRepository.findByCaseNumber("case001")).thenReturn(caseInfo);

        PersonalContact contact = new PersonalContact();
        contact.setId(1L);
        contact.setContactRelation("SELF");
        when(personalContactRepository.findByCaseNumberAndContValue("case001", "13800138000"))
                .thenReturn(Collections.singletonList(contact));

        User user = new User();
        user.setJobMarket("BJ");
        when(userRepository.findByUserNameAndIsDel("operator", 1)).thenReturn(user);

        when(configs.getContactRelationIsSelf()).thenReturn(Collections.singletonList("SELF"));
        when(plcRedAlertService.redAlertExists("13800138000")).thenReturn(false);
        when(redisService.getObjectByKey(anyString())).thenReturn(null);

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setCurrentSimSlot(2);
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setMobileNumber2("13900139000");
        when(mobileAccountRepository.findmobileAccountByStaffUserName("operator")).thenReturn(mobileAccount);

        CallAssistBo bo = CallAssistBo.builder()
                .caseNumber("case001")
                .phone("13800138000")
                .operator("operator")
                .outBoundScenes(OutboundSceneEnum.WORK_PHONE.name())
                .bizScenes(BizScenesEnum.TEL.name())
                .build();

        ReflectionTestUtils.invokeMethod(callAssistService, "setExtendInfo",
                Collections.singletonList(bo), "AOCHUANG");

        assertNotNull(bo.getExtendInfo());
        assertEquals("13900139000", bo.getExtendInfo().get("workPhone_sim"));
    }

    /**
     * REQ-34649 增量覆盖：dh_line_callanswer_rate_off / _rt 透传分支
     * 让 redisService 返回真实 JSON，触发 parseOrEmptyList 的 parseArray 成功路径。
     */
    @Test
    public void testSetExtendInfo_DhConnectRateTransmissionParsesJson() {
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(callAssisTaskExecutor).execute(any(Runnable.class));
        doAnswer(invocation -> {
            FutureTask<?> futureTask = invocation.getArgument(0);
            futureTask.run();
            return futureTask;
        }).when(callAssisInputTaskExecutor).submit(any(FutureTask.class));

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setUid("uid");
        when(caseInfoRepository.findByCaseNumber("case002")).thenReturn(caseInfo);

        PersonalContact contact = new PersonalContact();
        contact.setId(2L);
        contact.setContactRelation("SELF");
        when(personalContactRepository.findByCaseNumberAndContValue("case002", "13800138000"))
                .thenReturn(Collections.singletonList(contact));

        User user = new User();
        user.setJobMarket("BJ");
        when(userRepository.findByUserNameAndIsDel("operator", 1)).thenReturn(user);

        when(configs.getContactRelationIsSelf()).thenReturn(Collections.singletonList("SELF"));
        when(configs.getDhRateWindowMinutes()).thenReturn(60);
        when(plcRedAlertService.redAlertExists("13800138000")).thenReturn(false);

        // REQ-34649：redis 返回真实 JSON，触发 parseOrEmptyList parseArray 成功分支
        String dhJson = "[{\"line_name\":\"1234\",\"line_jtl_value\":0.6667,\"supplier\":\"12333334444\"}]";
        when(redisService.getObjectByKey(anyString())).thenReturn(dhJson);

        CallAssistBo bo = CallAssistBo.builder()
                .caseNumber("case002")
                .phone("13800138000")
                .operator("operator")
                .outBoundScenes(OutboundSceneEnum.DIAL_ONE.name())
                .bizScenes(BizScenesEnum.TEL.name())
                .build();

        ReflectionTestUtils.invokeMethod(callAssistService, "setExtendInfo",
                Collections.singletonList(bo), "AOCHUANG");

        assertNotNull(bo.getExtendInfo());
        assertNotNull(bo.getExtendInfo().get("dh_line_callanswer_rate_off"));
        assertNotNull(bo.getExtendInfo().get("dh_line_callanswer_rate_rt"));
    }
}
