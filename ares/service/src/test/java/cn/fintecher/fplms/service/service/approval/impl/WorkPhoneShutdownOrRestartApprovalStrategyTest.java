package cn.fintecher.fplms.service.service.approval.impl;

import cn.caijiajia.collectioncore.common.req.WorkPhoneShutdownOrRestartReq;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.feignclient.WorkPhoneFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.entity.domain.PlcMobileOperationLog;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.model.response.ApplyDetailResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.DepartmentService;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.context.MessageSource;

import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WorkPhoneShutdownOrRestartApprovalStrategyTest {

    @Mock
    private PlcMobileOperationLogRepository mockOperationLogRepository;
    @Mock
    private WorkPhoneFeignClient mockWorkPhoneFeignClient;
    @Mock
    private MobileAccountRepository mockMobileAccountRepository;
    @Mock
    private CaseApplyRecordRepository mockCaseApplyRecordRepository;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private MessageSource mockMessageSource;
    @Mock
    private DepartmentService departmentService;
    @Mock
    private MsgNoticeService msgNoticeService;
    @Mock
    private FlowTaskRepository flowTaskRepository;
    @Mock
    private FlowNodeRepository flowNodeRepository;
    @Mock
    private FlowNodeRoleRepository flowNodeRoleRepository;
    @Mock
    private CaseApplyRecordRepository caseApplyRecordRepository;
    @Mock
    private CaseApplyRecordDistributeRepository caseApplyRecordDistributeRepository;
    @Mock
    private CaseApplyRecordHistoryRepository caseApplyRecordHistoryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private WorkPhoneShutdownOrRestartApprovalStrategy workPhoneShutdownOrRestartApprovalStrategyUnderTest;

    @Test
    public void testDoBusinessAfterOverdue() throws Exception {
        // Setup
        // Run the test
        workPhoneShutdownOrRestartApprovalStrategyUnderTest.doBusinessAfterOverdue("applyNo");
    }

    @Test(expected = CjjClientException.class)
    public void testDoBusinessAfterApproveOver_WorkPhoneFeignClientReturnsNoItem() {
        // Setup
        final ApprovalResultDTO approvalResultDTO = ApprovalResultDTO.builder()
                .applyNo("applyNo")
                .applyStatus(ApplyStatus.NOTAPPLY)
                .build();
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .build();

        // Configure PlcMobileOperationLogRepository.queryPlcMobileOperationLogByApplyNo(...).
        final PlcMobileOperationLog plcMobileOperationLog = new PlcMobileOperationLog();
        plcMobileOperationLog.setBizId("bizId");
        plcMobileOperationLog.setType("type");
        plcMobileOperationLog.setDeviceId("deviceId");
        plcMobileOperationLog.setStatus("status");
        plcMobileOperationLog.setReason("reason");
        plcMobileOperationLog.setOperatorUserName("operatorUserName");
        when(mockOperationLogRepository.queryPlcMobileOperationLogByApplyNo("applyNo"))
                .thenReturn(plcMobileOperationLog);

//        when(mockWorkPhoneFeignClient.shutdownOrRestart(
//                new WorkPhoneShutdownOrRestartReq("bizId", "deviceId", "type"))).thenReturn(ResultDto.fail());

        // Run the test
        workPhoneShutdownOrRestartApprovalStrategyUnderTest.doBusinessAfterApproveOver(approvalResultDTO, userModel);
    }

    @Test
    public void testGetApproval_PlcMobileOperationLogRepositoryReturnsNull() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptIds(Arrays.asList(0L))
                .build();
        when(mockOperationLogRepository.queryPlcMobileOperationLogByApplyNo("applyNo")).thenReturn(null);

        // Run the test
        final ApplyDetailResponse result = workPhoneShutdownOrRestartApprovalStrategyUnderTest.getApproval("applyNo",
                userModel);

        // Verify the results
    }

    @Test
    public void testGetApproval_UsesCurrentSimPhone() {
        final UserModel userModel = UserModel.builder()
                .userId(1L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptIds(Arrays.asList(0L))
                .build();

        CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setApplyNo("applyNo");
        caseApplyRecord.setApplyTime(new Date());
        when(mockCaseApplyRecordRepository.queryByApplyNo("applyNo")).thenReturn(caseApplyRecord);

        PlcMobileOperationLog plcMobileOperationLog = new PlcMobileOperationLog();
        plcMobileOperationLog.setApplyNo("applyNo");
        plcMobileOperationLog.setOperatorUserName("operator");
        plcMobileOperationLog.setDeviceId("deviceId");
        plcMobileOperationLog.setReason("reason");
        plcMobileOperationLog.setType("RESTART");
        when(mockOperationLogRepository.queryPlcMobileOperationLogByApplyNo("applyNo"))
                .thenReturn(plcMobileOperationLog);

        MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileAccount("account");
        mobileAccount.setCurrentSimSlot(2);
        mobileAccount.setMobileNumber("13800138000");
        mobileAccount.setMobileNumber2("13900139000");
        when(mockMobileAccountRepository.findmobileAccountByStaffUserName("operator")).thenReturn(mobileAccount);

        ApplyDetailResponse result = workPhoneShutdownOrRestartApprovalStrategyUnderTest.getApproval("applyNo", userModel);

        assertNotNull(result);
        assertNotNull(result.getApplyContent());
        assertEquals("13900139000", result.getApplyContent().getWorkPhoneNumber());
    }

}
