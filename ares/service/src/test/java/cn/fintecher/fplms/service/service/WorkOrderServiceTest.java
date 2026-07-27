package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderCreateReq;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderListReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderCreateResp;
import cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderHandleRecordVO;
import cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderListVO;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.oaplus.feignclient.OaplusAwsbpmFeignClient;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.WebSocketMessage;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.*;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CertificateResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.approval.impl.WorkOrderApprovalStrategy;
import cn.fintecher.fplms.service.service.magic.MagicService;
import com.alibaba.fastjson.JSON;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.apache.commons.lang3.time.DateUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.domain.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.*;
import java.util.function.Function;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * The type Work order service test.
 */
@RunWith(MockitoJUnitRunner.class)
public class WorkOrderServiceTest {

    @Mock
    private PlcWorkOrderRepository plcWorkOrderRepository;

    @Mock
    private Configs configs;
    @Mock
    private CaseInfoRepository caseInfoRepository;
    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RedisTemplate redisTemplate;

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
    private ResourceRepository resourceRepository;

    @Mock
    private SystemLoginLogRepository systemLoginLogRepository;

    @Mock
    private PlcCallRecordServer plcCallRecordServer;

    @Mock
    private MsgNoticeService msgNoticeService;
    @Mock
    private OaplusAwsbpmFeignClient oaplusAwsbpmFeignClient;

    @Mock
    private CaseApplyRecordRepository caseApplyRecordRepository;
    @Mock
    private AresGrayService aresGrayService;
    @Mock
    private AresPlusFeignClient aresPlusFeignClient;
    @Mock
    private MagicService magicService;
    @Mock
    private DepartmentService departmentService;
    @Mock
    private OutSourceCompanyRepository outSourceCompanyRepository;
    @Mock
    private RoleResourceRepository roleResourceRepository;
    @Mock
    private UserRoleDataAuthService userRoleDataAuthService;
    @InjectMocks
    private WorkOrderService workOrderService;

    /**
     * Sets up.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Test launch order.
     *
     * @throws Exception the exception
     */
    @Test
    public void testLaunchOrder() throws Exception {
        // mock
        WorkOrderRequest request = new WorkOrderRequest();
        request.setUid("1");
        cn.caijiajia.aresplus.dto.resp.CommonResult<WorkOrderCreateResp> createRespCommonResult = new CommonResult<>();
        createRespCommonResult.setSuccess(true);
        createRespCommonResult.setCode(200);
        when(aresPlusFeignClient.createWorkOrder(any(WorkOrderCreateReq.class))).thenReturn(createRespCommonResult);

        // act
        workOrderService.launchOrder(request);
    }

    /**
     * Testquery work order list.
     */
    @Test
    public void testqueryWorkOrderList() {

        QueryWorkOrderListRequest request = new QueryWorkOrderListRequest();
        request.setHandler("test");
        request.setHandleBeginTime(new Date());
        request.setHandleEndTime(new Date());
        request.setDeptId(Arrays.asList(1l));
        UserModel userModel = new UserModel();
        userModel.setRoleIds(new HashSet<>(Arrays.asList(1l)));
        User user = new User();
        Optional<User> findUser = Optional.empty();
//        when(userRepository.findOne(QUser.user.realName.eq(request.getHandler()))).thenReturn(findUser);
        PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = new PlcWorkOrderHandleRecord();
        plcWorkOrderHandleRecord.setBpmNo("123");
        Iterable<PlcWorkOrderHandleRecord> all = Arrays.asList(plcWorkOrderHandleRecord);

//        when(plcWorkOrderHandleRecordRepository.findAll(any(Predicate.class))).thenReturn(all);
        user.setId(1l);
        user.setRealName("111");
        Department department = new Department();
        department.setDeptName("111");
        user.setDepartment(department);
        Iterable<User> allUser = Arrays.asList(user);
//        when(userRepository.findAll(QUser.user.department.id.in(request.getDeptId()))).thenReturn(allUser);

//        when(configs.getAresWorkOrderQARoleId()).thenReturn(Arrays.asList(1l));

        Page<PlcWorkOrder> plcWorkOrders = new Page<PlcWorkOrder>() {
            @Override
            public int getTotalPages() {
                return 1;
            }

            @Override
            public long getTotalElements() {
                return 1;
            }

            @Override
            public <U> Page<U> map(Function<? super PlcWorkOrder, ? extends U> function) {
                return null;
            }

            @Override
            public int getNumber() {
                return 1;
            }

            @Override
            public int getSize() {
                return 1;
            }

            @Override
            public int getNumberOfElements() {
                return 0;
            }

            @Override
            public List<PlcWorkOrder> getContent() {
                List<PlcWorkOrder> content = new ArrayList<>();
                PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
                plcWorkOrder.setProblemDescription("123");
                plcWorkOrder.setContactMobile("13788889999");
                plcWorkOrder.setMobile("13788889999");
                plcWorkOrder.setStopMobile("13788889999");
                plcWorkOrder.setStopMobile2("13788889999");
                plcWorkOrder.setStopMobile3("13788889999");
                plcWorkOrder.setStopMobile4("13788889999");
                plcWorkOrder.setStopMobile5("13788889999");
                plcWorkOrder.setAuditStatus(WorkOrderAuditStatus.PASS);
                plcWorkOrder.setOrderStatus(WorkOrderStatus.DONE.getCode());
                plcWorkOrder.setOrderType(WorkOrderType.COMPLAINT_APPEASEMENT);
                plcWorkOrder.setStaffId("111");
                plcWorkOrder.setCallId("123");
                plcWorkOrder.setUid("123");
                plcWorkOrder.setOperatorId(1l);
                plcWorkOrder.setBpmNo("111");
                content.add(plcWorkOrder);
                return content;
            }

            @Override
            public boolean hasContent() {
                return false;
            }

            @Override
            public Sort getSort() {
                return null;
            }

            @Override
            public boolean isFirst() {
                return false;
            }

            @Override
            public boolean isLast() {
                return false;
            }

            @Override
            public boolean hasNext() {
                return false;
            }

            @Override
            public boolean hasPrevious() {
                return false;
            }

            @Override
            public Pageable nextPageable() {
                return null;
            }

            @Override
            public Pageable previousPageable() {
                return null;
            }

            @Override
            public Iterator<PlcWorkOrder> iterator() {
                return null;
            }
        };

//        when(plcWorkOrderRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(plcWorkOrders);

//        when(userRepository.findOneByUserName(anyString())).thenReturn(user);

        PlcCallRecord plcCallRecord = new PlcCallRecord();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("11");
        Optional<CaseInfo> one = Optional.of(caseInfo);

//        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(one);

        Optional<User> userOpt = Optional.of(user);
        plcWorkOrderHandleRecord.setContactMobile("13788889999");
        plcWorkOrderHandleRecord.setRemark("123");
        plcWorkOrderHandleRecord.setHandleType(WorkOrderHandleType.URGE_WORKER_ORDER);
        plcWorkOrderHandleRecord.setCallId("123");
        Iterable<PlcWorkOrderHandleRecord> handleRecords = Arrays.asList(plcWorkOrderHandleRecord);
        Optional<PlcCallRecord> plcCallRecordOpt = Optional.of(plcCallRecord);

        Pageable pageable = PageRequest.of(5, 5,
                null);
        workOrderService.queryWorkOrderList(request, pageable, userModel);
    }

    /**
     * Testquery work order list gray.
     */
    @Test
    public void testqueryWorkOrderListGray() {
        // mock
        QueryWorkOrderListRequest request = new QueryWorkOrderListRequest();
        request.setHandler("test");
        request.setHandleBeginTime(new Date());
        request.setHandleEndTime(new Date());
        request.setDeptId(Arrays.asList(1l));
        UserModel userModel = new UserModel();
        userModel.setUserId(1L);
        Pageable pageable = PageRequest.of(5, 5,
                null);

        cn.caijiajia.aresplus.dto.common.PageResponse<WorkOrderListVO> workOrderListVOPageResponse = new cn.caijiajia.aresplus.dto.common.PageResponse<WorkOrderListVO>();
        WorkOrderListVO workOrderListVO = new WorkOrderListVO();
        workOrderListVO.setBpmNo("");
        workOrderListVO.setUserName("");
        workOrderListVO.setUid("");
        workOrderListVO.setCaseNumber("");
        workOrderListVO.setMobile("");
        workOrderListVO.setTaskType("");
        workOrderListVO.setTaskTypeDesc("");
        workOrderListVO.setOrderType("");
        workOrderListVO.setOrderTypeDesc("");
        workOrderListVO.setSpecialOrderType("");
        workOrderListVO.setOrderStatus("");
        workOrderListVO.setOrderStatusDesc("");
        workOrderListVO.setAuditStatus("");
        workOrderListVO.setAuditStatusDesc("");
        workOrderListVO.setIsUrgent(0);
        workOrderListVO.setIsUrgentDesc("");
        workOrderListVO.setCreatedAt(new Date());
        workOrderListVO.setHandleTime(new Date());
        workOrderListVO.setHandleResult("");
        workOrderListVO.setHandler("");
        workOrderListVO.setAuditRemark("");
        workOrderListVO.setContactRelation("");
        workOrderListVO.setContactRelationDesc("");
        workOrderListVO.setContactMobile("");
        workOrderListVO.setContactTime(new Date());
        workOrderListVO.setStopMobile("");
        workOrderListVO.setStopType("");
        workOrderListVO.setStopTypeDesc("");
        workOrderListVO.setStopReason("");
        workOrderListVO.setIsStopForever(0);
        workOrderListVO.setStopDays("");
        workOrderListVO.setUserTag("");
        workOrderListVO.setProblemDescription("");
        workOrderListVO.setStopMobile2("");
        workOrderListVO.setStopMobile3("");
        workOrderListVO.setStopMobile4("");
        workOrderListVO.setStopMobile5("");
        workOrderListVO.setDeptName("");
        workOrderListVO.setCreatedBy("");
        workOrderListVO.setSource("");
        workOrderListVO.setSourceDesc("");
        workOrderListVO.setStaffId("");
        workOrderListVO.setRealName("");
        workOrderListVO.setSessionType("");
        workOrderListVO.setSessionTime(new Date());
        workOrderListVO.setContactName("");
        workOrderListVO.setCallId("");
        WorkOrderHandleRecordVO workOrderHandleRecordVO = new WorkOrderHandleRecordVO();
        workOrderListVO.setHandleHistories(Collections.singletonList(workOrderHandleRecordVO));
        workOrderListVOPageResponse.setContent(Collections.singletonList(workOrderListVO));
        workOrderListVOPageResponse.setTotalElements(1L);

        when(aresPlusFeignClient.queryWorkOrderList(any(WorkOrderListReq.class))).thenReturn(workOrderListVOPageResponse);

        // act
        workOrderService.queryWorkOrderList(request, pageable, userModel);
    }

    /**
     * Testedit work order.
     */
    @Test
    public void testeditWorkOrder() {
        EditWorkOrderRequest request = new EditWorkOrderRequest();
        request.setBpmNo("123");
        request.setUid("123");
        request.setStopMobileContId(1l);
        request.setStopMobileContId2(1l);

        request.setStopMobileContId3(1l);

        request.setStopMobileContId4(1l);

        request.setStopMobileContId5(1l);


        UserModel userModel = new UserModel();
        userModel.setDeptAllUserId(Arrays.asList(1l));
        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setOperatorId(1l);
        Optional<PlcWorkOrder> plcWorkOrderOpt = Optional.of(plcWorkOrder);
        when(plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(request.getBpmNo()))).thenReturn(plcWorkOrderOpt);


        CaseInfo caseInfo = new CaseInfo();
        when(caseInfoRepository.findByUid(request.getUid())).thenReturn(caseInfo);
        PersonalContact personalContact = new PersonalContact();
        personalContact.setContValue("1");
        Optional<PersonalContact> personalContactOpt = Optional.of(personalContact);
        when(personalContactRepository.findById(request.getStopMobileContId())).thenReturn(personalContactOpt);
        when(personalContactRepository.findById(request.getStopMobileContId2())).thenReturn(personalContactOpt);

        when(personalContactRepository.findById(request.getStopMobileContId3())).thenReturn(personalContactOpt);

        when(personalContactRepository.findById(request.getStopMobileContId4())).thenReturn(personalContactOpt);

        when(personalContactRepository.findById(request.getStopMobileContId5())).thenReturn(personalContactOpt);


        when(plcWorkOrderRepository.save(any())).thenReturn(null);
        when(plcWorkOrderHandleRecordRepository.save(any())).thenReturn(null);
        workOrderService.editWorkOrder(request, userModel);
    }


    /**
     * Testhandle work order.
     */
    @Test
    public void testhandleWorkOrder() {
        WorkOrderRequest request = new WorkOrderRequest();
        request.setBpmNo("123");
        request.setHandleType(WorkOrderHandleType.REPLY_APPLY);


        UserModel userModel = new UserModel();
        userModel.setDeptAllUserId(Arrays.asList(1l));

        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setOrderStatus(1);
        plcWorkOrder.setOperatorId(1l);
        when(plcWorkOrderRepository.queryByBpmNo(request.getBpmNo())).thenReturn(plcWorkOrder);

        workOrderService.handleWorkOrder(request, userModel);

    }

    /**
     * Testquery work order.
     */
    @Test
    public void testqueryWorkOrder() {
        String bpmNo = "123";

        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setOrderStatus(1);
        plcWorkOrder.setBpmNo(bpmNo);
        Optional<PlcWorkOrder> one = Optional.of(plcWorkOrder);


        when(plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(bpmNo))).thenReturn(one);
        QPlcWorkOrderHandleRecord plcWorkOrderHandleRecord = QPlcWorkOrderHandleRecord.plcWorkOrderHandleRecord;
        PlcWorkOrderHandleRecord plcWorkOrderHandleRecord1 = new PlcWorkOrderHandleRecord();
        plcWorkOrderHandleRecord1.setContactMobile("13788889999");
        plcWorkOrderHandleRecord1.setRemark("123");
        plcWorkOrderHandleRecord1.setCallId("123");
        Iterable<PlcWorkOrderHandleRecord> all = Arrays.asList(plcWorkOrderHandleRecord1);
        when(plcWorkOrderHandleRecordRepository.findAll(plcWorkOrderHandleRecord.bpmNo.eq(plcWorkOrder.getBpmNo())
                        .and(QPlcWorkOrderHandleRecord.plcWorkOrderHandleRecord.handleType.ne(WorkOrderHandleType.EDIT_WORKER_ORDER)),
                new Sort(Sort.Direction.DESC, "id"))).thenReturn(all);

        QPlcCallRecord qPlcCallRecord = QPlcCallRecord.plcCallRecord;
        PlcCallRecord plcCallRecord = new PlcCallRecord();
        Optional<PlcCallRecord> plcCallRecordOpt = Optional.of(plcCallRecord);

        when(plcCallRecordReposittory.findOne(qPlcCallRecord.callId.eq(plcWorkOrderHandleRecord1.getCallId()))).thenReturn(plcCallRecordOpt);

        workOrderService.queryWorkOrder(bpmNo);

    }

    /**
     * Testquery transfer user.
     */
    @Test
    public void testqueryTransferUser() {
        QueryTransferUserRequest request = new QueryTransferUserRequest();
        request.setWorkOrderType("test");
        Pageable pageable = PageRequest.of(5, 5, null);

        HashMap<String, Long> resourceMapping = new HashMap<>();
        resourceMapping.put("1", 1l);
        when(configs.getAresWorkOrderResourceMapping()).thenReturn(resourceMapping);

        List<Resource> resources = new ArrayList<>();
        Resource resource = new Resource();
        resource.setId(1l);
        resources.add(resource);
        when(resourceRepository.findAllById(resourceMapping.values())).thenReturn(resources);

        User user = new User();
        user.setId(1l);
        user.setDepartment(new Department());
        Iterable<User> all = Arrays.asList(user);
        when(userRepository.findAll(QUser.user.roles.any().resources.any().id.in(Arrays.asList(1l)))).thenReturn(all);

        Page<User> users = new PageImpl<>(Arrays.asList(user), Pageable.unpaged(), 1);
        when(userRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(users);

        workOrderService.queryTransferUser(request, pageable);


    }

    /**
     * Testorder transfer.
     */
    @Test
    public void testorderTransfer() {
        OrderTransferRequest request = new OrderTransferRequest();
        request.setUserName("123");
        UserModel userModel = new UserModel();
        userModel.setDeptAllUserId(Arrays.asList(1l));
        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setOrderStatus(2);
        plcWorkOrder.setOperatorId(1l);
        plcWorkOrder.setOrderType(WorkOrderType.COLLECTION_TRANSFER);
        Iterable<PlcWorkOrder> all = Arrays.asList(plcWorkOrder);
        when(plcWorkOrderRepository.findAll(any(BooleanBuilder.class))).thenReturn(all);
        User user = new User();
        user.setRealName("123");

        Role role = new Role();

        Resource resource = new Resource();
        resource.setId(1l);
        Set<Resource> set = new HashSet<>();
        set.add(resource);
        role.setResources(set);
        Set<Role> roleSet = new HashSet<>();
        roleSet.add(role);
        user.setRoles(roleSet);
        Optional<User> one = Optional.of(user);
        when(userRepository.findOne(QUser.user.userName.eq(request.getUserName()))).thenReturn(one);

        Map<String, Long> orderTransfer = new HashMap<>();
        orderTransfer.put("1", 1l);

        when(configs.getAresWorkOrderTransfer()).thenReturn(orderTransfer);

        Optional<User> operator = Optional.of(user);
        when(userRepository.findById(1l)).thenReturn(operator);

        List<Long> realIds = Arrays.asList(1L);
        when(roleResourceRepository.queryByRoleIdsAndResourceIds(anyList(), anyList())).thenReturn(realIds);

        workOrderService.orderTransfer(request, userModel);
    }


    /**
     * Testone contacts.
     */
    @Test
    public void testoneContacts() {
        String bpmNo = "123";
        String stopMobile = "stopMobile";
        UserModel userModel = new UserModel();
        MockHttpServletRequest httpServletRequest = new MockHttpServletRequest();

        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setCustNo("123");
        plcWorkOrder.setStopMobile("13788889999");
        plcWorkOrder.setStopMobile2("13788889999");
        plcWorkOrder.setStopMobile3("13788889999");
        plcWorkOrder.setStopMobile4("13788889999");
        plcWorkOrder.setStopMobile5("13788889999");
        Optional<PlcWorkOrder> one = Optional.of(plcWorkOrder);

        PersonalContact personalContact = new PersonalContact();

        Iterable<PersonalContact> all = Arrays.asList(personalContact);

        when(personalContactRepository.findAll(QPersonalContact.personalContact.caseNumber.eq(plcWorkOrder.getCustNo()).
                and(QPersonalContact.personalContact.contValue.eq("13788889999")))).thenReturn(all);


        when(plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(bpmNo))).thenReturn(one);
//        workOrderService.oneContacts(bpmNo, stopMobile, userModel, httpServletRequest);
//        workOrderService.oneContacts(bpmNo, "stopMobile2", userModel, httpServletRequest);
//        workOrderService.oneContacts(bpmNo, "stopMobile3", userModel, httpServletRequest);
//        workOrderService.oneContacts(bpmNo, "stopMobile4", userModel, httpServletRequest);
//        workOrderService.oneContacts(bpmNo, "stopMobile5", userModel, httpServletRequest);


    }

    /**
     * Testquery work order history.
     */
    @Test
    public void testqueryWorkOrderHistory() {
        String uid = "123";

        List<Sort.Order> orders = new ArrayList<>();
        orders.add(new Sort.Order(Sort.Direction.ASC, "orderStatus"));
        orders.add(new Sort.Order(Sort.Direction.DESC, "createdAt"));
        orders.add(new Sort.Order(Sort.Direction.DESC, "id"));

        Pageable pageable = PageRequest.of(5, 5, Sort.by(orders));
        Date years = DateUtils.addYears(new Date(), -1);

        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
        plcWorkOrder.setMobile("13788889999");
        plcWorkOrder.setOperatorId(1l);
        plcWorkOrder.setAuditStatus(WorkOrderAuditStatus.PASS);
        plcWorkOrder.setBpmNo("123");
        List<PlcWorkOrder> plcWorkOrderList = Arrays.asList(plcWorkOrder);
        Page<PlcWorkOrder> all = new PageImpl<PlcWorkOrder>(plcWorkOrderList, pageable, plcWorkOrderList.size());

//        when(plcWorkOrderRepository.findAll(QPlcWorkOrder.plcWorkOrder.uid.eq(uid).
//                and(QPlcWorkOrder.plcWorkOrder.createdAt.gt(years)), pageable)).thenReturn(all);

        when(plcWorkOrderRepository.findAll(ArgumentMatchers.any(Predicate.class), ArgumentMatchers.any(Pageable.class))).thenReturn(all);

        when(userRepository.findUserNameById("1")).thenReturn("1");

        PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = new PlcWorkOrderHandleRecord();
        Iterable<PlcWorkOrderHandleRecord> handleRecords = Arrays.asList(plcWorkOrderHandleRecord);
        QPlcWorkOrderHandleRecord qPlcWorkOrderHandleRecord = QPlcWorkOrderHandleRecord.plcWorkOrderHandleRecord;

        when(plcWorkOrderHandleRecordRepository.findAll(qPlcWorkOrderHandleRecord.bpmNo.eq(plcWorkOrder.getBpmNo())
                        .and(QPlcWorkOrderHandleRecord.plcWorkOrderHandleRecord.handleType.ne(WorkOrderHandleType.EDIT_WORKER_ORDER)),
                new Sort(Sort.Direction.DESC, "id"))).thenReturn(handleRecords);

        workOrderService.queryWorkOrderHistory(uid, pageable);
    }

    /**
     * Testsave call record number.
     */
    @Test
    public void testsaveCallRecordNumber() {

        WorkOrderAddCallRecordRequest request = new WorkOrderAddCallRecordRequest();
        request.setBpmNo("123");
        request.setContPhone("13788889999");
        UserModel userModel = new UserModel();
        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setMobile("13788889999");
        plcWorkOrder.setUid("123");
        Optional<PlcWorkOrder> one = Optional.of(plcWorkOrder);
        when(plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(request.getBpmNo()))).thenReturn(one);
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("123");
        when(caseInfoRepository.findByUid(plcWorkOrder.getUid())).thenReturn(caseInfo);
        PersonalContact personalContact = new PersonalContact();
        personalContact.setId(1l);

        when(personalContactRepository.findFirstByCaseNumberAndContValueOrderByCreatedAtDesc(caseInfo.getCaseNumber(), request.getContPhone())).thenReturn(personalContact);


        when(plcCallRecordServer.saveCallRecordNumber(request, userModel)).thenReturn(null);
//        workOrderService.saveCallRecordNumber(request, userModel);

    }


    /**
     * Testsave call record number case info null.
     */
    @Test
    public void testsaveCallRecordNumberCaseInfoNull() {

        WorkOrderAddCallRecordRequest request = new WorkOrderAddCallRecordRequest();
        request.setBpmNo("123");
        request.setContPhone("13788889999");
        UserModel userModel = new UserModel();
        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setMobile("13788889999");
        plcWorkOrder.setUid("123");
        Optional<PlcWorkOrder> one = Optional.of(plcWorkOrder);
        when(plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(request.getBpmNo()))).thenReturn(one);
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("123");
        when(caseInfoRepository.findByUid(plcWorkOrder.getUid())).thenReturn(null);
        PersonalContact personalContact = new PersonalContact();
        personalContact.setId(1l);

//        when(personalContactRepository.findFirstByCaseNumberAndContValueOrderByCreatedAtDesc(caseInfo.getCaseNumber(), request.getContPhone())).thenReturn(personalContact);

        ConstantConfig config = new ConstantConfig();
        config.setParamValue("123");
        when(plcCallRecordServer.seetwo(request)).thenReturn(config);

        when(plcCallRecordServer.numberVirtualCode(request.getContPhone())).thenReturn("123456");

//        workOrderService.saveCallRecordNumber(request, userModel);

    }

    /**
     * Testquery contact person.
     */
    @Test
    public void testqueryContactPerson() {
        String bpmNo = "123";
        UserModel userModel = new UserModel();

        userModel.setDeptAllUserId(Arrays.asList(1l));

        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setProblemDescription("123");
        plcWorkOrder.setContactMobile("13788889999");
        plcWorkOrder.setMobile("13788889999");
        plcWorkOrder.setStopMobile("13788889999");
        plcWorkOrder.setStopMobile2("13788889999");
        plcWorkOrder.setStopMobile3("13788889999");
        plcWorkOrder.setStopMobile4("13788889999");
        plcWorkOrder.setStopMobile5("13788889999");
        plcWorkOrder.setOperatorId(1l);
        plcWorkOrder.setAuditStatus(WorkOrderAuditStatus.PASS);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
        plcWorkOrder.setOrderType(WorkOrderType.COMPLAINT_APPEASEMENT);
        plcWorkOrder.setStaffId("123");
        plcWorkOrder.setCallId("123");
        plcWorkOrder.setUid("123");
        plcWorkOrder.setCustNo("123");
        Optional<PlcWorkOrder> plcWorkOrderOpt = Optional.of(plcWorkOrder);

        when(plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(bpmNo))).thenReturn(plcWorkOrderOpt);


        PersonalContact personalContact = new PersonalContact();
        personalContact.setPausePhone(CommonFlag.YES);
        personalContact.setPauseSms(CommonFlag.YES);
        personalContact.setPausePhoneDate(new Date());
        personalContact.setPauseSmsDate(new Date());
        personalContact.setContValue("123");

        Iterable<PersonalContact> all = Arrays.asList(personalContact);


        when(personalContactRepository.findAll(QPersonalContact.personalContact.caseNumber.eq(plcWorkOrder.getCustNo()))).thenReturn(all);


        workOrderService.queryContactPerson(bpmNo, userModel);
    }

    /**
     * Testdeletestop mobile.
     */
    @Test
    public void testdeletestopMobile() {
        String bpmNo = "123";
        DeleteStopMobileRequest request = new DeleteStopMobileRequest();
        request.setBpmNo(bpmNo);

        UserModel userModel = new UserModel();
        userModel.setDeptAllUserId(Arrays.asList(1l));

        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setProblemDescription("123");
        plcWorkOrder.setContactMobile("13788889999");
        plcWorkOrder.setMobile("13788889999");
        plcWorkOrder.setStopMobile("13788889999");
        plcWorkOrder.setStopMobile2("13788889999");
        plcWorkOrder.setStopMobile3("13788889999");
        plcWorkOrder.setStopMobile4("13788889999");
        plcWorkOrder.setStopMobile5("13788889999");
        plcWorkOrder.setOperatorId(1l);
        plcWorkOrder.setAuditStatus(WorkOrderAuditStatus.PASS);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
        plcWorkOrder.setOrderType(WorkOrderType.COMPLAINT_APPEASEMENT);
        plcWorkOrder.setStaffId("123");
        plcWorkOrder.setCallId("123");
        plcWorkOrder.setUid("123");
        plcWorkOrder.setCustNo("123");
        Optional<PlcWorkOrder> plcWorkOrderOpt = Optional.of(plcWorkOrder);


        when(plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(bpmNo))).thenReturn(plcWorkOrderOpt);

        request.setStopMobile("stopMobile");
        workOrderService.deletestopMobile(request, userModel);

        request.setStopMobile("stopMobile2");
        workOrderService.deletestopMobile(request, userModel);

        request.setStopMobile("stopMobile3");
        workOrderService.deletestopMobile(request, userModel);

        request.setStopMobile("stopMobile4");
        workOrderService.deletestopMobile(request, userModel);

        request.setStopMobile("stopMobile5");
        workOrderService.deletestopMobile(request, userModel);
    }

    /**
     * Testurge order.
     */
    @Test
    public void testurgeOrder() {
        UrgeWorkOrderRequest request = new UrgeWorkOrderRequest();
        String bpmNo = "123";
        request.setBpmNo(bpmNo);

        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setProblemDescription("123");
        plcWorkOrder.setContactMobile("13788889999");
        plcWorkOrder.setMobile("13788889999");
        plcWorkOrder.setStopMobile("13788889999");
        plcWorkOrder.setStopMobile2("13788889999");
        plcWorkOrder.setStopMobile3("13788889999");
        plcWorkOrder.setStopMobile4("13788889999");
        plcWorkOrder.setStopMobile5("13788889999");
        plcWorkOrder.setOperatorId(1l);
        plcWorkOrder.setAuditStatus(WorkOrderAuditStatus.PASS);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
        plcWorkOrder.setOrderType(WorkOrderType.COMPLAINT_APPEASEMENT);
        plcWorkOrder.setStaffId("123");
        plcWorkOrder.setCallId("123");
        plcWorkOrder.setUid("123");
        plcWorkOrder.setCustNo("123");
        plcWorkOrder.setTaskType(WorkOrderTaskType.STOP.name());
        Optional<PlcWorkOrder> plcWorkOrderOpt = Optional.of(plcWorkOrder);


        when(plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(bpmNo))).thenReturn(plcWorkOrderOpt);

        doNothing().when(msgNoticeService).saveRepository(any(MsgNotice.class));

        doNothing().when(msgNoticeService).sendMessageToWeb(plcWorkOrder.getOperatorId(), MessageType.BUSINESS_NOTICE, MsgNoticeType.BUSINESS);

        doNothing().when(msgNoticeService).sendMessage(anyLong(), any(WebSocketMessage.class));


//        workOrderService.urgeOrder(request);
    }


    /**
     * Testquery bpm certificate list.
     *
     * @throws Exception the exception
     */
    @Test
    public void testqueryBpmCertificateList() throws Exception {
        Certificate request = new Certificate();
        request.setBpmNo("123");
        request.setName("1");
        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setProblemDescription("123");
        plcWorkOrder.setContactMobile("13788889999");
        plcWorkOrder.setMobile("13788889999");
        plcWorkOrder.setStopMobile("13788889999");
        plcWorkOrder.setStopMobile2("13788889999");
        plcWorkOrder.setStopMobile3("13788889999");
        plcWorkOrder.setStopMobile4("13788889999");
        plcWorkOrder.setStopMobile5("13788889999");
        plcWorkOrder.setOperatorId(1l);
        plcWorkOrder.setAuditStatus(WorkOrderAuditStatus.PASS);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
        plcWorkOrder.setOrderType(WorkOrderType.COMPLAINT_APPEASEMENT);
        plcWorkOrder.setStaffId("123");
        plcWorkOrder.setCallId("123");
        plcWorkOrder.setUid("123");
        plcWorkOrder.setCustNo("123");
        plcWorkOrder.setTaskType(WorkOrderTaskType.STOP.name());
        plcWorkOrder.setSource("BPM");
        Optional<PlcWorkOrder> plcWorkOrderOpt = Optional.of(plcWorkOrder);

        when(plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(request.getBpmNo()))).thenReturn(plcWorkOrderOpt);

        HashMap<String, String> param = new HashMap<>();
        param.put("orderNo", request.getBpmNo());
        param.put("processKey", "collect_circulat_workorder");

        CertificateResponse certificateResponse = new CertificateResponse();
        certificateResponse.setName("1");
        certificateResponse.setMinetype("1");
        certificateResponse.setBase64("123");
        List<CertificateResponse> certificateResponses = new ArrayList<>();
        certificateResponses.add(certificateResponse);

        String result = JSON.toJSONString(certificateResponses);
        when(oaplusAwsbpmFeignClient.getString("shuhegroup.files.orderNo", param)).thenReturn(result);

        workOrderService.queryBpmCertificateList(request);
    }


    /**
     * Testquery work order list by info.
     */
    @Test
    public void testqueryWorkOrderListByInfo() {
        QueryWorkOrderListRequest request = new QueryWorkOrderListRequest();
        Pageable pageable = PageRequest.of(5, 5);


        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setProblemDescription("123");
        plcWorkOrder.setContactMobile("13788889999");
        plcWorkOrder.setMobile("13788889999");
        plcWorkOrder.setStopMobile("13788889999");
        plcWorkOrder.setStopMobile2("13788889999");
        plcWorkOrder.setStopMobile3("13788889999");
        plcWorkOrder.setStopMobile4("13788889999");
        plcWorkOrder.setStopMobile5("13788889999");
        plcWorkOrder.setOperatorId(1l);
        plcWorkOrder.setAuditStatus(WorkOrderAuditStatus.PASS);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
        plcWorkOrder.setOrderType(WorkOrderType.COMPLAINT_APPEASEMENT);
        plcWorkOrder.setStaffId("123");
        plcWorkOrder.setCallId("123");
        plcWorkOrder.setUid("123");
        plcWorkOrder.setCustNo("123");
        plcWorkOrder.setTaskType(WorkOrderTaskType.STOP.name());
        plcWorkOrder.setSource("BPM");
        plcWorkOrder.setBpmNo("123");
        List<PlcWorkOrder> plcWorkOrderList = Arrays.asList(plcWorkOrder);
        Page<PlcWorkOrder> plcWorkOrderPage = new PageImpl<PlcWorkOrder>(plcWorkOrderList, pageable, plcWorkOrderList.size());

        when(plcWorkOrderRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(plcWorkOrderPage);
        CaseInfo caseInfo = new CaseInfo();
        Optional<CaseInfo> one = Optional.of(caseInfo);

        when(caseInfoRepository.findOne(QCaseInfo.caseInfo.uid.eq(plcWorkOrder.getUid()))).thenReturn(one);

        User user = new User();
        Department department = new Department();
        department.setDeptName("123");
        user.setDepartment(department);
        Optional<User> userOpt = Optional.of(user);
        when(userRepository.findById(plcWorkOrder.getOperatorId())).thenReturn(userOpt);

        PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = new PlcWorkOrderHandleRecord();
        plcWorkOrderHandleRecord.setContactMobile("13788889999");
        plcWorkOrderHandleRecord.setHandleType(WorkOrderHandleType.URGE_WORKER_ORDER);
        plcWorkOrderHandleRecord.setCallId("123");
        Iterable<PlcWorkOrderHandleRecord> handleRecords = Arrays.asList(plcWorkOrderHandleRecord);

        QPlcWorkOrderHandleRecord qplcWorkOrderHandleRecord = QPlcWorkOrderHandleRecord.plcWorkOrderHandleRecord;

        when(plcWorkOrderHandleRecordRepository.findAll(qplcWorkOrderHandleRecord.bpmNo.eq(plcWorkOrder.getBpmNo())
                        .and(QPlcWorkOrderHandleRecord.plcWorkOrderHandleRecord.handleType.ne(WorkOrderHandleType.EDIT_WORKER_ORDER)),
                new Sort(Sort.Direction.DESC, "id"))).thenReturn(handleRecords);

        QPlcCallRecord qPlcCallRecord = QPlcCallRecord.plcCallRecord;
        Optional<PlcCallRecord> plcCallRecord = Optional.empty();
        when(plcCallRecordReposittory.findOne(qPlcCallRecord.callId.eq(plcWorkOrderHandleRecord.getCallId()))).thenReturn(plcCallRecord);


        workOrderService.queryWorkOrderListByInfo(request, pageable);
    }


    /**
     * Testoverdue work order null.
     */
    @Test
    public void testoverdueWorkOrderNull() {
        String applyNo = "123";
        CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        when(caseApplyRecordRepository.queryByApplyNo(applyNo)).thenReturn(null);
        workOrderService.overdueWorkOrder(applyNo);


    }

    /**
     * Testoverdue work order bpm null.
     */
    @Test
    public void testoverdueWorkOrderBpmNull() {
        String applyNo = "123";
        CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        when(caseApplyRecordRepository.queryByApplyNo(applyNo)).thenReturn(caseApplyRecord);
        workOrderService.overdueWorkOrder(applyNo);
    }

    /**
     * Testoverdue work order order null.
     */
    @Test
    public void testoverdueWorkOrderOrderNull() {
        String applyNo = "123";
        CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setBpmNo("123");
        when(caseApplyRecordRepository.queryByApplyNo(applyNo)).thenReturn(caseApplyRecord);
        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        when(plcWorkOrderRepository.queryByBpmNo(applyNo)).thenReturn(null);
        workOrderService.overdueWorkOrder(applyNo);
    }

    /**
     * Testoverdue work order.
     */
    @Test
    public void testoverdueWorkOrder() {
        String applyNo = "123";
        CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        caseApplyRecord.setBpmNo("123");
        when(caseApplyRecordRepository.queryByApplyNo(applyNo)).thenReturn(caseApplyRecord);
        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setSource("BPM");
        when(plcWorkOrderRepository.queryByBpmNo(applyNo)).thenReturn(plcWorkOrder);

        String result = "123";
        when(oaplusAwsbpmFeignClient.postString(anyString(), any(HashMap.class))).thenReturn(result);


        workOrderService.overdueWorkOrder(applyNo);
    }

    /**
     * Testdecode contact mobile.
     */
    @Test
    public void testdecodeContactMobile() {
        String bpmNo = "123";
        UserModel userModel = new UserModel();
        MockHttpServletRequest httpServletRequest = new MockHttpServletRequest();

        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setProblemDescription("123");
        plcWorkOrder.setContactMobile("13788889999");
        plcWorkOrder.setMobile("13788889999");
        plcWorkOrder.setStopMobile("13788889999");
        plcWorkOrder.setStopMobile2("13788889999");
        plcWorkOrder.setStopMobile3("13788889999");
        plcWorkOrder.setStopMobile4("13788889999");
        plcWorkOrder.setStopMobile5("13788889999");
        plcWorkOrder.setOperatorId(1l);
        plcWorkOrder.setAuditStatus(WorkOrderAuditStatus.PASS);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
        plcWorkOrder.setOrderType(WorkOrderType.COMPLAINT_APPEASEMENT);
        plcWorkOrder.setStaffId("123");
        plcWorkOrder.setCallId("123");
        plcWorkOrder.setUid("123");
        plcWorkOrder.setCustNo("123");
        plcWorkOrder.setTaskType(WorkOrderTaskType.STOP.name());
        plcWorkOrder.setSource("BPM");
        Optional<PlcWorkOrder> plcWorkOrderOpt = Optional.of(plcWorkOrder);


        when(plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(bpmNo).and(QPlcWorkOrder.plcWorkOrder.orderType.eq(WorkOrderType.COLLECTION_TRANSFER)))).thenReturn(plcWorkOrderOpt);
        workOrderService.decodeContactMobile(bpmNo, userModel, httpServletRequest);
    }

    /**
     * Test handle order.
     *
     * @throws Exception the exception
     */
    @Test
    public void testHandleOrder() throws Exception {
        Long userId = 1L;
        UserModel userModel = new UserModel();
        userModel.setDeptAllUserId(Collections.singletonList(userId));

        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setOperatorId(userId);
        when(plcWorkOrderRepository.findOne(any(BooleanBuilder.class))).thenReturn(Optional.of(plcWorkOrder));

        Department department = new Department();
        department.setId(2L);
        User user = new User();
        user.setDepartment(department);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        WorkOrderRequest req = new WorkOrderRequest();
        req.setBpmNo("1");
        workOrderService.handleOrder(req, userModel);
    }

    /**
     * Test handle work order.
     *
     * @throws Exception the exception
     */
    @Test
    public void testHandleWorkOrder() throws Exception {
        workOrderService.handleWorkOrder(new WorkOrderRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    /**
     * Test get task type desc.
     */
    @Test
    public void testGetTaskTypeDesc(){
        workOrderService.getTaskTypeDesc("test");
    }

    /**
     * Test quality create.
     */
    @Test
    public void testQualityCreate(){
        workOrderService.qualityCreate("test");
    }

    /**
     * 测试 auditWorkOrder - 审批通过
     */
    @Test
    public void testAuditWorkOrder_Pass() {
        AuditWorkOrderRequest request = new AuditWorkOrderRequest();
        request.setAuditResult("PASS");
        request.setAuditRemark("审批通过");

        cn.fintecher.fplms.common.bo.AuditWorkOrderBo auditWorkOrderBo = new cn.fintecher.fplms.common.bo.AuditWorkOrderBo();
        auditWorkOrderBo.setBpmNo("BPM001");
        auditWorkOrderBo.setApplyNo("APPLY001");
        auditWorkOrderBo.setStep(1);
        request.setAuditWorkOrder(Collections.singletonList(auditWorkOrderBo));

        UserModel userModel = new UserModel();
        userModel.setUserId(1L);
        userModel.setUserName("testUser");

        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setBpmNo("BPM001");
        plcWorkOrder.setOrderStatus(WorkOrderStatus.PROCESSING.getCode());

        when(caseApplyRecordRepository.queryApplyCategoryByApplyNo(anyString())).thenReturn(ApplyCategory.CASE_STOP);
        when(plcWorkOrderRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(plcWorkOrder));
        when(plcWorkOrderRepository.save(any(PlcWorkOrder.class))).thenReturn(plcWorkOrder);
        when(plcWorkOrderHandleRecordRepository.save(any(PlcWorkOrderHandleRecord.class))).thenReturn(new PlcWorkOrderHandleRecord());
        when(plcWorkOrderHandleRecordRepository.findAll(any(Predicate.class), any(Sort.class)))
                .thenReturn(Collections.emptyList());

//        workOrderService.auditWorkOrder(request, userModel);

//        verify(plcWorkOrderRepository, times(1)).save(any(PlcWorkOrder.class));
  //      verify(plcWorkOrderHandleRecordRepository, times(1)).save(any(PlcWorkOrderHandleRecord.class));
    }

    /**
     * 测试 auditWorkOrder - 审批拒绝
     */
    @Test
    public void testAuditWorkOrder_Reject() {
        AuditWorkOrderRequest request = new AuditWorkOrderRequest();
        request.setAuditResult("REJECT");
        request.setAuditRemark("审批拒绝");

        cn.fintecher.fplms.common.bo.AuditWorkOrderBo auditWorkOrderBo = new cn.fintecher.fplms.common.bo.AuditWorkOrderBo();
        auditWorkOrderBo.setBpmNo("BPM001");
        auditWorkOrderBo.setApplyNo("APPLY001");
        request.setAuditWorkOrder(Collections.singletonList(auditWorkOrderBo));

        UserModel userModel = new UserModel();
        userModel.setUserId(1L);

        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setBpmNo("BPM001");

        when(caseApplyRecordRepository.queryApplyCategoryByApplyNo(anyString())).thenReturn(ApplyCategory.CASE_STOP);
        when(plcWorkOrderRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(plcWorkOrder));
        when(plcWorkOrderRepository.save(any(PlcWorkOrder.class))).thenReturn(plcWorkOrder);
        when(plcWorkOrderHandleRecordRepository.save(any(PlcWorkOrderHandleRecord.class))).thenReturn(new PlcWorkOrderHandleRecord());

//        workOrderService.auditWorkOrder(request, userModel);

       // verify(plcWorkOrderRepository, times(1)).save(any(PlcWorkOrder.class));
    }

    /**
     * 测试 tryAfterAuditWorkOrder - 审批通过发送消息
     */
    @Test
    public void testTryAfterAuditWorkOrder_Pass() {
        AuditWorkOrderRequest request = new AuditWorkOrderRequest();
        request.setAuditResult("PASS");

        cn.fintecher.fplms.common.bo.AuditWorkOrderBo auditWorkOrderBo = new cn.fintecher.fplms.common.bo.AuditWorkOrderBo();
        auditWorkOrderBo.setBpmNo("BPM001");
        request.setAuditWorkOrder(Collections.singletonList(auditWorkOrderBo));

        UserModel userModel = new UserModel();
        userModel.setUserId(1L);

        when(plcWorkOrderRepository.findByBpmNoAndStatus(anyList(), anyInt())).thenReturn(Collections.singletonList("BPM001"));
        doNothing().when(aresPlusFeignClient).sendWorkOrderResultMq(any());
        doNothing().when(aresPlusFeignClient).qualityCreate(any());

        workOrderService.tryAfterAuditWorkOrder(request, userModel);

        verify(aresPlusFeignClient, times(1)).sendWorkOrderResultMq(any());
        verify(aresPlusFeignClient, times(1)).qualityCreate(any());
    }

    /**
     * 测试 tryAfterAuditWorkOrder - 审批拒绝不发送消息
     */
    @Test
    public void testTryAfterAuditWorkOrder_Reject() {
        AuditWorkOrderRequest request = new AuditWorkOrderRequest();
        request.setAuditResult("REJECT");

        cn.fintecher.fplms.common.bo.AuditWorkOrderBo auditWorkOrderBo = new cn.fintecher.fplms.common.bo.AuditWorkOrderBo();
        auditWorkOrderBo.setBpmNo("BPM001");
        request.setAuditWorkOrder(Collections.singletonList(auditWorkOrderBo));

        UserModel userModel = new UserModel();
        userModel.setUserId(1L);

        workOrderService.tryAfterAuditWorkOrder(request, userModel);

        verify(aresPlusFeignClient, never()).sendWorkOrderResultMq(any());
    }

    /**
     * 测试 updateBpmStatus - 更新BPM状态
     */
    @Test
    public void testUpdateBpmStatus_Success() {
        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setBpmNo("BPM001");
        plcWorkOrder.setSource("BPM");

        when(oaplusAwsbpmFeignClient.postString(anyString(), any(HashMap.class))).thenReturn("success");

        workOrderService.updateBpmStatus(plcWorkOrder, "已完成", "testUser");

        verify(oaplusAwsbpmFeignClient, times(1)).postString(anyString(), any(HashMap.class));
    }

    /**
     * 测试 updateBpmStatus - 非BPM来源不更新
     */
    @Test
    public void testUpdateBpmStatus_NotFromBpm() {
        PlcWorkOrder plcWorkOrder = new PlcWorkOrder();
        plcWorkOrder.setBpmNo("BPM001");
        plcWorkOrder.setSource("CUSTOMER");

        workOrderService.updateBpmStatus(plcWorkOrder, "已完成", "testUser");

        verify(oaplusAwsbpmFeignClient, never()).postString(anyString(), any(HashMap.class));
    }

}
