package cn.caijiajia.aresplus.application.service;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.RuleCodeConverter;
import cn.caijiajia.aresplus.application.converter.caseInfo.CaseInfoConverter;
import cn.caijiajia.aresplus.application.producer.MsgNoticeProducer;
import cn.caijiajia.aresplus.application.repository.loaninfo.LoanInfoRepository;
import cn.caijiajia.aresplus.application.repository.rule.RuleCodeRepository;
import cn.caijiajia.aresplus.application.service.approval.Approval;
import cn.caijiajia.aresplus.application.service.auth.UserRoleDataAuthService;
import cn.caijiajia.aresplus.application.service.caseinfo.CaseAllotResultHandle;
import cn.caijiajia.aresplus.application.service.user.QueueService;
import cn.caijiajia.aresplus.application.utils.HttpUtil;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.domain.bo.caseinfo.MedCaseInfoApprovalBo;
import cn.caijiajia.aresplus.domain.bo.caseinfo.MedCaseInfoDataBo;
import cn.caijiajia.aresplus.domain.bo.caseinfo.UpdateMedCaseInfoBo;
import cn.caijiajia.aresplus.domain.bo.config.OrderTagTypeFilterConfig;
import cn.caijiajia.aresplus.domain.vo.QueueRuleCodeVo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.common.SendMsgNoticeDTO;
import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.aresplus.dto.enums.loan.CollectionStatus;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.LostContactRepairActionRequest;
import cn.caijiajia.aresplus.dto.req.LostContactSubmitRequest;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseAddReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseCheckReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseDelReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.PersonalContactMatchReq;
import cn.caijiajia.aresplus.dto.req.med.HistoryMedCaseInfoReq;
import cn.caijiajia.aresplus.dto.req.med.MedCaseInfoCloseReq;
import cn.caijiajia.aresplus.dto.req.med.MedCaseLeaveUpdateReq;
import cn.caijiajia.aresplus.dto.req.med.MedCaseUpdateStatusReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.LostContactRepairActionResponse;
import cn.caijiajia.aresplus.dto.resp.LostContactSubmitResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseAddResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseCheckResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseDelResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.PersonalContactMatchResp;
import cn.caijiajia.aresplus.dto.resp.med.HistoryMedCaseInfoResp;
import cn.caijiajia.aresplus.dto.vo.caseinfo.CaseInfoRecordSimpleVO;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.callcenterssg.common.dto.ResultDto;
import cn.caijiajia.callcenterssg.feignclient.SsgFeignClient;
import cn.caijiajia.collectionbase.algorithm.AlgorithmHandle;
import cn.caijiajia.collectionbase.algorithm.model.*;
import cn.caijiajia.collectionbase.enums.*;
import cn.caijiajia.collectionbase.enums.RuleCategory;
import cn.caijiajia.collectionbase.enums.TurnProperty;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.collectionbase.req.ManualAllotRequest;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseInfoReq;
import cn.caijiajia.collectionchannel.dto.req.loan.BillInfoByConditionReq;
import cn.caijiajia.collectionchannel.dto.req.loan.BillInfoReq;
import cn.caijiajia.collectionchannel.dto.req.repair.RepairLosserDataItem;
import cn.caijiajia.collectionchannel.dto.req.repair.RepairLosserReq;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.repair.RepairLosserResp;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.CustomerInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 案件
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class CaseInfoService {
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;
    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Resource
    private PlcLoanInfoMapper plcLoanInfoMapper;
    @Resource
    private PlcCaseBlackListMapper plcCaseBlackListMapper;
    @Resource
    private UserRoleDataAuthService userRoleDataAuthService;
    @Resource
    private EncryptService encryptService;
    @Resource
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private RuleCodeRepository ruleCodeRepository;
    @Resource
    private PlcDepartmentMapper plcDepartmentMapper;
    @Resource
    private CaseInfoConverter caseInfoConverter;
    @Resource
    private RuleCodeConverter ruleCodeConverter;
    @Resource
    private AlgorithmHandle algorithmHandle;
    @Resource
    private CaseAllotResultHandle caseAllotResultHandle;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private Configs configs;

    @Resource
    private PlcTenantCustomerMapper plcTenantCustomerMapper;

    @Resource
    private MedCaseInfoMapper medCaseInfoMapper;

    @Resource
    private PlcCollectionFileInfoMapper plcCollectionFileInfoMapper;

    @Resource
    private Approval approval;

    @Resource
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;

    @Resource
    private PlcCaseInfoRecordExtMapper plcCaseInfoRecordExtMapper;

    @Resource
    private MsgNoticeProducer msgNoticeProducer;

    @Resource
    private PlcMultiCallStatusMapper plcMultiCallStatusMapper;

    @Resource
    private PlcMultiCallTaskMapper plcMultiCallTaskMapper;

    @Value(value = "${aresplus.yixun.baseUrl}")
    private String baseUrl;

    @Resource
    private PlcCollectionAchievementInfoMapper plcCollectionAchievementInfoMapper;

    @Resource
    private SsgFeignClient ssgFeignClient;
    @Resource
    private PersonalContactMapper personalContactMapper;

    @Resource
    private CollectionengineFeignClient collectionengineFeignClient;

    @Resource
    private PlcLostContactBatchMapper plcLostContactBatchMapper;

    @Resource
    private PlcLostContactDetailMapper plcLostContactDetailMapper;

    @Resource
    private CustomerFeignClientProxy customerFeignClientProxy;

    @Resource
    private QueueService queueService;

    private static final String PINAN_SUCCESS_CODE = "000";
    private static final String LOST_CONTACT_THIRD_PARTY_EXCEPTION_REASON = "供应商服务异常";

    /**
     * 计算实时逾期总金额
     *
     * @param caseNumber 客户号
     */
    public void calculateRealTimeTotalOverdueAmount(String caseNumber) {
        List<String> loanNoList = plcLoanInfoMapper.selectOverdueOrderNoByCaseNumber(caseNumber);
        if (CollectionUtils.isEmpty(loanNoList)) {
            return;
        }
        // 计算
        int totalOverdueAmount = this.calculateRealTimeTotalOverdueAmount(loanNoList);
        // 更新
        this.saveOrUpdateCaseInfoExt(caseNumber, totalOverdueAmount);
    }

    /**
     * 计算实时逾期金额
     *
     * @param loanNoList 订单号
     * @return int
     */
    private int calculateRealTimeTotalOverdueAmount(List<String> loanNoList) {
        // 查询账单
        BillInfoReq billInfoReq = new BillInfoReq();
        billInfoReq.setTenantCode(Tenant.SHUHE.getCode());
        billInfoReq.setLoanNos(loanNoList);
        TnqBillRespFeignV2 tnqBillRespFeignV2 = collectionChannelFeignClient.getBillInfo(billInfoReq);
        if (tnqBillRespFeignV2 == null) {
            return 0;
        }
        List<LoanInfoNewItemFeignV2> loanList = tnqBillRespFeignV2.getLoanList();
        if (CollectionUtils.isEmpty(loanList)) {
            return 0;
        }
        // 订单标签过滤配置
        OrderTagTypeFilterConfig orderTagTypeFilterConfig = configs.getOrderTagTypeFilterConfig();
        // 过程标黑名单
        List<String> processTagTypeBlackList = orderTagTypeFilterConfig.getProcessTagTypeBlackList();
        // 处置标黑名单
        List<String> handleTagTypeBlackList = orderTagTypeFilterConfig.getHandleTagTypeBlackList();
        // 实时逾期总金额
        AtomicInteger totalOverdueAmount = new AtomicInteger(0);
        loanList.stream()
                // 过滤
                .filter(loanInfo -> !processTagTypeBlackList.contains(loanInfo.getProcessTagType())
                        && !handleTagTypeBlackList.contains(loanInfo.getHandleTagType()))
                // 计算实时逾期总金额
                .forEach(loanInfo -> Optional.ofNullable(loanInfo.getTermList()).ifPresent(termList ->
                        termList.forEach(term ->
                                Optional.ofNullable(term.getBnpList()).ifPresent(bnpList ->
                                        bnpList.stream()
                                                .filter(bnp -> LoanInfoRepository.BNP_TYPE.contains(bnp.getBnpType()))
                                                .forEach(bnp -> {
                                                    // 非M0逾期状态
                                                    if (!OverDueStatus.M0.name().equals(term.getExceedStatus())) {
                                                        totalOverdueAmount.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                                                    }
                                                })))));
        return totalOverdueAmount.get();
    }

    /**
     * 保存案件扩展信息-实时逾期金额
     *
     * @param caseNumber         客户号
     * @param totalOverdueAmount 实时逾期金额
     */
    private void saveOrUpdateCaseInfoExt(String caseNumber, int totalOverdueAmount) {
        // 加锁
        String key = RedisLockKey.CASE_INFO_EXT_SAVE.getCode() + caseNumber;
        boolean isLock = distributedLock.tryLock(key);
        if (isLock) {
            try {
                // 案件扩展信息
                PlcCaseInfoExt plcCaseInfoExt = plcCaseInfoExtMapper.selectByCaseNumber(caseNumber);
                if (plcCaseInfoExt == null) {
                    plcCaseInfoExt = new PlcCaseInfoExt();
                    plcCaseInfoExt.setCaseNumber(caseNumber);
                    plcCaseInfoExt.setRealTimeTotalOverdueAmount(new BigDecimal(totalOverdueAmount));
                    plcCaseInfoExtMapper.insertSelective(plcCaseInfoExt);
                    return;
                }
                PlcCaseInfoExt updatePlcCaseInfoExt = new PlcCaseInfoExt();
                updatePlcCaseInfoExt.setId(plcCaseInfoExt.getId());
                updatePlcCaseInfoExt.setRealTimeTotalOverdueAmount(new BigDecimal(totalOverdueAmount));
                plcCaseInfoExtMapper.updateByPrimaryKeySelective(updatePlcCaseInfoExt);
            } finally {
                distributedLock.unlock(key);
            }
        }
    }

    /**
     * 获取简单的分案信息
     *
     * @param caseNumber 客户号
     * @param userModel  userModel
     * @return Map<String, Object>
     */
    public Map<String, Object> getCaseInfoRecordSimple(String caseNumber, UserModel userModel) {
        // 参数校验
        Map<String, Object> map = new HashMap<>(2);
        if (StringUtils.isBlank(caseNumber)) {
            map.put("code", "fail");
            map.put("msg", "客户号为空");
            return map;
        }
        try {
            // 查询案件信息
            CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
            if (caseInfo == null) {
                map.put("code", "fail");
                map.put("msg", "查不到案件");
                return map;
            }
            // 案件状态校验
            if (!CollectionStatus.IN.getDesc().equals(caseInfo.getCollectionStatus())) {
                map.put("code", "fail");
                map.put("msg", "查不到案件");
                return map;
            }
            // 查询案件信息
            CaseInfoRecord caseInfoRecord = plcCaseInfoRecordMapper.findByCaseNumber(caseNumber);
            if (caseInfoRecord == null) {
                map.put("code", "fail");
                map.put("msg", "查不到案件");
                return map;
            }
            // 权限校验
            Long currentCollectorId = caseInfoRecord.getCurrentCollectorId();
            Long assistCollectorId = caseInfoRecord.getAssistCollectorId();
            boolean isAuth = (currentCollectorId != null && userRoleDataAuthService.isAuth(userModel, currentCollectorId))
                    || (assistCollectorId != null && userRoleDataAuthService.isAuth(userModel, assistCollectorId));
            if (!isAuth) {
                map.put("code", "fail");
                map.put("msg", "查不到案件");
                return map;
            }
            // 封装数据
            CaseInfoRecordSimpleVO caseInfoRecordSimpleVO = new CaseInfoRecordSimpleVO();
            caseInfoRecordSimpleVO.setCaseNumber(caseNumber);
            caseInfoRecordSimpleVO.setRuleCategory(caseInfoRecord.getRuleCategory());
            caseInfoRecordSimpleVO.setAssistCollectorId(caseInfoRecord.getAssistCollectorId());
            caseInfoRecordSimpleVO.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
            map.put("code", "success");
            map.put("caseInfoRecord", caseInfoRecordSimpleVO);
            return map;
        } catch (Exception e) {
            log.error("get case info record error,caseNumber:{}", caseNumber, e);
            map.put("code", "fail");
            map.put("msg", "案件查询异常");
            return map;
        }
    }

    /**
     * 电催/调解 medManualAllot
     *
     * @param request   manualAllotCaseRequest
     * @param userModel 操作人
     */
    public void telOrMedManualAllot(ManualAllotRequest request, UserModel userModel) {
        // 作业类型为空则默认为电催
        RuleCategory ruleCategory = RuleCategory.TEL;
        if (StringUtils.isNotBlank(request.getRuleCategory())) {
            ruleCategory = RuleCategory.getRuleCategory(request.getRuleCategory());
        }
        // 分配算法类型-填充方式
        AlgorithmType distributionMode = AlgorithmType.valueOf(request.getDistributionMode());
        switch (distributionMode) {
            // 户数均分随机蛇形分配
            case NUM_AVG_NOSTOCK_RANDOM_SNAKE:
                processNumAvgSnake(request, userModel, ruleCategory);
                break;
            default:
                // 处理未知的distributionMode
                log.warn("Unknown distribution mode: {}", request.getDistributionMode());
                break;
        }
    }

    /**
     * 处理案均分蛇形分配
     *
     * @param request      manualAllotCaseRequest
     * @param userModel    操作人
     * @param ruleCategory 规则类别
     */
    public void processNumAvgSnake(ManualAllotRequest request, UserModel userModel, RuleCategory ruleCategory) {
        List<String> caseNumberList = request.getCaseNumbers();
        if (CollectionUtils.isEmpty(caseNumberList) || CollectionUtils.isEmpty(request.getUserIdList())) {
            return;
        }
        // 查询用户
        List<PlcUser> userList = plcUserMapper.findByIds(request.getUserIdList());
        if (CollectionUtils.isEmpty(userList)) {
            log.warn("分配案件失败，有效待分配经办为空：{}", JSON.toJSONString(request));
            return;
        }
        // 分案操作者上下文
        OperationContext operationContext = new OperationContext();
        String ruleCodeStr = "manAssist";
        // 若为主催，则必须规则码有效
        if (StringUtils.equals(request.getTurnProperty(), TurnProperty.MAJOR.name())) {
            if (request.getRuleId() == null && RuleCategory.TEL == ruleCategory) {
                log.warn("分配案件失败，有效规则码为空：{}", JSON.toJSONString(request));
                return;
            } else if (request.getRuleId() != null) {
                // 规则码不为空则查询规则码信息
                PlcRuleCode ruleCode = ruleCodeRepository.getRuleCodeById(request.getRuleId());
                if (ruleCode == null) {
                    log.warn("分配案件失败，有效待分配的规则码为空：{}", JSON.toJSONString(request));
                    return;
                }
                // 构建分案操作者上下文
                Map<String, RuleCodeModel> ruleCodeMap = new HashMap<>();
                ruleCodeMap.put(ruleCode.getRuleCode(), ruleCodeConverter.toRuleCodeModel(ruleCode));
                operationContext.setRuleCodeMap(ruleCodeMap);
                ruleCodeStr = ruleCode.getRuleCode();
            }
        }
        // 设置分案操作者信息
        operationContext.setUserId(userModel.getUserId());
        operationContext.setRealName(userModel.getRealName());

        // 获取待分配经办信息和分案上下文
        Pair<List<UserInfoModel>, LinkedList<CaseInfoModel>> userAndContext = buildNumAvgSnakeAllotContext(userList, caseNumberList);
        // 分案上下文
        DistributeContext distributeContext = new DistributeContext();
        distributeContext.setCaseInfoList(userAndContext.getRight());
        distributeContext.setAlgorithmType(AlgorithmType.NUM_AVG_NOSTOCK_RANDOM_SNAKE);
        distributeContext.setAmountType(request.getAmountType());
        distributeContext.setRuleId(request.getRuleId());
        distributeContext.setRuleCode(ruleCodeStr);
        if (CollectionUtils.isEmpty(distributeContext.getCaseInfoList())) {
            log.warn("分配案件失败，有效待分配案件为空，distributeContext:{}", JSON.toJSONString(distributeContext));
            return;
        }
        // 获取具体算法实现类并执行分案
        algorithmHandle.getStrategyImpl(distributeContext).allot(distributeContext, userAndContext.getLeft());
        // 保存分案结果数据
        saveAllotCaseInfoForNumAvg(operationContext, distributeContext.getUserList(), request);
    }

    /**
     * 构建户数均分随机蛇形算法分案上下文
     *
     * @param userList       userList
     * @param caseNumberList caseNumberList
     * @return Pair<List<UserInfoModel>, LinkedList<CaseInfoModel>>
     */
    public Pair<List<UserInfoModel>, LinkedList<CaseInfoModel>> buildNumAvgSnakeAllotContext(List<PlcUser> userList, List<String> caseNumberList) {
        List<UserInfoModel> allotRunningModels = getUserInfoModels(userList);
        // 获取待分配案件对象
        List<CaseInfo> caseInfoList = plcCaseInfoMapper.findByCaseNumberListForAllot(caseNumberList);
        // 案件根据逾期总金额倒序
        LinkedList<CaseInfoModel> caseInfoModelList = caseInfoConverter.toCaseInfoModelList(caseInfoList);

        return Pair.of(allotRunningModels, caseInfoModelList);
    }

    /**
     * 获取转换后的待分配经办信息
     *
     * @param userList userList
     * @return List<UserInfoModel>
     */
    private static List<UserInfoModel> getUserInfoModels(List<PlcUser> userList) {
        List<UserInfoModel> allotRunningModels = Lists.newArrayList();
        for (PlcUser user : userList) {
            UserInfoModel allotRunningModel = new UserInfoModel();
            allotRunningModel.setProportion(user.getProportion());
            allotRunningModel.setUserId(user.getId());
            allotRunningModel.setHandCode(user.getEmployeeNumber());
            allotRunningModel.setRealName(user.getRealName());
            allotRunningModel.setDeptId(user.getDeptId());
            allotRunningModels.add(allotRunningModel);
        }
        return allotRunningModels;
    }

    /**
     * 保存案均分蛇形分配结果
     *
     * @param operator       操作者上下文
     * @param allocatedUsers 已分配经办
     * @param request        分案请求
     */
    public void saveAllotCaseInfoForNumAvg(OperationContext operator, List<AllotRunningModel> allocatedUsers, ManualAllotRequest request) {
        log.info("开始处理分案结果, 已分配经办数:{}，操作者上下文:{}", allocatedUsers.size(), JSON.toJSONString(operator));
        //所有经办
        Map<Long, UserModel> userModelMap = listUserInfo(allocatedUsers);
        List<CaseTurnRecord> caseTurnRecords = new ArrayList<>();
        List<CaseInfoRecord> insertUpdateRecords = new ArrayList<>();
        List<CaseInfo> updateCaseInfos = new ArrayList<>();
        // 遍历所有经办,汇总分案结果
        for (AllotRunningModel runDistributeModel : allocatedUsers) {
            UserModel handleInfo = userModelMap.get(runDistributeModel.getHandleId());
            if (Objects.isNull(handleInfo)) {
                log.info("{}手动分案，催收员：{}未找到", request.getTurnProperty(), runDistributeModel.getHandleId(), JSON.toJSONString(runDistributeModel));
                continue;
            }
            // 分案后排除待分配案件为空的用户
            if (CollectionUtils.isEmpty(runDistributeModel.getCaseInfo())) {
                log.info("{}手动分案，催收员：{},分配后结果：{}", request.getTurnProperty(), runDistributeModel.getHandleId(), JSON.toJSONString(runDistributeModel));
                continue;
            }
            Pair<List<CaseInfo>, List<CaseTurnRecord>> caseInfoAndTurnList = caseAllotResultHandle.processAllotResult(operator, insertUpdateRecords, runDistributeModel, handleInfo, request);
            caseTurnRecords.addAll(caseInfoAndTurnList.getRight());
            updateCaseInfos.addAll(caseInfoAndTurnList.getLeft());
        }
        // 保存分案结果
        caseAllotResultHandle.saveAllotCaseResult(request.getTurnProperty(), insertUpdateRecords, caseTurnRecords, updateCaseInfos);
    }

    /**
     * 获取待分配经办信息
     *
     * @param allocatedUsers allocatedUsers
     * @return Map<Long, UserModel>
     */
    public Map<Long, UserModel> listUserInfo(List<AllotRunningModel> allocatedUsers) {
        List<Long> userIdList = allocatedUsers.stream().map(AllotRunningModel::getHandleId).collect(Collectors.toList());
        Map<Long, UserModel> userModelMap = new HashMap<>();
        List<PlcUser> userList = plcUserMapper.findByIds(userIdList);
        List<Long> deptIdList = userList.stream().map(PlcUser::getDeptId).collect(Collectors.toList());
        List<Department> departmentList = plcDepartmentMapper.findByIdList(deptIdList);
        Map<Long, Department> departmentMap = departmentList.stream().collect(Collectors.toMap(k -> k.getId(), v -> v, (k1, k2) -> k1));
        userList.forEach(v -> {
            UserModel userModel = new UserModel();
            userModel.setUserId(v.getId());
            userModel.setHandCode(v.getEmployeeNumber());
            userModel.setRealName(v.getRealName());
            userModel.setDeptId(v.getDeptId());
            userModel.setDeptCode(departmentMap.get(v.getDeptId()).getDeptCode());
            userModel.setDeptName(departmentMap.get(v.getDeptId()).getDeptName());
            userModelMap.put(v.getId(), userModel);
        });
        return userModelMap;
    }

    /**
     * 关联案件列表
     *
     * @param req HistoryMedCaseInfoReq
     * @return PageResponse<HistoryMedCaseInfoResp>
     */
    public PageResponse<HistoryMedCaseInfoResp> relationCaseList(HistoryMedCaseInfoReq req) {
        //先根据用户号到plc_tenant_customer中换取themis的客户号，渠道是HB的
        String tenantCode = StringUtils.isBlank(req.getTenantCode()) ? Tenant.WYTJ.getCode() : req.getTenantCode();
        String channelCustNo = plcTenantCustomerMapper.selectCustNoByCaseNumberAndTenantCode(req.getCaseNumber(), tenantCode);
        if (StringUtils.isBlank(channelCustNo)) {
            log.warn("relationCaseList：未找到themis客户号 caseNumber：{}", req.getCaseNumber());
            return PageResponse.empty();
        }
        // 查询
        try (Page<Object> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            // 查询结案｜过期案件
            final List<String> caseStatusList = Lists.newArrayList(MedCaseStatus.RESOLVED.getCode(), MedCaseStatus.EXPIRED.getCode());
            // 然后根据themis客户号去med_case_info获取已结案和已过期数据
            List<MedCaseInfo> medCaseInfos = medCaseInfoMapper.selectByParam(channelCustNo, caseStatusList, tenantCode);
            if (CollectionUtils.isEmpty(medCaseInfos)) {
                log.warn("relationCaseList：medCaseInfos is null! caseNumber：{}", req.getCaseNumber());
                return PageResponse.empty();
            }
            // 组装
            List<HistoryMedCaseInfoResp> list = caseInfoConverter.toHistoryMedCaseInfoResp(medCaseInfos);
            list.forEach(data -> {
                CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(data.getCaseNumber());
                if (Objects.isNull(caseInfo)) {
                    data.setRespondentName("");
                }
                data.setRespondentName(caseInfo.getCustomerName());
            });
            return PageResponse.ofPageSize(list, page.getTotal(), req.getSize());
        }
    }

    /**
     * 处理调解案例关闭请求
     *
     * @param req       调解案例关闭请求对象，包含关闭医疗案例所需的信息
     * @param userModel 用户模型对象，包含执行此操作的用户的必要信息和权限
     */
    @Transactional(rollbackFor = Exception.class)
    public void medCaseClose(MedCaseInfoCloseReq req, UserModel userModel) {
        //根据caseNumber + 案件状态为已立案 获取案件信息，没有跳过
        MedCaseInfoExample example = new MedCaseInfoExample();
        MedCaseInfoExample.Criteria criteria = example.createCriteria();
        criteria.andMedNoEqualTo(req.getMedNo()).andCaseStatusEqualTo(MedCaseStatus.FILING.getCode());
        List<MedCaseInfo> medCaseInfos = medCaseInfoMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(medCaseInfos)) {
            log.warn("medCaseClose：未找到案件信息 MedNo：{}", req.getMedNo());
            throw new CjjClientException(ErrorResponseConstant.MED_CASE_NOT_FOUND_ERROR_CODE, ErrorResponseConstant.MED_CASE_NOT_FOUND_ERROR_MSG);
        }
        MedCaseInfo medCaseInfo = medCaseInfos.get(0);

        ApprovalCreateReq approvalCreateReq = new ApprovalCreateReq();
        //如果存在文件id，获取对应文件
        Long fileId = req.getFileId();
        if (Objects.nonNull(fileId)) {
            approvalCreateReq.setFileIdList(Collections.singletonList(fileId));
            //并且修改file表单的unionId
            PlcCollectionFileInfo plcCollectionFileInfo = new PlcCollectionFileInfo();
            plcCollectionFileInfo.setId(fileId);
            plcCollectionFileInfo.setUnionId(medCaseInfo.getId());
            plcCollectionFileInfoMapper.updateByPrimaryKeySelective(plcCollectionFileInfo);
        }
        //构建申请数据
        MedCaseInfoDataBo medCaseInfoDataBo = caseInfoConverter.toMedCaseInfoDataBo(medCaseInfo);
        //获取被申请人名称
        String caseNumber = medCaseInfo.getCaseNumber();
        if (StringUtils.isEmpty(caseNumber)) {
            log.warn("medCaseClose：plcTenantCustomer no caseNumber channelCustNo：{}", medCaseInfo.getChannelCustNo());
            throw new CjjClientException(ErrorResponseConstant.MED_CASE_UPDATE_ERROR_CODE, ErrorResponseConstant.MED_CASE_UPDATE_ERROR_CODE_MSG);
        }
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
        if (Objects.isNull(caseInfo)) {
            log.warn("medCaseClose：caseInfo is null。caseNumber：{}", caseNumber);
            throw new CjjClientException(ErrorResponseConstant.MED_CASE_UPDATE_ERROR_CODE, ErrorResponseConstant.MED_CASE_UPDATE_ERROR_CODE_MSG);
        }
        medCaseInfoDataBo.setRespondentName(caseInfo.getCustomerName());

        approvalCreateReq.setApplyCategory(ApplyCategory.MEDIATION_CLOSE.name());
        approvalCreateReq.setApplyUserId(userModel.getUserId());
        approvalCreateReq.setApplyDescription(req.getResolvedMsg());
        MedCaseInfoApprovalBo medCaseInfoApprovalBo = new MedCaseInfoApprovalBo();
        medCaseInfoApprovalBo.setRemark(req.getResolvedMsg());
        medCaseInfoApprovalBo.setCaseCount(1);
        medCaseInfoApprovalBo.setMedStatusCode(req.getMedStatus());
        medCaseInfoApprovalBo.setMedStatusDesc(MediateStatus.getByCode(req.getMedStatus()).getDesc());
        medCaseInfoApprovalBo.setCases(Collections.singletonList(medCaseInfoDataBo));
        medCaseInfoApprovalBo.setSumAmount(medCaseInfoDataBo.getMedMoney());
        approvalCreateReq.setData(JsonUtil.writeValueAsString(medCaseInfoApprovalBo));
        //先修改medCaseInfo的状态
        MedCaseInfo info = new MedCaseInfo();
        info.setId(medCaseInfo.getId());
        info.setCaseStatus(MedCaseStatus.RESOLVED_APPLYING.getCode());
        info.setMedStatus(req.getMedStatus());
        int res = medCaseInfoMapper.updateMedCaseByIdAndOldStatus(medCaseInfo.getCaseStatus(), info);
        if (res != 1) {
            log.error("medCaseClose：更新案件状态失败 medNo：{}", req.getMedNo());
            throw new CjjClientException(ErrorResponseConstant.MED_CASE_UPDATE_ERROR_CODE, ErrorResponseConstant.MED_CASE_UPDATE_ERROR_CODE_MSG);
        }
        //再申请审批
        try {
            approval.createAndAutoApproval(approvalCreateReq);
        } catch (Exception e) {
            log.error("medCaseClose：申请审批失败 medNo：{}", req.getMedNo(), e);
            throw new CjjClientException(ErrorResponseConstant.MED_CASE_UPDATE_ERROR_CODE, ErrorResponseConstant.MED_CASE_UPDATE_ERROR_CODE_MSG);
        }
    }

    /**
     * 根据操作，修改调解案件的状态
     *
     * @param req MedCaseInfoCloseReq
     * @return Boolean
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean medCaseUpDateStatus(MedCaseUpdateStatusReq req) {
        //根据客户号到plc_case_info_ext获取对应ares的caseNumber
        List<MedCaseInfo> medCaseInfoList = medCaseInfoMapper.selectCaseNumberAndIdByMedNos(req.getMedNos());
        if (CollectionUtils.isEmpty(medCaseInfoList)) {
            log.warn("medCaseUpDateStatus：未找到对应的ares客户号 channelNos：{}", req.getMedNos());
            return true;
        }
        //修改med_case_info表数据
        List<String> oldStatus;

        if (MedCaseStatus.RESOLVED.getCode().equals(req.getCaseStatus()) || MedCaseStatus.FILING.getCode().equals(req.getCaseStatus())) {
            oldStatus = Lists.newArrayList(MedCaseStatus.FILING.getCode(), MedCaseStatus.RESOLVED_APPLYING.getCode());
        } else if (MedCaseStatus.EXPIRED.getCode().equals(req.getCaseStatus())) {
            oldStatus = Collections.singletonList(MedCaseStatus.FILING.getCode());
        } else {
            oldStatus = new ArrayList<>();
        }

        // 定义分组条件
        Predicate<MedCaseInfo> executableList = item -> oldStatus.contains(item.getCaseStatus());
        Predicate<MedCaseInfo> unExecutableList = item -> !executableList.test(item);

        // 使用groupingBy进行分组
        Map<Boolean, List<MedCaseInfo>> groupedItems = medCaseInfoList.stream()
                .collect(Collectors.groupingBy(executableList::test));

        List<MedCaseInfo> executableListData = groupedItems.get(true);
        List<MedCaseInfo> unExecutableListData = groupedItems.get(false);
        if (CollectionUtils.isNotEmpty(unExecutableListData)) {
            //说明有已经更改后的数据，需要剔除并且记录
            List<String> unExecutableMedNos = unExecutableListData.stream().map(MedCaseInfo::getMedNo).collect(Collectors.toList());
            log.warn("medCaseUpDateStatus：有已经更改的数据，请检查！medNos：{}", JSONObject.toJSONString(unExecutableMedNos));
        }
        if (CollectionUtils.isEmpty(executableListData)) {
            return true;
        }

        List<UpdateMedCaseInfoBo> medCaseInfos = new ArrayList<>();
        List<Long> recordIds = new ArrayList<>();
        List<CaseTurnRecord> turnRecords = new ArrayList<>();
        List<String> caseNumbers = new ArrayList<>();
        List<CaseInfo> caseInfos = new ArrayList<>();
        for (MedCaseInfo data : executableListData) {
            CaseInfoRecord byCaseNumber = plcCaseInfoRecordMapper.findByCaseNumber(data.getCaseNumber());
            UpdateMedCaseInfoBo bo = new UpdateMedCaseInfoBo();
            if (Objects.isNull(byCaseNumber)) {
                log.error("medCaseUpDateStatus：未找到对应的案件分案记录 caseNumber：{}", data.getCaseNumber());
                continue;
            } else {
                bo.setMedOperatorId(byCaseNumber.getCurrentCollectorId());
                bo.setMedOperatorName(byCaseNumber.getCurrentCollectorRealName());
                bo.setAssistOperatorId(byCaseNumber.getAssistCollectorId());
                bo.setAssistOperatorName(byCaseNumber.getAssistCollectorRealName());
                turnRecords.add(buildCaseTurnRecord(byCaseNumber, req, TurnProperty.MAJOR.name()));
                if (Objects.nonNull(byCaseNumber.getAssistCollectorId())) {
                    turnRecords.add(buildCaseTurnRecord(byCaseNumber, req, TurnProperty.ASSIST.name()));
                }
            }
            bo.setId(data.getId());
            bo.setCaseStatus(req.getCaseStatus());
            bo.setMedStatus(req.getMedStatus());
            bo.setOldCaseStatus(oldStatus);
            medCaseInfos.add(bo);
            recordIds.add(byCaseNumber.getId());
            caseNumbers.add(data.getCaseNumber());
            caseInfos.add(plcCaseInfoMapper.selectByCaseNumber(data.getCaseNumber()));
        }
        //可能会有一个及其特殊的情况，就是传过来的medNo再操作时，被其他请求已经修改过了
        if (CollectionUtils.isEmpty(recordIds)) {
            log.warn("medCaseUpDateStatus：所以的数据已经被更改 channelNos：{}", req.getMedNos());
            return true;
        }


        if (!MedCaseStatus.FILING.getCode().equals(req.getCaseStatus())) {
            //根据ares的caseNumber获取分案表中的数据，要删除对应的数据
            plcCaseInfoRecordMapper.deleteByPrimaryKeys(recordIds);
            plcCaseInfoRecordExtMapper.deleteByRecordIdList(recordIds);

            Condition<PlcLoanInfo> condition = new Condition<>(PlcLoanInfo.class);
            condition.and().andIn(PlcLoanInfo::getCaseNumber, caseNumbers);
            PlcLoanInfo plcLoanInfo = new PlcLoanInfo();
            plcLoanInfo.setOverDate(new Date());
            plcLoanInfo.setCollectionStatus("出催");
            plcLoanInfo.setUpdatedAt(new Date());
            plcLoanInfoMapper.updateByHints(plcLoanInfo, condition, new Hints<>().ignoreNullValue(true));

            //修改plc_case_info表
            updateCaseInfoOutStatus(caseInfos);

            //然后新增记录流水表数据
            if (CollectionUtils.isNotEmpty(turnRecords)) {
                plcCaseTurnRecordMapper.batchInsert(turnRecords);
            }
        }
        int res = medCaseInfoMapper.batchUpdateWithMedStatus(medCaseInfos);

        //发送站内信
        sendMsg(req.getMedNos());

        return true;
    }

    /**
     * 调解案件留案更新
     *
     * @param req req
     */
    @Transactional(rollbackFor = Exception.class)
    public void medCaseLeaveUpdate(MedCaseLeaveUpdateReq req) {
        List<String> medNoList = req.getMedNoList();
        Date medLeaveDate = req.getMedLeaveDate();
        // 条件
        Condition<MedCaseInfo> condition = new Condition<>(MedCaseInfo.class);
        condition.and().andIn(MedCaseInfo::getMedNo, medNoList);
        // 更新案件
        MedCaseInfo updateMedCaseInfo = new MedCaseInfo();
        updateMedCaseInfo.setMedExpiryDate(medLeaveDate);
        int row = medCaseInfoMapper.updateByHints(updateMedCaseInfo, condition, new Hints<>().ignoreNullValue(true));
        boolean isSuc = row == medNoList.size();
        if (!isSuc) {
            log.error("medCaseLeaveUpdate part fail,before:{},after:{},medNo:{}", medNoList.size(), row, medNoList);
        }
    }

    /**
     * 发送站内信
     *
     * @param medNos medNo集合
     */
    private void sendMsg(List<String> medNos) {
        // 查询
        MedCaseInfoExample example = new MedCaseInfoExample();
        MedCaseInfoExample.Criteria criteria = example.createCriteria();
        criteria.andMedNoIn(medNos);
        List<MedCaseInfo> medCaseInfos = medCaseInfoMapper.selectByExample(example);
        // 遍历
        for (MedCaseInfo data : medCaseInfos) {
            SendMsgNoticeDTO sendMsgNoticeDTO = new SendMsgNoticeDTO();
            sendMsgNoticeDTO.setCaseNumber(data.getCaseNumber());
            sendMsgNoticeDTO.setNoticeType(MsgNoticeType.TASK);
            sendMsgNoticeDTO.setUserId(Objects.nonNull(data.getMedOperatorId()) ? data.getMedOperatorId() : data.getAssistOperatorId());
            sendMsgNoticeDTO.setNoticeTime(new Date());
            // 过期
            if (MedCaseStatus.EXPIRED.getCode().equals(data.getCaseStatus())) {
                sendMsgNoticeDTO.setMsgType(NoticeMsgType.MED_CASE_EXPIRED);
                sendMsgNoticeDTO.setMsgName(NoticeMsgName.MED_CASE_EXPIRED);
                sendMsgNoticeDTO.setMsgContent("案件{ " + data.getMedNo() + " }已过期！");
            } else if (MedCaseStatus.RESOLVED.getCode().equals(data.getCaseStatus())) {
                // 结案
                sendMsgNoticeDTO.setMsgType(NoticeMsgType.MED_CASE_CLOSE);
                sendMsgNoticeDTO.setMsgName(NoticeMsgName.MED_CASE_CLOSE);
                sendMsgNoticeDTO.setMsgContent("案件{ " + data.getMedNo() + " }已结案！");
            } else {
                log.warn("medCaseUpDateStatus.sendMsg：非发送站内信状态，data：{}", JSONObject.toJSONString(data));
                continue;
            }
            // 发送消息
            msgNoticeProducer.sendMsgNotice(sendMsgNoticeDTO);
        }
    }

    /**
     * 更新案件转出状态
     *
     * @param caseInfos caseInfos
     */
    private void updateCaseInfoOutStatus(List<CaseInfo> caseInfos) {
        for (CaseInfo plcCaseInfo : caseInfos) {
            plcCaseInfo.setOverDate(new Date());
            plcCaseInfo.setRuleCode(null);
            plcCaseInfo.setRuleName(null);
            plcCaseInfo.setRuleCategory(null);
            plcCaseInfo.setCollectionStatus("出催");
            plcCaseInfo.setUpdatedAt(new Date());
            plcCaseInfo.setEntrustEndDate(null);
            plcCaseInfo.setEntrustDate(null);
            plcCaseInfo.setPreOutSourceId(plcCaseInfo.getOutsourceId());
            plcCaseInfo.setPreOutSourceName(plcCaseInfo.getOutsourceName());
            plcCaseInfo.setOutsourceId(null);
            plcCaseInfo.setOutsourceName(null);
            plcCaseInfo.setOutSourceCode(null);
            plcCaseInfo.setOuterSign((byte) 0);
            plcCaseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED.name());
            plcCaseInfoMapper.updateById(plcCaseInfo);
        }
    }

    /**
     * 构建案件转出记录
     *
     * @param caseInfoRecord caseInfoRecord
     * @param req            MedCaseUpdateStatusReq
     * @param turnProperty   主催/协催
     * @return CaseTurnRecord
     */
    private CaseTurnRecord buildCaseTurnRecord(CaseInfoRecord caseInfoRecord, MedCaseUpdateStatusReq req, String turnProperty) {
        String caseNumber = caseInfoRecord.getCaseNumber();
        String ruleCode = caseInfoRecord.getRuleCode();
        Date now = new Date();

        // 分案记录
        CaseTurnRecord record = new CaseTurnRecord();
        record.setCaseNumber(caseNumber);
        record.setCaseTurnTime(now);
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        record.setTurnGoal(TurnGoal.SHIFT_OUT.name());
        record.setTurnProperty(turnProperty);
        record.setOperatorId(req.getOperatorId());
        record.setOperatorRealName(req.getOperatorRealName());
        record.setRuleCode(ruleCode);
        if (MedCaseStatus.RESOLVED.getCode().equals(req.getCaseStatus())) {
            record.setTurnType(TurnType.MEDIATION_CLOSE.name());
        } else if (MedCaseStatus.EXPIRED.getCode().equals(req.getCaseStatus())) {
            record.setTurnType(TurnType.MEDIATION_OVERDUE.name());
        }
        //判断是主催还是协催
        if (TurnProperty.MAJOR.toString().equals(turnProperty)) {
            // 主催
            Long currentCollectorId = caseInfoRecord.getCurrentCollectorId();
            Date date = plcCaseTurnRecordMapper.queryLatestCreatedTimeByCollector(caseNumber, ruleCode, currentCollectorId, turnProperty);
            record.setCaseTurnInTime(date);
            record.setCurrentCollectorId(currentCollectorId);
            record.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
            record.setDeptId(caseInfoRecord.getCurrentDeptId());
            record.setDeptName(caseInfoRecord.getDeptName());
            record.setLeaveDueDate(caseInfoRecord.getCaseExpireDate());
        } else {
            // 协催
            Long assistCollectorId = caseInfoRecord.getAssistCollectorId();
            Date date = plcCaseTurnRecordMapper.queryLatestCreatedTimeByCollector(caseNumber, ruleCode, assistCollectorId, turnProperty);
            record.setCaseTurnInTime(date);
            record.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
            record.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
            record.setDeptId(caseInfoRecord.getAssistDeptId());
            record.setDeptName(caseInfoRecord.getAssistDeptName());
            record.setLeaveDueDate(caseInfoRecord.getAssistCaseExpireDate());
        }
        return record;
    }

    /**
     * 计算是否催收达成
     *
     * @param caseNumber caseNumber
     */
    public void calculateCollectionAchieve(String caseNumber) {
        //先根据caseNumber加锁
        String key = RedisLockKey.CALCULATE_COLLECTION_ACHIEVE.getCode() + caseNumber;
        boolean isLock = distributedLock.tryLock(key);
        if (isLock) {
            try {
                //因为走这段逻辑的caseNumber一定是shuhe下的,先判断是否在case_info中
                CaseInfo caseInfo = plcCaseInfoMapper.findByCaseNumberAndTenantCode(caseNumber, Tenant.SHUHE.getCode());
                if (Objects.isNull(caseInfo) || !CollectionStatus.IN.getDesc().equals(caseInfo.getCollectionStatus())) {
                    log.debug("calculateCollectionAchieve caseNumber no have caseInfo。 caseNumber:{}", caseNumber);
                    return;
                }                //再判断case_info_ext中是否已经为Y，如果是Y则直接返回

                PlcCollectionAchievementInfo info = plcCollectionAchievementInfoMapper.selectByCaseNumber(caseNumber);

                if (Objects.nonNull(info)) {
                    //如果ext为空或者为Y直接返回
                    log.debug("PlcCollectionAchievementInfo exist。 caseNumber:{}", caseNumber);
                    return;
                }
                //获取所有订单号
                List<String> orderNos = plcLoanInfoMapper.selectByCaseNumber(caseNumber);
                //为空就跳过
                if (CollectionUtils.isEmpty(orderNos)) {
                    log.debug("calculateCollectionAchieve caseNumber no have orderNos。 caseNumber:{}", caseNumber);
                    return;
                }
                //获取客户管制码
                String uid = caseInfo.getUid();

                CaseInfoReq caseInfoReq = new CaseInfoReq();
                caseInfoReq.setUid(uid);
                caseInfoReq.setLoanNoList(orderNos);
                caseInfoReq.setTenantCode(Tenant.SHUHE.getCode());
                //过滤掉资处类订单
                caseInfoReq.setFilterTagType(true);
                CaseInfoResp caseInfoResp = collectionChannelFeignClient.getCaseInfo(caseInfoReq);
                if (Objects.isNull(caseInfoResp)) {
                    log.warn("calculateCollectionAchieve caseInfoResp is null。 caseNumber:{}", caseNumber);
                    return;
                }
                String blockCode = caseInfoResp.getBlockCode();
                if (StringUtils.isEmpty(blockCode)) {
                    log.warn("calculateCollectionAchieve blockCode is null。 caseNumber:{}", caseNumber);
                    return;
                }
                //获取所有订单信息
                BillInfoByConditionReq req = new BillInfoByConditionReq();
                req.setTenantCode(Tenant.SHUHE.getCode());
                req.setLoanNos(orderNos);
                req.setRange("L");
                TnqBillRespFeignV2 tnqBillRespFeignV2 = collectionChannelFeignClient.getBillInfoByCondition(req);
                if (tnqBillRespFeignV2 == null) {
                    log.warn("calculateCollectionAchieve tnqBillRespFeignV2 is null。 caseNumber:{}", caseNumber);
                    return;
                }
                List<LoanInfoNewItemFeignV2> loanList = tnqBillRespFeignV2.getLoanList();
                if (CollectionUtils.isEmpty(loanList)) {
                    log.warn("calculateCollectionAchieve loanList is empty。 caseNumber:{}", caseNumber);
                    return;
                }
                //判断客户管制码是否在CBQAZESIK
                List<String> achieveBlockCodeList = configs.getCollectionAchieveBlockCode();
                boolean flag = true;
                if (achieveBlockCodeList.contains(blockCode)) {
                    //客户名下所有ares入催订单，均结清（即剩余应还金额=0）getBillInfo接口返回值中的unpaidAmt;
                    for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : loanList) {
                        //数据可能为空，如果为空，算不是达成
                        Integer unpaidAmt = loanInfoNewItemFeignV2.getUnpaidAmt();
                        if (unpaidAmt == null || unpaidAmt != 0) {
                            flag = false;
                            break;
                        }
                    }
                } else {
                    if (Constants.ZERO.toString().equals(caseInfo.getOverdueStatus())) {
                        //1-2、M0案件：客户名下所有ares入催订单，均逾期天数 < -7or结清（即逾期天数【overDueDays】< -7 or 剩余应还金额=0）；
                        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : loanList) {
                            Integer unpaidAmt = loanInfoNewItemFeignV2.getUnpaidAmt();
                            Integer overDueDays = loanInfoNewItemFeignV2.getOverDueDays();
                            if ((unpaidAmt == null || unpaidAmt != 0) && (overDueDays == null || overDueDays >= -7)) {
                                flag = false;
                                break;
                            }
                        }
                    } else {
                        //1-1、M1及以上案件：客户名下所有ares入催订单，均不逾期or结清（即逾期金额【overDueAmt】=0 or 剩余应还金额【unpaidAmt】=0）；
                        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : loanList) {
                            Integer unpaidAmt = loanInfoNewItemFeignV2.getUnpaidAmt();
                            Integer overDueAmt = loanInfoNewItemFeignV2.getOverDueAmt();
                            if ((unpaidAmt == null || unpaidAmt != 0) && (overDueAmt == null || overDueAmt != 0)) {
                                flag = false;
                                break;
                            }
                        }
                    }
                }
                //flag为true说明都符合条件，则更新case_info_ext的collection_achieve字段为Y
                if (flag) {
                    Date date = new Date();
                    PlcCollectionAchievementInfo plcCollectionAchievementInfo = new PlcCollectionAchievementInfo();
                    plcCollectionAchievementInfo.setCaseNumber(caseNumber);
                    plcCollectionAchievementInfo.setCreatedAt(date);
                    plcCollectionAchievementInfo.setUpdatedAt(date);
                    int insert = plcCollectionAchievementInfoMapper.insert(plcCollectionAchievementInfo);
                    if (insert == 0) {
                        log.warn("calculateCollectionAchieve insert plcCollectionAchievementInfo is fail。 caseNumber:{}", caseNumber);
                        return;
                    }
                    //修改成功之后，查看是否有当天是否有外呼
                    phoneStopCall(caseNumber);
                } else {
                    log.info("caseNumber is inappropriate。 caseNumber:{}", caseNumber);
                }
            } catch (Exception e) {
                log.warn("calculateCollectionAchieve is fail。 caseNumber:{}", caseNumber, e);
            } finally {
                distributedLock.unlock(key);
            }
        }
    }

    /**
     * 查看是否有当天是否有外呼
     *
     * @param caseNumber caseNumber
     */
    public void phoneStopCall(String caseNumber) {
        //不影响主流程
        List<PlcMultiCallStatus> plcMultiCallStatusList = plcMultiCallStatusMapper.selectByCaseNumber(caseNumber);
        if (CollectionUtils.isEmpty(plcMultiCallStatusList)) {
            //没有外呼所以不能向下执行
            return;
        }
        // 根据话务商分组
        List<PlcMultiCallStatus> yixunList = new ArrayList<>();
        List<PlcMultiCallStatus> heccList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(plcMultiCallStatusList)) {
            Map<String, List<PlcMultiCallStatus>> batchNumMap = plcMultiCallStatusList.stream().collect(Collectors.groupingBy(PlcMultiCallStatus::getBatchNum));
            for (Map.Entry<String, List<PlcMultiCallStatus>> batchNum : batchNumMap.entrySet()) {
                PlcMultiCallTask plcMultiCallTask = plcMultiCallTaskMapper.findByBusinessNo(batchNum.getKey());
                if (CallServiceType.HECC.getCode().equals(plcMultiCallTask.getTelService())) {
                    heccList.addAll(batchNum.getValue());
                } else {
                    yixunList.addAll(batchNum.getValue());
                }
            }

        }

        yixunList.stream().forEach(item -> {
            //请求亿迅
            try {
                if (StringUtils.isNotBlank(item.getCampaignId())) {
                    String url = baseUrl + configs.getYixunStopUrl() + item.getCampaignId() + "/" + item.getContValue();
                    log.debug("调用亿讯停呼任务请求地址：{}", url);
                    String response = HttpUtil.doGet(url);
                    log.info("调用亿讯停呼任务返回：{}", response);
                }
                item.setCodeStatus("4");
                item.setCallStatus("3");
                item.setUpdatedAt(new Date());
                plcMultiCallStatusMapper.updateByPrimaryKeySelective(item);
                PlcMultiCallStatus plcMultiCallStatusPending = plcMultiCallStatusMapper.findByBusinessNoPending(item.getBatchNum());
                if (plcMultiCallStatusPending == null) {
                    PlcMultiCallTask plcMultiCallTask = plcMultiCallTaskMapper.findByCampaignId(item.getCampaignId());
                    if (plcMultiCallTask != null && !StringUtils.equals(plcMultiCallTask.getStatus(), MultiCallTaskStatusEnum.FINISHED.name())) {
                        plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.FINISHED.name());
                        plcMultiCallTaskMapper.updateByPrimaryKeySelective(plcMultiCallTask);
                    }
                }
            } catch (Exception e) {
                log.warn("aresplus调用亿迅停呼任务异常", e);
            }
        });

        heccList.forEach(item -> {
            //请求呼叫中心
            try {
                if (StringUtils.isNotBlank(item.getCampaignId())) {
                    ResultDto<String> resultDto = ssgFeignClient.ssgStopCustomer(item.getCampaignId(), item.getContValue());
                    log.debug("调用呼叫中心停呼任务返回：{}", JSONObject.toJSONString(resultDto));
                }
                // 更新当前任务状态为已停止
                item.setCodeStatus("4");
                item.setCallStatus("3");
                item.setUpdatedAt(new Date());
                plcMultiCallStatusMapper.updateByPrimaryKeySelective(item);
                // 检查同批次是否还有待处理的任务
                PlcMultiCallStatus plcMultiCallStatusPending = plcMultiCallStatusMapper.findByBusinessNoPending(item.getBatchNum());
                if (plcMultiCallStatusPending == null) {
                    PlcMultiCallTask plcMultiCallTask = plcMultiCallTaskMapper.findByCampaignId(item.getCampaignId());
                    // 如果没有待处理任务，且当前任务对应的呼叫任务不为空且未完成，则结束整个呼叫任务
                    if (plcMultiCallTask != null && !StringUtils.equals(plcMultiCallTask.getStatus(), MultiCallTaskStatusEnum.FINISHED.name())) {
                        plcMultiCallTask.setStatus(MultiCallTaskStatusEnum.FINISHED.name());
                        plcMultiCallTaskMapper.updateByPrimaryKeySelective(plcMultiCallTask);
                        // 调用呼叫中心 ，停止任务， 触发结束逻辑
                        if (StringUtils.isNotBlank(plcMultiCallTask.getCampaignId())) {
                            ResultDto<String> resultDto = ssgFeignClient.ssgDelete(plcMultiCallTask.getCampaignId());
                            log.debug("调用呼叫中心结束任务返回：{}", JSON.toJSONString(resultDto));
                        }
                    }
                }
            } catch (Exception e) {
                log.error("调用呼叫中心停呼任务异常：{}", e);
            }
        });
    }

    /**
     * 批量更新案件是否催收成功
     *
     * @param caseNumbers caseNumbers
     */
    public void calculateCollectionAchieveList(List<String> caseNumbers) {
        caseNumbers.forEach(this::calculateCollectionAchieve);
    }

    /**
     * 添加案件黑名单
     *
     * @param req 黑名单添加请求
     * @return CommonResult<BlackCaseAddResp>
     */
    public CommonResult<BlackCaseAddResp> addBlackCase(BlackCaseAddReq req) {
        String caseNumber = req.getCaseNumber();
        String ts = req.getTs();
        String sign = req.getSign();
        // 验签
        boolean isValid = this.checkSign(caseNumber, ts, sign);
        if (!isValid) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "签名不合法");
        }
        // 查询案件信息
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
        if (caseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "案件不存在");
        }
        // 加锁
        String key = RedisLockKey.BLACK_CASE_ADD.getCode() + caseNumber;
        boolean isLock = distributedLock.tryLockV1(key, -1, -1);
        if (!isLock) {
            // 锁失败
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.BUSY_OPERATION_MSG);
        }
        try {
            // 检查是否已存在黑名单记录
            PlcCaseBlackListExample example = new PlcCaseBlackListExample();
            PlcCaseBlackListExample.Criteria criteria = example.createCriteria();
            criteria.andCaseNumberEqualTo(caseNumber);
            int count = plcCaseBlackListMapper.countByExample(example);
            if (count > 0) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该案件已在黑名单中");
            }
            // 构建黑名单记录
            String reason = req.getReason();
            PlcCaseBlackList plcCaseBlackList = new PlcCaseBlackList();
            plcCaseBlackList.setUid(caseInfo.getUid());
            plcCaseBlackList.setCaseNumber(caseNumber);
            plcCaseBlackList.setReason(reason);
            plcCaseBlackList.setTenantCode(caseInfo.getTenantCode());
            // 操作人
            BaseUserModel baseUserModel = req.getBaseUserModel();
            String userName = baseUserModel.getUserName();
            plcCaseBlackList.setCreatedBy(userName);
            plcCaseBlackList.setUpdatedBy(userName);
            plcCaseBlackListMapper.insertSelective(plcCaseBlackList);
            return CommonResultUtil.success();
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 删除案件黑名单
     *
     * @param req req
     * @return CommonResult<BlackCaseDelResp>
     */
    public CommonResult<BlackCaseDelResp> delBlackCase(BlackCaseDelReq req) {
        String caseNumber = req.getCaseNumber();
        String ts = req.getTs();
        String sign = req.getSign();
        // 验签
        boolean isValid = this.checkSign(caseNumber, ts, sign);
        if (!isValid) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "签名不合法");
        }
        // 加锁
        String key = RedisLockKey.BLACK_CASE_DEL.getCode() + caseNumber;
        boolean isLock = distributedLock.tryLockV1(key, -1, -1);
        if (!isLock) {
            // 锁失败
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.BUSY_OPERATION_MSG);
        }
        try {
            // 删除黑名单记录
            PlcCaseBlackListExample example = new PlcCaseBlackListExample();
            PlcCaseBlackListExample.Criteria criteria = example.createCriteria();
            criteria.andCaseNumberEqualTo(caseNumber);
            int deleteCount = plcCaseBlackListMapper.deleteByExample(example);
            if (deleteCount == 0) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该案件不在黑名单中");
            }
            return CommonResultUtil.success();
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 黑名单案件查询
     *
     * @param req req
     * @return CommonResult<BlackCaseCheckResp>
     */
    public CommonResult<BlackCaseCheckResp> checkBlackCase(BlackCaseCheckReq req) {
        String caseNumber = req.getCaseNumber();
        // 查询黑名单记录
        PlcCaseBlackListExample example = new PlcCaseBlackListExample();
        PlcCaseBlackListExample.Criteria criteria = example.createCriteria();
        criteria.andCaseNumberEqualTo(caseNumber);
        int count = plcCaseBlackListMapper.countByExample(example);
        // 构建响应
        BlackCaseCheckResp resp = new BlackCaseCheckResp();
        resp.setBlackCaseFlag(count > 0 ? CommonFlag.YES.getCodeStringValue() : CommonFlag.NO.getCodeStringValue());
        return CommonResultUtil.success(resp);
    }

    /**
     * 验签
     *
     * @param caseNumber 客户号
     * @param ts         时间戳
     * @param sign       签名
     * @return boolean true 合法 false 不合法
     */
    private boolean checkSign(String caseNumber, String ts, String sign) {
        // 签名:MD5(客户号+时间戳+盐)
        String commonMd5Key = configs.getCommonMd5Key();
        String input = caseNumber + ts + commonMd5Key;
        String md5 = encryptService.encryptByMd5(input);
        // 是否一致
        return sign.equals(md5);
    }

    /**
     * 匹配联系人
     *
     * @param req req
     * @return PersonalContactMatchResp
     */
    public PersonalContactMatchResp matchPersonalContact(PersonalContactMatchReq req) {
        String uid = req.getUid();
        String caseNumber = req.getCaseNumber();
        // 二者必须传其一
        if (StringUtils.isBlank(uid) && StringUtils.isBlank(caseNumber)) {
            return new PersonalContactMatchResp();
        }
        // 租户
        String tenantCode = req.getTenantCode();
        tenantCode = StringUtils.isBlank(tenantCode) ? Tenant.SHUHE.getCode() : tenantCode;
        if (StringUtils.isNotBlank(uid)) {
            // 优先uid
            caseNumber = plcCaseInfoMapper.selectCaseNumberByUid(uid, tenantCode);
            if (StringUtils.isBlank(caseNumber)) {
                // 未匹配上
                return new PersonalContactMatchResp();
            }
        } else {
            // 其次客户号
            uid = plcCaseInfoMapper.selectUidByCaseNumber(caseNumber);
            if (StringUtils.isBlank(uid)) {
                // 未匹配上
                return new PersonalContactMatchResp();
            }
        }
        PersonalContactMatchResp resp = new PersonalContactMatchResp();
        // 匹配联系人
        String phone = req.getPhone();
        // 优先匹配本人注册
        Long contId = personalContactMapper.selectIdByPhoneAndContactRelation(caseNumber, phone, cn.caijiajia.collectionbase.common.Constants.REGISTRATION_NUMBER);
        if (contId != null) {
            resp.setContId(contId.toString());
            return resp;
        }
        // 其次匹配其他
        contId = personalContactMapper.selectIdByPhoneExcludeRelation(caseNumber, phone, cn.caijiajia.collectionbase.common.Constants.REGISTRATION_NUMBER);
        if (contId == null) {
            return new PersonalContactMatchResp();
        }
        resp.setContId(contId.toString());
        return resp;
    }

    /**
     * 失联修复人工报送。
     *
     * <p>人工报送链路会先做经营计划策略校验；如果策略未放行或策略不可用，再走兜底校验，
     * 避免案件在“报送中”或“修复成功且未过期”期间被重复申请。</p>
     *
     * <p>无论上游接口最终成功还是失败，都会落一笔批次记录和一笔明细记录，
     * 供按钮态、结果查询和联系人展示链路复用。</p>
     *
     * <p>这里显式保留“拒绝也落库”的语义，避免工作台只能看到按钮不可点，
     * 却查不到这次失败或拒绝的上下文。</p>
     *
     * @param req 报送请求
     * @return 报送响应
     */
    @Transactional(rollbackFor = Exception.class)
    public LostContactSubmitResponse submitLostContact(LostContactSubmitRequest req) {
        log.info("失联修复报送开始, caseNumber: {}", req.getCaseNumber());

        LostContactSubmitResponse response = new LostContactSubmitResponse();
        String caseNumber = req.getCaseNumber();
        BaseUserModel userModel = req.getBaseUserModel();

        try {
            // 1. 查询案件信息
            CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
            if (caseInfo == null) {
                response.setSuccess(false);
                response.setMessage("案件不存在");
                return response;
            }

            // 2. 调用策略校验 (经营计划)
            StrategyCheckResult strategyResult = checkLostContactRepairStrategy(caseInfo, userModel);

            // 三种情况统一收口到同一条落表链路，避免策略拒绝和上游失败分散在不同状态口径里。
            // 1. 策略允许 -> 继续报送
            // 2. 策略拒绝 -> 落表并返回拒绝原因
            // 3. 策略异常 -> 兜底检查重复记录
            if (!strategyResult.isAllowed() && !strategyResult.isNeedFallback()) {
                // 策略拒绝,需要落表并返回拒绝原因
                response.setSuccess(false);
                response.setMessage(strategyResult.getRefuseMsg());
                // 不return,继续执行落表逻辑
            } else if (strategyResult.isNeedFallback()) {
                // 兜底逻辑: 检查是否有报送中或修复成功且未过期的记录
                List<PlcLostContactDetail> existingRecords =
                        plcLostContactDetailMapper.selectProcessingOrValidRecords(caseNumber);

                if (CollectionUtils.isNotEmpty(existingRecords)) {
                    response.setSuccess(false);
                    response.setMessage("失联辅助不能重复申请！");
                    return response;
                }
            }

            // 策略拒绝时跳过上游调用，但后续仍然按失败态落表，方便后续统一查询和排查。
            boolean skipRepairCall = !strategyResult.isAllowed() && !strategyResult.isNeedFallback();

            // 4. 生成批次号 (日期+时间戳)
            String batchNo = generateBatchNo();

            // 5. 获取客户身份证号和手机号 (策略拒绝时跳过)
            String identificationNo = null;
            String phone = null;
            Long contactId = -1L;

            String failReason = null;
            if (!skipRepairCall) {
                try {
                    // 平安报送要求身份证和手机号都使用实时取值，避免沿用陈旧缓存数据。
                    CustomerInfoReq customerInfoReq = new CustomerInfoReq();
                    customerInfoReq.setUid(caseInfo.getUid());

                    CustomerInfoRes customerInfoRes = customerFeignClientProxy.queryCustomerInfo(customerInfoReq);

                    PersonalContact personalContact = personalContactMapper.selectLatestSelfMobileByCaseNumber(caseNumber);
                    phone = personalContact != null ? personalContact.getContValue() : null;
                    contactId = personalContact != null ? personalContact.getId() : -1L;

                    if (customerInfoRes != null) {
                        identificationNo = customerInfoRes.getIdentificationNo();
                    }

                    // 这里不立即抛异常，而是先把失败原因挂到批次和明细上，方便后续统一追溯。
                    if (StringUtils.isBlank(identificationNo)) {
                        failReason = "客户身份证信息缺失，无法发起失联修复！";
                        response.setSuccess(false);
                        response.setMessage(failReason);
                        skipRepairCall = true;
                        log.error("获取客户身份证号失败, uid: {}, caseNumber: {}", caseInfo.getUid(), caseNumber);
                    } else if (StringUtils.isBlank(phone)) {
                        failReason = "客户手机号信息缺失，无法发起失联修复！";
                        response.setSuccess(false);
                        response.setMessage(failReason);
                        skipRepairCall = true;
                        log.error("获取客户手机号失败, uid: {}, caseNumber: {}", caseInfo.getUid(), caseNumber);
                    }

                } catch (Exception e) {
                    failReason = "获取客户信息失败: " + e.getMessage();
                    response.setSuccess(false);
                    response.setMessage(failReason);
                    skipRepairCall = true;
                    log.error("获取客户信息异常, uid: {}, error: {}", caseInfo.getUid(), e.getMessage(), e);
                }
            }

            // 6. 调用 collectionchannel 失联修复接口 (策略拒绝时跳过)
            boolean submitSuccess = false;
            if (!skipRepairCall) {
                try {
                    // 构建数据项
                    RepairLosserDataItem dataItem = new RepairLosserDataItem();
                    dataItem.setCid(caseNumber);
                    dataItem.setCardId(identificationNo); // 原始身份证号,collectionchannel会加密
                    dataItem.setPhone(phone); // 原始手机号,collectionchannel会加密

                    // 构建请求 (只需要 batchNo 和 dataList,userName/opCode/sig 由 collectionchannel 填充)
                    RepairLosserReq repairLosserReq = new RepairLosserReq();
                    repairLosserReq.setBatchNo(batchNo);
                    repairLosserReq.setDataList(Collections.singletonList(dataItem));

                    log.info("调用失联修复接口, batchNo: {}, caseNumber: {}", batchNo, caseNumber);
                    RepairLosserResp repairResp = collectionChannelFeignClient.repairLosser(repairLosserReq);

                    // 这里以平安业务码判断最终成功，不以 HTTP 是否成功直接代替业务成功。
                    if (isLostContactSubmitSuccess(repairResp)) {
                        submitSuccess = true;
                        log.info("失联修复接口调用成功, batchNo: {}, msg: {}", batchNo, repairResp.getMsg());
                    } else {
                        failReason = buildLostContactSubmitFailReason(repairResp);
                        log.error("失联修复接口调用失败, batchNo: {}, code: {}, msg: {}",
                                batchNo,
                                repairResp != null ? repairResp.getCode() : "null",
                                repairResp != null ? repairResp.getMsg() : "接口返回为空");
                    }

                } catch (Exception e) {
                    submitSuccess = false;
                    failReason = LOST_CONTACT_THIRD_PARTY_EXCEPTION_REASON;
                    log.error("失联修复接口调用异常, batchNo: {}, error: {}", batchNo, e.getMessage(), e);
                }
            } else {
                // 策略拒绝或前置取数失败都走这里，failReason 会作为批次失败原因一并落库。
                if (StringUtils.isBlank(failReason)) {
                    failReason = strategyResult.getRefuseMsg();
                }
                log.info("跳过补全接口调用, batchNo: {}, failReason: {}", batchNo, failReason);
            }

            // 上游接口成功则记为 PROCESSING，失败则直接落 FAILED，后续查询链路按这个状态判断。
            String batchStatus = submitSuccess ? LostContactRepairStatus.PROCESSING.getCode() : LostContactRepairStatus.FAILED.getCode();
            String batchFailReason = submitSuccess ? null : failReason;

            Date now = new Date(); // now

            // 先落批次，再落明细，保证同一批次的调用结果在库里可追溯。
            PlcLostContactBatch batch = new PlcLostContactBatch();
            batch.setBatchNo(batchNo);
            batch.setSupplierCode("PA"); // 供应商标识: PA-平安
            batch.setSubmitTime(now);
            batch.setStatus(batchStatus); // 根据调用结果设置: PROCESSING 或 FAILED
            batch.setFailReason(batchFailReason); // 失败时记录失败原因
            batch.setCreatedBy(userModel.getUserName());
            batch.setUpdatedBy(userModel.getUserName());
            batch.setCreatedAt(now);
            batch.setUpdatedAt(now);

            plcLostContactBatchMapper.insert(batch);
            log.info("批次记录插入成功, batchNo: {}, status: {}", batchNo, batchStatus);

            // 明细表按客户维度记录状态，供按钮态和联系人结果展示直接查询。
            PlcLostContactDetail detail = new PlcLostContactDetail();
            detail.setBatchNo(batchNo);
            detail.setUid(caseInfo.getUid());
            detail.setCaseNumber(caseNumber);
            detail.setContactId(contactId);
            detail.setSubmitTime(now);
            detail.setStatus(batchStatus); // 与批次表状态保持一致
            detail.setRepairType(null); // 初始无修复标示
            detail.setRepairSuccessTime(null);
            detail.setRepairExpireTime(null);
            detail.setCreatedBy(userModel.getUserName());
            detail.setUpdatedBy(userModel.getUserName());
            detail.setCreatedAt(now);
            detail.setUpdatedAt(now);

            plcLostContactDetailMapper.insert(detail);
            log.info("明细记录插入成功, batchNo: {}, caseNumber: {}, status: {}", batchNo, caseNumber, batchStatus);

            // 10. 构建返回响应
            response.setSuccess(submitSuccess); // 根据实际调用结果
            response.setBatchNo(batchNo);
            response.setStatus(batchStatus); // PROCESSING 或 FAILED
            response.setMessage(submitSuccess ? "失联修复报送成功" : failReason);

            log.info("失联修复报送完成, batchNo: {}, caseNumber: {}, success: {}", batchNo, caseNumber, submitSuccess);
            return response;

        } catch (Exception e) {
            log.error("失联修复报送失败, caseNumber: {}, error: {}", caseNumber, e.getMessage(), e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "系统异常，请联系管理员");
        }
    }

    /**
     * 调用经营计划策略校验是否允许失联修复。
     *
     * <p>返回三种结果：</p>
     * <ul>
     *   <li>allowed: 策略允许，直接放行</li>
     *   <li>refused: 策略拒绝，需要落表并返回拒绝原因</li>
     *   <li>fallback: 策略异常或配置缺失，走兜底逻辑</li>
     * </ul>
     *
     * @param caseInfo  案件信息
     * @param userModel 用户信息
     * @return 策略检查结果
     */
    private StrategyCheckResult checkLostContactRepairStrategy(CaseInfo caseInfo, BaseUserModel userModel) {
        String lostContactRepairBizKey = configs.getLostContactRepairConfig();
        try {
            if (StringUtils.isBlank(lostContactRepairBizKey)) {
                log.warn("失联修复策略bizKey未配置,跳过策略校验");
                return StrategyCheckResult.fallback(); // 配置不存在则走兜底逻辑
            }

            PlcUser plcUser = plcUserMapper.findByUserName(userModel.getUserName());

            // 构建策略请求
            Map<String, Object> params = new HashMap<>();
            params.put("uid", caseInfo.getUid());
            params.put("caseNumber", caseInfo.getCaseNumber());
            params.put("tenantCode", caseInfo.getTenantCode());
            params.put("operatorId", userModel.getUserId());
            params.put("userName", userModel.getUserName());
            params.put("workplace", plcUser == null ? null : plcUser.getJobMarket());
            params.put("ruleCode", caseInfo.getRuleCode());
            params.put("queueName", getLostContactQueueName(caseInfo.getRuleCode()));

            RunBizFlowReq runBizFlowReq = new RunBizFlowReq();
            runBizFlowReq.setUid(caseInfo.getUid());
            runBizFlowReq.setBizKey(lostContactRepairBizKey);
            runBizFlowReq.setBizSerial(caseInfo.getCaseNumber() + "_" + System.currentTimeMillis());
            runBizFlowReq.setFacts(params);

            // 调用策略
            RunBizFlowResp resp = collectionengineFeignClient.runBizFlow(runBizFlowReq);

            if (resp != null && resp.getFacts() != null) {
                Map<String, Object> result = resp.getFacts();
                String isAllowRepair = (String) result.get("is_allow_repair");

                if (StringUtils.isBlank(isAllowRepair)) {
                    log.error("策略返回缺少is_allow_repair字段, caseNumber: {}, facts: {}", caseInfo.getCaseNumber(), JSON.toJSONString(result));
                    return StrategyCheckResult.refused("系统异常，请联系管理员");
                }

                if ("Y".equalsIgnoreCase(isAllowRepair)) {
                    log.info("策略校验通过, 允许失联修复, caseNumber: {}", caseInfo.getCaseNumber());
                    return StrategyCheckResult.allowed();
                } else {
                    String refuseCode = (String) result.get("refuse_code");
                    String refuseMsg = (String) result.get("refuse_msg");

                    // 如果策略返回字段缺失，使用默认错误信息
                    if (StringUtils.isBlank(refuseMsg)) {
                        refuseMsg = "系统异常，请联系管理员";
                    }

                    log.warn("策略校验不通过, caseNumber: {}, refuseCode: {}, refuseMsg: {}",
                            caseInfo.getCaseNumber(), refuseCode, refuseMsg);
                    return StrategyCheckResult.refused(refuseMsg);
                }
            }

            // 返回体为空或 facts 为空都视为策略不可用，统一进入 fallback 兜底。
            log.warn("策略调用失败或返回结果为空, caseNumber: {}", caseInfo.getCaseNumber());
            return StrategyCheckResult.fallback();

        } catch (Exception e) {
            log.error("策略校验异常, caseNumber: {}, error: {}", caseInfo.getCaseNumber(), e.getMessage(), e);
            return StrategyCheckResult.fallback(); // 策略调用异常,走兜底逻辑
        }
    }

    /**
     * 失联修复动作报送（经营计划触发）。
     *
     * <p>这条链路和人工报送共用同一套批次表、明细表和上游报送接口，
     * 但不会再做一次经营计划策略校验，只做库表兜底，避免经营计划重复触发。</p>
     *
     * <p>动作报送更偏“执行器”角色：上游已经完成准入筛选，
     * 这里主要负责避免重复触发并把结果沉淀到统一库表。</p>
     *
     * @param req 报送请求
     * @return 报送响应
     */
    @Transactional(rollbackFor = Exception.class)
    public LostContactRepairActionResponse submitLostContactByAction(LostContactRepairActionRequest req) {
        String logPrefix = logCtx(req);
        log.info("失联修复动作报送开始, {}", logPrefix);

        LostContactRepairActionResponse response = new LostContactRepairActionResponse();
        String caseNumber = req.getCaseNumber();

        try {
            // 1. 查询案件信息
            CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
            if (caseInfo == null || !StringUtils.equals(caseInfo.getUid(), req.getUid())) {
                log.warn("客户号不存在或uid不匹配, {}", logPrefix);
                throw new CjjClientException(400, "客户号不存在");
            }

            // 经营计划动作已经经过上游筛选，这里只做最终兜底，避免同一案件被动作重复触发。
            List<PlcLostContactDetail> existingRecords =
                    plcLostContactDetailMapper.selectProcessingOrValidRecords(caseNumber);

            if (CollectionUtils.isNotEmpty(existingRecords)) {
                log.warn("已有失联修复记录，不支持重复发起, {}", logPrefix);
                throw new CjjClientException(400, "已有失联修复记录，不支持重复发起");
            }

            // 3. 生成批次号
            String batchNo = generateBatchNo();

            // 4. 获取客户身份证号和手机号
            String identificationNo = null;
            String phone = null;

            boolean skipRepairCall = false;
            Long contactId = -1L;

            String failReason = null;
            try {
                // 动作报送复用人工报送的证件和手机号取数逻辑，确保两条链路数据口径一致。
                CustomerInfoReq customerInfoReq = new CustomerInfoReq();
                customerInfoReq.setUid(caseInfo.getUid());

                CustomerInfoRes customerInfoRes = customerFeignClientProxy.queryCustomerInfo(customerInfoReq);

                PersonalContact personalContact = personalContactMapper.selectLatestSelfMobileByCaseNumber(caseNumber);
                phone = personalContact != null ? personalContact.getContValue() : null;

                if (customerInfoRes != null) {
                    identificationNo = customerInfoRes.getIdentificationNo();
                }

                // 动作报送同样需要把失败原因落库，不能直接在这里提前 return。
                if (StringUtils.isBlank(identificationNo)) {
                    failReason = "客户身份证信息缺失，无法发起失联修复！";
                    skipRepairCall = true;
                    log.error("获取客户身份证号失败, {}", logPrefix);
                } else if (StringUtils.isBlank(phone)) {
                    failReason = "客户手机号信息缺失，无法发起失联修复！";
                    skipRepairCall = true;
                    log.error("获取客户手机号失败, {}", logPrefix);
                }

                contactId = personalContact != null ? personalContact.getId() : -1L;
            } catch (Exception e) {
                failReason = "获取客户信息失败: " + e.getMessage();
                skipRepairCall = true;
                log.error("获取客户信息异常, {}, error: {}", logPrefix, e.getMessage(), e);
            }

            // 5. 调用 collectionchannel 失联修复接口
            boolean submitSuccess = false;
            if (!skipRepairCall) {
                try {
                    // 构建数据项
                    RepairLosserDataItem dataItem = new RepairLosserDataItem();
                    dataItem.setCid(caseNumber);
                    dataItem.setCardId(identificationNo); // 原始身份证号,collectionchannel会加密
                    dataItem.setPhone(phone); // 原始手机号,collectionchannel会加密

                    // 构建请求 (只需要 batchNo 和 dataList,userName/opCode/sig 由 collectionchannel 填充)
                    RepairLosserReq repairLosserReq = new RepairLosserReq();
                    repairLosserReq.setBatchNo(batchNo);
                    repairLosserReq.setDataList(Collections.singletonList(dataItem));

                    log.info("调用失联修复接口, batchNo: {}, {}", batchNo, logPrefix);
                    RepairLosserResp repairResp = collectionChannelFeignClient.repairLosser(repairLosserReq);

                    // 动作报送与人工报送统一只认 000 成功码，避免后续状态口径分叉。
                    if (isLostContactSubmitSuccess(repairResp)) {
                        submitSuccess = true;
                        log.info("失联修复接口调用成功, batchNo: {}, msg: {}", batchNo, repairResp.getMsg());
                    } else {
                        failReason = buildLostContactSubmitFailReason(repairResp);
                        log.error("失联修复接口调用失败, batchNo: {}, code: {}, msg: {}",
                                batchNo,
                                repairResp != null ? repairResp.getCode() : "null",
                                repairResp != null ? repairResp.getMsg() : "接口返回为空");
                    }

                } catch (Exception e) {
                    submitSuccess = false;
                    failReason = LOST_CONTACT_THIRD_PARTY_EXCEPTION_REASON;
                    log.error("失联修复接口调用异常, batchNo: {}, error: {}", batchNo, e.getMessage(), e);
                }
            } else {
                // 动作报送前置取数失败时同样保留 failReason，后续统一落 FAILED 状态。
                log.info("跳过补全接口调用, batchNo: {}, failReason: {}", batchNo, failReason);
            }

            // 动作报送和人工报送保持同样的状态语义，方便后续统一查状态。
            String batchStatus = submitSuccess ? LostContactRepairStatus.PROCESSING.getCode() : LostContactRepairStatus.FAILED.getCode();
            String batchFailReason = submitSuccess ? null : failReason;

            Date now = new Date();

            // 7. 记录批次表
            PlcLostContactBatch batch = new PlcLostContactBatch();
            batch.setBatchNo(batchNo);
            batch.setSupplierCode("PA");
            batch.setSubmitTime(now);
            batch.setStatus(batchStatus);
            batch.setFailReason(batchFailReason);
            batch.setCreatedBy("SYSTEM");
            batch.setUpdatedBy("SYSTEM");
            batch.setCreatedAt(now);
            batch.setUpdatedAt(now);

            plcLostContactBatchMapper.insert(batch);
            log.info("批次记录插入成功, batchNo: {}, status: {}", batchNo, batchStatus);

            // 8. 记录明细表
            PlcLostContactDetail detail = new PlcLostContactDetail();
            detail.setBatchNo(batchNo);
            detail.setUid(caseInfo.getUid());
            detail.setCaseNumber(caseNumber);
            detail.setContactId(contactId);
            detail.setSubmitTime(now);
            detail.setStatus(batchStatus);
            detail.setRepairType(null);
            detail.setRepairSuccessTime(null);
            detail.setRepairExpireTime(null);
            detail.setCreatedBy("SYSTEM");
            detail.setUpdatedBy("SYSTEM");
            detail.setCreatedAt(now);
            detail.setUpdatedAt(now);

            plcLostContactDetailMapper.insert(detail);
            log.info("明细记录插入成功, batchNo: {}, caseNumber: {}, status: {}", batchNo, caseNumber, batchStatus);

            // 9. 构建返回响应
            response.setBatchNo(batchNo);

            if (!submitSuccess) {
                log.warn("报送失败, batchNo={}, failReason={}, {}", batchNo, failReason, logPrefix);
                throw new CjjClientException(500, failReason);
            }

            log.info("失联修复动作报送完成, batchNo: {}, caseNumber: {}, success: {}", batchNo, caseNumber, submitSuccess);
            return response;

        } catch (CjjException e) {
            log.error("失联修复动作报送失败, {}, error={}", logPrefix, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("失联修复动作报送失败, {}, error={}", logPrefix, e.getMessage(), e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "失联修复动作报送失败");
        }
    }

    /**
     * 构建失联修复动作日志上下文。
     *
     * <p>用于统一格式化动作报送的关键参数，方便排查和追溯。</p>
     *
     * @param req 动作报送请求
     * @return 格式化的日志上下文字符串
     */
    private String logCtx(LostContactRepairActionRequest req) {
        return String.format(
                "caseNumber=%s uid=%s taskId=%s bizSerial=%s actionSerial=%s",
                req.getCaseNumber(),
                req.getUid(),
                req.getTaskId(),
                req.getBizSerial(),
                req.getActionSerial()
        );
    }

    /**
     * 判断失联修复上游接口是否返回成功。
     *
     * @param repairResp 上游接口响应
     * @return true-成功；false-失败或响应为空
     */
    private boolean isLostContactSubmitSuccess(RepairLosserResp repairResp) {
        return repairResp != null
                && PINAN_SUCCESS_CODE.equals(repairResp.getCode());
    }

    /**
     * 根据规则代码获取失联修复对应的队列名称。
     *
     * @param ruleCode 规则代码
     * @return 队列名称，不存在时返回 null
     */
    private String getLostContactQueueName(String ruleCode) {
        QueueRuleCodeVo queueRuleCodeVo = queueService.getQueueRuleCodeByRuleCode(ruleCode);
        return queueRuleCodeVo == null ? null : queueRuleCodeVo.getQueueName();
    }

    /**
     * 构建失联修复报送失败原因。
     *
     * <p>目前优先透传上游 msg，方便页面和日志直接看到供应商返回的原始失败原因。</p>
     *
     * @param repairResp 上游接口响应
     * @return 失败原因描述
     */
    private String buildLostContactSubmitFailReason(RepairLosserResp repairResp) {
        if (repairResp == null) {
            return "接口返回为空";
        }
        return repairResp.getMsg();
    }

    /**
     * 生成失联修复批次号。
     *
     * <p>批次号由时间戳和短 UUID 组成，既便于按时间排查，也能避免并发场景下冲突。</p>
     *
     * @return 批次号
     */
    private String generateBatchNo() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
        return sdf.format(new Date()) + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * 策略校验结果
     */
    private static class StrategyCheckResult {
        /**
         * 是否允许修复
         */
        private boolean allowed;
        /**
         * 是否需要兜底检查
         */
        private boolean needFallback;
        /**
         * 拒绝原因
         */
        private String refuseMsg;

        /**
         * 策略校验结果success
         *
         * @return 策略校验结果
         */
        public static StrategyCheckResult allowed() {
            StrategyCheckResult result = new StrategyCheckResult();
            result.allowed = true;
            result.needFallback = false;
            return result;
        }

        /**
         * 策略校验结果refused
         *
         * @param refuseMsg refuseMsg
         * @return 策略校验结果
         */
        public static StrategyCheckResult refused(String refuseMsg) {
            StrategyCheckResult result = new StrategyCheckResult();
            result.allowed = false;
            result.needFallback = false;
            result.refuseMsg = refuseMsg;
            return result;
        }

        /**
         * 策略校验结果fallback
         *
         * @return 策略校验结果
         */
        public static StrategyCheckResult fallback() {
            StrategyCheckResult result = new StrategyCheckResult();
            result.allowed = false;
            result.needFallback = true;
            return result;
        }

        public boolean isAllowed() {
            return allowed;
        }

        public boolean isNeedFallback() {
            return needFallback;
        }

        public String getRefuseMsg() {
            return refuseMsg;
        }
    }

}
