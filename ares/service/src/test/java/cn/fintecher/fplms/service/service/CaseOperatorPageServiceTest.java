package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.call.FollowupRecordReq;
import cn.caijiajia.aresplus.dto.resp.call.FollowupQueryResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectionchannel.dto.req.loan.LoanStageReq;
import cn.caijiajia.collectionchannel.dto.req.person.PersonReq;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanStageResp;
import cn.caijiajia.collectionchannel.dto.resp.person.PersonResp;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanStageVO;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.converter.CaseFollowupConverter;
import cn.fintecher.fplms.service.model.request.CaseFollowupRecordQueryRequestBase;
import cn.fintecher.fplms.service.model.response.CaseFollowupRecordQueryResponse;
import cn.fintecher.fplms.service.model.response.CasePersonalResponse;
import cn.fintecher.fplms.service.model.response.PersonInfoResponse;
import cn.fintecher.fplms.service.model.response.StagePlansResponse;
import cn.fintecher.fplms.service.repository.CaseInfoExtRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.SystemLoginLogRepository;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@RunWith(MockitoJUnitRunner.class)
public class CaseOperatorPageServiceTest {

    @Mock
    private CaseInfoRepository caseInfoRepository;

    @Mock
    private CollectionChannelFeignClient collectionChannelFeignClient;

    @Mock
    private CaseInfoExtRepository caseInfoExtRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private AresPlusFeignClient aresPlusFeignClient;

    @Mock
    private CaseFollowupConverter caseFollowupConverter;

    @Mock
    private SystemLoginLogRepository systemLoginLogRepository;

    @InjectMocks
    private CaseOperatorPageService caseOperatorPageService;

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private Map<String, Object> buildCaseMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("uid", "123");
        map.put("idCard", "110101200007289606");
        return map;
    }

    private UserModel buildUserModel() {
        UserModel userModel = new UserModel();
        userModel.setSelectTenantCode("shuhe");
        return userModel;
    }

    // -----------------------------------------------------------------------
    // Existing tests (queryPersonalInfo / idCardAddress fallback)
    // -----------------------------------------------------------------------

    @Test
    public void testqueryPersonalInfo() {
        String caseNumber = "123";
        UserModel userModel = new UserModel();
        userModel.setSelectTenantCode("shuhe");
        Map<String, Object> map = new HashMap<>();
        map.put("uid", "123");
        map.put("idCard", "110101200007289606");

        when(caseInfoRepository.findOneByCaseNumber(caseNumber)).thenReturn(map);
        PersonResp personResp = new PersonResp();
        personResp.setIdCard("123232323232323232");
        personResp.setIdCardAddress("胜多负少的积分的是否对");
        personResp.setEmail("232323232@shuhe.com");
        personResp.setDefaultDeductCardNo("123232323232323232");
        when(collectionChannelFeignClient.getPerson(any(PersonReq.class))).thenReturn(personResp);
        caseOperatorPageService.queryPersonalInfo(caseNumber, userModel);
    }

    /**
     * idCardAddress comes from personResp when not blank — repository must NOT be queried.
     */
    @Test
    public void testQueryPersonalInfo_idCardAddressFromPersonResp_whenNotBlank() {
        String caseNumber = "CASE-001";
        when(caseInfoRepository.findOneByCaseNumber(caseNumber)).thenReturn(buildCaseMap());

        PersonResp personResp = new PersonResp();
        personResp.setIdCardAddress("北京市朝阳区");
        when(collectionChannelFeignClient.getPerson(any(PersonReq.class))).thenReturn(personResp);

        CasePersonalResponse result = caseOperatorPageService.queryPersonalInfo(caseNumber, buildUserModel());

        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getIdCardAddress());
        verify(caseInfoExtRepository, never()).selectIdCardAddressByCaseNumber(anyString());
    }

    /**
     * idCardAddress falls back to repository when personResp returns blank.
     */
    @Test
    public void testQueryPersonalInfo_idCardAddressFallsBackToRepo_whenPersonRespBlank() {
        String caseNumber = "CASE-002";
        when(caseInfoRepository.findOneByCaseNumber(caseNumber)).thenReturn(buildCaseMap());

        PersonResp personResp = new PersonResp();
        personResp.setIdCardAddress("   ");
        when(collectionChannelFeignClient.getPerson(any(PersonReq.class))).thenReturn(personResp);
        when(caseInfoExtRepository.selectIdCardAddressByCaseNumber(caseNumber)).thenReturn("上海市浦东新区");

        CasePersonalResponse result = caseOperatorPageService.queryPersonalInfo(caseNumber, buildUserModel());

        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getIdCardAddress());
        verify(caseInfoExtRepository).selectIdCardAddressByCaseNumber(caseNumber);
    }

    /**
     * idCardAddress falls back to repository when personResp returns null.
     */
    @Test
    public void testQueryPersonalInfo_idCardAddressFallsBackToRepo_whenPersonRespNull() {
        String caseNumber = "CASE-003";
        when(caseInfoRepository.findOneByCaseNumber(caseNumber)).thenReturn(buildCaseMap());

        PersonResp personResp = new PersonResp();
        personResp.setIdCardAddress(null);
        when(collectionChannelFeignClient.getPerson(any(PersonReq.class))).thenReturn(personResp);
        when(caseInfoExtRepository.selectIdCardAddressByCaseNumber(caseNumber)).thenReturn("广州市天河区");

        CasePersonalResponse result = caseOperatorPageService.queryPersonalInfo(caseNumber, buildUserModel());

        Assert.assertNotNull(result);
        verify(caseInfoExtRepository).selectIdCardAddressByCaseNumber(caseNumber);
    }

    /**
     * idCardAddress is empty string when both personResp and repository return null/blank.
     */
    @Test
    public void testQueryPersonalInfo_idCardAddressEmpty_whenBothSourcesNull() {
        String caseNumber = "CASE-004";
        when(caseInfoRepository.findOneByCaseNumber(caseNumber)).thenReturn(buildCaseMap());

        PersonResp personResp = new PersonResp();
        personResp.setIdCardAddress(null);
        when(collectionChannelFeignClient.getPerson(any(PersonReq.class))).thenReturn(personResp);
        when(caseInfoExtRepository.selectIdCardAddressByCaseNumber(caseNumber)).thenReturn(null);

        CasePersonalResponse result = caseOperatorPageService.queryPersonalInfo(caseNumber, buildUserModel());

        Assert.assertNotNull(result);
        // encrypted empty string should not be null
        Assert.assertNotNull(result.getIdCardAddress());
        verify(caseInfoExtRepository).selectIdCardAddressByCaseNumber(caseNumber);
    }

    /**
     * When the feign client returns null personResp, idCardAddress is not set and
     * the repository fallback is never invoked.
     */
    @Test
    public void testQueryPersonalInfo_noIdCardAddressQuery_whenPersonRespIsNull() {
        String caseNumber = "CASE-005";
        when(caseInfoRepository.findOneByCaseNumber(caseNumber)).thenReturn(buildCaseMap());
        when(collectionChannelFeignClient.getPerson(any(PersonReq.class))).thenReturn(null);

        CasePersonalResponse result = caseOperatorPageService.queryPersonalInfo(caseNumber, buildUserModel());

        Assert.assertNotNull(result);
        Assert.assertNull(result.getIdCardAddress());
        verify(caseInfoExtRepository, never()).selectIdCardAddressByCaseNumber(anyString());
    }

    /**
     * channelCustNo retrieved from repository is forwarded to the feign client person request.
     */
    @Test
    public void testQueryPersonalInfo_channelCustNoPassedToFeignClient() {
        String caseNumber = "CASE-006";
        when(caseInfoRepository.findOneByCaseNumber(caseNumber)).thenReturn(buildCaseMap());
        when(caseInfoExtRepository.selectChannelCustNoByCaseNumber(caseNumber)).thenReturn("CUST-999");

        PersonResp personResp = new PersonResp();
        personResp.setIdCardAddress("深圳市南山区");
        when(collectionChannelFeignClient.getPerson(any(PersonReq.class))).thenReturn(personResp);

        caseOperatorPageService.queryPersonalInfo(caseNumber, buildUserModel());

        verify(caseInfoExtRepository).selectChannelCustNoByCaseNumber(caseNumber);
        verify(collectionChannelFeignClient).getPerson(any(PersonReq.class));
    }

    // -----------------------------------------------------------------------
    // getLoanStage tests
    // -----------------------------------------------------------------------

    /**
     * When the feign client returns null LoanStageResp, getLoanStage returns an empty list.
     */
    @Test
    public void testGetLoanStage_returnEmptyList_whenFeignReturnsNull() {
        String orderNo = "ORDER-001";
        String uid = "UID-001";
        when(caseInfoExtRepository.selectChannelCustNoByUid(uid)).thenReturn("CUST-001");
        when(collectionChannelFeignClient.getLoanStage(any(LoanStageReq.class))).thenReturn(null);

        List<StagePlansResponse> result = caseOperatorPageService.getLoanStage(orderNo, uid, buildUserModel());

        Assert.assertNotNull(result);
        Assert.assertTrue(result.isEmpty());
    }

    /**
     * When the feign client returns a LoanStageResp with null loanStageVOList,
     * getLoanStage returns an empty list.
     */
    @Test
    public void testGetLoanStage_returnEmptyList_whenLoanStageVOListIsNull() {
        String orderNo = "ORDER-002";
        String uid = "UID-002";
        when(caseInfoExtRepository.selectChannelCustNoByUid(uid)).thenReturn("CUST-002");

        LoanStageResp resp = new LoanStageResp();
        resp.setLoanStageVOList(null);
        when(collectionChannelFeignClient.getLoanStage(any(LoanStageReq.class))).thenReturn(resp);

        List<StagePlansResponse> result = caseOperatorPageService.getLoanStage(orderNo, uid, buildUserModel());

        Assert.assertNotNull(result);
        Assert.assertTrue(result.isEmpty());
    }

    /**
     * When the feign client returns a LoanStageResp with an empty loanStageVOList,
     * getLoanStage returns an empty list.
     */
    @Test
    public void testGetLoanStage_returnEmptyList_whenLoanStageVOListIsEmpty() {
        String orderNo = "ORDER-003";
        String uid = "UID-003";
        when(caseInfoExtRepository.selectChannelCustNoByUid(uid)).thenReturn(null);

        LoanStageResp resp = new LoanStageResp();
        resp.setLoanStageVOList(Collections.emptyList());
        when(collectionChannelFeignClient.getLoanStage(any(LoanStageReq.class))).thenReturn(resp);

        List<StagePlansResponse> result = caseOperatorPageService.getLoanStage(orderNo, uid, buildUserModel());

        Assert.assertNotNull(result);
        Assert.assertTrue(result.isEmpty());
    }

    /**
     * channelCustNo returned by repository is set on the LoanStageReq passed to the feign client.
     */
    @Test
    public void testGetLoanStage_channelCustNoPassedToRequest() {
        String orderNo = "ORDER-004";
        String uid = "UID-004";
        String channelCustNo = "CUST-STAGE-004";
        when(caseInfoExtRepository.selectChannelCustNoByUid(uid)).thenReturn(channelCustNo);

        LoanStageResp resp = new LoanStageResp();
        resp.setLoanStageVOList(Collections.emptyList());
        ArgumentCaptor<LoanStageReq> reqCaptor = ArgumentCaptor.forClass(LoanStageReq.class);
        when(collectionChannelFeignClient.getLoanStage(reqCaptor.capture())).thenReturn(resp);

        caseOperatorPageService.getLoanStage(orderNo, uid, buildUserModel());

        verify(caseInfoExtRepository).selectChannelCustNoByUid(uid);
        Assert.assertEquals(channelCustNo, reqCaptor.getValue().getChannelCustNo());
    }

    /**
     * uid, orderNo and tenantCode from userModel are all passed to the feign request.
     */
    @Test
    public void testGetLoanStage_uidOrderNoTenantCodePassedToRequest() {
        String orderNo = "ORDER-005";
        String uid = "UID-005";
        UserModel userModel = buildUserModel();
        when(caseInfoExtRepository.selectChannelCustNoByUid(uid)).thenReturn("CUST-005");

        LoanStageResp resp = new LoanStageResp();
        resp.setLoanStageVOList(Collections.emptyList());
        ArgumentCaptor<LoanStageReq> reqCaptor = ArgumentCaptor.forClass(LoanStageReq.class);
        when(collectionChannelFeignClient.getLoanStage(reqCaptor.capture())).thenReturn(resp);

        caseOperatorPageService.getLoanStage(orderNo, uid, userModel);

        LoanStageReq captured = reqCaptor.getValue();
        Assert.assertEquals(uid, captured.getUid());
        Assert.assertEquals(orderNo, captured.getLoanNo());
        Assert.assertEquals(userModel.getSelectTenantCode(), captured.getTenantCode());
    }

    /**
     * When feign returns valid stages, modelMapper is called and the mapped result is returned.
     */
    @Test
    public void testGetLoanStage_mappedResultReturned_whenFeignReturnsValidStages() {
        String orderNo = "ORDER-006";
        String uid = "UID-006";
        when(caseInfoExtRepository.selectChannelCustNoByUid(uid)).thenReturn("CUST-006");

        LoanStageVO vo = new LoanStageVO();
        vo.setOrderNo(orderNo);
        vo.setStageNo("1");
        LoanStageResp resp = new LoanStageResp();
        resp.setLoanStageVOList(Collections.singletonList(vo));
        when(collectionChannelFeignClient.getLoanStage(any(LoanStageReq.class))).thenReturn(resp);

        StagePlansResponse mappedResponse = new StagePlansResponse();
        mappedResponse.setOrderNo(orderNo);
        when(modelMapper.map(anyList(), any(Type.class)))
                .thenReturn(Collections.singletonList(mappedResponse));

        List<StagePlansResponse> result = caseOperatorPageService.getLoanStage(orderNo, uid, buildUserModel());

        verify(modelMapper).map(anyList(), any(Type.class));
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(orderNo, result.get(0).getOrderNo());
    }

    /**
     * getLoanStage uses selectChannelCustNoByUid (not selectChannelCustNoByCaseNumber) to find channelCustNo.
     */
    @Test
    public void testGetLoanStage_usesSelectChannelCustNoByUid() {
        String orderNo = "ORDER-007";
        String uid = "UID-007";
        when(caseInfoExtRepository.selectChannelCustNoByUid(uid)).thenReturn(null);
        when(collectionChannelFeignClient.getLoanStage(any(LoanStageReq.class))).thenReturn(null);

        caseOperatorPageService.getLoanStage(orderNo, uid, buildUserModel());

        verify(caseInfoExtRepository).selectChannelCustNoByUid(uid);
        verify(caseInfoExtRepository, never()).selectChannelCustNoByCaseNumber(anyString());
    }

    // -----------------------------------------------------------------------
    // getChannelAllCaseNumber (tested indirectly via queryCaseFollowupRecord)
    // -----------------------------------------------------------------------

    /**
     * When selectChannelCustNoByCaseNumber returns blank, getChannelAllCaseNumber returns null,
     * so queryCaseFollowupRecord falls back to a singletonList containing the original caseNumber.
     * With aresPlusFeignClient returning null, the method should return an empty page.
     */
    @Test
    public void testQueryCaseFollowupRecord_channelCustNoBlank_usesOriginalCaseNumber() {
        String caseNumber = "CASE-A";
        Pageable pageable = PageRequest.of(0, 10);
        UserModel userModel = buildUserModel();

        CaseFollowupRecordQueryRequestBase req = new CaseFollowupRecordQueryRequestBase();
        req.setCaseNumber(caseNumber);

        when(caseInfoExtRepository.selectChannelCustNoByCaseNumber(caseNumber)).thenReturn("  ");

        FollowupRecordReq followupReq = new FollowupRecordReq();
        when(caseFollowupConverter.toFollowupRecordReq(req)).thenReturn(followupReq);
        when(aresPlusFeignClient.queryFollowUpRecordList(any(FollowupRecordReq.class))).thenReturn(null);

        Page<CaseFollowupRecordQueryResponse> result =
                caseOperatorPageService.queryCaseFollowupRecord(pageable, req, userModel);

        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.getTotalElements());
        // Verify the req was populated with a singleton list of the original caseNumber
        ArgumentCaptor<FollowupRecordReq> captor = ArgumentCaptor.forClass(FollowupRecordReq.class);
        verify(aresPlusFeignClient).queryFollowUpRecordList(captor.capture());
        Assert.assertEquals(Collections.singletonList(caseNumber), captor.getValue().getCaseNumbers());
    }

    /**
     * When selectChannelCustNoByCaseNumber returns a value but selectCaseNumbersByChannelCustNo
     * returns an empty list, getChannelAllCaseNumber returns null, so queryCaseFollowupRecord
     * still uses a singletonList of the original caseNumber.
     */
    @Test
    public void testQueryCaseFollowupRecord_caseNumberListEmpty_usesOriginalCaseNumber() {
        String caseNumber = "CASE-B";
        Pageable pageable = PageRequest.of(0, 10);
        UserModel userModel = buildUserModel();

        CaseFollowupRecordQueryRequestBase req = new CaseFollowupRecordQueryRequestBase();
        req.setCaseNumber(caseNumber);

        when(caseInfoExtRepository.selectChannelCustNoByCaseNumber(caseNumber)).thenReturn("CUST-B");
        when(caseInfoExtRepository.selectCaseNumbersByChannelCustNo("CUST-B")).thenReturn(Collections.emptyList());

        FollowupRecordReq followupReq = new FollowupRecordReq();
        when(caseFollowupConverter.toFollowupRecordReq(req)).thenReturn(followupReq);
        when(aresPlusFeignClient.queryFollowUpRecordList(any(FollowupRecordReq.class))).thenReturn(null);

        Page<CaseFollowupRecordQueryResponse> result =
                caseOperatorPageService.queryCaseFollowupRecord(pageable, req, userModel);

        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.getTotalElements());
        ArgumentCaptor<FollowupRecordReq> captor = ArgumentCaptor.forClass(FollowupRecordReq.class);
        verify(aresPlusFeignClient).queryFollowUpRecordList(captor.capture());
        Assert.assertEquals(Collections.singletonList(caseNumber), captor.getValue().getCaseNumbers());
    }

    /**
     * When all lookups succeed, aresPlusFeignClient is called with the full list returned
     * by findCaseNumberByCaseNumberAndTenantCode.
     */
    @Test
    public void testQueryCaseFollowupRecord_allLookupsSucceed_usesFullCaseNumberList() {
        String caseNumber = "CASE-C";
        Pageable pageable = PageRequest.of(0, 10);
        UserModel userModel = buildUserModel();

        CaseFollowupRecordQueryRequestBase req = new CaseFollowupRecordQueryRequestBase();
        req.setCaseNumber(caseNumber);

        List<String> rawList = Arrays.asList("CASE-C", "CASE-C2");
        List<String> filteredList = Arrays.asList("CASE-C", "CASE-C2");

        when(caseInfoExtRepository.selectChannelCustNoByCaseNumber(caseNumber)).thenReturn("CUST-C");
        when(caseInfoExtRepository.selectCaseNumbersByChannelCustNo("CUST-C")).thenReturn(rawList);
        when(caseInfoRepository.findCaseNumberByCaseNumberAndTenantCode(rawList, "shuhe")).thenReturn(filteredList);

        FollowupRecordReq followupReq = new FollowupRecordReq();
        when(caseFollowupConverter.toFollowupRecordReq(req)).thenReturn(followupReq);
        when(aresPlusFeignClient.queryFollowUpRecordList(any(FollowupRecordReq.class))).thenReturn(null);

        Page<CaseFollowupRecordQueryResponse> result =
                caseOperatorPageService.queryCaseFollowupRecord(pageable, req, userModel);

        Assert.assertNotNull(result);
        ArgumentCaptor<FollowupRecordReq> captor = ArgumentCaptor.forClass(FollowupRecordReq.class);
        verify(aresPlusFeignClient).queryFollowUpRecordList(captor.capture());
        Assert.assertEquals(filteredList, captor.getValue().getCaseNumbers());
    }

    /**
     * When aresPlusFeignClient.queryFollowUpRecordList returns null,
     * queryCaseFollowupRecord returns an empty page (0 total elements, empty content).
     */
    @Test
    public void testQueryCaseFollowupRecord_returnEmptyPage_whenFeignReturnsNull() {
        String caseNumber = "CASE-D";
        Pageable pageable = PageRequest.of(0, 20);
        UserModel userModel = buildUserModel();

        CaseFollowupRecordQueryRequestBase req = new CaseFollowupRecordQueryRequestBase();
        req.setCaseNumber(caseNumber);

        when(caseInfoExtRepository.selectChannelCustNoByCaseNumber(caseNumber)).thenReturn(null);
        FollowupRecordReq followupReq = new FollowupRecordReq();
        when(caseFollowupConverter.toFollowupRecordReq(req)).thenReturn(followupReq);
        when(aresPlusFeignClient.queryFollowUpRecordList(any(FollowupRecordReq.class))).thenReturn(null);

        Page<CaseFollowupRecordQueryResponse> result =
                caseOperatorPageService.queryCaseFollowupRecord(pageable, req, userModel);

        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.getTotalElements());
        Assert.assertTrue(result.getContent().isEmpty());
    }

    /**
     * When aresPlusFeignClient returns a non-null but empty-content PageResponse,
     * queryCaseFollowupRecord returns an empty page.
     */
    @Test
    public void testQueryCaseFollowupRecord_returnEmptyPage_whenFeignReturnsEmptyContent() {
        String caseNumber = "CASE-E";
        Pageable pageable = PageRequest.of(0, 10);
        UserModel userModel = buildUserModel();

        CaseFollowupRecordQueryRequestBase req = new CaseFollowupRecordQueryRequestBase();
        req.setCaseNumber(caseNumber);

        when(caseInfoExtRepository.selectChannelCustNoByCaseNumber(caseNumber)).thenReturn(null);
        FollowupRecordReq followupReq = new FollowupRecordReq();
        when(caseFollowupConverter.toFollowupRecordReq(req)).thenReturn(followupReq);

        PageResponse<FollowupQueryResp> emptyResponse = new PageResponse<>();
        emptyResponse.setContent(Collections.emptyList());
        emptyResponse.setTotalElements(0L);
        when(aresPlusFeignClient.queryFollowUpRecordList(any(FollowupRecordReq.class))).thenReturn(emptyResponse);

        Page<CaseFollowupRecordQueryResponse> result =
                caseOperatorPageService.queryCaseFollowupRecord(pageable, req, userModel);

        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.getTotalElements());
        Assert.assertTrue(result.getContent().isEmpty());
    }

    /**
     * pageable page number and size are correctly forwarded to the FollowupRecordReq
     * (page = pageNumber + 1, size = pageSize).
     */
    @Test
    public void testQueryCaseFollowupRecord_pageableIsForwardedToRequest() {
        String caseNumber = "CASE-F";
        int pageNumber = 2;
        int pageSize = 15;
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        UserModel userModel = buildUserModel();

        CaseFollowupRecordQueryRequestBase req = new CaseFollowupRecordQueryRequestBase();
        req.setCaseNumber(caseNumber);

        when(caseInfoExtRepository.selectChannelCustNoByCaseNumber(caseNumber)).thenReturn(null);
        FollowupRecordReq followupReq = new FollowupRecordReq();
        when(caseFollowupConverter.toFollowupRecordReq(req)).thenReturn(followupReq);

        ArgumentCaptor<FollowupRecordReq> captor = ArgumentCaptor.forClass(FollowupRecordReq.class);
        when(aresPlusFeignClient.queryFollowUpRecordList(captor.capture())).thenReturn(null);

        caseOperatorPageService.queryCaseFollowupRecord(pageable, req, userModel);

        FollowupRecordReq captured = captor.getValue();
        Assert.assertEquals(Integer.valueOf(pageNumber + 1), captured.getPage());
        Assert.assertEquals(Integer.valueOf(pageSize), captured.getSize());
    }

    // -----------------------------------------------------------------------
    // queryPersonalInfoNoSensitive — identAddress fallback to CaseInfoExt
    // -----------------------------------------------------------------------

    /**
     * identAddress is returned from personResp when it is not blank.
     */
    @Test
    public void testQueryPersonalInfoNoSensitive_identAddress_fromPersonResp_whenNotBlank() {
        String caseNumber = "CASE-SEN-001";
        when(caseInfoRepository.findOneByCaseNumber(caseNumber)).thenReturn(buildCaseMap());

        PersonResp personResp = new PersonResp();
        personResp.setIdCardAddress("北京市朝阳区");
        when(collectionChannelFeignClient.getPerson(any(PersonReq.class))).thenReturn(personResp);

        PersonInfoResponse result = caseOperatorPageService.queryPersonalInfoNoSensitive(
                caseNumber, "identAddress", "127.0.0.1", buildUserModel());

        Assert.assertNotNull(result);
        Assert.assertEquals("北京市朝阳区", result.getIdentAddress());
        verify(caseInfoExtRepository, never()).selectIdCardAddressByCaseNumber(anyString());
    }

    /**
     * identAddress falls back to caseInfoExtRepository when personResp returns blank.
     */
    @Test
    public void testQueryPersonalInfoNoSensitive_identAddress_fallsBackToRepo_whenPersonRespBlank() {
        String caseNumber = "CASE-SEN-002";
        when(caseInfoRepository.findOneByCaseNumber(caseNumber)).thenReturn(buildCaseMap());

        PersonResp personResp = new PersonResp();
        personResp.setIdCardAddress("   ");
        when(collectionChannelFeignClient.getPerson(any(PersonReq.class))).thenReturn(personResp);
        when(caseInfoExtRepository.selectIdCardAddressByCaseNumber(caseNumber)).thenReturn("上海市浦东新区");

        PersonInfoResponse result = caseOperatorPageService.queryPersonalInfoNoSensitive(
                caseNumber, "identAddress", "127.0.0.1", buildUserModel());

        Assert.assertNotNull(result);
        Assert.assertEquals("上海市浦东新区", result.getIdentAddress());
        verify(caseInfoExtRepository).selectIdCardAddressByCaseNumber(caseNumber);
    }

    /**
     * identAddress falls back to caseInfoExtRepository when personResp returns null address.
     */
    @Test
    public void testQueryPersonalInfoNoSensitive_identAddress_fallsBackToRepo_whenPersonRespNull() {
        String caseNumber = "CASE-SEN-003";
        when(caseInfoRepository.findOneByCaseNumber(caseNumber)).thenReturn(buildCaseMap());

        PersonResp personResp = new PersonResp();
        personResp.setIdCardAddress(null);
        when(collectionChannelFeignClient.getPerson(any(PersonReq.class))).thenReturn(personResp);
        when(caseInfoExtRepository.selectIdCardAddressByCaseNumber(caseNumber)).thenReturn("广州市天河区");

        PersonInfoResponse result = caseOperatorPageService.queryPersonalInfoNoSensitive(
                caseNumber, "identAddress", "127.0.0.1", buildUserModel());

        Assert.assertNotNull(result);
        Assert.assertEquals("广州市天河区", result.getIdentAddress());
        verify(caseInfoExtRepository).selectIdCardAddressByCaseNumber(caseNumber);
    }

    /**
     * identAddress falls back to caseInfoExtRepository when personResp itself is null.
     */
    @Test
    public void testQueryPersonalInfoNoSensitive_identAddress_fallsBackToRepo_whenPersonRespIsNull() {
        String caseNumber = "CASE-SEN-004";
        when(caseInfoRepository.findOneByCaseNumber(caseNumber)).thenReturn(buildCaseMap());
        when(collectionChannelFeignClient.getPerson(any(PersonReq.class))).thenReturn(null);
        when(caseInfoExtRepository.selectIdCardAddressByCaseNumber(caseNumber)).thenReturn("深圳市南山区");

        PersonInfoResponse result = caseOperatorPageService.queryPersonalInfoNoSensitive(
                caseNumber, "identAddress", "127.0.0.1", buildUserModel());

        Assert.assertNotNull(result);
        Assert.assertEquals("深圳市南山区", result.getIdentAddress());
        verify(caseInfoExtRepository).selectIdCardAddressByCaseNumber(caseNumber);
    }

    /**
     * identAddress is null when both personResp and caseInfoExtRepository return nothing.
     */
    @Test
    public void testQueryPersonalInfoNoSensitive_identAddress_isNull_whenBothSourcesEmpty() {
        String caseNumber = "CASE-SEN-005";
        when(caseInfoRepository.findOneByCaseNumber(caseNumber)).thenReturn(buildCaseMap());

        PersonResp personResp = new PersonResp();
        personResp.setIdCardAddress(null);
        when(collectionChannelFeignClient.getPerson(any(PersonReq.class))).thenReturn(personResp);
        when(caseInfoExtRepository.selectIdCardAddressByCaseNumber(caseNumber)).thenReturn(null);

        PersonInfoResponse result = caseOperatorPageService.queryPersonalInfoNoSensitive(
                caseNumber, "identAddress", "127.0.0.1", buildUserModel());

        Assert.assertNotNull(result);
        Assert.assertNull(result.getIdentAddress());
    }
}
