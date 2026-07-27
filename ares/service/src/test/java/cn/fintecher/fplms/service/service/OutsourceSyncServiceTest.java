package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionchannel.dto.resp.caseInfo.OutsourceFtpOrderInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.PlcOutsourceCustomerInfoResp;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.executors.OutsourceFileExecutor;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class OutsourceSyncServiceTest {

    @Mock
    private PersonalContactRepository mockPersonalContactRepository;
    @Mock
    private QueueRepository mockQueueRepository;
    @Mock
    private LoanInfoRepository mockLoanInfoRepository;
    @Mock
    private OutsourceFileExecutor mockOutsourceFileExecutor;
    @Mock
    private PlcOutSourceFtpCustomerInfoRepository mockPlcOutSourceFtpCustomerInfoRepository;
    @Mock
    private PlcOutSourceFtpOrderInfoRepository mockPlcOutSourceFtpOrderInfoRepository;
    @Mock
    private CollectionFeignClient mockCollectionFeignClient;
    @Mock
    private ThreadPoolTaskExecutor mockOutSourceTaskExecutor;
    @Mock
    private OutSourceBatchRecordRepository mockBatchRecordRepository;
    @Mock
    private PlcCustSnapshotTagsRepository mockPlcCustSnapshotTagsRepository;
    @Mock
    private CollectionChannelFeignClient mockCollectionChannelFeignClient;

    @InjectMocks
    private OutsourceSyncService outsourceSyncServiceUnderTest;

    @Test
    public void testEliminateRecordToOut() {
        // Setup
        final RecordDetailSearch recordDetailSearch = new RecordDetailSearch();
        recordDetailSearch.setBatchNumber("batchNumber");
        recordDetailSearch.setMonth("month");
        recordDetailSearch.setPersonalNo("personalNo");
        recordDetailSearch.setCaseNumber("caseNumber");
        recordDetailSearch.setEntityNo("entityNo");
        final List<RecordDetailSearch> recordDetailSearchList = Arrays.asList(recordDetailSearch);

        // Run the test
        outsourceSyncServiceUnderTest.eliminateRecordToOut(recordDetailSearchList);

    }

    @Test
    public void testOutCompanyToOrg() {
        // Setup
        final OutCompanySyncRequest outCompanySyncRequest = new OutCompanySyncRequest();
        outCompanySyncRequest.setOutOrgName("outOrgName");
        outCompanySyncRequest.setRemark("remark");
        outCompanySyncRequest.setDivisionCode("divisionCode");
        outCompanySyncRequest.setRealName("realName");
        outCompanySyncRequest.setUserId(0L);

        // Run the test
        outsourceSyncServiceUnderTest.outCompanyToOrg(outCompanySyncRequest);

    }

    @Test
    public void testDataToOutsource() {
        // Setup
        // Configure QueueRepository.findAll(...).
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);
        final Iterable<RuleCode> ruleCodes = Arrays.asList(ruleCode);
        when(mockQueueRepository.findAll(any(Predicate.class))).thenReturn(ruleCodes);

        // Run the test
        outsourceSyncServiceUnderTest.dataToOutsource();

    }

    @Test
    public void testDataToOutsource_QueueRepositoryReturnsNoItems() {
        // Setup
        when(mockQueueRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        outsourceSyncServiceUnderTest.dataToOutsource();

    }

    @Test
    public void testDataDelete() {
        // Setup
        // Run the test
        outsourceSyncServiceUnderTest.dataDelete(Arrays.asList("value"));

    }

    @Test
    public void testRecordToOutsource() {
        // Setup
        final CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setId(0L);
        caseFollowupRecord.setCallId("callId");
        caseFollowupRecord.setCaseNumber("caseNumber");
        caseFollowupRecord.setRelationShip("relationShip");
        caseFollowupRecord.setContName("contName");

        // Run the test
        outsourceSyncServiceUnderTest.recordToOutsource(caseFollowupRecord);

    }

    @Test
    public void testContactToOutsource() {
        // Setup
        final PersonalContactSyncRequest personalContactSyncRequest = new PersonalContactSyncRequest();
        personalContactSyncRequest.setCaseNumber("caseNumber");
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setCustomerName("customerName");
        personalContactSyncRequest.setPersonalContact(personalContact);

        // Run the test
        outsourceSyncServiceUnderTest.contactToOutsource(personalContactSyncRequest);

    }

    @Test
    public void testCaseUpdateToOut() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);

        // Configure LoanInfoRepository.findAll(...).
        final LoanInfo loanInfo = new LoanInfo();
        loanInfo.setId(0L);
        loanInfo.setLoanNo("loanNo");
        loanInfo.setCaseNumber("caseNumber");
        loanInfo.setAccountNo("accountNo");
        loanInfo.setOverdueDays(0);
        final Iterable<LoanInfo> loanInfos = Arrays.asList(loanInfo);
        when(mockLoanInfoRepository.findAll(any(Predicate.class))).thenReturn(loanInfos);

        // Run the test
        outsourceSyncServiceUnderTest.caseUpdateToOut(caseInfoList);

    }

    @Test
    public void testCaseUpdateToOut_LoanInfoRepositoryReturnsNoItems() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        when(mockLoanInfoRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        outsourceSyncServiceUnderTest.caseUpdateToOut(caseInfoList);

    }

    @Test
    public void testAddressToOutsource() {
        // Setup
        final PersonalAddressSyncRequest personalAddressSyncRequest = new PersonalAddressSyncRequest();
        personalAddressSyncRequest.setCaseNumber("caseNumber");
        final PersonalAddress personalAddress = new PersonalAddress();
        personalAddress.setId(0L);
        personalAddress.setPersonalId(0L);
        personalAddress.setPersonalNo("personalNo");
        personalAddressSyncRequest.setPersonalAddress(personalAddress);

        // Run the test
        outsourceSyncServiceUnderTest.addressToOutsource(personalAddressSyncRequest);

    }

    @Test
    public void testCodeConfigToOutsource() {
        // Setup
        final CodeConfigSyncRequest codeConfigSyncRequest = new CodeConfigSyncRequest();
        // Run the test
        outsourceSyncServiceUnderTest.codeConfigToOutsource(codeConfigSyncRequest);

    }

    @Test
    public void testSyncOutsourceFile() {
        // Setup
        final OutSourceBatchRecordRequest outSourceBatchRecordRequest = new OutSourceBatchRecordRequest();
        outSourceBatchRecordRequest.setId(0L);
        outSourceBatchRecordRequest.setBatchNo("batchNo");
        outSourceBatchRecordRequest.setApplyNo("applyNo");
        outSourceBatchRecordRequest.setCompanyId(0L);
        outSourceBatchRecordRequest.setFileStatus("fileStatus");
        final List<OutSourceBatchRecordRequest> outSourceBatchRecordRequests = Arrays.asList(
                outSourceBatchRecordRequest);
//        doAnswer(invocation -> {
//            ((Runnable) invocation.getArguments()[0]).run();
//            return null;
//        }).when(mockOutSourceTaskExecutor).execute(any(Runnable.class));

        // Run the test
        outsourceSyncServiceUnderTest.syncOutsourceFile(outSourceBatchRecordRequests);


    }

    @Test
    public void testHandleOutsourceData() {
        // Setup
        final OutSourceCustomerTemp outSourceCustomerTemp = new OutSourceCustomerTemp();
        outSourceCustomerTemp.setId(0L);
        outSourceCustomerTemp.setCaseNumber("customerNo");
        outSourceCustomerTemp.setUid("uid");
        outSourceCustomerTemp.setBatchNo("batchNo");
        outSourceCustomerTemp.setTenantCode("tenantCode");
        final List<OutSourceCustomerTemp> customerTemps = Arrays.asList(outSourceCustomerTemp);
        final UserModel userModel = UserModel.builder()
                .realName("createdBy")
                .build();

        // Configure CollectionChannelFeignClient.getCaseInfoForOutsource(...).
        final PlcOutsourceCustomerInfoResp plcOutsourceCustomerInfoResp = new PlcOutsourceCustomerInfoResp();
        plcOutsourceCustomerInfoResp.setId(0L);
        plcOutsourceCustomerInfoResp.setBatchNo("batchNo");
        plcOutsourceCustomerInfoResp.setHandCount(0);
        plcOutsourceCustomerInfoResp.setUid("uid");
        final OutsourceFtpOrderInfoResp outsourceFtpOrderInfoResp = new OutsourceFtpOrderInfoResp();
        plcOutsourceCustomerInfoResp.setOrderInfoList(Arrays.asList(outsourceFtpOrderInfoResp));
        when(mockCollectionChannelFeignClient.getCaseInfoForOutsource("uid", "tenantCode"))
                .thenReturn(plcOutsourceCustomerInfoResp);

        when(mockCollectionFeignClient.queryCustSpecialFlag("uid")).thenReturn("special");
        when(mockCollectionFeignClient.queryCustComplainPoint("uid")).thenReturn("complainPoint");

        // Configure PersonalContactRepository.findByCaseNumber(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("closeName");
        personalContact.setContValue("closeMobile");
        personalContact.setContactRelation("contactRelation");
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findByCaseNumber("customerNo")).thenReturn(personalContacts);

        // Run the test
        outsourceSyncServiceUnderTest.handleOutsourceData(customerTemps, userModel);


    }

    @Test
    public void testHandleOutsourceData_PersonalContactRepositoryReturnsNoItems() {
        // Setup
        final OutSourceCustomerTemp outSourceCustomerTemp = new OutSourceCustomerTemp();
        outSourceCustomerTemp.setId(0L);
        outSourceCustomerTemp.setCaseNumber("customerNo");
        outSourceCustomerTemp.setUid("uid");
        outSourceCustomerTemp.setBatchNo("batchNo");
        outSourceCustomerTemp.setTenantCode("tenantCode");
        final List<OutSourceCustomerTemp> customerTemps = Arrays.asList(outSourceCustomerTemp);
        final UserModel userModel = UserModel.builder()
                .realName("createdBy")
                .build();

        // Configure CollectionChannelFeignClient.getCaseInfoForOutsource(...).
        final PlcOutsourceCustomerInfoResp plcOutsourceCustomerInfoResp = new PlcOutsourceCustomerInfoResp();
        plcOutsourceCustomerInfoResp.setId(0L);
        plcOutsourceCustomerInfoResp.setBatchNo("batchNo");
        plcOutsourceCustomerInfoResp.setHandCount(0);
        plcOutsourceCustomerInfoResp.setUid("uid");
        final OutsourceFtpOrderInfoResp outsourceFtpOrderInfoResp = new OutsourceFtpOrderInfoResp();
        plcOutsourceCustomerInfoResp.setOrderInfoList(Arrays.asList(outsourceFtpOrderInfoResp));
        when(mockCollectionChannelFeignClient.getCaseInfoForOutsource("uid", "tenantCode"))
                .thenReturn(plcOutsourceCustomerInfoResp);

        when(mockCollectionFeignClient.queryCustSpecialFlag("uid")).thenReturn("special");
        when(mockCollectionFeignClient.queryCustComplainPoint("uid")).thenReturn("complainPoint");
        when(mockPersonalContactRepository.findByCaseNumber("customerNo")).thenReturn(Collections.emptyList());

        // Run the test
        outsourceSyncServiceUnderTest.handleOutsourceData(customerTemps, userModel);


    }

    @Test
    public void testHandleOutsourceDataAfterApprove() {
        // Setup
        final OutSourceCustomerTemp outSourceCustomerTemp = new OutSourceCustomerTemp();
        outSourceCustomerTemp.setId(0L);
        outSourceCustomerTemp.setCaseNumber("customerNo");
        outSourceCustomerTemp.setUid("uid");
        outSourceCustomerTemp.setBatchNo("batchNo");
        outSourceCustomerTemp.setTenantCode("tenantCode");
        final List<OutSourceCustomerTemp> customerTemps = Arrays.asList(outSourceCustomerTemp);
        final UserModel userModel = UserModel.builder()
                .realName("createdBy")
                .build();

        // Configure CollectionChannelFeignClient.getCaseInfoForOutsource(...).
        final PlcOutsourceCustomerInfoResp plcOutsourceCustomerInfoResp = new PlcOutsourceCustomerInfoResp();
        plcOutsourceCustomerInfoResp.setId(0L);
        plcOutsourceCustomerInfoResp.setBatchNo("batchNo");
        plcOutsourceCustomerInfoResp.setHandCount(0);
        plcOutsourceCustomerInfoResp.setUid("uid");
        final OutsourceFtpOrderInfoResp outsourceFtpOrderInfoResp = new OutsourceFtpOrderInfoResp();
        plcOutsourceCustomerInfoResp.setOrderInfoList(Arrays.asList(outsourceFtpOrderInfoResp));
        when(mockCollectionChannelFeignClient.getCaseInfoForOutsource("uid", "tenantCode"))
                .thenReturn(plcOutsourceCustomerInfoResp);

        // Configure PersonalContactRepository.findByCaseNumber(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("closeName");
        personalContact.setContValue("closeMobile");
        personalContact.setContactRelation("contactRelation");
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findByCaseNumber("customerNo")).thenReturn(personalContacts);

        when(mockCollectionFeignClient.queryCustSpecialFlag("uid")).thenReturn("special");
        when(mockCollectionFeignClient.queryCustComplainPoint("uid")).thenReturn("complainPoint");

        // Configure PlcCustSnapshotTagsRepository.findByUidAndTime(...).
        final PlcCustSnapshotTags plcCustSnapshotTags = PlcCustSnapshotTags.builder()
                .custTags("custTags")
                .build();
//        when(mockPlcCustSnapshotTagsRepository.findByUidAndTime("uid",
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn(plcCustSnapshotTags);

        // Run the test
        outsourceSyncServiceUnderTest.handleOutsourceDataAfterApprove(customerTemps, userModel);


    }

    @Test
    public void testHandleOutsourceDataAfterApprove_PersonalContactRepositoryReturnsNoItems() {
        // Setup
        final OutSourceCustomerTemp outSourceCustomerTemp = new OutSourceCustomerTemp();
        outSourceCustomerTemp.setId(0L);
        outSourceCustomerTemp.setCaseNumber("customerNo");
        outSourceCustomerTemp.setUid("uid");
        outSourceCustomerTemp.setBatchNo("batchNo");
        outSourceCustomerTemp.setTenantCode("tenantCode");
        final List<OutSourceCustomerTemp> customerTemps = Arrays.asList(outSourceCustomerTemp);
        final UserModel userModel = UserModel.builder()
                .realName("createdBy")
                .build();

        // Configure CollectionChannelFeignClient.getCaseInfoForOutsource(...).
        final PlcOutsourceCustomerInfoResp plcOutsourceCustomerInfoResp = new PlcOutsourceCustomerInfoResp();
        plcOutsourceCustomerInfoResp.setId(0L);
        plcOutsourceCustomerInfoResp.setBatchNo("batchNo");
        plcOutsourceCustomerInfoResp.setHandCount(0);
        plcOutsourceCustomerInfoResp.setUid("uid");
        final OutsourceFtpOrderInfoResp outsourceFtpOrderInfoResp = new OutsourceFtpOrderInfoResp();
        plcOutsourceCustomerInfoResp.setOrderInfoList(Arrays.asList(outsourceFtpOrderInfoResp));
        when(mockCollectionChannelFeignClient.getCaseInfoForOutsource("uid", "tenantCode"))
                .thenReturn(plcOutsourceCustomerInfoResp);

        when(mockPersonalContactRepository.findByCaseNumber("customerNo")).thenReturn(Collections.emptyList());
        when(mockCollectionFeignClient.queryCustSpecialFlag("uid")).thenReturn("special");
        when(mockCollectionFeignClient.queryCustComplainPoint("uid")).thenReturn("complainPoint");

        // Configure PlcCustSnapshotTagsRepository.findByUidAndTime(...).
        final PlcCustSnapshotTags plcCustSnapshotTags = PlcCustSnapshotTags.builder()
                .custTags("custTags")
                .build();
//        when(mockPlcCustSnapshotTagsRepository.findByUidAndTime("uid",
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn(plcCustSnapshotTags);

        // Run the test
        outsourceSyncServiceUnderTest.handleOutsourceDataAfterApprove(customerTemps, userModel);


    }

    @Test
    public void testHandleOutsourceDataAfterApprove_PlcCustSnapshotTagsRepositoryReturnsNull() {
        // Setup
        final OutSourceCustomerTemp outSourceCustomerTemp = new OutSourceCustomerTemp();
        outSourceCustomerTemp.setId(0L);
        outSourceCustomerTemp.setCaseNumber("customerNo");
        outSourceCustomerTemp.setUid("uid");
        outSourceCustomerTemp.setBatchNo("batchNo");
        outSourceCustomerTemp.setTenantCode("tenantCode");
        final List<OutSourceCustomerTemp> customerTemps = Arrays.asList(outSourceCustomerTemp);
        final UserModel userModel = UserModel.builder()
                .realName("createdBy")
                .build();

        // Configure CollectionChannelFeignClient.getCaseInfoForOutsource(...).
        final PlcOutsourceCustomerInfoResp plcOutsourceCustomerInfoResp = new PlcOutsourceCustomerInfoResp();
        plcOutsourceCustomerInfoResp.setId(0L);
        plcOutsourceCustomerInfoResp.setBatchNo("batchNo");
        plcOutsourceCustomerInfoResp.setHandCount(0);
        plcOutsourceCustomerInfoResp.setUid("uid");
        final OutsourceFtpOrderInfoResp outsourceFtpOrderInfoResp = new OutsourceFtpOrderInfoResp();
        plcOutsourceCustomerInfoResp.setOrderInfoList(Arrays.asList(outsourceFtpOrderInfoResp));
        when(mockCollectionChannelFeignClient.getCaseInfoForOutsource("uid", "tenantCode"))
                .thenReturn(plcOutsourceCustomerInfoResp);

        // Configure PersonalContactRepository.findByCaseNumber(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setContName("closeName");
        personalContact.setContValue("closeMobile");
        personalContact.setContactRelation("contactRelation");
        final List<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findByCaseNumber("customerNo")).thenReturn(personalContacts);

        when(mockCollectionFeignClient.queryCustSpecialFlag("uid")).thenReturn("special");
        when(mockCollectionFeignClient.queryCustComplainPoint("uid")).thenReturn("complainPoint");
//        when(mockPlcCustSnapshotTagsRepository.findByUidAndTime("uid",
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn(null);

        // Run the test
        outsourceSyncServiceUnderTest.handleOutsourceDataAfterApprove(customerTemps, userModel);


    }
}
