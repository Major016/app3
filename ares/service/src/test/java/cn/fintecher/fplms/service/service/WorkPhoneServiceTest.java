package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.collectioncore.common.req.MsgInfoReq;
import cn.caijiajia.collectioncore.common.resp.PcPhoneMsgResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.coupon.common.support.ResponseResult;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.contactinfrastructure.common.resp.WorkPhoneDeviceInfo;
import cn.caijiajia.contactinfrastructure.feignclient.CloudWorkPhoneFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.WpTestScene;
import cn.fintecher.fplms.common.enums.WpTestType;
import cn.fintecher.fplms.common.enums.WpTspType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.request.WorkPhoneFeignClientRequest;
import cn.fintecher.fplms.entity.domain.PlcCloudMobileAccount;
import cn.fintecher.fplms.entity.domain.PlcWorkPhoneSuspendRecord;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.CollectionCoreFeignClient;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.feign.WorkPhoneFeignClient;
import cn.fintecher.fplms.service.model.request.SendWorkPhoneMsgRequest;
import cn.fintecher.fplms.service.model.request.SimSendMsgReq;
import cn.fintecher.fplms.service.model.request.TmpltSendMsgReq;
import cn.fintecher.fplms.service.model.response.ChangeWorkPhoneSimSlotResp;
import cn.fintecher.fplms.service.model.response.TmpltReceiveListResponse;
import cn.fintecher.fplms.service.model.response.TmpltSendListResponse;
import cn.fintecher.fplms.service.repository.MobileAccountRepository;
import cn.fintecher.fplms.service.repository.PlcCloudMobileAccountRepository;
import cn.fintecher.fplms.service.repository.PlcWorkPhoneSuspendRecordRepository;
import cn.fintecher.fplms.service.repository.SystemParamRepository;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * WorkPhoneService 单元测试
 */
@RunWith(MockitoJUnitRunner.class)
public class WorkPhoneServiceTest {

    @Mock
    private MobileAccountRepository mobileAccountRepository;

    @Mock
    private CollectionengineFeignClient collectionengineFeignClient;

    @Mock
    private Configs configs;

    @Mock
    private CollectionCoreFeignClient collectionCoreFeignClient;

    @Mock
    private WorkPhoneFeignClient workPhoneFeignClient;

    @Mock
    private PlcWorkPhoneSuspendRecordRepository plcWorkPhoneSuspendRecordRepository;

    @Mock
    private SystemParamRepository systemParamRepository;

    @Mock
    private CollectionFeignClient collectionFeignClient;

    @Mock
    private PlcCloudMobileAccountRepository plcCloudMobileAccountRepository;

    @Mock
    private CloudWorkPhoneFeignClient cloudWorkPhoneFeignClient;

    @InjectMocks
    private WorkPhoneService workPhoneService;

    /**
     * 测试 bulidPlcWorkPhoneSuspendRecord 方法
     */
    @Test
    public void testBuildPlcWorkPhoneSuspendRecord() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserId(1L);
        userModel.setUserName("testUser");

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setDeviceId("device001");
        mobileAccount.setMobileAccount("mobile001");

        // Execute
        PlcWorkPhoneSuspendRecord result = workPhoneService.bulidPlcWorkPhoneSuspendRecord(userModel, mobileAccount);

        // Verify
        Assert.assertNotNull(result);
        Assert.assertEquals(Long.valueOf(1L), result.getOperatorId());
        Assert.assertEquals("13800138000", result.getAni());
        Assert.assertEquals("device001", result.getDeviceId());
        Assert.assertEquals("mobile001", result.getMobileAccount());
        Assert.assertNotNull(result.getSendTime());
    }

    @Test
    public void testChangeSimSlot_Success() {
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setMobileNumber2("13900139000");
        mobileAccount.setCurrentSimSlot(1);

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(mobileAccount);

        ChangeWorkPhoneSimSlotResp resp = workPhoneService.changeSimSlot(userModel, 2);

        Assert.assertEquals(Integer.valueOf(2), resp.getCurrentSimSlot());
        Assert.assertEquals(Integer.valueOf(2), mobileAccount.getCurrentSimSlot());
        verify(mobileAccountRepository).save(mobileAccount);
    }

    @Test
    public void testChangeSimSlot_TargetSlotHasNoPhone() {
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setMobileNumber2("");
        mobileAccount.setCurrentSimSlot(1);

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(mobileAccount);

        try {
            workPhoneService.changeSimSlot(userModel, 2);
            Assert.fail("应该抛出 CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertEquals(1000203, e.getCode());
        }
    }

    /**
     * 测试 simSendMsg 方法 - 用户没有工作手机信息
     */
    @Test
    public void testSimSendMsg_NoMobileAccount() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");
        userModel.setUserId(1L);

        SimSendMsgReq simSendMsgReq = new SimSendMsgReq();
        simSendMsgReq.setOptType(WpTestType.CALL.name());
        simSendMsgReq.setPhone("13900139000");

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(null);

        // Execute & Verify
        try {
            workPhoneService.simSendMsg(simSendMsgReq, userModel);
            Assert.fail("应该抛出 CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertEquals(1000201, e.getCode());
            Assert.assertEquals("您的工作手机已经解绑，请联系管理员！", e.getMessage());
        }
    }

    /**
     * 测试 simSendMsg 方法 - 未配置执行流程Key
     */
    @Test
    public void testSimSendMsg_NoBizKey() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");
        userModel.setUserId(1L);

        SimSendMsgReq simSendMsgReq = new SimSendMsgReq();
        simSendMsgReq.setOptType(WpTestType.CALL.name());
        simSendMsgReq.setPhone("13900139000");

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setDeviceId("device001");
        mobileAccount.setMobileAccount("mobile001");

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(mobileAccount);
        when(plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(anyLong(), anyString(), anyString()))
                .thenReturn(0);
        when(configs.getWorkPhoneSuspendKey()).thenReturn(null);

        // Execute & Verify
        try {
            workPhoneService.simSendMsg(simSendMsgReq, userModel);
            Assert.fail("应该抛出 CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertEquals(1000201, e.getCode());
            Assert.assertEquals("未配置执行流程Key！请联系管理员", e.getMessage());
        }
    }

    /**
     * 测试 simSendMsg 方法 - 策略不允许
     */
    @Test
    public void testSimSendMsg_NotAllowed() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");
        userModel.setUserId(1L);

        SimSendMsgReq simSendMsgReq = new SimSendMsgReq();
        simSendMsgReq.setOptType(WpTestType.CALL.name());
        simSendMsgReq.setPhone("13900139000");

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setDeviceId("device001");
        mobileAccount.setMobileAccount("mobile001");

        RunBizFlowResp runBizFlowResp = new RunBizFlowResp();
        Map<String, Object> facts = new HashMap<>();
        facts.put("is_allow", "N");
        facts.put("refuse_msg", "测试不允许");
        runBizFlowResp.setFacts(facts);

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(mobileAccount);
        when(plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(anyLong(), anyString(), anyString()))
                .thenReturn(0);
        when(configs.getWorkPhoneSuspendKey()).thenReturn("testKey");
        when(collectionengineFeignClient.runBizFlow(any(RunBizFlowReq.class))).thenReturn(runBizFlowResp);

        // Execute & Verify
        try {
            workPhoneService.simSendMsg(simSendMsgReq, userModel);
            Assert.fail("应该抛出 CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertEquals(1000202, e.getCode());
            Assert.assertEquals("测试不允许", e.getMessage());
        }
    }

    /**
     * 测试 simSendMsg 方法 - CALL 类型成功
     */
    @Test
    public void testSimSendMsg_CallSuccess() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");
        userModel.setUserId(1L);

        SimSendMsgReq simSendMsgReq = new SimSendMsgReq();
        simSendMsgReq.setOptType(WpTestType.CALL.name());
        simSendMsgReq.setPhone("13900139000");

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setDeviceId("device001");
        mobileAccount.setMobileAccount("mobile001");

        RunBizFlowResp runBizFlowResp = new RunBizFlowResp();
        Map<String, Object> facts = new HashMap<>();
        facts.put("is_allow", "Y");
        runBizFlowResp.setFacts(facts);

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(mobileAccount);
        when(plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(anyLong(), anyString(), anyString()))
                .thenReturn(0);
        when(configs.getWorkPhoneSuspendKey()).thenReturn("testKey");
        when(collectionengineFeignClient.runBizFlow(any(RunBizFlowReq.class))).thenReturn(runBizFlowResp);
        when(plcWorkPhoneSuspendRecordRepository.save(any(PlcWorkPhoneSuspendRecord.class)))
                .thenReturn(new PlcWorkPhoneSuspendRecord());

        // Execute
        workPhoneService.simSendMsg(simSendMsgReq, userModel);

        // Verify
        verify(workPhoneFeignClient, times(1)).call(any(WorkPhoneFeignClientRequest.class));
        verify(collectionCoreFeignClient, never()).sendWorkPhoneMsg(any(SendWorkPhoneMsgRequest.class));
        verify(plcWorkPhoneSuspendRecordRepository, times(1)).save(any(PlcWorkPhoneSuspendRecord.class));
    }

    /**
     * 测试 simSendMsg 方法 - SMS 类型成功
     */
    @Test
    public void testSimSendMsg_SmsSuccess() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");
        userModel.setUserId(1L);

        SimSendMsgReq simSendMsgReq = new SimSendMsgReq();
        simSendMsgReq.setOptType(WpTestType.SMS.name());

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setDeviceId("device001");
        mobileAccount.setMobileAccount("mobile001");

        RunBizFlowResp runBizFlowResp = new RunBizFlowResp();
        Map<String, Object> facts = new HashMap<>();
        facts.put("is_allow", "Y");
        runBizFlowResp.setFacts(facts);

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(mobileAccount);
        when(plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(anyLong(), anyString(), anyString()))
                .thenReturn(0);
        when(configs.getWorkPhoneSuspendKey()).thenReturn("testKey");
        when(systemParamRepository.findParamValueByParamCode("wpSimSmsTestNo")).thenReturn("10086");
        when(systemParamRepository.findParamValueByParamCode("wpSimSmsTestContent")).thenReturn("测试短信内容");
        when(collectionengineFeignClient.runBizFlow(any(RunBizFlowReq.class))).thenReturn(runBizFlowResp);
        when(plcWorkPhoneSuspendRecordRepository.save(any(PlcWorkPhoneSuspendRecord.class)))
                .thenReturn(new PlcWorkPhoneSuspendRecord());

        // Execute
        workPhoneService.simSendMsg(simSendMsgReq, userModel);

        // Verify
        verify(collectionCoreFeignClient, times(1)).sendWorkPhoneMsg(any(SendWorkPhoneMsgRequest.class));
        verify(workPhoneFeignClient, never()).call(any(WorkPhoneFeignClientRequest.class));
        verify(plcWorkPhoneSuspendRecordRepository, times(1)).save(any(PlcWorkPhoneSuspendRecord.class));
    }

    /**
     * 测试 tmpltSendMsg 方法 - 用户没有工作手机信息
     */
    @Test
    public void testTmpltSendMsg_NoMobileAccount() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");

        TmpltSendMsgReq tmpltSendMsgReq = new TmpltSendMsgReq();
        tmpltSendMsgReq.setTspType(WpTspType.CMCC.name());
        tmpltSendMsgReq.setScene("TEST_SCENE");
        tmpltSendMsgReq.setContent("测试内容");

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(null);

        // Execute & Verify
        try {
            workPhoneService.tmpltSendMsg(tmpltSendMsgReq, userModel);
            Assert.fail("应该抛出 CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertEquals(1000201, e.getCode());
            Assert.assertEquals("您的工作手机已经解绑，请联系管理员！", e.getMessage());
        }
    }

    /**
     * 测试 tmpltSendMsg 方法 - CMCC 类型成功
     */
    @Test
    public void testTmpltSendMsg_CmccSuccess() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");
        userModel.setUserId(1L);

        TmpltSendMsgReq tmpltSendMsgReq = new TmpltSendMsgReq();
        tmpltSendMsgReq.setTspType(WpTspType.CMCC.name());
        tmpltSendMsgReq.setScene("TEST_SCENE");
        tmpltSendMsgReq.setContent("测试内容");

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setDeviceId("device001");
        mobileAccount.setMobileAccount("mobile001");

        RunBizFlowResp runBizFlowResp = new RunBizFlowResp();
        Map<String, Object> facts = new HashMap<>();
        facts.put("is_allow", "Y");
        runBizFlowResp.setFacts(facts);

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(mobileAccount);
        when(plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(anyLong(), anyString(), anyString()))
                .thenReturn(0);
        when(configs.getWorkPhoneSuspendKey()).thenReturn("testKey");
        when(systemParamRepository.findParamValueByParamCode("wpSmsTmplMobile")).thenReturn("10086");
        when(collectionengineFeignClient.runBizFlow(any(RunBizFlowReq.class))).thenReturn(runBizFlowResp);
        when(plcWorkPhoneSuspendRecordRepository.save(any(PlcWorkPhoneSuspendRecord.class)))
                .thenReturn(new PlcWorkPhoneSuspendRecord());

        // Execute
        workPhoneService.tmpltSendMsg(tmpltSendMsgReq, userModel);

        // Verify
        verify(collectionCoreFeignClient, times(1)).sendWorkPhoneMsg(any(SendWorkPhoneMsgRequest.class));
        verify(plcWorkPhoneSuspendRecordRepository, times(1)).save(any(PlcWorkPhoneSuspendRecord.class));
    }

    /**
     * 测试 tmpltSendMsg 方法 - CT 类型成功
     */
    @Test
    public void testTmpltSendMsg_CtSuccess() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");
        userModel.setUserId(1L);

        TmpltSendMsgReq tmpltSendMsgReq = new TmpltSendMsgReq();
        tmpltSendMsgReq.setTspType(WpTspType.CT.name());
        tmpltSendMsgReq.setScene("TEST_SCENE");
        tmpltSendMsgReq.setContent("测试内容");

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setDeviceId("device001");
        mobileAccount.setMobileAccount("mobile001");

        RunBizFlowResp runBizFlowResp = new RunBizFlowResp();
        Map<String, Object> facts = new HashMap<>();
        facts.put("is_allow", "Y");
        runBizFlowResp.setFacts(facts);

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(mobileAccount);
        when(plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(anyLong(), anyString(), anyString()))
                .thenReturn(0);
        when(configs.getWorkPhoneSuspendKey()).thenReturn("testKey");
        when(systemParamRepository.findParamValueByParamCode("wpSmsTmplTelecom")).thenReturn("10000");
        when(collectionengineFeignClient.runBizFlow(any(RunBizFlowReq.class))).thenReturn(runBizFlowResp);
        when(plcWorkPhoneSuspendRecordRepository.save(any(PlcWorkPhoneSuspendRecord.class)))
                .thenReturn(new PlcWorkPhoneSuspendRecord());

        // Execute
        workPhoneService.tmpltSendMsg(tmpltSendMsgReq, userModel);

        // Verify
        verify(collectionCoreFeignClient, times(1)).sendWorkPhoneMsg(any(SendWorkPhoneMsgRequest.class));
    }

    /**
     * 测试 tmpltSendMsg 方法 - CU 类型成功
     */
    @Test
    public void testTmpltSendMsg_CuSuccess() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");
        userModel.setUserId(1L);

        TmpltSendMsgReq tmpltSendMsgReq = new TmpltSendMsgReq();
        tmpltSendMsgReq.setTspType(WpTspType.CU.name());
        tmpltSendMsgReq.setScene("TEST_SCENE");
        tmpltSendMsgReq.setContent("测试内容");

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setDeviceId("device001");
        mobileAccount.setMobileAccount("mobile001");

        RunBizFlowResp runBizFlowResp = new RunBizFlowResp();
        Map<String, Object> facts = new HashMap<>();
        facts.put("is_allow", "Y");
        runBizFlowResp.setFacts(facts);

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(mobileAccount);
        when(plcWorkPhoneSuspendRecordRepository.countWpByOperatorIdAndSceneType(anyLong(), anyString(), anyString()))
                .thenReturn(0);
        when(configs.getWorkPhoneSuspendKey()).thenReturn("testKey");
        when(systemParamRepository.findParamValueByParamCode("wpSmsTmplUnicom")).thenReturn("10010");
        when(collectionengineFeignClient.runBizFlow(any(RunBizFlowReq.class))).thenReturn(runBizFlowResp);
        when(plcWorkPhoneSuspendRecordRepository.save(any(PlcWorkPhoneSuspendRecord.class)))
                .thenReturn(new PlcWorkPhoneSuspendRecord());

        // Execute
        workPhoneService.tmpltSendMsg(tmpltSendMsgReq, userModel);

        // Verify
        verify(collectionCoreFeignClient, times(1)).sendWorkPhoneMsg(any(SendWorkPhoneMsgRequest.class));
    }

    /**
     * 测试 tmpltSendList 方法 - 空列表
     */
    @Test
    public void testTmpltSendList_EmptyList() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserId(1L);

        when(plcWorkPhoneSuspendRecordRepository.getWpByOperatorIdAndTmplt(1L, "AO_CHUANG"))
                .thenReturn(Collections.emptyList());

        // Execute
        List<TmpltSendListResponse> result = workPhoneService.tmpltSendList(userModel);

        // Verify
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
    }

    /**
     * 测试 tmpltSendList 方法 - 有数据
     */
    @Test
    public void testTmpltSendList_WithData() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserId(1L);

        PlcWorkPhoneSuspendRecord record = new PlcWorkPhoneSuspendRecord();
        record.setAni("13800138000");
        record.setDnis("10086");
        record.setContent("测试内容");
        record.setSendTime(new Date());
        record.setTspType(WpTspType.CMCC.name());

        List<PlcWorkPhoneSuspendRecord> records = Arrays.asList(record);

        when(plcWorkPhoneSuspendRecordRepository.getWpByOperatorIdAndTmplt(1L, "AO_CHUANG"))
                .thenReturn(records);

        // Execute
        List<TmpltSendListResponse> result = workPhoneService.tmpltSendList(userModel);

        // Verify
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertNotNull(result.get(0).getAni());
        Assert.assertNotNull(result.get(0).getDnis());
        Assert.assertEquals("测试内容", result.get(0).getContent());
        Assert.assertNotNull(result.get(0).getCreatedAt());
    }

    /**
     * 测试 tmpltReceiveList 方法 - 空列表
     */
    @Test
    public void testTmpltReceiveList_EmptyList() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserId(1L);

        when(plcWorkPhoneSuspendRecordRepository.getWpByOperatorIdAndTmplt(1L, "AO_CHUANG"))
                .thenReturn(Collections.emptyList());

        // Execute
        List<TmpltReceiveListResponse> result = workPhoneService.tmpltReceiveList(userModel);

        // Verify
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
    }

    /**
     * 测试 tmpltReceiveList 方法 - 有数据
     */
    @Test
    public void testTmpltReceiveList_WithData() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserId(1L);

        PlcWorkPhoneSuspendRecord record = new PlcWorkPhoneSuspendRecord();
        record.setAni("13800138000");
        record.setDnis("10086");
        record.setContent("测试内容");

        List<PlcWorkPhoneSuspendRecord> records = Arrays.asList(record);

        PcPhoneMsgResp msgResp = new PcPhoneMsgResp();
        msgResp.setPhone("13800138000");
        msgResp.setDevicePhone("10086");
        msgResp.setMsgContent("回复内容");
        msgResp.setSendOrReceiveDate(System.currentTimeMillis());

        ResultDto<List<PcPhoneMsgResp>> resultDto = new ResultDto<>();
        resultDto.setCode(200);
        resultDto.setData(Arrays.asList(msgResp));

        when(plcWorkPhoneSuspendRecordRepository.getWpByOperatorIdAndTmplt(1L, "AO_CHUANG"))
                .thenReturn(records);
        when(workPhoneFeignClient.getPhoneMsgList(any(MsgInfoReq.class))).thenReturn(resultDto);

        // Execute
        List<TmpltReceiveListResponse> result = workPhoneService.tmpltReceiveList(userModel);

        // Verify
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertNotNull(result.get(0).getAni());
        Assert.assertNotNull(result.get(0).getDnis());
        Assert.assertEquals("回复内容", result.get(0).getContent());
    }

    /**
     * 测试 tmpltReceiveList 方法 - API 返回失败
     */
    @Test
    public void testTmpltReceiveList_ApiFailure() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserId(1L);

        PlcWorkPhoneSuspendRecord record = new PlcWorkPhoneSuspendRecord();
        record.setAni("13800138000");
        record.setDnis("10086");

        List<PlcWorkPhoneSuspendRecord> records = Arrays.asList(record);

        ResultDto<List<PcPhoneMsgResp>> resultDto = new ResultDto<>();
        resultDto.setCode(500);

        when(plcWorkPhoneSuspendRecordRepository.getWpByOperatorIdAndTmplt(1L, "AO_CHUANG"))
                .thenReturn(records);
        when(workPhoneFeignClient.getPhoneMsgList(any(MsgInfoReq.class))).thenReturn(resultDto);

        // Execute
        List<TmpltReceiveListResponse> result = workPhoneService.tmpltReceiveList(userModel);

        // Verify
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
    }

    /**
     * 测试 isSuspend 方法 - 没有工作手机信息
     */
    @Test
    public void testIsSuspend_NoMobileAccount() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(null);
        when(plcCloudMobileAccountRepository.selectByStaffUserName(anyString(), anyInt())).thenReturn(null);

        // Execute
        Map<String, Object> result = workPhoneService.isSuspend(userModel);

        // Verify
        Assert.assertNotNull(result);
        Assert.assertEquals("0", result.get("isSuspend"));
        Assert.assertEquals("0", result.get("cloudIsSuspend"));
    }

    /**
     * 测试 isSuspend 方法 - 短信和话务都未封卡
     */
    @Test
    public void testIsSuspend_NotSuspended() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");

        Map<String, String> smsResult = new HashMap<>();
        smsResult.put("simStatus", "0");

        Map<String, String> callResult = new HashMap<>();
        callResult.put("simStatus", "0");

        ResponseResult<Map<String, String>> smsDto = new ResponseResult<>();
        smsDto.setResult(smsResult);

        ResponseResult<Map<String, String>> callDto = new ResponseResult<>();
        callDto.setResult(callResult);

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(mobileAccount);
        when(collectionFeignClient.getWorkPhoneSmsSuspendStatus("13800138000")).thenReturn(smsDto);
        when(collectionFeignClient.getWorkPhoneCallSuspendStatus("13800138000")).thenReturn(callDto);
        when(plcCloudMobileAccountRepository.selectByStaffUserName(anyString(), anyInt())).thenReturn(null);

        // Execute
        Map<String, Object> result = workPhoneService.isSuspend(userModel);

        // Verify
        Assert.assertNotNull(result);
        Assert.assertEquals("0", result.get("isSuspend"));
    }

    /**
     * 测试 isSuspend 方法 - 短信封卡
     */
    @Test
    public void testIsSuspend_SmsSuspended() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");

        Map<String, String> smsResult = new HashMap<>();
        smsResult.put("simStatus", "1");

        Map<String, String> callResult = new HashMap<>();
        callResult.put("simStatus", "0");

        ResponseResult<Map<String, String>> smsDto = new ResponseResult<>();
        smsDto.setResult(smsResult);

        ResponseResult<Map<String, String>> callDto = new ResponseResult<>();
        callDto.setResult(callResult);

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(mobileAccount);
        when(collectionFeignClient.getWorkPhoneSmsSuspendStatus("13800138000")).thenReturn(smsDto);
        when(collectionFeignClient.getWorkPhoneCallSuspendStatus("13800138000")).thenReturn(callDto);
        when(plcCloudMobileAccountRepository.selectByStaffUserName(anyString(), anyInt())).thenReturn(null);

        // Execute
        Map<String, Object> result = workPhoneService.isSuspend(userModel);

        // Verify
        Assert.assertNotNull(result);
        Assert.assertEquals("1", result.get("isSuspend"));
        List<String> msg = (List<String>) result.get("msg");
        Assert.assertTrue(msg.contains("短信"));
    }

    /**
     * 测试 isSuspend 方法 - 话务封卡
     */
    @Test
    public void testIsSuspend_CallSuspended() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");

        Map<String, String> smsResult = new HashMap<>();
        smsResult.put("simStatus", "0");

        Map<String, String> callResult = new HashMap<>();
        callResult.put("simStatus", "1");

        ResponseResult<Map<String, String>> smsDto = new ResponseResult<>();
        smsDto.setResult(smsResult);

        ResponseResult<Map<String, String>> callDto = new ResponseResult<>();
        callDto.setResult(callResult);

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(mobileAccount);
        when(collectionFeignClient.getWorkPhoneSmsSuspendStatus("13800138000")).thenReturn(smsDto);
        when(collectionFeignClient.getWorkPhoneCallSuspendStatus("13800138000")).thenReturn(callDto);
        when(plcCloudMobileAccountRepository.selectByStaffUserName(anyString(), anyInt())).thenReturn(null);

        // Execute
        Map<String, Object> result = workPhoneService.isSuspend(userModel);

        // Verify
        Assert.assertNotNull(result);
        Assert.assertEquals("1", result.get("isSuspend"));
        List<String> msg = (List<String>) result.get("msg");
        Assert.assertTrue(msg.contains("话务"));
    }

    /**
     * 测试 isSuspend 方法 - 短信和话务都封卡
     */
    @Test
    public void testIsSuspend_BothSuspended() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");

        Map<String, String> smsResult = new HashMap<>();
        smsResult.put("simStatus", "1");

        Map<String, String> callResult = new HashMap<>();
        callResult.put("simStatus", "1");

        ResponseResult<Map<String, String>> smsDto = new ResponseResult<>();
        smsDto.setResult(smsResult);

        ResponseResult<Map<String, String>> callDto = new ResponseResult<>();
        callDto.setResult(callResult);

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(mobileAccount);
        when(collectionFeignClient.getWorkPhoneSmsSuspendStatus("13800138000")).thenReturn(smsDto);
        when(collectionFeignClient.getWorkPhoneCallSuspendStatus("13800138000")).thenReturn(callDto);
        when(plcCloudMobileAccountRepository.selectByStaffUserName(anyString(), anyInt())).thenReturn(null);

        // Execute
        Map<String, Object> result = workPhoneService.isSuspend(userModel);

        // Verify
        Assert.assertNotNull(result);
        Assert.assertEquals("1", result.get("isSuspend"));
        List<String> msg = (List<String>) result.get("msg");
        Assert.assertTrue(msg.contains("短信"));
        Assert.assertTrue(msg.contains("话务"));
    }

    /**
     * 测试 isSuspend 方法 - 云手机封卡
     */
    @Test
    public void testIsSuspend_CloudMobileSuspended() {
        // Setup
        UserModel userModel = new UserModel();
        userModel.setUserName("testUser");

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("13800138000");

        Map<String, String> smsResult = new HashMap<>();
        smsResult.put("simStatus", "0");

        Map<String, String> callResult = new HashMap<>();
        callResult.put("simStatus", "0");

        ResponseResult<Map<String, String>> smsDto = new ResponseResult<>();
        smsDto.setResult(smsResult);

        ResponseResult<Map<String, String>> callDto = new ResponseResult<>();
        callDto.setResult(callResult);

        PlcCloudMobileAccount cloudAccount = PlcCloudMobileAccount.builder()
            .mobileAccount("cloud001")
            .build();

        WorkPhoneDeviceInfo deviceInfo = new WorkPhoneDeviceInfo();
        deviceInfo.setPhone("15800158000");

        cn.caijiajia.contactinfrastructure.common.resp.ResultDto<WorkPhoneDeviceInfo> deviceDto =
            new cn.caijiajia.contactinfrastructure.common.resp.ResultDto<>();
        deviceDto.setData(deviceInfo);

        Map<String, String> cloudSmsResult = new HashMap<>();
        cloudSmsResult.put("simStatus", "1");

        Map<String, String> cloudCallResult = new HashMap<>();
        cloudCallResult.put("simStatus", "0");

        ResponseResult<Map<String, String>> cloudSmsDto = new ResponseResult<>();
        cloudSmsDto.setResult(cloudSmsResult);

        ResponseResult<Map<String, String>> cloudCallDto = new ResponseResult<>();
        cloudCallDto.setResult(cloudCallResult);

        when(mobileAccountRepository.findmobileAccountByStaffUserName("testUser")).thenReturn(mobileAccount);
        when(collectionFeignClient.getWorkPhoneSmsSuspendStatus("13800138000")).thenReturn(smsDto);
        when(collectionFeignClient.getWorkPhoneCallSuspendStatus("13800138000")).thenReturn(callDto);
        when(plcCloudMobileAccountRepository.selectByStaffUserName(anyString(), anyInt())).thenReturn(cloudAccount);
        when(cloudWorkPhoneFeignClient.getDeviceInfo("cloud001")).thenReturn(deviceDto);
        when(collectionFeignClient.getCloudMobileSmsSuspendStatus("15800158000")).thenReturn(cloudSmsDto);
        when(collectionFeignClient.getCloudMobileCallSuspendStatus("15800158000")).thenReturn(cloudCallDto);

        // Execute
        Map<String, Object> result = workPhoneService.isSuspend(userModel);

        // Verify
        Assert.assertNotNull(result);
        Assert.assertEquals("0", result.get("isSuspend"));
        Assert.assertEquals("1", result.get("cloudIsSuspend"));
        List<String> cloudMsg = (List<String>) result.get("cloudMsg");
        Assert.assertTrue(cloudMsg.contains("短信"));
    }
}
