package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.req.outsource.BaseOutSourceCasePoolRequest;
import cn.caijiajia.aresplus.dto.resp.outsource.OutsourceCaseInfoResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CasePoolAmountResponse;
import cn.fintecher.fplms.service.model.response.OutSourceBatchRecordResponse;
import cn.fintecher.fplms.service.model.response.OutSourceCasePoolResponse;
import cn.fintecher.fplms.service.model.response.PageDataResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.ObjectUtils;
import com.github.pagehelper.PageInfo;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * @Author: chenyuhu
 * @Date: 2021/8/13 19:36
 * @Description:
 */
@Slf4j
@Service
public class OutSourceCaseService {

    private final  Logger logger = LoggerFactory.getLogger(OutSourceCaseService.class);

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private OutSourceBatchRecordRepository batchRecordRepository;

    @Autowired
    private OutSourceCustomerRepository customerRepository;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private JPAQueryFactory jpaQueryFactory;
    @Autowired
    private MsgNoticeService msgNoticeService;
    @Autowired
    private ConstantConfigRepository constantConfigRepository;
    @Autowired
    private Configs configs;
    @Autowired
    private SwitchConfigs switchConfigs;
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;

    @Autowired
    private CaseTurnRecordRepository caseTurnRecordRepository;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    /**
     *  委外待分配案件池
     * @param outSourceBaseSearchRequest
     * @param userModel
     * @param pageable
     * @return
     */
    public Page<OutSourceCasePoolResponse> tobeDistributedForOutSourceCasePool(OutSourceBaseSearchRequest outSourceBaseSearchRequest,
                                                                               UserModel userModel,
                                                                               Pageable pageable) {
        //按照更新时间倒序排序
        List<Sort.Order> orders = new ArrayList<>();
        orders.add(new Sort.Order(Sort.Direction.DESC, "updatedAt"));
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
        outSourceBaseSearchRequest.setTenantCode(userModel.getSelectTenantCode());
        BooleanBuilder queryBuilder = outSourceBaseSearchRequest.generateQueryBuilder();
        Page<CaseInfo> search = caseInfoRepository.findAll(queryBuilder, pageable);
        Type type = new TypeToken<List<OutSourceCasePoolResponse>>() {
        }.getType();
        List<OutSourceCasePoolResponse> casePoolResponses = modelMapper.map(search.getContent(), type);
        return new PageImpl<>(casePoolResponses, search.getPageable(), search.getTotalElements());
    }

    /**
     *  委外待分配案件池的客户总数和欠款总金额
     * @param sourceBaseSearchRequest
     * @return
     */
    public CasePoolAmountResponse teamPoolCaseAndAmount(OutSourceBaseSearchRequest sourceBaseSearchRequest){
        CasePoolAmountResponse amountResponse = new CasePoolAmountResponse();
        if (!ObjectUtils.checkObjAllFieldsIsNull(sourceBaseSearchRequest)){
            QCaseInfo caseInfo = QCaseInfo.caseInfo;
            BooleanBuilder builder = sourceBaseSearchRequest.generateQueryBuilder();
            amountResponse = jpaQueryFactory.select(
                    Projections.bean(CasePoolAmountResponse.class,
                            caseInfo.id.count().as("caseAmount"),
                            caseInfo.totalUnpaidAmount.sum().as("totalUnpaidAmount"))
            ).from(caseInfo).where(builder).fetchFirst();
        }
        return amountResponse;
    }


    /**
     *  委外批次列表
     * @param sourceBatchRequest
     * @param userModel
     * @param pageable
     * @return
     */
    public Page<OutSourceBatchRecordResponse> viewOutSourceBatchRecord(OutSourceBatchRequest sourceBatchRequest,
                                                                       UserModel userModel,
                                                                       Pageable pageable) {
        long start = System.currentTimeMillis();
        //按照更新时间倒序排序
        List<Sort.Order> orders = new ArrayList<>();
        orders.add(new Sort.Order(Sort.Direction.DESC, "updatedAt"));
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
        sourceBatchRequest.setTenantCode(userModel.getSelectTenantCode());
        BooleanBuilder queryBuilder = sourceBatchRequest.generateQueryBuilder();
        Page<OutSourceBatchRecord> search = batchRecordRepository.findAll(queryBuilder, pageable);
        long end = System.currentTimeMillis();
        logger.info("委外批次列表分页查询耗时{}",end - start);
        Type type = new TypeToken<List<OutSourceBatchRecordResponse>>() {
        }.getType();
        List<OutSourceBatchRecordResponse> sourceBatchRecordResponses = modelMapper.map(search.getContent(), type);
        long handStart = System.currentTimeMillis();
        if (!sourceBatchRecordResponses.isEmpty()){
            String aresOutsourceHandLevel = configs.getAresOutsourceHandLevel();
            Map<String,String> collect = (Map<String,String>)redisTemplate.opsForValue().get(aresOutsourceHandLevel);
            if(collect == null ){
                List<ConstantConfig> byParentParamCodes = constantConfigRepository.findByParentParamCode(aresOutsourceHandLevel);
                collect = byParentParamCodes.stream().filter(a -> 1 == a.getParamStatus()).collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));
                redisTemplate.opsForValue().set(aresOutsourceHandLevel,collect,30, TimeUnit.MINUTES);
            }
            Map<String, String> finalCollect = collect;
            sourceBatchRecordResponses.stream().forEach(batchNoRecord ->{
                batchNoRecord.setHandLevel(finalCollect.get(batchNoRecord.getHandLevel()));
            });
        }
        long handEnd = System.currentTimeMillis();
        logger.info("委外批次列表手别查询耗时{}",handEnd - handStart);
        return new PageImpl<>(sourceBatchRecordResponses, search.getPageable(), search.getTotalElements());
    }

    /**
     *  委外客户列表
     * @param customerRequest
     * @param userModel
     * @param pageable
     * @return
     */
    public Page<OutSourceCustomer> viewOutSourceCustomer(OutSourceCustomerRequest customerRequest,
                                                                 UserModel userModel,
                                                                 Pageable pageable) {
        //按照更新时间倒序排序
        List<Sort.Order> orders = new ArrayList<>();
        orders.add(new Sort.Order(Sort.Direction.DESC, "updatedAt"));
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
        customerRequest.setTenantCode(userModel.getSelectTenantCode());
        BooleanBuilder queryBuilder = customerRequest.generateQueryBuilder();
        Page<OutSourceCustomer> search = customerRepository.findAll(queryBuilder, pageable);
        List<OutSourceCustomer> sourceCustomers = search.getContent();
        if (!sourceCustomers.isEmpty()){
            sourceCustomers.stream().forEach(customer ->{
                customer.setHandLevel(constantConfigRepository.findParamNameByCode(customer.getHandLevel()));
            });
        }
        return new PageImpl<>(search.getContent(), search.getPageable(), search.getTotalElements());
    }

    /**
     *  委外客户列表客户总数和欠款总金额
     * @param customerRequest
     * @return
     */
    public CasePoolAmountResponse customerCaseAndAmount(OutSourceCustomerRequest customerRequest){
        CasePoolAmountResponse amountResponse = new CasePoolAmountResponse();
        if (!ObjectUtils.checkObjAllFieldsIsNull(customerRequest)){
            QCaseInfo caseInfo = QCaseInfo.caseInfo;
            QOutSourceCustomer sourceCustomer = QOutSourceCustomer.outSourceCustomer;
            BooleanBuilder builder = customerRequest.generateQueryBuilder();
            builder.and(sourceCustomer.customerStatus.eq(OutCustomerStatus.IN_THE_OUTSOURCING));
            amountResponse = jpaQueryFactory.select(
                    Projections.bean(CasePoolAmountResponse.class,
                            caseInfo.id.count().as("caseAmount"),
                            caseInfo.totalUnpaidAmount.sum().as("totalUnpaidAmount"))
            ).from(sourceCustomer)
                    .innerJoin(caseInfo).on(caseInfo.caseNumber.eq(sourceCustomer.caseNumber))
                    .where(builder)
                    .fetchFirst();
        }
        return amountResponse;
    }





@Autowired
private HorizontalUltraViresAuth horizontalUltraViresAuth;

    /**
     * 团队案件池-取消分配
     * @param userModel
     */
    public void cancelAllot(HandRecoveryRequest handRecoveryRequest,UserModel userModel){
        handRecoveryRequest.getCaseNumber().stream().forEach(caseNumber ->{
            //
            Optional<CaseInfoRecord> optional = caseInfoRecordRepository.findOne(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseNumber));
            if(!optional.isPresent()){
                log.info("手动回收案件,案件号:{}的分案信息为空",caseNumber);
                return;
            }
            CaseInfoRecord caseInfoRecord = optional.get();
            Date now = new Date();
            //全部回收
            if("3".equals(handRecoveryRequest.getType())){
                //存在主催 回收主催
                if (Objects.nonNull(caseInfoRecord.getCurrentCollectorId())) {
                    recycleCurrent(caseInfoRecord, userModel);
                }
                //存在协催 回收协催
                if (Objects.nonNull(caseInfoRecord.getAssistCollectorId())) {
                    recycleAssistCase(caseInfoRecord, userModel);
                }
                CaseInfo caseInfo = caseInfoRecord.getCaseInfo();
                caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
                caseInfo.setUpdatedAt(now);
                caseInfoRepository.save(caseInfo);

                caseInfoRecord.setCurrentCollectorId(null);
                caseInfoRecord.setCurrentCollectorRealName(null);
                caseInfoRecord.setCurrentCollectorCode(null);
                caseInfoRecord.setAssistCollectorId(null);
                caseInfoRecord.setAssistCollectorRealName(null);
                caseInfoRecord.setAssistDeptCode(null);
                caseInfoRecord.setAssistDeptId(null);
                caseInfoRecord.setAssistDeptName(null);
                caseInfoRecord.setAssistCaseExpireDate(null);
                caseInfoRecord.setUpdatedAt(now);
                caseInfoRecordRepository.save(caseInfoRecord);
            }else if("2".equals(handRecoveryRequest.getType())){//回收协催
                recycleAssistCase(caseInfoRecord, userModel);
                if (Objects.isNull(caseInfoRecord.getCurrentCollectorId())) {
                    CaseInfo caseInfo = caseInfoRecord.getCaseInfo();
                    caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
                    caseInfo.setUpdatedAt(now);
                    caseInfoRepository.save(caseInfo);
                    caseInfoRecordRepository.delete(caseInfo.getCaseInfoRecords().get(0));
                }else {
                    //1.2清空催收员信息
                    caseInfoRecord.setAssistCollectorId(null);
                    caseInfoRecord.setAssistCollectorRealName(null);
                    caseInfoRecord.setAssistDeptCode(null);
                    caseInfoRecord.setAssistDeptId(null);
                    caseInfoRecord.setAssistDeptName(null);
                    caseInfoRecord.setAssistCaseExpireDate(null);
                    caseInfoRecord.setUpdatedAt(now);
                    caseInfoRecordRepository.save(caseInfoRecord);
                }
            }


        });
        // 清空授权信息
        horizontalUltraViresAuth.updateCaseListAuth(handRecoveryRequest.getCaseNumber());
    }

    void recycleCurrent(CaseInfoRecord caseInfoRecord, UserModel userModel){
        Date now = new Date();
        //1.1记录流转流水
        CaseTurnRecord caseTurnRecord=new CaseTurnRecord();
        //流转动作
        caseTurnRecord.setTurnType(TurnType.MANUAL_RECYCLING);
        //流转类型
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_OUT);
        //流转属性
        caseTurnRecord.setOperatorRealName(userModel.getRealName());
        caseTurnRecord.setOperatorId(userModel.getUserId());
        caseTurnRecord.setCaseTurnTime(now);
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
        caseTurnRecord.setDeptId(caseInfoRecord.getDeptId());
        caseTurnRecord.setDeptName(caseInfoRecord.getDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
        caseTurnRecord.setLeaveDueDate(caseInfoRecord.getCaseInfo().getEntrustEndDate());
        caseTurnRecordService.setCaseTurnInTime(caseTurnRecord);
        caseTurnRecordRepository.save(caseTurnRecord);
        //主催发送消息
        //消息拼接
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        msgNotice.setUid(caseInfoRecord.getCaseInfo().getUid());
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCustomerName(caseInfoRecord.getCaseInfo().getCustomerName());
        msgNotice.setMsgType(NoticeMsgType.CASE_TURN);
        msgNotice.setMsgName(NoticeMsgName.CASE_TURN);
        msgNotice.setNoticeTime(now);
        msgNotice.setMsgContent("客户\""+caseInfoRecord.getCaseInfo().getCustomerName()+"\""
                +String.format(Constant.MSG_FORMAT, caseInfoRecord.getCaseInfo().getCaseNumber())+"案件流转");
        msgNotice.setUserId(caseInfoRecord.getCurrentCollectorId());
        msgNoticeService.saveMsgNotice(msgNotice);
    }


    void recycleAssistCase(CaseInfoRecord caseInfoRecord, UserModel userModel){
        Date now = new Date();
        //1.1记录流转流水
        CaseTurnRecord caseTurnRecord=new CaseTurnRecord();
        //流转动作
        caseTurnRecord.setTurnType(TurnType.MANUAL_RECYCLING);
        //流转类型
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_OUT);
        //流转属性
        caseTurnRecord.setOperatorRealName(userModel.getRealName());
        caseTurnRecord.setOperatorId(userModel.getUserId());
        caseTurnRecord.setCaseTurnTime(now);
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecord.setDeptId(caseInfoRecord.getAssistDeptId());
        caseTurnRecord.setDeptName(caseInfoRecord.getAssistDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
        caseTurnRecord.setLeaveDueDate(caseInfoRecord.getAssistCaseExpireDate());
        caseTurnRecordService.setCaseTurnInTime(caseTurnRecord);
        caseTurnRecordRepository.save(caseTurnRecord);
        //协催发送消息
        //消息拼接
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        msgNotice.setUid(caseInfoRecord.getCaseInfo().getUid());
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setCustomerName(caseInfoRecord.getCaseInfo().getCustomerName());
        msgNotice.setMsgType(NoticeMsgType.CASE_TURN);
        msgNotice.setMsgName(NoticeMsgName.CASE_TURN);
        msgNotice.setNoticeTime(now);
        msgNotice.setMsgContent("客户\""+caseInfoRecord.getCaseInfo().getCustomerName()+"\""
                +String.format(Constant.MSG_FORMAT, caseInfoRecord.getCaseInfo().getCaseNumber())+"案件流转");
        msgNotice.setUserId(caseInfoRecord.getAssistCollectorId());
        msgNoticeService.saveMsgNotice(msgNotice);
    }


    /**
     * 取消分配 记录案件流转流水
     * @param caseInfoRecord
     * @param userModel
     * @return
     */
    public CaseTurnRecord initCaseTurnRecords(CaseInfoRecord caseInfoRecord,
                                                    UserModel userModel,
                                                    TurnType turnType,
                                                    TurnGoal turnGoal,
                                                    TurnProperty turnProperty){
        Date now = new Date();
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        if (TurnProperty.MAJOR == turnProperty){
            caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
            caseTurnRecord.setLeaveDueDate(caseInfoRecord.getCaseInfo().getEntrustEndDate());
            if (caseInfoRecord.getCurrentCollectorId()!=null){
                caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
                caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
                caseTurnRecord.setDeptId(caseInfoRecord.getDeptId());
                caseTurnRecord.setDeptName(caseInfoRecord.getDeptName());
            }else {
                caseTurnRecord.setCurrentCollectorId(null);
                caseTurnRecord.setCurrentCollectorName(null);
                //委外机构转出
                CaseTurnRecord record = caseTurnRecordRepository.findTurnInCompanyRecord(caseInfoRecord.getCaseInfo().getCaseNumber(),
                        caseInfoRecord.getRuleCode(), TurnProperty.MAJOR.name());
                if (Objects.nonNull(record)) {
                    caseTurnRecord.setCaseTurnInTime(record.getCaseTurnInTime());
                    caseTurnRecord.setDeptId(record.getDeptId());
                    caseTurnRecord.setDeptName(record.getDeptName());
                    logger.info("案件[{}]转出设置转入时间:{}", caseTurnRecord.getCaseNumber(), record.getCaseTurnInTime());
                }else {
                    logger.info("案件[{}]未查到转入流水", caseTurnRecord.getCaseNumber());
                }
            }
        }else {
            caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
            caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
            caseTurnRecord.setDeptId(caseInfoRecord.getAssistDeptId());
            caseTurnRecord.setDeptName(caseInfoRecord.getAssistDeptName());
            caseTurnRecord.setTurnProperty(TurnProperty.ASSIST);
            caseTurnRecord.setLeaveDueDate(caseInfoRecord.getAssistCaseExpireDate());
        }
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        caseTurnRecord.setCaseTurnTime(now);
        caseTurnRecord.setTurnType(turnType);
        caseTurnRecord.setTurnGoal(turnGoal);
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setCaseTurnTime(now);
        if (Objects.isNull(userModel)){
            caseTurnRecord.setOperatorId(Constants.SYSTEM_ID);
            caseTurnRecord.setOperatorRealName(Constants.SYSTEM_STR);
        }else {
            caseTurnRecord.setOperatorId(userModel.getUserId());
            caseTurnRecord.setOperatorRealName(userModel.getRealName());
        }
        return caseTurnRecord;
    }

    /**
     * 委外个人案件池
     *
     * @param pageable  pageable
     * @param request   request
     * @param userModel userModel
     * @return PageDataResponse<OutsourceCaseInfoResponse>
     */
    public PageDataResponse<OutsourceCaseInfoResponse> personalCasePool(Pageable pageable,
                                                                        OutSourceCasePoolRequest request,
                                                                        UserModel userModel) {
        // 映射请求体到实际请求对象
        BaseOutSourceCasePoolRequest req = modelMapper.map(request, new TypeToken<BaseOutSourceCasePoolRequest>() {
        }.getType());
        req.setPage(pageable.getPageNumber());
        req.setSize(pageable.getPageSize());
        req.setSorts(pageable.getSort().stream().map(order -> order.getProperty().concat(Constant.COMMA_EN).concat(order.getDirection().toString())).collect(Collectors.toList()));
        Optional.ofNullable(request.getAllocatedStatus()).ifPresent(allocatedStatus -> req.setAllocatedStatus(allocatedStatus.name()));
        //新增催收达成条件查询，并且接口改造，新接口的userModel直接传输
        buildNewUserModel(userModel, req);
        // 调用委外案件池列表查询接口
        PageInfo<OutsourceCaseInfoResponse> response = aresPlusFeignClient.queryPersonalCaseInfo(req);
        // 判断是否为空
        if (response == null) {
            return null;
        }
        // 映射AresPlusFeignClient响应到PageDataResponse
        PageDataResponse<OutsourceCaseInfoResponse> pageDataResponse = new PageDataResponse<>();
        pageDataResponse.setTotalPages(response.getPages());
        pageDataResponse.setTotalElements(response.getTotal());
        pageDataResponse.setContent(response.getList());
        return pageDataResponse;
    }

    /**
     * 新增用户模型
     * @param userModel userModel
     * @param req req
     */
    private void buildNewUserModel(UserModel userModel, BaseOutSourceCasePoolRequest req) {
        // 创建一个BaseUserModel
        BaseUserModel baseUserModel = new BaseUserModel();
        baseUserModel.setUserId(userModel.getUserId());
        baseUserModel.setIsAdmin(userModel.getIsAdmin());
        baseUserModel.setDataAuthDeptIds(userModel.getDataAuthDeptIds());
        baseUserModel.setSelectTenantCode(userModel.getSelectTenantCode());
        baseUserModel.setDeptId(userModel.getDeptId());
        baseUserModel.setDeptAllUserId(userModel.getDeptAllUserId());
        req.setUserModel(baseUserModel);
    }

    /**
     * 委外团队案件池
     *
     * @param pageable  pageable
     * @param request   request
     * @param userModel userModel
     * @return PageDataResponse<OutsourceCaseInfoResponse>
     */
    public PageDataResponse<OutsourceCaseInfoResponse> teamCasePool(Pageable pageable,
                                                                    OutSourceCasePoolRequest request,
                                                                    UserModel userModel) {
        // 映射请求体
        BaseOutSourceCasePoolRequest req = modelMapper.map(request, new TypeToken<BaseOutSourceCasePoolRequest>() {
        }.getType());
        req.setPage(pageable.getPageNumber());
        req.setSize(pageable.getPageSize());
        req.setSorts(pageable.getSort().stream().map(order -> order.getProperty().concat(Constant.COMMA_EN).concat(order.getDirection().toString())).collect(Collectors.toList()));
        Optional.ofNullable(request.getAllocatedStatus()).ifPresent(allocatedStatus -> req.setAllocatedStatus(allocatedStatus.name()));
        //新增催收达成条件查询，并且接口改造，新接口的userModel直接传输
        buildNewUserModel(userModel, req);
        // 调用委外团队案件池接口
        PageInfo<OutsourceCaseInfoResponse> response = aresPlusFeignClient.queryTeamCaseInfo(req);
        // 判断是否为空
        if (response == null) {
            return null;
        }
        // 映射AresPlusFeignClient响应到PageDataResponse
        PageDataResponse<OutsourceCaseInfoResponse> pageDataResponse = new PageDataResponse<>();
        pageDataResponse.setTotalPages(response.getPages());
        pageDataResponse.setTotalElements(response.getTotal());
        pageDataResponse.setContent(response.getList());
        return pageDataResponse;
    }

    /**
     * 全部案件池
     *
     * @param pageable  pageable
     * @param request   request
     * @param userModel userModel
     * @return PageDataResponse<OutsourceCaseInfoResponse>
     */
    public PageDataResponse<OutsourceCaseInfoResponse> allCasePool(Pageable pageable,
                                                                   OutSourceAllCasePoolRequest request,
                                                                   UserModel userModel) {
        BaseOutSourceCasePoolRequest req = modelMapper.map(request, new TypeToken<BaseOutSourceCasePoolRequest>() {
        }.getType());
        req.setPage(pageable.getPageNumber());
        req.setSize(pageable.getPageSize());
        req.setSorts(pageable.getSort().stream().map(order -> order.getProperty().concat(Constant.COMMA_EN).concat(order.getDirection().toString())).collect(Collectors.toList()));
        Optional.ofNullable(request.getCustomerStatus()).ifPresent(code -> req.setCustomerStatus(code.name()));
        PageInfo<OutsourceCaseInfoResponse> response = aresPlusFeignClient.queryAllCaseInfo(req, userModel.getToken());
        if (response == null) {
            return null;
        }
        PageDataResponse<OutsourceCaseInfoResponse> pageDataResponse = new PageDataResponse<>();
        pageDataResponse.setTotalPages(response.getPages());
        pageDataResponse.setTotalElements(response.getTotal());
        pageDataResponse.setContent(response.getList());
        return pageDataResponse;
    }

    /**
     * 查询上一个/下一个
     *
     * @param pageable  pageable
     * @param request   request
     * @param userModel userModel
     * @return Map<String, Object>
     */
    public Map<String, Object> queryNextCase(Pageable pageable,
                                             OutSourceCasePoolRequest request,
                                             UserModel userModel) {
        BaseOutSourceCasePoolRequest req = modelMapper.map(request, new TypeToken<BaseOutSourceCasePoolRequest>() {
        }.getType());
        req.setSorts(pageable.getSort().stream().map(order -> order.getProperty().concat(Constant.COMMA_EN).concat(order.getDirection().toString())).collect(Collectors.toList()));
        Optional.ofNullable(request.getAllocatedStatus()).ifPresent(allocatedStatus -> req.setAllocatedStatus(allocatedStatus.name()));
        //新增催收达成条件查询，并且接口改造，新接口的userModel直接传输
        buildNewUserModel(userModel, req);
        // 调用委外下一个案件接口并返回
        return aresPlusFeignClient.queryNextCaseInfo(req);
    }

}

