package cn.fintecher.fplms.service.service.caseimport.impl;

import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.SystemParam;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.CaseImportManualRequest;
import cn.fintecher.fplms.service.model.response.CaseImportManualResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.CaseInfoService;
import com.querydsl.core.BooleanBuilder;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
@RunWith(MockitoJUnitRunner.class)
public class CaseImportServiceImplTest {


    @Mock
    private SystemParamRepository systemParamRepository;

    @Mock
    private PlcAiToManualRecordRepository plcAiToManualRecordRepository;

    @Mock
    private RuleCodeRepository ruleCodeRepository;

    @Mock
    private Configs configs;

    @Mock
    private DistributedLock distributedLock;
    @Mock
    private CaseInfoRepository caseInfoRepository;

    @InjectMocks
    private CaseImportServiceImpl caseImportServiceImpl;

    public CaseImportServiceImplTest() {
    }



    @Test
    public void testCaseToManual() throws Exception {
        CaseImportManualRequest request = new CaseImportManualRequest();
        request.setBizNo("123");
        request.setCaseNumber("123");
        request.setUid("AI_PLANT");
        request.setScene("123");



        // Mock systemParamRepository
        SystemParam aiImportTransferTime = new SystemParam();
        aiImportTransferTime.setParamCode(Constants.AI_IMPORT_TRANSFER_TIME);
        aiImportTransferTime.setParamStatus(CommonState.ENABLED);
        aiImportTransferTime.setParamValue("00:00-23:59");
        when(systemParamRepository.findFirstByParamCodeAndParamStatus(Constants.AI_IMPORT_TRANSFER_TIME, CommonState.ENABLED)).thenReturn(aiImportTransferTime);

        // Mock ruleCodeRepository
        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCategory(RuleCategory.AI);

        // Mock plcAiToManualRecord
        PlcAiToManualRecord plcAiToManualRecord = new PlcAiToManualRecord();
        when(plcAiToManualRecordRepository.findOne(QPlcAiToManualRecord.plcAiToManualRecord.bizNo.eq(request.getBizNo()))).thenReturn(Optional.of(plcAiToManualRecord));
        caseImportServiceImpl.caseToManual(request);
    }


    @Test
    public void testCaseToManual1() throws Exception {
        CaseImportManualRequest request = new CaseImportManualRequest();
        request.setBizNo("123");
        request.setCaseNumber("123");
        request.setUid("AI_PLANT");
        request.setScene("123");



        // Mock systemParamRepository
        SystemParam aiImportTransferTime = new SystemParam();
        aiImportTransferTime.setParamCode(Constants.AI_IMPORT_TRANSFER_TIME);
        aiImportTransferTime.setParamStatus(CommonState.ENABLED);
        aiImportTransferTime.setParamValue("23:58-23:59");
        when(systemParamRepository.findFirstByParamCodeAndParamStatus(Constants.AI_IMPORT_TRANSFER_TIME, CommonState.ENABLED)).thenReturn(aiImportTransferTime);
        caseImportServiceImpl.caseToManual(request);
    }




    @Test
    public void testCaseToManual2() throws Exception {
        CaseImportManualRequest request = new CaseImportManualRequest();
        request.setBizNo("123");
        request.setCaseNumber("123");
        request.setUid("AI_PLANT");
        request.setScene("123");



        // Mock systemParamRepository

        when(systemParamRepository.findFirstByParamCodeAndParamStatus(Constants.AI_IMPORT_TRANSFER_TIME, CommonState.ENABLED)).thenReturn(null);
        caseImportServiceImpl.caseToManual(request);
    }



    @Test
    public void testCaseToManual3() throws Exception {
        CaseImportManualRequest request = new CaseImportManualRequest();
        request.setBizNo("123");
        request.setScene("123");



        // Mock systemParamRepository
        SystemParam aiImportTransferTime = new SystemParam();
        aiImportTransferTime.setParamCode(Constants.AI_IMPORT_TRANSFER_TIME);
        aiImportTransferTime.setParamStatus(CommonState.ENABLED);
        aiImportTransferTime.setParamValue("00:00-23:59");
        when(systemParamRepository.findFirstByParamCodeAndParamStatus(Constants.AI_IMPORT_TRANSFER_TIME, CommonState.ENABLED)).thenReturn(aiImportTransferTime);
        caseImportServiceImpl.caseToManual(request);
    }



    @Test
    public void testCaseToManual4() throws Exception {
        CaseImportManualRequest request = new CaseImportManualRequest();
        request.setBizNo("123");
        request.setCaseNumber("123");
        request.setUid("123");
        request.setScene("AIPLANT");



        // Mock systemParamRepository
        SystemParam aiImportTransferTime = new SystemParam();
        aiImportTransferTime.setParamCode(Constants.AI_IMPORT_TRANSFER_TIME);
        aiImportTransferTime.setParamStatus(CommonState.ENABLED);
        aiImportTransferTime.setParamValue("00:00-23:59");
        when(systemParamRepository.findFirstByParamCodeAndParamStatus(Constants.AI_IMPORT_TRANSFER_TIME, CommonState.ENABLED)).thenReturn(aiImportTransferTime);
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber(request.getCaseNumber());
        caseInfo.setUid(request.getUid());

        when(plcAiToManualRecordRepository.findOne(QPlcAiToManualRecord.plcAiToManualRecord.bizNo.eq(request.getBizNo()))).thenReturn(Optional.empty());
        when(caseInfoRepository.findOne(new BooleanBuilder().and(QCaseInfo.caseInfo.uid.eq(request.getUid())))).thenReturn(Optional.of(caseInfo));


        caseImportServiceImpl.caseToManual(request);
    }



    @Test
    public void testCaseToManual5() throws Exception {
        CaseImportManualRequest request = new CaseImportManualRequest();
        request.setBizNo("123");
        request.setCaseNumber("123");
        request.setUid("123");
        request.setScene("AIPLANT");



        // Mock systemParamRepository
        SystemParam aiImportTransferTime = new SystemParam();
        aiImportTransferTime.setParamCode(Constants.AI_IMPORT_TRANSFER_TIME);
        aiImportTransferTime.setParamStatus(CommonState.ENABLED);
        aiImportTransferTime.setParamValue("00:00-23:59");
        when(systemParamRepository.findFirstByParamCodeAndParamStatus(Constants.AI_IMPORT_TRANSFER_TIME, CommonState.ENABLED)).thenReturn(aiImportTransferTime);
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber(request.getCaseNumber());
        caseInfo.setUid(request.getUid());
        caseInfo.setRuleCode("123");
        caseInfo.setRuleCategory(RuleCategory.AI);

        when(plcAiToManualRecordRepository.findOne(QPlcAiToManualRecord.plcAiToManualRecord.bizNo.eq(request.getBizNo()))).thenReturn(Optional.empty());
        when(caseInfoRepository.findOne(new BooleanBuilder().and(QCaseInfo.caseInfo.uid.eq(request.getUid())))).thenReturn(Optional.of(caseInfo));

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("123");
        ruleCode.setRuleCategory(RuleCategory.AI);
        when(ruleCodeRepository.findFirstByRuleCodeAndStatus(caseInfo.getRuleCode(), CommonState.ENABLED)).thenReturn(ruleCode);
        when(plcAiToManualRecordRepository.save(any())).thenReturn(null);
        caseImportServiceImpl.caseToManual(request);
    }

}