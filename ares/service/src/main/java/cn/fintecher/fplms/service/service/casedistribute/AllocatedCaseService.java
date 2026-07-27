package cn.fintecher.fplms.service.service.casedistribute;

import cn.caijiajia.collectionbase.algorithm.model.AllocatedThreadContext;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.auth.CaseAuthComponent;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.response.TryToRunAllotDetail;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.PlcAiCaseTurnRecordRepository;
import cn.fintecher.fplms.service.service.*;
import cn.fintecher.fplms.service.utils.AllotCaseReqConvert;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author xiongzixuan
 */
@Service
@Slf4j
public class AllocatedCaseService {

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    @Lazy
    private TelCaseTransferService telCaseTransferService;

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
    private MsgNoticeService msgNoticeService;

    @Autowired
    private MonthAllotRecordService monthAllotRecordService;

    @Autowired
    private CaseAuthComponent caseAuthComponent;

    @Autowired
    private PlcAiCaseTurnRecordService plcAiCaseTurnRecordService;

    @Autowired
    private PlcAiCaseTurnRecordRepository plcAiCaseTurnRecordRepository;

    @Autowired
    private CaseInfoRecordExtendService caseInfoRecordExtendService;

    @Transactional(rollbackFor = Exception.class)
    public void saveAllotCaseInfo(RuleCode ruleCode, TaskLog taskLog, UserModel operator, List<User> allUsers, List<AllotRunningModel> allocatedUsers, Map<Long, MonthAllocatedRecord> queueAllocatedRecMap) {
        // 获取已分配经办的信息
        Map<Long, UserModel> userModelMap = listUserInfo(allocatedUsers);
        // 过滤掉没有经办信息的已分配经办
        allocatedUsers = allocatedUsers.stream().filter(e -> userModelMap.get(e.getHandleId()) != null).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(allocatedUsers)) {
            log.warn("该规则码:{}下无分配案件数据模型", ruleCode.getRuleCode());
            return;
        }
        // 组装落表数据
        List<CaseTurnRecord> caseTurnRecords = Lists.newArrayList();
        List<CaseInfoRecord> insertCaseInfoRecords = Lists.newArrayList();
        List<CaseInfoRecord> updatedCaseInfoRecords = Lists.newArrayList();
        List<PlcAiCaseTurnRecord> aiCaseTurnRecordList = Lists.newArrayList();
        List<CaseInfo> finalCaseInfos = Lists.newArrayList();
        List<Long> caseInfoRecordId = new ArrayList<>();
        allocatedUsers.forEach(e -> {
            List<CaseInfo> caseInfos = e.getCaseInfo();
            UserModel userModel = userModelMap.get(e.getHandleId());
            caseInfos.forEach(caseInfo -> {
                // 补全案件信息
                buildCaseInfo(caseInfo, ruleCode);
                // 构建案件记录信息
                CaseInfoRecord caseInfoRecord = buildCaseInfoRecord(caseInfo, ruleCode, userModel, operator);
                // 构建案件流水信息
                CaseTurnRecord caseTurnRecord = buildCaseTurnRecord(caseInfo, caseInfoRecord, userModel, operator, ruleCode);
                finalCaseInfos.add(caseInfo);
                // 判断案件记录更新还是新增
                Optional<CaseInfoRecord> optional = caseInfoRecordRepository.findOne(new BooleanBuilder().and(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseInfo.getCaseNumber())));
                if (optional.isPresent()) {
                    updatedCaseInfoRecords.add(caseInfoRecord);
                    caseInfoRecordId.add(optional.get().getId());
                    //有主催信息 记录转出流水
                    if (optional.get().getCurrentCollectorId() != null) {
                        caseTurnRecords.add(shiftOutCaseTurnRecord(optional.get(), operator));
                    }
                } else {
                    insertCaseInfoRecords.add(caseInfoRecord);
                }
                //案件规则码是否AI属性，最近一条AI流水是否转入流水，是：增加AI转出流水
                PlcAiCaseTurnRecord plcAiCaseTurnRecord = plcAiCaseTurnRecordService.getAiShiftOutRecord(caseInfo, operator, TurnType.MANUAL);
                if (plcAiCaseTurnRecord != null) {
                    aiCaseTurnRecordList.add(plcAiCaseTurnRecord);
                }
                //先转出再转入
                caseTurnRecords.add(caseTurnRecord);
                // 手动分案发消息
                if (operator != null) {
                    msgNoticeService.sendMessageForCaseTurn(caseInfoRecord, true);
                }
            });
        });
        if (queueAllocatedRecMap != null) {
            ArrayList<MonthAllocatedRecord> monthAllocatedRecords = Lists.newArrayList(queueAllocatedRecMap.values());
            monthAllotRecordService.saveAllMonthAllotRecord(monthAllocatedRecords, ruleCode, TurnProperty.MAJOR);
        }
        //AI案件转出流水
        if (!CollectionUtils.isEmpty(aiCaseTurnRecordList)) {
            plcAiCaseTurnRecordRepository.saveAll(aiCaseTurnRecordList);
        }
        //案件流转流水
        caseTurnRecordService.saveAllCaseTurnRecord(caseTurnRecords);
        //修改案件信息
        caseInfoService.saveAllCaseInfo(finalCaseInfos);
        //分案信息
        caseInfoRecordService.saveCaseInforRecords(insertCaseInfoRecords);
        if (!updatedCaseInfoRecords.isEmpty()) {
            caseInfoRecordService.updatedCaseInforRecords(updatedCaseInfoRecords);
            //删除个人备注
            caseInfoRecordExtendService.batchDeleteByRecordIds(caseInfoRecordId);
        }
        // 非手动分案保存明显
        if (operator == null) {
            // 分案结果信息
            List<CaseInfoRecord> allCaseInfoRecord = insertCaseInfoRecords.stream().sequential().collect(Collectors.toCollection(() -> updatedCaseInfoRecords));
            allotResultDetailService.saveAllotResultDetails(allCaseInfoRecord);
            // 催收资源明细
            collectionDetailService.saveCollectionDetail(allUsers, taskLog.getId(), ruleCode);
        }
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
     * 试跑分案结果处理
     *
     * @param allocatedUsers
     * @param ruleCode
     * @return
     */
    public List<TryToRunAllotDetail> tryToRunAllotDealResult(List<AllotRunningModel> allocatedUsers, RuleCode ruleCode) {
        // 获取已分配经办的信息
        Map<Long, UserModel> userModelMap = listUserInfo(allocatedUsers);
        // 过滤掉没有经办信息的已分配经办
        allocatedUsers = allocatedUsers.stream().filter(e -> userModelMap.get(e.getHandleId()) != null).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(allocatedUsers)) {
            log.warn("该规则码:{}下无分配案件数据模型", ruleCode.getRuleCode());
            return Lists.newArrayList();
        }
        // 分案数据转换成试跑数据
        return allocatedUsers.stream().flatMap(e ->
                e.getCaseInfo().stream().map(caseInfo -> buildTryToRunAllotDetail(caseInfo, ruleCode, userModelMap.get(e.getHandleId())))
        ).collect(Collectors.toList());
    }


    /**
     * 查询经办信息
     *
     * @param allocatedUsers
     * @return
     */
    private Map<Long, UserModel> listUserInfo(List<AllotRunningModel> allocatedUsers) {
        List<UserModel> userModels = userService.getAllUserInfo(allocatedUsers);
        return userModels.stream().collect(Collectors.toMap(UserModel::getUserId, Function.identity(), (key1, key2) -> key2));
    }


    /**
     * 构建案件流水信息
     *
     * @param caseInfo
     * @param caseInfoRecord
     * @param userModel
     * @param operator
     * @param ruleCode
     * @return
     */
    private CaseTurnRecord buildCaseTurnRecord(CaseInfo caseInfo, CaseInfoRecord caseInfoRecord, UserModel userModel, UserModel operator, RuleCode ruleCode) {
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        telCaseTransferService.initCaseTurnRecord(caseTurnRecord, caseInfo, userModel, caseInfoRecord, operator == null ? TurnType.AUTOMATIC : TurnType.MANUAL);
        caseTurnRecord.setOperatorRealName(operator == null ? Constants.SYSTEM_STR : operator.getRealName());
        caseTurnRecord.setOperatorId(operator == null ? Constants.SYSTEM_ID : operator.getUserId());
        caseTurnRecord.setRuleCode(ruleCode.getRuleCode());
        caseTurnRecord.setLeaveDueDate(calculateExpireDate(ruleCode, caseInfo.getOverdueDays()));
        return caseTurnRecord;
    }


    /**
     * 构建案件信息
     *
     * @param caseInfo
     * @param ruleCode
     */
    private void buildCaseInfo(CaseInfo caseInfo, RuleCode ruleCode) {
        // 客户信息
        caseInfo.setAllocatedStatus(AllocatedStatus.ALLOCATED);
        caseInfo.setRuleCode(ruleCode.getRuleCode());
        caseInfo.setRuleCategory(ruleCode.getRuleCategory());
        caseInfo.setRuleName(ruleCode.getRuleName());
    }


    /**
     * 构建案件流水信息
     *
     * @param caseInfo
     * @param ruleCode
     * @param userModel
     * @return
     */
    private CaseInfoRecord buildCaseInfoRecord(CaseInfo caseInfo, RuleCode ruleCode, UserModel userModel, UserModel operator) {
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(userModel.getUserId());
        caseInfoRecord.setCurrentCollectorRealName(userModel.getRealName());
        caseInfoRecord.setCurrentCollectorCode(userModel.getHandCode());
        caseInfoRecord.setDeptId(userModel.getDeptId());
        caseInfoRecord.setDeptCode(userModel.getDeptCode());
        caseInfoRecord.setDeptName(userModel.getDeptName());
        caseInfoRecord.setOperatorId(operator == null ? Constants.SYSTEM_ID : operator.getUserId());
        caseInfoRecord.setOperatorRealName(operator == null ? Constants.SYSTEM_STR : operator.getRealName());
        caseInfoRecord.setRuleCategory(ruleCode.getRuleCategory());
        caseInfoRecord.setRuleCode(ruleCode.getRuleCode());
        caseInfoRecord.setCaseExpireDate(calculateExpireDate(ruleCode, caseInfo.getOverdueDays()));
        caseInfoRecord.setTenantCode(caseInfo.getTenantCode());
        return caseInfoRecord;
    }


    /**
     * 自动分案时，当前客户号存在plc_case_info_record 需要再记一条转出流水
     *
     * @return
     */
    public CaseTurnRecord shiftOutCaseTurnRecord(CaseInfoRecord caseInfoRecord, UserModel operator) {
        Date now = new Date();
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        caseTurnRecord.setTurnType(operator == null ? TurnType.AUTOMATIC : TurnType.MANUAL);
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_OUT);
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
        caseTurnRecord.setOperatorRealName(operator == null ? Constants.SYSTEM_STR : operator.getRealName());
        caseTurnRecord.setOperatorId(operator == null ? Constants.SYSTEM_ID : operator.getUserId());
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
     * 构建试跑数据对象
     *
     * @param caseInfo
     * @param ruleCode
     * @param userModel
     * @return
     */
    private TryToRunAllotDetail buildTryToRunAllotDetail(CaseInfo caseInfo, RuleCode ruleCode, UserModel userModel) {
        TryToRunAllotDetail allotDetail = new TryToRunAllotDetail();
        Date now = new Date();
        allotDetail.setUid(caseInfo.getUid());
        allotDetail.setCaseNumber(caseInfo.getCaseNumber());
        allotDetail.setOverdueDays(caseInfo.getOverdueDays());
        allotDetail.setTotalOverdueAmount(caseInfo.getTotalOverdueAmount());
        allotDetail.setCurrentCollectorId(userModel.getUserId());
        allotDetail.setCurrentCollectorRealName(userModel.getRealName());
        allotDetail.setCurrentCollectorCode(userModel.getHandCode());
        allotDetail.setDeptId(userModel.getDeptId());
        allotDetail.setDeptCode(userModel.getDeptCode());
        allotDetail.setDeptName(userModel.getDeptName());
        allotDetail.setRuleCode(ruleCode.getRuleCode());
        allotDetail.setLeaveDueDate(calculateExpireDate(ruleCode, caseInfo.getOverdueDays()));
        allotDetail.setCreatedAt(now);
        allotDetail.setUpdatedAt(now);
        return allotDetail;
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


    private Date dayOfMonth(RuleCode ruleCode) {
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
     * 保存分配案例的结果。
     * 此方法主要用于根据规则代码和任务日志，将案例分配给特定的用户，并处理相关的数据记录。
     * 包括创建新的案例信息记录、更新现有案例信息、记录案例流转信息等。
     *
     * @param ruleCode 规则代码，用于标识特定的分配规则。
     * @param taskLogId 任务日志ID。
     * @param allUsers 所有可用的用户列表，用于筛选和分配案例。
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveAllotCaseResult(RuleCode ruleCode, Long taskLogId, List<User> allUsers) {
        List<cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel> allocatedUsers = AllocatedThreadContext.get().getUserList();
        // 获取已分配经办的信息
        Map<Long, UserModel> userModelMap = buildUserInfoMap(allocatedUsers);
        // 过滤掉没有经办信息的已分配经办
        allocatedUsers = allocatedUsers.stream().filter(e -> (!CollectionUtils.isEmpty(e.getCaseInfo()))).collect(Collectors.toList());
        // 如果过滤后的已分配用户列表为空，则记录警告日志并返回
        if (CollectionUtils.isEmpty(allocatedUsers)) {
            log.warn("规则码:{}下无分配经办的分案结果模型，已分配经办个数{}", ruleCode.getRuleCode(), userModelMap.size());
            return;
        }
        // 初始化各种数据列表，用于存储待处理的案例信息和记录。组装落表数据
        List<CaseTurnRecord> caseTurnRecords = new ArrayList<>();
        List<CaseInfoRecord> insertCaseInfoRecords = new ArrayList<>();
        List<CaseInfoRecord> updatedCaseInfoRecords = new ArrayList<>();
        List<PlcAiCaseTurnRecord> aiCaseTurnRecordList = new ArrayList<>();
        List<CaseInfo> finalCaseInfos = new ArrayList<>();
        List<Long> infoRecordIdList = new ArrayList<>();
        // 遍历已分配的用户，处理每个用户的案例分配。
        allocatedUsers.forEach(e -> {
            UserModel userModel = userModelMap.get(e.getHandleId());
            LinkedList<CaseInfo> caseInfoList = AllotCaseReqConvert.toCaseInfoList(e.getCaseInfo());
            log.info("规则码{}，催收员：{},分配到案件数量：{}", ruleCode.getRuleCode(), userModel.getRealName(), caseInfoList.size());
            // 处理每个案例，包括完善案例信息、构建案例记录和流转记录等。
            caseInfoList.forEach(caseInfo -> {
                // 补全案件信息
                buildCaseInfo(caseInfo, ruleCode);
                // 构建案件记录信息
                CaseInfoRecord caseInfoRecord = buildCaseInfoRecord(caseInfo, ruleCode, userModel, null);
                // 构建案件流水信息
                CaseTurnRecord caseTurnRecord = buildCaseTurnRecord(caseInfo, caseInfoRecord, userModel, null, ruleCode);
                finalCaseInfos.add(caseInfo);
                // 判断案件记录更新还是新增
                Optional<CaseInfoRecord> optional = caseInfoRecordRepository.findOne(new BooleanBuilder().and(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseInfo.getCaseNumber())));
                if (optional.isPresent()) {
                    // 如果存在，则更新案例信息记录和流转记录。
                    updatedCaseInfoRecords.add(caseInfoRecord);
                    infoRecordIdList.add(optional.get().getId());
                    //有主催信息 记录转出流水
                    if (optional.get().getCurrentCollectorId() != null) {
                        caseTurnRecords.add(shiftOutCaseTurnRecord(optional.get(), null));
                    }
                } else {
                    // 如果不存在，则插入新的案例信息记录。
                    insertCaseInfoRecords.add(caseInfoRecord);
                }
                //案件规则码是否AI属性，最近一条AI流水是否转入流水，是：增加AI转出流水
                PlcAiCaseTurnRecord plcAiCaseTurnRecord = plcAiCaseTurnRecordService.getAiShiftOutRecord(caseInfo, null, TurnType.MANUAL);
                if (plcAiCaseTurnRecord != null) {
                    aiCaseTurnRecordList.add(plcAiCaseTurnRecord);
                }
                //先转出再转入
                caseTurnRecords.add(caseTurnRecord);
            });
        });

        //AI案件转出流水
        if (!CollectionUtils.isEmpty(aiCaseTurnRecordList)) {
            plcAiCaseTurnRecordRepository.saveAll(aiCaseTurnRecordList);
            log.info("规则码{}, AI案件转出流水入库完成,数量{}", ruleCode.getRuleCode(), aiCaseTurnRecordList.size());
        }
        //案件流转流水
        caseTurnRecordService.saveAllCaseTurnRecord(caseTurnRecords);
        log.info("规则码{}, 案件流转流水入库完成,数量{}", ruleCode.getRuleCode(), caseTurnRecords.size());
        //修改案件信息
        caseInfoService.saveAllCaseInfo(finalCaseInfos);
        log.info("规则码{}, 案件记录入库完成,数量{}", ruleCode.getRuleCode(), finalCaseInfos.size());
        //分案信息
        caseInfoRecordService.saveCaseInforRecords(insertCaseInfoRecords);
        log.info("规则码{}, 案件分配记录入库完成,数量{}", ruleCode.getRuleCode(), insertCaseInfoRecords.size());

        // 如果有更新的案例信息记录，处理相关的更新操作和删除个人备注。
        if (!updatedCaseInfoRecords.isEmpty()) {
            caseInfoRecordService.updatedCaseInforRecords(updatedCaseInfoRecords);
            log.info("规则码{}, 案件分配记录更新完成,数量{}", ruleCode.getRuleCode(), updatedCaseInfoRecords.size());
            //删除个人备注
            caseInfoRecordExtendService.batchDeleteByRecordIds(infoRecordIdList);
            log.info("规则码{}, 案件分配记录的扩展信息删除完成,数量{}", ruleCode.getRuleCode(), infoRecordIdList.size());
        }
        // 非手动分案保存明细
        List<CaseInfoRecord> allCaseInfoRecord = insertCaseInfoRecords.stream().collect(Collectors.toCollection(() -> updatedCaseInfoRecords));
        // 分案结果信息
        if (!allCaseInfoRecord.isEmpty()) {
            allotResultDetailService.saveAllotResultDetails(allCaseInfoRecord);
            log.info("规则码{}, 案件分配记录的结果明细完成,数量{}", ruleCode.getRuleCode(), allCaseInfoRecord.size());
        }
        // 催收资源明细
        collectionDetailService.saveCollectionDetail(allUsers, taskLogId, ruleCode);
        log.info("规则码{}, 案件分配后的催收资源明细完成,数量{}", ruleCode.getRuleCode(), allUsers.size());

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
     * 获取待分配经办信息
     * @param allocatedUsers 待分配的用户
     * @return 用户信息Map
     */
    public Map<Long, UserModel> buildUserInfoMap(List<cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel> allocatedUsers) {
        // 获取待分配经办的ID集合
        List<Long> userIds = allocatedUsers.stream().map(cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel::getHandleId).collect(Collectors.toList());
        List<UserModel> userModelList = userService.getAllUserModel(userIds);
        // 构建待分配经办信息Map
        Map<Long, UserModel> userModelMap = userModelList.stream().collect(Collectors.toMap(UserModel::getUserId, Function.identity(), (key1, key2) -> key2));
        log.info("已分配经办ID信息:{}", userModelMap.keySet());
        return userModelMap;
    }
}
