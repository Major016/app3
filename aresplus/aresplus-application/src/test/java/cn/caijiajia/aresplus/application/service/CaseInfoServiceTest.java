package cn.caijiajia.aresplus.application.service;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.service.user.QueueService;
import cn.caijiajia.aresplus.domain.vo.QueueRuleCodeVo;
import cn.caijiajia.aresplus.dto.req.LostContactRepairActionRequest;
import cn.caijiajia.aresplus.dto.req.LostContactSubmitRequest;
import cn.caijiajia.aresplus.dto.resp.LostContactSubmitResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.PersonalContactMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcLostContactBatchMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcLostContactDetailMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonalContact;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcLostContactDetail;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.collectionchannel.dto.resp.repair.RepairLosserResp;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class CaseInfoServiceTest {

    @Test
    public void testCheckSignUsesConfiguredSaltAndMd5Result() throws Exception {
        CaseInfoService service = new CaseInfoService();
        Configs configs = mock(Configs.class);
        EncryptService encryptService = mock(EncryptService.class);
        ReflectionTestUtils.setField(service, "configs", configs);
        ReflectionTestUtils.setField(service, "encryptService", encryptService);

        when(configs.getCommonMd5Key()).thenReturn("salt");
        when(encryptService.encryptByMd5("CASE1231000salt")).thenReturn("sign-ok");

        Method method = CaseInfoService.class.getDeclaredMethod("checkSign", String.class, String.class, String.class);
        method.setAccessible(true);

        boolean matched = (boolean) method.invoke(service, "CASE123", "1000", "sign-ok");
        boolean unmatched = (boolean) method.invoke(service, "CASE123", "1000", "sign-bad");

        Assert.assertTrue(matched);
        Assert.assertFalse(unmatched);
    }

    @Test
    public void testLostContactHelpersReturnExpectedValues() throws Exception {
        CaseInfoService service = new CaseInfoService();
        QueueService queueService = mock(QueueService.class);
        ReflectionTestUtils.setField(service, "queueService", queueService);

        QueueRuleCodeVo queueRuleCodeVo = new QueueRuleCodeVo();
        queueRuleCodeVo.setQueueName("队列A");
        when(queueService.getQueueRuleCodeByRuleCode("R1")).thenReturn(queueRuleCodeVo);

        Method successMethod = CaseInfoService.class.getDeclaredMethod("isLostContactSubmitSuccess", RepairLosserResp.class);
        successMethod.setAccessible(true);
        Method queueMethod = CaseInfoService.class.getDeclaredMethod("getLostContactQueueName", String.class);
        queueMethod.setAccessible(true);
        Method failReasonMethod = CaseInfoService.class.getDeclaredMethod("buildLostContactSubmitFailReason", RepairLosserResp.class);
        failReasonMethod.setAccessible(true);
        Method batchNoMethod = CaseInfoService.class.getDeclaredMethod("generateBatchNo");
        batchNoMethod.setAccessible(true);

        RepairLosserResp okResp = new RepairLosserResp();
        okResp.setCode("000");
        okResp.setMsg("ok");
        RepairLosserResp failResp = new RepairLosserResp();
        failResp.setCode("500");
        failResp.setMsg("失败");

        Assert.assertTrue((boolean) successMethod.invoke(service, okResp));
        Assert.assertFalse((boolean) successMethod.invoke(service, failResp));
        Assert.assertEquals("队列A", queueMethod.invoke(service, "R1"));
        Assert.assertEquals("失败", failReasonMethod.invoke(service, failResp));
        Assert.assertEquals("接口返回为空", failReasonMethod.invoke(service, new Object[]{null}));

        String batchNo = (String) batchNoMethod.invoke(service);
        Assert.assertTrue(batchNo.matches("\\d{17}_[0-9a-f\\-]{8}"));
    }

    @Test
    public void testSubmitLostContactReturnsFalseWhenCaseMissing() {
        CaseInfoService service = new CaseInfoService();
        PlcCaseInfoMapper plcCaseInfoMapper = mock(PlcCaseInfoMapper.class);
        ReflectionTestUtils.setField(service, "plcCaseInfoMapper", plcCaseInfoMapper);
        when(plcCaseInfoMapper.selectByCaseNumber("CASE-404")).thenReturn(null);

        LostContactSubmitRequest request = new LostContactSubmitRequest();
        request.setCaseNumber("CASE-404");
        request.setBaseUserModel(BaseUserModel.builder().userName("tester").userId(1L).build());

        LostContactSubmitResponse response = service.submitLostContact(request);

        Assert.assertFalse(response.getSuccess());
        Assert.assertEquals("案件不存在", response.getMessage());
    }

    @Test
    public void testSubmitLostContactReturnsDuplicateMessageWhenFallbackAndExistingRecord() {
        CaseInfoService service = new CaseInfoService();
        PlcCaseInfoMapper plcCaseInfoMapper = mock(PlcCaseInfoMapper.class);
        PlcLostContactDetailMapper detailMapper = mock(PlcLostContactDetailMapper.class);
        Configs configs = mock(Configs.class);
        ReflectionTestUtils.setField(service, "plcCaseInfoMapper", plcCaseInfoMapper);
        ReflectionTestUtils.setField(service, "plcLostContactDetailMapper", detailMapper);
        ReflectionTestUtils.setField(service, "configs", configs);

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("CASE-001");
        caseInfo.setUid("UID-001");
        when(plcCaseInfoMapper.selectByCaseNumber("CASE-001")).thenReturn(caseInfo);
        when(configs.getLostContactRepairConfig()).thenReturn("");
        when(detailMapper.selectProcessingOrValidRecords("CASE-001"))
                .thenReturn(Collections.singletonList(new PlcLostContactDetail()));

        LostContactSubmitRequest request = new LostContactSubmitRequest();
        request.setCaseNumber("CASE-001");
        request.setBaseUserModel(BaseUserModel.builder().userName("tester").userId(1L).build());

        LostContactSubmitResponse response = service.submitLostContact(request);

        Assert.assertFalse(response.getSuccess());
        Assert.assertEquals("失联辅助不能重复申请！", response.getMessage());
    }

    @Test
    public void testSubmitLostContactPersistsFailedRecordWhenStrategyRefused() {
        CaseInfoService service = new CaseInfoService();
        PlcCaseInfoMapper plcCaseInfoMapper = mock(PlcCaseInfoMapper.class);
        PlcLostContactDetailMapper detailMapper = mock(PlcLostContactDetailMapper.class);
        PlcLostContactBatchMapper batchMapper = mock(PlcLostContactBatchMapper.class);
        PlcUserMapper plcUserMapper = mock(PlcUserMapper.class);
        Configs configs = mock(Configs.class);
        CollectionengineFeignClient collectionengineFeignClient = mock(CollectionengineFeignClient.class);
        ReflectionTestUtils.setField(service, "plcCaseInfoMapper", plcCaseInfoMapper);
        ReflectionTestUtils.setField(service, "plcLostContactDetailMapper", detailMapper);
        ReflectionTestUtils.setField(service, "plcLostContactBatchMapper", batchMapper);
        ReflectionTestUtils.setField(service, "plcUserMapper", plcUserMapper);
        ReflectionTestUtils.setField(service, "configs", configs);
        ReflectionTestUtils.setField(service, "collectionengineFeignClient", collectionengineFeignClient);
        ReflectionTestUtils.setField(service, "queueService", mock(QueueService.class));

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("CASE-002");
        caseInfo.setUid("UID-002");
        caseInfo.setTenantCode("SHUHE");
        caseInfo.setRuleCode("R1");
        when(plcCaseInfoMapper.selectByCaseNumber("CASE-002")).thenReturn(caseInfo);
        when(configs.getLostContactRepairConfig()).thenReturn("biz-key");

        Map<String, Object> facts = new HashMap<>();
        facts.put("is_allow_repair", "N");
        facts.put("refuse_msg", "策略拒绝");
        when(collectionengineFeignClient.runBizFlow(org.mockito.ArgumentMatchers.any()))
                .thenReturn(RunBizFlowResp.builder().facts(facts).build());

        LostContactSubmitRequest request = new LostContactSubmitRequest();
        request.setCaseNumber("CASE-002");
        request.setBaseUserModel(BaseUserModel.builder().userName("tester").userId(2L).build());

        LostContactSubmitResponse response = service.submitLostContact(request);

        Assert.assertFalse(response.getSuccess());
        Assert.assertEquals("FAILED", response.getStatus());
        Assert.assertEquals("策略拒绝", response.getMessage());
        Assert.assertNotNull(response.getBatchNo());
        verify(batchMapper).insert(org.mockito.ArgumentMatchers.any());
        verify(detailMapper).insert(org.mockito.ArgumentMatchers.any());
    }

    @Test
    public void testSubmitLostContactByActionThrowsWhenUidMismatch() {
        CaseInfoService service = new CaseInfoService();
        PlcCaseInfoMapper plcCaseInfoMapper = mock(PlcCaseInfoMapper.class);
        ReflectionTestUtils.setField(service, "plcCaseInfoMapper", plcCaseInfoMapper);

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("CASE-003");
        caseInfo.setUid("UID-REAL");
        when(plcCaseInfoMapper.selectByCaseNumber("CASE-003")).thenReturn(caseInfo);

        LostContactRepairActionRequest request = new LostContactRepairActionRequest();
        request.setCaseNumber("CASE-003");
        request.setUid("UID-WRONG");
        request.setTaskId("task-1");
        request.setBizSerial("biz-1");
        request.setActionSerial("action-1");

        try {
            service.submitLostContactByAction(request);
            Assert.fail("expected CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertTrue(e.getMessage().contains("客户号不存在"));
        }
    }

    @Test
    public void testCheckLostContactRepairStrategyFallsBackWhenBizKeyBlank() throws Exception {
        CaseInfoService service = new CaseInfoService();
        Configs configs = mock(Configs.class);
        ReflectionTestUtils.setField(service, "configs", configs);
        when(configs.getLostContactRepairConfig()).thenReturn("");

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("CASE-FB");
        caseInfo.setUid("UID-FB");

        Object result = invokeCheckLostContactRepairStrategy(service, caseInfo,
                BaseUserModel.builder().userName("tester").userId(1L).build());

        Assert.assertFalse(invokeStrategyBoolean(result, "isAllowed"));
        Assert.assertTrue(invokeStrategyBoolean(result, "isNeedFallback"));
        Assert.assertNull(invokeStrategyString(result, "getRefuseMsg"));
    }

    @Test
    public void testCheckLostContactRepairStrategyRefusesWhenAllowFlagMissing() throws Exception {
        CaseInfoService service = new CaseInfoService();
        Configs configs = mock(Configs.class);
        CollectionengineFeignClient collectionengineFeignClient = mock(CollectionengineFeignClient.class);
        PlcUserMapper plcUserMapper = mock(PlcUserMapper.class);
        QueueService queueService = mock(QueueService.class);
        ReflectionTestUtils.setField(service, "configs", configs);
        ReflectionTestUtils.setField(service, "collectionengineFeignClient", collectionengineFeignClient);
        ReflectionTestUtils.setField(service, "plcUserMapper", plcUserMapper);
        ReflectionTestUtils.setField(service, "queueService", queueService);

        when(configs.getLostContactRepairConfig()).thenReturn("biz-key");
        when(collectionengineFeignClient.runBizFlow(org.mockito.ArgumentMatchers.any()))
                .thenReturn(RunBizFlowResp.builder().facts(new HashMap<>()).build());

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("CASE-REFUSE");
        caseInfo.setUid("UID-REFUSE");
        caseInfo.setTenantCode("SHUHE");

        Object result = invokeCheckLostContactRepairStrategy(service, caseInfo,
                BaseUserModel.builder().userName("tester").userId(2L).build());

        Assert.assertFalse(invokeStrategyBoolean(result, "isAllowed"));
        Assert.assertFalse(invokeStrategyBoolean(result, "isNeedFallback"));
        Assert.assertEquals("系统异常，请联系管理员", invokeStrategyString(result, "getRefuseMsg"));
    }

    @Test
    public void testCheckLostContactRepairStrategyAllowsWhenFactsSayYes() throws Exception {
        CaseInfoService service = new CaseInfoService();
        Configs configs = mock(Configs.class);
        CollectionengineFeignClient collectionengineFeignClient = mock(CollectionengineFeignClient.class);
        PlcUserMapper plcUserMapper = mock(PlcUserMapper.class);
        QueueService queueService = mock(QueueService.class);
        ReflectionTestUtils.setField(service, "configs", configs);
        ReflectionTestUtils.setField(service, "collectionengineFeignClient", collectionengineFeignClient);
        ReflectionTestUtils.setField(service, "plcUserMapper", plcUserMapper);
        ReflectionTestUtils.setField(service, "queueService", queueService);

        Map<String, Object> facts = new HashMap<>();
        facts.put("is_allow_repair", "Y");
        when(configs.getLostContactRepairConfig()).thenReturn("biz-key");
        when(collectionengineFeignClient.runBizFlow(org.mockito.ArgumentMatchers.any()))
                .thenReturn(RunBizFlowResp.builder().facts(facts).build());

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("CASE-ALLOW");
        caseInfo.setUid("UID-ALLOW");
        caseInfo.setTenantCode("SHUHE");
        caseInfo.setRuleCode("R1");

        Object result = invokeCheckLostContactRepairStrategy(service, caseInfo,
                BaseUserModel.builder().userName("tester").userId(3L).build());

        Assert.assertTrue(invokeStrategyBoolean(result, "isAllowed"));
        Assert.assertFalse(invokeStrategyBoolean(result, "isNeedFallback"));
        Assert.assertNull(invokeStrategyString(result, "getRefuseMsg"));
    }

    @Test
    public void testCheckLostContactRepairStrategyFallsBackWhenEngineThrows() throws Exception {
        CaseInfoService service = new CaseInfoService();
        Configs configs = mock(Configs.class);
        CollectionengineFeignClient collectionengineFeignClient = mock(CollectionengineFeignClient.class);
        PlcUserMapper plcUserMapper = mock(PlcUserMapper.class);
        QueueService queueService = mock(QueueService.class);
        ReflectionTestUtils.setField(service, "configs", configs);
        ReflectionTestUtils.setField(service, "collectionengineFeignClient", collectionengineFeignClient);
        ReflectionTestUtils.setField(service, "plcUserMapper", plcUserMapper);
        ReflectionTestUtils.setField(service, "queueService", queueService);

        when(configs.getLostContactRepairConfig()).thenReturn("biz-key");
        when(collectionengineFeignClient.runBizFlow(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new RuntimeException("boom"));

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("CASE-EX");
        caseInfo.setUid("UID-EX");
        caseInfo.setTenantCode("SHUHE");

        Object result = invokeCheckLostContactRepairStrategy(service, caseInfo,
                BaseUserModel.builder().userName("tester").userId(4L).build());

        Assert.assertFalse(invokeStrategyBoolean(result, "isAllowed"));
        Assert.assertTrue(invokeStrategyBoolean(result, "isNeedFallback"));
    }

    @Test
    public void testSubmitLostContactReturnsFailedWhenSelfPhoneMissing() {
        CaseInfoService service = new CaseInfoService();
        PlcCaseInfoMapper plcCaseInfoMapper = mock(PlcCaseInfoMapper.class);
        PlcLostContactDetailMapper detailMapper = mock(PlcLostContactDetailMapper.class);
        PlcLostContactBatchMapper batchMapper = mock(PlcLostContactBatchMapper.class);
        Configs configs = mock(Configs.class);
        CustomerFeignClientProxy customerFeignClientProxy = mock(CustomerFeignClientProxy.class);
        PersonalContactMapper personalContactMapper = mock(PersonalContactMapper.class);
        ReflectionTestUtils.setField(service, "plcCaseInfoMapper", plcCaseInfoMapper);
        ReflectionTestUtils.setField(service, "plcLostContactDetailMapper", detailMapper);
        ReflectionTestUtils.setField(service, "plcLostContactBatchMapper", batchMapper);
        ReflectionTestUtils.setField(service, "configs", configs);
        ReflectionTestUtils.setField(service, "customerFeignClientProxy", customerFeignClientProxy);
        ReflectionTestUtils.setField(service, "personalContactMapper", personalContactMapper);

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("CASE-PHONE");
        caseInfo.setUid("UID-PHONE");
        when(plcCaseInfoMapper.selectByCaseNumber("CASE-PHONE")).thenReturn(caseInfo);
        when(configs.getLostContactRepairConfig()).thenReturn("");
        when(detailMapper.selectProcessingOrValidRecords("CASE-PHONE")).thenReturn(Collections.emptyList());

        CustomerInfoRes customerInfoRes = new CustomerInfoRes();
        customerInfoRes.setIdentificationNo("IDCARD-001");
        when(customerFeignClientProxy.queryCustomerInfo(org.mockito.ArgumentMatchers.any())).thenReturn(customerInfoRes);
        when(personalContactMapper.selectLatestSelfMobileByCaseNumber("CASE-PHONE")).thenReturn(null);

        LostContactSubmitRequest request = new LostContactSubmitRequest();
        request.setCaseNumber("CASE-PHONE");
        request.setBaseUserModel(BaseUserModel.builder().userName("tester").userId(5L).build());

        LostContactSubmitResponse response = service.submitLostContact(request);

        Assert.assertFalse(response.getSuccess());
        Assert.assertEquals("FAILED", response.getStatus());
        Assert.assertEquals("客户手机号信息缺失，无法发起失联修复！", response.getMessage());
        verify(batchMapper).insert(org.mockito.ArgumentMatchers.any());
        verify(detailMapper).insert(org.mockito.ArgumentMatchers.any());
    }

    @Test
    public void testSubmitLostContactByActionThrowsWhenExistingRecordPresent() {
        CaseInfoService service = new CaseInfoService();
        PlcCaseInfoMapper plcCaseInfoMapper = mock(PlcCaseInfoMapper.class);
        PlcLostContactDetailMapper detailMapper = mock(PlcLostContactDetailMapper.class);
        ReflectionTestUtils.setField(service, "plcCaseInfoMapper", plcCaseInfoMapper);
        ReflectionTestUtils.setField(service, "plcLostContactDetailMapper", detailMapper);

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("CASE-DUP");
        caseInfo.setUid("UID-DUP");
        when(plcCaseInfoMapper.selectByCaseNumber("CASE-DUP")).thenReturn(caseInfo);
        when(detailMapper.selectProcessingOrValidRecords("CASE-DUP"))
                .thenReturn(Collections.singletonList(new PlcLostContactDetail()));

        LostContactRepairActionRequest request = new LostContactRepairActionRequest();
        request.setCaseNumber("CASE-DUP");
        request.setUid("UID-DUP");
        request.setTaskId("task-2");
        request.setBizSerial("biz-2");
        request.setActionSerial("action-2");

        try {
            service.submitLostContactByAction(request);
            Assert.fail("expected CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertTrue(e.getMessage().contains("重复发起"));
        }
    }

    @Test
    public void testSubmitLostContactByActionThrowsFailReasonWhenIdentityMissing() {
        CaseInfoService service = new CaseInfoService();
        PlcCaseInfoMapper plcCaseInfoMapper = mock(PlcCaseInfoMapper.class);
        PlcLostContactDetailMapper detailMapper = mock(PlcLostContactDetailMapper.class);
        PlcLostContactBatchMapper batchMapper = mock(PlcLostContactBatchMapper.class);
        PersonalContactMapper personalContactMapper = mock(PersonalContactMapper.class);
        CustomerFeignClientProxy customerFeignClientProxy = mock(CustomerFeignClientProxy.class);
        ReflectionTestUtils.setField(service, "plcCaseInfoMapper", plcCaseInfoMapper);
        ReflectionTestUtils.setField(service, "plcLostContactDetailMapper", detailMapper);
        ReflectionTestUtils.setField(service, "plcLostContactBatchMapper", batchMapper);
        ReflectionTestUtils.setField(service, "personalContactMapper", personalContactMapper);
        ReflectionTestUtils.setField(service, "customerFeignClientProxy", customerFeignClientProxy);

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("CASE-ACT");
        caseInfo.setUid("UID-ACT");
        when(plcCaseInfoMapper.selectByCaseNumber("CASE-ACT")).thenReturn(caseInfo);
        when(detailMapper.selectProcessingOrValidRecords("CASE-ACT")).thenReturn(Collections.emptyList());

        CustomerInfoRes customerInfoRes = new CustomerInfoRes();
        customerInfoRes.setIdentificationNo("");
        when(customerFeignClientProxy.queryCustomerInfo(org.mockito.ArgumentMatchers.any())).thenReturn(customerInfoRes);
        when(personalContactMapper.selectLatestSelfMobileByCaseNumber("CASE-ACT"))
                .thenReturn(PersonalContact.builder().id(10L).contValue("13800000000").build());

        LostContactRepairActionRequest request = new LostContactRepairActionRequest();
        request.setCaseNumber("CASE-ACT");
        request.setUid("UID-ACT");
        request.setTaskId("task-3");
        request.setBizSerial("biz-3");
        request.setActionSerial("action-3");

        try {
            service.submitLostContactByAction(request);
            Assert.fail("expected CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertTrue(e.getMessage().contains("身份证"));
        }
        verify(batchMapper).insert(org.mockito.ArgumentMatchers.any());
        verify(detailMapper).insert(org.mockito.ArgumentMatchers.any());
    }

    @Test
    public void testSubmitLostContactReturnsProcessingWhenRepairSubmitSucceeds() {
        CaseInfoService service = new CaseInfoService();
        PlcCaseInfoMapper plcCaseInfoMapper = mock(PlcCaseInfoMapper.class);
        PlcLostContactDetailMapper detailMapper = mock(PlcLostContactDetailMapper.class);
        PlcLostContactBatchMapper batchMapper = mock(PlcLostContactBatchMapper.class);
        Configs configs = mock(Configs.class);
        CustomerFeignClientProxy customerFeignClientProxy = mock(CustomerFeignClientProxy.class);
        PersonalContactMapper personalContactMapper = mock(PersonalContactMapper.class);
        CollectionChannelFeignClient collectionChannelFeignClient = mock(CollectionChannelFeignClient.class);
        ReflectionTestUtils.setField(service, "plcCaseInfoMapper", plcCaseInfoMapper);
        ReflectionTestUtils.setField(service, "plcLostContactDetailMapper", detailMapper);
        ReflectionTestUtils.setField(service, "plcLostContactBatchMapper", batchMapper);
        ReflectionTestUtils.setField(service, "configs", configs);
        ReflectionTestUtils.setField(service, "customerFeignClientProxy", customerFeignClientProxy);
        ReflectionTestUtils.setField(service, "personalContactMapper", personalContactMapper);
        ReflectionTestUtils.setField(service, "collectionChannelFeignClient", collectionChannelFeignClient);

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("CASE-SUC");
        caseInfo.setUid("UID-SUC");
        when(plcCaseInfoMapper.selectByCaseNumber("CASE-SUC")).thenReturn(caseInfo);
        when(configs.getLostContactRepairConfig()).thenReturn("");
        when(detailMapper.selectProcessingOrValidRecords("CASE-SUC")).thenReturn(Collections.emptyList());

        CustomerInfoRes customerInfoRes = new CustomerInfoRes();
        customerInfoRes.setIdentificationNo("IDCARD-SUC");
        when(customerFeignClientProxy.queryCustomerInfo(org.mockito.ArgumentMatchers.any())).thenReturn(customerInfoRes);
        when(personalContactMapper.selectLatestSelfMobileByCaseNumber("CASE-SUC"))
                .thenReturn(PersonalContact.builder().id(101L).contValue("13800000000").build());

        RepairLosserResp repairResp = new RepairLosserResp();
        repairResp.setCode("000");
        repairResp.setMsg("ok");
        when(collectionChannelFeignClient.repairLosser(org.mockito.ArgumentMatchers.any())).thenReturn(repairResp);

        LostContactSubmitRequest request = new LostContactSubmitRequest();
        request.setCaseNumber("CASE-SUC");
        request.setBaseUserModel(BaseUserModel.builder().userName("tester").userId(6L).build());

        LostContactSubmitResponse response = service.submitLostContact(request);

        Assert.assertTrue(response.getSuccess());
        Assert.assertEquals("PROCESSING", response.getStatus());
        Assert.assertEquals("失联修复报送成功", response.getMessage());
        Assert.assertNotNull(response.getBatchNo());
        verify(batchMapper).insert(org.mockito.ArgumentMatchers.any());
        verify(detailMapper).insert(org.mockito.ArgumentMatchers.any());
    }

    @Test
    public void testSubmitLostContactByActionReturnsBatchNoWhenRepairSubmitSucceeds() {
        CaseInfoService service = new CaseInfoService();
        PlcCaseInfoMapper plcCaseInfoMapper = mock(PlcCaseInfoMapper.class);
        PlcLostContactDetailMapper detailMapper = mock(PlcLostContactDetailMapper.class);
        PlcLostContactBatchMapper batchMapper = mock(PlcLostContactBatchMapper.class);
        PersonalContactMapper personalContactMapper = mock(PersonalContactMapper.class);
        CustomerFeignClientProxy customerFeignClientProxy = mock(CustomerFeignClientProxy.class);
        CollectionChannelFeignClient collectionChannelFeignClient = mock(CollectionChannelFeignClient.class);
        ReflectionTestUtils.setField(service, "plcCaseInfoMapper", plcCaseInfoMapper);
        ReflectionTestUtils.setField(service, "plcLostContactDetailMapper", detailMapper);
        ReflectionTestUtils.setField(service, "plcLostContactBatchMapper", batchMapper);
        ReflectionTestUtils.setField(service, "personalContactMapper", personalContactMapper);
        ReflectionTestUtils.setField(service, "customerFeignClientProxy", customerFeignClientProxy);
        ReflectionTestUtils.setField(service, "collectionChannelFeignClient", collectionChannelFeignClient);

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("CASE-ACT-SUC");
        caseInfo.setUid("UID-ACT-SUC");
        when(plcCaseInfoMapper.selectByCaseNumber("CASE-ACT-SUC")).thenReturn(caseInfo);
        when(detailMapper.selectProcessingOrValidRecords("CASE-ACT-SUC")).thenReturn(Collections.emptyList());

        CustomerInfoRes customerInfoRes = new CustomerInfoRes();
        customerInfoRes.setIdentificationNo("IDCARD-ACT");
        when(customerFeignClientProxy.queryCustomerInfo(org.mockito.ArgumentMatchers.any())).thenReturn(customerInfoRes);
        when(personalContactMapper.selectLatestSelfMobileByCaseNumber("CASE-ACT-SUC"))
                .thenReturn(PersonalContact.builder().id(202L).contValue("13900000000").build());

        RepairLosserResp repairResp = new RepairLosserResp();
        repairResp.setCode("000");
        repairResp.setMsg("ok");
        when(collectionChannelFeignClient.repairLosser(org.mockito.ArgumentMatchers.any())).thenReturn(repairResp);

        LostContactRepairActionRequest request = new LostContactRepairActionRequest();
        request.setCaseNumber("CASE-ACT-SUC");
        request.setUid("UID-ACT-SUC");
        request.setTaskId("task-s");
        request.setBizSerial("biz-s");
        request.setActionSerial("action-s");

        Assert.assertNotNull(service.submitLostContactByAction(request).getBatchNo());
        verify(batchMapper).insert(org.mockito.ArgumentMatchers.any());
        verify(detailMapper).insert(org.mockito.ArgumentMatchers.any());
    }

    @Test
    public void testStrategyCheckResultFactoriesAndLogCtx() throws Exception {
        CaseInfoService service = new CaseInfoService();
        LostContactRepairActionRequest request = new LostContactRepairActionRequest();
        request.setCaseNumber("CASE-L");
        request.setUid("UID-L");
        request.setTaskId("task-l");
        request.setBizSerial("biz-l");
        request.setActionSerial("action-l");

        Method logCtxMethod = CaseInfoService.class.getDeclaredMethod("logCtx", LostContactRepairActionRequest.class);
        logCtxMethod.setAccessible(true);
        String logCtx = (String) logCtxMethod.invoke(service, request);
        Assert.assertTrue(logCtx.contains("caseNumber=CASE-L"));
        Assert.assertTrue(logCtx.contains("uid=UID-L"));

        Class<?> strategyClass = Class.forName("cn.caijiajia.aresplus.application.service.CaseInfoService$StrategyCheckResult");
        Method allowedMethod = strategyClass.getDeclaredMethod("allowed");
        Method refusedMethod = strategyClass.getDeclaredMethod("refused", String.class);
        Method fallbackMethod = strategyClass.getDeclaredMethod("fallback");
        allowedMethod.setAccessible(true);
        refusedMethod.setAccessible(true);
        fallbackMethod.setAccessible(true);

        Object allowed = allowedMethod.invoke(null);
        Object refused = refusedMethod.invoke(null, "拒绝");
        Object fallback = fallbackMethod.invoke(null);

        Assert.assertTrue(invokeStrategyBoolean(allowed, "isAllowed"));
        Assert.assertFalse(invokeStrategyBoolean(refused, "isAllowed"));
        Assert.assertEquals("拒绝", invokeStrategyString(refused, "getRefuseMsg"));
        Assert.assertTrue(invokeStrategyBoolean(fallback, "isNeedFallback"));
    }

    private Object invokeCheckLostContactRepairStrategy(CaseInfoService service, CaseInfo caseInfo,
                                                        BaseUserModel userModel) throws Exception {
        Method method = CaseInfoService.class.getDeclaredMethod("checkLostContactRepairStrategy",
                CaseInfo.class, BaseUserModel.class);
        method.setAccessible(true);
        return method.invoke(service, caseInfo, userModel);
    }

    private boolean invokeStrategyBoolean(Object result, String methodName) throws Exception {
        Method method = result.getClass().getDeclaredMethod(methodName);
        method.setAccessible(true);
        return (boolean) method.invoke(result);
    }

    private String invokeStrategyString(Object result, String methodName) throws Exception {
        Method method = result.getClass().getDeclaredMethod(methodName);
        method.setAccessible(true);
        return (String) method.invoke(result);
    }
}
