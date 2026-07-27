package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.collectionbase.algorithm.model.UserInfoModel;
import cn.caijiajia.collectionbase.req.ManualAllotRequest;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.request.CaseAllotReq;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.AresjobFeignClient;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.ManualCaseNumberModel;
import cn.fintecher.fplms.service.model.request.ManualAllotCaseRequest;
import cn.fintecher.fplms.service.model.response.HandleResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.resource.UserResource;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerEnum;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerFactory;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.handler.AlgorithmAbstractHandler;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.AllotInputDTO;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import cn.fintecher.fplms.service.utils.AllotCaseReqConvert;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 协催分配
 *
 * @Author: chenyuhu
 * @Date: 2021/7/29 11:44
 * @Description:
 */
@Service
public class ManualAllotForAssistService {

    private static final Logger logger = LoggerFactory.getLogger(ManualAllotForAssistService.class);

    @Autowired
    private MonthAllotRecordService monthAllotRecordService;

    @Autowired
    private AllotCaseService allotCaseService;

    @Autowired
    private UserResource managementClient;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @Autowired
    private CaseInfoRecordService caseInfoRecordService;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private MsgNoticeService msgNoticeService;
    @Autowired
    private HorizontalUltraViresAuth horizontalUltraViresAuth;

    @Autowired
    @Lazy
    private ManualAllotForAssistService interiorManualAllotForAssistService;

    @Autowired
    private AlgorithmHandlerFactory algorithmHandlerFactory;

    @Autowired
    private AresjobFeignClient aresjobFeignClient;

    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;
    @Resource
    private UserRepository userRepository;
    @Resource
    private Configs configs;


    /**
     * 电催和调解场景的协催手动分配案件
     * @param manualAllotCaseRequest 请求参数
     * @param caseInfos 待分配案件列表
     * @param operationUser 当前操作用户信息
     * @param ruleCode 算法的规则码
     * @param handlers 待分配的经办人列表
     */
    public void manualAllotCaseForAssist(ManualAllotCaseRequest manualAllotCaseRequest,
                                         List<CaseInfo> caseInfos,
                                         UserModel operationUser,
                                         RuleCode ruleCode,
                                         List<HandleResponse> handlers) {
        // 算法分配
        switch (manualAllotCaseRequest.getDistributionMode()) {
            case NUMBER_AVERAGE:
                //户数均分
                CaseAllotReq caseAllotReq = new CaseAllotReq();
                caseAllotReq.setAmountType(manualAllotCaseRequest.getAmountType());
                caseAllotReq.setDistributionMode(manualAllotCaseRequest.getDistributionMode().name());
                UserModel reqUserModel = UserModel.builder()
                        .userId(operationUser.getUserId())
                        .userName(operationUser.getUserName())
                        .realName(operationUser.getRealName())
                        .build();
                caseAllotReq.setUserModel(reqUserModel);
                caseAllotReq.setTurnProperty(TurnProperty.ASSIST.name());
                caseAllotReq.setRuleCategory(RuleCategory.TEL.name());
                caseAllotReq.setAssistDays(manualAllotCaseRequest.getAssistDays());
                List<String> caseNumberList = caseInfos.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList());
                caseAllotReq.setCaseNumbers(caseNumberList);
                caseAllotReq.setUserIds(handlers.stream().map(HandleResponse::getUserId).collect(Collectors.toList()));
                aresjobFeignClient.caseAllot(caseAllotReq);
                break;
            //户数注水
            case NUMBER_WATER:
                manualAllotNumberWaterForAssist(caseInfos, handlers, ruleCode, operationUser, manualAllotCaseRequest.getAssistDays());
                break;
            case NUMBER_AVERAGE_SLICING_ALGORITHM:
                // 户数均分-切片算法
                allotNumberAverageSlicingAlgorithmForAssist(caseInfos, handlers, ruleCode, operationUser, manualAllotCaseRequest.getAssistDays(), manualAllotCaseRequest.getAmountType());
                break;
            case NUM_AVG_SLICING_ALGORITHM_V2:
                this.allotNumberAverageSlicingAlgorithmForAssistV2(caseInfos, handlers, ruleCode, operationUser, manualAllotCaseRequest.getAssistDays(), manualAllotCaseRequest.getAmountType());
                break;
            // 户数均分随机蛇形分配算法(不考虑存量)
            case NUM_AVG_NOSTOCK_RANDOM_SNAKE:
                ManualAllotRequest allotRequest = AllotCaseReqConvert.toManualAllotRequest(manualAllotCaseRequest, caseInfos, handlers);
                caseInfoFeignClient.telManualAllot(allotRequest, operationUser.getToken());
                break;
            default:
                break;
        }
    }

    /**
     * 普通分配 - 户数注水
     *
     * @param caseInfoList
     * @param handlers
     * @param ruleCode
     */
    public void manualAllotNumberWaterForAssist(List<CaseInfo> caseInfoList,
                                                List<HandleResponse> handlers,
                                                RuleCode ruleCode,
                                                UserModel operationUser,
                                                Integer assistDays) {
        logger.info("开始进行协催手动分案(户数注水),案件数量：{},开始时间:{}", caseInfoList.size(), LocalDateUtils.getDateStr());
        /*
         * 分配数据模型
         **/
//        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        Map<Long, AllotRunningModel> allotModelMap = new HashMap<>();
        for (HandleResponse user : handlers) {
            AllotRunningModel preExecution = new AllotRunningModel();
            preExecution.setRuleCode(ruleCode.getRuleCode());
            preExecution.setHandleId(user.getId());
            preExecution.setCollectorCode(user.getEmployeeNumber());
            // 经办名下存量案件逾期总金额，已剔除经办名下案件与所选案件相同的案件
            preExecution.setStockOverdueMoney(caseInfoRecordService.handleStockOverdueMoneyForManual(caseInfoList, user.getId()));
//            distributeModels.add(preExecution);
            allotModelMap.put(user.getId(), preExecution);
        }
        Map<Long, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
//        List<Long> collectorIds = handlers.stream().map(HandleResponse::getUserId).collect(Collectors.toList());
//        BooleanBuilder allotBuilder = new BooleanBuilder();
//        QMonthAllocatedRecord qQueueAllocatedRec = QMonthAllocatedRecord.monthAllocatedRecord;
//        allotBuilder.and(qQueueAllocatedRec.allocatedYear.eq(LocalDateUtils.getCurrentYear()))
//                .and(qQueueAllocatedRec.allocatedMonth.eq(LocalDateUtils.getCurrentMonth()))
//                .and(qQueueAllocatedRec.ruleCode.eq(ruleCode.getRuleCode()))
//                .and(qQueueAllocatedRec.turnProperty.eq(TurnProperty.ASSIST))
//                .and(qQueueAllocatedRec.userId.in(collectorIds));
//        List<MonthAllocatedRecord> monthAllocatedRecords = IterableUtils.toList(monthAllocatedRecRepository.findAll(allotBuilder));
//        Map<Long, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
//        if (monthAllocatedRecords.size() > 0) {
//            monthAllocatedRecords.forEach(record -> {
//                queueAllocatedRecMap.put(record.getUserId(), record);
//            });
//        }
        // 将案件按逾期金额进行降序排序
        caseInfoList.sort(Comparator.comparing(CaseInfo::getTotalOverdueAmount).reversed());
        LinkedList<CaseInfo> caseInfoLinkedList = Lists.newLinkedList(caseInfoList);
        //进行分案
        numberWaterProcess(caseInfoLinkedList, allotModelMap, queueAllocatedRecMap, ruleCode);

        LinkedList<AllotRunningModel> runningModels = Lists.newLinkedList(allotModelMap.values());
        //处理分案中的数据
        dealWithAllotResult(runningModels, ruleCode, queueAllocatedRecMap, operationUser, assistDays);
        logger.info("普通手动分案,结束时间:{}", LocalDateUtils.getDateStr());
    }

    /**
     * 户数均分-切片算法
     *  @param caseInfoList  可分配客户信息
     * @param handlerList   分案开关为开启的经办信息
     * @param ruleCode      规则码信息
     * @param operationUser 当前操作人
     * @param assistDays    协催天数
     * @param amountType
     */
    public void allotNumberAverageSlicingAlgorithmForAssist(List<CaseInfo> caseInfoList, List<HandleResponse> handlerList, RuleCode ruleCode, UserModel operationUser,
                                                            Integer assistDays, String amountType) {
        logger.info("协催手动分案,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());

        LinkedList<HandleResponse> handleResponseLinkedList = new LinkedList<>(handlerList);
        LinkedList<AllotRunningModel> distributeModels = allotCaseService.initDistributeModel(caseInfoList, handleResponseLinkedList, ruleCode, "Assist");
        // 算法
        allotCaseService.distributeCase(caseInfoList, distributeModels, ruleCode);

        dealWithAllotResult(distributeModels, ruleCode, null, operationUser, assistDays);
        logger.info("协催手动分案,结束时间:{}", LocalDateUtils.getDateStr());
    }


    /**
     * 户数均分-切片算法
     *  @param caseInfoList  可分配客户信息
     * @param handlerList   分案开关为开启的经办信息
     * @param ruleCode      规则码信息
     * @param operationUser 当前操作人
     * @param assistDays    协催天数
     * @param amountType
     */
    public void allotNumberAverageSlicingAlgorithmForAssistV2(List<CaseInfo> caseInfoList, List<HandleResponse> handlerList, RuleCode ruleCode, UserModel operationUser,
                                                              Integer assistDays, String amountType) {
        logger.info("协催手动分案,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());

        LinkedList<HandleResponse> handleResponseLinkedList = new LinkedList<>(handlerList);
        LinkedList<AllotRunningModel> distributeModels = allotCaseService.initDistributeModel(caseInfoList, handleResponseLinkedList, ruleCode, "Assist");

        // 新算法
        AlgorithmAbstractHandler handler = algorithmHandlerFactory.getHandlerMap(AlgorithmHandlerEnum.NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_TEL.name());
        AllotInputDTO allotInputDTO = new AllotInputDTO();
        allotInputDTO.setCaseInfoList(caseInfoList);
        allotInputDTO.setRuleCode(ruleCode.getRuleCode());
        allotInputDTO.setDistributeModels(distributeModels);
        allotInputDTO.setAmountType(StringUtils.isBlank(amountType) ? AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType() : amountType);
        handler.dealAllot(allotInputDTO);

        dealWithAllotResult(distributeModels, ruleCode, null, operationUser, assistDays);
        logger.info("协催手动分案,结束时间:{}", LocalDateUtils.getDateStr());
    }

    public void numberWaterProcess(LinkedList<CaseInfo> caseInfoLinkedList,
                                   Map<Long, AllotRunningModel> allotModelMap,
                                   Map<Long, MonthAllocatedRecord> queueAllocatedRecMap,
                                   RuleCode ruleCode) {
        while (caseInfoLinkedList.size() > 0) {
            List<AllotRunningModel> allotRunningModels = allotRunningModels(allotModelMap);
            AllotRunningModel runningModel = allotRunningModels.get(0);
            AllotRunningModel allotRunningModel = allotModelMap.get(runningModel.getHandleId());
            CaseInfo caseInfo = caseInfoLinkedList.pollFirst();
            // 每次分配累加存量案件
            allotRunningModel.setStockOverdueMoney(allotRunningModel.getStockOverdueMoney().add(caseInfo.getTotalOverdueAmount()));
            caseInfoLinkedList.remove(caseInfo);
            allotModelMap.put(runningModel.getHandleId(), allotRunningModel);
            List<CaseInfo> alloted = allotRunningModel.getCaseInfo();
            alloted.add(caseInfo);
            allotRunningModel.setCaseInfo(alloted);
            // 月度记录
            monthAllotRecordService.allocatedRecData(caseInfo, allotRunningModel, queueAllocatedRecMap);
        }
    }

    private List<AllotRunningModel> allotRunningModels(Map<Long, AllotRunningModel> allotModelMap) {
        LinkedList<AllotRunningModel> runningModels = Lists.newLinkedList(allotModelMap.values());
        runningModels.sort(Comparator.comparing(AllotRunningModel::getStockOverdueMoney));
        return runningModels;
    }

    public void dealWithAllotResult(List<AllotRunningModel> distributedMode,
                                    RuleCode ruleCode,
                                    Map<Long, MonthAllocatedRecord> queueAllocatedRecMap,
                                    UserModel operationUser,
                                    Integer assistDays) {
        if (distributedMode.isEmpty()) {
            logger.info("协催分配未分配任何实体");
            return;
        }
        //将产生分配结果的数据过滤出来
        List<AllotRunningModel> hasDistributedMode = distributedMode.stream().filter(runMode -> !runMode.getCaseInfo().isEmpty()).collect(Collectors.toList());
        this.interiorManualAllotForAssistService.manualAllotDealWithAllotDataForAssist(hasDistributedMode, operationUser, assistDays);
    }

    /**
     * 对案件流转、月度、分案记录进行落库
     *
     * @param request       req
     * @param operationUser 规则码信息
     */
    @Transactional(rollbackFor = Exception.class)
    public List<String> manualCustomAllotCaseForAssist(ManualAllotCaseRequest request, UserModel operationUser) {
        Integer assistDays = request.getAssistDays();
        List<ManualCaseNumberModel> allotCases = request.getAllotCases();
        // by用户名分配
        Map<String, List<ManualCaseNumberModel>> caseGroupByUserName = allotCases.stream()
                // 未指定分配用户名的不分配
                .filter(caseNumberModel -> StringUtils.isNotBlank(caseNumberModel.getUserName()))
                .collect(Collectors.groupingBy(ManualCaseNumberModel::getUserName));
        if (caseGroupByUserName.isEmpty()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "上传分配文件，请至少填写1位用户");
        }
        // 所有经办
        Map<String, UserInfoModel> userModelMap = this.getUserInfoModelMap(caseGroupByUserName.keySet());
        // 校验分案系数
        int proportionZeroCount = userModelMap.values().stream().filter(userInfoModel -> BigDecimal.ZERO.compareTo(userInfoModel.getProportion()) == 0).collect(Collectors.toList()).size();
        if (proportionZeroCount == userModelMap.size()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "资源分案系数全部为0,不能进行分案");
        }
        // 分配结果数据
        List<CaseTurnRecord> insertCaseTrunRecordList = new ArrayList<>();
        List<CaseInfoRecord> updateCaseInfoRecordList = new ArrayList<>();
        List<String> updateCaseNumberList = new ArrayList<>();
        // 遍历分配
        caseGroupByUserName.forEach((userName, manualCaseNumberModelList) -> {
            // 获取分配用户信息
            UserInfoModel userInfoModel = userModelMap.get(userName);
            if (userInfoModel == null) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "待分配用户名：" + userName + "不存在");
            }
            // 分案系数为0，不分案
            if (BigDecimal.ZERO.compareTo(userInfoModel.getProportion()) == 0) {
                return;
            }
            // 遍历分配的案件
            manualCaseNumberModelList.forEach(manualCaseNumberModel -> {
                String caseNumber = manualCaseNumberModel.getCaseNumber();
                // 要更新的信息
                CaseInfo caseInfo = new CaseInfo();
                caseInfo.setCaseNumber(caseNumber);
                CaseInfoRecord updateCaseInfoRecord = new CaseInfoRecord();
                updateCaseInfoRecord.setCaseInfo(caseInfo);
                updateCaseInfoRecord.setAssistCollectorId(userInfoModel.getUserId());
                updateCaseInfoRecord.setAssistCollectorRealName(userInfoModel.getRealName());
                updateCaseInfoRecord.setAssistDeptId(userInfoModel.getDeptId());
                updateCaseInfoRecord.setAssistDeptCode(userInfoModel.getDeptCode());
                updateCaseInfoRecord.setAssistDeptName(userInfoModel.getDeptName());
                Optional<CaseInfoRecord> caseInfoRecordOptional = caseInfoRecordRepository.findOne(new BooleanBuilder().and(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseInfo.getCaseNumber())));
                if (caseInfoRecordOptional.isPresent()) {
                    CaseInfoRecord caseInfoRecordDb = caseInfoRecordOptional.get();
                    // 判断当前案件是否有协催，有协催则转出
                    if (Objects.nonNull(caseInfoRecordDb.getAssistCollectorId())) {
                        CaseTurnRecord insertCaseTurnRecord = this.shiftOutCaseTurnRecordForAssist(operationUser, caseInfoRecordDb, TurnType.MANUAL, TurnProperty.ASSIST, TurnGoal.SHIFT_OUT);
                        insertCaseTrunRecordList.add(insertCaseTurnRecord);
                        // 发送案件流转消息
                        msgNoticeService.sendMessageForCaseTurn(caseInfoRecordDb, false);
                    }
                    updateCaseInfoRecord.setCaseExpireDate(caseInfoRecordDb.getCaseExpireDate());
                    updateCaseInfoRecord.setRuleCode(caseInfoRecordDb.getRuleCode());
                }
                // 协催到期日期
                updateCaseInfoRecord.setAssistCaseExpireDate(this.assistCaseExpireDate(updateCaseInfoRecord.getCaseExpireDate(), assistDays));
                // 流水
                CaseTurnRecord insertCaseTurnRecord = this.shiftOutCaseTurnRecordForAssist(operationUser, updateCaseInfoRecord, TurnType.MANUAL, TurnProperty.ASSIST, TurnGoal.SHIFT_TO);
                // 汇总数据
                insertCaseTrunRecordList.add(insertCaseTurnRecord);
                updateCaseInfoRecordList.add(updateCaseInfoRecord);
                updateCaseNumberList.add(caseInfo.getCaseNumber());
            });
        });
        // 案件流转流水
        caseTurnRecordService.saveAllCaseTurnRecord(insertCaseTrunRecordList);
        logger.info("协催手动分案, 案件流转流水入库完成,size:{}", insertCaseTrunRecordList.size());
        // 更新协催信息
        caseInfoRecordService.updatedAssistInfo(updateCaseInfoRecordList);
        logger.info("协催手动分案，更新协催信息完成,size:{}", updateCaseInfoRecordList.size());
        return updateCaseNumberList;
    }

    /**
     * 获取用户分案相关信息
     *
     * @param userNameSet 用户名
     * @return Map<String, UserInfoModel>
     */
    private Map<String, UserInfoModel> getUserInfoModelMap(Set<String> userNameSet) {
        // 结果
        Map<String, UserInfoModel> userInfoMap = new HashMap<>(userNameSet.size());
        // 分组
        Lists.partition(new ArrayList<>(userNameSet), configs.getAresSqlBatchSize()).forEach(list -> {
            // 查询案件
            List<Object[]> userInfoList = userRepository.findAllotSimpleByUserName(list);
            if (CollectionUtils.isEmpty(userInfoList)) {
                return;
            }
            // 组装数据
            for (Object[] result : userInfoList) {
                UserInfoModel user = new UserInfoModel();
                user.setUserId(Long.parseLong(String.valueOf(result[0])));
                String userName = String.valueOf(result[1]);
                Object realName = result[2];
                if (realName != null) {
                    user.setRealName(String.valueOf(realName));
                }
                Object deptId = result[3];
                if (deptId != null) {
                    user.setDeptId(Long.parseLong(String.valueOf(deptId)));
                }
                Object deptCode = result[4];
                if (deptCode != null) {
                    user.setDeptCode(String.valueOf(deptCode));
                }
                Object deptName = result[5];
                if (deptName != null) {
                    user.setDeptName(String.valueOf(deptName));
                }
                Object proportion = result[6];
                if (proportion != null) {
                    user.setProportion(new BigDecimal(String.valueOf(proportion)));
                }
                userInfoMap.put(userName, user);
            }
        });
        return userInfoMap;
    }

    /**
     * 对案件流转、月度、分案记录进行落库
     *
     * @param distributedMode 分案模型
     * @param operationUser   规则码信息
     * @param assistDays      assistDays
     */
    @Transactional(rollbackFor = Exception.class)
    public void manualAllotDealWithAllotDataForAssist(List<AllotRunningModel> distributedMode, UserModel operationUser, Integer assistDays) {
        //所有经办
        List<UserModel> allUser = managementClient.getAllUserInfo(distributedMode);
        Map<Long, UserModel> userModelMap = allUser.stream().collect(Collectors.toMap(UserModel::getUserId, Function.identity(), (key1, key2) -> key2));
        List<CaseTurnRecord> caseTurnRecords = new ArrayList<>();
        List<CaseInfoRecord> updatedAssistInfo = new ArrayList<>();

        List<String> updateAuthIdList = new ArrayList<>();

        for (AllotRunningModel runDistributeModel : distributedMode) {
            List<CaseInfo> caseInfoList = runDistributeModel.getCaseInfo();
            UserModel handleInfo = userModelMap.get(runDistributeModel.getHandleId());
            if (Objects.isNull(handleInfo)) {
                continue;
            }
            caseInfoList.stream().forEach(caseInfo -> {
                CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
                caseInfoRecord.setCaseInfo(caseInfo);
                caseInfoRecord.setAssistCollectorId(handleInfo.getUserId());
                caseInfoRecord.setAssistCollectorRealName(handleInfo.getRealName());
                caseInfoRecord.setAssistDeptId(handleInfo.getDeptId());
                caseInfoRecord.setAssistDeptCode(handleInfo.getDeptCode());
                caseInfoRecord.setAssistDeptName(handleInfo.getDeptName());
                caseInfoRecord.setOperatorId(operationUser.getUserId());
                caseInfoRecord.setOperatorRealName(operationUser.getRealName());
                //caseInfoRecord.setRuleCode(caseInfo.getRuleCode());
                CaseInfoRecord record = new CaseInfoRecord();
                Optional<CaseInfoRecord> optional = caseInfoRecordRepository.findOne(new BooleanBuilder().and(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseInfo.getCaseNumber())));
                if (optional.isPresent()) {
                    record = optional.get();
                    // 判断当前案件是否有协催信息，有协催信息再记入一条转出流水
                    if (Objects.nonNull(record.getAssistCollectorId())) {
                        caseTurnRecords.add(shiftOutCaseTurnRecordForAssist(operationUser, record, TurnType.MANUAL, TurnProperty.ASSIST, TurnGoal.SHIFT_OUT));
                        // 发送案件流转消息
                        msgNoticeService.sendMessageForCaseTurn(record, false);
                    }
                    caseInfoRecord.setCaseExpireDate(record.getCaseExpireDate());
                }

                //协催到期日期
                caseInfoRecord.setAssistCaseExpireDate(assistCaseExpireDate(caseInfoRecord.getCaseExpireDate(), assistDays));
                caseInfoRecord.setRuleCode(record.getRuleCode());
                CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
                caseTurnRecord = shiftOutCaseTurnRecordForAssist(operationUser, caseInfoRecord, TurnType.MANUAL, TurnProperty.ASSIST, TurnGoal.SHIFT_TO);
                caseTurnRecords.add(caseTurnRecord);
                updatedAssistInfo.add(caseInfoRecord);

                updateAuthIdList.add(caseInfo.getCaseNumber());
            });
        }
        // 协催不处理月度分案
//        ArrayList<MonthAllocatedRecord> monthAllocatedRecords = Lists.newArrayList(queueAllocatedRecMap.values());
//        monthAllotRecordService.saveAllMonthAllotRecord(monthAllocatedRecords, ruleCode,TurnProperty.ASSIST);
//        logger.info("协催手动分案，月度分案记录入库完成");
        //案件流转流水
        caseTurnRecordService.saveAllCaseTurnRecord(caseTurnRecords);
        logger.info("协催手动分案, 案件流转流水入库完成");
        //更新协催信息
        caseInfoRecordService.updatedAssistInfo(updatedAssistInfo);
        //新增协催信息
        //caseInfoRecordService.insertAssistInfo(insertAssistInfo);
        logger.info("协催手动分案，更新协催信息完成");

        if (!updateAuthIdList.isEmpty()){
            // 删除老案件权限
            horizontalUltraViresAuth.updateCaseListAuth(updateAuthIdList);
            // 重新生成案件权限
            horizontalUltraViresAuth.createCaseListAuth(updateAuthIdList);
        }
    }

    /**
     * 案件转出流水
     *
     * @param operationUser 操作人
     * @param caseInfoRecord 案件记录
     * @param turnType 类型
     * @return
     */
    public CaseTurnRecord shiftOutCaseTurnRecordForAssist(UserModel operationUser,
                                                          CaseInfoRecord caseInfoRecord,
                                                          TurnType turnType,
                                                          TurnProperty turnProperty,
                                                          TurnGoal turnGoal) {
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        caseTurnRecord.setTurnType(turnType);
        caseTurnRecord.setTurnGoal(turnGoal);
        caseTurnRecord.setTurnProperty(turnProperty);
        caseTurnRecord.setOperatorRealName(operationUser.getRealName());
        caseTurnRecord.setOperatorId(operationUser.getUserId());
        caseTurnRecord.setLeaveDueDate(caseInfoRecord.getAssistCaseExpireDate());
        caseTurnRecord.setDeptId(caseInfoRecord.getAssistDeptId());
        caseTurnRecord.setDeptName(caseInfoRecord.getAssistDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        // 设置案件流转时间
        caseTurnRecordService.setCaseTurnInTime(caseTurnRecord);
        return caseTurnRecord;
    }


    /**
     * 计算协催到期时间
     *
     * @param caseExpireDate 留案到期日期
     * @param assistDays     协催天数
     * @return Date 日期
     */
    public Date assistCaseExpireDate(Date caseExpireDate, Integer assistDays) {
        Date now = new Date();
        Date assistDate = DateUtil.offsetDay(now, assistDays - 1);
        //如果留案到期日期为空，就是直接分配到协催，协催到期日期正常计算
        if (Objects.isNull(caseExpireDate)) {
            return assistDate;
        } else {
            // 若协催到期日大于当前案件留案到期日，则同留案到期日期
            if (assistDate.after(caseExpireDate)) {
                assistDate = caseExpireDate;
            }
        }
        return assistDate;
    }

}
