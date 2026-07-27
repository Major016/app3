package cn.fintecher.fplms.service.service.reduction;

import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.QueryWorkOrderInfoReq;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.QueryWorkOrderInfoResp;
import cn.caijiajia.accountingoperation.feignclient.CustomerAccountAdjustFeignClient;
import cn.caijiajia.collection.common.req.ReductionFrontDataReq;
import cn.caijiajia.collection.common.resp.ReductionFrontDataResp;
import cn.caijiajia.collection.feignclient.ReductionFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.UploadType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.ReductionMonthData;
import cn.fintecher.fplms.entity.domain.ReductionRule;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.request.ReductionRecordRequest;
import cn.fintecher.fplms.service.model.request.ReductionRuleListRequest;
import cn.fintecher.fplms.service.model.request.ReductionRuleProportionRequest;
import cn.fintecher.fplms.service.model.request.ReductionRuleRequest;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.ReductionMonthDataRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.UserRoleDataAuthService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ReductionServiceTest {

    @Mock
    private ReductionFeignClient mockReductionFeignClient;
    @Mock
    private CustomerAccountAdjustFeignClient mockCustomerAccountAdjustFeignClient;
    @Mock
    private ReductionRuleService mockReductionRuleService;
    @Mock
    private UserRoleDataAuthService mockUserRoleDataAuthService;
    @Mock
    private ReductionMonthDataRepository mockReductionMonthDataRepository;
    @Mock
    private SwitchConfigs mockSwitchConfigs;
    @Mock
    private DistributedLock mockDistributedLock;
    @Mock
    private UserRepository mockUserRepository;

    @InjectMocks
    private ReductionService reductionServiceUnderTest;

    @Test
    public void testAddReductionRule() {
        // Setup
        final ReductionRuleRequest request = new ReductionRuleRequest();
        request.setCode("code");
        request.setName("name");
        request.setStatus(0);
        final ReductionRuleProportionRequest reductionRuleProportionRequest = new ReductionRuleProportionRequest();
        reductionRuleProportionRequest.setCustomerLevel("customerLevel");
        request.setReductionRuleProportions(Arrays.asList(reductionRuleProportionRequest));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .deptAllUserId(Arrays.asList(0L))
                .build();
        when(mockDistributedLock.tryLock(DistributedLockConstant.REDUCTION_RULE_SAVE_LOCK + "code")).thenReturn(false);

        // Run the test
        reductionServiceUnderTest.addReductionRule(request, userModel);

        // Verify the results
    }

    @Test
    public void testAddReductionRule_DistributedLockTryLockReturnsTrue() {
        // Setup
        final ReductionRuleRequest request = new ReductionRuleRequest();
        request.setCode("code");
        request.setName("name");
        request.setStatus(0);
        final ReductionRuleProportionRequest reductionRuleProportionRequest = new ReductionRuleProportionRequest();
        reductionRuleProportionRequest.setCustomerLevel("customerLevel");
        request.setReductionRuleProportions(Arrays.asList(reductionRuleProportionRequest));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .deptAllUserId(Arrays.asList(0L))
                .build();
        when(mockDistributedLock.tryLock(DistributedLockConstant.REDUCTION_RULE_SAVE_LOCK + "code")).thenReturn(true);

        // Run the test
        reductionServiceUnderTest.addReductionRule(request, userModel);
    }

    @Test
    public void testDeleteReductionRule() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .deptAllUserId(Arrays.asList(0L))
                .build();

        // Configure ReductionRuleService.checkReductionRuleWhenDelete(...).
        final ReductionRule reductionRule = new ReductionRule();
        reductionRule.setOperatorId(0L);
        reductionRule.setOperatorRealName("userName");
        reductionRule.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule.setCode("code");
        when(mockReductionRuleService.checkReductionRuleWhenDelete(0L)).thenReturn(reductionRule);

        // Run the test
        reductionServiceUnderTest.deleteReductionRule(0L, userModel);

        // Verify the results
        // Confirm ReductionRuleService.deleteReductionRule(...).
        final ReductionRule reductionRule1 = new ReductionRule();
        reductionRule1.setOperatorId(0L);
        reductionRule1.setOperatorRealName("userName");
        reductionRule1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule1.setCode("code");
        verify(mockReductionRuleService).deleteReductionRule(reductionRule1);
    }

    @Test
    public void testUpdateReductionRule() {
        // Setup
        final ReductionRuleRequest request = new ReductionRuleRequest();
        request.setCode("code");
        request.setName("name");
        request.setStatus(0);
        final ReductionRuleProportionRequest reductionRuleProportionRequest = new ReductionRuleProportionRequest();
        reductionRuleProportionRequest.setCustomerLevel("customerLevel");
        request.setReductionRuleProportions(Arrays.asList(reductionRuleProportionRequest));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .deptAllUserId(Arrays.asList(0L))
                .build();
        when(mockDistributedLock.tryLock(DistributedLockConstant.REDUCTION_RULE_SAVE_LOCK + "code")).thenReturn(false);

        // Run the test
        reductionServiceUnderTest.updateReductionRule(0L, request, userModel);

        // Verify the results
    }

    @Test
    public void testUpdateReductionRule_DistributedLockTryLockReturnsTrue() {
        // Setup
        final ReductionRuleRequest request = new ReductionRuleRequest();
        request.setCode("code");
        request.setName("name");
        request.setStatus(0);
        final ReductionRuleProportionRequest reductionRuleProportionRequest = new ReductionRuleProportionRequest();
        reductionRuleProportionRequest.setCustomerLevel("customerLevel");
        request.setReductionRuleProportions(Arrays.asList(reductionRuleProportionRequest));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .deptAllUserId(Arrays.asList(0L))
                .build();
        when(mockDistributedLock.tryLock(DistributedLockConstant.REDUCTION_RULE_SAVE_LOCK + "code")).thenReturn(true);

        // Run the test
        reductionServiceUnderTest.updateReductionRule(0L, request, userModel);
    }

    @Test
    public void testGetReductionRule() {
        // Setup
        final ReductionRuleResponse expectedResult = new ReductionRuleResponse();
        expectedResult.setId(0L);
        expectedResult.setCode("code");
        expectedResult.setName("name");
        expectedResult.setStatus(0);
        final ReductionRuleProportionResponse reductionRuleProportionResponse = new ReductionRuleProportionResponse();
        expectedResult.setReductionRuleProportions(Arrays.asList(reductionRuleProportionResponse));

        // Configure ReductionRuleService.getReductionRule(...).
        final ReductionRuleResponse reductionRuleResponse = new ReductionRuleResponse();
        reductionRuleResponse.setId(0L);
        reductionRuleResponse.setCode("code");
        reductionRuleResponse.setName("name");
        reductionRuleResponse.setStatus(0);
        final ReductionRuleProportionResponse reductionRuleProportionResponse1 = new ReductionRuleProportionResponse();
        reductionRuleResponse.setReductionRuleProportions(Arrays.asList(reductionRuleProportionResponse1));
        when(mockReductionRuleService.getReductionRule(0L)).thenReturn(reductionRuleResponse);

        // Run the test
        final ReductionRuleResponse result = reductionServiceUnderTest.getReductionRule(0L);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testGetReductionRuleList() {
        // Setup
        final ReductionRuleListRequest request = new ReductionRuleListRequest();
        request.setCodes(Arrays.asList("value"));
        request.setNames(Arrays.asList("value"));
        request.setStatus(0);
        request.setPage(0);
        request.setSize(0);

        // Configure ReductionRuleService.getReductionRuleList(...).
        final ReductionRuleListResponse reductionRuleListResponse = new ReductionRuleListResponse();
        reductionRuleListResponse.setId(0L);
        reductionRuleListResponse.setCode("code");
        reductionRuleListResponse.setName("name");
        reductionRuleListResponse.setStatus(0);
        reductionRuleListResponse.setOperatorRealName("operatorRealName");
        final Page<ReductionRuleListResponse> reductionRuleListResponses = new PageImpl<>(
                Arrays.asList(reductionRuleListResponse));
        final ReductionRuleListRequest request1 = new ReductionRuleListRequest();
        request1.setCodes(Arrays.asList("value"));
        request1.setNames(Arrays.asList("value"));
        request1.setStatus(0);
        request1.setPage(0);
        request1.setSize(0);
        when(mockReductionRuleService.getReductionRuleList(request1)).thenReturn(reductionRuleListResponses);

        // Run the test
        final Page<ReductionRuleListResponse> result = reductionServiceUnderTest.getReductionRuleList(request);

        // Verify the results
    }

    @Test
    public void testGetReductionRuleList_ReductionRuleServiceReturnsNoItems() {
        // Setup
        final ReductionRuleListRequest request = new ReductionRuleListRequest();
        request.setCodes(Arrays.asList("value"));
        request.setNames(Arrays.asList("value"));
        request.setStatus(0);
        request.setPage(0);
        request.setSize(0);

        // Configure ReductionRuleService.getReductionRuleList(...).
        final ReductionRuleListRequest request1 = new ReductionRuleListRequest();
        request1.setCodes(Arrays.asList("value"));
        request1.setNames(Arrays.asList("value"));
        request1.setStatus(0);
        request1.setPage(0);
        request1.setSize(0);
        when(mockReductionRuleService.getReductionRuleList(request1))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Run the test
        final Page<ReductionRuleListResponse> result = reductionServiceUnderTest.getReductionRuleList(request);

        // Verify the results
    }

    @Test(expected = CjjClientException.class)
    public void testUploadRuleMonthData() {
        // Setup
        final MultipartFile file = new MockMultipartFile("name", "content".getBytes());
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .deptAllUserId(Arrays.asList(0L))
                .build();
        final ReductionMonthDataResponse expectedResult = ReductionMonthDataResponse.builder()
                .isSuccess(CommonFlag.YES)
                .errorMsg(Arrays.asList("value"))
                .build();

        // Configure ReductionMonthDataRepository.queryByMonthAndRuleCode(...).
        final ReductionMonthData reductionMonthData = new ReductionMonthData();
        reductionMonthData.setOperatorId(0L);
        reductionMonthData.setOperatorRealName("userName");
        reductionMonthData.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionMonthData.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionMonthData.setMonthKey("monthKey");
        reductionMonthData.setRuleCode("ruleCode");
        reductionMonthData.setQueueName("queueName");
        reductionMonthData.setCanAdjustNum(0);
        reductionMonthData.setCanAdjustAmount(new BigDecimal("0.00"));
//        when(mockReductionMonthDataRepository.queryByMonthAndRuleCode("monthKey", "ruleCode"))
//                .thenReturn(reductionMonthData);

        // Run the test
        final ReductionMonthDataResponse result = reductionServiceUnderTest.uploadRuleMonthData(file, UploadType.cover,
                userModel);
    }

    @Test(expected = CjjClientException.class)
    public void testUploadRuleMonthData_ReductionMonthDataRepositoryQueryByMonthAndRuleCodeReturnsNull() {
        // Setup
        final MultipartFile file = new MockMultipartFile("name", "content".getBytes());
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .deptAllUserId(Arrays.asList(0L))
                .build();
        final ReductionMonthDataResponse expectedResult = ReductionMonthDataResponse.builder()
                .isSuccess(CommonFlag.YES)
                .errorMsg(Arrays.asList("value"))
                .build();
//        when(mockReductionMonthDataRepository.queryByMonthAndRuleCode("monthKey", "ruleCode")).thenReturn(null);

        // Run the test
        final ReductionMonthDataResponse result = reductionServiceUnderTest.uploadRuleMonthData(file, UploadType.cover,
                userModel);

        // Verify the results
        assertEquals(expectedResult, result);

        // Confirm ReductionMonthDataRepository.saveAll(...).
        final ReductionMonthData reductionMonthData = new ReductionMonthData();
        reductionMonthData.setOperatorId(0L);
        reductionMonthData.setOperatorRealName("userName");
        reductionMonthData.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionMonthData.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionMonthData.setMonthKey("monthKey");
        reductionMonthData.setRuleCode("ruleCode");
        reductionMonthData.setQueueName("queueName");
        reductionMonthData.setCanAdjustNum(0);
        reductionMonthData.setCanAdjustAmount(new BigDecimal("0.00"));
        final List<ReductionMonthData> iterable = Arrays.asList(reductionMonthData);
        verify(mockReductionMonthDataRepository).saveAll(iterable);
    }

    @Test
    public void testGetReductionRecordList() {
        // Setup
        final ReductionRecordRequest request = new ReductionRecordRequest();
        request.setUid("uid");
        request.setAdjustmentRange("adjustmentRange");
        request.setAdjustmentCategory("adjustmentCategory");
        request.setBpmNo("bpmNo");
        request.setAdjustmentAmountMin(0);
        request.setAdjustmentAmountMax(0);
        request.setStatus("status");
        request.setCreatedAtStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCreatedAtEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setOperatorName("operatorName");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .deptAllUserId(Arrays.asList(0L))
                .build();

        // Configure UserRepository.findByRealName(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByRealName("operatorName")).thenReturn(user);

//        when(mockSwitchConfigs.getAresReductionDataAuthSwitch()).thenReturn(0);
//        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder()
//                .userName("userName")
//                .userId(0L)
//                .deptAllUserId(Arrays.asList(0L))
//                .build())).thenReturn(Arrays.asList(0L));

        // Configure CustomerAccountAdjustFeignClient.queryWorkOrderInfo(...).
        final QueryWorkOrderInfoResp.WorkOrderInfo workOrderInfo = new QueryWorkOrderInfoResp.WorkOrderInfo();
        workOrderInfo.setTaskNo("bpmNo");
        workOrderInfo.setUid("uid");
        workOrderInfo.setStatus("status");
        workOrderInfo.setAdjustExceed("adjustExceed");
        workOrderInfo.setAdjustType("adjustmentCategory");
        workOrderInfo.setAdjustAmount(0);
        workOrderInfo.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        workOrderInfo.setHandleId(0L);
        final QueryWorkOrderInfoResp queryWorkOrderInfoResp = new QueryWorkOrderInfoResp(0L,
                Arrays.asList(workOrderInfo));
        when(mockCustomerAccountAdjustFeignClient.queryWorkOrderInfo(any(QueryWorkOrderInfoReq.class)))
                .thenReturn(queryWorkOrderInfoResp);

        // Configure UserRepository.findById(...).
        final User user2 = new User();
        user2.setId(0L);
        user2.setOperatorId(0L);
        user2.setOperatorRealName("operatorRealName");
        user2.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user2.setRealName("realName");
        final Optional<User> user1 = Optional.of(user2);
        when(mockUserRepository.findById(0L)).thenReturn(user1);

        // Run the test
        final Page<ReductionRecordResponse> result = reductionServiceUnderTest.getReductionRecordList(request,
                PageRequest.of(0, 1), userModel);

        // Verify the results
    }

    @Test
    public void testGetReductionRecordList_UserRoleDataAuthServiceReturnsNoItems() {
        // Setup
        final ReductionRecordRequest request = new ReductionRecordRequest();
        request.setUid("uid");
        request.setAdjustmentRange("adjustmentRange");
        request.setAdjustmentCategory("adjustmentCategory");
        request.setBpmNo("bpmNo");
        request.setAdjustmentAmountMin(0);
        request.setAdjustmentAmountMax(0);
        request.setStatus("status");
        request.setCreatedAtStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCreatedAtEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setOperatorName("operatorName");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .deptAllUserId(Arrays.asList(0L))
                .build();
//        when(mockSwitchConfigs.getAresReductionDataAuthSwitch()).thenReturn(0);
//        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder()
//                .userName("userName")
//                .userId(0L)
//                .deptAllUserId(Arrays.asList(0L))
//                .build())).thenReturn(Collections.emptyList());

        // Configure CustomerAccountAdjustFeignClient.queryWorkOrderInfo(...).
        final QueryWorkOrderInfoResp.WorkOrderInfo workOrderInfo = new QueryWorkOrderInfoResp.WorkOrderInfo();
        workOrderInfo.setTaskNo("bpmNo");
        workOrderInfo.setUid("uid");
        workOrderInfo.setStatus("status");
        workOrderInfo.setAdjustExceed("adjustExceed");
        workOrderInfo.setAdjustType("adjustmentCategory");
        workOrderInfo.setAdjustAmount(0);
        workOrderInfo.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        workOrderInfo.setHandleId(0L);
        final QueryWorkOrderInfoResp queryWorkOrderInfoResp = new QueryWorkOrderInfoResp(0L,
                Arrays.asList(workOrderInfo));
//        when(mockCustomerAccountAdjustFeignClient.queryWorkOrderInfo(any(QueryWorkOrderInfoReq.class)))
//                .thenReturn(queryWorkOrderInfoResp);

        // Configure UserRepository.findById(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setOperatorId(0L);
        user1.setOperatorRealName("operatorRealName");
        user1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setRealName("realName");
        final Optional<User> user = Optional.of(user1);
//        when(mockUserRepository.findById(0L)).thenReturn(user);

        // Run the test
        final Page<ReductionRecordResponse> result = reductionServiceUnderTest.getReductionRecordList(request,
                PageRequest.of(0, 1), userModel);

        // Verify the results
    }

    @Test
    public void testGetReductionRecordList_CustomerAccountAdjustFeignClientReturnsNull() {
        // Setup
        final ReductionRecordRequest request = new ReductionRecordRequest();
        request.setUid("uid");
        request.setAdjustmentRange("adjustmentRange");
        request.setAdjustmentCategory("adjustmentCategory");
        request.setBpmNo("bpmNo");
        request.setAdjustmentAmountMin(0);
        request.setAdjustmentAmountMax(0);
        request.setStatus("status");
        request.setCreatedAtStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCreatedAtEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setOperatorName("operatorName");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .deptAllUserId(Arrays.asList(0L))
                .build();

        // Configure UserRepository.findByRealName(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByRealName("operatorName")).thenReturn(user);

        when(mockCustomerAccountAdjustFeignClient.queryWorkOrderInfo(any(QueryWorkOrderInfoReq.class)))
                .thenReturn(null);

        // Run the test
        final Page<ReductionRecordResponse> result = reductionServiceUnderTest.getReductionRecordList(request,
                PageRequest.of(0, 1), userModel);

        // Verify the results
    }

    @Test
    public void testGetReductionRecordList_UserRepositoryFindByIdReturnsAbsent() {
        // Setup
        final ReductionRecordRequest request = new ReductionRecordRequest();
        request.setUid("uid");
        request.setAdjustmentRange("adjustmentRange");
        request.setAdjustmentCategory("adjustmentCategory");
        request.setBpmNo("bpmNo");
        request.setAdjustmentAmountMin(0);
        request.setAdjustmentAmountMax(0);
        request.setStatus("status");
        request.setCreatedAtStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCreatedAtEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setOperatorName("operatorName");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .deptAllUserId(Arrays.asList(0L))
                .build();

        // Configure UserRepository.findByRealName(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("operatorRealName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("realName");
        when(mockUserRepository.findByRealName("operatorName")).thenReturn(user);

        // Configure CustomerAccountAdjustFeignClient.queryWorkOrderInfo(...).
        final QueryWorkOrderInfoResp.WorkOrderInfo workOrderInfo = new QueryWorkOrderInfoResp.WorkOrderInfo();
        workOrderInfo.setTaskNo("bpmNo");
        workOrderInfo.setUid("uid");
        workOrderInfo.setStatus("status");
        workOrderInfo.setAdjustExceed("adjustExceed");
        workOrderInfo.setAdjustType("adjustmentCategory");
        workOrderInfo.setAdjustAmount(0);
        workOrderInfo.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        workOrderInfo.setHandleId(0L);
        final QueryWorkOrderInfoResp queryWorkOrderInfoResp = new QueryWorkOrderInfoResp(0L,
                Arrays.asList(workOrderInfo));
        when(mockCustomerAccountAdjustFeignClient.queryWorkOrderInfo(any(QueryWorkOrderInfoReq.class)))
                .thenReturn(queryWorkOrderInfoResp);

        when(mockUserRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        final Page<ReductionRecordResponse> result = reductionServiceUnderTest.getReductionRecordList(request,
                PageRequest.of(0, 1), userModel);

        // Verify the results
    }

    @Test
    public void testGetAccountDataV2(){
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .deptAllUserId(Arrays.asList(0L))
                .build();

        reductionServiceUnderTest.getAccountDataV2(userModel);
    }
}
