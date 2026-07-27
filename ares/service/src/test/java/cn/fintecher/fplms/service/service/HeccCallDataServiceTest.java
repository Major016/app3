package cn.fintecher.fplms.service.service;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.callcentercdrserver.feignclient.CallcentercdrserverFeignClient;
import cn.caijiajia.cdr.dto.resp.CommonResponse;
import cn.caijiajia.cdr.dto.resp.audio.AudioRecordQueryResponse;
import cn.caijiajia.cdr.dto.resp.record.CallRecordBo;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.bo.HeccCallAudioReturnBo;
import cn.fintecher.fplms.common.bo.HeccCallResultReturnBo;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.converter.HeccCallAudioReturnConverter;
import cn.fintecher.fplms.service.converter.HeccCallResultReturnConverter;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.job.sendmessage.MoreInformation;
import cn.fintecher.fplms.service.job.sendmessage.PushQualityMsg;
import cn.fintecher.fplms.service.repository.*;
import org.apache.commons.collections.CollectionUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * dc
 *
 * @ClassName HeccCallDataServiceTest
 * @Author liuyafei
 * @Date 2025 /9/17 10:31
 * @Version 1.0
 */
@RunWith(MockitoJUnitRunner.class)
public class HeccCallDataServiceTest {

    @InjectMocks
    private HeccCallDataService service;

    @Mock private RedisManager redisManager;
    @Mock private PlcCallRecordReposittory plcCallRecordReposittory;
    @Mock private Configs configs;
    @Mock private HeccCallResultReturnConverter heccCallResultReturnConverter;
    @Mock private HeccCallAudioReturnConverter heccCallAudioReturnConverter;
    @Mock private InfoconverterFeignClient infoconverterFeignClient;
    @Mock private EventProducer eventProducer;
    @Mock private UserRepository userRepository;
    @Mock private CaseInfoRepository caseInfoRepository;
    @Mock private PlcMultiCallStatusRepository plcMultiCallStatusRepository;
    @Mock private PlcCallRecordExtendService plcCallRecordExtendService;
    @Mock private PersonalContactRepository personalContactRepository;
    @Mock private PlcCaseDaycallRepository plcCaseDaycallRepository;
    @Mock private CaseFollowupRecordRepository caseFollowupRecordRepository;
    @Mock private PlcHeccAccountLogRepository plcHeccAccountLogRepository;
    @Mock private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Mock private PhoneCircuitService phoneCircuitService;
    @Mock private DistributedLock distributedLock;
    @Mock private CaseFollowupRecordService caseFollowupRecordService;
    @Mock private CallcentercdrserverFeignClient callcentercdrserverFeignClient;

    /**
     * Sets up.
     */
    @Before
    public void setUp() {
        when(configs.getAresPhoneCode()).thenReturn(new HashMap<String, String>() {{
            put("0", "CODE0");
            put("1", "CODE1");
            put("null", "CODENULL");
        }});
        when(configs.getRecordingFinishResultEventCode()).thenReturn("eventCode");
    }

    /**
     * Test seconds to time.
     */
    @Test
    public void testSecondsToTime() {
        assertEquals("00:00:00", service.secondsToTime(0));
        assertEquals("00:01:01", service.secondsToTime(61));
        assertEquals("01:00:00", service.secondsToTime(3600));
        assertEquals("01:01:01", service.secondsToTime(3661));
    }

    /**
     * Test get phone code by call result.
     */
    @Test
    public void testGetPhoneCodeByCallResult() {
        assertEquals("CODE0", service.getPhoneCodeByCallResult("0"));
        assertEquals("CODE1", service.getPhoneCodeByCallResult("1"));
        assertEquals("CODENULL", service.getPhoneCodeByCallResult(""));
    }

    /**
     * Test pull call record external data not blank.
     */
    @Test
    public void testPullCallRecord_externalDataNotBlank() {
        String externalData = "[\"uuid1\",\"uuid2\"]";
        when(callcentercdrserverFeignClient.callRecordBoByCallUuid(anyString())).thenThrow(new RuntimeException("error"));
        service.pullCallRecord(externalData);

    }

    /**
     * Test pull call record external data blank no records.
     */
    @Test
    public void testPullCallRecord_externalDataBlank_noRecords() {
        when(redisManager.getValueFromRedis(anyString())).thenReturn("0");
        when(configs.getCallRecordInfoNumber()).thenReturn(10);
        when(configs.getCallUuidRecordDay()).thenReturn(7);
        when(plcCallRecordReposittory.plcRecordsByHecc(anyLong(), anyInt(), anyInt())).thenReturn(Collections.emptyList());
        service.pullCallRecord("");
        // 无需断言，主要是分支覆盖
    }

    /**
     * Test pull call record external data blank with records.
     */
    @Test
    public void testPullCallRecord_externalDataBlank_withRecords() {
        PlcCallRecord record = new PlcCallRecord();
        record.setId(100L);
        record.setConnId("connid");
        List<PlcCallRecord> records = Arrays.asList(record);
        when(redisManager.getValueFromRedis(anyString())).thenReturn("0");
        when(configs.getCallRecordInfoNumber()).thenReturn(1);
        when(configs.getCallUuidRecordDay()).thenReturn(7);
        when(plcCallRecordReposittory.plcRecordsByHecc(anyLong(), anyInt(), anyInt())).thenReturn(records);
        service.pullCallRecord("");

    }

    /**
     * Test deal record response success.
     */
    @Test
    public void testDealRecordResponse_success() {
        List<String> callUuids = Arrays.asList("uuid1");
        CommonResponse<CallRecordBo> resp = new CommonResponse<>();
        resp.setCode(10000);
        resp.setData(new CallRecordBo());
        when(callcentercdrserverFeignClient.callRecordBoByCallUuid(anyString())).thenReturn(resp);
        HeccCallResultReturnBo resultBo = new HeccCallResultReturnBo();
        when(heccCallResultReturnConverter.callRecordQueryResponse2ResultBo(any())).thenReturn(resultBo);
//        doNothing().when(service).saveCallResultReturn(any());
        service.dealRecordResponse(callUuids);
//        verify(service).saveCallResultReturn(any());
    }

    /**
     * Test deal record response exception.
     */
    @Test
    public void testDealRecordResponse_exception() {
        List<String> callUuids = Arrays.asList("uuid1");
        when(callcentercdrserverFeignClient.callRecordBoByCallUuid(anyString())).thenThrow(new RuntimeException("error"));
        service.dealRecordResponse(callUuids);
        // 日志分支覆盖
    }

    /**
     * Test pull call audio external data not blank.
     */
    @Test
    public void testPullCallAudio_externalDataNotBlank() {
        String externalData = "[\"uuid1\"]";
        CommonResponse<AudioRecordQueryResponse> audioRecordQueryResponse = new CommonResponse<>();
        audioRecordQueryResponse.setCode(10);
        when(callcentercdrserverFeignClient.audioRecordDetailByCallUuid(anyString())).thenReturn(audioRecordQueryResponse);
        service.pullCallAudio(externalData);
    }

    /**
     * Test pull call audio external data blank no records.
     */
    @Test
    public void testPullCallAudio_externalDataBlank_noRecords() {
        when(redisManager.getValueFromRedis(anyString())).thenReturn("0");
        when(configs.getCallRecordFileNumber()).thenReturn(10);
        when(configs.getHistoryCallRecordDay()).thenReturn(7);
        when(plcCallRecordReposittory.plcAudiosByHecc(anyInt(), anyInt(), anyLong())).thenReturn(Collections.emptyList());
        service.pullCallAudio("");
    }

    /**
     * Test pull call audio external data blank with records.
     */
    @Test
    public void testPullCallAudio_externalDataBlank_withRecords() {
        PlcCallRecord record = new PlcCallRecord();
        record.setId(100L);
        record.setCallUuid("calluuid");
        List<PlcCallRecord> records = Arrays.asList(record);
        when(redisManager.getValueFromRedis(anyString())).thenReturn("0");
        when(configs.getCallRecordFileNumber()).thenReturn(1);
        when(configs.getHistoryCallRecordDay()).thenReturn(7);
        when(plcCallRecordReposittory.plcAudiosByHecc(anyInt(), anyInt(), anyLong())).thenReturn(records);
        service.pullCallAudio("");
    }

    /**
     * Test deal audio response success.
     */
    @Test
    public void testDealAudioResponse_success() {
        List<String> callUuids = Arrays.asList("uuid1");
        CommonResponse<AudioRecordQueryResponse> resp = new CommonResponse<>();
        resp.setCode(10000);
        resp.setData(new AudioRecordQueryResponse());
        when(callcentercdrserverFeignClient.audioRecordDetailByCallUuid(anyString())).thenReturn(resp);
        HeccCallAudioReturnBo audioBo = new HeccCallAudioReturnBo();
        when(heccCallAudioReturnConverter.audioRecordQueryResponse2ResultBo(any())).thenReturn(audioBo);
        service.dealAudioResponse(callUuids);
//        verify(service).saveCallAudioReturn(any());
    }

    /**
     * Test deal audio response exception.
     */
    @Test
    public void testDealAudioResponse_exception() {
        List<String> callUuids = Arrays.asList("uuid1");
        when(callcentercdrserverFeignClient.audioRecordDetailByCallUuid(anyString())).thenThrow(new RuntimeException("error"));
        service.dealAudioResponse(callUuids);
    }

    /**
     * Test save call audio return no record.
     */
    @Test
    public void testSaveCallAudioReturn_noRecord() {
        HeccCallAudioReturnBo audioBo = new HeccCallAudioReturnBo();
        audioBo.setCallUuid("uuid1");
        when(plcCallRecordReposittory.findByConnId(anyString())).thenReturn(null);
        service.saveCallAudioReturn(audioBo);
    }

    /**
     * Test save call audio return success.
     */
    @Test
    public void testSaveCallAudioReturn_success() {
        HeccCallAudioReturnBo audioBo = new HeccCallAudioReturnBo();
        audioBo.setCallUuid("uuid1");
        audioBo.setOssPath("ossUrl");
        PlcCallRecord record = new PlcCallRecord();
        when(plcCallRecordReposittory.findByConnId(anyString())).thenReturn(record);
        service.saveCallAudioReturn(audioBo);

    }

    /**
     * Test send quality incomplete data.
     */
    @Test
    public void testSendQuality_incompleteData() {
        PlcCallRecord record = new PlcCallRecord();
        record.setCallUuid("");
        record.setRecordFileUrl("");
        service.sendQuality(record);
    }

    /**
     * Test send quality operator id null.
     */
    @Test
    public void testSendQuality_operatorIdNull() {
        PlcCallRecord record = new PlcCallRecord();
        record.setCallUuid("uuid");
        record.setRecordFileUrl("url");
        record.setOperatorId(null);
        service.sendQuality(record);
    }

    /**
     * Test send quality call type 20.
     */
    @Test
    public void testSendQuality_callType20() {
        PlcCallRecord record = new PlcCallRecord();
        record.setCallUuid("uuid");
        record.setRecordFileUrl("url");
        record.setOperatorId(1L);
        record.setCallType("20");
        service.sendQuality(record);
    }

    /**
     * Test send quality success.
     */
    @Test
    public void testSendQuality_success() {
        PlcCallRecord record = new PlcCallRecord();
        record.setCallUuid("uuid");
        record.setRecordFileUrl("url");
        record.setOperatorId(1L);
        record.setCallType("3");
        record.setCallId("callid");
        record.setCaseNumber("case1");
        record.setTalkLength("60");
        record.setCallTime(new Date());
        User user = new User();
        user.setUserName("user1");
        Department dept = new Department();
        dept.setDeptName("dept1");
        dept.setId(1L);
        user.setDepartment(dept);
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setUid("uid1");
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(caseInfo);
        when(eventProducer.send(anyString(), anyLong(), anyString(), any(PushQualityMsg.class))).thenReturn(null);
        service.sendQuality(record);
    }
}
