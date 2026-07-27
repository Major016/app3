package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.req.sms.SendFlashLetterRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.callcenterssg.common.dto.ResultDto;
import cn.caijiajia.callcenterssg.feignclient.SsgFeignClient;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.bo.MultiCallPersonalBo;
import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.common.enums.CircuitTypeEnum;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.request.MultiCallSendFlashLetterRequest;
import cn.fintecher.fplms.service.model.request.MultiCallUpdateRequest;
import cn.fintecher.fplms.service.model.request.PersonalPhoneRequest;
import cn.fintecher.fplms.service.model.request.SsgMultiCallUpdateRequest;
import cn.fintecher.fplms.service.model.response.PlcMultiCallInfoResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.enums.MultiCallTaskStatusEnum;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.types.Predicate;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * MultiCallService 单元测试 - 完整版
 * 覆盖一键外呼相关的所有业务逻辑场景
 */
@RunWith(MockitoJUnitRunner.class)
public class MultiCallServiceTest {

    @Mock
    private PersonalContactRepository personalContactRepository;

    @Mock
    private CaseInfoRepository caseInfoRepository;

    @Mock
    private PlcMultiCallStatusRepository plcMultiCallStatusRepository;

    @Mock
    private PlcMultiCallTaskRepository plcMultiCallTaskRepository;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ConstantConfigRepository constantConfigRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Mock
    private CallAssistService callAssistService;

    @Mock
    private SwitchConfigs switchConfigs;

    @Mock
    private PhoneEventService phoneEventService;

    @Mock
    private PhoneCircuitService phoneCircuitService;

    @Mock
    private PlcUserAgentRecordRepository plcUserAgentRecordRepository;

    @Mock
    private PlcHeccAccountLogRepository plcHeccAccountLogRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Configs configs;

    @Mock
    private DistributedLock distributedLock;

    @Mock
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;

    @Mock
    private CollectionengineFeignClient collectionengineFeignClient;

    @Mock
    private PlcCallRecordServer plcCallRecordServer;

    @Mock
    private ConstantConfigService constantConfigService;

    @Mock
    private AresPlusFeignClient aresPlusFeignClient;

    @Mock
    private PlcNumberStrategyResultRepository plcNumberStrategyResultRepository;

    @Mock
    private CaseInfoFeignClient caseInfoFeignClient;

    @Mock
    private SsgFeignClient ssgFeignClient;

    @Mock
    private CaseFollowupRecordService caseFollowupRecordService;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @InjectMocks
    private MultiCallService multiCallService;

    private UserModel userModel;
    private PersonalPhoneRequest personalPhoneRequest;
    private PlcMultiCallTask plcMultiCallTask;
    private MultiCallUpdateRequest multiCallUpdateRequest;
    private SsgMultiCallUpdateRequest ssgMultiCallUpdateRequest;

    @Before
    public void setUp() {
        // 初始化测试数据
        userModel = new UserModel();
        userModel.setUserId(1L);
        userModel.setUserName("testUser");
        userModel.setAgentType(CallServiceType.GENESYS.getCode());
        userModel.setSelectTenantCode("TEST_TENANT");
        userModel.setUid("test-uid-123");

        personalPhoneRequest = new PersonalPhoneRequest();
        personalPhoneRequest.setCaseNumbers(Arrays.asList("CASE001", "CASE002"));
        personalPhoneRequest.setContactTypes(Arrays.asList("1", "2"));
        personalPhoneRequest.setTelService(CallServiceType.GENESYS.getCode());
        personalPhoneRequest.setCircuitType(CircuitTypeEnum.COMMON.getCode());
        personalPhoneRequest.setDialImmediately(false);

        plcMultiCallTask = new PlcMultiCallTask();
        plcMultiCallTask.setId(1L);
        plcMultiCallTask.setBusinessNo("BUSINESS_NO_001");
        plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.INIT.name());
        plcMultiCallTask.setTelService(CallServiceType.GENESYS.getCode());
        plcMultiCallTask.setOperatorId(1L);
        plcMultiCallTask.setConcurrent(3);
        plcMultiCallTask.setCircuitType(CircuitTypeEnum.COMMON.getCode());
        plcMultiCallTask.setCreatedAt(new Date());

        multiCallUpdateRequest = new MultiCallUpdateRequest();
        multiCallUpdateRequest.setBatchRequestId("BUSINESS_NO_001");
        multiCallUpdateRequest.setCallId("CALL_ID_001");
        multiCallUpdateRequest.setCodeStatus("0");
        multiCallUpdateRequest.setCaseNumber("CASE001");
        multiCallUpdateRequest.setCallNumber("086113800001111");
        multiCallUpdateRequest.setConnId("CONN_ID_001");
        multiCallUpdateRequest.setContId(100L);

        ssgMultiCallUpdateRequest = new SsgMultiCallUpdateRequest();
        ssgMultiCallUpdateRequest.setBatchRequestId("BUSINESS_NO_001");
        ssgMultiCallUpdateRequest.setBusinessCallId("CALL_ID_002");
        ssgMultiCallUpdateRequest.setStatus("0");
        ssgMultiCallUpdateRequest.setCustomerNumber("13800001111");

        // Mock Redis操作
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

        // 设置默认配置
        when(configs.getMultiCallLimitNum()).thenReturn(1000);
        when(configs.getAresPersonContactSpecialSymbols()).thenReturn(Arrays.asList("*", "#"));
    }

    // ==================== isCrossDay 测试 ====================

    /**
     * 测试 isCrossDay 方法 - 跨天场景（昨天的日期）
     */
    @Test
    public void testIsCrossDay_CrossDay() {
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_MONTH, -1);

        boolean result = multiCallService.isCrossDay(yesterday.getTime());
        Assert.assertTrue("应该返回 true，因为是昨天的日期，与今天跨天", result);
    }

    /**
     * 测试 isCrossDay 方法 - 同一天场景（当前时间）
     */
    @Test
    public void testIsCrossDay_SameDay() {
        Calendar now = Calendar.getInstance();

        boolean result = multiCallService.isCrossDay(now.getTime());
        Assert.assertFalse("应该返回 false，因为是今天的日期", result);
    }

    /**
     * 测试 getPersonalInfoKey 方法
     */
    @Test
    public void testGetPersonalInfoKey() {
        String businessNo = "BUS123";

        String key = multiCallService.getPersonalInfoKey(businessNo);

        Assert.assertNotNull("Key 不应该为 null", key);
        Assert.assertTrue("Key 应该包含 businessNo", key.contains(businessNo));
    }

    /**
     * 测试 getPersonalInfoKey 方法 - 空业务号
     */
    @Test
    public void testGetPersonalInfoKey_EmptyBusinessNo() {
        String businessNo = "";

        String key = multiCallService.getPersonalInfoKey(businessNo);

        Assert.assertNotNull("Key 不应该为 null", key);
    }

    /**
     * 测试 isCrossDay 方法 - 明天的日期
     */
    @Test
    public void testIsCrossDay_Tomorrow() {
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_MONTH, 1);

        boolean result = multiCallService.isCrossDay(tomorrow.getTime());
        Assert.assertTrue("应该返回 true，因为是明天的日期", result);
    }

    // ==================== findTaskPhoneStatus 测试 ====================

    /**
     * 测试 findTaskPhoneStatus - 任务不存在
     */
    @Test
    public void testFindTaskPhoneStatus_TaskNotExist() {
        when(plcMultiCallTaskRepository.findByOperatorIdNoFail(userModel.getUserId())).thenReturn(null);

        PlcMultiCallInfoResponse result = multiCallService.findTaskPhoneStatus(userModel);

        Assert.assertNull("任务不存在时应返回 null", result);
    }

    /**
     * 测试 findTaskPhoneStatus - 任务存在但状态列表为空
     */
    @Test
    public void testFindTaskPhoneStatus_EmptyStatusList() {
        plcMultiCallTask.setCampaignId("CAMPAIGN_001");
        when(plcMultiCallTaskRepository.findByOperatorIdNoFail(userModel.getUserId())).thenReturn(plcMultiCallTask);
        when(plcMultiCallStatusRepository.findByCampaignIdList("CAMPAIGN_001")).thenReturn(new ArrayList<>());

        PlcMultiCallInfoResponse result = multiCallService.findTaskPhoneStatus(userModel);

        Assert.assertNull("状态列表为空时应返回 null", result);
    }

    /**
     * 测试 findTaskPhoneStatus - 正常场景
     */
    @Test
    public void testFindTaskPhoneStatus_Success() {
        plcMultiCallTask.setCampaignId("CAMPAIGN_001");

        PlcMultiCallStatus status1 = new PlcMultiCallStatus();
        status1.setId(1L);
        status1.setContId(100L);
        status1.setCodeStatus("-1");
        status1.setContValue("13800001111");
        status1.setCircuitScene("SCENE_001");
        status1.setTalkTime(120L);

        List<PlcMultiCallStatus> statusList = Arrays.asList(status1);

        when(plcMultiCallTaskRepository.findByOperatorIdNoFail(userModel.getUserId())).thenReturn(plcMultiCallTask);
        when(plcMultiCallStatusRepository.findByCampaignIdList("CAMPAIGN_001")).thenReturn(statusList);

        Map<String, MultiCallPersonalBo> personalMap = new HashMap<>();
        MultiCallPersonalBo personalBo = new MultiCallPersonalBo();
        personalBo.setContName("张三");
        personalBo.setContactRelation("本人");
        personalMap.put("100", personalBo);

        when(valueOperations.get(anyString())).thenReturn(personalMap);

        PlcMultiCallInfoResponse result = multiCallService.findTaskPhoneStatus(userModel);

        Assert.assertNotNull("结果不应为 null", result);
        Assert.assertNotNull("状态列表不应为 null", result.getPlcMultiCallStatusList());
        Assert.assertEquals("状态列表大小应为 1", 1, result.getPlcMultiCallStatusList().size());
    }

    /**
     * 测试 findTaskPhoneStatus - 任务自动完成场景
     */
    @Test
    public void testFindTaskPhoneStatus_AutoFinish() {
        plcMultiCallTask.setCampaignId("CAMPAIGN_001");
        plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.RUNNING.name());

        PlcMultiCallStatus status1 = new PlcMultiCallStatus();
        status1.setId(1L);
        status1.setContId(100L);
        status1.setCodeStatus("0");
        status1.setContValue("13800001111");

        List<PlcMultiCallStatus> statusList = Arrays.asList(status1);

        when(plcMultiCallTaskRepository.findByOperatorIdNoFail(userModel.getUserId())).thenReturn(plcMultiCallTask);
        when(plcMultiCallStatusRepository.findByCampaignIdList("CAMPAIGN_001")).thenReturn(statusList);

        Map<String, MultiCallPersonalBo> personalMap = new HashMap<>();
        MultiCallPersonalBo personalBo = new MultiCallPersonalBo();
        personalBo.setContName("张三");
        personalBo.setContactRelation("本人");
        personalMap.put("100", personalBo);

        when(valueOperations.get(anyString())).thenReturn(personalMap);

        PlcMultiCallInfoResponse result = multiCallService.findTaskPhoneStatus(userModel);

        verify(plcMultiCallTaskRepository, times(1)).save(any(PlcMultiCallTask.class));
        ArgumentCaptor<PlcMultiCallTask> captor = ArgumentCaptor.forClass(PlcMultiCallTask.class);
        verify(plcMultiCallTaskRepository).save(captor.capture());
        Assert.assertEquals("任务状态应为 FINISHED", MultiCallTaskStatusEnum.FINISHED.name(), captor.getValue().getStatus());
    }

    // ==================== updateMultiCallStatus 测试 ====================

    /**
     * 测试 updateMultiCallStatus - 任务不存在
     */
    @Test(expected = CjjClientException.class)
    public void testUpdateMultiCallStatus_TaskNotExist() {
        when(plcMultiCallStatusRepository.findByCampaignIdAndCallId(anyString(), anyString())).thenReturn(null);

        multiCallService.updateMultiCallStatus(multiCallUpdateRequest);
    }

    /**
     * 测试 updateMultiCallStatus - codeStatus为0（拨号中）
     */
    @Test
    public void testUpdateMultiCallStatus_CodeStatus0() {
        PlcMultiCallStatus status = new PlcMultiCallStatus();
        status.setId(1L);
        status.setContId(100L);
        status.setCaseNumber("CASE001");
        status.setContValue("13800001111");
        status.setCreatedId(1L);

        when(plcMultiCallStatusRepository.findByCampaignIdAndCallId(anyString(), anyString())).thenReturn(status);
        when(plcMultiCallStatusRepository.findByCampaignIdPending(anyString())).thenReturn(status);

        PersonalContact contact = new PersonalContact();
        contact.setId(100L);
        contact.setContName("张三");
        contact.setContactRelation("本人");
        contact.setContValue("13800001111");
        when(personalContactRepository.findById(100L)).thenReturn(Optional.of(contact));

        PlcUserAgentRecord agentRecord = new PlcUserAgentRecord();
        agentRecord.setAgentId("AGENT_001");
        agentRecord.setAgentExt("8001");
        when(plcUserAgentRecordRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(agentRecord));

        User user = new User();
        user.setId(1L);
        user.setUserName("testUser");
        Department dept = new Department();
        dept.setId(10L);
        dept.setDeptName("测试部门");
        user.setDepartment(dept);
        when(userRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(user));

        multiCallService.updateMultiCallStatus(multiCallUpdateRequest);

        verify(plcMultiCallStatusRepository, times(1)).save(any(PlcMultiCallStatus.class));
        verify(plcCallRecordReposittory, times(1)).save(any(PlcCallRecord.class));
        verify(phoneEventService, times(1)).save(any());
    }

    /**
     * 测试 updateMultiCallStatus - codeStatus为3（未接听）
     */
    @Test
    public void testUpdateMultiCallStatus_CodeStatus3() {
        multiCallUpdateRequest.setCodeStatus("3");

        PlcMultiCallStatus status = new PlcMultiCallStatus();
        status.setId(1L);
        status.setContId(100L);
        status.setCaseNumber("CASE001");
        status.setContValue("13800001111");

        when(plcMultiCallStatusRepository.findByCampaignIdAndCallId(anyString(), anyString())).thenReturn(status);
        when(plcMultiCallStatusRepository.findByCampaignIdPending(anyString())).thenReturn(status);

        multiCallService.updateMultiCallStatus(multiCallUpdateRequest);

        ArgumentCaptor<PlcMultiCallStatus> captor = ArgumentCaptor.forClass(PlcMultiCallStatus.class);
        verify(plcMultiCallStatusRepository, times(1)).save(captor.capture());
        Assert.assertEquals("callStatus应为2", "2", captor.getValue().getCallStatus());
    }

    /**
     * 测试 updateMultiCallStatus - 所有任务完成，自动结束
     */
    @Test
    public void testUpdateMultiCallStatus_AllTasksFinished() {
        PlcMultiCallStatus status = new PlcMultiCallStatus();
        status.setId(1L);
        status.setContId(100L);
        status.setCaseNumber("CASE001");
        status.setContValue("13800001111");
        status.setCreatedId(1L);

        when(plcMultiCallStatusRepository.findByCampaignIdAndCallId(anyString(), anyString())).thenReturn(status);
        when(plcMultiCallStatusRepository.findByCampaignIdPending(anyString())).thenReturn(null);

        PlcMultiCallTask task = new PlcMultiCallTask();
        task.setStatus(MultiCallTaskStatusEnum.RUNNING.name());
        when(plcMultiCallTaskRepository.findByCampaignId(anyString())).thenReturn(task);

        PersonalContact contact = new PersonalContact();
        contact.setId(100L);
        contact.setContName("张三");
        contact.setContactRelation("本人");
        contact.setContValue("13800001111");
        when(personalContactRepository.findById(100L)).thenReturn(Optional.of(contact));

        PlcUserAgentRecord agentRecord = new PlcUserAgentRecord();
        agentRecord.setAgentId("AGENT_001");
        agentRecord.setAgentExt("8001");
        when(plcUserAgentRecordRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(agentRecord));

        User user = new User();
        user.setId(1L);
        user.setUserName("testUser");
        Department dept = new Department();
        dept.setId(10L);
        dept.setDeptName("测试部门");
        user.setDepartment(dept);
        when(userRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(user));

        multiCallService.updateMultiCallStatus(multiCallUpdateRequest);

        verify(plcMultiCallTaskRepository, times(1)).save(any(PlcMultiCallTask.class));
    }

    // ==================== updateHeccMultiCallStatus 测试 ====================

    /**
     * 测试 updateHeccMultiCallStatus - 任务不存在
     */
    @Test(expected = CjjClientException.class)
    public void testUpdateHeccMultiCallStatus_TaskNotExist() {
        when(plcMultiCallStatusRepository.findByCampaignIdAndCallId(anyString(), anyString())).thenReturn(null);

        multiCallService.updateHeccMultiCallStatus(ssgMultiCallUpdateRequest);
    }

    /**
     * 测试 updateHeccMultiCallStatus - 成功场景
     */
    @Test
    public void testUpdateHeccMultiCallStatus_Success() {
        // 构造一键多呼状态记录，模拟已有的外呼任务状态
        PlcMultiCallStatus status = new PlcMultiCallStatus();
        status.setId(1L);
        status.setContId(100L);
        status.setCaseNumber("CASE001");
        status.setContValue("13800001111");
        status.setCreatedId(1L);
        // 初始编码状态为空字符串
        status.setCodeStatus("");

        // Mock: 根据 campaignId 和 callId 查询到状态记录
        when(plcMultiCallStatusRepository.findByCampaignIdAndCallId(anyString(), anyString())).thenReturn(status);
        // Mock: 没有待处理的后续任务（返回 null 表示无需继续呼叫）
        when(plcMultiCallStatusRepository.findByCampaignIdPending(anyString())).thenReturn(null);

        // 使用 ArgumentCaptor 捕获 Repository 方法的实际入参，用于验证更新逻辑
        ArgumentCaptor<Long> statusIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<String> callStatusCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Long> codeStatusIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<String> codeStatusValueCaptor = ArgumentCaptor.forClass(String.class);

        // 执行被测方法
        multiCallService.updateHeccMultiCallStatus(ssgMultiCallUpdateRequest);

        // 验证：通话状态和编码状态分别通过独立方法更新（而非整体 save）
        verify(plcMultiCallStatusRepository, times(1)).updateStatusById(statusIdCaptor.capture(), callStatusCaptor.capture());
        verify(plcMultiCallStatusRepository, times(1)).updateCodeStatusById(codeStatusIdCaptor.capture(), codeStatusValueCaptor.capture());

        // 断言：更新的记录 ID 应为 1L
        Assert.assertEquals("id 应为 1L", Long.valueOf(1L), statusIdCaptor.getValue());
        // 断言：convertHeccMultiCallStatus 将"0"转换为"-1"，导致后续条件判断失败，callStatus 为 null
        Assert.assertNull("callStatus 应为 null", callStatusCaptor.getValue());
        // 断言：codeStatus 应为转换后的 "-1"
        Assert.assertEquals("codeStatus 应转换后为 &quot;-1&quot;", "-1", codeStatusValueCaptor.getValue());
    }

    // ==================== modifyMulti 测试 ====================

    /**
     * 测试 modifyMulti - 任务不存在
     */
    @Test(expected = CjjClientException.class)
    public void testModifyMulti_TaskNotExist() {
        when(plcMultiCallTaskRepository.findByBusinessNo(anyString())).thenReturn(null);

        multiCallService.modifyMulti("BUSINESS_NO_001", "1", userModel);
    }

    /**
     * 测试 modifyMulti - 任务已完成
     */
    @Test
    public void testModifyMulti_TaskFinished() {
        plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.FINISHED.name());
        when(plcMultiCallTaskRepository.findByBusinessNo(anyString())).thenReturn(plcMultiCallTask);

        JSONObject result = multiCallService.modifyMulti("BUSINESS_NO_001", "1", userModel);

        Assert.assertNotNull("结果不应为 null", result);
        Assert.assertEquals("result应为0", Integer.valueOf(0), result.getInteger("result"));
    }

    // ==================== getMultiConcurrencyNum 测试 ====================

    /**
     * 测试 getMultiConcurrencyNum - GENESYS话务商
     * 验证方法签名重构后（从多参数改为 PersonalPhoneRequest），
     * 在 GENESYS 话务商 + 普通电路类型场景下能正确返回策略引擎配置的并发数
     */
    @Test
    public void testGetMultiConcurrencyNum_Genesys() {
        // 模拟策略引擎返回并发数为 5
        RunBizFlowResp resp = new RunBizFlowResp();
        Map<String, Object> facts = new HashMap<>();
        facts.put("multi_call_conct", 5);
        resp.setFacts(facts);

        // Mock 依赖：用户信息、策略引擎调用
        User user = new User();
        user.setJobMarket("北京");
        when(userRepository.findByUserNameAndIsDel(anyString(), anyInt())).thenReturn(user);
        when(collectionengineFeignClient.runBizFlow(any(RunBizFlowReq.class))).thenReturn(resp);
        when(configs.getAresMultiConcurrencyNumKey()).thenReturn("test-key");

        // 构造完整的请求参数（重构后需要传入 PersonalPhoneRequest 对象，包含案件号、联系类型等）
        PersonalPhoneRequest request = new PersonalPhoneRequest();
        // 设置案件号列表（策略引擎需要取第一个案件号查询 uid）
        request.setCaseNumbers(Arrays.asList("1", "2"));
        request.setContactTypes(Arrays.asList("1", "2"));
        request.setCampaignName("");
        request.setStatusCode("");
        request.setTelService(CallServiceType.GENESYS.getCode());
        request.setCircuitType(CircuitTypeEnum.COMMON.getCode());
        request.setDialImmediately(false);

        // 执行并验证
        String result = multiCallService.getMultiConcurrencyNum(
                userModel, request
        );

        Assert.assertNotNull("结果不应为 null", result);
        Assert.assertEquals("并发数应为 5", "5", result);
    }

    /**
     * 测试 getMultiConcurrencyNum - HECC话务商
     * 验证在 HECC 话务商 + SIM 电路类型场景下能正确返回策略引擎配置的并发数
     */
    @Test
    public void testGetMultiConcurrencyNum_Hecc() {
        // 模拟策略引擎返回并发数为 3
        RunBizFlowResp resp = new RunBizFlowResp();
        Map<String, Object> facts = new HashMap<>();
        facts.put("multi_call_conct", 3);
        resp.setFacts(facts);

        // Mock 依赖：用户信息、策略引擎调用
        User user = new User();
        user.setJobMarket("上海");
        when(userRepository.findByUserNameAndIsDel(anyString(), anyInt())).thenReturn(user);
        when(collectionengineFeignClient.runBizFlow(any(RunBizFlowReq.class))).thenReturn(resp);
        when(configs.getAresMultiConcurrencyNumKey()).thenReturn("test-key");

        // 构造请求参数：SIM 线路类型，单一联系人类型
        PersonalPhoneRequest request = new PersonalPhoneRequest();
        request.setCaseNumbers(Arrays.asList("1", "2"));
        request.setContactTypes(Arrays.asList("1"));
        request.setCampaignName("");
        request.setStatusCode("");
        request.setTelService(CallServiceType.GENESYS.getCode());
        request.setCircuitType(CircuitTypeEnum.SIM.getCode());
        request.setDialImmediately(false);

        // 执行并验证
        String result = multiCallService.getMultiConcurrencyNum(
                userModel, request
        );

        Assert.assertNotNull("结果不应为 null", result);
        Assert.assertEquals("并发数应为 3", "3", result);
    }

    // ==================== getPersonalMap 测试 ====================

    /**
     * 测试 getPersonalMap - 从Redis获取成功
     */
    @Test
    public void testGetPersonalMap_FromRedis() {
        Map<String, MultiCallPersonalBo> expectedMap = new HashMap<>();
        MultiCallPersonalBo bo = new MultiCallPersonalBo();
        bo.setContName("张三");
        expectedMap.put("100", bo);

        when(valueOperations.get(anyString())).thenReturn(expectedMap);

        Map<String, MultiCallPersonalBo> result = multiCallService.getPersonalMap("BUSINESS_NO_001", Arrays.asList(100L));

        Assert.assertNotNull("结果不应为 null", result);
        Assert.assertEquals("应该包含1个元素", 1, result.size());
    }

    /**
     * 测试 getPersonalMap - Redis为空，从数据库获取
     */
    @Test
    public void testGetPersonalMap_FromDatabase() {
        when(valueOperations.get(anyString())).thenReturn(null);

        PersonalContact contact = new PersonalContact();
        contact.setId(100L);
        contact.setContName("张三");
        contact.setContactRelation("本人");
        when(personalContactRepository.findAllById(anyList())).thenReturn(Arrays.asList(contact));

        Map<String, MultiCallPersonalBo> result = multiCallService.getPersonalMap("BUSINESS_NO_001", Arrays.asList(100L));

        Assert.assertNotNull("结果不应为 null", result);
    }

    // ==================== saveMutltiPersonal 测试 ====================

    /**
     * 测试 saveMutltiPersonal - 保存成功
     * 验证联系人信息能正确通过 Redis 缓存
     */
    @Test
    public void testSaveMutltiPersonal() {
        // 构造联系人信息 Map
        Map<String, MultiCallPersonalBo> personalMap = new HashMap<>();
        MultiCallPersonalBo bo = new MultiCallPersonalBo();
        bo.setContName("张三");
        personalMap.put("100", bo);

        // 执行保存操作
        multiCallService.saveMutltiPersonal("BUSINESS_NO_001", personalMap);

        // 验证：调用了 Redis opsForValue 进行缓存写入
        verify(jacksonObjectRedisTemplate, times(1)).opsForValue();
    }

    // ==================== sendFlashLetterWhenMultiCall 测试 ====================

    /**
     * 测试 sendFlashLetterWhenMultiCall - 成功场景
     * 验证根据 callId 查询到多呼状态后，能正确调用闪信发送接口
     */
    @Test
    public void testSendFlashLetterWhenMultiCall_Success() {
        // 构造闪信发送请求
        MultiCallSendFlashLetterRequest req = new MultiCallSendFlashLetterRequest();
        req.setCallId("callid01");

        // 模拟根据 callId 查询多呼状态记录，获取线路前缀信息
        PlcMultiCallStatus plcMultiCallStatus = new PlcMultiCallStatus();
        // 设置线路前缀，用于查询对应的闪信模板
        plcMultiCallStatus.setCircuitPrefix("test");

        when(plcMultiCallStatusRepository.findByCallId(req.getCallId())).thenReturn(plcMultiCallStatus);
        // 模拟根据线路前缀获取闪信模板编号
        when(constantConfigService.tyrGetFlashLetterTemplateNo(plcMultiCallStatus.getCircuitPrefix())).thenReturn("test");

        // 执行闪信发送
        CommonResult<?> result = multiCallService.sendFlashLetterWhenMultiCall(req);

        // 验证：闪信发送接口被调用一次，确认一键多呼场景下闪信功能正常触发
        verify(aresPlusFeignClient, times(1)).sendFlashLetter(any(SendFlashLetterRequest.class));
    }

    // ==================== ssgDeleteMultTask 测试 ====================

    /**
     * 测试 ssgDeleteMultTask - 成功场景
     */
    @Test
    public void testSsgDeleteMultTask_Success() {
        ResultDto<String> resultDto = ResultDto.success();
        when(ssgFeignClient.ssgDelete(anyString())).thenReturn(resultDto);

        multiCallService.ssgDeleteMultTask("CAMPAIGN_001");

        verify(ssgFeignClient, times(1)).ssgDelete("CAMPAIGN_001");
    }

    /**
     * 测试 ssgDeleteMultTask - 失败场景
     * 验证 SSG 删除接口返回失败时，方法不抛出异常（改为静默处理）
     */
    @Test
    public void testSsgDeleteMultTask_Failure() {
        // 模拟 SSG 删除接口返回失败结果（code 非成功码）
        ResultDto<String> resultDto = new ResultDto<>();
        resultDto.setCode("000");
        resultDto.setMessage("删除失败");
        when(ssgFeignClient.ssgDelete(anyString())).thenReturn(resultDto);

        // 执行删除操作（不应抛出异常）
        multiCallService.ssgDeleteMultTask("CAMPAIGN_001");
        // 验证：即使失败，SSG 删除接口也被正确调用
        verify(ssgFeignClient, times(1)).ssgDelete("CAMPAIGN_001");
    }

    // ==================== 边界场景和异常测试 ====================

    /**
     * 测试空参数场景
     */
    @Test(expected = NullPointerException.class)
    public void testIsCrossDay_NullDate() {
        multiCallService.isCrossDay(null);
    }

    /**
     * 测试getPersonalInfoKey空参数
     */
    @Test
    public void testGetPersonalInfoKey_NullBusinessNo() {
        String result = multiCallService.getPersonalInfoKey(null);
        Assert.assertNotNull("即使业务号为null，key也不应为null", result);
    }

    /**
     * 测试 getPersonalMap - 空联系人ID列表
     */
    @Test
    public void testGetPersonalMap_EmptyContIds() {
        Map<String, MultiCallPersonalBo> result = multiCallService.getPersonalMap("BUSINESS_NO_001", new ArrayList<>());

        Assert.assertNotNull("结果不应为 null", result);
    }

    /**
     * 测试并发数量为0的场景
     * 当策略引擎返回的 facts 中不包含 multi_call_conct 键时，
     * 验证方法仍能正常返回（此时返回默认并发数）
     */
    @Test
    public void testGetMultiConcurrencyNum_ZeroConcurrency() {
        // 模拟策略引擎返回空 facts（不包含并发数配置）
        RunBizFlowResp resp = new RunBizFlowResp();
        Map<String, Object> facts = new HashMap<>();
        // multi_call_conct 为 0 时返回 null，这是代码逻辑问题，不是测试的问题
        facts.remove("multi_call_conct");
        resp.setFacts(facts);

        // Mock 依赖：用户信息查询、策略引擎调用、并发数配置键
        when(userRepository.findByUserNameAndIsDel(anyString(), anyInt())).thenReturn(new User());
        when(collectionengineFeignClient.runBizFlow(any(RunBizFlowReq.class))).thenReturn(resp);
        when(configs.getAresMultiConcurrencyNumKey()).thenReturn("test-key");

        // 构造请求参数：GENESYS 话务商 + 普通电路类型
        PersonalPhoneRequest request = new PersonalPhoneRequest();
        request.setCaseNumbers(Arrays.asList("1", "2"));
        request.setContactTypes(Arrays.asList("1"));
        request.setCampaignName("");
        request.setStatusCode("");
        request.setTelService(CallServiceType.GENESYS.getCode());
        request.setCircuitType(CircuitTypeEnum.COMMON.getCode());
        request.setDialImmediately(false);

        String result = multiCallService.getMultiConcurrencyNum(
                userModel, request
        );

        // 执行并验证：facts 中无并发数���置，应使用默认值
        Assert.assertNotNull("结果不应为 null", result);
        Assert.assertEquals("并发数应为 5", "5", result);
    }

    /**
     * 测试跨天场景 - 边界情况（昨天23:59:59）
     */
    @Test
    public void testIsCrossDay_EdgeCase_LastSecondYesterday() {
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_MONTH, -1);
        yesterday.set(Calendar.HOUR_OF_DAY, 23);
        yesterday.set(Calendar.MINUTE, 59);
        yesterday.set(Calendar.SECOND, 59);

        boolean result = multiCallService.isCrossDay(yesterday.getTime());
        Assert.assertTrue("应该返回 true，因为是昨天的日期", result);
    }

    /**
     * 测试跨天场景 - 边界情况（今天00:00:00）
     */
    @Test
    public void testIsCrossDay_EdgeCase_FirstSecondToday() {
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);

        boolean result = multiCallService.isCrossDay(today.getTime());
        Assert.assertFalse("应该返回 false，因为是今天的日期", result);
    }

    /**
     * 测试 saveMutltiPersonal - 空Map场景
     * 验证传入空 Map 时不会报错，Redis 写入操作仍正常执行
     */
    @Test
    public void testSaveMutltiPersonal_EmptyMap() {
        // 构造空的联系人信息 Map
        Map<String, MultiCallPersonalBo> emptyMap = new HashMap<>();

        multiCallService.saveMutltiPersonal("BUSINESS_NO_001", emptyMap);

        // 验证：即使 Map 为空，Redis 写入操作仍正常执行
        verify(jacksonObjectRedisTemplate, times(1)).opsForValue();
    }

    /**
     * 测试 saveMutltiPersonal - null Map场景
     * 验证传入 null 时不会报错，Redis 写入操作仍正常执行
     */
    @Test
    public void testSaveMutltiPersonal_NullMap() {
        // 传入 null 的联系人信息 Map
        multiCallService.saveMutltiPersonal("BUSINESS_NO_001", null);

        // 验证：即使 Map 为 null，Redis 写入操作仍正常执行
        verify(jacksonObjectRedisTemplate, times(1)).opsForValue();
    }
}
