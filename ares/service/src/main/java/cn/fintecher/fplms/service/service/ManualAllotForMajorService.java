package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.collectionbase.req.ManualAllotRequest;
import cn.caijiajia.collectionengine.common.constant.StopCollectionStatusEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.request.CaseAllotReq;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.QResource;
import cn.fintecher.fplms.entity.managentment.QRoleResource;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.feign.AresjobFeignClient;
import cn.fintecher.fplms.service.listener.ManualAllotCaseListener;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.ManualCaseNumberModel;
import cn.fintecher.fplms.service.model.request.ManualAllotCaseRequest;
import cn.fintecher.fplms.service.model.response.HandleResponse;
import cn.fintecher.fplms.service.model.response.ManualAllotCaseParseResp;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.resource.UserResource;
import cn.fintecher.fplms.service.service.casedistribute.AllocatedCaseService;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerEnum;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerFactory;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.handler.AlgorithmAbstractHandler;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.AllotInputDTO;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.utils.AlgorithmUtils;
import cn.fintecher.fplms.service.service.casedistribute.impl.NumberAverageSliceNoStockAlgorithmImpl;
import cn.fintecher.fplms.service.service.casedistribute.impl.WaterInjectionAlgorithmImpl;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import cn.fintecher.fplms.service.service.enums.CollectionStatus;
import cn.fintecher.fplms.service.utils.AllotCaseReqConvert;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.exception.ExcelCommonException;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 普通分配
 *
 * @Author: chenyuhu
 * @Date: 2021/7/20 18:00
 * @Description:
 */
@Service
@Slf4j
public class ManualAllotForMajorService {

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private JPAQueryFactory jpaQueryFactory;

    @Autowired
    private RuleCodeRepository ruleCodeRepository;

    @Autowired
    private MonthAllocatedRecRepository monthAllocatedRecRepository;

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
    private CaseInfoService caseInfoService;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private TelCaseTransferService telCaseTransferService;

    @Autowired
    private ManualAllotForAssistService manualAllotForAssistService;

    @Autowired
    private MsgNoticeService msgNoticeService;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private HorizontalUltraViresAuth horizontalUltraViresAuth;

    @Resource(name = "numberAverageSliceNoStockAlgorithmImpl")
    private NumberAverageSliceNoStockAlgorithmImpl numberAverageSliceNoStockAlgorithm;

    @Autowired
    private AllocatedCaseService allocatedCaseService;

    @Resource(name = "waterInjectionAlgorithmImpl")
    private WaterInjectionAlgorithmImpl waterInjectionAlgorithm;

    @Autowired
    private Configs configs;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private AlgorithmHandlerFactory algorithmHandlerFactory;
    @Autowired
    private AresjobFeignClient aresjobFeignClient;
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;

    @Autowired
    @Lazy
    private ManualAllotForMajorService interiorManualAllotForMajorService;

    @Autowired
    private PlcAiCaseTurnRecordService plcAiCaseTurnRecordService;

    @Autowired
    private PlcAiCaseTurnRecordRepository plcAiCaseTurnRecordRepository;


    @Autowired
    private CaseInfoRecordExtRepository caseInfoRecordExtRepository;

    /**
     * 处理上传的excel，返回caseNumbers
     *
     * @return
     */
    public ManualAllotCaseParseResp caseNumbersExcel(MultipartFile file, boolean isCheckTeamCase, UserModel userModel) {
        String excelType = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);
        if (!Objects.equals(excelType, "xlsx")) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "文件格式不正确,请下载最新分配模板");
        }
        // 解析的数据
        List<ManualCaseNumberModel> manualCaseNumberModelList;
        ManualAllotCaseListener manualAllotCaseListener = new ManualAllotCaseListener();
        try {
            // 读取
            EasyExcel.read(file.getInputStream(), ManualCaseNumberModel.class, manualAllotCaseListener)
                    .sheet().doRead();
            manualCaseNumberModelList = manualAllotCaseListener.getManualCaseNumberModelList();
            // 解析结果
        } catch (Exception e) {
            log.error("excel解析失败", e);
            if (e instanceof ExcelCommonException) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "文件解析失败,请重新上传");
            }
            if (e instanceof ExcelDataConvertException) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "文件数据转换有误,请确保数据正确性");
            }
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "System error");
        }
        // 校验并组装返回
        return this.checkAndAssembleCaseParseResp(manualCaseNumberModelList, isCheckTeamCase, userModel);
    }

    /**
     * 处理分配的客户信息
     *
     * @param manualAllotCaseRequest
     * @return
     */
    public List<CaseInfo> dealWithCaseInfo(ManualAllotCaseRequest manualAllotCaseRequest) {
        // 案件信息集合
        List<CaseInfo> caseInfoList;
        QCaseInfo caseInfo = QCaseInfo.caseInfo;
        if (manualAllotCaseRequest.getIsFullData() && Objects.nonNull(manualAllotCaseRequest.getTelAllCasePoolRequestBaseBase())) {
            BooleanBuilder builder = manualAllotCaseRequest.getTelAllCasePoolRequestBaseBase().generateCaseSearchForUrgingBuilder();
            //展示部分停催
            this.buildQueryBuilder(builder);
            caseInfoList = jpaQueryFactory.select(
                    Projections.bean(CaseInfo.class,
                            caseInfo.caseNumber,
                            caseInfo.totalOverdueAmount,
                            caseInfo.overdueDays,
                            caseInfo.ruleCode
                    )
            ).from(caseInfo).where(builder).fetchResults().getResults();
        } else {
            BooleanBuilder booleanBuilder = new BooleanBuilder();
            booleanBuilder.and(caseInfo.caseNumber.in(manualAllotCaseRequest.getCaseNumbers()));
            booleanBuilder.and(caseInfo.stopCollectionStatus.eq("NO").or(caseInfo.ruleCode.in(configs.getAresRuleCodes())));
            caseInfoList = IterableUtils.toList(caseInfoRepository.findAll(booleanBuilder));

        }
        return caseInfoList;
    }

    public BooleanBuilder buildQueryBuilder(BooleanBuilder queryBuilder){
        List<String> codes = configs.getAresRuleCodes();
        log.info("ares_rule_code:{}",codes);
        if(ObjectUtil.isNotEmpty(codes)){
            queryBuilder.and(QCaseInfo.caseInfo.stopCollectionStatus.eq("NO").or(
                    QCaseInfo.caseInfo.ruleCode.in(codes)
            ));
        }else {
            queryBuilder.and(QCaseInfo.caseInfo.stopCollectionStatus.eq("NO"));//停催状态为否
        }
        return  queryBuilder;
    }

    /**
     * 电催进行手动分案
     *
     * @param manualAllotCaseRequest
     */
    public void manualAllotCase(ManualAllotCaseRequest manualAllotCaseRequest, UserModel userModel) {
        // 准备案件
        List<String> caseNumbers = manualAllotCaseRequest.getCaseNumbers();
        List<ManualCaseNumberModel> allotCases = manualAllotCaseRequest.getAllotCases();
        if (!CollectionUtils.isEmpty(allotCases)) {
            caseNumbers = allotCases.stream().map(ManualCaseNumberModel::getCaseNumber).collect(Collectors.toList());
            manualAllotCaseRequest.setCaseNumbers(caseNumbers);
        }
        if (CollectionUtils.isEmpty(caseNumbers)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请选择需要分配的案件");
        }
        // 是否协催分配，指定案件客户分配
        String customAllot = manualAllotCaseRequest.getCustomAllot();
        if (CommonFlag.YES.name().equals(customAllot) && Objects.equals(manualAllotCaseRequest.getTurnProperty(), TurnProperty.ASSIST)) {
            // 指定客户分配
            List<String> updateCaseNumberList = manualAllotForAssistService.manualCustomAllotCaseForAssist(manualAllotCaseRequest, userModel);
            // 刷新案件权限
            horizontalUltraViresAuth.refreshCaseAuth(updateCaseNumberList);
            return;
        }
        //客户信息
        List<CaseInfo> caseInfoList = dealWithCaseInfo(manualAllotCaseRequest);
        log.info("manualAllotCase caseInfoList.size:{}", caseInfoList.size());
        //规则码信息
        RuleCode ruleCode = new RuleCode();
        if (Objects.equals(manualAllotCaseRequest.getTurnProperty(), TurnProperty.MAJOR)) {
            Optional<RuleCode> optional = ruleCodeRepository.findById(manualAllotCaseRequest.getRuleId());
            if (!optional.isPresent()) {
                log.info("规则码不存在，{}", manualAllotCaseRequest.getRuleId());
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "规则码不存在");
            }
            ruleCode = optional.get();
        }
        //催收员信息
        List<HandleResponse> handlers = new ArrayList<>(manualAllotCaseRequest.getHandleResponses());
        // 判断分案系数是否全部为0
        if (Boolean.TRUE.equals(this.proportionAllNull(handlers))) {
            log.info("资源分案系数全部为0,不能进行分案");
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "资源分案系数全部为0,不能进行分案");
        }
        switch (manualAllotCaseRequest.getTurnProperty()) {
            //普通分配 需要考虑分案开关和排班
            case MAJOR:
                //当前规则码下的催收资源过滤（排班开关、参与分案、用户开关）
                List<User> users = allotCaseService.collectionFiltration(handlers.stream().map(HandleResponse::getUserId).collect(Collectors.toList()));
                log.info("勾选的资源通过参与分案过滤后数量为：{}", users.size());
                if (users.isEmpty()) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "勾选的资源未参与分案");
                }
                /**
                 * 如果当前规则码的留案日期类型是逾期天数N天，需要判断N是否大于此规则码下最大逾期天数
                 * 小于案件最大逾期天数则不分案
                 */
                if (Objects.equals(ruleCode.getLockEndDate(), LockEndDate.OVERDUE_DAYS)) {
                    CaseInfo caseInfo = caseInfoList.stream().sorted(Comparator.comparing(CaseInfo::getOverdueDays).reversed()).collect(Collectors.toList()).get(0);
                    if (ruleCode.getExpireDay() < caseInfo.getOverdueDays()) {
                        log.info("留案到期类型：{}，设置逾期天数小于规则码下案件的最大逾期天数，不能进行手动分配", ruleCode.getLockEndDate());
                        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "留案到期类型为逾期天数，当前设置逾期天数小于规则码下案件的最大逾期天数，不能进行手动分配");
                    }
                }
                handlers = allotCaseService.handleResponses(users);
                break;
            //协催分配
            case ASSIST:
                break;
            default:
        }
        // 分配案件
        switch (manualAllotCaseRequest.getTurnProperty()) {
            //普通分配
            case MAJOR:
                manualAllotCaseForMajor(manualAllotCaseRequest, caseInfoList, userModel, ruleCode, handlers);
                break;
            //协催分配
            case ASSIST:
                manualAllotForAssistService.manualAllotCaseForAssist(manualAllotCaseRequest, caseInfoList, userModel, ruleCode, handlers);
                break;
            default:
        }
    }

    /**
     * 普通分配
     *
     * @param manualAllotCaseRequest 手动分配案件参数
     * @param caseInfos              需要分配的客户信息
     * @param operationUser          当前操作用户信息
     */
    public void manualAllotCaseForMajor(ManualAllotCaseRequest manualAllotCaseRequest,
                                        List<CaseInfo> caseInfos,
                                        UserModel operationUser,
                                        RuleCode ruleCode,
                                        List<HandleResponse> handlers) {
        switch (manualAllotCaseRequest.getDistributionMode()) {
            case NUMBER_AVERAGE:
                CaseAllotReq caseAllotReq = new CaseAllotReq();
                caseAllotReq.setRuleCode(ruleCode.getRuleCode());
                UserModel reqUserModel = UserModel.builder()
                        .userId(operationUser.getUserId())
                        .userName(operationUser.getUserName())
                        .realName(operationUser.getRealName())
                        .build();
                caseAllotReq.setUserModel(reqUserModel);
                caseAllotReq.setTurnProperty(TurnProperty.MAJOR.name());
                caseAllotReq.setRuleCategory(RuleCategory.TEL.name());
                caseAllotReq.setDistributionMode(manualAllotCaseRequest.getDistributionMode().name());
                caseAllotReq.setAmountType(manualAllotCaseRequest.getAmountType());
                List<String> caseNumberList = caseInfos.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList());
                caseAllotReq.setCaseNumbers(caseNumberList);
                caseAllotReq.setUserIds(handlers.stream().map(HandleResponse::getUserId).collect(Collectors.toList()));
                aresjobFeignClient.caseAllot(caseAllotReq);
                break;
            //户数注水
            case NUMBER_WATER:
                manualAllotNumberWaterForMajor(caseInfos, handlers, ruleCode, operationUser);
                break;
            case NUMBER_AVERAGE_SLICING_ALGORITHM:
                // 户数均分-切片算法
                allotNumberAverageSlicingAlgorithmForMajor(caseInfos, handlers, ruleCode, operationUser);
                break;
            case INJECTION_ALGORITHM:
                //注水线算法
                LinkedList<AllotRunningModel> allocatedUsers = waterInjectionAlgorithm.execute(ruleCode, caseInfos, buildUser(handlers));
                allocatedCaseService.saveAllotCaseInfo(ruleCode, null, operationUser, null, allocatedUsers, null);
                break;
            case NUMBER_AVERAGE_SLICE_NO_STOCK:
                //户数均分(切片不考虑存量)
                LinkedList<AllotRunningModel> allocatedUserList = numberAverageSliceNoStockAlgorithm.executeForManual(ruleCode, caseInfos, buildUser(handlers));
                allocatedCaseService.saveAllotCaseInfo(ruleCode, null, operationUser, null, allocatedUserList, null);
                break;
            case NUM_AVG_SLICING_ALGORITHM_V2:
                this.allotNumberAverageSlicingAlgorithmForMajorV2(caseInfos, handlers, ruleCode, operationUser, manualAllotCaseRequest.getAmountType());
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

    private LinkedList<User> buildUser(List<HandleResponse> handleResponses) {
        return handleResponses.stream().map(e -> {
            User user = new User();
            BeanUtils.copyProperties(e, user);
            return user;
        }).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * 普通分配 - 户数均分
     *
     * @param caseInfoList
     * @param handlers
     * @param ruleCode
     */
    public void manualAllotNumberAverageForMajor(List<CaseInfo> caseInfoList,
                                                 List<HandleResponse> handlers,
                                                 RuleCode ruleCode,
                                                 UserModel operationUser,
                                                 String amountType) {
        log.info("开始进行普通手动分案(户数均分),规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());
        // 案件数量
        int distributeSize = caseInfoList.size();
        // 将规则代码内本次需要分案的案件按照金额由大到小的顺序排序。
        caseInfoList = caseInfoList.stream().sorted(Comparator.comparing(caseInfo -> this.getAmountByType(amountType, caseInfo))).collect(Collectors.toList());
        Collections.reverse(caseInfoList);

        LinkedList<CaseInfo> caseInfoLinkedList = Lists.newLinkedList(caseInfoList);
        //参与分案的经办分案系数之和
        BigDecimal allHandleProportion = handlers.stream().map(HandleResponse::getProportion).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, BigDecimal.ROUND_HALF_UP);
        /*
         * 分配数据模型
         **/
        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        Map<Long, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
        for (HandleResponse user : handlers) {
            AllotRunningModel preExecution = new AllotRunningModel();
            //经办本次分案数量, 个人系数 * 案件数量 / 总系数
            BigDecimal multiply = user.getProportion().multiply(new BigDecimal(distributeSize)).divide(allHandleProportion, 4, BigDecimal.ROUND_HALF_UP).setScale(4, BigDecimal.ROUND_HALF_UP);
            int thisLoanInfoCount = multiply.intValue();
            preExecution.setThisCaseCount(thisLoanInfoCount);
            if (thisLoanInfoCount == 0) {
                preExecution.setFlag(true);
            }
            preExecution.setHandleId(user.getId());
            preExecution.setRuleCode(ruleCode.getRuleCode());
            preExecution.setCollectorCode(user.getEmployeeNumber());
            preExecution.setProportion(user.getProportion());
            preExecution.setRandomValue(Math.random());
            distributeModels.add(preExecution);
        }

        /**
         * 月度经办分案记录  分案时间 + 当前规则码 + 经办 + 属性(普通)
         */
        List<Long> collectorCodes = handlers.stream().map(HandleResponse::getUserId).collect(Collectors.toList());
        BooleanBuilder allotBuilder = new BooleanBuilder();
        QMonthAllocatedRecord qQueueAllocatedRec = QMonthAllocatedRecord.monthAllocatedRecord;
        allotBuilder.and(qQueueAllocatedRec.allocatedYear.eq(LocalDateUtils.getCurrentYear())).and(qQueueAllocatedRec.allocatedMonth.eq(LocalDateUtils.getCurrentMonth()))
                .and(qQueueAllocatedRec.ruleCode.eq(ruleCode.getRuleCode()))
                .and(qQueueAllocatedRec.turnProperty.eq(TurnProperty.MAJOR))
                .and(qQueueAllocatedRec.userId.in(collectorCodes));
        List<MonthAllocatedRecord> monthAllocatedRecords = IterableUtils.toList(monthAllocatedRecRepository.findAll(allotBuilder));
        if (monthAllocatedRecords.size() > 0) {
            monthAllocatedRecords.forEach(record -> {
                //经办ID 为key
                queueAllocatedRecMap.put(record.getUserId(), record);
                AllotRunningModel preExecution = distributeModels.stream().filter(allotRunningModel -> Objects.equals(record.getUserId(), allotRunningModel.getHandleId())).findFirst().get();
                preExecution.setMonthAllocateCount(record.getAllocatedNumber());
                preExecution.setMonthAllocateAmount(record.getAllocatedAmount());
            });
        }
        // 根据催收员当月此规则码下累计分案金额将催收员按金额由小到大排序。
        distributeModels.sort(Comparator.comparing(AllotRunningModel::getMonthAllocateAmount).thenComparing(AllotRunningModel::getRandomValue));
        //计算可以分配多少轮
        int round = caseInfoLinkedList.size() > distributeModels.size() ? (caseInfoLinkedList.size() / distributeModels.size()) : (caseInfoLinkedList.size() / distributeModels.size() + 1);
        // 户数均分处理
        numberAverageProcess(round, caseInfoLinkedList, distributeModels, queueAllocatedRecMap,amountType);
        //处理分案过程的数据
        dealWithAllotResult(distributeModels, ruleCode, queueAllocatedRecMap, operationUser);
        log.info("普通手动/ai转人工分案结束,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());
    }

    /**
     * 普通分配 - 户数注水
     *
     * @param caseInfoList
     * @param handlers
     * @param ruleCode
     */
    public void manualAllotNumberWaterForMajor(List<CaseInfo> caseInfoList,
                                               List<HandleResponse> handlers,
                                               RuleCode ruleCode,
                                               UserModel operationUser) {
        log.info("开始进行普通手动分案(户数注水),规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());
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
        List<Long> collectorIds = handlers.stream().map(HandleResponse::getUserId).collect(Collectors.toList());
        BooleanBuilder allotBuilder = new BooleanBuilder();
        QMonthAllocatedRecord qQueueAllocatedRec = QMonthAllocatedRecord.monthAllocatedRecord;
        allotBuilder.and(qQueueAllocatedRec.allocatedYear.eq(LocalDateUtils.getCurrentYear()))
                .and(qQueueAllocatedRec.allocatedMonth.eq(LocalDateUtils.getCurrentMonth()))
                .and(qQueueAllocatedRec.ruleCode.eq(ruleCode.getRuleCode()))
                .and(qQueueAllocatedRec.turnProperty.eq(TurnProperty.MAJOR))
                .and(qQueueAllocatedRec.userId.in(collectorIds));
        List<MonthAllocatedRecord> monthAllocatedRecords = IterableUtils.toList(monthAllocatedRecRepository.findAll(allotBuilder));
        Map<Long, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
        if (monthAllocatedRecords.size() > 0) {
            monthAllocatedRecords.forEach(record -> {
                queueAllocatedRecMap.put(record.getUserId(), record);
            });
        }
        // 将案件按逾期金额进行降序排序
        caseInfoList.sort(Comparator.comparing(CaseInfo::getTotalOverdueAmount).reversed());
        LinkedList<CaseInfo> caseInfoLinkedList = Lists.newLinkedList(caseInfoList);
        //进行分案
        numberWaterProcess(caseInfoLinkedList, allotModelMap, queueAllocatedRecMap, ruleCode);

        LinkedList<AllotRunningModel> runningModels = Lists.newLinkedList(allotModelMap.values());
        //处理分案中的数据
        dealWithAllotResult(runningModels, ruleCode, queueAllocatedRecMap, operationUser);
        log.info("普通手动分案,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());
    }


    /**
     * 户数均分-切片算法
     *  @param caseInfoList  可分配客户信息
     * @param handlerList   分案开关为开启的经办信息
     * @param ruleCode      规则码信息
     * @param operationUser 当前操作人
     */
    public void allotNumberAverageSlicingAlgorithmForMajor(List<CaseInfo> caseInfoList, List<HandleResponse> handlerList, RuleCode ruleCode, UserModel operationUser) {
        log.info("规则码开始分案,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());

        LinkedList<HandleResponse> handleResponseLinkedList = new LinkedList<>(handlerList);
        LinkedList<AllotRunningModel> distributeModels = allotCaseService.initDistributeModel(caseInfoList, handleResponseLinkedList, ruleCode, "Major");
        // 算法
        allotCaseService.distributeCase(caseInfoList, distributeModels, ruleCode);
        // 算法执行完处理
        dealWithAllotResult(distributeModels, ruleCode, null, operationUser);
    }

    public void allotNumberAverageSlicingAlgorithmForMajorV2(List<CaseInfo> caseInfoList, List<HandleResponse> handlerList, RuleCode ruleCode, UserModel operationUser, String amountType) {
        log.info("规则码开始分案,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());

        LinkedList<HandleResponse> handleResponseLinkedList = new LinkedList<>(handlerList);
        LinkedList<AllotRunningModel> distributeModels = allotCaseService.initDistributeModel(caseInfoList, handleResponseLinkedList, ruleCode, "Major");
        // 新算法
        AlgorithmAbstractHandler handler = algorithmHandlerFactory.getHandlerMap(AlgorithmHandlerEnum.NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_TEL.name());
        AllotInputDTO allotInputDTO = new AllotInputDTO();
        allotInputDTO.setCaseInfoList(caseInfoList);
        allotInputDTO.setRuleCode(ruleCode.getRuleCode());
        allotInputDTO.setDistributeModels(distributeModels);
        allotInputDTO.setAmountType(StringUtils.isBlank(amountType) ? AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType() : amountType);
        // 执行算法
        handler.dealAllot(allotInputDTO);
        // 算法执行完处理
        dealWithAllotResult(distributeModels, ruleCode, null, operationUser);
    }


    /**
     * 户数均分
     *
     * @param round              可分配多少轮
     * @param caseInfoLinkedList 可分配案件
     * @param distributeModels   分配模型
     * @param amountType 分配金额类型
     * @return
     */
    private void numberAverageProcess(Integer round,
                                      LinkedList<CaseInfo> caseInfoLinkedList,
                                      LinkedList<AllotRunningModel> distributeModels,
                                      Map<Long, MonthAllocatedRecord> queueAllocatedRecMap,
                                      String amountType) {
        out:
        for (int k = 1; k <= round; k++) {
            for (AllotRunningModel runDistributeModel : distributeModels) {
                //满足分配案件跳出,不进行分案
                if (runDistributeModel.getFlag()) {
                    continue;
                }
                CaseInfo caseInfo = (k % 2 == 0) ? caseInfoLinkedList.pollLast() : caseInfoLinkedList.pollFirst();
                if(Objects.isNull(caseInfo)){
                    break out;
                }
                //已分配的案件数量和案件金额
                runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
                runDistributeModel.setAllocatedAmount(runDistributeModel.getAllocatedAmount().add(this.getAmountByType(amountType, caseInfo)));
                //月度分案 数据累加
                List<CaseInfo> alloted = runDistributeModel.getCaseInfo();
                alloted.add(caseInfo);
                runDistributeModel.setCaseInfo(alloted);
                // 月度记录
                runDistributeModel.setAmountType(amountType);
                monthAllotRecordService.allocatedRecData(caseInfo, runDistributeModel, queueAllocatedRecMap);
                if (runDistributeModel.getAllocatedCount() >= runDistributeModel.getThisCaseCount()) {
                    runDistributeModel.setFlag(true);
                }
                if (caseInfoLinkedList.isEmpty()) {
                    break out;
                }
            }
        }
        //处理剩余案件
        if (!caseInfoLinkedList.isEmpty()) {
            allotCaseService.dealWithSurplusForNumberAvg(distributeModels, caseInfoLinkedList, queueAllocatedRecMap,amountType);
        }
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
                                    UserModel operationUser) {
        if (distributedMode.isEmpty()) {
            log.info("本次规则码运行未分配任何实体,规则码code{}", ruleCode.getRuleCode());
            return;
        }
        //将产生分配结果的数据过滤出来
        List<AllotRunningModel> hasDistributedMode = distributedMode.stream().filter(runMode -> !runMode.getCaseInfo().isEmpty()).collect(Collectors.toList());
        this.interiorManualAllotForMajorService.manualAllotDealWithAllotData(hasDistributedMode, ruleCode, queueAllocatedRecMap, operationUser);
    }


    /**
     * 对案件流转、月度、分案记录进行落库
     *
     * @param distributedMode      分案模型     分案任务日志
     * @param ruleCode             规则码信息
     * @param queueAllocatedRecMap 月度分案信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void manualAllotDealWithAllotData(List<AllotRunningModel> distributedMode,
                                             RuleCode ruleCode,
                                             Map<Long, MonthAllocatedRecord> queueAllocatedRecMap,
                                             UserModel operationUser) {
        //所有经办
        List<UserModel> allUser = managementClient.getAllUserInfo(distributedMode);
        Map<Long, UserModel> userModelMap = allUser.stream().collect(Collectors.toMap(UserModel::getUserId, Function.identity(), (key1, key2) -> key2));
        List<CaseTurnRecord> caseTurnRecords = new ArrayList<>();
        List<CaseInfoRecord> insertCaseInfoRecords = new ArrayList<>();
        List<CaseInfoRecord> updatedCaseInfoRecords = new ArrayList<>();
        List<PlcAiCaseTurnRecord> aiCaseTurnRecordList = new ArrayList<>();
        List<CaseInfo> caseInfos = new ArrayList<>();
        List<Long> caseInfoRecordId = new ArrayList<>();

        List<String> updateAuthIdList = new ArrayList<>();

        for (AllotRunningModel runDistributeModel : distributedMode) {
            List<CaseInfo> caseInfoList = runDistributeModel.getCaseInfo();
            UserModel handleInfo = userModelMap.get(runDistributeModel.getHandleId());
            if (Objects.isNull(handleInfo)) {
                continue;
            }
            caseInfoList.stream().forEach(caseInfo -> {
                CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
                CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
                caseInfoRecord.setCurrentCollectorId(handleInfo.getUserId());
                caseInfoRecord.setCurrentCollectorRealName(handleInfo.getRealName());
                caseInfoRecord.setCurrentCollectorCode(handleInfo.getHandCode());
                caseInfoRecord.setDeptId(handleInfo.getDeptId());
                caseInfoRecord.setDeptCode(handleInfo.getDeptCode());
                caseInfoRecord.setDeptName(handleInfo.getDeptName());
                caseInfoRecord.setOperatorId(operationUser.getUserId());
                caseInfoRecord.setOperatorRealName(operationUser.getRealName());
                caseTurnRecord = telCaseTransferService.initCaseTurnRecord(caseTurnRecord, caseInfo, handleInfo, caseInfoRecord, TurnType.MANUAL);
                caseTurnRecord.setOperatorRealName(operationUser.getRealName());
                caseTurnRecord.setOperatorId(operationUser.getUserId());
                //公共信息设置
                allotCaseService.setPublicResource(caseInfo, caseTurnRecord, caseInfoRecord, ruleCode);
                caseInfos.add(caseInfo);
                caseInfoRecord.setCaseInfo(caseInfo);
                // plc_case_info 有当前案件号就放入更新队列，无就放新增队列
                Optional<CaseInfoRecord> optional = caseInfoRecordRepository.findOne(new BooleanBuilder().and(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseInfo.getCaseNumber())));
                if (optional.isPresent()) {
                    updatedCaseInfoRecords.add(caseInfoRecord);
                    caseInfoRecordId.add(optional.get().getId());
                    //有主催信息 记录转出流水
                    if (optional.get().getCurrentCollectorId() != null) {
                        caseTurnRecords.add(shiftOutCaseTurnRecordForMajor(operationUser, optional.get(), TurnType.MANUAL));
                    }
                } else {
                    insertCaseInfoRecords.add(caseInfoRecord);
                }
                //案件规则码是否AI属性，最近一条AI流水是否转入流水，是：增加AI转出流水
                PlcAiCaseTurnRecord plcAiCaseTurnRecord = plcAiCaseTurnRecordService.getAiShiftOutRecord(caseInfo, operationUser, TurnType.MANUAL);
                if (plcAiCaseTurnRecord != null) {
                    aiCaseTurnRecordList.add(plcAiCaseTurnRecord);
                }
                //先转出再转入
                caseTurnRecords.add(caseTurnRecord);
                msgNoticeService.sendMessageForCaseTurn(caseInfoRecord, true);

                updateAuthIdList.add(caseInfo.getCaseNumber());
            });
        }

        if (null != queueAllocatedRecMap) {
            ArrayList<MonthAllocatedRecord> monthAllocatedRecords = Lists.newArrayList(queueAllocatedRecMap.values());
            monthAllotRecordService.saveAllMonthAllotRecord(monthAllocatedRecords, ruleCode, TurnProperty.MAJOR);
        }
        //AI案件转出流水
        if (!CollectionUtils.isEmpty(aiCaseTurnRecordList)) {
            plcAiCaseTurnRecordRepository.saveAll(aiCaseTurnRecordList);
        }
        log.info("普通手动分案，规则码{},月度分案记录入库完成", ruleCode.getRuleCode());
        //案件流转流水
        caseTurnRecordService.saveAllCaseTurnRecord(caseTurnRecords);
        log.info("普通手动分案，规则码{},案件流转流水入库完成", ruleCode.getRuleCode());
        //修改案件信息
        caseInfoService.saveAllCaseInfo(caseInfos);
        log.info("普通手动分案，规则码{},客户信息更新完成", ruleCode.getRuleCode());
        //分案信息
        if (!insertCaseInfoRecords.isEmpty()) {
            caseInfoRecordService.saveCaseInforRecords(insertCaseInfoRecords);
            log.info("普通手动分案，规则码{},分案信息入库完成", ruleCode.getRuleCode());
        }
        if (!updatedCaseInfoRecords.isEmpty()) {
            caseInfoRecordService.updatedCaseInforRecords(updatedCaseInfoRecords);
            //删除个人备注
            caseInfoRecordExtRepository.deleteByRecordIdList(caseInfoRecordId);
            log.info("普通手动分案，规则码{},分案信息更新完成", ruleCode.getRuleCode());
        }

        if (!updateAuthIdList.isEmpty()) {
            // 删除老案件权限
            horizontalUltraViresAuth.updateCaseListAuth(updateAuthIdList);
            // 重新生成案件权限
            horizontalUltraViresAuth.createCaseListAuth(updateAuthIdList);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void distributeByCaseInfo(CaseInfo caseInfo,
                               RuleCode ruleCode,
                               MonthAllocatedRecord monthAllocatedRecord,
                               UserModel handleInfo,
                               UserModel operationUser,
                                     TurnType turnType) {
        //所有经办
        List<CaseTurnRecord> caseTurnRecords = new ArrayList<>();
        List<CaseInfoRecord> insertCaseInfoRecords = new ArrayList<>();
        List<CaseInfoRecord> updatedCaseInfoRecords = new ArrayList<>();
        List<PlcAiCaseTurnRecord> aiCaseTurnRecordList = new ArrayList<>();
        List<CaseInfo> caseInfos = new ArrayList<>();

        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(handleInfo.getUserId());
        caseInfoRecord.setCurrentCollectorRealName(handleInfo.getRealName());
        caseInfoRecord.setCurrentCollectorCode(handleInfo.getHandCode());
        caseInfoRecord.setDeptId(handleInfo.getDeptId());
        caseInfoRecord.setDeptCode(handleInfo.getDeptCode());
        caseInfoRecord.setDeptName(handleInfo.getDeptName());
        caseInfoRecord.setOperatorId(operationUser.getUserId());
        caseInfoRecord.setOperatorRealName(operationUser.getRealName());
        caseTurnRecord = telCaseTransferService.initCaseTurnRecord(caseTurnRecord, caseInfo, handleInfo, caseInfoRecord, turnType);
        caseTurnRecord.setOperatorRealName(operationUser.getRealName());
        caseTurnRecord.setOperatorId(operationUser.getUserId());
        //公共信息设置
        allotCaseService.setPublicResource(caseInfo, caseTurnRecord, caseInfoRecord, ruleCode);
        caseInfos.add(caseInfo);
        caseInfoRecord.setCaseInfo(caseInfo);
        // plc_case_info 有当前案件号就放入更新队列，无就放新增队列
        Optional<CaseInfoRecord> optional = caseInfoRecordRepository.findOne(new BooleanBuilder().and(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseInfo.getCaseNumber())));
        if (optional.isPresent()) {
            updatedCaseInfoRecords.add(caseInfoRecord);
            //有主催信息 记录转出流水
            if (optional.get().getCurrentCollectorId() != null) {
                caseTurnRecords.add(shiftOutCaseTurnRecordForMajor(operationUser, optional.get(), turnType));
            }
        } else {
            insertCaseInfoRecords.add(caseInfoRecord);
        }
        //案件规则码是否AI属性，最近一条AI流水是否转入流水，是：增加AI转出流水
        PlcAiCaseTurnRecord plcAiCaseTurnRecord = plcAiCaseTurnRecordService.getAiShiftOutRecord(caseInfo, operationUser, turnType);
        if (plcAiCaseTurnRecord != null) {
            aiCaseTurnRecordList.add(plcAiCaseTurnRecord);
        }
        //先转出再转入
        caseTurnRecords.add(caseTurnRecord);
        msgNoticeService.sendMessageForCaseTurn(caseInfoRecord, true);

        if (null != monthAllocatedRecord) {
            monthAllotRecordService.saveAllMonthAllotRecord(Lists.newArrayList(monthAllocatedRecord), ruleCode, TurnProperty.MAJOR);
        }
        //AI案件转出流水
        if (!CollectionUtils.isEmpty(aiCaseTurnRecordList)) {
            plcAiCaseTurnRecordRepository.saveAll(aiCaseTurnRecordList);
        }
        log.info("普通手动分案，规则码{},月度分案记录入库完成", ruleCode.getRuleCode());
        //案件流转流水
        caseTurnRecordService.saveAllCaseTurnRecord(caseTurnRecords);
        log.info("普通手动分案，规则码{},案件流转流水入库完成", ruleCode.getRuleCode());
        //修改案件信息
        caseInfoService.saveAllCaseInfo(caseInfos);
        log.info("普通手动分案，规则码{},客户信息更新完成", ruleCode.getRuleCode());
        //分案信息
        if (!insertCaseInfoRecords.isEmpty()) {
            caseInfoRecordService.saveCaseInforRecords(insertCaseInfoRecords);
            log.info("普通手动分案，规则码{},分案信息入库完成", ruleCode.getRuleCode());
        }
        if (!updatedCaseInfoRecords.isEmpty()) {
            caseInfoRecordService.updatedCaseInforRecords(updatedCaseInfoRecords);
            log.info("普通手动分案，规则码{},分案信息更新完成", ruleCode.getRuleCode());
        }
    }

    /**
     * 案件转出流水
     *
     * @param operationUser
     * @param caseInfoRecord
     * @param turnType
     * @return
     */
    public CaseTurnRecord shiftOutCaseTurnRecordForMajor(UserModel operationUser, CaseInfoRecord caseInfoRecord, TurnType turnType) {
        Date now = new Date();
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        caseTurnRecord.setTurnType(turnType);
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_OUT);
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
        caseTurnRecord.setOperatorRealName(operationUser.getRealName());
        caseTurnRecord.setOperatorId(operationUser.getUserId());
        caseTurnRecord.setLeaveDueDate(caseInfoRecord.getCaseExpireDate());
        caseTurnRecord.setDeptId(caseInfoRecord.getDeptId());
        caseTurnRecord.setDeptName(caseInfoRecord.getDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setCaseTurnTime(now);
        return caseTurnRecord;
    }

    /**
     * 校验手动分案数据
     *
     * @param request
     * @return
     */
    public ManualAllotCaseRequest verifyManualData(ManualAllotCaseRequest request) {
        // 准备案件
        List<String> caseNumbers = request.getCaseNumbers();
        List<ManualCaseNumberModel> allotCases = request.getAllotCases();
        if (!CollectionUtils.isEmpty(allotCases)) {
            caseNumbers = allotCases.stream().map(ManualCaseNumberModel::getCaseNumber).collect(Collectors.toList());
            request.setCaseNumbers(caseNumbers);
        }
        if (CollectionUtils.isEmpty(caseNumbers)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请选择需要分配的案件");
        }
        /**
         * 1.只能选择同一个规则码下的案件，所选案件包含多个规则码需要提示
         * 2.无规则码的案件默认普通分配，可选规则码
         * 3.同一个规则码的案件，无主催/有主催
         */
        List<CaseInfo> caseInfoList = this.dealWithCaseInfo(request);
        // 判断案件是否存在
        if (caseInfoList.isEmpty()) {
            log.info("手动分案-案件不存在,时间：{}", LocalDateUtils.getDateStr());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "所选的案件不存在");
        }
        //判断是否有出崔案件
        List<CaseInfo> collectionStatus = IterableUtils.toList(caseInfoList.stream().filter(caseInfo -> Objects.equals(caseInfo.getCollectionStatus(), "出催")).collect(Collectors.toList()));
        if (!collectionStatus.isEmpty()) {
            log.info("手动分案-含有出催状态的案件,请重新选择案件,时间：{}", LocalDateUtils.getDateStr());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "含有出催状态的案件,请重新选择案件");
        }
        // 按规则码去重查询
        List<String> ruleCodes = caseInfoList.stream().map(CaseInfo::getRuleCode).distinct().collect(Collectors.toList());

        if (!Objects.equals(ruleCodes.size(), 1)) {
            if (collectionInfo(request, caseInfoList.size())) {
                request.setTurnProperty(TurnProperty.ASSIST);
                return request;
            } else {
                log.info("选择不同规则码案件时，案件都需要有普催", LocalDateUtils.getDateStr());
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "选择不同规则码案件时，案件都需要有普催");
            }
        }
        String ruleCode = caseInfoList.get(0).getRuleCode();
        if (StringUtils.isBlank(ruleCode)) {
            if (collectionInfo(request, caseInfoList.size())) {
                request.setTurnProperty(TurnProperty.ASSIST);
                return request;
            } else {
                log.info("选择无规则码案件时，案件都需要有普催", LocalDateUtils.getDateStr());
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "选择无规则码案件时，案件都需要有普催");
            }
        } else {
            Optional<RuleCode> optional = ruleCodeRepository.findOne(new BooleanBuilder().and(QRuleCode.ruleCode1.ruleCode.eq(ruleCode)));
            if (!optional.isPresent()) {
                log.info("规则码不存在，{}", ruleCode);
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "规则码不存在");
            }
            RuleCode code = optional.get();
            request.setRuleId(code.getId());
            request.setRuleCode(code);
            if (!collectionInfo(request, caseInfoList.size())) {
                request.setTurnProperty(TurnProperty.MAJOR);
            }
        }
        return request;
    }

    /**
     * 判断案件是否全部为普催
     *
     * @param request
     * @param caseSize
     * @return
     */
    public Boolean collectionInfo(ManualAllotCaseRequest request, int caseSize) {
        Boolean flag = true;
        //判断主催信息
        QCaseInfoRecord caseInfoRecord = QCaseInfoRecord.caseInfoRecord;
        List<CaseInfoRecord> caseInfoRecords = IterableUtils.toList(caseInfoRecordRepository.
                findAll(new BooleanBuilder().and(caseInfoRecord.caseInfo.caseNumber.in(request.getCaseNumbers()))
                        .and(caseInfoRecord.currentCollectorId.isNotNull())));
        if (!caseInfoRecords.isEmpty() && caseInfoRecords.size() == caseSize) {
            flag = true;
        } else {
            flag = false;
        }
        return flag;
    }

    /**
     * @param caseNumbers
     * @return true
     */
    public Boolean checkCaseBeLongToTeam(List<String> caseNumbers, UserModel userModel) {
        Boolean flag = Boolean.TRUE;
        //机构下面所有人
        List<Long> deptInAllUserId = new ArrayList<>();
        //判断当前用户是否室管理员
        if (Objects.nonNull(userModel.getIsAdmin()) && userModel.getIsAdmin().equals(1)) {
            List<Long> subDepartmentsId = userModel.getDataAuthDeptIds();
            deptInAllUserId = userRepository.findByDeptIdAndUserStatusAndIsDel(subDepartmentsId, 1);
        } else {
           return Boolean.FALSE;
        }
        BooleanBuilder queryBuilder = new BooleanBuilder();
        QCaseInfoRecord caseInfoRecord = QCaseInfoRecord.caseInfoRecord;
        queryBuilder.and(caseInfoRecord.currentCollectorId.in(deptInAllUserId)
                .or(caseInfoRecord.assistCollectorId.in(deptInAllUserId)));
        queryBuilder.and(caseInfoRecord.caseInfo.caseNumber.in(caseNumbers));
        List<CaseInfoRecord> caseInfoRecords = IterableUtils.toList(caseInfoRecordRepository.findAll(queryBuilder));
        if (!caseInfoRecords.isEmpty() && caseInfoRecords.size() == caseNumbers.size()) {
            flag = Boolean.TRUE;
        } else {
            flag = Boolean.FALSE;
        }
        return flag;
    }

    /**
     * 判断规则码下催收资源的分案系数是否都为0
     *
     * @param handleResponses
     * @return true 分案系数全部为0
     */
    public Boolean proportionAllNull(List<HandleResponse> handleResponses) {
        Boolean flag = Boolean.FALSE;
        List<HandleResponse> collect = handleResponses.stream().filter(handle -> handle.getProportion().compareTo(new BigDecimal(0)) == 0).collect(Collectors.toList());
        if (handleResponses.size() == collect.size()) {
            flag = Boolean.TRUE;
        }
        return flag;
    }


    /**
     * 校验主催/协催权限
     * @return
     */
    public Boolean checkRolePermission(ManualAllotCaseRequest manualAllotCaseRequest,UserModel userModel,HttpServletRequest httpServletRequest){
        Boolean flag = true;
        Integer isVerticalAuthSwitch = configs.getIsVerticalAuthSwitch();
        log.info("isVerticalAuthSwitch:{}", isVerticalAuthSwitch);
        if (null == isVerticalAuthSwitch || isVerticalAuthSwitch == 0) {
            return flag;
        }
        TurnProperty turnProperty = manualAllotCaseRequest.getTurnProperty();
        List<Long> roleIds = new ArrayList<>(userModel.getRoleIds());
        switch (turnProperty){
            case MAJOR:
                flag= findResource(manualAllotCaseRequest,httpServletRequest,roleIds);
                break;
            case ASSIST:
                break;
            default:
                break;
        }

     return flag;

    }

    /**
     *
     * @param request
     * @param servletRequest
     * @param roleIds
     * @return
     */
    public Boolean findResource(ManualAllotCaseRequest request,HttpServletRequest servletRequest,List<Long> roleIds){
        Boolean flag = false;
        //判断请求是团队案件池还是全部案件池
        Long controlId =null;
        cn.fintecher.fplms.entity.managentment.Resource resource = null;
        String urlid = servletRequest.getParameter("urlid");
        if (StringUtils.isNotBlank(urlid)) {
            switch (urlid){
                case Constants.ALL_CASE_POOL_RECOURCE_ID:
                    controlId = Constants.A_MANUAL_MAJOR_RESOURCE_ID;
                    break;
                case Constants.TEAM_CASE_POOL_RECOURCE_ID:
                    controlId = Constants.T_MANUAL_MAJOR_RESOURCE_ID;
                    break;
                case Constants.ALL_EXCEL_CASE_POOL_RECOURCE_ID:
                    controlId = Constants.A_EXCEL_MAJOR_RESOURCE_ID;
                    break;
                case Constants.TEAM_EXCEL_CASE_POOL_RECOURCE_ID:
                    controlId = Constants.T_EXCEL_MAJOR_RESOURCE_ID;
                    break;
                default:
                    break;

            }
            QResource qResource = QResource.resource;
            QRoleResource qRoleResource = QRoleResource.roleResource;
            for (Long roleId:roleIds){
               resource = jpaQueryFactory.select(Projections.bean(cn.fintecher.fplms.entity.managentment.Resource.class, qResource.id))
                        .from(qRoleResource).leftJoin(qResource).on(qRoleResource.resoId.eq(qResource.id))
                        .where(qRoleResource.roleId.eq(roleId)
                                .and(qResource.id.eq(controlId)))
                        .fetchOne();
               if (Objects.nonNull(resource)){
                  flag = true;
                  break;
               }
            }
            if (Objects.isNull(controlId)){
                flag =true;
            }
        }
        return flag;
    }

    private BigDecimal getAmountByType(String amountType, CaseInfo caseInfo) {
        // 开关未开，返回逾期总金额
        if (!Objects.equals(switchConfigs.getAresTelNewAlgorithmSwitch(), 1)) {
            return caseInfo.getTotalOverdueAmount();
        }
        return AlgorithmUtils.getAmountByAmountType(caseInfo, amountType);
    }

    /**
     * 校验并且返回上传案件解析数据
     *
     * @param manualCaseNumberModelList excel数据
     * @param isCheckTeamCase           是否检查团队权限
     * @param userModel                 当前登录用户
     * @return ManualAllotCaseParseResp
     */
    public ManualAllotCaseParseResp checkAndAssembleCaseParseResp(List<ManualCaseNumberModel> manualCaseNumberModelList, boolean isCheckTeamCase, UserModel userModel) {
        // 校验客户数据
        if (CollectionUtils.isEmpty(manualCaseNumberModelList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "客户号数量为0,请重新上传");
        }
        // 校验客户数量
        if (manualCaseNumberModelList.size() > 20000) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前上传的客户号数量大于20000条,请重新上传");
        }
        // 遍历组装数据
        Set<String> allCaseNumberList = new HashSet<>(manualCaseNumberModelList.size());
        Set<String> allUserNameSet = new HashSet<>();
        manualCaseNumberModelList.forEach(manualCaseNumberModel -> {
            allCaseNumberList.add(manualCaseNumberModel.getCaseNumber());
            allUserNameSet.add(manualCaseNumberModel.getUserName());
        });
        // 查询案件
        Map<String, CaseInfo> caseInfoMap = this.getSimpleCaseInfo(allCaseNumberList);
        // 查询用户
        Map<String, User> userMap = this.getSimpleUser(allUserNameSet);
        // 校验
        String errorText = this.checkCaseParseResp(manualCaseNumberModelList, isCheckTeamCase, userModel, caseInfoMap, userMap);
        log.info("上传分配数据解析完成，客户数量：{}", manualCaseNumberModelList.size());
        // 是否有错误信息
        ManualAllotCaseParseResp resp = new ManualAllotCaseParseResp();
        if (StringUtils.isNotBlank(errorText)) {
            resp.setErrorMsg(errorText);
            return resp;
        }
        // 判断是否包含重复的客户号
        List<String> caseNumberList = manualCaseNumberModelList.stream().map(ManualCaseNumberModel::getCaseNumber).distinct().collect(Collectors.toList());
        if (!Objects.equals(manualCaseNumberModelList.size(), caseNumberList.size())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "上传文件中有重复的客户号");
        }
        // 判断是否包含非本团队的案件
        if (isCheckTeamCase && !this.checkCaseBeLongToTeam(caseNumberList, userModel)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "上传文件存在非本团队的案件");
        }
        resp.setCaseNumbers(caseNumberList);
        resp.setAllotCases(manualCaseNumberModelList);
        resp.setCaseSum(manualCaseNumberModelList.size());
        // 上传分配-返回案件的逾期总金额
        BigDecimal overdueAmountSum = caseInfoMap.values().stream().map(CaseInfo::getTotalOverdueAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        resp.setOverdueAmountSum(overdueAmountSum);
        return resp;
    }

    /**
     * 校验上传案件解析数据
     *
     * @param manualCaseNumberModelList excel数据
     * @param isCheckTeamCase           是否检查团队权限
     * @param userModel                 当前登录用户
     * @param caseInfoMap               caseInfoMap
     * @param userMap                   userMap
     * @return String 错误信息
     */
    private String checkCaseParseResp(List<ManualCaseNumberModel> manualCaseNumberModelList, boolean isCheckTeamCase, UserModel userModel, Map<String, CaseInfo> caseInfoMap, Map<String, User> userMap) {
        // 错误信息
        StringBuilder errorText = new StringBuilder();
        // 数据权限
        Set<Long> deptAllUserId = new HashSet<>(userModel.getDeptAllUserId());
        DepartmentType departmentType = userModel.getDepartmentType();
        // 遍历数据
        StringBuilder rowErrorText = new StringBuilder();
        int currentRowNum;
        for (ManualCaseNumberModel manualCaseNumberModel : manualCaseNumberModelList) {
            // 行数据
            String caseNumber = manualCaseNumberModel.getCaseNumber();
            String userName = manualCaseNumberModel.getUserName();
            currentRowNum = manualCaseNumberModel.getRowIndex();
            // 校验客户号
            if (StringUtils.isBlank(caseNumber)) {
                // 用户名
                if (StringUtils.isNotBlank(userName)) {
                    rowErrorText.append("客户号不存在！");
                }
            } else {
                // 客户号是否存在
                CaseInfo caseInfo = caseInfoMap.get(caseNumber);
                if (caseInfo == null) {
                    rowErrorText.append("客户号不存在！");
                } else {
                    // 出催校验
                    if (CollectionStatus.OUT.getDesc().equals(caseInfo.getCollectionStatus())) {
                        rowErrorText.append("客户出催！");
                    }
                    // 停催校验
                    String stopCollectionStatus = caseInfo.getStopCollectionStatus();
                    String ruleCode = caseInfo.getRuleCode();
                    if (StopCollectionStatusEnum.YES.name().equals(stopCollectionStatus)
                            && !configs.getAresRuleCodes().contains(ruleCode)) {
                        rowErrorText.append("客户停催！");
                    }
                    // 租户校验
                    String tenantCode = caseInfo.getTenantCode();
                    if (!Objects.equals(userModel.getSelectTenantCode(), tenantCode)) {
                        rowErrorText.append("客户租户标识与操作人权限不符！");
                    }
                }
            }
            // 校验用户名
            if (StringUtils.isNotBlank(userName)) {
                User user = userMap.get(userName);
                // 是否存在
                if (user == null) {
                    rowErrorText.append("用户名不存在！");
                } else {
                    // 是否离职
                    if (ProfessionalStatus.DIMISSION.equals(user.getUserStatus())) {
                        rowErrorText.append("用户已离职！");
                    }
                    // 数据权限校验：除委外外，其他只能分配当前所属机构下(+机构负责人)-机构及子机构下面所有人
                    if (isCheckTeamCase && !DepartmentType.OUTER.equals(departmentType) && !deptAllUserId.contains(user.getId())) {
                        rowErrorText.append("非法的用户名数据权限！");
                    }
                }
            }
            // 是否当前行有错误
            if (rowErrorText.length() > 0) {
                errorText.append("第")
                        .append(currentRowNum)
                        .append("行：")
                        .append(rowErrorText)
                        // 前后端约定换行标记
                        .append(",");
                // 清空
                rowErrorText.delete(0, rowErrorText.length());
            }
        }
        return errorText.toString();
    }

    /**
     * 获取客户简单信息
     *
     * @param userNameSet 用户名
     * @return Map<String, User>
     */
    private Map<String, User> getSimpleUser(Set<String> userNameSet) {
        // 结果
        Map<String, User> userInfoMap = new HashMap<>(userNameSet.size());
        // 分组
        Lists.partition(new ArrayList<>(userNameSet), configs.getAresSqlBatchSize()).forEach(list -> {
            // 查询案件
            List<Object[]> userInfoList = userRepository.findSimpleByUserName(list);
            if (org.apache.commons.collections4.CollectionUtils.isEmpty(userInfoList)) {
                return;
            }
            // 组装数据
            for (Object[] result : userInfoList) {
                User user = new User();
                user.setId(Long.parseLong(result[0].toString()));
                String userName = String.valueOf(result[1]);
                user.setUserName(userName);
                Object userStatus = result[2];
                if (userStatus != null) {
                    user.setUserStatus(ProfessionalStatus.valueOf(String.valueOf(userStatus)));
                }
                userInfoMap.put(userName, user);
            }
        });
        return userInfoMap;
    }

    /**
     * 获取简单的的案件信息
     *
     * @param caseNumberSet 案件
     * @return Map<String, CaseInfo>
     */
    private Map<String, CaseInfo> getSimpleCaseInfo(Set<String> caseNumberSet) {
        // 结果
        Map<String, CaseInfo> allCaseInfoMap = new HashMap<>(caseNumberSet.size());
        // 分组
        Lists.partition(new ArrayList<>(caseNumberSet), configs.getAresSqlBatchSize()).forEach(list -> {
            // 查询案件
            List<Object[]> caseInfoList = caseInfoRepository.findSimpleByCaseNumber(list);
            if (CollectionUtils.isEmpty(caseInfoList)) {
                return;
            }
            // 将结果转换为Map列表
            for (Object[] result : caseInfoList) {
                CaseInfo caseInfo = new CaseInfo();
                String caseNumber = String.valueOf(result[0]);
                caseInfo.setCaseNumber(caseNumber);
                Object collectionStatus = result[1];
                if (collectionStatus != null) {
                    caseInfo.setCollectionStatus(String.valueOf(collectionStatus));
                }
                Object stopCollectionStatus = result[2];
                if (stopCollectionStatus != null) {
                    caseInfo.setStopCollectionStatus(String.valueOf(stopCollectionStatus));
                }
                Object ruleCode = result[3];
                if (ruleCode != null) {
                    caseInfo.setRuleCode(String.valueOf(ruleCode));
                }
                Object totalOverdueAmount = result[4];
                if (totalOverdueAmount != null) {
                    caseInfo.setTotalOverdueAmount(new BigDecimal(String.valueOf(totalOverdueAmount)));
                }
                Object tenantCode = result[5];
                if (tenantCode != null) {
                    caseInfo.setTenantCode(String.valueOf(tenantCode));
                }
                allCaseInfoMap.put(caseNumber, caseInfo);
            }
        });
        return allCaseInfoMap;
    }
}
