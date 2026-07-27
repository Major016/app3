package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionbase.algorithm.AlgorithmHandle;
import cn.caijiajia.collectionbase.algorithm.model.AllocatedThreadContext;
import cn.caijiajia.collectionbase.algorithm.model.DistributeContext;
import cn.caijiajia.collectionbase.algorithm.model.UserInfoModel;
import cn.caijiajia.collectionbase.enums.AlgorithmType;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.*;
import cn.fintecher.fplms.service.auth.CaseAuthComponent;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.EntityModel;
import cn.fintecher.fplms.service.model.response.HandleResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.MonthAllocatedRecRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.repository.UserSchedulingRepository;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerEnum;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerFactory;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.handler.AlgorithmAbstractHandler;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.AllotInputDTO;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.utils.AlgorithmUtils;
import cn.fintecher.fplms.service.utils.AllotCaseReqConvert;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.StringTemplate;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.entity.managentment.QUserScheduling.userScheduling;

/**
 * @Description 根据数量平均分配
 * @Date 2020/12/7 9:02
 **/
@Service
public class AllotCaseService {

    private static final Logger logger = LoggerFactory.getLogger(AllotCaseService.class);

    @Autowired
    private MonthAllocatedRecRepository monthAllocatedRecRepository;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    @Lazy
    private TelCaseTransferService telCaseTransferService;

    @Autowired
    private MonthAllotRecordService monthAllotRecordService;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @Autowired
    private CaseInfoRecordService caseInfoRecordService;

    @Autowired
    private CaseInfoService caseInfoService;

    @Autowired
    private UserService userService;

    @Autowired
    private AllotResultDetailService allotResultDetailService;

    @Autowired
    private CollectionDetailService collectionDetailService;

    @Autowired
    private ConstantConfigService constantConfigService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSchedulingRepository userSchedulingRepository;
    @Autowired
    private Configs configs;

    @Autowired
    @Lazy
    private AllotCaseService interiorAllotCaseService;

    @Autowired
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Resource
    private DistributedLock distributedLock;
    @Autowired
    private CaseAuthComponent caseAuthComponent;

    @Autowired
    private RuleCodeService ruleCodeService;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private AlgorithmHandlerFactory algorithmHandlerFactory;
    @Autowired
    private AlgorithmHandle algorithmHandle;

    /**
     * @param distributionModeList 分配模型
     * @param entityModelList      待分配的实体信息
     * @param handlerList          经办信息
     * @param changeHandType       转手标识
     * @param queueAllocatedRecMap 月度分配信息
     * @Description 根据固定数量分配 先满足固值 再满足比例
     * @Date 2020/11/24 17:26
     **/
    public void allotByFixedNumber(LinkedList<AllotRunningModel> distributionModeList, List<EntityModel> entityModelList, List<Handle> handlerList, ChangeHandType changeHandType,
                                   Map<String, MonthAllocatedRecord> queueAllocatedRecMap) {
        LinkedList<EntityModel> sortEntityModelList = Lists.newLinkedList(entityModelList);
        changeHandHandler(sortEntityModelList, handlerList, changeHandType, distributionModeList, queueAllocatedRecMap);
        sortEntityModelList.sort(Comparator.comparing(EntityModel::getEntityOverdueAmount));
        /*
         * 满足固值
         **/
        out:
        for (AllotRunningModel distributeModel : distributionModeList) {
            if (StringUtils.isBlank(distributeModel.getFixedCount()) || Integer.valueOf(distributeModel.getFixedCount()) == 0) {
                continue;
            }

            int fixedCount = Integer.parseInt(distributeModel.getFixedCount());
            boolean flag = true;
            int distributeCount = distributeModel.getAllocatedCount();
            do {
                if (sortEntityModelList.isEmpty()) {
                    break out;
                }
                EntityModel entityModel = flag ? sortEntityModelList.pollLast() : sortEntityModelList.pollFirst();
                List<EntityModel> modelList = distributeModel.getEntityModelList();
                modelList.add(entityModel);
                distributeModel.setEntityModelList(modelList);
                distributeModel.setAllocatedAmount(distributeModel.getAllocatedAmount().add(entityModel.getEntityOverdueAmount()));
                distributeModel.setAllocatedCount(distributeModel.getAllocatedCount() + 1);
                flag = !flag;
                ++distributeCount;
                sortEntityModelList.remove(entityModel);
                addAllotMonthRecord(queueAllocatedRecMap, entityModel, distributeModel.getCollectorCode());
            } while (fixedCount != distributeCount);
        }
        if (sortEntityModelList.isEmpty()) {
            return;
        }
        /*
         * @Description 满足比例
         **/
        int leftCount = sortEntityModelList.size();
        loop:
        for (AllotRunningModel distributeModel : distributionModeList) {
            if (distributeModel.getProportion().compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            Double count = Math.ceil(leftCount * (distributeModel.getProportion().doubleValue() / 100));
            int cou = count.intValue();
            boolean flag = true;
            int distribute = 0;
            do {
                if (sortEntityModelList.isEmpty()) {
                    break loop;
                }
                EntityModel entityModel = flag ? sortEntityModelList.pollLast() : sortEntityModelList.pollFirst();
                List<EntityModel> modelList = distributeModel.getEntityModelList();
                modelList.add(entityModel);
                distributeModel.setEntityModelList(modelList);
                distributeModel.setAllocatedAmount(distributeModel.getAllocatedAmount().add(entityModel.getEntityOverdueAmount()));
                distributeModel.setAllocatedCount(distributeModel.getAllocatedCount() + 1);
                flag = !flag;
                ++distribute;
                addAllotMonthRecord(queueAllocatedRecMap, entityModel, distributeModel.getCollectorCode());
                sortEntityModelList.remove(entityModel);
            } while (cou != distribute);
        }
        if (!sortEntityModelList.isEmpty()) {
            handleSurplus(distributionModeList, sortEntityModelList, queueAllocatedRecMap);
        }
    }

    /**
     * @param distributionMode     分配模型
     * @param entityModelList      待分配的实体集合
     * @param handlerList          经办信息集合
     * @param changeHandType       转手标识
     * @param queueAllocatedRecMap 月度经办分配信息
     * @Description 根据固定金额分配 先满足固值 再满足比例 当已分配的金额大于等于设置金额 则取下一个人
     * 进行分配。
     * @Date 2020/11/24 17:26
     **/
    public void allotByFixedAmount(LinkedList<AllotRunningModel> distributionMode, List<EntityModel> entityModelList, List<Handle> handlerList, ChangeHandType changeHandType,
                                   Map<String, MonthAllocatedRecord> queueAllocatedRecMap) {
        LinkedList<EntityModel> sortEntityModels = Lists.newLinkedList(entityModelList);
        changeHandHandler(sortEntityModels, handlerList, changeHandType, distributionMode, queueAllocatedRecMap);
        sortEntityModels.sort(Comparator.comparing(EntityModel::getEntityOverdueAmount));
        outLoop:
        for (AllotRunningModel distributeModel : distributionMode) {
            if (StringUtils.isBlank(distributeModel.getFixedCount()) || Integer.valueOf(distributeModel.getFixedCount()) == 0) {
                continue;
            }
            BigDecimal settingAmount = new BigDecimal(distributeModel.getFixedCount());
            boolean flag = true;
            do {
                if (sortEntityModels.isEmpty()) {
                    break outLoop;
                }
                EntityModel entityModel = flag ? sortEntityModels.pollLast() : sortEntityModels.pollFirst();
                List<EntityModel> modelList = distributeModel.getEntityModelList();
                modelList.add(entityModel);
                distributeModel.setEntityModelList(modelList);
                distributeModel.setAllocatedAmount(distributeModel.getAllocatedAmount().add(entityModel.getEntityOverdueAmount()));
                distributeModel.setAllocatedCount(distributeModel.getAllocatedCount() + 1);
                flag = !flag;
                sortEntityModels.remove(entityModel);
                /*
                 * 如果满足设置金额 则取下一个人
                 **/
            } while (distributeModel.getAllocatedAmount().compareTo(settingAmount) < 0);
        }
        if (sortEntityModels.isEmpty()) {
            return;
        }
        /*
         *  剩余案件金额
         **/
        BigDecimal sumMoney = sortEntityModels.stream().map(EntityModel::getEntityOverdueAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        outerLoop:
        for (AllotRunningModel distributeModel : distributionMode) {
            if (sortEntityModels.isEmpty()) {
                break;
            }
            if (distributeModel.getProportion().compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            BigDecimal scaleMoney = sumMoney.multiply(BigDecimal.valueOf(distributeModel.getProportion().doubleValue() / 100));
            if (scaleMoney.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            BigDecimal sum = BigDecimal.ZERO;
            boolean flag = true;
            while (true) {
                if (sortEntityModels.isEmpty()) {
                    break outerLoop;
                }
                EntityModel entityModel = flag ? sortEntityModels.pollLast() : sortEntityModels.pollFirst();
                List<EntityModel> modelList = distributeModel.getEntityModelList();
                modelList.add(entityModel);
                distributeModel.setEntityModelList(modelList);
                distributeModel.setAllocatedAmount(distributeModel.getAllocatedAmount().add(entityModel.getEntityOverdueAmount()));
                distributeModel.setAllocatedCount(distributeModel.getAllocatedCount() + 1);
                sum = sum.add(entityModel.getEntityOverdueAmount());
                flag = !flag;
                sortEntityModels.remove(entityModel);
                if (sum.compareTo(scaleMoney) >= 0) {
                    break;
                }
            }
        }
        //处理剩余
        if (!sortEntityModels.isEmpty()) {
            handleSurplus(distributionMode, sortEntityModels, queueAllocatedRecMap);
        }
    }

    /**
     * @param distributionMode     分配模型
     * @param entityModelList      待分配的实体集合
     * @param handler              本次分配所选要分配的经办信息
     * @param changeHandType       转手标识
     * @param queueAllocatedRecMap 本月度该催收员分配记录
     * @Description 首先处理转手问题， 计算可以分配多少轮，第一轮最高值分配  第二轮从最低值分配
     * 以此轮询，直到分配结束。
     * @Date 2020/11/24 17:26
     **/
    public void allotByAverageNumber(LinkedList<AllotRunningModel> distributionMode, List<EntityModel> entityModelList, List<Handle> handler, ChangeHandType changeHandType,
                                     Map<String, MonthAllocatedRecord> queueAllocatedRecMap, int distributeSize) {
        //平均数量
        int allocatedCount = distributeSize / handler.size() == 0 ? 1 : distributeSize / handler.size();
        //处理转手
        changeHandHandler(entityModelList, handler, changeHandType, distributionMode, queueAllocatedRecMap);
        LinkedList<EntityModel> entityModelLinkedList = Lists.newLinkedList(entityModelList);
        entityModelLinkedList.sort(Comparator.comparing(EntityModel::getEntityOverdueAmount));
        distributionMode.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
        //计算可以分配多少轮
        int round = entityModelLinkedList.size() > handler.size() ? (entityModelLinkedList.size() / handler.size()) : (entityModelLinkedList.size() / handler.size() + 1);
        loop:
        for (int k = 1; k <= round; k++) {
            for (AllotRunningModel runDistributeModel : distributionMode) {
                if (entityModelLinkedList.isEmpty()) {
                    break loop;
                }
                if (runDistributeModel.getAllocatedCount() >= allocatedCount) {
                    continue;
                }
                EntityModel entityModel = (k % 2 == 0) ? entityModelLinkedList.pollFirst() : entityModelLinkedList.pollLast();
                runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
                runDistributeModel.setAllocatedAmount(runDistributeModel.getAllocatedAmount().add(entityModel.getEntityOverdueAmount()));
                List<EntityModel> alloted = runDistributeModel.getEntityModelList();
                alloted.add(entityModel);
                runDistributeModel.setEntityModelList(alloted);
                entityModelLinkedList.remove(entityModel);
                //添加月度分配记录
                addAllotMonthRecord(queueAllocatedRecMap, entityModel, runDistributeModel.getCollectorCode());
            }
        }
        //处理剩余
        if (!entityModelLinkedList.isEmpty()) {
            handleSurplus(distributionMode, entityModelLinkedList, queueAllocatedRecMap);
        }
    }

    /**
     * 户数均分
     *
     * @param caseInfoList 可分配客户信息
     * @param users        分案开关为开启的经办信息
     * @param ruleCode     规则码信息
     * @param taskLog      分案任务
     * @param allUserInfo  当前规则码下未过滤的经办
     */
    public void allotNumberAverage(List<CaseInfo> caseInfoList,
                                   List<User> users,
                                   RuleCode ruleCode,
                                   TaskLog taskLog,
                                   List<User> allUserInfo) {
        logger.info("规则码开始分案,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());
        // 案件数量
        int distributeSize = caseInfoList.size();
        RuleCodeAlgorithm ruleCodeAlgorithm = ruleCodeService.queryAlgorithmByRuleCode(ruleCode.getRuleCode());
        // 将规则代码内本次需要分案的案件按照金额由大到小的顺序排序。
        caseInfoList = caseInfoList.stream().sorted(Comparator.comparing(caseInfo -> this.getAmountByRuleCode(ruleCodeAlgorithm.getAmountType(), caseInfo))).collect(Collectors.toList());
        Collections.reverse(caseInfoList);

        LinkedList<CaseInfo> caseInfoLinkedList = Lists.newLinkedList(caseInfoList);
        //参与分案的经办分案系数之和
        users = users.stream().filter(v -> v.getProportion().compareTo(BigDecimal.ZERO) > 0).collect(Collectors.toList());
        BigDecimal allHandleProportion = users.stream().map(User::getProportion).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, BigDecimal.ROUND_HALF_UP);
        /*
         * 分配数据模型
         **/
        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        Map<Long, MonthAllocatedRecord> queueAllocatedRecMap = new HashMap<>();
        for (User user : users) {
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
        List<Long> collectorCodes = users.stream().map(User::getId).collect(Collectors.toList());
        // 0517兜底规则均为初始分案(汇总时做累加数据库)
        List<MonthAllocatedRecord> monthAllocatedRecords = taskLog.getId() == null ? new ArrayList<>() : this.findMonthAllocatedRecords(ruleCode, collectorCodes);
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
        // 分配案件
        allocatedCaseForNumberAvg(caseInfoLinkedList, distributeModels, queueAllocatedRecMap, ruleCode);
        //处理分案过程的数据
        dealWithAllotResult(distributeModels, taskLog, ruleCode, queueAllocatedRecMap, allUserInfo, distributeSize);
        logger.info("规则码案件分配结束,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());
    }

    /**
     * 对案件信息进行平均分配处理。
     * 此方法用于根据特定规则将案件信息平均分配给处理模型。它首先记录当前操作的开始时间、规则码和案件数量，
     * 然后进行具体的分配逻辑处理。
     *
     * @param caseInfoLinkedList 案件信息的链表，包含待分配的案件。
     * @param distributeModels 分配模型的链表，用于存放案件的分配模型。
     * @param queueAllocatedRecMap 一个映射表，用于记录每个月的分配记录，键为月份，值为分配记录。
     * @param ruleCode 规则码对象，用于标识当前分配规则。
     */
    public void allocatedCaseForNumberAvg(LinkedList<CaseInfo> caseInfoLinkedList, LinkedList<AllotRunningModel> distributeModels, Map<Long, MonthAllocatedRecord> queueAllocatedRecMap, RuleCode ruleCode) {
        logger.info("当前执行户数均分,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoLinkedList.size(), LocalDateUtils.getDateStr());
        RuleCodeAlgorithm ruleCodeAlgorithm = ruleCodeService.queryAlgorithmByRuleCode(ruleCode.getRuleCode());
        while(!caseInfoLinkedList.isEmpty()){
            List<AllotRunningModel> allotRunningModels = distributeModels.stream().filter(v -> !v.getFlag()).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(allotRunningModels)) {
                break;
            }
            for (AllotRunningModel runDistributeModel : allotRunningModels) {
                CaseInfo caseInfo = caseInfoLinkedList.pollFirst();
                if (Objects.isNull(caseInfo)) {
                    break;
                }
                allotCase(caseInfo, runDistributeModel, queueAllocatedRecMap, ruleCodeAlgorithm.getAmountType());
            }
            Collections.reverse(distributeModels);
        }
        //处理剩余案件
        distributeModels.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
        // 2.最后剩余的案件均撒，排除系数为0的不分
        while (!caseInfoLinkedList.isEmpty()) {
            for (AllotRunningModel runDistributeModel : distributeModels) {
                //分案系数为0的不分
                if (runDistributeModel.getProportion().compareTo(new BigDecimal(0)) <= 0) {
                    continue;
                }
                CaseInfo caseInfo = caseInfoLinkedList.pollFirst();
                if (Objects.isNull(caseInfo)) {
                    break ;
                }
                allotCase(caseInfo, runDistributeModel, queueAllocatedRecMap, ruleCodeAlgorithm.getAmountType());
            }
            Collections.reverse(distributeModels);
        }
        logger.info("已完成户数均分,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());
    }

    private void allotCase(CaseInfo caseInfo, AllotRunningModel runDistributeModel,Map<Long, MonthAllocatedRecord> queueAllocatedRecMap, String amountType){
        //此次已分配的案件数量和案件金额
        runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
        runDistributeModel.setAllocatedAmount(runDistributeModel.getAllocatedAmount().add(this.getAmountByRuleCode(amountType, caseInfo)));
        List<CaseInfo> alloted = runDistributeModel.getCaseInfo();
        alloted.add(caseInfo);
        runDistributeModel.setAmountType(amountType);
        // 月度记录
        monthAllotRecordService.allocatedRecData(caseInfo, runDistributeModel, queueAllocatedRecMap);
        // 当前经办已分配数量 == 本次应分配数量 将分配标识置为true
        if (runDistributeModel.getAllocatedCount() >= runDistributeModel.getThisCaseCount()) {
            runDistributeModel.setFlag(true);
        }
    }

    private BigDecimal getAmountByRuleCode(String amountType, CaseInfo caseInfo) {
        // 开关未开，返回逾期总金额
        if (!Objects.equals(switchConfigs.getAresTelNewAlgorithmSwitch(), 1)) {
            return caseInfo.getTotalOverdueAmount();
        }
        return AlgorithmUtils.getAmountByAmountType(caseInfo, amountType);
    }

    /**
     * 分案后月度记录保存(兼容兜底批次汇总)
     *
     * @param ruleCode 规则代码，用于筛选符合条件的分配记录。
     * @param collectorCodes 采集器代码列表，用于筛选包含指定采集器的分配记录。
     * @return 返回符合条件的每月分配记录列表。
     */
    public List<MonthAllocatedRecord> findMonthAllocatedRecords(RuleCode ruleCode, List<Long> collectorCodes) {
        BooleanBuilder allotBuilder = new BooleanBuilder();
        QMonthAllocatedRecord qQueueAllocatedRec = QMonthAllocatedRecord.monthAllocatedRecord;
        allotBuilder.and(qQueueAllocatedRec.allocatedYear.eq(LocalDateUtils.getCurrentYear())).and(qQueueAllocatedRec.allocatedMonth.eq(LocalDateUtils.getCurrentMonth()))
                .and(qQueueAllocatedRec.ruleCode.eq(ruleCode.getRuleCode()))
                .and(qQueueAllocatedRec.turnProperty.eq(TurnProperty.MAJOR))
                .and(qQueueAllocatedRec.userId.in(collectorCodes));
        return IterableUtils.toList(monthAllocatedRecRepository.findAll(allotBuilder));
    }

    /**
     * 初始化模型
     *
     * @param caseInfoList 案例信息列表，包含需要处理的案例。
     * @param handlerList 处理响应链表，包含处理案例的逻辑。
     * @param ruleCode 规则码，用于确定案例分配的规则。
     * @param type 类型，用于进一步区分案例的处理方式。
     * @return 返回一个链表，包含初始化的分配运行模型。
     */
    public LinkedList<AllotRunningModel> initDistributeModel(List<CaseInfo> caseInfoList, LinkedList<HandleResponse> handlerList, RuleCode ruleCode, String type) {
        /*
         * 分配数据模型
         **/
        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        if (handlerList.isEmpty()) {
            return distributeModels;
        }

        //参与分案的经办分案系数之和
        BigDecimal allHandleProportion = handlerList.stream().map(HandleResponse::getProportion)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        logger.info("切片算法，规则码：{}，参与分案的经办分案系数之和:{}", ruleCode.getRuleCode(), allHandleProportion);

        // 经办总案件数
        List<Long> idList = new ArrayList<>();
        handlerList.forEach(user -> idList.add(user.getId()));
        Integer userCaseCount;
        if ("Assist".equals(type)) {
            userCaseCount = caseInfoRecordRepository.findAssistCountByHandCode(idList);
        } else {
            userCaseCount = caseInfoRecordRepository.findCountByHandCode(idList);
        }
        logger.info("切片算法，规则码：{}，已分配案件数:{}", ruleCode.getRuleCode(), userCaseCount);

        // 待分配案件数量
        int distributeSize = caseInfoList.size();
        // 初次分案前对所有经办进行乱序排列
        Collections.shuffle(handlerList);
        //实例化迭代器
        Iterator<HandleResponse> iterator = handlerList.iterator();
        while (iterator.hasNext()) {
            //读取当前集合数据元素
            HandleResponse user = iterator.next();
//        for (HandleResponse user : handlerList) {
            List<String> byHandCode;
            if ("Assist".equals(type)) {
                byHandCode = caseInfoRecordRepository.findByAssistCollectorCode(user.getId());
            } else {
                byHandCode = caseInfoRecordRepository.findByHandCode(user.getId());
            }
            // 经办已分配案件数
            int handCaseSize = byHandCode.size();
            // 经办应分配案件数
            BigDecimal multiply;
            // if (allHandleProportion.equals(BigDecimal.ZERO)){
            if (allHandleProportion.compareTo(BigDecimal.ZERO) == 0) {
                multiply = BigDecimal.ZERO;
            } else {
                // 应分配案件数=((待分配案件数+已分配案件总数) / 所有经办的分案系数和) * 经办分案系数 - 经办已分配案件数
                multiply = new BigDecimal(distributeSize).add(new BigDecimal(userCaseCount))
                        .divide(allHandleProportion, 0, RoundingMode.DOWN)
                        .multiply(user.getProportion())
                        .subtract(new BigDecimal(handCaseSize))
                        .setScale(0, RoundingMode.DOWN);
            }

            int thisLoanInfoCount = multiply.intValue();
            logger.info("切片算法，规则码：{},经办:{},应分配案件数:{}", ruleCode.getRuleCode(), user.getRealName(), thisLoanInfoCount);
            if (thisLoanInfoCount < 0) {
                // 需要将当前经办清除 handlerList.remove(user);
                iterator.remove();
                logger.info("切片算法，规则码：{},应分配案件数小于0移除经办:{}", ruleCode, user.getRealName());
                return initDistributeModel(caseInfoList, handlerList, ruleCode, type);
            }

            AllotRunningModel preExecution = new AllotRunningModel();
            preExecution.setThisCaseCount(thisLoanInfoCount);
            preExecution.setHandleId(user.getId());
            preExecution.setRuleCode(ruleCode.getRuleCode());
            preExecution.setCollectorCode(user.getEmployeeNumber());
            preExecution.setProportion(user.getProportion());
            distributeModels.add(preExecution);
        }

        return distributeModels;
    }

    /**
     * 根据规则分配案例到执行模型中。
     *
     * 此方法接收一个案例信息列表、一个待分配的执行模型链表，以及一个规则代码。
     * 其目的是根据提供的规则代码，将案例分配到执行模型中，返回分配后的链表。
     *
     * @param caseInfoList 案例信息列表，包含待分配的案例。
     * @param distributeModels 待分配的执行模型链表，这些模型将被用于执行案例。
     * @param ruleCode 规则代码，用于决定案例如何被分配到执行模型。
     * @return 返回分配后的执行模型链表，每个模型可能被分配到一个或多个案例。
     */
    public LinkedList<AllotRunningModel> distributeCase(List<CaseInfo> caseInfoList, LinkedList<AllotRunningModel> distributeModels, RuleCode ruleCode) {

        // 根据逾期天数对所有的案件进行归并，把逾期天数相同的案件当作一个切片
        Map<Integer, List<CaseInfo>> caseInfoMap = caseInfoList.stream()
                .sorted(Comparator.comparing(CaseInfo::getTotalOverdueAmount))
                .collect(Collectors.toMap(CaseInfo::getOverdueDays,
                        caseInfo -> {
                            List<CaseInfo> caseInfos = new ArrayList<>();
                            caseInfos.add(caseInfo);
                            return caseInfos;
                        },
                        (List<CaseInfo> value1, List<CaseInfo> value2) -> {
                            value1.addAll(value2);
                            return value1;
                        }
                ));


        // 切片集合
        LinkedList<Integer> dayLinkedList = new LinkedList<>(caseInfoMap.keySet());

        // 待分配案件数量
        int distributeSize = caseInfoList.size();

        logger.info("-----------------------按轮次分配切片开始分案--------------------------------------");
        // other切片里案件
        LinkedList<CaseInfo> otherList = new LinkedList<>();
        Map<Integer, LinkedList<CaseInfo>> surplusCaseMap = new HashMap<>(dayLinkedList.size());
        // 分配次数
        int count = 0;
        for (int i = 0; i < distributeSize; i++) {

            /*
             * 1.对切片进行排序,排序方向一大一小，最终结果例如：1,9,2,8,3,7,4,6,5
             * 2.切片排序完成后，对切片内根据总逾期金额进行排序
             * 3.对于切片内排完顺序的案件，进行切片分案
             */

            Integer day = (count % 2 == 0) ? dayLinkedList.pollFirst() : dayLinkedList.pollLast();

            if (null != day) {
                logger.info("切片算法,规则码:{},切片:{},待分配案件数:{}", ruleCode.getRuleCode(), day, caseInfoMap.get(day).size());
                // 按照分案次数进行排序
                LinkedList<CaseInfo> caseInfoLinkedList = new LinkedList<>(caseInfoMap.get(day));

                // 统计未达到应分配案件数经办数量
                long handCount = distributeModels.stream().filter(AllotRunningModel::getAllocatedFlag).count();
                // 分配完成一轮后，“待分配案件数”小于“待分配用户数”，跳出当前切片
                if (caseInfoLinkedList.size() < handCount) {
                    // 当前切片该剩余“待分配案件数”大于“当前待分配用户”，案件收进other切片，进行新一轮分案
                    otherList.addAll(caseInfoLinkedList);
                } else {
                    // 进行轮询分案
                    count = allocatedCaseForSlicingAlgorithm(caseInfoLinkedList, distributeModels, ruleCode, day, otherList, surplusCaseMap, count);
                }
            }
        }

        if (!otherList.isEmpty()) {
            if (count % 2 == 0) {
                otherList = otherList.stream()
                        .sorted(Comparator.comparing(CaseInfo::getOverdueDays).thenComparing(CaseInfo::getTotalOverdueAmount).reversed())
                        .collect(Collectors.toCollection(LinkedList::new));
            } else {
                otherList = otherList.stream()
                        .sorted(Comparator.comparing(CaseInfo::getOverdueDays).thenComparing(CaseInfo::getTotalOverdueAmount))
                        .collect(Collectors.toCollection(LinkedList::new));
            }

            logger.info("-----------------------other切片开始分案--------------------------------------");

            // 存在other切片，对案件进行重新分配
            allocatedCaseForOther(otherList, distributeModels, ruleCode, count);
        }

        if (!otherList.isEmpty()) {

            logger.info("-----------------------剩余案件开始分案--------------------------------------");

            // 还有剩余的未分配案件
            // 将所有本次参与分配的用户按【分案系数】降序排序
            distributeModels.sort(Comparator.comparing(AllotRunningModel::getProportion).reversed());

            // 将剩余未分配案件（排序不变）依次分配用户
            outer:
            if (!otherList.isEmpty()) {
                int lastListSize = otherList.size();

                for (int i = 0; i < lastListSize; i++) {
                    for (AllotRunningModel runDistributeModel : distributeModels) {
                        CaseInfo caseInfo = otherList.pollFirst();
                        if (null == caseInfo) {
                            break outer;
                        }
                        distribute(runDistributeModel, caseInfo, ruleCode);
                    }
                }
            }
        }

        distributeModels.forEach(distribute -> {

            BigDecimal allocatedAmountAvg = BigDecimal.ZERO;
            if (distribute.getCaseInfo().size() != 0) {
                allocatedAmountAvg = distribute.getAllocatedAmount()
                        .divide(new BigDecimal(distribute.getCaseInfo().size()), 2, RoundingMode.HALF_UP);
            }

            logger.info("切片算法,规则码:{},案件分配结束,分配催收员:{},分案系数:{},案件累计金额:{},案件数:{},新分配件均:{}",
                    ruleCode.getRuleCode(),
                    distribute.getHandleId(),
                    distribute.getProportion(),
                    distribute.getAllocatedAmount(),
                    distribute.getCaseInfo().size(),
                    allocatedAmountAvg);

        });

        return distributeModels;
    }


    /**
     * 户数均分-切片算法
     *
     * @param caseInfoList 可分配客户信息
     * @param users        分案开关为开启的经办信息
     * @param ruleCode     规则码信息
     * @param taskLog      分案任务
     * @param allUserInfo  当前规则码下未过滤的经办
     */
    public void allotNumberAverageSlicingAlgorithm(List<CaseInfo> caseInfoList,
                                                   List<User> users,
                                                   RuleCode ruleCode,
                                                   TaskLog taskLog,
                                                   List<User> allUserInfo) {
        logger.info("切片算法,开始分案,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());

        List<HandleResponse> handlers = this.handleResponses(users);

        LinkedList<HandleResponse> handleResponseLinkedList = new LinkedList<>(handlers);
        LinkedList<AllotRunningModel> distributeModels = initDistributeModel(caseInfoList, handleResponseLinkedList, ruleCode, "Major");

        // 执行算法
        distributeCase(caseInfoList, distributeModels, ruleCode);
        distributeModels.forEach(distribute -> {
            BigDecimal allocatedAmountAvg = BigDecimal.ZERO;
            if (!distribute.getCaseInfo().isEmpty()) {
                allocatedAmountAvg = distribute.getAllocatedAmount()
                        .divide(new BigDecimal(distribute.getCaseInfo().size()), 2, RoundingMode.HALF_UP);
            }

            logger.info("切片算法,规则码：{},案件分配结束,分配催收员:{},分案系数:{},案件累计金额:{},案件数:{},新分配件均:{}",
                    ruleCode.getRuleCode(),
                    distribute.getHandleId(),
                    distribute.getProportion(),
                    distribute.getAllocatedAmount(), distribute.getCaseInfo().size(),
                    allocatedAmountAvg);
        });

        //处理分案过程的数据
        dealWithAllotResult(distributeModels, taskLog, ruleCode, null, allUserInfo, caseInfoList.size());
    }

    /**
     * 户数均分-切片算法
     *
     * @param caseInfoList 可分配客户信息
     * @param users        分案开关为开启的经办信息
     * @param ruleCode     规则码信息
     * @param taskLog      分案任务
     * @param allUserInfo  当前规则码下未过滤的经办
     */
    public void allotNumberAverageSlicingAlgorithmV2(List<CaseInfo> caseInfoList,
                                                   List<User> users,
                                                   RuleCode ruleCode,
                                                   TaskLog taskLog,
                                                   List<User> allUserInfo) {
        logger.info("切片算法,开始分案,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());

        List<HandleResponse> handlers = this.handleResponses(users);

        LinkedList<HandleResponse> handleResponseLinkedList = new LinkedList<>(handlers);
        LinkedList<AllotRunningModel> distributeModels = initDistributeModel(caseInfoList, handleResponseLinkedList, ruleCode, "Major");

        // 进行分案 2022年10月25日 新增新的算法版本
        RuleCodeAlgorithm ruleCodeAlgorithm = ruleCodeService.queryAlgorithmByRuleCode(ruleCode.getRuleCode());
        // 新算法
        AlgorithmAbstractHandler handler = algorithmHandlerFactory.getHandlerMap(AlgorithmHandlerEnum.NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_TEL.name());
        AllotInputDTO allotInputDTO = new AllotInputDTO();
        allotInputDTO.setCaseInfoList(caseInfoList);
        allotInputDTO.setRuleCode(ruleCode.getRuleCode());
        allotInputDTO.setDistributeModels(distributeModels);
        handler.dealAllot(allotInputDTO);

        distributeModels.forEach(distribute -> {
            BigDecimal allocatedAmountAvg = BigDecimal.ZERO;
            if (!distribute.getCaseInfo().isEmpty()) {
                allocatedAmountAvg = distribute.getAllocatedAmount()
                        .divide(new BigDecimal(distribute.getCaseInfo().size()), 2, RoundingMode.HALF_UP);
            }

            logger.info("切片算法,规则码：{},案件分配结束,分配催收员:{},分案系数:{},案件累计金额:{},案件数:{},新分配件均:{}",
                    ruleCode.getRuleCode(),
                    distribute.getHandleId(),
                    distribute.getProportion(),
                    distribute.getAllocatedAmount(), distribute.getCaseInfo().size(),
                    allocatedAmountAvg);
        });

        //处理分案过程的数据
        dealWithAllotResult(distributeModels, taskLog, ruleCode, null, allUserInfo, caseInfoList.size());
    }

    /**
     * 处理用户数据并生成处理响应的列表。
     *
     * 此方法接收一个用户列表，处理每个用户的数据，并返回一个处理响应的列表。
     * 处理响应可能包括操作结果、错误信息等。
     *
     * @param users 用户列表，包含需要处理的用户数据。
     * @return 返回一个处理响应的列表，每个用户数据处理后对应一个处理响应。
     */
    public List<HandleResponse> handleResponses(List<User> users) {
        List<HandleResponse> handleResponses = new ArrayList<>();
        users.forEach(user -> {
            HandleResponse handleResponse = new HandleResponse();
            handleResponse.setId(user.getId());
            handleResponse.setUserId(user.getId());
            handleResponse.setCaseSwitch(user.getCaseSwitch());
            handleResponse.setProportion(user.getProportion());
            handleResponse.setEmployeeNumber(user.getEmployeeNumber());
            handleResponse.setRealName(user.getRealName());
            handleResponse.setUserStatus(user.getUserStatus());
            handleResponse.setDeptName(user.getDepartment().getDeptName());
            handleResponses.add(handleResponse);
        });
        return handleResponses;

    }


    /**
     * @param distributionMode     经办分配模型
     * @param entityModelList      待分配的实体信息
     * @param handles              经办信息
     * @param changeHandType       转手标识
     * @param queueAllocatedRecMap 月度均分记录
     * @Description 按金额平均分配  首先处理转手问题，转手问题处理完成后 按照平均金额进行分配
     * @Date 2020/11/24 17:26
     **/
    public void allotByAverageAmount(LinkedList<AllotRunningModel> distributionMode, List<EntityModel> entityModelList, List<Handle> handles, ChangeHandType changeHandType,
                                     Map<String, MonthAllocatedRecord> queueAllocatedRecMap, BigDecimal distributeMoney) {
        BigDecimal divide = distributeMoney.divide(BigDecimal.valueOf(handles.size()), BigDecimal.ROUND_CEILING);
        //处理转手
        changeHandHandler(entityModelList, handles, changeHandType, distributionMode, queueAllocatedRecMap);
        LinkedList<EntityModel> entityModelLinkedList = Lists.newLinkedList(entityModelList);
        entityModelLinkedList.sort(Comparator.comparing(EntityModel::getEntityOverdueAmount));
        distributionMode.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
        //计算可以分配多少轮
        int round = entityModelLinkedList.size() > handles.size() ? (entityModelLinkedList.size() / handles.size()) : (entityModelLinkedList.size() / handles.size() + 1);
        loop:
        for (int k = 1; k <= round; k++) {
            for (AllotRunningModel runDistributeModel : distributionMode) {
                if (entityModelLinkedList.isEmpty()) {
                    break loop;
                }
                if (runDistributeModel.getAllocatedAmount().compareTo(divide) >= 0) {
                    continue;
                }
                EntityModel entityModel = (k % 2 == 0) ? entityModelLinkedList.pollFirst() : entityModelLinkedList.pollLast();
                runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
                runDistributeModel.setAllocatedAmount(runDistributeModel.getAllocatedAmount().add(entityModel.getEntityOverdueAmount()));
                List<EntityModel> alloted = runDistributeModel.getEntityModelList();
                alloted.add(entityModel);
                runDistributeModel.setEntityModelList(alloted);
                entityModelLinkedList.remove(entityModel);
                addAllotMonthRecord(queueAllocatedRecMap, entityModel, runDistributeModel.getCollectorCode());
            }
        }
        //处理剩余
        if (!entityModelLinkedList.isEmpty()) {
            handleSurplus(distributionMode, entityModelLinkedList, queueAllocatedRecMap);
        }
    }

    /**
     * @param allotDataMode        分配模型
     * @param entityModelList      待分配的实体集合
     * @param queueAllocatedRecMap 经办月度分配信息
     * @Description 处理剩余未分配的案件, 首先将已分配的数据排序，保证已分配最小金额首先进行分配
     * @Date 2020/12/1 10:38
     **/
    private void handleSurplus(LinkedList<AllotRunningModel> allotDataMode, LinkedList<EntityModel> entityModelList, Map<String, MonthAllocatedRecord> queueAllocatedRecMap) {
        allotDataMode.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
        entityModelList.sort(Comparator.comparing(EntityModel::getEntityOverdueAmount));
        int round;
        if (entityModelList.size() % allotDataMode.size() > 0) {
            round = entityModelList.size() / allotDataMode.size() + 1;
        } else {
            round = entityModelList.size() / allotDataMode.size();
        }
        loop:
        for (int k = 1; k <= round; k++) {
            for (AllotRunningModel runDistributeModel : allotDataMode) {
                if (entityModelList.isEmpty()) {
                    break loop;
                }
                EntityModel entityModel = (k % 2 == 0) ? entityModelList.pollFirst() : entityModelList.pollLast();
                runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
                runDistributeModel.setAllocatedAmount(runDistributeModel.getAllocatedAmount().add(entityModel.getEntityOverdueAmount()));
                List<EntityModel> alloted = runDistributeModel.getEntityModelList();
                alloted.add(entityModel);
                runDistributeModel.setEntityModelList(alloted);
                entityModelList.remove(entityModel);
                addAllotMonthRecord(queueAllocatedRecMap, entityModel, runDistributeModel.getCollectorCode());
            }
        }
    }


    /**
     * @param entityModelList      待分配的实体集合
     * @param handlers             本次分配所选要分配的经办信息
     * @param changeHandType       转手标识
     * @param distributionMode     分配模型
     * @param queueAllocatedRecMap 本月度该催收员分配记录
     * @Description 转手处理 不设置转手类型不做处理
     * @Date 2020/12/7 14:27
     **/
    private void changeHandHandler(List<EntityModel> entityModelList, List<Handle> handlers, ChangeHandType changeHandType, LinkedList<AllotRunningModel> distributionMode, Map<String, MonthAllocatedRecord> queueAllocatedRecMap) {
        //Set<String> handlerCodes = handlers.stream().map(Handle::getHandCode).collect(Collectors.toSet());
        Set<String> handlerCodes = new HashSet<>();
        switch (changeHandType) {
            case FORCE:
                dealWithForceChange(entityModelList, handlerCodes, distributionMode, queueAllocatedRecMap);
                break;
            case FIRST:
                dealWithFirstChange(entityModelList, handlerCodes, distributionMode, queueAllocatedRecMap);
                break;
            case PRIOR:
                dealWithPriorChange(entityModelList, handlerCodes, distributionMode, queueAllocatedRecMap);
                break;
            default:
                break;
        }
    }

    /**
     * @param entityModelList      待分配的实体集合
     * @param handlerCodes         本次分配所选要分配的经办信息
     * @param runDistributeModels  分配模型
     * @param queueAllocatedRecMap 本月度该催收员分配记录
     * @Description 优先转手 计算是否有可转手的对象 如果转手成功 则从分配列表中去除 如果转手未成功则继续分配。
     * @Date 2020/12/7 10:04
     **/
    private void dealWithFirstChange(List<EntityModel> entityModelList, Set<String> handlerCodes, LinkedList<AllotRunningModel> runDistributeModels, Map<String, MonthAllocatedRecord> queueAllocatedRecMap) {
        List<EntityModel> changeHandData = entityModelList.stream().filter(entityModel -> !entityModel.getCodes().isEmpty()).collect(Collectors.toList());
        changeHandData.sort(Comparator.comparing(EntityModel::getEntityOverdueAmount).reversed());
        for (EntityModel entityModel : changeHandData) {
            Set<String> set = new HashSet<>(handlerCodes);
            Set<String> forceHandCodes = isForceHand(set, entityModel.getCodes());
            if (forceHandCodes.size() == 0) {
                logger.info("没有转手对象{}", entityModel.getCodes());
                continue;
            }
            dealWithChangeAlloted(runDistributeModels, forceHandCodes, entityModel, queueAllocatedRecMap);
            entityModelList.remove(entityModel);
        }
    }

    /**
     * @param runDistributeModels  分配模型
     * @param forceHandCodes       转手对象code
     * @param entityModel          分配的实体
     * @param queueAllocatedRecMap 经办月度分配信息
     */
    private void dealWithChangeAlloted(LinkedList<AllotRunningModel> runDistributeModels, Set<String> forceHandCodes, EntityModel entityModel, Map<String, MonthAllocatedRecord> queueAllocatedRecMap) {
        /*
         * 过滤可以分配的对象 每次取最小值分配  保证转手后金额均匀分配到每个人身上
         **/
        List<AllotRunningModel> preExecutions = runDistributeModels.stream().filter(preExecution -> forceHandCodes.contains(preExecution.getCollectorCode())).collect(Collectors.toList());
        preExecutions.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
        AllotRunningModel preExecution = preExecutions.get(0);
        preExecution.getEntityModelList().add(entityModel);
        preExecution.setAllocatedCount(preExecution.getAllocatedCount() + 1);
        preExecution.setAllocatedAmount(preExecution.getAllocatedAmount().add(entityModel.getEntityOverdueAmount()));
        preExecution.setMonthAllocateCount(preExecution.getMonthAllocateCount() + 1);
        preExecution.setMonthAllocateAmount(preExecution.getMonthAllocateAmount().add(entityModel.getEntityOverdueAmount()));
        //添加月度分配记录
        addAllotMonthRecord(queueAllocatedRecMap, entityModel, preExecution.getCollectorCode());
    }


    /**
     * @param entityModelList      待分配实体信息
     * @param handlerCodes         经办codes
     * @param distributionModeList 分配模型
     * @param queueAllocatedRecMap 月度分配信息
     * @Description 分给前手 取交集，计算是否有可分配对象
     * @Date 2020/12/7 9:18
     **/
    private void dealWithPriorChange(List<EntityModel> entityModelList, Set<String> handlerCodes, LinkedList<AllotRunningModel> distributionModeList, Map<String, MonthAllocatedRecord> queueAllocatedRecMap) {
        List<EntityModel> changeHandData = entityModelList.stream().filter(entityModel -> !entityModel.getCodes().isEmpty()).collect(Collectors.toList());
        for (EntityModel entityModel : changeHandData) {
            Set<String> set = new HashSet<>(handlerCodes);
            Set<String> priorHandIds = isHasSame(set, entityModel.getCodes());
            if (priorHandIds.size() == 0) {
                logger.info("没有前手信息,{}", entityModel.getCodes());
                continue;
            }
            dealWithChangeAlloted(distributionModeList, priorHandIds, entityModel, queueAllocatedRecMap);
            entityModelList.remove(entityModel);
        }
    }


    /**
     * @param entityModelList           要分配的实体信息
     * @param handlerCodes              经办code集合
     * @param distributeModelLinkedList 经办分配模型
     * @param queueAllocatedRecMap      经办月度分配信息
     * @Description 强制转手处理 计算转手对象 将该数据从带分配数据中去除。如无转手对象、
     * 则不进行分配。
     * @Date 2020/12/4 15:11
     **/
    private void dealWithForceChange(List<EntityModel> entityModelList, Set<String> handlerCodes, LinkedList<AllotRunningModel> distributeModelLinkedList, Map<String, MonthAllocatedRecord> queueAllocatedRecMap) {
        List<EntityModel> changeHandData = entityModelList.stream().filter(entityModel -> !entityModel.getCodes().isEmpty()).collect(Collectors.toList());
        if (changeHandData.isEmpty()) {
            return;
        }
        entityModelList.removeAll(changeHandData);
        changeHandData.sort(Comparator.comparing(EntityModel::getEntityOverdueAmount).reversed());
        for (EntityModel entityModel : changeHandData) {
            Set<String> set = new HashSet<>(handlerCodes);
            Set<String> forceHandCoeds = isForceHand(set, entityModel.getCodes());
            if (forceHandCoeds.size() == 0) {
                logger.info("强制转手失败，没有转手对象{}", entityModel.getCodes());
                continue;
            }
            dealWithChangeAlloted(distributeModelLinkedList, forceHandCoeds, entityModel, queueAllocatedRecMap);
        }
    }

    /**
     * @param queueAllocatedRecMap 月度分配记录
     * @param entityModel          分配的实体
     * @param agentCode            分配到的经办Code
     * @Description 添加月度分配记录
     */
    public void addAllotMonthRecord(Map<String, MonthAllocatedRecord> queueAllocatedRecMap, EntityModel entityModel, String agentCode) {
        MonthAllocatedRecord monthAllocatedRecord = queueAllocatedRecMap.get(agentCode);
        if (Objects.isNull(monthAllocatedRecord)) {
            MonthAllocatedRecord newMonthAllocatedRecord = new MonthAllocatedRecord();
            newMonthAllocatedRecord.setHandleCode(agentCode);
            newMonthAllocatedRecord.setAllocatedMonth(LocalDateUtils.getCurrentMonth());
            newMonthAllocatedRecord.setAllocatedYear(LocalDateUtils.getCurrentYear());
            newMonthAllocatedRecord.setAllocatedNumber(1);
            newMonthAllocatedRecord.setAllocatedAmount(entityModel.getEntityOverdueAmount());
            queueAllocatedRecMap.put(agentCode, newMonthAllocatedRecord);
        } else {
            monthAllocatedRecord.setAllocatedNumber(Math.addExact(1, monthAllocatedRecord.getAllocatedNumber()));
            monthAllocatedRecord.setAllocatedAmount(monthAllocatedRecord.getAllocatedAmount().add(entityModel.getEntityOverdueAmount()));
            queueAllocatedRecMap.put(agentCode, monthAllocatedRecord);
        }
    }

    /**
     * @param distributeModels     分配模型
     * @param entityModelList      待分配实体集合
     * @param handlers             经办
     * @param changeHandType       转手标识
     * @param queueAllocatedRecMap 分配记录
     * @param allocatedSum         月度分配数量平均值
     * @param allocatedAmount      月度分配金额平均值
     * @Description 月度按数量均分  根据平均数量 以及 平均金额进行分配  分配过程中如果为满足数量且已达到平均分配金额，
     * 取最低位分配，反之取高位分配。
     */
    public void allotByMonthAverageNumber(LinkedList<AllotRunningModel> distributeModels, List<EntityModel> entityModelList, List<Handle> handlers, ChangeHandType changeHandType,
                                          Map<String, MonthAllocatedRecord> queueAllocatedRecMap, int allocatedSum, BigDecimal allocatedAmount) {
        LinkedList<EntityModel> entityModelLinkedList = dealWithChangeHandlerAndSort(distributeModels, entityModelList, handlers, changeHandType, queueAllocatedRecMap);
        distributeModels.sort(Comparator.comparing(AllotRunningModel::getMonthAllocateCount));
        outer:
        for (AllotRunningModel allotRunningModel : distributeModels) {
            int count = allotRunningModel.getMonthAllocateCount();
            while (true) {
                if (entityModelLinkedList.size() == 0) {
                    break outer;
                }
                if (count == allocatedSum) {
                    break;
                }
                EntityModel entityModel = allotRunningModel.getMonthAllocateAmount().compareTo(allocatedAmount) >= 0 ? entityModelLinkedList.pollFirst() : entityModelLinkedList.pollLast();
                allotRunningModel.getEntityModelList().add(entityModel);
                allotRunningModel.setAllocatedCount(allotRunningModel.getAllocatedCount() + 1);
                allotRunningModel.setAllocatedAmount(allotRunningModel.getAllocatedAmount().add(entityModel.getEntityOverdueAmount()));
                allotRunningModel.setMonthAllocateCount(allotRunningModel.getMonthAllocateCount() + 1);
                allotRunningModel.setMonthAllocateAmount(allotRunningModel.getMonthAllocateAmount().add(entityModel.getEntityOverdueAmount()));
                //添加月度分配记录
                addAllotMonthRecord(queueAllocatedRecMap, entityModel, allotRunningModel.getCollectorCode());
                entityModelLinkedList.remove(entityModel);
                ++count;
            }
        }
        if (entityModelLinkedList.size() > 0) {
            handleMonthAllocatSurplus(distributeModels, entityModelLinkedList, queueAllocatedRecMap);
        }
    }

    /**
     * 户数注水
     *
     * @param caseInfoList 待分配的案件
     * @param users        经办
     * @param ruleCode     规则码
     * @param taskLog      分案任务
     * @Description
     */
    public void allotNumberWater(List<CaseInfo> caseInfoList, List<User> users, RuleCode ruleCode, TaskLog taskLog, List<User> allUserInfo) {
        logger.info("规则码开始分案,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoList.size(), LocalDateUtils.getDateStr());
        /*
         * 分配数据模型
         **/
//        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        Map<Long, AllotRunningModel> allotModelMap = new HashMap<>();
        for (User user : users) {
            AllotRunningModel preExecution = new AllotRunningModel();
            preExecution.setRuleCode(ruleCode.getRuleCode());
            preExecution.setHandleId(user.getId());
            preExecution.setCollectorCode(user.getEmployeeNumber());
            // 经办名下存量案件逾期总金额
            preExecution.setStockOverdueMoney(caseInfoRecordRepository.overdueMoney(user.getId()));
//            distributeModels.add(preExecution);
            allotModelMap.put(user.getId(), preExecution);
        }
        List<Long> collectorIds = users.stream().map(User::getId).collect(Collectors.toList());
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
//                AllotRunningModel preExecution = distributeModels.stream().filter(allotRunningModel -> Objects.equals(record.getUserId(), allotRunningModel.getHandleId())).findFirst().get();
//                preExecution.setMonthAllocateCount(record.getAllocatedNumber());
//                preExecution.setMonthAllocateAmount(record.getAllocatedAmount());
            });
        }
        // 将案件按逾期金额进行降序排序
        caseInfoList.sort(Comparator.comparing(CaseInfo::getTotalOverdueAmount).reversed());
        LinkedList<CaseInfo> caseInfoLinkedList = Lists.newLinkedList(caseInfoList);
        //进行分案
        allocatedCaseForNumberWaterSort(caseInfoLinkedList, allotModelMap, queueAllocatedRecMap, ruleCode);

        LinkedList<AllotRunningModel> runningModels = Lists.newLinkedList(allotModelMap.values());
        //处理分案中的数据
        dealWithAllotResult(runningModels, taskLog, ruleCode, queueAllocatedRecMap, allUserInfo, caseInfoList.size());
        logger.info("规则码案件分配结束,规则码:{},结束时间:{}", ruleCode.getRuleCode(), LocalDateUtils.getDateStr());

    }

    /**
     * 处理分配模型和排序。
     * 根据不同的处理类型，对实体模型进行处理并排序。此方法用于在分配运行模型后，根据处理者的信息和变更类型，
     * 对实体模型进行相应的处理，如分配处理者、排序等操作。处理完成后，返回一个包含处理结果的链表。
     *
     * @param distributeModels 分配运行模型的链表，包含待处理的模型。
     * @param entityModelList 实体模型列表，用于存储处理后的模型。
     * @param handlers 处理者列表，用于根据处理类型为实体模型分配处理者。
     * @param changeHandType 变更处理类型，用于指示当前的处理操作是添加处理者还是移除处理者。
     * @param queueAllocatedRecMap 月度分配记录映射，用于存储和查询分配记录。
     * @return 包含处理后的实体模型的链表，按特定顺序排序。
     */
    private LinkedList<EntityModel> dealWithChangeHandlerAndSort(LinkedList<AllotRunningModel> distributeModels, List<EntityModel> entityModelList, List<Handle> handlers, ChangeHandType changeHandType,
                                                                 Map<String, MonthAllocatedRecord> queueAllocatedRecMap) {
        changeHandHandler(entityModelList, handlers, changeHandType, distributeModels, queueAllocatedRecMap);
        LinkedList<EntityModel> entityModelLinkedList = Lists.newLinkedList(entityModelList);
        entityModelLinkedList.sort(Comparator.comparing(EntityModel::getEntityOverdueAmount));
        return entityModelLinkedList;
    }

    /**
     * @param distributeModels     分配模型
     * @param entityModelList      待分配实体集合
     * @param handlers             要分配的经办
     * @param changeHandType       转手标识
     * @param queueAllocatedRecMap 记录
     * @param allocatedAmount      月度分配平均分配金额
     */
    public void allotByMonthAverageAmount(LinkedList<AllotRunningModel> distributeModels, List<EntityModel> entityModelList, List<Handle> handlers, ChangeHandType changeHandType,
                                          Map<String, MonthAllocatedRecord> queueAllocatedRecMap, BigDecimal allocatedAmount) {
        LinkedList<EntityModel> entityModelLinkedList = dealWithChangeHandlerAndSort(distributeModels, entityModelList, handlers, changeHandType, queueAllocatedRecMap);
        distributeModels.sort(Comparator.comparing(AllotRunningModel::getMonthAllocateAmount));
        outer:
        for (AllotRunningModel allotRunningModel : distributeModels) {
            BigDecimal amountTotal = allotRunningModel.getMonthAllocateAmount();
            boolean flag = true;
            while (true) {
                if (entityModelLinkedList.size() == 0) {
                    break outer;
                }
                if (amountTotal.compareTo(allocatedAmount) >= 0) {
                    break;
                }
                EntityModel entityModel = flag ? entityModelLinkedList.pollLast() : entityModelLinkedList.pollFirst();
                allotRunningModel.getEntityModelList().add(entityModel);
                allotRunningModel.setAllocatedCount(allotRunningModel.getAllocatedCount() + 1);
                allotRunningModel.setAllocatedAmount(allotRunningModel.getAllocatedAmount().add(entityModel.getEntityOverdueAmount()));
                allotRunningModel.setMonthAllocateCount(allotRunningModel.getMonthAllocateCount() + 1);
                allotRunningModel.setMonthAllocateAmount(allotRunningModel.getMonthAllocateAmount().add(entityModel.getEntityOverdueAmount()));
                addAllotMonthRecord(queueAllocatedRecMap, entityModel, allotRunningModel.getCollectorCode());
                entityModelLinkedList.remove(entityModel);
                flag = !flag;
                amountTotal = amountTotal.add(entityModel.getEntityOverdueAmount());
            }
        }
        if (entityModelLinkedList.size() > 0) {
            handleMonthAllocatSurplus(distributeModels, entityModelLinkedList, queueAllocatedRecMap);
        }

    }

    /**
     * @param allotDataMode        分配模型
     * @param entityModelList      待分配的实体集合
     * @param queueAllocatedRecMap 经办月度分配信息
     * @Description 处理月度均分剩余未分配的案件, 首先将已分配的数据排序，保证已分配最小金额首先进行分配
     * @Date 2020/12/1 10:38
     **/
    private void handleMonthAllocatSurplus(LinkedList<AllotRunningModel> allotDataMode, LinkedList<EntityModel> entityModelList,
                                           Map<String, MonthAllocatedRecord> queueAllocatedRecMap) {
        allotDataMode.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
        entityModelList.sort(Comparator.comparing(EntityModel::getEntityOverdueAmount));
        int round;
        if (entityModelList.size() % allotDataMode.size() > 0) {
            round = entityModelList.size() / allotDataMode.size() + 1;
        } else {
            round = entityModelList.size() / allotDataMode.size();
        }
        loop:
        for (int k = 1; k <= round; k++) {
            for (AllotRunningModel runDistributeModel : allotDataMode) {
                if (entityModelList.isEmpty()) {
                    break loop;
                }
                EntityModel entityModel = entityModelList.pollLast();
                runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
                runDistributeModel.setAllocatedAmount(runDistributeModel.getAllocatedAmount().add(entityModel.getEntityOverdueAmount()));
                List<EntityModel> alloted = runDistributeModel.getEntityModelList();
                alloted.add(entityModel);
                runDistributeModel.setEntityModelList(alloted);
                entityModelList.remove(entityModel);
                addAllotMonthRecord(queueAllocatedRecMap, entityModel, runDistributeModel.getCollectorCode());
            }
        }
    }


    /**
     * @param settingCollectorIds 经办设置的ids
     * @param codes
     * @return 差集
     * @Description 取差集 计算可转手的经办
     */
    private Set<String> isForceHand(Set<String> settingCollectorIds, Set<String> codes) {
        settingCollectorIds.removeAll(codes);
        return settingCollectorIds;
    }

    /**
     * @param settingCollectorCodes 经办设置的codes
     * @param codes
     * @return 交集
     * @Description 取交集
     */
    private Set<String> isHasSame(Set<String> settingCollectorCodes, Set<String> codes) {
        settingCollectorCodes.retainAll(codes);
        return settingCollectorCodes;
    }

    /**
     * 切片分配
     *
     * @param caseInfoLinkedList 可分配案件
     * @param distributeModels   分配模型
     * @return
     */
    private int allocatedCaseForSlicingAlgorithm(LinkedList<CaseInfo> caseInfoLinkedList,
                                                 LinkedList<AllotRunningModel> distributeModels,
                                                 RuleCode ruleCode,
                                                 Integer day,
                                                 LinkedList<CaseInfo> otherList,
                                                 Map<Integer, LinkedList<CaseInfo>> surplusCaseMap,
                                                 int count) {
//        logger.info("当前执行切片分配,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoLinkedList.size(), LocalDateUtils.getDateStr());
        logger.info("count:{}", count);

        //计算可以分配多少轮
        int round = caseInfoLinkedList.size() / distributeModels.size() + 1;

        out:
        for (int k = 0; k <= round; k++) {
            // 统计未达到应分配案件数经办数量
            long handCount = distributeModels.stream().filter(AllotRunningModel::getAllocatedFlag).count();
            // 分配完成一轮后，“待分配案件数”小于“待分配用户数”，跳出当前切片
            if (caseInfoLinkedList.size() < handCount) {
                break;
            }

            if (count > 0) {
                // 分配完一轮后，进行新一轮分配后，对于经办已分配的案件金额进行重新排序
                if (count % 2 == 0) {
                    distributeModels.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
                } else {
                    distributeModels.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount).reversed());
                }
            }

            for (AllotRunningModel runDistributeModel : distributeModels) {
                if (runDistributeModel.getAllocatedFlag()) {
                    CaseInfo caseInfo = (count % 2 == 0) ? caseInfoLinkedList.pollLast() : caseInfoLinkedList.pollFirst();

                    if (caseInfo == null) {
                        break out;
                    }
                    distribute(runDistributeModel, caseInfo, ruleCode);

                    if (caseInfoLinkedList.isEmpty()) {
                        break out;
                    }
                }
            }
        }

        count++;

        // 处理剩余案件
        if (!caseInfoLinkedList.isEmpty()) {
            surplusCaseMap.put(day, caseInfoLinkedList);
        }

        if (!caseInfoLinkedList.isEmpty()) {
            otherList.addAll(caseInfoLinkedList);
        }

//        logger.info("已完成切片分配,规则码:{},分配案件数:{},结束时间:{}", ruleCode.getRuleCode(), caseInfoLinkedList.size(), LocalDateUtils.getDateStr());

        return count;
    }

    /**
     * 其他切片分配
     *
     * @param caseInfoLinkedList 可分配案件
     * @param distributeModels   分配模型
     * @return 轮数
     */
    private int allocatedCaseForOther(LinkedList<CaseInfo> caseInfoLinkedList,
                                      LinkedList<AllotRunningModel> distributeModels,
                                      RuleCode ruleCode,
                                      int count) {

        // 统计未达到应分配案件数经办数量
        long handCount = distributeModels.stream().filter(AllotRunningModel::getAllocatedFlag).count();
        if (handCount == 0) {
            // 没有可以分配的经办
            return count;
        }

        // 分配完成一轮后，“待分配案件数”小于“待分配用户数”，跳出当前切片
        if (caseInfoLinkedList.size() < handCount) {
            // 当前切片该剩余“待分配案件数”大于“当前待分配用户”，不进行other切片
            return count;
        }

        List<AllotRunningModel> waitAllotModelList;

        if (count % 2 == 0) {
            waitAllotModelList = distributeModels.stream().filter(AllotRunningModel::getAllocatedFlag)
                    .sorted(Comparator.comparing(AllotRunningModel::getOverdueDayAverage).thenComparing(AllotRunningModel::getAmountAverage))
                    .collect(Collectors.toList());
        } else {
            waitAllotModelList = distributeModels.stream().filter(AllotRunningModel::getAllocatedFlag)
                    .sorted(Comparator.comparing(AllotRunningModel::getOverdueDayAverage).thenComparing(AllotRunningModel::getAmountAverage).reversed())
                    .collect(Collectors.toList());
        }

        // 计算可以分配多少轮
        int round = caseInfoLinkedList.size();

        out:
        for (int k = 0; k < round; k++) {

            if (count % 2 == 0) {
                waitAllotModelList.sort(Comparator.comparing(AllotRunningModel::getOverdueDayAverage).thenComparing(AllotRunningModel::getAmountAverage));
            } else {
                waitAllotModelList.sort(Comparator.comparing(AllotRunningModel::getOverdueDayAverage).thenComparing(AllotRunningModel::getAmountAverage).reversed());
            }

            for (AllotRunningModel runDistributeModel : waitAllotModelList) {
                if (runDistributeModel.getAllocatedFlag()) {
                    CaseInfo caseInfo = (count % 2 == 0) ? caseInfoLinkedList.pollFirst() : caseInfoLinkedList.pollLast();

                    if (null == caseInfo) {
                        break out;
                    }
                    distribute(runDistributeModel, caseInfo, ruleCode);

                    if (caseInfoLinkedList.isEmpty()) {
                        break out;
                    }
                }
            }

            count++;
        }

        if (!waitAllotModelList.isEmpty()) {
            // 重新装回整个模型里
            for (AllotRunningModel wait : waitAllotModelList) {
                ListIterator<AllotRunningModel> iterator = distributeModels.listIterator();//实例化迭代器
                while (iterator.hasNext()) {

                    AllotRunningModel runDistributeModel = iterator.next();//读取当前集合数据元素
                    if (runDistributeModel.getHandleId().equals(wait.getHandleId())) {
                        iterator.remove();
                        iterator.add(wait);
                        break;
                    }
//                for (AllotRunningModel runDistributeModel : distributeModels) {
//                    if (runDistributeModel.getHandleId().equals(wait.getHandleId())) {
//                        distributeModels.remove(runDistributeModel);
//                        distributeModels.add(wait);
//                        break;
//                    }
                }
            }
        }

        return count;
    }

    /**
     * 分配案件的执行方法。
     * 该方法用于根据特定的规则码和案件信息，将案件分配给指定的催收员。
     * 切片算法的核心在于根据案件的特征（如逾期天数、逾期金额等）来决定案件的分配。
     *
     * @param runDistributeModel 切片运行模型，包含分配规则等信息。
     * @param caseInfo 案件信息，包含客户号、逾期天数、逾期金额等案件相关数据。
     * @param ruleCode 规则码，用于确定案件的分配规则。
     */
    private void distribute(AllotRunningModel runDistributeModel, CaseInfo caseInfo, RuleCode ruleCode) {
        logger.info("切片算法,规则码:{},案件分配,客户号:{},逾期天数:{}, 逾期金额:{},分配催收员:{},案件累计金额:{}",
                ruleCode.getRuleCode(),
                caseInfo.getCaseNumber(),
                caseInfo.getOverdueDays(),
                caseInfo.getTotalOverdueAmount(), runDistributeModel.getHandleId(), runDistributeModel.getAllocatedAmount());

        //此次已分配的案件数量和案件金额
        runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
        runDistributeModel.setAllocatedAmount(runDistributeModel.getAllocatedAmount().add(caseInfo.getTotalOverdueAmount()));
        List<CaseInfo> alloted = runDistributeModel.getCaseInfo();
        alloted.add(caseInfo);
        runDistributeModel.setCaseInfo(alloted);

        runDistributeModel.setAllocatedOverdueDays(runDistributeModel.getAllocatedOverdueDays() + caseInfo.getOverdueDays());
        Integer overdueDayAverage = new BigDecimal(runDistributeModel.getAllocatedOverdueDays())
                .divide(new BigDecimal(runDistributeModel.getAllocatedCount()), 0, RoundingMode.HALF_UP)
                .intValue();
        runDistributeModel.setOverdueDayAverage(overdueDayAverage);

        BigDecimal amountAverage = runDistributeModel.getAllocatedAmount()
                .divide(new BigDecimal(runDistributeModel.getAllocatedCount()), 0, RoundingMode.HALF_UP);
        runDistributeModel.setAmountAverage(amountAverage);

        // 当前经办已分配数量 >= 本轮应分配数据，则将当前经办剔除
        if (runDistributeModel.getAllocatedCount() >= (runDistributeModel.getThisCaseCount())) {
            logger.info("切片算法,规则码：{},经办：{},已经达到应分配案件数:{}", ruleCode.getRuleCode(), runDistributeModel.getHandleId(), runDistributeModel.getThisCaseCount());
            runDistributeModel.setAllocatedFlag(false);
        }

    }

    /**
     * 户数均分处理剩余案件
     *
     * @param allotRunningModels 模型
     * @param caseInfoLinkedList 集合
     * @param queueAllocatedRecMap 月度
     */
    public void dealWithSurplusForNumberAvg(LinkedList<AllotRunningModel> allotRunningModels,
                                            LinkedList<CaseInfo> caseInfoLinkedList,
                                            Map<Long, MonthAllocatedRecord> queueAllocatedRecMap,String amountType) {
        logger.info("处理剩余案件,时间:{},案件数量:{}", LocalDateUtils.getDateStr(), caseInfoLinkedList.size());
        // 排序
        caseInfoLinkedList.sort(Comparator.comparing(caseInfo -> this.getAmountByRuleCode(amountType, caseInfo)));
        Collections.reverse(caseInfoLinkedList);
        // 分案
        List<AllotRunningModel> runningModels = allotRunningModels.stream().filter(allot -> allot.getFlag() == false).collect(Collectors.toList());
        //1.剩余案件先满足此次应分配案件数量
        int r1 = 1;
        loop1:
        if (!runningModels.isEmpty()) {
            allotRunningModels.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
            while (caseInfoLinkedList.size() > 0) {
                for (AllotRunningModel runDistributeModel : allotRunningModels) {
                    if (runDistributeModel.getFlag()) {
                        continue;
                    }
                    CaseInfo caseInfo = (r1 % 2 == 0) ? caseInfoLinkedList.pollLast() : caseInfoLinkedList.pollFirst();
                    if(Objects.isNull(caseInfo)){
                        break loop1;
                    }
                    r1++;
                    //此次已分配数量
                    runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
                    //此次已分配金额
                    runDistributeModel.setAllocatedAmount(runDistributeModel.getMonthAllocateAmount().add(this.getAmountByRuleCode(amountType,caseInfo)));
                    List<CaseInfo> alloted = runDistributeModel.getCaseInfo();
                    alloted.add(caseInfo);
                    runDistributeModel.setCaseInfo(alloted);
                    // 月度记录
                    runDistributeModel.setAmountType(amountType);
                    monthAllotRecordService.allocatedRecData(caseInfo, runDistributeModel, queueAllocatedRecMap);
                    if (runDistributeModel.getAllocatedCount() >= runDistributeModel.getThisCaseCount()) {
                        runDistributeModel.setFlag(true);
                    }
                    //剩余经办都满足应分配案件后，跳出
                    List<AllotRunningModel> isSatisfyInfo = allotRunningModels.stream().filter(allot -> allot.getFlag() == false).collect(Collectors.toList());
                    if (isSatisfyInfo.isEmpty()) {
                        break loop1;
                    }
                    if (caseInfoLinkedList.isEmpty()) {
                        break loop1;
                    }
                }
            }
        }

        // 2.最后剩余的案件均撒，排除系数为0的不分
        int r2 = 1;
        loop2:
        while (caseInfoLinkedList.size() > 0) {
            allotRunningModels.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
            for (AllotRunningModel runDistributeModel : allotRunningModels) {
                //分案系数为0的不分
                if (runDistributeModel.getProportion().compareTo(new BigDecimal(0)) == 0) {
                    continue;
                }
                CaseInfo caseInfo = (r2 % 2 == 0) ? caseInfoLinkedList.pollLast() : caseInfoLinkedList.pollFirst();
                if (Objects.isNull(caseInfo)) {
                    break loop2;
                }
                r2++;
                //此次已分配数量
                runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
                //此次已分配金额
                runDistributeModel.setAllocatedAmount(runDistributeModel.getMonthAllocateAmount().add(this.getAmountByRuleCode(amountType, caseInfo)));
                List<CaseInfo> alloted = runDistributeModel.getCaseInfo();
                alloted.add(caseInfo);
                runDistributeModel.setCaseInfo(alloted);
                caseInfoLinkedList.remove(caseInfo);
                // 月度记录
                runDistributeModel.setAmountType(amountType);
                monthAllotRecordService.allocatedRecData(caseInfo, runDistributeModel, queueAllocatedRecMap);
                if (caseInfoLinkedList.isEmpty()) {
                    break loop2;
                }
            }
        }
        logger.info("剩余案件分配结束,时间:{}", LocalDateUtils.getDateStr());
    }

    public void allocatedCaseForNumberWaterSort(LinkedList<CaseInfo> caseInfoLinkedList,
                                                Map<Long, AllotRunningModel> allotModelMap,
                                                Map<Long, MonthAllocatedRecord> queueAllocatedRecMap,
                                                RuleCode ruleCode) {
        logger.info("当前执行户数注水,规则码:{},案件数量：{},开始时间:{}", ruleCode.getRuleCode(), caseInfoLinkedList.size(), LocalDateUtils.getDateStr());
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
        logger.info("已完成户数注水,规则码:{},结束时间:{}", ruleCode.getRuleCode(), caseInfoLinkedList.size(), LocalDateUtils.getDateStr());
    }

    private List<AllotRunningModel> allotRunningModels(Map<Long, AllotRunningModel> allotModelMap) {
        LinkedList<AllotRunningModel> runningModels = Lists.newLinkedList(allotModelMap.values());
        runningModels.sort(Comparator.comparing(AllotRunningModel::getStockOverdueMoney));
        return runningModels;
    }

    /**
     * 处理分配结果，针对分布式模式下的任务分配情况进行日志记录和处理。
     * 此方法主要用于接收分布式任务分配的模型列表，并根据分配结果进行相应的处理和日志记录。
     *
     * @param distributedMode 分布式模式下的任务分配模型列表，包含每个任务的分配详情。
     * @param taskLog 任务日志对象，用于记录本次处理过程中的日志信息。
     */
    public void dealWithAllotResult(List<AllotRunningModel> distributedMode,
                                    TaskLog taskLog,
                                    RuleCode ruleCode,
                                    Map<Long, MonthAllocatedRecord> queueAllocatedRecMap,
                                    List<User> allUserInfo, int caseInfoSize) {
        if (distributedMode.isEmpty()) {
            logger.info("本次规则码运行未分配任何实体,规则码code{}", ruleCode.getRuleCode());
            return;
        }
        //将产生分配结果的数据过滤出来
        List<AllotRunningModel> hasDistributedMode = distributedMode.stream().filter(runMode -> !runMode.getCaseInfo().isEmpty()).collect(Collectors.toList());
        this.interiorAllotCaseService.dealWithAllotData(hasDistributedMode, taskLog.getId(), ruleCode, queueAllocatedRecMap, allUserInfo, caseInfoSize);
    }

    private Map<Long, UserModel> getAllUserModel(List<AllotRunningModel> distributedMode) {
        List<UserModel> allUser = userService.getAllUserInfo(distributedMode);
        return allUser.stream().collect(Collectors.toMap(UserModel::getUserId, Function.identity(), (key1, key2) -> key2));
    }

    /**
     * 根据案件号列表检查并处理可选的案件信息记录。
     *
     * 此方法通过遍历案件号列表，检查每个案件号是否已存在。如果存在，更新相关案件信息；如果不存在，则添加为新案件。
     * 这种处理方式旨在优化案件管理流程，确保案件信息的准确性和及时性。
     *
     * @param caseNumberList 案件号列表，用于检查和处理案件信息。
     * @return 返回一个映射，其中包含案件号作为键，对应的案件信息记录作为值。这个映射用于进一步处理或查询案件信息。
     */
    private Map<String, CaseInfoRecord> optionalCaseNumberPresent(List<String> caseNumberList) {
        // plc_case_info 有当前案件号就放入更新队列，无就放新增队列
        Iterable<CaseInfoRecord> caseInfoRecords = caseInfoRecordRepository.findAll(
                new BooleanBuilder().and(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.in(caseNumberList)));
        if (CollectionUtil.isEmpty(caseInfoRecords)) {
            return new HashMap<>();
        }
        Map<String, CaseInfoRecord> caseInfoRecordMap = new HashMap<>(caseNumberList.size());
        caseInfoRecords.forEach(caseInfoRecord -> caseInfoRecordMap.put(caseInfoRecord.getCaseInfo().getCaseNumber(), caseInfoRecord));
        return caseInfoRecordMap;
    }

    /**
     * 对案件流转、月度、分案记录进行落库
     *
     * @param distributedMode      分案模型
     * @param taskLogId            分案任务日志ID
     * @param ruleCode             规则码信息
     * @param queueAllocatedRecMap 月度分案信息
     * @param allUserInfo          规则码下未过滤的用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void dealWithAllotData(List<AllotRunningModel> distributedMode,
                                  Long taskLogId,
                                  RuleCode ruleCode,
                                  Map<Long, MonthAllocatedRecord> queueAllocatedRecMap,
                                  List<User> allUserInfo, int caseInfoSize) {
        //所有经办
        Map<Long, UserModel> userModelMap = getAllUserModel(distributedMode);
        List<CaseTurnRecord> caseTurnRecords;
        List<CaseInfoRecord> insertCaseInfoRecords;
        List<CaseInfoRecord> updatedCaseInfoRecords;
        List<CaseInfo> caseInfos;
        if (configs.getCaseDistributeDouDiRules().contains(ruleCode.getRuleCode())) {
            caseTurnRecords = new ArrayList<>(caseInfoSize);
            insertCaseInfoRecords = new ArrayList<>(caseInfoSize);
            updatedCaseInfoRecords = new ArrayList<>(caseInfoSize);
            caseInfos = new ArrayList<>(caseInfoSize);
        } else {
            caseTurnRecords = new ArrayList<>();
            insertCaseInfoRecords = new ArrayList<>();
            updatedCaseInfoRecords = new ArrayList<>();
            caseInfos = new ArrayList<>();
        }

        for (AllotRunningModel runDistributeModel : distributedMode) {
            List<CaseInfo> caseInfoList = runDistributeModel.getCaseInfo();
            UserModel userModel = userModelMap.get(runDistributeModel.getHandleId());
            if (Objects.isNull(userModel)) {
                continue;
            }
            List<String> caseNumberList = caseInfoList.stream().map(CaseInfo::getCaseNumber).distinct().collect(Collectors.toList());
            Map<String, CaseInfoRecord> caseInfoRecordMap = optionalCaseNumberPresent(caseNumberList);
            logger.info("分案规则码：{},催收员：{},分配到案件数量：{}", ruleCode.getRuleCode(), userModel.getRealName(), caseInfoList.size());
            caseInfoList.stream().forEach(caseInfo -> {
                CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
                CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
                caseInfoRecord.setCurrentCollectorId(userModel.getUserId());
                caseInfoRecord.setCurrentCollectorRealName(userModel.getRealName());
                caseInfoRecord.setCurrentCollectorCode(userModel.getHandCode());
                caseInfoRecord.setDeptId(userModel.getDeptId());
                caseInfoRecord.setDeptCode(userModel.getDeptCode());
                caseInfoRecord.setDeptName(userModel.getDeptName());
                caseInfoRecord.setOperatorId(Constants.SYSTEM_ID);
                caseInfoRecord.setOperatorRealName(Constants.SYSTEM_STR);
                caseInfoRecord.setTenantCode(caseInfo.getTenantCode());
                caseTurnRecord = telCaseTransferService.initCaseTurnRecord(caseTurnRecord, caseInfo, userModel, caseInfoRecord, TurnType.AUTOMATIC);

                //公共信息设置
                setPublicResource(caseInfo, caseTurnRecord, caseInfoRecord, ruleCode);
                caseInfos.add(caseInfo);
                caseInfoRecord.setCaseInfo(caseInfo);
                // plc_case_info 有当前案件号就放入更新队列，无就放新增队列
                if (caseInfoRecordMap.get(caseInfo.getCaseNumber()) != null) {
                    updatedCaseInfoRecords.add(caseInfoRecord);
                    //有主催信息 记录转出流水
                    CaseInfoRecord caseInfoRecordDb = caseInfoRecordMap.get(caseInfo.getCaseNumber());
                    if (caseInfoRecordDb.getCurrentCollectorId() != null) {
                        caseTurnRecords.add(shiftOutCaseTurnRecord(caseInfoRecordDb));
                    }
                } else {
                    insertCaseInfoRecords.add(caseInfoRecord);
                }
                //先转出在转入
                caseTurnRecords.add(caseTurnRecord);
            });
        }
        logger.info("分案规则码：{},落库数据准备完成,修改案件数量为[{}]", ruleCode.getRuleCode(), caseInfos.size());
        monthAllocatedRecordsProcess(ruleCode, queueAllocatedRecMap, taskLogId);
        //案件流转流水
        caseTurnRecordService.saveAllCaseTurnRecord(caseTurnRecords);
        logger.info("规则码{},案件流转流水入库完成", ruleCode.getRuleCode());
        //修改案件信息
        caseInfoService.saveAllCaseInfo(caseInfos);
        logger.info("规则码{},客户信息更新完成", ruleCode.getRuleCode());
        //分案信息
        caseInfoRecordService.saveCaseInforRecords(insertCaseInfoRecords);
        logger.info("规则码{},分案信息入库完成", ruleCode.getRuleCode());
        if (!updatedCaseInfoRecords.isEmpty()) {
            caseInfoRecordService.updatedCaseInforRecords(updatedCaseInfoRecords);
            logger.info("规则码{},分案信息更新完成", ruleCode.getRuleCode());
        }
        // 分案结果信息
        List<CaseInfoRecord> allCaseInfoRecord = insertCaseInfoRecords.stream().sequential().collect(Collectors.toCollection(() -> updatedCaseInfoRecords));
        //异步插入，不用回滚
        allotResultDetailService.saveAllotResultDetails(allCaseInfoRecord);
        logger.info("规则码{},分案结果信息入库完成", ruleCode.getRuleCode());
        //催收资源明细(0428排除兜底规则)
        collectionDetailService.saveCollectionDetail(allUserInfo, taskLogId, ruleCode);
        logger.info("规则码{},催收资源明细入库完成", ruleCode.getRuleCode());
        //如果是实时推荐分案则保存水平越权数据
        if(ruleCode.getCodeDistributeType().equals(CodeDistributeTypeEnum.SMART_RECOMMEND.name())){
            if(!updatedCaseInfoRecords.isEmpty()){
                insertCaseInfoRecords.addAll(updatedCaseInfoRecords);
            }
            //水平越权
            insertCaseInfoRecords.forEach(v -> caseAuthComponent.initRecordAuthDetail(v));
        }
    }

    /**
     * 获取兜底规则执行中缓存的月度汇总记录集合
     *
     * @return
     */
    public List<MonthAllocatedRecord> getMonthAllocatedRedisForDouDiRule(String key) {
        Object rdsObj = jacksonObjectRedisTemplate.opsForValue().get(Constants.CASEDISTRIBUTE_MONTH_ALLOTS_SAVE_REDIS + key);
        return rdsObj == null ? null : (List<MonthAllocatedRecord>) rdsObj;
    }

    /**
     * 删除兜底规则执行中缓存的月度汇总记录集合
     */
    public void deleteMonthAllocatedRedisForDouDiRule(String key) {
        jacksonObjectRedisTemplate.delete(Constants.CASEDISTRIBUTE_MONTH_ALLOTS_SAVE_REDIS + key);
    }

    /**
     * 分案后月度记录保存(兼容兜底批次汇总)
     *
     * @param ruleCode
     * @param queueAllocatedRecMap
     * @param taskLogId
     */
    private void monthAllocatedRecordsProcess(RuleCode ruleCode, Map<Long, MonthAllocatedRecord> queueAllocatedRecMap, Long taskLogId) {
        if (null == queueAllocatedRecMap || queueAllocatedRecMap.isEmpty()) {
            return;
        }
        List<MonthAllocatedRecord> monthAllocatedRecords = Lists.newArrayList(queueAllocatedRecMap.values());
        // 兜底规则月度记录处理
        if (taskLogId == null) {
            try {
                distributedLock.lock(DistributedLockConstant.CASEDISTRIBUTE_MONTH_ALLOTS_LOCK + ruleCode.getRuleCode());
                monthAllocatedRedisLockProcess(ruleCode.getRuleCode(), monthAllocatedRecords);
            } finally {
                distributedLock.unlock(DistributedLockConstant.CASEDISTRIBUTE_MONTH_ALLOTS_LOCK + ruleCode.getRuleCode());
            }
        } else {
            monthAllotRecordService.saveAllMonthAllotRecord(monthAllocatedRecords, ruleCode, TurnProperty.MAJOR);
            logger.info("规则码{},月度分案记录入库完成", ruleCode.getRuleCode());
        }
    }

    private void monthAllocatedRedisLockProcess(String ruleCode, List<MonthAllocatedRecord> monthAllocatedRecords) {
        // 缓存月度记录
        List<MonthAllocatedRecord> monthAllocatedRds = getMonthAllocatedRedisForDouDiRule(ruleCode);
        logger.info("规则码{},月度分案记录缓存加锁汇总,record={}，rdsObj={}", ruleCode, monthAllocatedRecords, monthAllocatedRds);
        if (CollectionUtil.isNotEmpty(monthAllocatedRds)) {
            monthAllocatedRecords.forEach(record -> monthAllocatedRds.stream().forEach(rdsRecord -> {
                if (record.getUserId().equals(rdsRecord.getUserId())) {
                    record.setAllocatedAmount(rdsRecord.getAllocatedAmount().add(record.getAllocatedAmount()));
                    record.setAllocatedNumber(Math.addExact(rdsRecord.getAllocatedNumber(), record.getAllocatedNumber()));
                }
            }));
        }
        jacksonObjectRedisTemplate.opsForValue().set(Constants.CASEDISTRIBUTE_MONTH_ALLOTS_SAVE_REDIS + ruleCode, monthAllocatedRecords, 2, TimeUnit.HOURS);
    }

    public void setPublicResource(CaseInfo caseInfo, CaseTurnRecord caseTurnRecord, CaseInfoRecord caseInfoRecord, RuleCode ruleCode) {
        //流转流水
        caseTurnRecord.setRuleCode(ruleCode.getRuleCode());
        caseTurnRecord.setLeaveDueDate(calculateExpireDate(ruleCode, caseInfo.getOverdueDays()));
        // 客户信息
        caseInfo.setAllocatedStatus(AllocatedStatus.ALLOCATED);
        caseInfo.setRuleCode(ruleCode.getRuleCode());
        caseInfo.setRuleCategory(ruleCode.getRuleCategory());
        caseInfo.setRuleName(ruleCode.getRuleName());
        //分案信息
        caseInfoRecord.setRuleCategory(ruleCode.getRuleCategory());
        caseInfoRecord.setRuleCode(ruleCode.getRuleCode());
        caseInfoRecord.setCaseExpireDate(calculateExpireDate(ruleCode, caseInfo.getOverdueDays()));
        caseInfoRecord.setTenantCode(caseInfo.getTenantCode());
    }

    /**
     * 自动分案时，当前客户号存在plc_case_info_record 需要再记一条转出流水
     *
     * @return
     */
    public CaseTurnRecord shiftOutCaseTurnRecord(CaseInfoRecord caseInfoRecord) {
        Date now = new Date();
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        caseTurnRecord.setTurnType(TurnType.AUTOMATIC);
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_OUT);
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
        caseTurnRecord.setOperatorRealName(Constants.SYSTEM_STR);
        caseTurnRecord.setOperatorId(Constants.SYSTEM_ID);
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
     * 当前规则码下催收资源过滤（排班开关、参与分案、用户开关）
     *
     * @param userIds
     * @return
     */
    public List<User> collectionFiltration(List<Long> userIds) {
        List<User> users = new ArrayList<>();
        //排班总开关
        ConstantConfig constantConfig = constantConfigService.findConstantConfig(null, "workforcePlans", "未找到对应的排班常量信息");
        String paramValue = constantConfig.getParamValue();
        BooleanBuilder builder = new BooleanBuilder();
        QUser user = QUser.user;
        // 0=停用，1=启用
        switch (paramValue) {
            case "0":
                //排班停用，只考虑用户的分案开关
                builder.and(user.id.in(userIds)).and(user.caseSwitch.eq(SwitchState.OPEN));
                users = IterableUtils.toList(userRepository.findAll(builder));
                break;
            case "1":
                //排班启用，需要考虑用户的排班是否参与分案 ，再考虑用户的分案开关
                Date date = new Date();
                String queryDate = DateUtil.format(date, "yyyy-MM-dd");
                StringTemplate dateExpr = Expressions.stringTemplate("DATE_FORMAT({0},'%Y-%m-%d')", userScheduling.schedulingDate);
                QUserScheduling userScheduling = QUserScheduling.userScheduling;
                builder.and(userScheduling.userId.in(userIds)).and(userScheduling.partScheduling.eq("Y")).and(dateExpr.eq(queryDate));
                List<UserScheduling> userSchedulings = IterableUtils.toList(userSchedulingRepository.findAll(builder));
                if (!userSchedulings.isEmpty()) {
                    BooleanBuilder booleanBuilder = new BooleanBuilder();
                    booleanBuilder.and(user.id.in(userSchedulings.stream().map(UserScheduling::getUserId).collect(Collectors.toList())))
                            .and(user.caseSwitch.eq(SwitchState.OPEN));
                    users = IterableUtils.toList(userRepository.findAll(booleanBuilder));
                }
                break;
            default:
        }
        return users;
    }

    /**
     * 计算留存到期日
     *
     * @param ruleCode   留存日期类型
     * @param overdueDay 逾期天数
     * @return
     */
    public Date calculateExpireDate(RuleCode ruleCode, int overdueDay) {
        Date now = new Date();
        String dateStr = null;
        switch (ruleCode.getLockEndDate()) {
            case N_DAY:
                dateStr = DateUtil.formatDate(DateUtil.offsetDay(now, ruleCode.getExpireDay() - 1));
                break;
            case DAY_OF_MONTH:
                dateStr = DateUtil.formatDate(DateUtil.endOfDay(dayOfMonth(ruleCode)));
                break;
            case OVERDUE_DAYS:
                dateStr = DateUtil.formatDate(DateUtil.endOfDay(DateUtil.offsetDay(now, ruleCode.getExpireDay() - overdueDay)));
                break;
            default:
                break;
        }
        return DateUtil.parse(dateStr, "yyyy-MM-dd");
    }

    public Date dayOfMonth(RuleCode ruleCode) {
        Date retainDate = null;
        Date now = new Date();
        int year = DateUtil.year(now);
        // 累加月份
        DateTime dateTime = null;
        //1本月  2下月 3下下月
        switch (ruleCode.getExpireMonth()) {
            case 1:
                dateTime = new DateTime();
                break;
            case 2:
                dateTime = DateUtil.offsetMonth(dateTime, 1);
                break;
            case 3:
                dateTime = DateUtil.offsetMonth(dateTime, 2);
                break;
            default:
                throw new CjjClientException(500,"不支持的到期日配置类型");
        }
        //计算累加后的月为几月
        int monthNew = DateUtil.month(dateTime) + 1;
        //是否闰年
        boolean leapYear = DateUtil.isLeapYear(year);
        //获得指定月份的总天数
        int days = DateUtil.lengthOfMonth(monthNew, leapYear);
        if (ruleCode.getExpireDay() > days) {
            retainDate = DateUtil.endOfMonth(dateTime);
        } else {
            Date date = dateTime.toJdkDate();
            retainDate = LocalDateUtils.getSomeMonthSomeDay(date, monthNew, ruleCode.getExpireDay());
        }
        return retainDate;
    }

    /**
     * 判断规则码下催收资源的分案系数是否都为0
     *
     * @param userList
     * @return true 分案系数全部为0
     */
    public Boolean proportionAllNull(List<User> userList) {
        Boolean flag = Boolean.FALSE;
        List<User> collect = userList.stream().filter(user -> user.getProportion().compareTo(new BigDecimal(0)) == 0).collect(Collectors.toList());
        if (userList.size() == collect.size()) {
            flag = Boolean.TRUE;
        }
        return flag;
    }

    /**
     * 根据规则码和案件信息，为指定用户分配案件。
     * 此方法主要用于案件分配逻辑的实现，根据特定的规则和算法，将案件分配给一组待分配用户。
     *
     * @param ruleCode 规则码对象，包含分配规则的相关信息。
     * @param caseInfoList 案件信息列表，待分配的案件集合。
     * @param needAllotUsers 待分配用户列表，这些用户将接收分配的案件。
     * @return 用户列表
     */
    public List<UserInfoModel> runNumberWaterAllotCase(RuleCode ruleCode, List<CaseInfo> caseInfoList, List<User> needAllotUsers) {
        // 日志记录开始分案的信息
        logger.info("规则码开始分案,规则码:{},经办数量:{},案件数量：{}", ruleCode.getRuleCode(), needAllotUsers.size(), caseInfoList.size());
        DistributeContext distributeContext = AllocatedThreadContext.get();
        // 获取待分配经办信息和分案上下文
        // 将案件信息转换为适用于分配逻辑的模型，并设置到分配上下文中。
        distributeContext.setCaseInfoList(AllotCaseReqConvert.toTryAllotCaseInfoModelList(ruleCode, caseInfoList));
        // 设置分配算法类型为数字水印随机分配，并设置规则ID。
        distributeContext.setAlgorithmType(AlgorithmType.NUMBER_WATER_RANDOM);
        distributeContext.setRuleId(ruleCode.getId());
        distributeContext.setRuleCode(ruleCode.getRuleCode());

        // 获取待分配的案件号集合
        List<String> caseNumbers = caseInfoList.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList());

        // 获取待分配用户的详细信息，用于分配决策。
        List<UserInfoModel> userInfoModels = caseInfoRecordService.getUserInfoModels(needAllotUsers, ruleCode, caseNumbers);
        // 获取具体算法实现类并执行分案
        algorithmHandle.getStrategyImpl(distributeContext).allot(distributeContext, userInfoModels);
        logger.info("规则码{}开始分案结束,分配结果数量：{}", ruleCode.getRuleCode(), distributeContext.getUserList().size());
        // 返回分案结果数据
        return userInfoModels;
    }


    /**
     * 根据规则码和案件信息，为指定用户分配案件。
     * 此方法主要用于案件分配逻辑的实现，根据特定的规则和算法，将案件分配给一组待分配用户。
     *
     * @param ruleCode 规则码对象，包含分配规则的相关信息。
     * @param caseInfoList 案件信息列表，待分配的案件集合。
     * @param needAllotUsers 待分配用户列表，这些用户将接收分配的案件。
     * @return 用户列表
     */
    public List<UserInfoModel> runNumberWaterDeptAllotCase(RuleCode ruleCode, List<CaseInfo> caseInfoList, List<User> needAllotUsers) {
        // 日志记录开始分案的信息
        logger.info("规则码开始分案,规则码:{},经办数量:{},案件数量：{}", ruleCode.getRuleCode(), needAllotUsers.size(), caseInfoList.size());
        DistributeContext distributeContext = AllocatedThreadContext.get();
        // 获取待分配经办信息和分案上下文
        // 将案件信息转换为适用于分配逻辑的模型，并设置到分配上下文中。
        distributeContext.setCaseInfoList(AllotCaseReqConvert.toTryAllotCaseInfoModelList(ruleCode, caseInfoList));
        // 设置分配算法类型为数字水印随机分配，并设置规则ID。
        distributeContext.setAlgorithmType(AlgorithmType.NUMBER_WATER_RANDOM_DEPT);
        distributeContext.setRuleId(ruleCode.getId());
        distributeContext.setRuleCode(ruleCode.getRuleCode());

        // 获取待分配的案件号集合
        List<String> caseNumbers = caseInfoList.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList());

        // 获取待分配用户的详细信息，用于分配决策。
        List<UserInfoModel> userInfoModels = caseInfoRecordService.getUserInfoModels(needAllotUsers, ruleCode, caseNumbers);
        // 获取具体算法实现类并执行分案
        distributeContext = algorithmHandle.getStrategyImpl(distributeContext).allot(distributeContext, userInfoModels);
        AllocatedThreadContext.set(distributeContext);
        logger.info("规则码{}开始分案结束,分配结果数量：{}", ruleCode.getRuleCode(), distributeContext.getUserList().size());
        // 返回分案结果数据
        return userInfoModels;
    }

}
