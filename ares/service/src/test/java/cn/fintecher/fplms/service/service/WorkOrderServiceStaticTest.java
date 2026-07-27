package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.fintecher.fplms.common.bo.AuditWorkOrderBo;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.dto.approval.ApprovalDTO;
import cn.fintecher.fplms.service.model.request.AuditWorkOrderRequest;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.request.CasePauseActiveRequest;
import cn.fintecher.fplms.service.model.request.WorkOrderRequest;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.approval.Approval;
import cn.fintecher.fplms.service.service.approval.impl.WorkOrderApprovalStrategy;
import cn.fintecher.fplms.service.utils.SpringContextUtils;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@PrepareForTest({Approval.class, SpringContextUtils.class})
@RunWith(PowerMockRunner.class)
public class WorkOrderServiceStaticTest {

    @Mock
    private PlcWorkOrderRepository plcWorkOrderRepository;

    @Mock
    private Configs configs;
    @Mock
    private CaseInfoRepository caseInfoRepository;
    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Mock
    private UserRepository userRepository;
    @Mock
    private  RedisTemplate redisTemplate;

    @Mock
    private PlcWorkOrderHandleRecordRepository plcWorkOrderHandleRecordRepository;

    @Mock
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Mock
    private PersonalContactRepository personalContactRepository;

    @Mock
    private ConstantConfigRepository constantConfigRepository;

    @Mock
    private WorkOrderApprovalStrategy workOrderApprovalStrategy;
    @Mock
    private CasePauseActiveService casePauseActiveService;
    @Mock
    private CaseApplyRecordRepository caseApplyRecordRepository;

    @Mock
    private ResourceRepository resourceRepository;
    @Mock
    private AresPlusFeignClient aresPlusFeignClient;
    @InjectMocks
    private WorkOrderService workOrderService;


    @Test
    public void testhandleOrder(){
        WorkOrderRequest request = new WorkOrderRequest();
        request.setStopDays("1");
        request.setStopType(WorkOrderStopType.SMS.toString());
        request.setStopReason("1");
        request.setIsStopForever("1");
        request.setBpmNo("1");
        UserModel userModel = new UserModel();
        userModel.setDeptAllUserId(Arrays.asList(1l));
        userModel.setUserId(1l);
        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setOperatorId(1l);
        plcWorkOrder.setStopType(WorkOrderStopType.CASE);
        plcWorkOrder.setStopReason("2");
        plcWorkOrder.setTaskType(WorkOrderTaskType.STOP.name());
        plcWorkOrder.setStopMobile("123");
        plcWorkOrder.setUid("11");
        plcWorkOrder.setIsStopForever(1);
        plcWorkOrder.setStopDays("2");
        Optional<PlcWorkOrder> one =Optional.of(plcWorkOrder);
        when(plcWorkOrderRepository.findOne(any(BooleanBuilder.class))).thenReturn(one);

        when(constantConfigRepository.findByParamCode("stopTime")).thenReturn("1,1");

        when(plcWorkOrderHandleRecordRepository.save(any())).thenReturn(null);
        User user = new User();
        Department department = new Department();
        department.setId(1l);
        user.setDepartment(department);
        Optional<User> userOpt=Optional.of(user);
        when(userRepository.findById(userModel.getUserId())).thenReturn(userOpt);

        when(userRepository.findDeptByUser(plcWorkOrder.getOperatorId())).thenReturn(1l);

        when(userRepository.findUserBySub(anyLong())).thenReturn(Arrays.asList(1l));
        ApplyCategory applyCategory = ApplyCategory.WORK_ORDER;
        Approval approval = workOrderApprovalStrategy;
        PowerMockito.mockStatic(Approval.class);

        PowerMockito.mockStatic(SpringContextUtils.class);

        PowerMockito.when(Approval.ApplyCategory2Strategy.get(applyCategory)).thenReturn(workOrderApprovalStrategy);

        PowerMockito.when(SpringContextUtils.getBean(WorkOrderApprovalStrategy.class)).thenReturn(workOrderApprovalStrategy);

        ApplyResponse applyResponse = ApplyResponse.createResponse();
        applyResponse.setApplyNo("123");

        CaseApplyRecordCommonRequest caseApplyRecordCommonRequest = new CaseApplyRecordCommonRequest();
        caseApplyRecordCommonRequest.setApplyCategory(applyCategory);
        caseApplyRecordCommonRequest.setRemark(request.getRemark());
        caseApplyRecordCommonRequest.setBpmNo(request.getBpmNo());
        when(approval.createApproval(caseApplyRecordCommonRequest, userModel)).thenReturn(applyResponse);


        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("123");
        when(caseInfoRepository.findByUid(plcWorkOrder.getUid())).thenReturn(caseInfo);

        PersonalContact contValue = new PersonalContact();
        contValue.setId(1l);
        when(personalContactRepository.findFirstByCaseNumberAndContValueOrderByCreatedAtDesc(caseInfo.getCaseNumber(), plcWorkOrder.getStopMobile())).thenReturn(contValue);

        Optional<CaseInfo> one1 = Optional.of(caseInfo);
        when(caseInfoRepository.findOne(QCaseInfo.caseInfo.uid.eq(plcWorkOrder.getUid()))).thenReturn(one1);


        Map<String, Object> result = new HashMap<>();
        result.put("applyNo","123");
        CasePauseActiveRequest casePauseActiveRequest = new CasePauseActiveRequest();
        PowerMockito.when(casePauseActiveService.caseStopOrRemove(casePauseActiveRequest, userModel)).thenReturn(result);

        when(caseApplyRecordRepository.queryApplyCategoryByApplyNo("123")).thenReturn(applyCategory);

        workOrderService.handleOrder(request,userModel);

    }


    @Test
    public void testauditWorkOrder(){
        AuditWorkOrderRequest request = new AuditWorkOrderRequest();
        AuditWorkOrderBo auditWorkOrder = new AuditWorkOrderBo();
        auditWorkOrder.setBpmNo("123");
        auditWorkOrder.setApplyNo("");
        auditWorkOrder.setStep(1);
        request.setAuditWorkOrder(Arrays.asList(auditWorkOrder));
        request.setAuditResult(WorkOrderAuditStatus.PASS.name());
        UserModel userModel=new UserModel();
        userModel.setUserId(1l);
        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setBpmNo("123");
        plcWorkOrder.setTaskType(WorkOrderTaskType.STOP.name());
        plcWorkOrder.setUid("123");
        plcWorkOrder.setStopType(WorkOrderStopType.CASE);
        plcWorkOrder.setIsStopForever(1);
        plcWorkOrder.setOrderStatus(2);
        Optional<PlcWorkOrder> one = Optional.of(plcWorkOrder);
        when(plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(auditWorkOrder.getBpmNo()))).thenReturn(one);

        PlcWorkOrderHandleRecord handleRecord = new PlcWorkOrderHandleRecord();
        handleRecord.setHandleType(WorkOrderHandleType.REPLY_APPLY);

        when(plcWorkOrderHandleRecordRepository.findFirstByBpmNoOrderByCreatedAtDesc(plcWorkOrder.getBpmNo())).thenReturn(handleRecord);


        CaseInfo caseInfo = new CaseInfo();
        when(caseInfoRepository.findByUid(plcWorkOrder.getUid())).thenReturn(caseInfo);

        Optional<CaseInfo> oneOpt = Optional.empty();
        when(caseInfoRepository.findOne(QCaseInfo.caseInfo.uid.eq(plcWorkOrder.getUid()))).thenReturn(oneOpt);


        Iterable<PlcWorkOrderHandleRecord> handleRecords = Arrays.asList(handleRecord);
        when(plcWorkOrderHandleRecordRepository.findAll(ArgumentMatchers.any(Predicate.class),
                ArgumentMatchers.any(Sort.class))).thenReturn(handleRecords);

        ApplyCategory applyCategory = ApplyCategory.WORK_ORDER;
        Approval approval = workOrderApprovalStrategy;
        PowerMockito.mockStatic(Approval.class);

        PowerMockito.mockStatic(SpringContextUtils.class);

        PowerMockito.when(Approval.ApplyCategory2Strategy.get(applyCategory)).thenReturn(workOrderApprovalStrategy);

        PowerMockito.when(SpringContextUtils.getBean(WorkOrderApprovalStrategy.class)).thenReturn(workOrderApprovalStrategy);

        ApprovalDTO approvalDTO = ApprovalDTO.builder()
                .applyNo(auditWorkOrder.getApplyNo())
                .step(auditWorkOrder.getStep())
                .applyStatus(ApplyStatus.findType(request.getAuditResult()))
                .approvalOpinion(request.getAuditRemark())
                .build();

        PowerMockito.doNothing().when(approval).approve(approvalDTO,userModel);
//        when(approval.approve(approvalDTO,userModel)).thenReturn(true);


        when(caseApplyRecordRepository.queryApplyCategoryByApplyNo(anyString())).thenReturn(applyCategory);

        workOrderService.auditWorkOrder(request,userModel);
    }

    @Test
    public void testTrySendMsg() {
        AuditWorkOrderRequest request = new AuditWorkOrderRequest();
        AuditWorkOrderBo auditWorkOrder = new AuditWorkOrderBo();
        auditWorkOrder.setBpmNo("123");
        auditWorkOrder.setApplyNo("");
        auditWorkOrder.setStep(1);
        request.setAuditWorkOrder(Arrays.asList(auditWorkOrder));
        request.setAuditResult(WorkOrderAuditStatus.PASS.name());
        UserModel userModel = new UserModel();
        userModel.setUserId(1l);

        workOrderService.tryAfterAuditWorkOrder(request, userModel);
    }

}
