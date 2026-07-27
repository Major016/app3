package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import cn.caijiajia.aresplus.dto.req.workOrder.*;
import cn.caijiajia.aresplus.dto.resp.workOrder.TransferUserQueryResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderCreateResp;
import cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderHandleRecordVO;
import cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderListVO;
import cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderSensitiveDetailVO;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.oaplus.feignclient.OaplusAwsbpmFeignClient;
import cn.fintecher.fplms.common.bo.AuditWorkOrderBo;
import cn.fintecher.fplms.common.bo.QueryWorkOrderHistoryBo;
import cn.fintecher.fplms.common.bo.WorkOrderHandleRecordBo;
import cn.fintecher.fplms.common.bo.WorkOrderQueryWorkOrderBo;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.WebSocketMessage;
import cn.fintecher.fplms.common.model.response.CustomerAttachmentResp;
import cn.fintecher.fplms.common.utils.BasicsUtil;
import cn.fintecher.fplms.common.utils.EnumUtil;
import cn.fintecher.fplms.common.utils.ShortUUID;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.SystemLoginLog;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.dto.DictDTO;
import cn.fintecher.fplms.service.dto.approval.ApprovalDTO;
import cn.fintecher.fplms.service.feign.CustomerSystemFeignClient;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.approval.Approval;
import cn.fintecher.fplms.service.service.enums.RemarkTypeEnum;
import cn.fintecher.fplms.service.utils.AddressUtils;
import cn.fintecher.fplms.service.utils.INameConvertEnumUtils;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author:peishouwen
 * @Desc:
 * @Date:Create in 13:16 2018/7/28
 */
@Service("workOrderService")
@Slf4j
public class WorkOrderService {

    @Autowired
    CaseInfoRepository caseInfoRepository;

    @Autowired
    private PlcWorkOrderRepository plcWorkOrderRepository;

    @Autowired
    private PlcWorkOrderHandleRecordRepository plcWorkOrderHandleRecordRepository;

    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Autowired
    private Configs configs;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OaplusAwsbpmFeignClient oaplusAwsbpmFeignClient;

    @Autowired
    private CaseApplyRecordRepository caseApplyRecordRepository;

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private PlcCallRecordServer plcCallRecordServer;

    @Autowired
    private SystemLoginLogRepository systemLoginLogRepository;

    @Autowired
    private MsgNoticeService msgNoticeService;

    @Autowired
    private CustomerSystemFeignClient customerSystemFeignClient;

    @Autowired
    private OssService ossService;
    @javax.annotation.Resource
    private UserRoleDataAuthService userRoleDataAuthService;

    @javax.annotation.Resource
    private AresPlusFeignClient aresPlusFeignClient;

    /**
     * 创建工单
     *
     * @param request req
     * @return CommonResult
     * @throws Exception e
     */
    public CommonResult launchOrder(WorkOrderRequest request) throws Exception {
        // 构建Req
        WorkOrderCreateReq req = new WorkOrderCreateReq();
        BeanUtils.copyProperties(request, req);
        if (request.getHandleType() != null) {
            req.setHandleType(request.getHandleType().name());
        }
        // 案件号
        req.setCaseNumber(request.getCustNo());
        // 调用接口
        cn.caijiajia.aresplus.dto.resp.CommonResult<WorkOrderCreateResp> createRespCommonResult =
                aresPlusFeignClient.createWorkOrder(req);
        return new CommonResult(createRespCommonResult.isSuccess(), createRespCommonResult.getCode(), createRespCommonResult.getMsg());
    }

    /**
     * 构建currentUserReq
     *
     * @param userModel userModel
     * @return CurrentUserReq
     */
    private CurrentUserReq buildCurrentUserReq(UserModel userModel) {
        CurrentUserReq currentUserReq = new CurrentUserReq();
        currentUserReq.setUserId(userModel.getUserId());
        currentUserReq.setUserName(userModel.getUserName());
        currentUserReq.setDeptAllUserId(userRoleDataAuthService.getUserIdByDataAuth(userModel));
        currentUserReq.setDataAuth(userModel.getDataAuth());
        return currentUserReq;
    }

    /**
     * 构建currentUserReq-工单处理
     *
     * @param userModel userModel
     * @return CurrentUserReq
     */
    private CurrentUserReq buildWorkHandleCurrentUserReq(UserModel userModel) {
        CurrentUserReq currentUserReq = new CurrentUserReq();
        currentUserReq.setUserId(userModel.getUserId());
        currentUserReq.setUserName(userModel.getUserName());
        return currentUserReq;
    }

    /**
     * 获取工单列表
     *
     * @param request   request
     * @param pageable  pageable
     * @param userModel userModel
     * @return Page<WorkOrderQueryWorkOrderBo>
     */
    public Page<WorkOrderQueryWorkOrderBo> queryWorkOrderList(QueryWorkOrderListRequest request, Pageable pageable, UserModel userModel) {
        // 最大查询条数限制
        int pageSize = pageable.getPageSize();
        if (pageSize > 200) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.PAGE_SIZE_LIMIT);
        }
        // req
        WorkOrderListReq req = new WorkOrderListReq();
        BeanUtils.copyProperties(request, req);
        // 审批状态
        if (request.getAuditResult() != null) {
            req.setAuditStatus(request.getAuditResult().name());
        }
        if (request.getOrderType() != null) {
            req.setOrderType(request.getOrderType().name());
        }
        req.setCaseNumber(request.getCustNo());
        // 构建当前用户
        CurrentUserReq currentUserReq = this.buildCurrentUserReq(userModel);
        req.setCurrentUserReq(currentUserReq);
        req.setIsNeedDetail(Boolean.TRUE);
        req.setPage(pageable.getPageNumber() + 1);
        req.setSize(pageable.getPageSize());
        // 调用接口
        cn.caijiajia.aresplus.dto.common.PageResponse<WorkOrderListVO> workOrderListVOPageResponse = aresPlusFeignClient.queryWorkOrderList(req);
        if (workOrderListVOPageResponse == null) {
            return Page.empty();
        }
        List<WorkOrderListVO> workOrderListVOList = workOrderListVOPageResponse.getContent();
        if (CollectionUtils.isEmpty(workOrderListVOList)) {
            return Page.empty();
        }
        List<WorkOrderQueryWorkOrderBo> workOrderQueryWorkOrderBoList = workOrderListVOList.stream()
                .map(workOrderListVO -> {
                    WorkOrderQueryWorkOrderBo workOrderQueryWorkOrderBo = new WorkOrderQueryWorkOrderBo();
                    BeanUtils.copyProperties(workOrderListVO, workOrderQueryWorkOrderBo);
                    // 换名字段
                    workOrderQueryWorkOrderBo.setAuditResult(workOrderListVO.getAuditStatusDesc());
                    // 审批状态
                    WorkOrderAuditStatus workOrderAuditStatus = INameConvertEnumUtils.convertToEnum(WorkOrderAuditStatus.class, workOrderListVO.getAuditStatus());
                    workOrderQueryWorkOrderBo.setAuditStatus(workOrderAuditStatus);
                    // 案件号
                    workOrderQueryWorkOrderBo.setCustNo(workOrderListVO.getCaseNumber());
                    workOrderQueryWorkOrderBo.setOrderStatus(workOrderListVO.getOrderStatusDesc());
                    // 工单类型
                    WorkOrderType workOrderType = INameConvertEnumUtils.convertToEnum(WorkOrderType.class, workOrderListVO.getOrderType());
                    workOrderQueryWorkOrderBo.setOrderType(workOrderType);
                    // 停催类型
                    WorkOrderStopType workOrderStopType = INameConvertEnumUtils.convertToEnum(WorkOrderStopType.class, workOrderListVO.getStopType());
                    workOrderQueryWorkOrderBo.setStopType(workOrderStopType);
                    //判断是否有工单处理权限
                    workOrderQueryWorkOrderBo.setHandleOrder(workOrderListVO.isHandleOrder());
                    // 处理记录
                    List<WorkOrderHandleRecordVO> handleHistories = workOrderListVO.getHandleHistories();
                    if (CollectionUtils.isEmpty(handleHistories)) {
                        return workOrderQueryWorkOrderBo;
                    }
                    List<WorkOrderHandleRecordBo> workOrderHandleRecordBoList = handleHistories.stream()
                            .map(workOrderHandleRecordVO -> {
                                WorkOrderHandleRecordBo workOrderHandleRecordBo = new WorkOrderHandleRecordBo();
                                BeanUtils.copyProperties(workOrderHandleRecordVO, workOrderHandleRecordBo);
                                // 任务类型
                                WorkOrderHandleType workOrderHandleType = INameConvertEnumUtils.convertToEnum(WorkOrderHandleType.class, workOrderHandleRecordVO.getHandleType());
                                workOrderHandleRecordBo.setHandleType(workOrderHandleType);
                                return workOrderHandleRecordBo;
                            })
                            .collect(Collectors.toList());
                    workOrderQueryWorkOrderBo.setHandleHistory(workOrderHandleRecordBoList);
                    return workOrderQueryWorkOrderBo;
                })
                .collect(Collectors.toList());
        return new PageImpl<>(workOrderQueryWorkOrderBoList, PageRequest.of(pageable.getPageNumber(), req.getSize()), workOrderListVOPageResponse.getTotalElements());
    }

    private String getStopMobile(String caseNumber, String stopMobile, boolean isPrivacy) {
        StringBuilder stringBuilder = new StringBuilder();
        if (isPrivacy) {
            stringBuilder.append(PrivacyUtil.encryptMobile(stopMobile));
        } else {
            stringBuilder.append(stopMobile);
        }
        if (StringUtils.isNotEmpty(caseNumber) && StringUtils.isNotEmpty(stopMobile)) {
            Iterable<PersonalContact> all = personalContactRepository.findAll(QPersonalContact.personalContact.caseNumber.eq(caseNumber).
                    and(QPersonalContact.personalContact.contValue.eq(stopMobile)));
            List<PersonalContact> personalContacts = IterableUtils.toList(all);
            if (!CollectionUtils.isEmpty(personalContacts)) {
                stringBuilder.append("(");
                for (int i = 0; i < personalContacts.size(); i++) {
                    stringBuilder.append(personalContacts.get(i).getContactRelation());
                    if (i < personalContacts.size() - 1) {
                        stringBuilder.append(",");
                    }
                }
                stringBuilder.append(")");
            }
        }
        return stringBuilder.toString();
    }

    /**
     * 工单处理
     *
     * @param request req
     * @param userModel userModel
     * @return CommonResult<?>
     */
    public cn.caijiajia.aresplus.dto.resp.CommonResult<?> handleOrder(WorkOrderRequest request, UserModel userModel) {
        WorkOrderHandleReq req = new WorkOrderHandleReq();
        req.setBpmNo(request.getBpmNo());
        WorkOrderHandleType handleType = request.getHandleType();
        if (handleType != null) {
            req.setHandleType(handleType.getCode());
        }
        req.setHandleResult(request.getHandleResult());
        req.setContactPhone(request.getContactPhone());
        req.setCallId(request.getCallId());
        req.setFileIdEn(request.getFileIdEn());
        req.setDarkIndustryMark(request.getDarkIndustryMark());
        req.setDealType(request.getDealType());
        req.setClosureType(request.getClosureType());
        req.setLiableStaffId(request.getLiableStaffId());
        req.setComplaintAttributionDate(request.getComplaintAttributionDate());
        req.setCollectionStage(request.getCollectionStage());
        req.setDeptName(request.getDeptName());
        req.setInvolvesDocument9(request.getInvolvesDocument9());
        // 构建当前用户
        CurrentUserReq currentUserReq = this.buildWorkHandleCurrentUserReq(userModel);
        req.setCurrentUserReq(currentUserReq);
        return aresPlusFeignClient.handleOrder(req);
    }

    private boolean checkAuth(PlcWorkOrder workOrder, UserModel userModel) {
        if (userModel.getDeptAllUserId().contains(workOrder.getOperatorId())) {
            return true;
        }
        return false;
    }

    /**
     * 投诉安抚处理
     *
     * @param request   req
     * @param userModel userModel
     * @return cn.caijiajia.aresplus.dto.resp.CommonResult<?>
     */
    public cn.caijiajia.aresplus.dto.resp.CommonResult<?> handleWorkOrder(WorkOrderRequest request, UserModel userModel) {
        WorkOrderHandleReq req = new WorkOrderHandleReq();
        req.setBpmNo(request.getBpmNo());
        WorkOrderHandleType handleType = request.getHandleType();
        if (handleType != null) {
            req.setHandleType(handleType.getCode());
        }
        req.setHandleResult(request.getHandleResult());
        req.setCallId(request.getCallId());
        req.setTaskType(request.getTaskType());
        req.setSessionType(request.getSessionType());
        req.setInvolvesDocument9(request.getInvolvesDocument9());
        // 构建当前用户
        CurrentUserReq currentUserReq = this.buildWorkHandleCurrentUserReq(userModel);
        req.setCurrentUserReq(currentUserReq);
        return aresPlusFeignClient.handleOrder(req);
    }

    public QueryWorkOrderResponse queryWorkOrder(String bpmNo) {
        QueryWorkOrderResponse queryWorkOrderResponse = QueryWorkOrderResponse.builder().build();
        Optional<PlcWorkOrder> one = plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(bpmNo));
        ArrayList<WorkOrderHandleRecordBo> recordBos = new ArrayList<>();
        if (one.isPresent()) {
            PlcWorkOrder plcWorkOrder = one.get();
            QPlcWorkOrderHandleRecord plcWorkOrderHandleRecord = QPlcWorkOrderHandleRecord.plcWorkOrderHandleRecord;
            Iterable<PlcWorkOrderHandleRecord> all = plcWorkOrderHandleRecordRepository.findAll(plcWorkOrderHandleRecord.bpmNo.eq(plcWorkOrder.getBpmNo())
                            .and(QPlcWorkOrderHandleRecord.plcWorkOrderHandleRecord.handleType.ne(WorkOrderHandleType.EDIT_WORKER_ORDER)),
                    new Sort(Sort.Direction.DESC, "id"));
            List<PlcWorkOrderHandleRecord> plcWorkOrderHandleRecords = IterableUtils.toList(all);
            plcWorkOrderHandleRecords.forEach(handle -> {
                WorkOrderHandleRecordBo orderHandleRecordBo = new WorkOrderHandleRecordBo();
                BeanUtils.copyProperties(handle, orderHandleRecordBo);
                orderHandleRecordBo.setContactMobile(PrivacyUtil.encryptMobile(handle.getContactMobile()));
                orderHandleRecordBo.setRemark(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(orderHandleRecordBo.getRemark()));
                orderHandleRecordBo.setHandleTime(handle.getCreatedAt());
                if (StringUtils.isNotEmpty(handle.getCallId())) {
                    QPlcCallRecord qPlcCallRecord = QPlcCallRecord.plcCallRecord;
                    Optional<PlcCallRecord> plcCallRecord = plcCallRecordReposittory.findOne(qPlcCallRecord.callId.eq(handle.getCallId()));
                    PlcCallRecord record = plcCallRecord.isPresent() ? plcCallRecord.get() : new PlcCallRecord();
                    orderHandleRecordBo.setIsPlay(StringUtils.isEmpty(record.getRecordFileUrl()) ? false : true);
                    orderHandleRecordBo.setCallRecordId(record.getId());
                } else {
                    orderHandleRecordBo.setIsPlay(false);
                }
                recordBos.add(orderHandleRecordBo);
            });
        }
        queryWorkOrderResponse.setData(recordBos);
        return queryWorkOrderResponse;
    }

    public Page<QueryTransferUserResponse> queryTransferUser(QueryTransferUserRequest request, Pageable pageable) {
        TransferUserQueryReq req = new TransferUserQueryReq();
        req.setUserName(request.getUserName());
        req.setName(request.getName());
        req.setRoleName(request.getRoleName());
        req.setEmployeeNumber(request.getEmployeeNumber());
        req.setDeptId(request.getDeptId());
        req.setRoleId(request.getRoleId());
        req.setUserType(request.getUserType());
        req.setWorkOrderType(request.getWorkOrderType());
        req.setSize(pageable.getPageSize());
        req.setPage(pageable.getPageNumber() + 1);
        cn.caijiajia.aresplus.dto.common.PageResponse<TransferUserQueryResp> response = aresPlusFeignClient.workOrderTransferUserList(req);
        if(Objects.isNull(response)){
            return Page.empty();
        }
        List<TransferUserQueryResp> content = response.getContent();
        if(CollectionUtils.isEmpty(content)){
            return Page.empty();
        }
        List<QueryTransferUserResponse> responseList = content.stream().map(v -> {
            SwitchState switchState = (SwitchState)EnumUtil.getEnumByKey("SwitchState", v.getCaseSwitch());
            ProfessionalStatus professionalStatus = (ProfessionalStatus)EnumUtil.getEnumByKey("ProfessionalStatus", v.getUserStatus());
            QueryTransferUserResponse resp = QueryTransferUserResponse.builder()
                    .caseSwitch(switchState)
                    .deptName(v.getDeptName())
                    .employeeNumber(v.getEmployeeNumber())
                    .proportion(v.getProportion())
                    .realName(v.getRealName())
                    .roleName(v.getRoleName())
                    .userName(v.getUserName())
                    .userStatus(professionalStatus)
                    .userType(v.getUserType())
                    .build();
            return resp;
        }).collect(Collectors.toList());
        return new PageImpl<>(responseList, PageRequest.of(pageable.getPageNumber(), req.getSize()), response.getTotalElements());
//        //新增逻辑，工单类型必须存在
//        String workOrderType = request.getWorkOrderType();
//        if(StringUtils.isEmpty(workOrderType)){
//            throw new CjjClientException(ErrorResponseConstant.WORKER_ORDER_TYPE_IS_NULL_CODE, ErrorResponseConstant.WORKER_ORDER_TYPE_IS_NULL_MSG);
//        }
//
//        BooleanBuilder booleanBuilder = request.generateQueryBuilder();
//        HashMap<String, Long> resourceMapping = configs.getAresWorkOrderResourceMapping();
//        //新逻辑，只能查询跟工单类型相关的资源
//        Long id = resourceMapping.get(workOrderType);
//
//        List<Resource> resources = resourceRepository.findAllById(Collections.singletonList(id));
//        List<Long> ids = resources.stream().map(v -> v.getId()).collect(Collectors.toList());
//        Iterable<User> all = userRepository.findAll(QUser.user.roles.any().resources.any().id.in(ids));
//        List<User> userList = IterableUtils.toList(all);
//        List<Long> collect = userList.stream().map(v -> v.getId()).collect(Collectors.toList());
//        booleanBuilder.and(QUser.user.id.in(collect));
//        Page<User> users = userRepository.findAll(booleanBuilder, pageable);
//        List<User> content = users.getContent();
//        List<QueryTransferUserResponse> transferUsers = new ArrayList<>();
//        content.forEach(user -> {
//            QueryTransferUserResponse queryTransferUserResponse = new QueryTransferUserResponse();
//            BeanUtils.copyProperties(user, queryTransferUserResponse);
//            queryTransferUserResponse.setDeptName(user.getDepartment().getDeptName());
//            if (Objects.nonNull(user.getRoles())) {
//                List<String> roles = user.getRoles().stream().map(Role::getRoleName).collect(Collectors.toList());
//                String roleName = Joiner.on(",").join(roles);
//                queryTransferUserResponse.setRoleName(roleName);
//            }
//            transferUsers.add(queryTransferUserResponse);
//        });
//        Page<QueryTransferUserResponse> transferUserPage = new PageImpl<>(transferUsers, users.getPageable(), users.getTotalElements());
//        return transferUserPage;
    }

    /**
     * 工单转交
     * @param request request
     * @param userModel userModel
     */
    public void orderTransfer(OrderTransferRequest request, UserModel userModel) {
        WorkOrderTransferReq req = new WorkOrderTransferReq();
        req.setRemark(request.getRemark());
        req.setBpmNos(request.getBpmNos());
        req.setUserName(request.getUserName());
        req.setTransferToComplaint(request.getTransferByOrderType());
        BaseUserModel baseUserModel = new BaseUserModel();
        baseUserModel.setUserId(userModel.getUserId());
        req.setBaseUserModel(baseUserModel);
        aresPlusFeignClient.workOrderTransfer(req);

//        BooleanBuilder booleanBuilder = request.generateQueryBuilder();
//        Iterable<PlcWorkOrder> all = plcWorkOrderRepository.findAll(booleanBuilder);
//        List<PlcWorkOrder> plcWorkOrders = IterableUtils.toList(all);
//        if(!checkAuth(plcWorkOrders, userModel)){
//            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您暂无权限处理！");
//        }
//        List<PlcWorkOrder> collect = plcWorkOrders.stream().filter(v -> {
//            //已完成”，“已踢退”和“已过期”状态不可进行转派/批量转派操作
//            if (StringUtils.equalsAny(v.getOrderStatus().toString(), "4", "5", "3")) {
//                return true;
//            } else {
//                return false;
//            }
//        }).collect(Collectors.toList());
//        if (!CollectionUtils.isEmpty(collect)) {
//            throw new CjjClientException(ErrorConstants.WORKER_ORDER_TRANSFER_ERROR_CODE, ErrorConstants.WORKER_ORDER_TRANSFER_ERROR_MSG);
//        }
//        Optional<User> one = userRepository.findOne(QUser.user.userName.eq(request.getUserName()));
//        if (one.isPresent()) {
//            //判断被转派的人员是否有对应工单类型的权限
//            Set<String> set = plcWorkOrders.stream().map(PlcWorkOrder::getOrderType).map(WorkOrderType::getCode).collect(Collectors.toSet());
//            HashMap<String, Long> aresWorkOrderResourceMapping = configs.getAresWorkOrderResourceMapping();
//            List<Long> resIds = new ArrayList<>();
//            set.forEach(workOrderType -> {
//                resIds.add(aresWorkOrderResourceMapping.get(workOrderType));
//            });
//            if(CollectionUtils.isEmpty(resIds)){
//                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您暂无权限处理！");
//            }
//            User user = one.get();
//            List<Long> rolesId = user.getRoles().stream().map(Role::getId).collect(Collectors.toList());
//            List<Long> realIds = roleResourceRepository.queryByRoleIdsAndResourceIds(resIds, rolesId);
//            if(CollectionUtils.isEmpty(realIds) || resIds.size() != realIds.size()){
//                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您暂无权限处理！");
//            }
//
//            Map<String, Long> orderTransfer = configs.getAresWorkOrderTransfer();
//            String groupType = getGroupType(orderTransfer, user);
//            Date now = new Date();
//            ArrayList<PlcWorkOrderHandleRecord> workOrderHandleRecords = new ArrayList<>();
//            plcWorkOrders.forEach(v -> {
//                Optional<User> operator = userRepository.findById(Objects.nonNull(v.getOperatorId()) ? v.getOperatorId() : -1l);
//                String operatorName = operator.isPresent() ? operator.get().getRealName() : "";
//                PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = PlcWorkOrderHandleRecord.builder()
//                        .bpmNo(v.getBpmNo())
//                        .applyNo(null)
//                        .operatorId(userModel.getUserId())
//                        .createdBy(userModel.getUserId())
//                        .updatedBy(userModel.getUserId())
//                        .handleType(WorkOrderHandleType.TURN_TO_SEND)
//                        .handleResult("")
//                        .contactResult("转派")
//                        .contactMobile("")
//                        .remark("转派前处理人：" + operatorName + ", 转派后处理人：" + user.getRealName() + "，转派原因：" + request.getRemark())
//                        .createdAt(now)
//                        .updatedAt(now)
//                        .build();
//                workOrderHandleRecords.add(plcWorkOrderHandleRecord);
//                v.setOperatorId(user.getId());
//                v.setGroupType(groupType);
//                v.setOrderStatus(v.getOrderStatus() == 0 ? 1 : v.getOrderStatus());
//            });
//            plcWorkOrderRepository.saveAll(plcWorkOrders);
//            plcWorkOrderHandleRecordRepository.saveAll(workOrderHandleRecords);
//        } else {
//            throw new CjjClientException(422, "未查询到该用户");
//        }
    }

    //更新bpm状态
    public void updateBpmStatus(PlcWorkOrder plcWorkOrder,String status,String operator){
        if(StringUtils.equalsIgnoreCase(plcWorkOrder.getSource(),"BPM")){
            HashMap<String,String> param = new HashMap<>();
            param.put("orderId",plcWorkOrder.getBpmNo() );
            param.put("updateTime",String.valueOf(System.currentTimeMillis()));
            param.put("orderStatus", status);
            param.put("operator", operator);
            param.put("result","同意" );
            log.info("param:{}", param);
            String result = oaplusAwsbpmFeignClient.postString("bo.update.extend", param);
            log.info("result:{}", result);
        }
    }

    public Page<QueryWorkOrderHistoryBo> queryWorkOrderHistory(String uid, Pageable pageable) {
        List<QueryWorkOrderHistoryBo> workOrderHistoryBos = new ArrayList<>();
        Date years = DateUtils.addYears(new Date(), -1);
        List<Sort.Order> orders = new ArrayList<>();
        orders.add(new Sort.Order(Sort.Direction.ASC, "orderStatus"));
        orders.add(new Sort.Order(Sort.Direction.DESC, "createdAt"));
        orders.add(new Sort.Order(Sort.Direction.DESC, "id"));
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(orders));
        Page<PlcWorkOrder> all = plcWorkOrderRepository.findAll(QPlcWorkOrder.plcWorkOrder.uid.eq(uid).
                and(QPlcWorkOrder.plcWorkOrder.createdAt.gt(years)), pageable);
        List<PlcWorkOrder> plcWorkOrders = all.getContent();
        plcWorkOrders.forEach(v -> {
            QueryWorkOrderHistoryBo workOrderHistoryBo = QueryWorkOrderHistoryBo.builder().build();
            BeanUtils.copyProperties(v, workOrderHistoryBo);
            workOrderHistoryBo.setOrderStatus(WorkOrderStatus.fingValue(v.getOrderStatus()));
            workOrderHistoryBo.setMobile(PrivacyUtil.encryptMobile(v.getMobile()));
            workOrderHistoryBo.setHandler(userRepository.findUserNameById(String.valueOf(v.getOperatorId())));
            workOrderHistoryBo.setAuditResult(v.getAuditStatus().getValue());
            // 1年内的数据
            QPlcWorkOrderHandleRecord qPlcWorkOrderHandleRecord = QPlcWorkOrderHandleRecord.plcWorkOrderHandleRecord;
            Iterable<PlcWorkOrderHandleRecord> handleRecords = plcWorkOrderHandleRecordRepository.findAll(qPlcWorkOrderHandleRecord.bpmNo.eq(v.getBpmNo())
                    .and(QPlcWorkOrderHandleRecord.plcWorkOrderHandleRecord.handleType.ne(WorkOrderHandleType.EDIT_WORKER_ORDER)),
                    new Sort(Sort.Direction.DESC, "id"));
            List<PlcWorkOrderHandleRecord> workOrderHands = IterableUtils.toList(handleRecords);
            if(!CollectionUtils.isEmpty(workOrderHands)){
                PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = workOrderHands.get(0);
                workOrderHistoryBo.setHandleTime(plcWorkOrderHandleRecord.getCreatedAt());
                workOrderHistoryBo.setHandleResult(plcWorkOrderHandleRecord.getContactResult());
            }
            workOrderHistoryBos.add(workOrderHistoryBo);
        });
        return new PageImpl<>(workOrderHistoryBos, all.getPageable(), all.getTotalElements());
    }

    /**
     * 审批工单
     *
     * @param request   req
     * @param userModel userModel
     */
    @Transactional(rollbackFor = Exception.class)
    public void auditWorkOrder(AuditWorkOrderRequest request, UserModel userModel) {
        List<AuditWorkOrderBo> auditWorkOrders = request.getAuditWorkOrder();
        auditWorkOrders.forEach(auditWorkOrderBo -> {
            // 查询审批信息
            String applyNo = auditWorkOrderBo.getApplyNo();
            ApplyCategory applyCategory = caseApplyRecordRepository.queryApplyCategoryByApplyNo(applyNo);
            if (applyCategory == null) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未找到该申请");
            }
            // 是否是工单作废审批
            boolean isCancelWorkOrder = ApplyCategory.WORK_ORDER_CANCEL.equals(applyCategory);
            // 查询工单
            Optional<PlcWorkOrder> one = plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(auditWorkOrderBo.getBpmNo()));
            PlcWorkOrder plcWorkOrder = one.orElseThrow(() -> new CjjClientException(422, "未查询到工单信息"));
            Date now = new Date();
            plcWorkOrder.setUpdatedBy(userModel.getUserId());
            plcWorkOrder.setUpdatedAt(now);
            if(StringUtils.equals(request.getAuditResult(), WorkOrderAuditStatus.PASS.name())){
                plcWorkOrder.setAuditStatus(WorkOrderAuditStatus.PASS);
                plcWorkOrder.setOrderStatus(isCancelWorkOrder ? WorkOrderStatus.CANCEL.getCode() : WorkOrderStatus.DONE.getCode());
                //查询工单的处理最新处理历史，判断工单的处理操作
                QPlcWorkOrderHandleRecord qPlcWorkOrderHandleRecord = QPlcWorkOrderHandleRecord.plcWorkOrderHandleRecord;
                Iterable<PlcWorkOrderHandleRecord> handleRecords = plcWorkOrderHandleRecordRepository.findAll(qPlcWorkOrderHandleRecord.bpmNo.eq(plcWorkOrder.getBpmNo())
                        .and(QPlcWorkOrderHandleRecord.plcWorkOrderHandleRecord.handleType.ne(WorkOrderHandleType.EDIT_WORKER_ORDER)),
                        new Sort(Sort.Direction.DESC, "id"));
                List<PlcWorkOrderHandleRecord> plcWorkOrderHandleRecords = IterableUtils.toList(handleRecords);
                if(!CollectionUtils.isEmpty(plcWorkOrderHandleRecords) && plcWorkOrderHandleRecords.get(0).getHandleType().name().equals("REJECT_APPLY")){
                    plcWorkOrder.setOrderStatus(WorkOrderStatus.WITHDRAW.getCode());
                }
            }else {
                //审批拒绝，审批状态为拒绝，工单状态为处理中，不更新bpm
                plcWorkOrder.setAuditStatus(WorkOrderAuditStatus.REJECT);
                plcWorkOrder.setOrderStatus(WorkOrderStatus.PROCESSING.getCode());
            }
            plcWorkOrderRepository.save(plcWorkOrder);
            PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = PlcWorkOrderHandleRecord.builder()
                    .bpmNo(auditWorkOrderBo.getBpmNo())
                    .applyNo(applyNo)
                    .operatorId(userModel.getUserId())
                    .createdBy(userModel.getUserId())
                    .updatedBy(userModel.getUserId())
                    .handleType(WorkOrderHandleType.APPROVAL_ORDER)
                    .handleResult(request.getAuditRemark())
                    .contactResult(StringUtils.equals(request.getAuditResult(), WorkOrderAuditStatus.PASS.name()) ? "审批通过" : "审批拒绝")
                    .contactMobile("")
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
            plcWorkOrderHandleRecordRepository.save(plcWorkOrderHandleRecord);
            Approval approval = Approval.ApplyCategory2Strategy.get(applyCategory);
            if (approval == null) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未配置审批流，无法提交申请，请联系管理员");
            }
            ApprovalDTO approvalDTO = ApprovalDTO.builder()
                    .applyNo(applyNo)
                    .step(auditWorkOrderBo.getStep())
                    .applyStatus(ApplyStatus.findType(request.getAuditResult()))
                    .approvalOpinion(request.getAuditRemark())
                    .build();
            approval.approve(approvalDTO, userModel);
        });
    }

    public String oneContacts(String bpmNo, String stopMobile, UserModel userModel, HttpServletRequest httpServletRequest) {
        String phoneNum = "";
        String caseNumber=null;
        Optional<PlcWorkOrder> one = plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(bpmNo));
        if(one.isPresent()){
            PlcWorkOrder workOrder = one.get();
            // 鉴权
            boolean isCanHandle = this.canHandle(workOrder.getOperatorId(), userModel);
            if (!isCanHandle) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有权限操作该客户！");
            }
            if(StringUtils.isNotBlank(workOrder.getCustNo())){
                caseNumber=workOrder.getCustNo();
            }
            switch (stopMobile) {
                case "stopMobile":
                    phoneNum = getStopMobile(workOrder.getCustNo() ,workOrder.getStopMobile(), false);
                    break;
                case "stopMobile2":
                    phoneNum = getStopMobile(workOrder.getCustNo() ,workOrder.getStopMobile2(), false);
                    break;
                case "stopMobile3":
                    phoneNum = getStopMobile(workOrder.getCustNo() ,workOrder.getStopMobile3(), false);
                    break;
                case "stopMobile4":
                    phoneNum = getStopMobile(workOrder.getCustNo() ,workOrder.getStopMobile4(), false);
                    break;
                case "stopMobile5":
                    phoneNum = getStopMobile(workOrder.getCustNo() ,workOrder.getStopMobile5(), false);
                    break;
                default:
                    break;
            }
        }
        String filureReason="客服工单处理,工单号"+bpmNo;
        saveSystemLoginLog(bpmNo,userModel,httpServletRequest,caseNumber,RemarkTypeEnum.PHONE_DECODE.getDesc(),filureReason);
        return phoneNum;
    }

    void saveSystemLoginLog(String bpmNo,UserModel userModel, HttpServletRequest httpServletRequest,String caseNumber,String Type,String filureReason) {
        SystemLoginLog systemLogs = new SystemLoginLog();
        systemLogs.setOperator(userModel.getUserName());
        systemLogs.setOperateTime(new Date());
        systemLogs.setCaseNumber(caseNumber);
        systemLogs.setRemark(Type);
        systemLogs.setClientIp(AddressUtils.getIpAddr(httpServletRequest));
        systemLogs.setFailureReason(filureReason);
        systemLogs.setLoginStatus("0");
        systemLogs.setCreatedAt(new Date());
        systemLogs.setUpdatedAt(new Date());
        systemLoginLogRepository.save(systemLogs);
    }

    /**
     * 获取callId
     *
     * @param request   req
     * @param userModel userModel
     * @return CallRecordResponse
     */
    public CallRecordResponse saveCallRecordNumber(WorkOrderAddCallRecordRequest request, UserModel userModel) {
        if (StringUtils.isBlank(request.getTelService())) {
            request.setTelService(CallServiceType.GENESYS.getCode());
        }
        // 查询
        Optional<PlcWorkOrder> plcWorkOrderOptional = plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(request.getBpmNo()));
        if (!plcWorkOrderOptional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未查询到工单信息");
        }
        PlcWorkOrder plcWorkOrder = plcWorkOrderOptional.get();
        // 默认
        request.setContId(0);
        // 拨打注册号码
        String workOrderCall = request.getWorkOrderCall();
        if (WorkOrderCall.MOBILE.getCode().equals(workOrderCall)) {
            request.setContPhone(plcWorkOrder.getMobile());
            request.setContactRelation("本人");
        } else {
            // 拨打可联号码
            request.setContPhone(plcWorkOrder.getContactMobile());
            request.setContactRelation(plcWorkOrder.getContactRelation());
        }
        // 检查拨打号码
        String contPhone = request.getContPhone();
        if (StringUtils.isBlank(contPhone)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "无号码可拨打，请检查后重试！");
        }
        // 查询案件
        CaseInfo caseInfo = caseInfoRepository.findByUid(plcWorkOrder.getUid());
        if (Objects.nonNull(caseInfo)) {
            // 根据号码查询联系人
            PersonalContact personalContact = personalContactRepository.findFirstByCaseNumberAndContValueOrderByCreatedAtDesc(caseInfo.getCaseNumber(), request.getContPhone());
            if (Objects.nonNull(personalContact)) {
                request.setContId(personalContact.getId());
            }
            request.setBizScenes(BizScenesEnum.GONGDAN.name());
            return plcCallRecordServer.saveCallRecordNumber(request, userModel);
        }
        // 无案件情况
        CallRecordResponse recordResponse = new CallRecordResponse();
        recordResponse.setCallId(ShortUUID.generateCallId());
        ConstantConfig config = plcCallRecordServer.seetwo(request);
        if (CallServiceType.DUYAN.getCode().equals(request.getTelService())) {
            //虚拟码
            recordResponse.setVirtualCode(plcCallRecordServer.numberVirtualCode(request.getContPhone()));
        } else {
            //虚拟码
            recordResponse.setVirtualCode(config.getParamValue() + "-" + plcCallRecordServer.numberVirtualCode(request.getContPhone()));
            recordResponse.setCallingNumber(configs.getDefaultCallingNumber());
        }
        return recordResponse;
    }

    public void editWorkOrder(EditWorkOrderRequest request, UserModel userModel) {
        String bpmNo = request.getBpmNo();
        Optional<PlcWorkOrder> plcWorkOrder = plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(bpmNo));
        if (plcWorkOrder.isPresent()) {
            PlcWorkOrder workOrder = plcWorkOrder.get();
            if (!checkAuth(workOrder, userModel)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您暂无权限处理！");
            }
            Date now = new Date();
            StringBuilder stringBuilder = new StringBuilder();
            // uid
            if (StringUtils.isNotEmpty(request.getUid())) {
                CaseInfo caseInfo = caseInfoRepository.findByUid(request.getUid());
                stringBuilder.append("编辑uid-旧:").append(workOrder.getUid()).append(", 新:").append(request.getUid()).append(",");
                if (Objects.nonNull(caseInfo)) {
                    stringBuilder.append("客户姓名-旧:").append(workOrder.getName()).append(", 新:").append(caseInfo.getCustomerName()).append(",");
                    stringBuilder.append("客户号-旧:").append(workOrder.getCustNo()).append(", 新:").append(caseInfo.getCaseNumber()).append(",");
                    workOrder.setUid(caseInfo.getUid());
                    workOrder.setName(caseInfo.getCustomerName());
                    workOrder.setCustNo(caseInfo.getCaseNumber());
                    String selfMobile = personalContactRepository.selectSelfMobile(caseInfo.getCaseNumber());
                    workOrder.setMobile(StringUtils.isBlank(selfMobile) ? StringUtils.EMPTY : selfMobile);
                }else {
                    stringBuilder.append("客户姓名-旧:").append(workOrder.getName()).append(", 新:\"\"").append(",");
                    workOrder.setUid(request.getUid());
                    workOrder.setCustNo(StringUtils.EMPTY);
                    workOrder.setName(StringUtils.EMPTY);
                    workOrder.setMobile(StringUtils.EMPTY);
                }
            }
            // 停催号码
            if (Objects.nonNull(request.getStopMobileContId())) {
                stringBuilder.append("编辑停催号码-旧:").append(workOrder.getStopMobile()).append(", 新:");
                Optional<PersonalContact> personalContact = personalContactRepository.findById(request.getStopMobileContId());
                workOrder.setStopMobile(personalContact.isPresent()?personalContact.get().getContValue():"");
                stringBuilder.append(workOrder.getStopMobile()).append(",");
            }
            // 停催号码2
            if (Objects.nonNull(request.getStopMobileContId2())) {
                stringBuilder.append("编辑停催号码2-旧:").append(workOrder.getStopMobile2()).append(", 新:");
                Optional<PersonalContact> personalContact = personalContactRepository.findById(request.getStopMobileContId2());
                workOrder.setStopMobile2(personalContact.isPresent()?personalContact.get().getContValue():"");
                stringBuilder.append(workOrder.getStopMobile2()).append(",");
            }
            // 停催号码3
            if (Objects.nonNull(request.getStopMobileContId3())) {
                stringBuilder.append("编辑停催号码3-旧:").append(workOrder.getStopMobile3()).append(", 新:");
                Optional<PersonalContact> personalContact = personalContactRepository.findById(request.getStopMobileContId3());
                workOrder.setStopMobile3(personalContact.isPresent()?personalContact.get().getContValue():"");
                stringBuilder.append(workOrder.getStopMobile3()).append(",");
            }
            // 停催号码4
            if (Objects.nonNull(request.getStopMobileContId4())) {
                stringBuilder.append("编辑停催号码4-旧:").append(workOrder.getStopMobile4()).append(", 新:");
                Optional<PersonalContact> personalContact = personalContactRepository.findById(request.getStopMobileContId4());
                workOrder.setStopMobile4(personalContact.isPresent()?personalContact.get().getContValue():"");
                stringBuilder.append(workOrder.getStopMobile4()).append(",");
            }
            // 停催号码5
            if (Objects.nonNull(request.getStopMobileContId5())) {
                stringBuilder.append("编辑停催号码5-旧:").append(workOrder.getStopMobile5()).append(", 新:");
                Optional<PersonalContact> personalContact = personalContactRepository.findById(request.getStopMobileContId5());
                workOrder.setStopMobile5(personalContact.isPresent()?personalContact.get().getContValue():"");
                stringBuilder.append(workOrder.getStopMobile5()).append(",");
            }
            if (stringBuilder.length() == 0) {
                return;
            }
            stringBuilder.deleteCharAt(stringBuilder.lastIndexOf(","));
            workOrder.setUpdatedAt(now);
            workOrder.setUpdatedBy(userModel.getUserId());
            plcWorkOrderRepository.save(workOrder);
            PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = PlcWorkOrderHandleRecord.builder()
                    .bpmNo(bpmNo)
                    .operatorId(userModel.getUserId())
                    .createdBy(userModel.getUserId())
                    .updatedBy(userModel.getUserId())
                    .handleType(WorkOrderHandleType.EDIT_WORKER_ORDER)
                    .contactResult("工单编辑")
                    .remark(stringBuilder.toString())
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
            plcWorkOrderHandleRecordRepository.save(plcWorkOrderHandleRecord);
        }else {
            throw new CjjClientException(422, "未查询到该工单");
        }
    }

    public List<QueryContactPersonResponse> queryContactPerson(String bpmNo, UserModel userModel) {
        List<QueryContactPersonResponse> contactPersonResponseList = new ArrayList<>();
        Optional<PlcWorkOrder> plcWorkOrder = plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(bpmNo));
        if (plcWorkOrder.isPresent()) {
            PlcWorkOrder workOrder = plcWorkOrder.get();
            if (!checkAuth(workOrder, userModel)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您暂无权限处理！");
            }
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(workOrder.getStopMobile()).append(",");
            stringBuilder.append(workOrder.getStopMobile2()).append(",");
            stringBuilder.append(workOrder.getStopMobile3()).append(",");
            stringBuilder.append(workOrder.getStopMobile4()).append(",");
            stringBuilder.append(workOrder.getStopMobile5()).append(",");
            String stopMobile = stringBuilder.toString();
            Iterable<PersonalContact> all = personalContactRepository.findAll(QPersonalContact.personalContact.caseNumber.eq(workOrder.getCustNo()));
            List<PersonalContact> personalContacts = IterableUtils.toList(all);
            if (!CollectionUtils.isEmpty(personalContacts)) {
                for (PersonalContact personalContact : personalContacts) {
                    QueryContactPersonResponse contactPersonResponse = new QueryContactPersonResponse();
                    BeanUtils.copyProperties(personalContact, contactPersonResponse);
                    contactPersonResponse.setContValue(PrivacyUtil.encryptMobile(contactPersonResponse.getContValue()));
                    if(Objects.equals(personalContact.getPausePhone(), CommonFlag.YES) && Objects.equals(personalContact.getPauseSms(), CommonFlag.YES)){
                        contactPersonResponse.setPauseType("手机停催|短信停催");
                        contactPersonResponse.setPauseDueDate(cn.fintecher.fplms.service.utils.DateUtils.convert2Str(personalContact.getPausePhoneDate(), cn.fintecher.fplms.service.utils.DateUtils.YMDHMS2) +
                                "|" + cn.fintecher.fplms.service.utils.DateUtils.convert2Str(personalContact.getPauseSmsDate(), cn.fintecher.fplms.service.utils.DateUtils.YMDHMS2));
                    }else if(Objects.equals(personalContact.getPausePhone(), CommonFlag.YES)){
                        contactPersonResponse.setPauseType("手机停催");
                        contactPersonResponse.setPauseDueDate(cn.fintecher.fplms.service.utils.DateUtils.convert2Str(personalContact.getPausePhoneDate(), cn.fintecher.fplms.service.utils.DateUtils.YMDHMS2));
                    }else if(Objects.equals(personalContact.getPauseSms(), CommonFlag.YES)){
                        contactPersonResponse.setPauseType("短信停催");
                        contactPersonResponse.setPauseDueDate(cn.fintecher.fplms.service.utils.DateUtils.convert2Str(personalContact.getPauseSmsDate(), cn.fintecher.fplms.service.utils.DateUtils.YMDHMS2));
                    }
                    contactPersonResponse.setExist(stopMobile.contains(personalContact.getContValue()));
                    contactPersonResponseList.add(contactPersonResponse);
                }
            }
            return contactPersonResponseList;

        }else {
            throw new CjjClientException(422, "未查询到该工单");
        }
    }

    public void deletestopMobile(DeleteStopMobileRequest request, UserModel userModel) {
        String stopMobile = request.getStopMobile();
        String bpmNo = request.getBpmNo();
        Optional<PlcWorkOrder> plcWorkOrder = plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(bpmNo));
        if (plcWorkOrder.isPresent()) {
            PlcWorkOrder workOrder = plcWorkOrder.get();
            if (!checkAuth(workOrder, userModel)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您暂无权限处理！");
            }
            Date now = new Date();
            StringBuilder stringBuilder = new StringBuilder();
            switch (stopMobile) {
                case "stopMobile":
                    stringBuilder.append("删除停催联系人:").append(workOrder.getStopMobile());
                    workOrder.setStopMobile(workOrder.getStopMobile2());
                    workOrder.setStopMobile2(workOrder.getStopMobile3());
                    workOrder.setStopMobile3(workOrder.getStopMobile4());
                    workOrder.setStopMobile4(workOrder.getStopMobile5());
                    workOrder.setStopMobile5("");
                    break;
                case "stopMobile2":
                    stringBuilder.append("删除停催联系人2:").append(workOrder.getStopMobile2());
                    workOrder.setStopMobile2(workOrder.getStopMobile3());
                    workOrder.setStopMobile3(workOrder.getStopMobile4());
                    workOrder.setStopMobile4(workOrder.getStopMobile5());
                    workOrder.setStopMobile5("");
                    break;
                case "stopMobile3":
                    stringBuilder.append("删除停催联系人3:").append(workOrder.getStopMobile3());
                    workOrder.setStopMobile3(workOrder.getStopMobile4());
                    workOrder.setStopMobile4(workOrder.getStopMobile5());
                    workOrder.setStopMobile5("");
                    break;
                case "stopMobile4":
                    stringBuilder.append("删除停催联系人4:").append(workOrder.getStopMobile4());
                    workOrder.setStopMobile4(workOrder.getStopMobile5());
                    workOrder.setStopMobile5("");
                    break;
                case "stopMobile5":
                    stringBuilder.append("删除停催联系人5:").append(workOrder.getStopMobile5());
                    workOrder.setStopMobile5("");
                    break;
                default:
                    break;
            }
            plcWorkOrderRepository.save(workOrder);
            PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = PlcWorkOrderHandleRecord.builder()
                    .bpmNo(bpmNo)
                    .operatorId(userModel.getUserId())
                    .createdBy(userModel.getUserId())
                    .updatedBy(userModel.getUserId())
                    .handleType(WorkOrderHandleType.EDIT_WORKER_ORDER)
                    .contactResult("工单编辑")
                    .remark(stringBuilder.toString())
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
            plcWorkOrderHandleRecordRepository.save(plcWorkOrderHandleRecord);
        }else {
            throw new CjjClientException(422, "未查询到该工单");
        }
    }

    /**
     * 催办工单
     * @param request request
     * @return CommonResult
     */
    @Transactional(rollbackFor = Exception.class)
    public CommonResult urgeOrder(UrgeWorkOrderRequest request) {
        String bpmNo = request.getBpmNo();
        // 查询工单
        Optional<PlcWorkOrder> plcWorkOrder = plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(bpmNo));
        if (plcWorkOrder.isPresent()) {
            try {
                PlcWorkOrder workOrder = plcWorkOrder.get();
                //只支持【催收转办】及【投诉处理】类型工单的催办
                ArrayList<String> handleTypes = Lists.newArrayList(WorkOrderType.COLLECTION_TRANSFER.name(), WorkOrderType.COMPLAINT_DEAL.name());
                if(!handleTypes.contains(workOrder.getOrderType().name())){
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前工单类型为【" + workOrder.getOrderType().getValue() + "】，不可追加催办！");
                }
                //接口需校验原工单状态，当原工单状态为【待分配】、【待处理】、【处理中】可追加催办，其他状态则追加催办失败，并提示失败原因“当前工单状态为【XXX】，不可追加催办，请另行发起新的工单！”
                ArrayList<Integer> status = Lists.newArrayList(WorkOrderStatus.UNASSIGNED.getCode(), WorkOrderStatus.PROCESSING.getCode(), WorkOrderStatus.INIT.getCode(), WorkOrderStatus.PENDING_APPROVAL.getCode());
                if(!status.contains(workOrder.getOrderStatus())){
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前工单状态为【" + WorkOrderStatus.fingValue(workOrder.getOrderStatus()) + "】，不可追加催办，请另行发起新的工单！");
                }
                Date now = new Date();
                //记录操作记录
                PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = PlcWorkOrderHandleRecord.builder()
                        .bpmNo(bpmNo)
                        .operatorId(workOrder.getOperatorId())
                        .createdBy(workOrder.getOperatorId())
                        .updatedBy(workOrder.getUpdatedBy())
                        .handleType(WorkOrderHandleType.ADD_LOG)
                        .contactResult("客服催办")
                        .urgeName(request.getUrgeName())
                        .remark(request.getRemark())
                        .handleResult(request.getRemark())
                        .createdAt(now)
                        .updatedAt(now)
                        .build();
                plcWorkOrderHandleRecordRepository.save(plcWorkOrderHandleRecord);
                //发送提示消息
                MsgNotice msgNotice = new MsgNotice();
                msgNotice.setUid(workOrder.getUid());
                msgNotice.setCaseNumber(workOrder.getCustNo());
                msgNotice.setCustomerName(workOrder.getName());
                msgNotice.setMsgName(NoticeMsgName.URGE_ORDER);
                msgNotice.setMsgType(NoticeMsgType.WORKORDER_PROCESSING);
                msgNotice.setCreatedAt(now);
                msgNotice.setMsgContent(this.getTaskTypeDesc(workOrder.getTaskType()) + "-" + bpmNo+"-" + workOrder.getCreatedAt() +"-"+ WorkOrderStatus.fingValue(workOrder.getOrderStatus())+ "，收到"+ request.getUrgeName() +"催办请求，请尽快处理！");
                msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
                msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
                msgNotice.setUserId(workOrder.getOperatorId());
                msgNotice.setCreatedAt(now);
                msgNotice.setUpdatedAt(now);
                msgNotice.setIsDelete(0);
                msgNotice.setNoticeTime(now);
                msgNoticeService.saveRepository(msgNotice);
                // 数字小红点消息
                msgNoticeService.sendMessageToWeb(workOrder.getOperatorId(), MessageType.BUSINESS_NOTICE, MsgNoticeType.BUSINESS);
                // 消息浮窗
                WebSocketMessage<List<MsgNotice>> webSocketMessage = new WebSocketMessage<>();
                webSocketMessage.setMessageType(MessageType.BUSINESS_NOTICE);
                webSocketMessage.setData(Collections.singletonList(msgNotice));
                webSocketMessage.setMsgId(msgNotice.getId());
                msgNoticeService.sendMessage(workOrder.getOperatorId(), webSocketMessage);
            }catch (CjjClientException ex) {
                log.warn("工单{}催办异常", bpmNo,ex);
                throw ex;
            } catch (Exception e) {
                log.error("工单{}催办异常", bpmNo,e);
                throw new CjjClientException(201, "工单催办发起异常");
            }
            return new CommonResult(true,200,"工单催办发起成功");
        }
        return new CommonResult(false, 201, "当前工单不存在");
    }

    //TODO，待客服系统开发完成后测试
    public List<CertificateResponse> queryBpmCertificateList(Certificate request) throws Exception {
        List<CertificateResponse> certificateResponses = new ArrayList<>();
        Optional<PlcWorkOrder> plcWorkOrder = plcWorkOrderRepository.findOne(QPlcWorkOrder.plcWorkOrder.bpmNo.eq(request.getBpmNo()));
        if (plcWorkOrder.isPresent()) {
            if ( "BPM".equals(plcWorkOrder.get().getSource())) {
                // 从Bpm获取凭证
                HashMap<String, String> param = new HashMap<>();
                param.put("orderNo", request.getBpmNo());
                param.put("processKey", "collect_circulat_workorder");
                String result = oaplusAwsbpmFeignClient.getString("shuhegroup.files.orderNo", param);
                 certificateResponses = JSONArray.parseArray(result, CertificateResponse.class);
                if(request.getName()!=null){
                    certificateResponses = certificateResponses.stream().filter(s -> StringUtils.equalsIgnoreCase(request.getName(),s.getName())).collect(Collectors.toList());
                }
                certificateResponses.stream().forEach(a -> a.setBase64("data:image/"+a.getMinetype()+";base64,"+a.getBase64()));
                return certificateResponses;
            }else{
                // 从客服获取凭证
                List<CustomerAttachmentResp> attachments = customerSystemFeignClient.getAttachments(request.getBpmNo());
                if(request.getName()!=null){
                    attachments = attachments.stream().filter(s -> StringUtils.equalsIgnoreCase(request.getName(),s.getFileName())).collect(Collectors.toList());
                }
                for (CustomerAttachmentResp customerAttachmentResp: attachments) {
                    CertificateResponse certificateResponse = new CertificateResponse();
                    String fileName = customerAttachmentResp.getFileName();
                    certificateResponse.setName(fileName);
                    int i = fileName.lastIndexOf(".");
                    String substring = fileName.substring(i);
                    certificateResponse.setMinetype(substring);
                    InputStream inputStream = ossService.downloadFile(customerAttachmentResp.getBucketName(), customerAttachmentResp.getFolderName() + "/"+ fileName);
                    byte[] bytes1 = BasicsUtil.getBytes(inputStream);
                    if(bytes1 != null ){
                        String bytes = Base64.getEncoder().encodeToString(bytes1);
                        certificateResponse.setBase64("data:image/"+substring+";base64,"+bytes);
                    }
                    certificateResponses.add(certificateResponse);
                }
            }
        }
        return certificateResponses;
    }

    public Page<WorkOrderQueryWorkOrderBo> queryWorkOrderListByInfo(QueryWorkOrderListRequest request, Pageable pageable) {

        BooleanBuilder booleanBuilder = request.generateQueryBuilder();
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        List<Sort.Order> orders = new ArrayList<>();
        orders.add(new Sort.Order(Sort.Direction.DESC, "createdAt"));
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(orders));
        Page<PlcWorkOrder> plcWorkOrders = plcWorkOrderRepository.findAll(booleanBuilder, pageable);
        List<PlcWorkOrder> content = plcWorkOrders.getContent();
        List<WorkOrderQueryWorkOrderBo> workOrderBos = new ArrayList<>();
        content.forEach(work -> {
            WorkOrderQueryWorkOrderBo orderBo = new WorkOrderQueryWorkOrderBo();
            BeanUtils.copyProperties(work, orderBo);
            if(StringUtils.isNotEmpty(work.getProblemDescription())){
                orderBo.setProblemDescription(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(orderBo.getProblemDescription()));
            }
            orderBo.setContactMobile(PrivacyUtil.encryptMobile(orderBo.getContactMobile()));//脱敏
            orderBo.setMobile(PrivacyUtil.encryptMobile(orderBo.getMobile()));
            orderBo.setStopMobile(getStopMobile(work.getCustNo() ,orderBo.getStopMobile(), true));
            orderBo.setStopMobile2(getStopMobile(work.getCustNo() ,orderBo.getStopMobile2(), true));
            orderBo.setStopMobile3(getStopMobile(work.getCustNo() ,orderBo.getStopMobile3(), true));
            orderBo.setStopMobile4(getStopMobile(work.getCustNo() ,orderBo.getStopMobile4(), true));
            orderBo.setStopMobile5(getStopMobile(work.getCustNo() ,orderBo.getStopMobile5(), true));
            orderBo.setHandleTime(work.getUpdatedAt());
            orderBo.setAuditResult(work.getAuditStatus().getValue());
            orderBo.setOrderStatus(WorkOrderStatus.fingValue(work.getOrderStatus()));
            orderBo.setUserName(work.getName());
            orderBo.setUserTag(work.getLabel());
            orderBo.setCreatedBy(work.getCreatedBy());
            Optional<CaseInfo> one = caseInfoRepository.findOne(QCaseInfo.caseInfo.uid.eq(work.getUid()));
            if(one.isPresent()){
                // 查询caseNumber
                CaseInfo caseInfo = one.get();
                orderBo.setCustNo(caseInfo.getCaseNumber());
                orderBo.setSpecialOrderType(caseInfo.getOrderType());
            }
            if(Objects.nonNull(work.getOperatorId())){
                Optional<User> user = userRepository.findById(work.getOperatorId());
                if (user.isPresent()) {
                    User user1 = user.get();
                    orderBo.setHandler(user1.getRealName());
                    orderBo.setDeptName(user1.getDepartment().getDeptName());
                }
            }
            //查询处理流水
            QPlcWorkOrderHandleRecord plcWorkOrderHandleRecord = QPlcWorkOrderHandleRecord.plcWorkOrderHandleRecord;
            Iterable<PlcWorkOrderHandleRecord> handleRecords = plcWorkOrderHandleRecordRepository.findAll(plcWorkOrderHandleRecord.bpmNo.eq(work.getBpmNo())
                            .and(QPlcWorkOrderHandleRecord.plcWorkOrderHandleRecord.handleType.ne(WorkOrderHandleType.EDIT_WORKER_ORDER)),
                    new Sort(Sort.Direction.DESC, "id"));
            List<PlcWorkOrderHandleRecord> plcWorkOrderHandleRecords = IterableUtils.toList(handleRecords);
            ArrayList<WorkOrderHandleRecordBo> recordBos = new ArrayList<>();
            plcWorkOrderHandleRecords.forEach(handle -> {
                WorkOrderHandleRecordBo orderHandleRecordBo = new WorkOrderHandleRecordBo();
                BeanUtils.copyProperties(handle, orderHandleRecordBo);
                orderHandleRecordBo.setHandleTime(handle.getCreatedAt());
                orderHandleRecordBo.setContactMobile(PrivacyUtil.encryptMobile(orderHandleRecordBo.getContactMobile()));
                orderHandleRecordBo.setRemark(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(orderHandleRecordBo.getRemark()));
                orderHandleRecordBo.setHandleResult(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(orderHandleRecordBo.getHandleResult()));
                orderHandleRecordBo.setHandleTypeName(WorkOrderHandleType.findType(handle.getHandleType().getCode()));
                ArrayList<String> list = Lists.newArrayList(WorkOrderHandleType.URGE_WORKER_ORDER.name(), WorkOrderHandleType.ADD_LOG.name());
                if (list.contains(handle.getHandleType().name())) {
                    orderHandleRecordBo.setOperatorName(handle.getUrgeName());
                }else{
                    orderHandleRecordBo.setOperatorName(userRepository.findUserNameById(String.valueOf(handle.getOperatorId())));
                }
                if (StringUtils.isNotEmpty(handle.getCallId())) {
                    QPlcCallRecord qPlcCallRecord = QPlcCallRecord.plcCallRecord;
                    Optional<PlcCallRecord> plcCallRecord = plcCallRecordReposittory.findOne(qPlcCallRecord.callId.eq(handle.getCallId()));
                    PlcCallRecord record = plcCallRecord.isPresent() ? plcCallRecord.get() : new PlcCallRecord();
                    orderHandleRecordBo.setIsPlay(StringUtils.isEmpty(record.getRecordFileUrl()) ? false : true);
                    orderHandleRecordBo.setCallRecordId(record.getId());
                }else {
                    orderHandleRecordBo.setIsPlay(false);
                }
                recordBos.add(orderHandleRecordBo);
            });
            //设置最近一次流水信息
            if (!CollectionUtils.isEmpty(plcWorkOrderHandleRecords)) {
                PlcWorkOrderHandleRecord workOrderHandleRecord = plcWorkOrderHandleRecords.get(0);
                orderBo.setHandleResult(workOrderHandleRecord.getContactResult());
                orderBo.setAuditRemark(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(workOrderHandleRecord.getRemark()));
            }
            orderBo.setHandleHistory(recordBos);
            workOrderBos.add(orderBo);
        });
        return new PageImpl<>(workOrderBos, plcWorkOrders.getPageable(), plcWorkOrders.getTotalElements());

    }

    /**
     * 过期工单
     *
     * @param applyNo 审批号
     */
    public void overdueWorkOrder(String applyNo) {
        CaseApplyRecord caseApplyRecord = caseApplyRecordRepository.queryByApplyNo(applyNo);
        if (caseApplyRecord == null) {
            log.info("caseApplyRecord is null,applyNo:{}", applyNo);
            return;
        }
        String bpmNo = caseApplyRecord.getBpmNo();
        if (StringUtils.isBlank(bpmNo)) {
            log.info("bpmNo is blank,applyNo:{}", applyNo);
            return;
        }
        PlcWorkOrder plcWorkOrder = plcWorkOrderRepository.queryByBpmNo(bpmNo);
        if (plcWorkOrder == null) {
            log.info("work order is null,applyNo:{}", applyNo);
            return;
        }
        plcWorkOrder.setOrderStatus(WorkOrderStatus.PROCESSING.getCode());
        plcWorkOrder.setAuditStatus(WorkOrderAuditStatus.EXPIRE);
        plcWorkOrderRepository.save(plcWorkOrder);

        this.saveWorkOrderHandleRecord(plcWorkOrder);
        AsyncProcessQueue.execute(() -> this.updateBpmStatus(plcWorkOrder, "已过期", "system"));
    }

    /**
     * 保存操作记录
     * @param plcWorkOrder plcWorkOrder
     */
    private void saveWorkOrderHandleRecord(PlcWorkOrder plcWorkOrder){
        //新增操作记录
        Date now = new Date();
        PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = PlcWorkOrderHandleRecord.builder()
                .bpmNo(plcWorkOrder.getBpmNo())
                .applyNo(null)
                .operatorId(0L)
                .createdBy(0L)
                .updatedBy(0L)
                .handleType(WorkOrderHandleType.APPROVAL_ORDER)
                .contactResult(WorkOrderAuditStatus.REJECT.getValue())
                .contactMobile("")
                .createdAt(now)
                .updatedAt(now)
                .build();
        plcWorkOrderHandleRecordRepository.save(plcWorkOrderHandleRecord);
    }

    /**
     * 获取可联号码
     * @param bpmNo                 bpmNo
     * @param userModel             userModel
     * @param httpServletRequest    httpServletRequest
     * @return String
     */
    public String decodeContactMobile(String bpmNo, UserModel userModel, HttpServletRequest httpServletRequest) {
        WorkOrderSensitiveDetailReq workOrderSensitiveDetailReq = new WorkOrderSensitiveDetailReq();
        workOrderSensitiveDetailReq.setBpmNo(bpmNo);
        workOrderSensitiveDetailReq.setIp(AddressUtils.getIpAddr(httpServletRequest));
        // 构建当前用户
        CurrentUserReq currentUserReq = this.buildCurrentUserReq(userModel);
        workOrderSensitiveDetailReq.setCurrentUserReq(currentUserReq);
        WorkOrderSensitiveDetailVO respVo = aresPlusFeignClient.decodeContactMobile(workOrderSensitiveDetailReq);
        if (respVo == null) {
            return null;
        }
        return respVo.getMobile();
    }

    /**
     * 获取任务摘要描述
     *
     * @param taskType 任务摘要
     * @return String
     */
    public String getTaskTypeDesc(String taskType) {
        // 从配置里读取
        List<DictDTO> taskTypeList = configs.getWorkOrderTaskType();
        if (CollectionUtils.isEmpty(taskTypeList)) {
            return StringUtils.EMPTY;
        }
        // 转化为Code、Value
        Map<String, String> taskTypeMap = taskTypeList.stream().collect(Collectors.toMap(DictDTO::getCode, DictDTO::getName, (k1, k2) -> k2));
        return taskTypeMap.get(taskType);
    }

    /**
     * 创建质检单
     * @param bpmNo bpmNo
     */
    public void qualityCreate(String bpmNo) {
        if(StringUtils.isEmpty(bpmNo)){
           throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "工单号不能为空");
        }
        WorkOrderQualityCreateReq req = new WorkOrderQualityCreateReq();
        req.setBpmNo(bpmNo);
        aresPlusFeignClient.qualityCreate(req);
    }

    /**
     * 尝试发送工单结果消息
     *
     * @param request   req
     * @param userModel userModel
     */
    public void tryAfterAuditWorkOrder(AuditWorkOrderRequest request, UserModel userModel) {
        // 是否通过
        if (!WorkOrderAuditStatus.PASS.name().equals(request.getAuditResult())) {
            return;
        }
        // 发送消息
        List<AuditWorkOrderBo> auditWorkOrders = request.getAuditWorkOrder();
        List<String> bpmNos = auditWorkOrders.stream().map(auditWorkOrderBo -> auditWorkOrderBo.getBpmNo()).collect(Collectors.toList());
        try {
            // 发送消息
            WorkOrderResultSendReq workOrderResultSendReq = new WorkOrderResultSendReq();
            workOrderResultSendReq.setBpmNos(bpmNos);
            aresPlusFeignClient.sendWorkOrderResultMq(workOrderResultSendReq);
            // 创建质检单
            List<String> needQualityCreateBpmNos = plcWorkOrderRepository.findByBpmNoAndStatus(bpmNos, WorkOrderStatus.DONE.getCode());
            WorkOrderQualityCreateReq req = new WorkOrderQualityCreateReq();
            req.setBpmNos(needQualityCreateBpmNos);
            aresPlusFeignClient.qualityCreate(req);
        } catch (Exception e) {
            log.warn("send work order msg error,bpmNos:{}", bpmNos, e);
        }
    }

    /**
     * 是否可以处理工单
     *
     * @param operatorId 操作人
     * @param userModel  userModel
     * @return boolean true 是 false 否
     */
    private boolean canHandle(Long operatorId, UserModel userModel) {
        if (operatorId == null) {
            return false;
        }
        return operatorId.equals(userModel.getUserId()) ||
                (!CollectionUtils.isEmpty(userModel.getDeptAllUserId()) && userModel.getDeptAllUserId().contains(operatorId));
    }

}
