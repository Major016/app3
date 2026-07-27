package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.dao.PlcAssistRuleCodeDAO;
import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.collectionchannel.dao.AdsAppCollectPushAssistCaseDistributeDiDAO;
import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushAssistCaseDistributeDi;
import cn.caijiajia.aresjob.converter.CaseInfoConverter;
import cn.caijiajia.aresjob.enums.AssistDistributeErrorEnum;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.enums.ErrorResponseConstant;
import cn.caijiajia.aresjob.model.DistributeSaveDataDTO;
import cn.caijiajia.aresjob.util.DateUtils;
import cn.caijiajia.aresjob.util.INameConvertEnumUtils;
import cn.caijiajia.aresjob.util.JsonUtil;
import cn.caijiajia.aresplus.dto.enums.TurnGoal;
import cn.caijiajia.aresplus.dto.enums.TurnType;
import cn.caijiajia.aresplus.dto.enums.loan.CollectionStatus;
import cn.caijiajia.collectionbase.algorithm.AlgorithmHandle;
import cn.caijiajia.collectionbase.algorithm.AlgorithmStrategy;
import cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel;
import cn.caijiajia.collectionbase.algorithm.model.CaseInfoModel;
import cn.caijiajia.collectionbase.algorithm.model.DistributeContext;
import cn.caijiajia.collectionbase.algorithm.model.UserInfoModel;
import cn.caijiajia.collectionbase.enums.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CaseAssistAllotService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class CaseAssistDistributeService {
    @Resource
    private AdsAppCollectPushAssistCaseDistributeDiDAO adsAppCollectPushAssistCaseDistributeDiDAO;
    @Resource
    private PlcAssistRuleCodeDAO plcAssistRuleCodeDAO;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcDepartmentMapper plcDepartmentMapper;
    @Resource
    private PlcUserSchedulingMapper plcUserSchedulingMapper;
    @Resource
    private AlgorithmHandle algorithmHandle;
    @Resource
    private CaseInfoConverter caseInfoConverter;
    @Resource
    private CaseTurnRecordService caseTurnRecordService;
    @Resource
    protected DistributedLock distributedLock;

    /**
     * by规则码分案
     *
     * @param batchNo        批次号
     * @param tenantCode     租户Code
     * @param assistRuleCode 规则码
     * @return DistributeSaveDataDTO 分配结果需要保存的数据
     */
    public DistributeSaveDataDTO distributeByRuleCode(String batchNo, String tenantCode, String assistRuleCode) {
        // 查询当前规则码下所有待分配案件
        List<AdsAppCollectPushAssistCaseDistributeDi> dpAssistCaseDistributeDiList
                = adsAppCollectPushAssistCaseDistributeDiDAO.selectByParam(batchNo, tenantCode, assistRuleCode);
        if (CollectionUtils.isEmpty(dpAssistCaseDistributeDiList)) {
            log.error("dp case is empty,batchNo:{},tenantCode:{},assistRuleCode:{}", batchNo, tenantCode, assistRuleCode);
            throw new CjjServerException(ErrorResponseConstant.COMMON_CODE, "当前案件数据不存在，请检查dp规则码下的数据:" + assistRuleCode);
        }
        // 组装初始化结果集
        List<PlcAssistAllotResult> plcAssistAllotResultList = this.assembleAssistAllotInitResult(batchNo, dpAssistCaseDistributeDiList);
        // 转Map：key-caseNumber
        Map<String, PlcAssistAllotResult> caseNumberAndPlcAssistAllotResultMap = plcAssistAllotResultList.stream()
                .collect(Collectors.toMap(PlcAssistAllotResult::getCaseNumber,
                        item -> item,
                        (k1, k2) -> k2));
        // 协催规则码
        PlcAssistRuleCode plcAssistRuleCode = plcAssistRuleCodeDAO.selectByRuleCode(assistRuleCode, tenantCode);
        if (plcAssistRuleCode == null) {
            // 失败原因
            AssistDistributeErrorEnum assistDistributeErrorEnum = AssistDistributeErrorEnum.RULE_CODE_NOT_EXISTS;
            // 组装检查失败案件原因
            this.assembleAssistAllotFailResult(caseNumberAndPlcAssistAllotResultMap, caseNumberAndPlcAssistAllotResultMap.keySet(), assistDistributeErrorEnum);
            log.info("no case can distribute,assistRuleCode:{},assistDistributeErrorEnum:{}", assistRuleCode, assistDistributeErrorEnum);
            return DistributeSaveDataDTO.builder()
                    .distributeResult(false)
                    .insertPlcAssistAllotResultList(plcAssistAllotResultList)
                    .build();
        }
        // 所有可分配案件
        List<String> canAllotCaseNumberList = this.getCanAllotCaseNumber(plcAssistRuleCode, caseNumberAndPlcAssistAllotResultMap);
        // 是否还有可分配的案件
        if (CollectionUtils.isEmpty(canAllotCaseNumberList)) {
            log.info("no case need distribute,batchNo:{},assistRuleCode:{}", batchNo, assistRuleCode);
            return DistributeSaveDataDTO.builder()
                    .distributeResult(false)
                    .insertPlcAssistAllotResultList(plcAssistAllotResultList)
                    .build();
        }
        // 待分配的人员
        List<UserInfoModel> callAllotUserInfoModelList = this.getCanAllotUserInfoModel(plcAssistRuleCode);
        // 是否还有人员
        if (CollectionUtils.isEmpty(callAllotUserInfoModelList)) {
            // 失败原因
            AssistDistributeErrorEnum assistDistributeErrorEnum = AssistDistributeErrorEnum.RULE_CODE_HAS_NO_USER;
            // 组装检查失败案件原因
            this.assembleAssistAllotFailResult(caseNumberAndPlcAssistAllotResultMap, canAllotCaseNumberList, assistDistributeErrorEnum);
            log.info("no case need distribute,batchNo:{},assistRuleCode:{},assistDistributeErrorEnum:{}", batchNo, assistRuleCode, assistDistributeErrorEnum);
            return DistributeSaveDataDTO.builder()
                    .distributeResult(false)
                    .insertPlcAssistAllotResultList(plcAssistAllotResultList)
                    .build();
        }
        // 分配
        DistributeContext distributeContext = this.distributeByRuleCode(plcAssistRuleCode, canAllotCaseNumberList, callAllotUserInfoModelList);
        // 保存分案结果数据
        return this.assembleDistributeResult(distributeContext, plcAssistRuleCode, callAllotUserInfoModelList,
                plcAssistAllotResultList, caseNumberAndPlcAssistAllotResultMap);
    }

    /**
     * 处理户数均分随机蛇形分配逻辑
     *
     * @param plcAssistRuleCode 规则码
     * @param caseNumberList    案件
     * @param userModelList     人
     * @return DistributeContext
     */
    public DistributeContext distributeByRuleCode(PlcAssistRuleCode plcAssistRuleCode,
                                                  List<String> caseNumberList,
                                                  List<UserInfoModel> userModelList) {
        String ruleCode = plcAssistRuleCode.getRuleCode();
        String distributionMode = plcAssistRuleCode.getDistributionMode();
        String amountType = plcAssistRuleCode.getAmountType();
        // 待分配的案件
        List<PlcCaseInfo> plcCaseInfoList = plcCaseInfoMapper.selectByCaseNumberListForAllot(caseNumberList);
        // 转化数据
        List<CaseInfoModel> caseInfoModelList = caseInfoConverter.toCaseInfoModelList(plcCaseInfoList);
        // 上下文
        DistributeContext distributeContext = new DistributeContext();
        distributeContext.setCaseInfoList(caseInfoModelList);
        distributeContext.setAlgorithmType(INameConvertEnumUtils.convertToEnum(AlgorithmType.class, distributionMode));
        distributeContext.setAmountType(amountType);
        distributeContext.setRuleCode(ruleCode);
        // 执行分案
        AlgorithmStrategy algorithmStrategy = algorithmHandle.getStrategyImpl(distributeContext);
        algorithmStrategy.allot(distributeContext, userModelList);
        return distributeContext;
    }

    /**
     * 保存数据
     *
     * @param distributeContext                    分案上下文
     * @param plcAssistRuleCode                    规则码
     * @param userInfoModelList                    用户信息
     * @param plcAssistAllotResultList             分案结果
     * @param caseNumberAndPlcAssistAllotResultMap 协催分案结果Map
     */
    private DistributeSaveDataDTO assembleDistributeResult(DistributeContext distributeContext,
                                                           PlcAssistRuleCode plcAssistRuleCode,
                                                           List<UserInfoModel> userInfoModelList,
                                                           List<PlcAssistAllotResult> plcAssistAllotResultList,
                                                           Map<String, PlcAssistAllotResult> caseNumberAndPlcAssistAllotResultMap) {
        // 计算：协催到期日今日日期+N-1
        Integer expireDay = plcAssistRuleCode.getExpireDay();
        Date now = new Date();
        Date assistDate = DateUtils.addDays(DateUtils.getTimeAtEndOfDay(now), expireDay - 1);
        // 所有用户
        Map<Long, UserInfoModel> userModelMap = userInfoModelList.stream().collect(Collectors.toMap(UserInfoModel::getUserId, item -> item, (k1, k2) -> k2));
        // 要写入的流水
        List<PlcCaseTurnRecord> insertPlcCaseTurnRecordList = new ArrayList<>();
        // 要更新的案件分案记录
        List<PlcCaseInfoRecord> updatePlcCaseInfoRecordList = new ArrayList<>();
        // 遍历所有经办,汇总分案结果
        String ruleCode = distributeContext.getRuleCode();
        List<AllotRunningModel> allocatedUserList = distributeContext.getUserList();
        allocatedUserList.forEach(allotRunningModel -> {
            Long userId = allotRunningModel.getHandleId();
            // 分配到的案件
            List<CaseInfoModel> currentUserAllotCaseInfoList = allotRunningModel.getCaseInfo();
            // 是否分配到案件
            if (CollectionUtils.isEmpty(currentUserAllotCaseInfoList)) {
                log.info("current user not allot case,assistRuleCode:{},userId:{}", ruleCode, userId);
                return;
            }
            // 当前用户
            UserInfoModel userInfoModel = userModelMap.get(userId);
            if (userInfoModel == null) {
                log.error("allot case has no userInfoModel,assistRuleCode:{},userId:{}", ruleCode, userId);
                throw new CjjServerException(ErrorResponseConstant.COMMON_CODE, "当前用户数据不存在，请检查分配人员数据userId:" + userId);
            }
            // 获取案件分案记录
            List<String> caseNumberList = currentUserAllotCaseInfoList.stream().map(CaseInfoModel::getCaseNumber).distinct().collect(Collectors.toList());
            List<PlcCaseInfoRecord> plcCaseInfoRecordList = plcCaseInfoRecordMapper.findByCaseNumberList(caseNumberList);
            if (CollectionUtils.isEmpty(plcCaseInfoRecordList)) {
                log.error("allot case has no caseInfoRecord,assistRuleCode:{},caseNumberList:{}", ruleCode, caseNumberList);
                throw new CjjServerException(ErrorResponseConstant.COMMON_CODE, "当前规则码对应的案件，不存在分案记录，请检查规则码:" + ruleCode);
            }
            Map<String, PlcCaseInfoRecord> plcCaseInfoRecordMap = plcCaseInfoRecordList.stream().collect(Collectors.toMap(PlcCaseInfoRecord::getCaseNumber, item -> item, (k1, k2) -> k2));
            // 组装落表数据
            currentUserAllotCaseInfoList.forEach(caseInfoModel -> {
                String caseNumber = caseInfoModel.getCaseNumber();
                // 组装更新分案记录
                PlcCaseInfoRecord updatePlcCaseInfoRecord = new PlcCaseInfoRecord();
                // 获取分案记录
                PlcCaseInfoRecord plcCaseInfoRecord = plcCaseInfoRecordMap.get(caseNumber);
                if (plcCaseInfoRecord == null) {
                    log.error("allot case has no caseInfoRecord,assistRuleCode:{},caseNumber:{}", ruleCode, caseNumber);
                    throw new CjjServerException(ErrorResponseConstant.COMMON_CODE, "当前规则码对应的案件，不存在分案记录，请检查案件:" + caseNumber);
                }
                updatePlcCaseInfoRecord.setId(plcCaseInfoRecord.getId());
                // 协催字段
                updatePlcCaseInfoRecord.setAssistCollectorId(userInfoModel.getUserId());
                updatePlcCaseInfoRecord.setAssistCollectorRealName(userInfoModel.getRealName());
                updatePlcCaseInfoRecord.setAssistDeptId(userInfoModel.getDeptId());
                updatePlcCaseInfoRecord.setAssistDeptCode(userInfoModel.getDeptCode());
                updatePlcCaseInfoRecord.setAssistDeptName(userInfoModel.getDeptName());
                // 协催天数
                updatePlcCaseInfoRecord.setAssistCaseExpireDate(DateUtils.minDate(plcCaseInfoRecord.getCaseExpireDate(), assistDate));
                updatePlcCaseInfoRecord.setUpdatedAt(now);
                updatePlcCaseInfoRecordList.add(updatePlcCaseInfoRecord);
                // 判断当前案件是否已有协催，有协催则转出
                if (plcCaseInfoRecord.getAssistCollectorId() != null) {
                    // 转出流水
                    PlcCaseTurnRecord insertShiftOutCaseTurnRecord = this.assembleAssistAutoCaseTurnRecord(caseInfoModel, plcCaseInfoRecord, TurnGoal.SHIFT_OUT);
                    insertPlcCaseTurnRecordList.add(insertShiftOutCaseTurnRecord);
                }
                // 案件流水-转入
                PlcCaseTurnRecord insertShiftToCaseTurnRecord = this.assembleAssistAutoCaseTurnRecord(caseInfoModel, updatePlcCaseInfoRecord, TurnGoal.SHIFT_TO);
                insertPlcCaseTurnRecordList.add(insertShiftToCaseTurnRecord);
                // 组装协催分案记录-成功
                this.assembleAssistAllotSucResult(caseNumber, userId, caseNumberAndPlcAssistAllotResultMap);
            });
        });
        // 未分配的的案件，失败处理
        this.assembleAssistAllotFailResultWhenNotDistribute(plcAssistAllotResultList);
        // 返回结果
        return DistributeSaveDataDTO.builder()
                .distributeResult(true)
                .insertPlcCaseTurnRecordList(insertPlcCaseTurnRecordList)
                .updatePlcCaseInfoRecordList(updatePlcCaseInfoRecordList)
                .insertPlcAssistAllotResultList(plcAssistAllotResultList)
                .build();
    }

    /**
     * 获取可分配的案件号
     *
     * @param plcAssistRuleCode                    规则码信息
     * @param caseNumberAndPlcAssistAllotResultMap 协催分案结果Map
     * @return List<String> 可分配的案件号
     */
    private List<String> getCanAllotCaseNumber(PlcAssistRuleCode plcAssistRuleCode,
                                               Map<String, PlcAssistAllotResult> caseNumberAndPlcAssistAllotResultMap) {
        String assistRuleCode = plcAssistRuleCode.getRuleCode();
        // 所有案件
        List<String> caseNumberList = new ArrayList<>(caseNumberAndPlcAssistAllotResultMap.keySet());
        log.info("start filter case,assistRuleCode:{},size:{},caseNumberList:{}", assistRuleCode, caseNumberList.size(), caseNumberList);
        // 过滤案件
        // 1、案件的协催code 在 协催码配置表上，当前是 启用 状态；
        // 是否系统支持的算法
        String distributionMode = plcAssistRuleCode.getDistributionMode();
        if (!AlgorithmType.NUM_AVG_NOSTOCK_RANDOM_SNAKE.name().equals(distributionMode)) {
            // 失败原因
            AssistDistributeErrorEnum assistDistributeErrorEnum = AssistDistributeErrorEnum.RULE_CODE_DISTRIBUTION_MODE_NOT_SUPPORT;
            // 组装检查失败案件原因
            this.assembleAssistAllotFailResult(caseNumberAndPlcAssistAllotResultMap, caseNumberList, assistDistributeErrorEnum);
            log.info("no case can distribute,assistRuleCode:{},assistDistributeErrorEnum:{}", assistRuleCode, assistDistributeErrorEnum);
            return null;
        }
        // 规则码禁用
        if (CommonState.DISABLED.name().equals(plcAssistRuleCode.getStatus())) {
            // 失败原因
            AssistDistributeErrorEnum assistDistributeErrorEnum = AssistDistributeErrorEnum.RULE_CODE_DISABLE;
            // 组装检查失败案件原因
            this.assembleAssistAllotFailResult(caseNumberAndPlcAssistAllotResultMap, caseNumberList, assistDistributeErrorEnum);
            log.info("no case can distribute,assistRuleCode:{},assistDistributeErrorEnum:{}", assistRuleCode, assistDistributeErrorEnum);
            return null;
        }
        // 2、案件当前为入催状态
        Set<String> outCaseNumberSet = plcCaseInfoMapper.selectByCaseNumberAndCollectionStatus(caseNumberList, CollectionStatus.OUT.getDesc());
        if (CollectionUtils.isNotEmpty(outCaseNumberSet)) {
            // 失败原因
            AssistDistributeErrorEnum assistDistributeErrorEnum = AssistDistributeErrorEnum.OUT_COLLECTION;
            // 剔除
            caseNumberList.removeIf(outCaseNumberSet::contains);
            log.info("remove out case,assistRuleCode:{},size:{},caseNumberList after remove:{}", assistRuleCode, caseNumberList.size(), caseNumberList);
            // 组装检查失败案件原因
            this.assembleAssistAllotFailResult(caseNumberAndPlcAssistAllotResultMap, outCaseNumberSet, assistDistributeErrorEnum);
            // 是否还有案件
            if (CollectionUtils.isEmpty(caseNumberList)) {
                log.info("no case need distribute,assistRuleCode:{},assistDistributeErrorEnum:{}", assistRuleCode, assistDistributeErrorEnum);
                return null;
            }
        }
        // 3、案件当前并没有"案件停催"
        Set<String> stopCaseNumberSet = plcCaseInfoMapper.selectByCaseNumberAndStopCollectionStatus(caseNumberList, CommonFlag.YES.name());
        if (CollectionUtils.isNotEmpty(stopCaseNumberSet)) {
            // 失败原因
            AssistDistributeErrorEnum assistDistributeErrorEnum = AssistDistributeErrorEnum.STOP_COLLECTION;
            // 剔除
            caseNumberList.removeIf(stopCaseNumberSet::contains);
            log.info("remove stop case,assistRuleCode:{},size:{},caseNumberList after remove:{}", assistRuleCode, caseNumberList.size(), caseNumberList);
            // 组装检查失败案件原因
            this.assembleAssistAllotFailResult(caseNumberAndPlcAssistAllotResultMap, stopCaseNumberSet, assistDistributeErrorEnum);
            // 是否还有案件
            if (CollectionUtils.isEmpty(caseNumberList)) {
                log.info("no case need distribute,assistRuleCode:{},assistDistributeErrorEnum:{}", assistRuleCode, assistDistributeErrorEnum);
                return null;
            }
        }
        // 4、案件当前有主催经办
        Set<String> hasCurrentCollectUserCaseNumberSet = plcCaseInfoRecordMapper.selectHasCurrentCollectUserByCaseNumber(caseNumberList);
        Set<String> noCurrentCollectUserCaseNumberSet = caseNumberList.stream().filter(item -> !hasCurrentCollectUserCaseNumberSet.contains(item)).collect(Collectors.toSet());
        if (CollectionUtils.isNotEmpty(noCurrentCollectUserCaseNumberSet)) {
            // 失败原因
            AssistDistributeErrorEnum assistDistributeErrorEnum = AssistDistributeErrorEnum.NO_CURRENT_COLLECTOR_ID;
            // 剔除
            caseNumberList.removeIf(noCurrentCollectUserCaseNumberSet::contains);
            log.info("remove has not current collector case,assistRuleCode:{},size:{},caseNumberList after remove:{}", assistRuleCode, caseNumberList.size(), caseNumberList);
            // 组装检查失败案件原因
            this.assembleAssistAllotFailResult(caseNumberAndPlcAssistAllotResultMap, noCurrentCollectUserCaseNumberSet, assistDistributeErrorEnum);
        }
        return caseNumberList;
    }

    /**
     * 获取转换后的待分配经办信息
     *
     * @param plcAssistRuleCode 规则码
     * @return List<UserInfoModel>
     */
    public List<UserInfoModel> getCanAllotUserInfoModel(PlcAssistRuleCode plcAssistRuleCode) {
        String assistRuleCode = plcAssistRuleCode.getRuleCode();
        // 1、必须在职&人员类型
        // 资源的人员类型
        String userType = plcAssistRuleCode.getUserType();
        String[] userTypeArr = userType.split(Constants.COMMA_EN);
        // 在职状态
        String userStatus = UserStatus.ONTHEJOB.name();
        // 分案系数
        BigDecimal proportion = BigDecimal.ZERO;
        List<PlcUser> plcUserList = plcUserMapper.selectSimpleByUserTypeAndUserStatusAndProportion(Arrays.asList(userTypeArr), userStatus, proportion);
        if (CollectionUtils.isEmpty(plcUserList)) {
            log.info("no user by userType and userStatus,assistRuleCode:{},userType:{},userStatus:{}", assistRuleCode, userType, userStatus);
            return null;
        }
        log.info("user by userType and userStatus,assistRuleCode:{},userType:{},userStatus:{},userList:{}", assistRuleCode, userType, userStatus, JsonUtil.writeValueAsString(plcUserList));
        // 2、必须按照规则码匹配
        List<Long> allDeptIdList = plcUserList.stream().map(PlcUser::getDeptId).distinct().collect(Collectors.toList());
        // 资源的机构类型
        String ruleCategory = plcAssistRuleCode.getRuleCategory();
        String[] ruleCategoryArr = ruleCategory.split(Constants.COMMA_EN);
        List<PlcDepartment> plcDepartmentList = plcDepartmentMapper.selectSimpleByIdAndDeptType(allDeptIdList, Arrays.asList(ruleCategoryArr));
        if (CollectionUtils.isEmpty(plcDepartmentList)) {
            log.info("no dept by ruleCategory,assistRuleCode:{},ruleCategory:{}", assistRuleCode, ruleCategory);
            return null;
        }
        Set<Long> deptIdSet = plcDepartmentList.stream().map(PlcDepartment::getId).collect(Collectors.toSet());
        plcUserList.removeIf(plcUser -> !deptIdSet.contains(plcUser.getDeptId()));
        if (CollectionUtils.isEmpty(plcUserList)) {
            log.info("no user by filter dept,assistRuleCode:{},ruleCategory:{}", assistRuleCode, ruleCategory);
            return null;
        }
        log.info("user by filter dept,assistRuleCode:{},ruleCategory:{},userList:{}", assistRuleCode, ruleCategory, JsonUtil.writeValueAsString(plcUserList));
        // 3、资源的排班
        String schedulingType = plcAssistRuleCode.getSchedulingType();
        // 仅限排班
        if (SchedulingType.SCHEDULING_ONLY.getCode().equals(schedulingType)) {
            List<Long> userIdList = plcUserList.stream().map(PlcUser::getId).collect(Collectors.toList());
            // 今天0点
            Date today = DateUtils.getTimeAtStartOfDay(new Date());
            // 今日仅排班，无排休的人
            Set<Long> onWorkAndNoRestUserIdSet = this.getOnWorkAndNotRestUserIdSet(userIdList, today);
            log.info("user by filter scheduling,assistRuleCode:{},onWorkAndNoRestUserIdSet:{}", assistRuleCode, onWorkAndNoRestUserIdSet);
            plcUserList.removeIf(plcUser -> !onWorkAndNoRestUserIdSet.contains(plcUser.getId()));
        }
        // 包含排班
        if (SchedulingType.SCHEDULING_INCLUDE.getCode().equals(schedulingType)) {
            List<Long> userIdList = plcUserList.stream().map(PlcUser::getId).collect(Collectors.toList());
            // 今天0点
            Date today = DateUtils.getTimeAtStartOfDay(new Date());
            // 今日排班的人（可能半班、全班）
            Set<Long> onWorkUserIdSet = plcUserSchedulingMapper.selectWorkUserIdByUserId(userIdList, today);
            log.info("user by filter scheduling,assistRuleCode:{},onWorkUserIdSet:{}", assistRuleCode, onWorkUserIdSet);
            plcUserList.removeIf(plcUser -> !onWorkUserIdSet.contains(plcUser.getId()));
        }
        // 可分配的人组装数据
        if (CollectionUtils.isEmpty(plcUserList)) {
            log.info("no user by filter scheduling,assistRuleCode:{},schedulingType:{}", assistRuleCode, schedulingType);
            return null;
        }
        log.info("user by filter scheduling,assistRuleCode:{},schedulingType:{},userList:{}", assistRuleCode, schedulingType, JsonUtil.writeValueAsString(plcUserList));
        // 机构信息
        Map<Long, PlcDepartment> departmentMap = plcDepartmentList.stream().collect(Collectors.toMap(PlcDepartment::getId, v -> v, (k1, k2) -> k1));
        // 组装数据
        return plcUserList.stream().map(plcUser -> {
            UserInfoModel userInfoModel = new UserInfoModel();
            userInfoModel.setUserId(plcUser.getId());
            userInfoModel.setHandCode(plcUser.getEmployeeNumber());
            userInfoModel.setRealName(plcUser.getRealName());
            userInfoModel.setDeptId(plcUser.getDeptId());
            // 机构信息
            PlcDepartment plcDepartment = departmentMap.get(plcUser.getDeptId());
            if (plcDepartment == null) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "组装待分配人员信息错误，请检查部门数据！");
            }
            userInfoModel.setDeptCode(plcDepartment.getDeptCode());
            userInfoModel.setDeptName(plcDepartment.getDeptName());
            userInfoModel.setProportion(plcUser.getProportion());
            return userInfoModel;
        }).collect(Collectors.toList());
    }

    /**
     * 获取今日仅排班，无排休的人
     *
     * @param userIdList     用户Id
     * @param schedulingDate 排班日期
     * @return Set<Long>
     */
    private Set<Long> getOnWorkAndNotRestUserIdSet(List<Long> userIdList, Date schedulingDate) {
        // 今日所有人的排班
        List<PlcUserScheduling> todayUserSchedulingList = plcUserSchedulingMapper.selectSimpleByUserId(userIdList, schedulingDate);
        // 仅排班，无排休的人
        return todayUserSchedulingList.stream().filter(userScheduling -> {
            // 包含排班的人
            boolean isWork = this.isUserWork(userScheduling);
            // 包含排休的人
            boolean isRest = this.isUserRest(userScheduling);
            return isWork && !isRest;
        }).map(PlcUserScheduling::getUserId).collect(Collectors.toSet());
    }

    /**
     * 今日包含排班的人
     *
     * @param userScheduling 用户排班信息
     * @return boolean true 是 false 否
     */
    private boolean isUserWork(PlcUserScheduling userScheduling) {
        String scheduling = userScheduling.getScheduling();
        String schedulingOther = userScheduling.getSchedulingOther();
        String remake = userScheduling.getRemake();
        // 包含上班的人
        return CommonFlag.YES.getCodeStringValue().equals(scheduling) ||
                // 加班
                (CommonFlag.YES.getCodeStringValue().equals(schedulingOther) && Constants.SCHEDULE_OVER_TIME_REMARK.equals(remake));
    }

    /**
     * 今日包含排休的人
     *
     * @param userScheduling 用户排班信息
     * @return boolean true 是 false 否
     */
    private boolean isUserRest(PlcUserScheduling userScheduling) {
        // 排休
        String schedulingRest = userScheduling.getSchedulingRest();
        // 年假
        String annualLeave = userScheduling.getAnnualLeave();
        // 事假
        String compassionateLeave = userScheduling.getCompassionateLeave();
        // 病假
        String sickLeave = userScheduling.getSickLeave();
        // 其他
        String schedulingOther = userScheduling.getSchedulingOther();
        // 备注
        String remake = userScheduling.getRemake();
        // 是否今日排休
        return CommonFlag.YES.getCodeStringValue().equals(schedulingRest)
                // 年假
                || CommonFlag.YES.getCodeStringValue().equals(annualLeave)
                // 事假
                || CommonFlag.YES.getCodeStringValue().equals(compassionateLeave)
                // 病假
                || CommonFlag.YES.getCodeStringValue().equals(sickLeave)
                // 其他：排休的情况
                || (CommonFlag.YES.getCodeStringValue().equals(schedulingOther) && !Constants.SCHEDULE_OVER_TIME_REMARK.equals(remake));
    }

    /**
     * 构建协催自动分配案件流转记录
     *
     * @param caseInfoModel     案件信息
     * @param plcCaseInfoRecord 分案结果
     * @param turnGoal          动作
     * @return plcCaseTurnRecord 转入转出流水
     */
    public PlcCaseTurnRecord assembleAssistAutoCaseTurnRecord(CaseInfoModel caseInfoModel,
                                                              PlcCaseInfoRecord plcCaseInfoRecord,
                                                              TurnGoal turnGoal) {

        Date now = new Date();
        PlcCaseTurnRecord plcCaseTurnRecord = new PlcCaseTurnRecord();
        plcCaseTurnRecord.setCaseNumber(caseInfoModel.getCaseNumber());
        plcCaseTurnRecord.setCaseTurnTime(now);
        plcCaseTurnRecord.setCurrentCollectorId(plcCaseInfoRecord.getAssistCollectorId());
        plcCaseTurnRecord.setCurrentCollectorName(plcCaseInfoRecord.getAssistCollectorRealName());
        plcCaseTurnRecord.setDeptId(plcCaseInfoRecord.getAssistDeptId());
        plcCaseTurnRecord.setDeptName(plcCaseInfoRecord.getAssistDeptName());
        // 流转类型
        plcCaseTurnRecord.setTurnGoal(turnGoal.name());
        // 流转动作
        plcCaseTurnRecord.setTurnType(TurnType.AUTOMATIC.name());
        // 流转属性信息
        plcCaseTurnRecord.setTurnProperty(TurnProperty.ASSIST.name());
        plcCaseTurnRecord.setLeaveDueDate(plcCaseInfoRecord.getAssistCaseExpireDate());
        plcCaseTurnRecord.setRuleCode(caseInfoModel.getRuleCode());
        plcCaseTurnRecord.setOperatorId(0L);
        plcCaseTurnRecord.setOperatorRealName(Constants.SYSTEM_STR);
        // 重要：设置入案时间
        plcCaseTurnRecord.setCreatedAt(now);
        plcCaseTurnRecord.setUpdatedAt(now);
        caseTurnRecordService.setCaseTurnInTime(plcCaseTurnRecord);
        return plcCaseTurnRecord;
    }

    /**
     * 组装协催分案结果-初始化
     *
     * @param batchNo                      批次号
     * @param dpAssistCaseDistributeDiList Dp案件
     * @return List<PlcAssistAllotResult>
     */
    private List<PlcAssistAllotResult> assembleAssistAllotInitResult(String batchNo,
                                                                     List<AdsAppCollectPushAssistCaseDistributeDi> dpAssistCaseDistributeDiList) {
        return dpAssistCaseDistributeDiList.stream()
                .map(item -> this.assembleAssistAllotInitResult(batchNo, item))
                .collect(Collectors.toList());
    }

    /**
     * 组装协催分案结果-成功
     *
     * @param batchNo                                 批次号
     * @param adsAppCollectPushAssistCaseDistributeDi 协催分案数据
     * @return PlcAssistAllotResult
     */
    private PlcAssistAllotResult assembleAssistAllotInitResult(String batchNo,
                                                               AdsAppCollectPushAssistCaseDistributeDi adsAppCollectPushAssistCaseDistributeDi) {
        PlcAssistAllotResult plcAssistAllotResult = new PlcAssistAllotResult();
        plcAssistAllotResult.setBatchNo(batchNo);
        plcAssistAllotResult.setUid(adsAppCollectPushAssistCaseDistributeDi.getUid());
        plcAssistAllotResult.setCaseNumber(adsAppCollectPushAssistCaseDistributeDi.getCaseNumber());
        plcAssistAllotResult.setAssistRuleCode(adsAppCollectPushAssistCaseDistributeDi.getAssistRuleCode());
        plcAssistAllotResult.setStatus(CommonTaskStatus.INIT.getCode());
        plcAssistAllotResult.setTenantCode(Tenant.SHUHE.getCode());
        return plcAssistAllotResult;
    }

    /**
     * 组装协催分案结果-成功
     *
     * @param caseNumber                           案件号
     * @param userId                               用户Id
     * @param caseNumberAndPlcAssistAllotResultMap 协催分案结果Map
     */
    private void assembleAssistAllotSucResult(String caseNumber,
                                              Long userId,
                                              Map<String, PlcAssistAllotResult> caseNumberAndPlcAssistAllotResultMap) {
        PlcAssistAllotResult plcAssistAllotResult = caseNumberAndPlcAssistAllotResultMap.get(caseNumber);
        plcAssistAllotResult.setStatus(CommonTaskStatus.SUCCESS.getCode());
        plcAssistAllotResult.setUserId(userId);
    }

    /**
     * 组装协催分案结果-失败
     *
     * @param caseNumberAndPlcAssistAllotResultMap 协催分案结果Map
     * @param checkErrorCaseNumbers                检查异常的案件
     * @param assistDistributeErrorEnum            异常原因
     */
    private void assembleAssistAllotFailResult(Map<String, PlcAssistAllotResult> caseNumberAndPlcAssistAllotResultMap,
                                               Collection<String> checkErrorCaseNumbers,
                                               AssistDistributeErrorEnum assistDistributeErrorEnum) {
        checkErrorCaseNumbers.forEach(caseNumber -> {
            // 分案结果
            PlcAssistAllotResult plcAssistAllotResult = caseNumberAndPlcAssistAllotResultMap.get(caseNumber);
            // 填写失败的分案结果
            plcAssistAllotResult.setStatus(CommonTaskStatus.FAIL.getCode());
            plcAssistAllotResult.setFailReason(assistDistributeErrorEnum.getDesc());
        });
    }

    /**
     * 组装协催分案结果-未分案案件，默认失败
     *
     * @param plcAssistAllotResultList 协催分案结果
     */
    private void assembleAssistAllotFailResultWhenNotDistribute(List<PlcAssistAllotResult> plcAssistAllotResultList) {
        plcAssistAllotResultList.stream()
                // 过滤出未分案的案件
                .filter(plcAssistAllotResult -> CommonTaskStatus.INIT.getCode().equals(plcAssistAllotResult.getStatus()))
                .forEach(plcAssistAllotResult -> {
                    // 填写失败的分案结果
                    plcAssistAllotResult.setStatus(CommonTaskStatus.FAIL.getCode());
                    plcAssistAllotResult.setFailReason(AssistDistributeErrorEnum.ALGORITHM_NO_DISTRIBUTE_CASE.getDesc());
                });
    }
}
