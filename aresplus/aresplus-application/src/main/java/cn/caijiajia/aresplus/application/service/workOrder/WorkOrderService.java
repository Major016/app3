package cn.caijiajia.aresplus.application.service.workOrder;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.workOrder.WorkOrderConverter;
import cn.caijiajia.aresplus.application.producer.MsgNoticeProducer;
import cn.caijiajia.aresplus.application.repository.role.RoleRepository;
import cn.caijiajia.aresplus.application.repository.workorder.WorkOrderRepository;
import cn.caijiajia.aresplus.application.service.DepartmentService;
import cn.caijiajia.aresplus.application.service.EncryptService;
import cn.caijiajia.aresplus.application.service.FileService;
import cn.caijiajia.aresplus.application.service.workOrder.impl.ComplaintFileUploadHandler;
import cn.caijiajia.aresplus.application.service.workOrder.resp.CustomerAttachmentResp;
import cn.caijiajia.aresplus.application.service.workOrder.resp.QuerySelectConfResp;
import cn.caijiajia.aresplus.application.utils.PrivacyUtil;
import cn.caijiajia.aresplus.domain.bo.file.FileOssInfo;
import cn.caijiajia.aresplus.domain.bo.file.FileUrlInfo;
import cn.caijiajia.aresplus.domain.bo.workOrder.WorkOrderDistributeResultBo;
import cn.caijiajia.aresplus.dto.common.*;
import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import cn.caijiajia.aresplus.dto.req.workOrder.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.workOrder.*;
import cn.caijiajia.aresplus.dto.vo.workOrder.*;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.bizevent.bo.EventMessage;
import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.encrypt.EncryptUtil;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.enums.EncryptArithmetic;
import cn.caijiajia.collectionbase.enums.UserType;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.collectionbase.resp.DepartmentTreeVo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.oaplus.feignclient.OaplusAwsbpmFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 工单
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class WorkOrderService implements ApplicationContextAware {
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcWorkOrderMapper plcWorkOrderMapper;
    @Resource
    private PlcWorkOrderComplaintDealMapper plcWorkOrderComplaintDealMapper;
    @Resource
    private PlcCallRecordMapper plcCallRecordMapper;
    @Resource
    private PersonalContactMapper personalContactMapper;
    @Resource
    private PlcSystemLoginLogMapper plcSystemLoginLogMapper;
    @Resource
    private PlcWorkOrderHandleRecordMapper plcWorkOrderHandleRecordMapper;
    @Resource
    private PlcResourceMapper plcResourceMapper;
    @Resource
    private RoleRepository roleRepository;
    @Resource
    private WorkOrderRepository workOrderRepository;
    @Resource
    private OssService ossService;
    @Resource
    private FileService fileService;
    @Resource
    private DepartmentService departmentService;
    @Resource
    private WorkOrderAllocationService workOrderAllocationService;
    @Resource
    private OaplusAwsbpmFeignClient oaplusAwsbpmFeignClient;
    @Resource
    private CustomerportalFeignClient customerportalFeignClient;
    @Resource
    private CustomerSystemFeignClient customerSystemFeignClient;
    @Resource
    private ComplaintFileUploadHandler complaintFileUploadHandler;
    @Resource
    private Configs configs;
    @Resource
    private WorkOrderConverter workOrderConverter;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private EventProducer eventProducer;
    private ApplicationContext applicationContext;
    @Resource
    private PlcInnerssoUserMapper plcInnerssoUserMapper;
    @Resource
    private PlcCollectionFileInfoMapper plcCollectionFileInfoMapper;
    @Resource
    private MsgNoticeProducer msgNoticeProducer;

    @Resource
    private EncryptService encryptService;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    /**
     * 工单列表
     *
     * @param req req
     * @return PageResponse<WorkOrderListVO>
     */
    public PageResponse<WorkOrderListVO> queryWorkOrderList(WorkOrderListReq req) {
        Condition<PlcWorkOrder> condition = this.generateQueryCondition(req);
        if (condition == null) {
            return PageResponse.empty();
        }
        // 排序
        Hints<?> sortHints = new Hints<>().addSort("order_status", Direction.ASC)
                .addSort("created_at", Direction.DESC)
                .addSort("id", Direction.DESC);
        PageResponse<WorkOrderListVO> pageResponse;
        List<PlcWorkOrder> plcWorkOrderList;
        // 分页查询
        try (Page<PlcWorkOrder> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            plcWorkOrderList = plcWorkOrderMapper.findAllByConditionHints(condition, sortHints);
            pageResponse = PageResponse.of(page.getTotal(), page.getPages());
        } catch (Exception e) {
            log.error("error,req:{}", req, e);
            return PageResponse.empty();
        }
        if (CollectionUtils.isEmpty(plcWorkOrderList)) {
            // 数据查询为空
            return PageResponse.empty();
        }
        // 获取关键字段，用于补充额外字段
        Set<Long> operatorIdList = new HashSet<>();
        Set<String> uidList = new HashSet<>();
        plcWorkOrderList.forEach(plcWorkOrder -> {
            Long operatorId = plcWorkOrder.getOperatorId();
            if (operatorId != null) {
                operatorIdList.add(operatorId);
            }
            String uid = plcWorkOrder.getUid();
            uidList.add(uid);
        });
        // 查询操作人姓名
        Map<Long, String> userIdAndRealNameMap = this.getUserIdAndRealNameMap(operatorIdList);
        // 查询案件信息
        Map<String, CaseInfo> caseInfoSimpleList = this.getCaseInfoSimpleMap(uidList);
        // 是否要查询明细
        boolean isNeedDetail = req.getIsNeedDetail() != null && req.getIsNeedDetail();

        Long userId = req.getCurrentUserReq().getUserId();
        // 组装数据
        List<WorkOrderListVO> workOrderListVOList = plcWorkOrderList.stream().map(plcWorkOrder -> {
            WorkOrderListVO workOrderListVO = workOrderConverter.toWorkOrderListVO(plcWorkOrder);
            // 任务摘要
            workOrderListVO.setTaskTypeDesc(this.getTaskTypeDesc(workOrderListVO.getTaskType()));
            // 脱敏
            workOrderListVO.setProblemDescription(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(workOrderListVO.getProblemDescription()));
            workOrderListVO.setContactMobile(PrivacyUtil.encryptMobile(workOrderListVO.getContactMobile()));
            workOrderListVO.setMobile(PrivacyUtil.encryptMobile(workOrderListVO.getMobile()));
            // 额外补充
            // 案件信息补充
            CaseInfo caseInfoSimple = caseInfoSimpleList.get(workOrderListVO.getUid());
            if (caseInfoSimple != null) {
                workOrderListVO.setCaseNumber(caseInfoSimple.getCaseNumber());
                workOrderListVO.setSpecialOrderType(caseInfoSimple.getOrderType());
            }
            // 操作人信息补充
            workOrderListVO.setHandler(userIdAndRealNameMap.get(plcWorkOrder.getOperatorId()));
            workOrderListVO.setOperatorId(plcWorkOrder.getOperatorId());
            //工单处理权限
            workOrderListVO.setHandleOrder(this.canHandleOrder(userId, plcWorkOrder.getOperatorId()));

            String bpmNo = workOrderListVO.getBpmNo();

            // 是否查询明细
            if (isNeedDetail) {
                // 查询流水
                List<PlcWorkOrderHandleRecord> plcWorkOrderHandleRecordList = this.getPlcWorkOrderHandleRecords(bpmNo);
                PlcWorkOrderHandleRecord workOrderHandleRecord = null;
                if (CollectionUtils.isNotEmpty(plcWorkOrderHandleRecordList)) {
                    //如果最近一次流水是追加日志添加感叹号
                    if(WorkOrderHandleType.ADD_LOG.name().equals(plcWorkOrderHandleRecordList.get(0).getHandleType())){
                        workOrderListVO.setView(true);
                    }
                    workOrderHandleRecord = this.getLatestPlcWorkOrderHandleRecords(bpmNo);
                    if(Objects.nonNull(workOrderHandleRecord)){
                        // 设置最近一次流水信息
                        workOrderListVO.setHandleResult(workOrderHandleRecord.getContactResult());
                        workOrderListVO.setOtherHandleResult(workOrderHandleRecord.getHandleResult());
                        workOrderListVO.setContactPhone(PrivacyUtil.encryptMobile(workOrderHandleRecord.getContactMobile()));
                        // 脱敏
                        workOrderListVO.setAuditRemark(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(workOrderHandleRecord.getRemark()));
                    }
                }
                // 停催号码
                List<PersonalContact> personalContacts = personalContactMapper.findByCaseNumberAndContValues(workOrderListVO.getCaseNumber(), Arrays.asList(
                        workOrderListVO.getStopMobile(),
                        workOrderListVO.getStopMobile2(),
                        workOrderListVO.getStopMobile3(),
                        workOrderListVO.getStopMobile4(),
                        workOrderListVO.getStopMobile5()
                ));
                workOrderListVO.setStopMobile(this.assembleStopMobile(personalContacts, workOrderListVO.getStopMobile()));
                workOrderListVO.setStopMobile2(this.assembleStopMobile(personalContacts, workOrderListVO.getStopMobile2()));
                workOrderListVO.setStopMobile3(this.assembleStopMobile(personalContacts, workOrderListVO.getStopMobile3()));
                workOrderListVO.setStopMobile4(this.assembleStopMobile(personalContacts, workOrderListVO.getStopMobile4()));
                workOrderListVO.setStopMobile5(this.assembleStopMobile(personalContacts, workOrderListVO.getStopMobile5()));
                // 投诉安抚信息补充
                if (WorkOrderType.COMPLAINT_APPEASEMENT.name().equals(workOrderListVO.getOrderType())) {
                    // 投诉安抚
                    String userName = workOrderListVO.getStaffId();
                    PlcUser user = plcUserMapper.findByUserName(userName);
                    if (null != user) {
                        workOrderListVO.setRealName(user.getRealName());
                    }
                    PlcCallRecord plcCallRecord = plcCallRecordMapper.selectByCallId(workOrderListVO.getCallId());
                    if (null != plcCallRecord) {
                        workOrderListVO.setSessionTime(plcCallRecord.getCallTime());
                        workOrderListVO.setContactName(plcCallRecord.getContName());
                    }
                }
                // 流水
                if (CollectionUtils.isNotEmpty(plcWorkOrderHandleRecordList)) {
                    // 组装处理流水
                    List<WorkOrderHandleRecordVO> workOrderHandleRecordVOList = this.assembleWorkOrderHandleRecordVO(plcWorkOrderHandleRecordList);
                    // 设置处理流水
                    workOrderListVO.setHandleHistories(workOrderHandleRecordVOList);
                }
            } else {
                PlcWorkOrderHandleRecord plcWorkOrderHandleRecord1 = oldGetLatestPlcWorkOrderHandleRecords(bpmNo);
                if (null != plcWorkOrderHandleRecord1) {
                    //如果最近一次流水是追加日志添加感叹号
                    if(WorkOrderHandleType.ADD_LOG.name().equals(plcWorkOrderHandleRecord1.getHandleType())){
                        workOrderListVO.setView(true);
                    }
                }

                // 查询最近一次流水信息
                PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = this.getLatestPlcWorkOrderHandleRecords(bpmNo);
                if (null != plcWorkOrderHandleRecord) {
                    // 设置最近一次流水信息
                    workOrderListVO.setHandleResult(plcWorkOrderHandleRecord.getHandleResult());
                    workOrderListVO.setOtherHandleResult(plcWorkOrderHandleRecord.getHandleResult());
                    workOrderListVO.setContactPhone(PrivacyUtil.encryptMobile(plcWorkOrderHandleRecord.getContactMobile()));

                }
            }
            return workOrderListVO;
        }).collect(Collectors.toList());
        pageResponse.setContent(workOrderListVOList);
        return pageResponse;
    }

    /**
     * 查询工单详情
     *
     * @param req req
     * @return WorkOrderDetailVO
     */
    public WorkOrderDetailVO queryWorkOrderDetail(WorkOrderDetailReq req) {
        String bpmNo = req.getBpmNo();
        PlcWorkOrder plcWorkOrder = plcWorkOrderMapper.selectByBpmNo(bpmNo);
        if (plcWorkOrder == null) {
            return null;
        }
        //
        WorkOrderDetailVO workOrderDetailVO = workOrderConverter.toWorkOrderDetailVO(plcWorkOrder);
        // 任务摘要
        workOrderDetailVO.setTaskTypeDesc(this.getTaskTypeDesc(workOrderDetailVO.getTaskType()));
        // 脱敏
        workOrderDetailVO.setProblemDescription(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(workOrderDetailVO.getProblemDescription()));
        workOrderDetailVO.setContactMobile(PrivacyUtil.encryptMobile(workOrderDetailVO.getContactMobile()));
        workOrderDetailVO.setMobile(PrivacyUtil.encryptMobile(workOrderDetailVO.getMobile()));
        // 额外补充
        // 停催号码
        List<PersonalContact> personalContacts = personalContactMapper.findByCaseNumberAndContValues(workOrderDetailVO.getCaseNumber(), Arrays.asList(
                workOrderDetailVO.getStopMobile(),
                workOrderDetailVO.getStopMobile2(),
                workOrderDetailVO.getStopMobile3(),
                workOrderDetailVO.getStopMobile4(),
                workOrderDetailVO.getStopMobile5()
        ));
        workOrderDetailVO.setStopMobile(this.assembleStopMobile(personalContacts, workOrderDetailVO.getStopMobile()));
        workOrderDetailVO.setStopMobile2(this.assembleStopMobile(personalContacts, workOrderDetailVO.getStopMobile2()));
        workOrderDetailVO.setStopMobile3(this.assembleStopMobile(personalContacts, workOrderDetailVO.getStopMobile3()));
        workOrderDetailVO.setStopMobile4(this.assembleStopMobile(personalContacts, workOrderDetailVO.getStopMobile4()));
        workOrderDetailVO.setStopMobile5(this.assembleStopMobile(personalContacts, workOrderDetailVO.getStopMobile5()));
        // 投诉安抚信息补充
        if (WorkOrderType.COMPLAINT_APPEASEMENT.name().equals(workOrderDetailVO.getOrderType())) {
            // 投诉安抚
            String userName = workOrderDetailVO.getStaffId();
            PlcUser user = plcUserMapper.findByUserName(userName);
            if (null != user) {
                workOrderDetailVO.setRealName(user.getRealName());
            }
            PlcCallRecord plcCallRecord = plcCallRecordMapper.selectByCallId(workOrderDetailVO.getCallId());
            if (null != plcCallRecord) {
                workOrderDetailVO.setSessionTime(plcCallRecord.getCallTime());
                workOrderDetailVO.setContactName(plcCallRecord.getContName());
            }
        }
        // 案件信息补充
        CaseInfo caseInfo = plcCaseInfoMapper.findByUid(workOrderDetailVO.getUid());
        if (caseInfo != null) {
            workOrderDetailVO.setCaseNumber(caseInfo.getCaseNumber());
            workOrderDetailVO.setSpecialOrderType(caseInfo.getOrderType());
        }
        // 操作人信息补充
        String realName = plcUserMapper.getRealNameByid(plcWorkOrder.getOperatorId());
        workOrderDetailVO.setHandler(realName);
        // 查询最近一次流水信息
        PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = this.getLatestPlcWorkOrderHandleRecords(bpmNo);
        if (null != plcWorkOrderHandleRecord) {
            // 处理结果
            workOrderDetailVO.setHandleResult(plcWorkOrderHandleRecord.getHandleResult());
            // 备注脱敏
            workOrderDetailVO.setAuditRemark(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(plcWorkOrderHandleRecord.getRemark()));
            //催收转办的需要最近一次可连号码
            if (WorkOrderType.COLLECTION_TRANSFER.name().equals(plcWorkOrder.getOrderType())) {
                workOrderDetailVO.setContactPhone(PrivacyUtil.encryptMobile(plcWorkOrderHandleRecord.getContactMobile()));
            }
        }

        //工单内容
        // 获取工单分配实现
        AbstractWorkOrderHandler.WorkOrderType2Strategy workOrderType2Strategy = AbstractWorkOrderHandler.WorkOrderType2Strategy.get(plcWorkOrder.getOrderType());
        if (workOrderType2Strategy != null) {
            AbstractWorkOrderHandler abstractWorkOrderHandler = applicationContext.getBean(workOrderType2Strategy.getClazz());
            abstractWorkOrderHandler.getExtra(workOrderDetailVO, plcWorkOrder.getId());
        }

        return workOrderDetailVO;
    }

    /**
     * 工单处理历史列表
     *
     * @param req req
     * @return PageResponse<WorkOrderHandleRecordVO>
     */
    public PageResponse<WorkOrderHandleRecordVO> queryWorkOrderHandleRecord(WorkOrderHandleListReq req) {
        // 查询流水
        String bpmNo = req.getBpmNo();
        // 查询处理流水
        Condition<PlcWorkOrderHandleRecord> plcWorkOrderHandleRecordCondition = new Condition<>(PlcWorkOrderHandleRecord.class);
        plcWorkOrderHandleRecordCondition.and().andEqual(PlcWorkOrderHandleRecord::getBpmNo, bpmNo)
                .andNotEqual(PlcWorkOrderHandleRecord::getHandleType, WorkOrderHandleType.EDIT_WORKER_ORDER);
        // 排序
        Hints<?> hints = new Hints<>().addSort("id", Direction.DESC);
        PageResponse<WorkOrderHandleRecordVO> pageResponse;
        List<PlcWorkOrderHandleRecord> plcWorkOrderHandleRecordList;
        // 分页查询
        try (Page<PlcWorkOrderHandleRecord> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            plcWorkOrderHandleRecordList = plcWorkOrderHandleRecordMapper.findAllByConditionHints(plcWorkOrderHandleRecordCondition, hints);
            pageResponse = PageResponse.of(page.getTotal(), page.getPages());
        } catch (Exception e) {
            log.error("error,req:{}", req, e);
            return PageResponse.empty();
        }
        if (CollectionUtils.isEmpty(plcWorkOrderHandleRecordList)) {
            // 数据查询为空
            return PageResponse.empty();
        }
        // 组装处理流水
        List<WorkOrderHandleRecordVO> workOrderHandleRecordVOList = this.assembleWorkOrderHandleRecordVO(plcWorkOrderHandleRecordList);
        pageResponse.setContent(workOrderHandleRecordVOList);
        return pageResponse;
    }

    /**
     * 可联号码
     *
     * @param req req
     * @return WorkOrderSensitiveDetailVO
     */
    public WorkOrderSensitiveDetailVO decodeContactMobile(WorkOrderSensitiveDetailReq req) {
        String bpmNo = req.getBpmNo();
        String ip = req.getIp();
        CurrentUserReq currentUserReq = req.getCurrentUserReq();
        String userName = currentUserReq.getUserName();
        PlcWorkOrder plcWorkOrder = plcWorkOrderMapper.selectByBpmNo(bpmNo);
        if (plcWorkOrder == null) {
            throw new CjjClientException(100101, "未查询到工单号为:" + bpmNo + "相关信息！！");
        }
        // 权限校验
        if (!this.canHandleOrder(currentUserReq.getUserId(), plcWorkOrder.getOperatorId())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您暂无权限处理！");
        }
        if (StringUtils.isBlank(plcWorkOrder.getContactMobile())) {
            throw new CjjClientException(100102, "未查询到工单号为:" + bpmNo + "的可联号码信息！！");
        }
        String phoneNum = plcWorkOrder.getContactMobile();
        String encodeNumber = PrivacyUtil.encryptMobile(phoneNum);
        String failureReason = "工单编号:" + bpmNo + "；可联号码:" + encodeNumber;
        // 稽核
        PlcSystemLoginLog plcSystemLoginLog = new PlcSystemLoginLog();
        plcSystemLoginLog.setOperator(userName);
        plcSystemLoginLog.setOperateTime(new Date());
        plcSystemLoginLog.setCaseNumber(plcWorkOrder.getCustNo());
        plcSystemLoginLog.setRemark(RemarkTypeEnum.ORDER_CONTRACT_MOBILE_VIEW.getDesc());
        plcSystemLoginLog.setClientIp(ip);
        plcSystemLoginLog.setFailureReason(failureReason);
        plcSystemLoginLog.setLoginStatus("0");
        plcSystemLoginLogMapper.insertSelective(plcSystemLoginLog);
        // 组装返回
        return WorkOrderSensitiveDetailVO.builder()
                .mobile(phoneNum)
                .build();
    }

    /**
     * 工单创建
     *
     * @param req req
     * @return CommonResult<WorkOrderCreateResp>
     */
    public CommonResult<WorkOrderCreateResp> tryCreateWorkOrder(WorkOrderCreateReq req) {
        // 工单号
        String bpmNo = req.getBpmNo();
        // 锁key
        String key = RedisLockKey.WORK_ORDER_CREATE.getCode() + bpmNo;
        // 加锁
        boolean isLock = distributedLock.tryLockV1(key, -1, -1);
        if (isLock) {
            try {
                // 处理业务
                return this.createWorkOrder(req);
            } finally {
                distributedLock.unlock(key);
            }
        }
        return new CommonResult<>(false, 200, "工单创建已在处理中，请误频繁操作！");
    }

    /**
     * 工单创建
     *
     * @param req req
     * @return CommonResult<WorkOrderCreateResp>
     */
    public CommonResult<WorkOrderCreateResp> createWorkOrder(WorkOrderCreateReq req) {
        String bpmNo = req.getBpmNo();
        PlcWorkOrder plcWorkOrder = plcWorkOrderMapper.selectByBpmNo(bpmNo);
        if (plcWorkOrder != null) {
            return new CommonResult<>(false, 200, "工单已存在");
        }
        String uid = req.getUid();
        CaseInfo caseInfo = StringUtils.isBlank(uid) ? null : plcCaseInfoMapper.findByUid(uid);
        // 组装工单
        plcWorkOrder = this.assembleWorkOrder(req, caseInfo);
        // 下载凭证文件
        List<Long> plcCollectionFileInfoIdList1 = this.assembleWorkOrderCertificates(req);
        //保存oss凭证文件
        List<Long> plcCollectionFileInfoIdList = this.saveWorkOrderCertificates(plcCollectionFileInfoIdList1,req);
        // 工单分配
        String orderType = plcWorkOrder.getOrderType();
        try {
            // 获取工单分配实现
            AbstractWorkOrderHandler.WorkOrderType2Strategy workOrderType2Strategy = AbstractWorkOrderHandler.WorkOrderType2Strategy.get(orderType);
            if (workOrderType2Strategy == null) {
                return new CommonResult<>(false, 200, "该工单类型发起失败");
            }
            AbstractWorkOrderHandler mainWorkOrderHandler = applicationContext.getBean(workOrderType2Strategy.getClazz());
            // 分配
            WorkOrderDistributeResultBo workOrderDistributeResultBo = mainWorkOrderHandler.distributeWorkOrder(req, plcWorkOrder, caseInfo);
            // 是否需要创建【投诉材料上传】
            PlcWorkOrder complaintFileUpload = null;
            if (workOrderDistributeResultBo != null && workOrderDistributeResultBo.isNeedCreateComplaintFileUpload()) {
                // 创建【投诉材料上传】工单
                complaintFileUpload = this.assembleComplaintFileUploadWorkOrder(plcWorkOrder);
                // 分配
                complaintFileUploadHandler.distributeWorkOrder(req, complaintFileUpload, caseInfo);
            }
            // 工单数据落表
            workOrderRepository.saveWorkOrder(req, plcWorkOrder, plcCollectionFileInfoIdList, mainWorkOrderHandler, complaintFileUpload);
            return new CommonResult<>(true, 200, "工单发起成功");
        } catch (CjjClientException e) {
            log.warn("distributeWorkOrder error,bpmNo:{}", bpmNo, e);
            return new CommonResult<>(false, 200, e.getMessage());
        } catch (Exception e) {
            log.error("distributeWorkOrder error,bpmNo:{}", bpmNo, e);
            return new CommonResult<>(false, 200, e.getMessage());
        }
    }

    /**
     * 工单处理
     *
     * @param req req
     * @return CommonResult<?>
     */
    public CommonResult<?> handleOrder(WorkOrderHandleReq req) {
        String bpmNo = req.getBpmNo();
        PlcWorkOrder plcWorkOrder = plcWorkOrderMapper.selectByBpmNo(bpmNo);
        if (plcWorkOrder == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未查询到工单号为:" + bpmNo + "相关信息！！");
        }
        // 权限校验
        CurrentUserReq currentUserReq = req.getCurrentUserReq();
        if (!this.canHandleOrder(currentUserReq.getUserId(), plcWorkOrder.getOperatorId())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您暂无权限处理！");
        }
        // 工单状态校验
        Integer orderStatus = plcWorkOrder.getOrderStatus();
        if (!WorkOrderStatus.INIT.getCode().equals(orderStatus) && !WorkOrderStatus.PROCESSING.getCode().equals(orderStatus)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前工单状态，不允许操作！");
        }
        // 获取工单分配实现
        String orderType = plcWorkOrder.getOrderType();
        AbstractWorkOrderHandler.WorkOrderType2Strategy workOrderType2Strategy = AbstractWorkOrderHandler.WorkOrderType2Strategy.get(orderType);
        if (workOrderType2Strategy == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "工单处理类型错误，请联系管理员！");
        }
        // 处理
        AbstractWorkOrderHandler abstractWorkOrderHandler = applicationContext.getBean(workOrderType2Strategy.getClazz());
        // 工单处理-校验
        abstractWorkOrderHandler.checkBeforeHandleOrder(req);
        // 工单处理
        abstractWorkOrderHandler.handleOrder(req, plcWorkOrder);
        // 查询最新数据
        plcWorkOrder = plcWorkOrderMapper.selectByBpmNo(bpmNo);
        // 发送消息
        abstractWorkOrderHandler.sendWorkOrderResultMq(plcWorkOrder);
        // 创建质检单
        this.tryQualityCreate(plcWorkOrder);
        return new CommonResult<>(true, 200, "成功");
    }

    /**
     * 工单处理-权限
     *
     * @param currentUserId 当前操作用户
     * @param operatorId    处理人
     * @return boolean
     */
    private boolean canHandleOrder(Long currentUserId, Long operatorId) {
        // 无操作人、无处理人
        if (currentUserId == null || operatorId == null) {
            return false;
        }
        if (currentUserId.equals(operatorId)) {
            // 本人
            return true;
        }
        // 处理人所在机构Id
        Long operatorDeptId = plcUserMapper.selectDeptIdByUserId(operatorId);
        // 当前操作人
        List<DepartmentTreeVo> allDepartmentVoList = departmentService.getAllDepartmentVo(false);
        if (CollectionUtils.isEmpty(allDepartmentVoList)) {
            return false;
        }
        // 查询当前操作用户
        PlcUser currentUser = plcUserMapper.findByPrimaryKey(currentUserId);
        // 当前操作人是否是管理员
        int isAdmin = currentUser.getIsAdmin() == null ? CommonFlag.NO.getCodeIntValue() : currentUser.getIsAdmin().intValue();
        // 获取当前操作可处理的所有机构Id
        Set<Long> deptIdByDataAuthList = departmentService.getCurrentAndSubDepartmentId(currentUser.getUserName(), currentUser.getDeptId(),
                isAdmin, allDepartmentVoList);
        return deptIdByDataAuthList.contains(operatorDeptId);
    }

    /**
     * 发送工单处理结果
     *
     * @param req req
     */
    public void sendWorkOrderResultMq(WorkOrderResultSendReq req) {
        // 单个
        String bpmNo = req.getBpmNo();
        if (StringUtils.isNotBlank(bpmNo)) {
            this.sendWorkOrderResultMq(bpmNo);
        }
        // 批量
        List<String> bpmNos = req.getBpmNos();
        if (CollectionUtils.isNotEmpty(bpmNos)) {
            bpmNos.forEach(item -> {
                try {
                    this.sendWorkOrderResultMq(item);
                } catch (Exception e) {
                    log.error("send error,bpmNo:{}", item, e);
                }
            });
        }
    }

    /**
     * 发送工单处理结果
     *
     * @param bpmNo 工单号
     */
    private void sendWorkOrderResultMq(String bpmNo) {
        PlcWorkOrder plcWorkOrder = plcWorkOrderMapper.selectByBpmNo(bpmNo);
        if (plcWorkOrder == null) {
            return;
        }
        // 获取工单分配实现
        String orderType = plcWorkOrder.getOrderType();
        AbstractWorkOrderHandler.WorkOrderType2Strategy workOrderType2Strategy = AbstractWorkOrderHandler.WorkOrderType2Strategy.get(orderType);
        if (workOrderType2Strategy == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "工单处理类型错误，请联系管理员！");
        }
        // 处理
        AbstractWorkOrderHandler abstractWorkOrderHandler = applicationContext.getBean(workOrderType2Strategy.getClazz());
        abstractWorkOrderHandler.sendWorkOrderResultMq(plcWorkOrder);
    }

    /**
     * 工单Uid编辑
     *
     * @param req req
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderUid(WorkOrderUpdaterUidReq req) {
        String bpmNo = req.getBpmNo();
        String uid = req.getUid();
        // 获取工单
        PlcWorkOrder plcWorkOrderDb = plcWorkOrderMapper.selectByBpmNo(bpmNo);
        if (plcWorkOrderDb == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未查询到工单号为:" + bpmNo + "相关信息！！");
        }
        CurrentUserReq currentUserReq = req.getCurrentUserReq();
        Long userId = currentUserReq.getUserId();
        PlcWorkOrder updatePlcWorkOrder = new PlcWorkOrder();
        updatePlcWorkOrder.setId(plcWorkOrderDb.getId());
        StringBuilder remarkSb = new StringBuilder();
        // uid
        CaseInfo caseInfo = plcCaseInfoMapper.findByUid(uid);
        remarkSb.append("编辑uid-旧:").append(plcWorkOrderDb.getUid()).append(", 新:").append(uid).append(",");
        if (caseInfo == null) {
            remarkSb.append("客户姓名-旧:").append(plcWorkOrderDb.getName()).append(", 新:\"\"");
            updatePlcWorkOrder.setUid(uid);
            updatePlcWorkOrder.setCustNo(StringUtils.EMPTY);
            updatePlcWorkOrder.setName(StringUtils.EMPTY);
            updatePlcWorkOrder.setMobile(StringUtils.EMPTY);
        } else {
            remarkSb.append("客户姓名-旧:").append(plcWorkOrderDb.getName()).append(", 新:").append(caseInfo.getCustomerName()).append(",");
            remarkSb.append("客户号-旧:").append(plcWorkOrderDb.getCustNo()).append(", 新:").append(caseInfo.getCaseNumber());
            updatePlcWorkOrder.setUid(caseInfo.getUid());
            updatePlcWorkOrder.setName(caseInfo.getCustomerName());
            updatePlcWorkOrder.setCustNo(caseInfo.getCaseNumber());
            String selfMobile = personalContactMapper.selectSelfMobile(caseInfo.getCaseNumber());
            updatePlcWorkOrder.setMobile(StringUtils.isBlank(selfMobile) ? StringUtils.EMPTY : selfMobile);
        }
        updatePlcWorkOrder.setUpdatedBy(userId.toString());
        plcWorkOrderMapper.updateByPrimaryKeyHints(updatePlcWorkOrder, new Hints<>().ignoreNullValue(true));
        // 处理记录
        PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = new PlcWorkOrderHandleRecord();
        plcWorkOrderHandleRecord.setBpmNo(bpmNo);
        plcWorkOrderHandleRecord.setOperatorId(userId);
        plcWorkOrderHandleRecord.setCreatedBy(userId);
        plcWorkOrderHandleRecord.setUpdatedBy(userId);
        plcWorkOrderHandleRecord.setHandleType(WorkOrderHandleType.EDIT_WORKER_ORDER.getCode());
        plcWorkOrderHandleRecord.setContactResult(WorkOrderHandleType.EDIT_WORKER_ORDER.getValue());
        plcWorkOrderHandleRecord.setRemark(remarkSb.toString());
        plcWorkOrderHandleRecordMapper.saveByHints(plcWorkOrderHandleRecord, new Hints<>().ignoreNullValue(true));
    }

    /**
     * 工单处理各种下拉选项
     *
     * @param req req
     * @return WorkOrderEnumResp
     */
    public WorkOrderEnumResp getWorkOrderEnum(WorkOrderEnumReq req) {
        Set<String> codes = req.getCodes();
        Map<String, List<DictDTO>> enums = new HashMap<>();
        // LIABLE_STAFF_ID-责任人 from db
        // ,SUSPECTED_DARK_INDUSTRY_LABEL-疑似黑产标记,HANDLE_TYPE-处理方式,CLOSURE_TYPE-结案类型 from customersystem
        List<String> handleWayList = null;
        List<String> closeTypeList = null;
        List<String> suspiciousBlackMarkList = null;
        try {
            CommonResult<QuerySelectConfResp> commonResult = customerportalFeignClient.querySelectConf();
            if(Objects.nonNull(commonResult) && Objects.nonNull(commonResult.getData())){
                QuerySelectConfResp querySelectConfResp = commonResult.getData();
                if (Objects.nonNull(querySelectConfResp)) {
                    handleWayList = querySelectConfResp.getHandleWayList();
                    closeTypeList = querySelectConfResp.getCloseTypeList();
                    suspiciousBlackMarkList = querySelectConfResp.getSuspiciousBlackMarkList();
                }
            }
        } catch (Exception e) {
            log.warn("获取工单处理各种下拉选项异常", e);
        }
        for (String code : codes) {
            WorkOrderEnumType workOrderEnumType = WorkOrderEnumType.valueOf(code);
            switch (workOrderEnumType) {
                case LIABLE_STAFF_ID:
                    List<PlcInnerssoUser> plcInnerssoUsers = plcInnerssoUserMapper.selectByIsDeleted(CommonFlag.NO.getCodeIntValue().byteValue());
                    if(CollectionUtils.isNotEmpty(plcInnerssoUsers)){
                        List<DictDTO> dictDTOS = new ArrayList<>();
                        for (PlcInnerssoUser plcInnerssoUser: plcInnerssoUsers) {
                            DictDTO dictDTO = new DictDTO();
                            dictDTO.setCode(plcInnerssoUser.getUserName());
                            dictDTO.setName(plcInnerssoUser.getFullName());
                            dictDTO.setIsDefault(false);
                            dictDTOS.add(dictDTO);
                        }
                        enums.put(code, dictDTOS);
                    };
                    break;
                case SUSPECTED_DARK_INDUSTRY_LABEL:
                    if(CollectionUtils.isNotEmpty(suspiciousBlackMarkList)){
                        List<DictDTO> dictDTOS = new ArrayList<>();
                        for (String data : suspiciousBlackMarkList) {
                            DictDTO dictDTO = new DictDTO();
                            dictDTO.setCode(data);
                            dictDTO.setName(data);
                            dictDTO.setIsDefault(false);
                            dictDTOS.add(dictDTO);
                        }
                        enums.put(code, dictDTOS);
                    };
                    break;
                case HANDLE_TYPE:
                    if(CollectionUtils.isNotEmpty(handleWayList)){
                        List<DictDTO> dictDTOS = new ArrayList<>();
                        for (String handleWay : handleWayList) {
                            DictDTO dictDTO = new DictDTO();
                            dictDTO.setCode(handleWay);
                            dictDTO.setName(handleWay);
                            dictDTO.setIsDefault(false);
                            dictDTOS.add(dictDTO);
                        }
                        enums.put(code, dictDTOS);
                    };
                    break;
                case CLOSURE_TYPE:
                    if(CollectionUtils.isNotEmpty(closeTypeList)){
                        List<DictDTO> dictDTOS = new ArrayList<>();
                        for (String closeType : closeTypeList) {
                            DictDTO dictDTO = new DictDTO();
                            dictDTO.setCode(closeType);
                            dictDTO.setName(closeType);
                            dictDTO.setIsDefault(false);
                            dictDTOS.add(dictDTO);
                        }
                        enums.put(code, dictDTOS);
                    };
                break;
            }
        }
        // 返回
        WorkOrderEnumResp resp = new WorkOrderEnumResp();
        resp.setEnums(enums);
        return resp;
    }

    /**
     * 查询凭证
     * @param bpmNo bpmNo
     * @return List<CertificateVO>
     */
    public List<CertificateVO> queryCertificateList(String bpmNo) {
        PlcWorkOrder plcWorkOrder = plcWorkOrderMapper.selectByBpmNo(bpmNo);
        if(Objects.isNull(plcWorkOrder)){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未查询到工单号为:" + bpmNo + "相关信息！！");
        }
        return this.queryCertificateList(bpmNo, plcWorkOrder.getSource());
    }

    /**
     * 查询凭证
     *
     * @param bpmNo bpmNo
     * @return List<CertificateVO>
     */
    private List<CertificateVO> queryCertificateList(String bpmNo, String source) {
        List<CertificateVO> certificateVOList;
        //先获取对应工单
        PlcWorkOrder plcWorkOrder = plcWorkOrderMapper.selectByBpmNo(bpmNo);
        if (Objects.isNull(plcWorkOrder)) {
            log.error("queryCertificateList:未查询到工单号为:{}相关信息！！", bpmNo);
            return Collections.emptyList();
        }
        //投诉处理类型的新逻辑，要先看本地是否有凭证，没有再执行以前的逻辑
        if(WorkOrderType.COMPLAINT_DEAL.getCode().equals(plcWorkOrder.getOrderType())||WorkOrderType.COMPLAINT_FILE_UPLOAD.getCode().equals(plcWorkOrder.getOrderType())){
            //查询本地上传表
            List<PlcCollectionFileInfo> byUnionIdAndCategory = plcCollectionFileInfoMapper.findByUnionIdAndCategory(plcWorkOrder.getId(), FileCategoryEnum.WORK_ORDER_CERTIFICATES.getCode());
            if(CollectionUtils.isNotEmpty(byUnionIdAndCategory)){
                certificateVOList = byUnionIdAndCategory.stream().map(plcCollectionFileInfo -> {
                    CertificateVO certificateVO = new CertificateVO();
                    String fileName = plcCollectionFileInfo.getFileName();
                    certificateVO.setName(fileName);
                    // 获取文件类型
                    int index = fileName.lastIndexOf(".");
                    String substring = fileName.substring(index);
                    certificateVO.setMinetype(substring);
                    String bucketName = plcCollectionFileInfo.getBucketName();
                    String key = plcCollectionFileInfo.getFilePath();
                    try (InputStream inputStream = ossService.downloadFile(bucketName, key)) {
                        byte[] bytes = IOUtils.toByteArray(inputStream);
                        if (bytes != null) {
                            String base64 = Base64.getEncoder().encodeToString(bytes);
                            certificateVO.setBase64("data:image/" + substring + ";base64," + base64);
                            certificateVO.setFileIdEn(encryptService.encrypt(plcCollectionFileInfo.getId()));
                        }
                    } catch (Exception e) {
                        log.error("download file Error,bucketName:{},key:{}", bucketName, key, e);
                    }
                    return certificateVO;
                }).collect(Collectors.toList());
                return certificateVOList;
            }
        }

        if (WorkOrderSource.BPM.getCode().equals(source)) {
            // 从Bpm查
            HashMap<String, String> param = new HashMap<>();
            param.put("orderNo", bpmNo);
            param.put("processKey", "collect_circulat_workorder");
            String result;
            try {
                result = oaplusAwsbpmFeignClient.getString("shuhegroup.files.orderNo", param);
            } catch (Exception e) {
                log.error("error,bpmNo:{}", bpmNo, e);
                return Collections.emptyList();
            }
            certificateVOList = JSONArray.parseArray(result, CertificateVO.class);
            if (CollectionUtils.isEmpty(certificateVOList)) {
                return Collections.emptyList();
            }
            certificateVOList.forEach(certificateVO -> certificateVO.setBase64("data:image/" + certificateVO.getMinetype() + ";base64," + certificateVO.getBase64()));
            return certificateVOList;
        }
        // 从客服查
        List<CustomerAttachmentResp> customerAttachmentRespList;
        try {
            customerAttachmentRespList = customerSystemFeignClient.getAttachments(bpmNo);
        } catch (Exception e) {
            log.error("error,bpmNo:{}", bpmNo, e);
            return Collections.emptyList();
        }
        if (CollectionUtils.isEmpty(customerAttachmentRespList)) {
            return Collections.emptyList();
        }
        certificateVOList = customerAttachmentRespList.stream().map(customerAttachmentResp -> {
            CertificateVO certificateVO = new CertificateVO();
            String fileName = customerAttachmentResp.getFileName();
            certificateVO.setName(fileName);
            // 获取文件类型
            int index = fileName.lastIndexOf(".");
            String substring = fileName.substring(index);
            certificateVO.setMinetype(substring);
            String bucketName = customerAttachmentResp.getBucketName();
            String key = customerAttachmentResp.getFolderName() + "/" + fileName;
            try (InputStream inputStream = ossService.downloadFile(bucketName, key)) {
                byte[] bytes = IOUtils.toByteArray(inputStream);
                if (bytes != null) {
                    String base64 = Base64.getEncoder().encodeToString(bytes);
                    certificateVO.setBase64("data:image/" + substring + ";base64," + base64);
                }
            } catch (Exception e) {
                log.error("download file Error,bucketName:{},key:{}", bucketName, key, e);
            }
            return certificateVO;
        }).collect(Collectors.toList());
        return certificateVOList;
    }

    /**
     * 获取最新一条工单处理流水
     *
     * @param bpmNo 工单号
     * @return PlcWorkOrderHandleRecord
     */
    private PlcWorkOrderHandleRecord getLatestPlcWorkOrderHandleRecords(String bpmNo) {
        // 查询处理流水
        List<String> contactResults = Arrays.asList(WorkOrderHandleType.HANDLE_ORDER.getContractResult(),
                WorkOrderHandleType.REPLY_APPLY.getContractResult(),
                WorkOrderHandleType.CANCEL_WORKER_ORDER.getContractResult());
        String handleType = WorkOrderHandleType.HANDLE_ORDER.getCode();
        return workOrderRepository.selectLatestWorkOrderHandleRecord(bpmNo, handleType, contactResults);
    }

    /**
     * 老的获取最新一条工单处理流水，用于获取追加日志
     * @param bpmNo bpmNo
     * @return PlcWorkOrderHandleRecord
     */
    private PlcWorkOrderHandleRecord oldGetLatestPlcWorkOrderHandleRecords(String bpmNo) {
        // 查询处理流水
        Condition<PlcWorkOrderHandleRecord> plcWorkOrderHandleRecordCondition = new Condition<>(PlcWorkOrderHandleRecord.class);
        plcWorkOrderHandleRecordCondition.and().andEqual(PlcWorkOrderHandleRecord::getBpmNo, bpmNo)
                .andNotEqual(PlcWorkOrderHandleRecord::getHandleType, WorkOrderHandleType.EDIT_WORKER_ORDER);
        // 排序
        Hints<?> hints = new Hints<>().addSort("id", Direction.DESC);
        List<PlcWorkOrderHandleRecord> plcWorkOrderHandleRecordList;
        // 分页查询
        try (Page<PlcWorkOrderHandleRecord> ignored = PageHelper.startPage(1, 1)) {
            plcWorkOrderHandleRecordList = plcWorkOrderHandleRecordMapper.findAllByConditionHints(plcWorkOrderHandleRecordCondition, hints);
        } catch (Exception e) {
            log.error("error,bpmNo:{}", bpmNo, e);
            return null;
        }
        if (CollectionUtils.isEmpty(plcWorkOrderHandleRecordList)) {
            return null;
        }
        return plcWorkOrderHandleRecordList.get(0);
    }

    /**
     * 获取工单处理流水
     *
     * @param bpmNo 工单号
     * @return List<PlcWorkOrderHandleRecord>
     */
    private List<PlcWorkOrderHandleRecord> getPlcWorkOrderHandleRecords(String bpmNo) {
        // 查询处理流水
        Condition<PlcWorkOrderHandleRecord> plcWorkOrderHandleRecordCondition = new Condition<>(PlcWorkOrderHandleRecord.class);
        plcWorkOrderHandleRecordCondition.and().andEqual(PlcWorkOrderHandleRecord::getBpmNo, bpmNo)
                .andNotEqual(PlcWorkOrderHandleRecord::getHandleType, WorkOrderHandleType.EDIT_WORKER_ORDER);
        // 排序
        Hints<?> hints = new Hints<>().addSort("id", Direction.DESC);
        return plcWorkOrderHandleRecordMapper.findAllByConditionHints(plcWorkOrderHandleRecordCondition, hints);
    }

    /**
     * 根据Uid，查询案件简要信息
     *
     * @param uidList uidList
     * @return Map<String, CaseInfo>
     */
    private Map<String, CaseInfo> getCaseInfoSimpleMap(Set<String> uidList) {
        if (CollectionUtils.isEmpty(uidList)) {
            return new HashMap<>(0);
        }
        List<CaseInfo> caseInfoSimpleList = plcCaseInfoMapper.findSimpleByUidList(uidList);
        if (CollectionUtils.isEmpty(caseInfoSimpleList)) {
            return new HashMap<>(0);
        }
        return caseInfoSimpleList.stream().collect(Collectors.toMap(CaseInfo::getUid, caseInfo -> caseInfo, (k1, k2) -> k2));

    }

    /**
     * 根据userId查询，用户姓名
     *
     * @param userIdList 用户Id
     * @return Map<Long, String> 用户Id，用户姓名Map
     */
    private Map<Long, String> getUserIdAndRealNameMap(Set<Long> userIdList) {
        if (CollectionUtils.isEmpty(userIdList)) {
            return new HashMap<>(0);
        }
        List<PlcUser> plcUserList = plcUserMapper.findSimpleByIds(userIdList);
        if (CollectionUtils.isEmpty(plcUserList)) {
            return new HashMap<>(0);
        }
        return plcUserList.stream().collect(Collectors.toMap(PlcUser::getId, PlcUser::getRealName, (k1, k2) -> k2));
    }

    /**
     * 组装查询条件
     *
     * @param req req
     * @return Condition<PlcWorkOrder>
     */
    private Condition<PlcWorkOrder> generateQueryCondition(WorkOrderListReq req) {
        Condition<PlcWorkOrder> condition = new Condition<>(PlcWorkOrder.class);
        // 工单编号
        String bpmNo = req.getBpmNo();
        if (StringUtils.isNotBlank(bpmNo)) {
            condition.and().andLike(PlcWorkOrder::getBpmNo, "%" + bpmNo + "%");
        }
        // 客户uid
        String uid = req.getUid();
        if (StringUtils.isNotBlank(uid)) {
            condition.and().andEqual(PlcWorkOrder::getUid, uid);
        }
        // 客户手机号码
        String mobile = req.getMobile();
        if (StringUtils.isNotBlank(mobile)) {
            condition.and().andEqual(PlcWorkOrder::getMobile, mobile);
        }
        // 客户号
        String caseNumber = req.getCaseNumber();
        if (StringUtils.isNotBlank(caseNumber)) {
            condition.and().andEqual(PlcWorkOrder::getCustNo, caseNumber);
        }
        // 任务摘要
        String taskType = req.getTaskType();
        if (StringUtils.isNotBlank(taskType)) {
            condition.and().andEqual(PlcWorkOrder::getTaskType, taskType);
        }
        // 是否加急
        Integer isUrgent = req.getIsUrgent();
        if (null != isUrgent) {
            condition.and().andEqual(PlcWorkOrder::getIsUrgent, isUrgent);
        }
        // 工单起始时间
        Date orderBeginTime = req.getOrderBeginTime();
        if (Objects.nonNull(orderBeginTime)) {
            condition.and().andGreaterThan(PlcWorkOrder::getCreatedAt, orderBeginTime);
        }
        // 工单截止时间
        Date orderEndTime = req.getOrderEndTime();
        if (Objects.nonNull(orderEndTime)) {
            condition.and().andLessThan(PlcWorkOrder::getCreatedAt, orderEndTime);
        }
        // 工单处理时间
        Date handleBeginTime = req.getHandleBeginTime();
        if (null != handleBeginTime) {
            condition.and().andGreaterThan(PlcWorkOrder::getUpdatedAt, handleBeginTime);
        }
        // 工单处理时间
        Date handleEndTime = req.getHandleEndTime();
        if (null != handleEndTime) {
            condition.and().andLessThan(PlcWorkOrder::getUpdatedAt, handleEndTime);
        }
        if (null != handleBeginTime && null != handleEndTime) {
            Condition<PlcWorkOrderHandleRecord> workOrderHandleRecordCondition = new Condition<>(PlcWorkOrderHandleRecord.class);
            workOrderHandleRecordCondition.and().andGreaterThan(PlcWorkOrderHandleRecord::getCreatedAt, handleBeginTime)
                    .andLessThan(PlcWorkOrderHandleRecord::getCreatedAt, handleEndTime)
                    .andNotEqual(PlcWorkOrderHandleRecord::getHandleType, WorkOrderHandleType.EDIT_WORKER_ORDER);
            List<PlcWorkOrderHandleRecord> plcWorkOrderHandleRecordList = plcWorkOrderHandleRecordMapper.findAllByCondition(workOrderHandleRecordCondition);
            if (CollectionUtils.isEmpty(plcWorkOrderHandleRecordList)) {
                return null;
            }
            List<String> bpmNoList = plcWorkOrderHandleRecordList.stream().map(PlcWorkOrderHandleRecord::getBpmNo).distinct().collect(Collectors.toList());
            condition.and().andIn(PlcWorkOrder::getBpmNo, bpmNoList);
        }
        // 工单状态
        Integer orderStatus = req.getOrderStatus();
        if (null != orderStatus) {
            condition.and().andEqual(PlcWorkOrder::getOrderStatus, orderStatus);
        }
        // 审批状态
        String auditStatus = req.getAuditStatus();
        if (StringUtils.isNotBlank(auditStatus)) {
            condition.and().andEqual(PlcWorkOrder::getAuditStatus, auditStatus);
        }
        // 工单状态
        String orderType = req.getOrderType();
        if (StringUtils.isNotBlank(orderType)) {
            condition.and().andEqual(PlcWorkOrder::getOrderType, orderType);
        }
        List<String> orderTypes = req.getOrderTypes();
        if (CollectionUtils.isNotEmpty(orderTypes)) {
            condition.and().andIn(PlcWorkOrder::getOrderType, orderTypes);
        }
        // 处理人
        String handler = req.getHandler();
        if (StringUtils.isNotEmpty(handler)) {
            Long userId = plcUserMapper.findUserIdByRealName(handler);
            if (userId == null) {
                return null;
            }
            condition.and().andEqual(PlcWorkOrder::getOperatorId, userId);
        }
        // 数据权限
        CurrentUserReq currentUserReq = req.getCurrentUserReq();
//        List<Long> deptAllUserId = currentUserReq.getDeptAllUserId();
//        if (CollectionUtils.isNotEmpty(deptAllUserId)) {
//            condition.and().andIn(PlcWorkOrder::getOperatorId, deptAllUserId);
//        }
        //新数据权限
        Long userId = req.getCurrentUserReq().getUserId();
        String dataAuth = req.getCurrentUserReq().getDataAuth();
        List<Long> workOrderPermission = this.getWorkOrderPermission(userId, dataAuth);
        if (CollectionUtils.isNotEmpty(workOrderPermission)) {
            condition.and().andIn(PlcWorkOrder::getOperatorId, workOrderPermission);
        }
        return condition;
    }

    /**
     * 获取工单权限
     * @param currentUserId 当前操作人Id
     * @param dataAuth 数据权限
     * @return List<Long>
     */
    private List<Long> getWorkOrderPermission(Long currentUserId, String dataAuth) {
        //如果是本人直接返回userId
        if(DataAuthType.ALL.name().equals(dataAuth)){
            return null;
        }

        if (DataAuthType.SELF.name().equals(dataAuth)){
            return Collections.singletonList(currentUserId);
        }

        if (DataAuthType.DEPARTMENT.name().equals(dataAuth)){
            // 当前操作人
            List<DepartmentTreeVo> allDepartmentVoList = departmentService.getAllDepartmentVo(false);
            if (CollectionUtils.isEmpty(allDepartmentVoList)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.COMMON_BUSY_OPERATION_MSG);
            }
            // 查询当前操作用户
            PlcUser currentUser = plcUserMapper.findByPrimaryKey(currentUserId);
            // 当前操作人是否是管理员
            int isAdmin = currentUser.getIsAdmin() == null ? CommonFlag.NO.getCodeIntValue() : currentUser.getIsAdmin().intValue();
            // 获取当前操作可处理的所有机构Id
            Set<Long> deptIdByDataAuthList = departmentService.getCurrentAndSubDepartmentId(currentUser.getUserName(), currentUser.getDeptId(),
                    isAdmin, allDepartmentVoList);
            if (CollectionUtils.isEmpty(deptIdByDataAuthList)) {
                return Collections.singletonList(currentUserId);
            } else {
                return plcUserMapper.selectUserIdByDeptId(deptIdByDataAuthList);
            }
        }
        //如果都不是返回自己的userId
        return Collections.singletonList(currentUserId);
    }

    /**
     * 构建工单信息
     *
     * @param req      req
     * @param caseInfo 案件
     * @return PlcWorkOrder
     */
    private PlcWorkOrder assembleWorkOrder(WorkOrderCreateReq req, CaseInfo caseInfo) {
        // 转换
        PlcWorkOrder plcWorkOrder = workOrderConverter.toPlcWorkOrder(req);
        // 任务摘要
        plcWorkOrder.setTaskType(this.getTaskTypeCode(plcWorkOrder.getTaskType()));
        // 默认来源
        if (StringUtils.isBlank(plcWorkOrder.getSource())) {
            // BPM
            plcWorkOrder.setSource(WorkOrderSource.BPM.getCode());
        }
        // 默认工单类型
        String orderType = plcWorkOrder.getOrderType();
        if (StringUtils.isBlank(orderType)) {
            orderType = WorkOrderType.COLLECTION_TRANSFER.getCode();
            plcWorkOrder.setOrderType(orderType);
        }
        // 默认审核状态
        plcWorkOrder.setAuditStatus(WorkOrderAuditStatus.NULL.getCode());
        // 是否紧急
        String isUrgent = req.getIsUrgent();
        if (StringUtils.isNotBlank(isUrgent)) {
            plcWorkOrder.setIsUrgent(CommonFlag.getCodeIntValueByCodeStringValue(isUrgent));
        }
        // 工单提示频率
        Map<String, WorkOrderReminderDTO> aresWorkOrderReminder = configs.getAresWorkOrderReminder();
        WorkOrderReminderDTO workOrderReminderDTO = aresWorkOrderReminder.get(orderType);
        if (workOrderReminderDTO != null && workOrderReminderDTO.getInterval() != null) {
            plcWorkOrder.setReminderTime(DateUtils.addMinutes(new Date(), workOrderReminderDTO.getInterval()));
        }
        // 案件
        if (caseInfo != null) {
            plcWorkOrder.setCustNo(caseInfo.getCaseNumber());
        }
        return plcWorkOrder;
    }

    /**
     * 组装工单凭证内容
     *
     * @param req req
     * @return List<Long>
     */
    private List<Long> assembleWorkOrderCertificates(WorkOrderCreateReq req) {
        List<FileUrlInfo> certificates = req.getCertificates();
        if (CollectionUtils.isEmpty(certificates)) {
            return null;
        }
        return fileService.uploadFile(certificates, FileCategoryEnum.WORK_ORDER_CERTIFICATES.getCode());
    }

    /**
     * 批量保存OSS信息
     * @param req req
     * @return List<Long>
     */
    private List<Long> saveWorkOrderCertificates(List<Long> ids,WorkOrderCreateReq req){
        List<FileOssInfo> ossCertificates = req.getOssCertificates();
        if (CollectionUtils.isEmpty(ossCertificates)) {
            return ids;
        }
        List<Long> ossIds = fileService.saveOssInfo(ossCertificates, FileCategoryEnum.WORK_ORDER_CERTIFICATES.getCode());
        if(ids==null){
            ids= new ArrayList<>();
        }
        if(CollectionUtils.isNotEmpty(ossIds)){
            ids.addAll(ossIds);
        }
        return ids;
    }

    /**
     * 创建【投诉材料上传】工单
     *
     * @param plcWorkOrder 工单
     * @return PlcWorkOrder
     */
    private PlcWorkOrder assembleComplaintFileUploadWorkOrder(PlcWorkOrder plcWorkOrder) {
        // 创建【投诉材料上传】工单
        PlcWorkOrder complaintFileUpload = new PlcWorkOrder();
        complaintFileUpload.setBpmNo(plcWorkOrder.getBpmNo()+"_CLSC");
        complaintFileUpload.setUid(plcWorkOrder.getUid());
        complaintFileUpload.setName(plcWorkOrder.getName());
        complaintFileUpload.setCustNo(plcWorkOrder.getCustNo());
        complaintFileUpload.setMobile(plcWorkOrder.getMobile());
        complaintFileUpload.setTaskType(WorkOrderTaskType.CUSTOMER_COMPLAINT.name());
        complaintFileUpload.setOrderType(WorkOrderType.COMPLAINT_FILE_UPLOAD.getCode());
        complaintFileUpload.setContactTime(plcWorkOrder.getContactTime());
        complaintFileUpload.setContactMobile(plcWorkOrder.getContactMobile());
        complaintFileUpload.setContactRelation(plcWorkOrder.getContactRelation());
        // 默认审核状态
        complaintFileUpload.setAuditStatus(WorkOrderAuditStatus.NULL.getCode());
        complaintFileUpload.setProblemDescription(plcWorkOrder.getProblemDescription());
        complaintFileUpload.setCreatedBy(plcWorkOrder.getCreatedBy());
        complaintFileUpload.setSource(plcWorkOrder.getSource());
        // 工单提示频率
        Map<String, WorkOrderReminderDTO> aresWorkOrderReminder = configs.getAresWorkOrderReminder();
        WorkOrderReminderDTO workOrderReminderDTO = aresWorkOrderReminder.get(complaintFileUpload.getOrderType());
        if (workOrderReminderDTO != null && workOrderReminderDTO.getInterval() != null) {
            complaintFileUpload.setReminderTime(DateUtils.addMinutes(new Date(), workOrderReminderDTO.getInterval()));
        }
        return complaintFileUpload;
    }

    /**
     * 获取停催号码展示
     *
     * @param personalContacts personalContacts
     * @param stopMobile       stopMobile
     * @return String
     */
    private String assembleStopMobile(List<PersonalContact> personalContacts, String stopMobile) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(PrivacyUtil.encryptMobile(stopMobile));
        // 形如：stopMobile
        if (StringUtils.isBlank(stopMobile)) {
            return stringBuilder.toString();
        }
        if (CollectionUtils.isEmpty(personalContacts)) {
            return stringBuilder.toString();
        }
        // 获取停催号码对应的联系人
        List<PersonalContact> personalContactList = personalContacts.stream()
                .filter(personalContact -> stopMobile.equals(personalContact.getContValue()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(personalContacts)) {
            return stringBuilder.toString();
        }
        // 形如：stopMobile（ContactRelation，ContactRelation）
        stringBuilder.append("(");
        for (int i = 0; i < personalContactList.size(); i++) {
            stringBuilder.append(personalContactList.get(i).getContactRelation());
            if (i < personalContacts.size() - 1) {
                stringBuilder.append(",");
            }
        }
        stringBuilder.append(")");
        return stringBuilder.toString();
    }

    /**
     * 组装工单处理流水
     *
     * @param plcWorkOrderHandleRecordList 工单处理流水
     * @return List<WorkOrderHandleRecordVO> 工单处理流水
     */
    private List<WorkOrderHandleRecordVO> assembleWorkOrderHandleRecordVO(List<PlcWorkOrderHandleRecord> plcWorkOrderHandleRecordList) {
        //如果第一条是追加日志，需要添加新字段
        boolean isView;
        if(WorkOrderHandleType.ADD_LOG.getCode().equals( plcWorkOrderHandleRecordList.get(0).getHandleType())){
            isView = true;
        } else {
            isView = false;
        }

        return plcWorkOrderHandleRecordList.stream().map(plcWorkOrderHandleRecord -> {
            WorkOrderHandleRecordVO workOrderHandleRecordVO = workOrderConverter.handleRecord2WorkOrderHandleRecordVO(plcWorkOrderHandleRecord);
            workOrderHandleRecordVO.setIsView(isView);
            // 脱敏
            workOrderHandleRecordVO.setContactMobile(PrivacyUtil.encryptMobile(workOrderHandleRecordVO.getContactMobile()));
            workOrderHandleRecordVO.setRemark(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(workOrderHandleRecordVO.getRemark()));
            // 操作人展示逻辑
            String handleType = plcWorkOrderHandleRecord.getHandleType();
            Long operatorId = plcWorkOrderHandleRecord.getOperatorId();
            ArrayList<String> urgeList = Lists.newArrayList(WorkOrderHandleType.URGE_WORKER_ORDER.name(), WorkOrderHandleType.ADD_LOG.name());
            if (urgeList.contains(handleType)) {
                // 工单催办
                workOrderHandleRecordVO.setOperatorName(plcWorkOrderHandleRecord.getUrgeName());
            } else if(Objects.nonNull(operatorId) && 0L == operatorId){
                workOrderHandleRecordVO.setOperatorName(Constants.SYSTEM_STR);
            } else {
                String realName = plcUserMapper.queryRealNameByUserId(operatorId);
                workOrderHandleRecordVO.setOperatorName(realName);
            }
            //重新处理handle_result
            ArrayList<String> remarkList = Lists.newArrayList(WorkOrderHandleType.URGE_WORKER_ORDER.name(), WorkOrderHandleType.ADD_LOG.name(), WorkOrderHandleType.TURN_TO_SEND.getCode());
            if(remarkList.contains(handleType)){
                workOrderHandleRecordVO.setHandleResult(plcWorkOrderHandleRecord.getRemark());
            }
            if(WorkOrderHandleType.AUTO_EXPIRE.getCode().equals(handleType)){
                workOrderHandleRecordVO.setHandleResult("工单在规定时间内未处理完成，自动过期！");
            }
            PlcWorkOrder plcWorkOrder = plcWorkOrderMapper.selectByBpmNo(plcWorkOrderHandleRecord.getBpmNo());
            String orderType = plcWorkOrder.getOrderType();
            //转办催收和投诉安抚的历史数据展示时，若handle_result为空，则取remark
            if(WorkOrderType.COLLECTION_TRANSFER.getCode().equals(orderType) || WorkOrderType.COMPLAINT_APPEASEMENT.getCode().equals(orderType)){
                if(StringUtils.isEmpty(workOrderHandleRecordVO.getHandleResult())){
                    workOrderHandleRecordVO.setHandleResult(plcWorkOrderHandleRecord.getRemark());
                }
            }
            // 是否展示录音
            workOrderHandleRecordVO.setIsPlay(Boolean.FALSE);
            // 展示录音
            String callId = plcWorkOrderHandleRecord.getCallId();
            if (StringUtils.isNotBlank(callId)) {
                // 查询话务流水
                PlcCallRecord plcCallRecord = plcCallRecordMapper.selectByCallId(callId);
                if (plcCallRecord != null) {
                    workOrderHandleRecordVO.setIsPlay(StringUtils.isNotBlank(plcCallRecord.getRecordFileUrl()));
                    workOrderHandleRecordVO.setCallRecordId(plcCallRecord.getId());
                }
            }
            //是否展示下载按钮
            workOrderHandleRecordVO.setIsDownload(Boolean.FALSE);
            //去查询是否有下载文件
            PlcCollectionFileInfo plcCollectionFileInfo = plcCollectionFileInfoMapper.findOneByUnionIdAndCategory(plcWorkOrderHandleRecord.getId(), FileCategoryEnum.WORK_ORDER_HANDLE_RECORD.getCode());
            if (plcCollectionFileInfo != null && StringUtils.isNotEmpty(plcCollectionFileInfo.getFilePath())) {

                String fileIdEn = null;
                try {
                    String commonAesKey = configs.getCommonAesKey();
                    fileIdEn = EncryptUtil.encryptAndBase64Encode(EncryptArithmetic.AES, String.valueOf(plcCollectionFileInfo.getId()), commonAesKey);
                } catch (Exception e) {
                    log.warn("下载文件id加密失败！id:{}", plcCollectionFileInfo.getId());
                }
                if(StringUtils.isNotEmpty(fileIdEn)){
                    workOrderHandleRecordVO.setDownloadFileId(fileIdEn);
                    workOrderHandleRecordVO.setIsDownload(Boolean.TRUE);
                }
            }

            return workOrderHandleRecordVO;
        }).collect(Collectors.toList());
    }

    /**
     * 获取任务摘要
     *
     * @param taskType 任务摘要
     * @return String
     */
    private String getTaskTypeDesc(String taskType) {
        List<DictDTO> taskTypeList = configs.getWorkOrderTaskType();
        if (CollectionUtils.isEmpty(taskTypeList)) {
            return StringUtils.EMPTY;
        }
        Map<String, String> taskTypeMap = taskTypeList.stream().collect(Collectors.toMap(DictDTO::getCode, DictDTO::getName, (k1, k2) -> k2));
        return taskTypeMap.get(taskType);
    }

    /**
     * 获取任务摘要Code
     *
     * @param taskTypeDesc 任务摘要描述
     * @return String
     */
    private String getTaskTypeCode(String taskTypeDesc) {
        List<DictDTO> taskTypeList = configs.getWorkOrderTaskType();
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(taskTypeList)) {
            return StringUtils.EMPTY;
        }
        Map<String, String> taskTypeMap = taskTypeList.stream().collect(Collectors.toMap(DictDTO::getName, DictDTO::getCode, (k1, k2) -> k2));
        return taskTypeMap.get(taskTypeDesc);
    }

    /**
     * 工单作废
     *
     * @param req       请求参数
     * @param userModel userModel
     * @return CommonResult
     */
    @Transactional(rollbackFor = Exception.class)
    public CommonResult<?> orderCancel(WorkOrderCancelReq req, UserModel userModel) {
        //先根据bpmNo获取工单信息
        PlcWorkOrder plcWorkOrder = plcWorkOrderMapper.selectByBpmNo(req.getBpmNo());
        if(Objects.isNull(plcWorkOrder)){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.WORK_ORDER_NULL_ERROR_MSG);
        }
        //然后判断工单是否是【待分配】【待处理】
        if(!WorkOrderStatus.UNASSIGNED.getCode().equals(plcWorkOrder.getOrderStatus()) && !WorkOrderStatus.INIT.getCode().equals(plcWorkOrder.getOrderStatus())){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.WORK_ORDER_ERROR_ORDER_STATUS_MSG);
        }
        Long userId = userModel.getUserId();
        Date now = new Date();
        //先记录工单操作表
        PlcWorkOrderHandleRecord record = new PlcWorkOrderHandleRecord();
        record.setBpmNo(req.getBpmNo());
        record.setOperatorId(userId);
        record.setHandleType(WorkOrderHandleType.CANCEL_WORKER_ORDER.getCode());
        record.setContactResult("工单作废");
        record.setCreatedBy(userId);
        record.setUpdatedBy(userId);
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        plcWorkOrderHandleRecordMapper.saveByHints(record, new Hints<>().ignoreNullValue(true));
        //更新工单状态为已作废
        PlcWorkOrder newData = new PlcWorkOrder();
        newData.setId(plcWorkOrder.getId());
        newData.setOrderStatus(WorkOrderStatus.CANCEL.getCode());
        newData.setUpdatedAt(now);
        newData.setUpdatedBy(userModel.getUserId().toString());
        int res = plcWorkOrderMapper.updateByPrimaryKey(newData);
        if(res != 1){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.WORK_ORDER_ERROR_UPDATE_MSG);
        }
        return new CommonResult<>(true, 200, "作废成功");
    }

    /**
     * 查询工单转单用户列表
     * @param req req
     * @return PageResponse<TransferUserQueryResp>
     */
    public PageResponse<TransferUserQueryResp> workOrderTransferUserList(TransferUserQueryReq req) {
        //新增逻辑，工单类型必须存在
        String workOrderType = req.getWorkOrderType();
        if(StringUtils.isEmpty(workOrderType)){
            throw new CjjClientException(ErrorResponseConstant.WORKER_ORDER_TYPE_IS_NULL_CODE, ErrorResponseConstant.WORKER_ORDER_TYPE_IS_NULL_MSG);
        }
        //新逻辑，只能查询跟工单类型相关的资源
        Long id = workOrderAllocationService.getResourceIdByOrderType(workOrderType);
        if(Objects.isNull(id)){
            log.warn("method:workOrderTransferUserList no resourceMapping,workOrderType:{}", workOrderType);
            throw new CjjClientException(ErrorResponseConstant.WORKER_ORDER_TYPE_IS_NULL_CODE, ErrorResponseConstant.WORKER_ORDER_TYPE_IS_NULL_MSG);
        }
        PageResponse<TransferUserQueryResp> pageResponse;
        List<PlcUser> plcUserList;
        Pair<Condition<PlcUser>, Boolean> conditionBooleanPair = this.generateQueryConditionForWorkOrderUserList(req, id);
        Condition<PlcUser> plcUserCondition = conditionBooleanPair.getLeft();
        //右侧为空，说明无权限
        if(!conditionBooleanPair.getRight()){
            return PageResponse.empty();
        }
        // 分页查询
        try (Page<PlcUser> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            Hints<?> sortHints = new Hints<>().addSort("id", Direction.ASC);
            plcUserList = plcUserMapper.findAllByConditionHints(plcUserCondition, sortHints);
            if(CollectionUtils.isEmpty(plcUserList)){
                log.info("method:workOrderTransferUserList no plcUserList,req:{}", req);
                return PageResponse.empty();
            }
            pageResponse = PageResponse.of(page.getTotal(), page.getPages());
        } catch (Exception e) {
            log.error("error,req:{}", req, e);
            return PageResponse.empty();
        }
        List<TransferUserQueryResp> transferUsers = new ArrayList<>();
        //提前把组织信息查询出来
        Map<Long, String> namesByIds = departmentService.queryNamesByIds(plcUserList.stream().map(PlcUser::getDeptId).collect(Collectors.toList()));
        plcUserList.forEach(user -> {
            TransferUserQueryResp queryTransferUserResponse = new TransferUserQueryResp();
            BeanUtils.copyProperties(user, queryTransferUserResponse);
            queryTransferUserResponse.setDeptName(namesByIds.get(user.getDeptId()));
            //获取人员的全部角色
            List<PlcRole> plcRoleList = roleRepository.selectSimpleByUserId(user.getId());
            if (Objects.nonNull(plcRoleList)) {
                List<String> roles = plcRoleList.stream().map(PlcRole::getRoleName).collect(Collectors.toList());
                String roleName = Joiner.on(",").join(roles);
                queryTransferUserResponse.setRoleName(roleName);
            }
            transferUsers.add(queryTransferUserResponse);
        });
        pageResponse.setContent(transferUsers);
        return pageResponse;
    }

    /**
     * 工单转单
     * @param req req
     * @return CommonResult<?>
     */
    public CommonResult<?> workOrderTransfer(WorkOrderTransferReq req) {
        Condition<PlcWorkOrder> objectCondition = new Condition<>(PlcWorkOrder.class);
        objectCondition.and().andIn(PlcWorkOrder::getBpmNo, req.getBpmNos());
        List<PlcWorkOrder> workOrders = plcWorkOrderMapper.findAllByCondition(objectCondition);
        BaseUserModel userModel = req.getBaseUserModel();
        //校验是否有权限
//        if(!checkAuth(workOrders, userModel)){
//            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您暂无权限处理！");
//        }
        List<PlcWorkOrder> collect = workOrders.stream().filter(v -> {
            //3-已过期,4-已完成,5-已踢退,6-已作废状态不可进行转派/批量转派操作
            if (StringUtils.equalsAny(v.getOrderStatus().toString(), "3", "4", "5", "6", "7")) {
                return true;
            } else {
                return false;
            }
        }).collect(Collectors.toList());
        if (!org.springframework.util.CollectionUtils.isEmpty(collect)) {
            throw new CjjClientException(ErrorResponseConstant.WORKER_ORDER_TRANSFER_ERROR_CODE, ErrorResponseConstant.WORKER_ORDER_TRANSFER_ERROR_MSG);
        }

        //检查工单是否是唯一类型
        Set<String> orderTypes = workOrders.stream().map(PlcWorkOrder::getOrderType).collect(Collectors.toSet());
        if(CollectionUtils.isEmpty(orderTypes) || orderTypes.size() > 1){
            throw new CjjClientException(ErrorResponseConstant.WORKER_ORDER_TYPE_DIFF_ERROR_CODE, ErrorResponseConstant.WORKER_ORDER_TYPE_DIFF_ERROR_MSG);
        }

        //查询转派用户
        String userName = req.getUserName();
        if(StringUtils.isEmpty(userName) && StringUtils.isEmpty(req.getTransferToComplaint())){
            throw new CjjClientException(422, "未查询到该用户");
        }

        PlcUser user = plcUserMapper.findByUserName(userName);
        //判断被转派的人员是否有对应工单类型的权限
        ArrayList<PlcWorkOrderHandleRecord> workOrderHandleRecords = new ArrayList<>();
        if(Objects.nonNull(user)){
            List<Long> resIds = new ArrayList<>();
            orderTypes.forEach(workOrderType -> {
                resIds.add(workOrderAllocationService.getResourceIdByOrderType(workOrderType));
            });
            if(CollectionUtils.isEmpty(resIds)){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您暂无权限处理！");
            }
            //获取所有用户对应的角色
            List<Long> roleIds = plcUserMapper.findAllRoleIdByUserId(user.getId());
            if(CollectionUtils.isEmpty(roleIds)){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您暂无权限处理！");
            }
            //判断用户是否有对应工单类型的权限
            List<Long> longs = plcResourceMapper.queryByRoleIdsAndResourceIds(resIds, roleIds);
            if(CollectionUtils.isEmpty(longs)){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您暂无权限处理！");
            }
            Map<String, Long> orderTransfer = configs.getAresWorkOrderTransfer();
            String groupType = getGroupType(orderTransfer, longs);
            workOrders.forEach(v -> {
                PlcUser plcUser = plcUserMapper.findById(Objects.nonNull(v.getOperatorId()) ? v.getOperatorId() : -1L);
                String oldOperatorName = Objects.nonNull(plcUser) ? plcUser.getRealName() : "";
                v.setOperatorId(user.getId());
                v.setGroupType(groupType);
                v.setOrderStatus(v.getOrderStatus() == 0 ? 1 : v.getOrderStatus());
                PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = buildWorkOrderHandleRecord(v, userModel.getUserId(), oldOperatorName, req.getRemark());
                workOrderHandleRecords.add(plcWorkOrderHandleRecord);
            });
            plcWorkOrderMapper.batchUpdateByOrderTransfer(workOrders);
            plcWorkOrderHandleRecordMapper.batchInsert(workOrderHandleRecords);
        } else if(StringUtils.isNotEmpty(req.getTransferToComplaint())) {
            //说明是转派至投诉处理专员的按钮触发的
            //但是催收转办和投诉安抚不能使用这个功能
            String orderType = workOrders.get(0).getOrderType();
            ArrayList<String> orderTypeList = Lists.newArrayList(WorkOrderType.COMPLAINT_APPEASEMENT.getCode(), WorkOrderType.COLLECTION_TRANSFER.getCode());
            if(orderTypeList.contains(orderType)){
                throw new CjjClientException(ErrorResponseConstant.WORKER_ORDER_TYPE_ERROR_CODE, ErrorResponseConstant.WORKER_ORDER_TYPE_ERROR_MSG);
            }
            //获取对应资源的用户列表
            Long resId = workOrderAllocationService.getResourceIdByOrderType(orderType);
            if(Objects.isNull(resId)){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您暂无权限处理！");
            }
            List<Long> userIds = plcUserMapper.findByUserResourceId(resId);
            if(CollectionUtils.isEmpty(userIds)){
                throw new CjjClientException(ErrorResponseConstant.WORKER_ORDER_TYPE_NO_PERSON_ERROR_CODE, ErrorResponseConstant.WORKER_ORDER_TYPE_NO_PERSON_ERROR_MSG);
            }
            userIds = userIds.stream().distinct().collect(Collectors.toList());
            userIds = plcUserMapper.findByUserIdAndUserType(userIds, UserType.personnelType34.getCode());
            if(CollectionUtils.isEmpty(userIds)){
                log.warn("没有投诉组人员，userIds：{}", userIds);
                throw new CjjClientException(ErrorResponseConstant.WORKER_ORDER_TYPE_NO_PERSON_ERROR_CODE, ErrorResponseConstant.WORKER_ORDER_TYPE_NO_PERSON_ERROR_MSG);
            }
            //开始分配工单
            for (PlcWorkOrder workOrder : workOrders) {
                PlcUser plcUser = plcUserMapper.findById(Objects.nonNull(workOrder.getOperatorId()) ? workOrder.getOperatorId() : -1L);
                String oldOperatorName = Objects.nonNull(plcUser) ? plcUser.getRealName() : "";
                boolean res = workOrderAllocationService.distributeWorkOrderForComplaintDeal(workOrder, userIds);
                if(res){
                    PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = buildWorkOrderHandleRecord(workOrder, userModel.getUserId(), oldOperatorName, req.getRemark());
                    workOrderHandleRecords.add(plcWorkOrderHandleRecord);
                }
            }
            if(CollectionUtils.isEmpty(workOrderHandleRecords)){
                throw new CjjClientException(ErrorResponseConstant.WORKER_ORDER_TYPE_NO_PERSON_ERROR_CODE, ErrorResponseConstant.WORKER_ORDER_TYPE_NO_PERSON_ERROR_MSG);
            }
            plcWorkOrderMapper.batchUpdateByOrderTransfer(workOrders);
            plcWorkOrderHandleRecordMapper.batchInsert(workOrderHandleRecords);
        } else {
            throw new CjjClientException(422, "未查询到该用户");
        }
        return new CommonResult<>(true, 200, "工单转单成功");
    }

    /**
     * 构建工单操作记录
     * @param plcWorkOrder      plcWorkOrder
     * @param userId            userId
     * @param oldOperatorName   oldOperatorName
     * @param remark            remark
     * @return
     */
    private PlcWorkOrderHandleRecord buildWorkOrderHandleRecord(PlcWorkOrder plcWorkOrder, Long userId, String oldOperatorName, String remark) {
        PlcUser plcUser = plcUserMapper.findById(Objects.nonNull(plcWorkOrder.getOperatorId()) ? plcWorkOrder.getOperatorId() : -1L);
        String operatorName = Objects.nonNull(plcUser) ? plcUser.getRealName() : "";
        Date now = new Date();
        PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = new PlcWorkOrderHandleRecord();
        plcWorkOrderHandleRecord.setBpmNo(plcWorkOrder.getBpmNo());
        plcWorkOrderHandleRecord.setApplyNo(null);
        plcWorkOrderHandleRecord.setOperatorId(userId);
        plcWorkOrderHandleRecord.setCreatedBy(userId);
        plcWorkOrderHandleRecord.setUpdatedBy(userId);
        plcWorkOrderHandleRecord.setHandleType(WorkOrderHandleType.TURN_TO_SEND.getCode());
        plcWorkOrderHandleRecord.setHandleResult("");
        plcWorkOrderHandleRecord.setContactResult("转派");
        plcWorkOrderHandleRecord.setContactMobile("");
        plcWorkOrderHandleRecord.setRemark("转派前处理人：" + oldOperatorName + ", 转派后处理人：" + operatorName + "，转派原因：" + remark);
        plcWorkOrderHandleRecord.setCreatedAt(now);
        plcWorkOrderHandleRecord.setUpdatedAt(now);
        return plcWorkOrderHandleRecord;
    }

    /**
     * 获取工单转单组别
     * @param orderTransfer orderTransfer
     * @param resIds resIds
     * @return String
     */
    private String getGroupType(Map<String, Long> orderTransfer, List<Long> resIds) {
        for (Map.Entry<String, Long> entry : orderTransfer.entrySet()) {
            if (resIds.contains(entry.getValue())) {
                return entry.getKey();
            }
        }
        return "D";
    }

    /**
     * generateQueryConditionForWorkOrderUserList
     * @param req req
     * @param sourceId sourceId
     * @return Pair<Condition<PlcUser>, Boolean>
     */
    private Pair<Condition<PlcUser>, Boolean> generateQueryConditionForWorkOrderUserList(TransferUserQueryReq req, Long sourceId) {
        Condition<PlcUser> condition = new Condition<>(PlcUser.class);
        String name = req.getName();
        if(StringUtils.isNotEmpty(name)){
            condition.and().andLike(PlcUser::getRealName, "%" + name + "%");
        }
        String userName = req.getUserName();
        if(StringUtils.isNotEmpty(userName)){
            condition.and().andLike(PlcUser::getUserName, "%" + userName + "%");
        }
        Long deptId = req.getDeptId();
        if(Objects.nonNull(deptId)){
            condition.and().andEqual(PlcUser::getDeptId, deptId);
        }
        String employeeNumber = req.getEmployeeNumber();
        if(StringUtils.isNotEmpty(employeeNumber)){
            condition.and().andLike(PlcUser::getEmployeeNumber, "%" + employeeNumber + "%");
        }
        String userType = req.getUserType();
        if(StringUtils.isNotEmpty(userType)){
            condition.and().andEqual(PlcUser::getUserType, userType);
        }

        //根据sourceId和req中的roleId换取user表的id
        HashSet<Long> idSet = new HashSet<>();
        Long roleId = req.getRoleId();
        if(Objects.nonNull(roleId)){
            List<Long> userIdList = plcUserMapper.findByUserResourceIdAndRoleId(sourceId, roleId);
            if(CollectionUtils.isNotEmpty(userIdList)){
                idSet.addAll(userIdList);
            }
        } else {
            List<Long> userIdList = plcUserMapper.findByUserResourceId(sourceId);
            idSet.addAll(userIdList);
        }
        if(CollectionUtils.isNotEmpty(idSet)){
            condition.and().andIn(PlcUser::getId, idSet);
        }
        return Pair.of(condition, CollectionUtils.isNotEmpty(idSet));
    }

    /**
     * 创建质检单
     *
     * @param plcWorkOrder plcWorkOrder
     */
    public void tryQualityCreate(PlcWorkOrder plcWorkOrder) {
        String bpmNo = plcWorkOrder.getBpmNo();
        try {
            // 非投诉处理不需要创建
            if (!WorkOrderType.COMPLAINT_DEAL.getCode().equals(plcWorkOrder.getOrderType())) {
                log.debug("not create quality,orderType is not COMPLAINT_DEAL,bpmNo:{}", bpmNo);
                return;
            }
            Integer orderStatus = plcWorkOrder.getOrderStatus();
            // 是否完成
            if (!WorkOrderStatus.DONE.getCode().equals(orderStatus)) {
                log.warn("work order not the end,cannot send result,bpmNo:{}", bpmNo);
                return;
            }
            this.qualityCreate(plcWorkOrder);
        } catch (CjjClientException e) {
            log.warn("create quality check error,bpmNo:{}", bpmNo, e);
        } catch (Exception e) {
            log.error("create quality error,bpmNo:{}", bpmNo, e);
        }
    }

    /**
     * 创建质检单
     *
     * @param req req
     */
    public void qualityCreate(WorkOrderQualityCreateReq req) {
        // 单个
        String bpmNo = req.getBpmNo();
        if (StringUtils.isNotBlank(bpmNo)) {
            this.qualityCreate(bpmNo);
        }
        // 批量
        List<String> bpmNos = req.getBpmNos();
        if (CollectionUtils.isNotEmpty(bpmNos)) {
            bpmNos.forEach(item -> {
                try {
                    this.qualityCreate(item);
                } catch (CjjClientException e) {
                    log.warn("quality create check error,bpmNo:{}", item, e);
                } catch (Exception e) {
                    log.error("quality create error,bpmNo:{}", item, e);
                }
            });
        }
    }

    /**
     * 创建质检单
     *
     * @param bpmNo bpmNo
     * @return CommonResult<?>
     */
    public CommonResult<?> qualityCreate(String bpmNo) {
        if(StringUtils.isEmpty(bpmNo)){
            throw new CjjClientException(100101, "未查询到工单号为:" + bpmNo + "相关信息！！");
        }
        //先根据查询获取到bpmNo对应的工单信息
        PlcWorkOrder plcWorkOrder = plcWorkOrderMapper.selectByBpmNo(bpmNo);
        if(Objects.isNull(plcWorkOrder)){
            throw new CjjClientException(100101, "未查询到工单号为:" + bpmNo + "相关信息！！");
        }
        return this.qualityCreate(plcWorkOrder);
    }

    /**
     * 创建质检单
     *
     * @param plcWorkOrder plcWorkOrder
     * @return CommonResult<?>
     */
    private CommonResult<?> qualityCreate(PlcWorkOrder plcWorkOrder) {
        String bpmNo = plcWorkOrder.getBpmNo();
        if(!WorkOrderType.COMPLAINT_DEAL.getCode().equals(plcWorkOrder.getOrderType())){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "工单类型错误，只有投诉处理才能创建质检单！");
        }
        //加锁，然后构建质检单
        String redisKey = RedisLockKey.QUALITY_CREATE.getCode() + bpmNo;
        boolean isLock = distributedLock.tryLock(redisKey);
        if(isLock){
            try {
                //查询质检单需要的字段
                PlcWorkOrderComplaintDeal plcWorkOrderComplaintDeal = plcWorkOrderComplaintDealMapper.selectByWorkOrderId(plcWorkOrder.getId());
                if(Objects.isNull(plcWorkOrderComplaintDeal)){
                    throw new CjjClientException(100101, "未查询到工单号为:" + bpmNo + "的工单对应的质检单信息！！");
                }
                //plcWorkOrderComplaintDeal是否已经创建过质检单
                String qualityCreateFlag = plcWorkOrderComplaintDeal.getQualityCreateFlag();
                if(CommonFlag.YES.getCodeStringValue().equals(qualityCreateFlag)){
                    log.info("该工单对应的质检单已经创建过，无需重复创建！！bpmNo：{}", bpmNo);
                    throw new CjjClientException(100101, "该工单对应的质检单已经创建过，无需重复创建！！bpmNo：" + bpmNo);
                }
                //然后对质检单的必填项进行校验
                String uid = plcWorkOrder.getUid();
                String problemDescription = plcWorkOrder.getProblemDescription();
                String channelType = plcWorkOrderComplaintDeal.getChannelType();
                String complaintType = plcWorkOrderComplaintDeal.getComplaintType();
                if(StringUtils.isAnyEmpty(uid, problemDescription, channelType, complaintType)){
                    throw new CjjClientException(100101, "工单号为:" + bpmNo + "的工单对应的质检单信息不全，请检查！！");
                }
                //组装
                Map<String, Object> map = buildQualityCreateEvent(plcWorkOrder, plcWorkOrderComplaintDeal);

                EventMessage eventMessage = new EventMessage();
                eventMessage.setEventCode(configs.getQualityCreateEventCode());
                eventMessage.setEventTime(System.currentTimeMillis());
                eventMessage.setEventSubjectId(bpmNo);
                eventMessage.setMessage(new JSONObject(map));
                eventProducer.send(eventMessage);
                //修改状态
                PlcWorkOrderComplaintDeal newData = new PlcWorkOrderComplaintDeal();
                newData.setId(plcWorkOrderComplaintDeal.getId());
                newData.setQualityCreateFlag(CommonFlag.YES.getCodeStringValue());
                plcWorkOrderComplaintDealMapper.updateByPrimaryKeySelective(newData);
                return new CommonResult<>(200, "创建质检单成功");
            } catch (Exception e){
                log.warn("创建质检单异常：{}", e.getMessage(), e);
                throw new CjjClientException(100101, "创建质检单失败");
            } finally {
                distributedLock.unlock(redisKey);
            }
        } else {
            throw new CjjClientException(100101, "工单号为:" + bpmNo + "的工单正在创建质检单，请稍后再试！！");
        }
    }

    /**
     * buildQualityCreateEvent
     * @param plcWorkOrder plcWorkOrder
     * @param plcWorkOrderComplaintDeal plcWorkOrderComplaintDeal
     * @return QualityCreateEvent
     */
    private Map<String, Object> buildQualityCreateEvent(PlcWorkOrder plcWorkOrder, PlcWorkOrderComplaintDeal plcWorkOrderComplaintDeal) {
        Map<String, Object> event = new HashMap<>();
        String liableStaffId = plcWorkOrderComplaintDeal.getLiableStaffId();
        String bpmNo = plcWorkOrder.getBpmNo();
        event.put("uid", plcWorkOrder.getUid());
        event.put("liable_staff_Id", liableStaffId);
        event.put("problem_description", plcWorkOrder.getProblemDescription());
        event.put("cus_no", plcWorkOrder.getCustNo());
        event.put("cus_name", plcWorkOrder.getName());
        event.put("channel_type", plcWorkOrderComplaintDeal.getChannelType());
        event.put("work_order_list", bpmNo);
        event.put("complaint_type", plcWorkOrderComplaintDeal.getComplaintType());
        //催收阶段为内催时 plc_work_order_complaint_deal.liable_staff_id责任人通过plc_innersso_user.user_name所在城市
        if(WorkOrderCaseAttributionType.D.getValue().equals(plcWorkOrderComplaintDeal.getCollectionStage())){
            event.put("work_place", plcUserMapper.selectMarketByInnerUserStaffId(liableStaffId));
        }
        event.put("collection_stage", plcWorkOrderComplaintDeal.getCollectionStage());
        event.put("agency_name", plcWorkOrderComplaintDeal.getDeptName());
        if(Objects.nonNull(plcWorkOrderComplaintDeal.getComplaintAttributionDate())){
            cn.caijiajia.aresplus.application.utils.DateUtils.format(plcWorkOrderComplaintDeal.getComplaintAttributionDate());
            event.put("complaint_attribution_date", cn.caijiajia.aresplus.application.utils.DateUtils.format(plcWorkOrderComplaintDeal.getComplaintAttributionDate()));
        }
        event.put("suspected_dark_industry_label", plcWorkOrderComplaintDeal.getDarkIndustryMark());
        event.put("closure_type", plcWorkOrderComplaintDeal.getClosureType());
        event.put("handle_type", plcWorkOrderComplaintDeal.getDealType());
        //取最新的工单流水
        PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = workOrderRepository.selectLatestWorkOrderHandleRecordByHandleOrder(bpmNo);
        if(Objects.nonNull(plcWorkOrderHandleRecord)){
            event.put("handle_view", plcWorkOrderHandleRecord.getHandleResult());
        }
        return event;
    }

    /**
     * queryWorkOrder
     * @param req WorkOrderDetailReq
     * @return WorkOrderQueryWorkOrderResp
     */
    public WorkOrderQueryWorkOrderResp queryWorkOrder(WorkOrderDetailReq req) {
        WorkOrderDetailVO workOrderDetailVO = this.queryWorkOrderDetail(req);
        if (Objects.isNull(workOrderDetailVO)){
            return new WorkOrderQueryWorkOrderResp();
        }
        WorkOrderQueryWorkOrderResp plancWorkOrderResp = workOrderConverter.toPlancWorkOrderResp(workOrderDetailVO);
        List<PlcWorkOrderHandleRecord> plcWorkOrderHandleRecords = getPlcWorkOrderHandleRecords(req.getBpmNo());
        if (CollectionUtils.isNotEmpty(plcWorkOrderHandleRecords)){
            // 组装处理流水
            List<WorkOrderHandleRecordVO> workOrderHandleRecordVOList = this.assembleWorkOrderHandleRecordVO(plcWorkOrderHandleRecords);
            List<WorkOrderHandleRecordResp> workOrderHandleRecordResp = workOrderConverter.toWorkOrderHandleRecordResp(workOrderHandleRecordVOList);
            plancWorkOrderResp.setHandleHistory(workOrderHandleRecordResp);
        }
        PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = workOrderRepository.selectLatestWorkOrderHandleRecordByHandleOrder(req.getBpmNo());
        if(Objects.nonNull(plcWorkOrderHandleRecord)){
            plancWorkOrderResp.setHandleResult(plcWorkOrderHandleRecord.getHandleResult());
        }
        return plancWorkOrderResp;
    }

    /**
     * 工单催办
     * @param req UrgeWorkOrderReq
     * @return CommonResult
     */
    @Transactional(rollbackFor = Exception.class)
    public CommonResult urgeOrder(UrgeWorkOrderReq req) {
        // 校验参数
        String bpmNo = req.getBpmNo();
        //是否存在
        PlcWorkOrder workOrder = plcWorkOrderMapper.selectByBpmNo(bpmNo);
        if (Objects.isNull(workOrder)){
            return new CommonResult(false, 201, "当前工单不存在");
        }
        List<UrgeWorkOrderReq.UrgeWorkOrderItem> items = req.getItems();
        if(CollectionUtils.isEmpty(items)){
            return new CommonResult(false, 201, "不能没有催办具体数据！");
        }
        String orderType = workOrder.getOrderType();
        WorkOrderType workOrderType = WorkOrderType.getByCode(orderType);
        if(Objects.isNull(workOrderType)){
            return new CommonResult(false, 201, "当前工单的工单类型错误！");
        }
        //只支持【催收转办】及【投诉处理】类型工单的催办
        ArrayList<String> handleTypes = Lists.newArrayList(WorkOrderType.COLLECTION_TRANSFER.name(), WorkOrderType.COMPLAINT_DEAL.name());
        if(!handleTypes.contains(orderType)){
            return new CommonResult(false, 201, "当前工单类型为【" + workOrderType.getValue() + "】，不可追加催办！");
        }
        //接口需校验原工单状态，当原工单状态为【待分配】、【待处理】、【处理中】可追加催办，其他状态则追加催办失败，并提示失败原因“当前工单状态为【XXX】，不可追加催办，请另行发起新的工单！”
        ArrayList<Integer> status = Lists.newArrayList(WorkOrderStatus.UNASSIGNED.getCode(), WorkOrderStatus.PROCESSING.getCode(), WorkOrderStatus.INIT.getCode(), WorkOrderStatus.PENDING_APPROVAL.getCode());
        if(!status.contains(workOrder.getOrderStatus())){
            return new CommonResult(false, 201, "当前工单状态为【" + WorkOrderStatus.fingValue(workOrder.getOrderStatus()) + "】，不可追加催办，请另行发起新的工单！");
        }
        try {
            //根据催办时间正序排列
            items.sort(Comparator.comparing(UrgeWorkOrderReq.UrgeWorkOrderItem::getUrgeTime));
            //获取第一个催办人员名称
            String urgeName = items.get(0).getUrgeName();

            //for循环插入催办流水
            for (UrgeWorkOrderReq.UrgeWorkOrderItem item : items) {
                Date now = new Date();
                //记录操作记录

                PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = new PlcWorkOrderHandleRecord();
                plcWorkOrderHandleRecord.setBpmNo(bpmNo);
                plcWorkOrderHandleRecord.setOperatorId(workOrder.getOperatorId());
                plcWorkOrderHandleRecord.setCreatedBy(workOrder.getOperatorId());
                plcWorkOrderHandleRecord.setUpdatedBy(StringUtils.isNotEmpty(workOrder.getUpdatedBy()) ? Long.parseLong(workOrder.getUpdatedBy()) : null);
                plcWorkOrderHandleRecord.setHandleType(WorkOrderHandleType.ADD_LOG.name());
                plcWorkOrderHandleRecord.setContactResult("客服催办");
                plcWorkOrderHandleRecord.setUrgeName(item.getUrgeName());
                plcWorkOrderHandleRecord.setRemark(item.getRemark());
                plcWorkOrderHandleRecord.setHandleResult(item.getRemark());
                plcWorkOrderHandleRecord.setRemark(item.getRemark());
                plcWorkOrderHandleRecord.setCreatedAt(now);
                plcWorkOrderHandleRecord.setUpdatedAt(now);
                plcWorkOrderHandleRecordMapper.insertSelective(plcWorkOrderHandleRecord);
                long id = plcWorkOrderHandleRecord.getId();

                List<FileUrlInfo> certificates = item.getCertificates();
                if (CollectionUtils.isNotEmpty(certificates)) {
                    //上传记录的id
                    Long fileInfoId = fileService.uploadZipFile(certificates, FileCategoryEnum.WORK_ORDER_HANDLE_RECORD.getCode());
                    // 关联文件
                    if (Objects.nonNull(fileInfoId)) {
                        plcCollectionFileInfoMapper.updateUnionIdByIdList(id, Collections.singletonList(fileInfoId));
                    }
                }

                List<FileOssInfo> ossCertificates = item.getOssCertificates();
                if (CollectionUtils.isNotEmpty(ossCertificates)) {
                    //上传记录的id
                    Long fileInfoId = fileService.uploadZipByOss(ossCertificates, FileCategoryEnum.WORK_ORDER_HANDLE_RECORD.getCode());
                    // 关联文件
                    if (Objects.nonNull(fileInfoId)) {
                        plcCollectionFileInfoMapper.updateUnionIdByIdList(id, Collections.singletonList(fileInfoId));
                    }
                }
            }
            SendMsgNoticeDTO sendMsgNoticeDTO = new SendMsgNoticeDTO();
            sendMsgNoticeDTO.setCaseNumber(workOrder.getCustNo());
            sendMsgNoticeDTO.setMsgContent(this.getTaskTypeDesc(workOrder.getTaskType()) + "-" + bpmNo+"-" + workOrder.getCreatedAt() +"-"+ WorkOrderStatus.fingValue(workOrder.getOrderStatus())+ "，收到"+ urgeName +"等的催办请求，请尽快处理！");
            sendMsgNoticeDTO.setMsgName(NoticeMsgName.URGE_ORDER);
            sendMsgNoticeDTO.setMsgType(NoticeMsgType.WORKORDER_PROCESSING);
            sendMsgNoticeDTO.setNoticeTime(new Date());
            sendMsgNoticeDTO.setUid(workOrder.getUid());
            sendMsgNoticeDTO.setUserId(workOrder.getOperatorId());
            sendMsgNoticeDTO.setNoticeType(MsgNoticeType.BUSINESS);
            //发送站内信消息
            msgNoticeProducer.sendMsgNotice(sendMsgNoticeDTO);
        } catch (Exception e) {
            log.error("催办工单异常", e);
            throw new CjjClientException(201, "工单催办发起异常");
        }
        return new CommonResult(true, 200, "催办工单成功");
    }
}