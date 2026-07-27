package cn.fintecher.fplms.service.service;

import cn.caijiajia.callassist.common.vo.CallAssistResultVo;
import cn.caijiajia.callassist.common.vo.CallAssistVo;
import cn.caijiajia.callassist.feignclient.CallAssistFeignClient;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.*;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Arrays;
import java.util.HashMap;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class CallAssistServiceTest2 {
    @Mock
    ConstantConfigRepository constantConfigRepository;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    PersonalContactRepository personalContactRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    CallAssistFeignClient callAssistFeignClient;
    @Mock
    ThreadPoolTaskExecutor callAssisInputTaskExecutor;
    @Mock
    ThreadPoolTaskExecutor callAssisTaskExecutor;
    @Mock
    Configs configs;
    @Mock
    PlcAlarmLogRepository plcAlarmLogRepository;
    @Mock
    PlcRedAlertService plcRedAlertService;
    @Mock
    RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @InjectMocks
    CallAssistService callAssistService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSaveAlarmLog() throws Exception {
        callAssistService.saveAlarmLog("businessName", "alarmType");
    }

    @Test
    public void testGetRuleCodeGroup() throws Exception {
        when(constantConfigRepository.findRuleCodeGroupByRuleCode(anyString())).thenReturn("findRuleCodeGroupByRuleCodeResponse");
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(null);

        String result = callAssistService.getRuleCodeGroup(new CaseInfo());
    }

    @Test
    public void testGraySwitch() throws Exception {
        when(configs.getOperatorPrefix()).thenReturn(Arrays.<String>asList("getOperatorPrefixResponse"));

        boolean result = callAssistService.graySwitch("operator");
    }

    @Test
    public void testCallAssistControl() throws Exception {
        when(callAssistFeignClient.outBoundAssistV2(any(CallAssistVo.class))).thenReturn(new CallAssistResultVo("bizSerial", "phoneCircuitPrefix", Boolean.TRUE, "refuseCode", "refuseMsg", "callingNumber", "businessCode", new HashMap() {{
            put("businessOut", "businessOut");
        }}));

        CallAssistResultVo result = callAssistService.callAssistControl("uid", "phone", "userName", "boundScenes", new HashMap<String, Object>() {{
            put("paramMap", "paramMap");
        }});
        Assert.assertEquals(new CallAssistResultVo("bizSerial", "phoneCircuitPrefix", Boolean.TRUE, "refuseCode", "refuseMsg", "callingNumber", "businessCode", new HashMap() {{
            put("businessOut", "businessOut");
        }}), result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme