package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.aresjob.service.auth.CaseAuthService;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liuyafei
 */
@Service
@Slf4j
public class AllocatedCaseService {
    @Autowired
    private PlcTaskLogService plcTaskLogService;
    @Autowired
    private MsgNoticeService msgNoticeService;
    @Autowired
    private PlcMonthAllocatedRecMapper plcMonthAllocatedRecMapper;
    @Autowired
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Autowired
    private PlcAllotResultDetailMapper plcAllotResultDetailMapper;
    @Autowired
    private PlcCollectionDetailMapper plcCollectionDetailMapper;
    @Autowired
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;
    @Autowired
    private CaseTurnRecordService caseTurnRecordService;
    @Autowired
    private CaseAuthService caseAuthService;

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void saveAllotCaseInfo(PlcRuleCode ruleCode, Long taskLogId, UserModel operator, List<PlcUser> allUsers, List<AllotRunningModel> allocatedUsers, Map<Long, PlcMonthAllocatedRec> queueAllocatedRecMap) {
        // 获取已分配经办的信息
        Map<Long, UserModel> userModelMap = listUserInfo(allocatedUsers);
        // 过滤掉没有经办信息的已分配经办
        allocatedUsers = allocatedUsers.stream().filter(e -> userModelMap.get(e.getHandleId()) != null).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(allocatedUsers)) {
            log.warn("该规则码:{}下无分配案件数据模型", ruleCode.getRuleCode());
            return;
        }
        // 组装落表数据
        List<PlcCaseTurnRecord> caseTurnRecords = Lists.newArrayList();
        List<PlcCaseInfoRecord> insertCaseInfoRecords = Lists.newArrayList();
        List<PlcCaseInfoRecord> updatedCaseInfoRecords = Lists.newArrayList();
        List<PlcCaseInfo> finalCaseInfos = Lists.newArrayList();
        allocatedUsers.forEach(e -> {
            List<PlcCaseInfo> caseInfos = e.getCaseInfo();
            UserModel userModel = userModelMap.get(e.getHandleId());
            caseInfos.forEach(caseInfo -> {
                // 补全案件信息
                buildCaseInfo(caseInfo, ruleCode);
                // 构建案件记录信息
                PlcCaseInfoRecord caseInfoRecord = buildCaseInfoRecord(caseInfo, ruleCode, userModel, operator);
                // 构建案件流水信息
                PlcCaseTurnRecord caseTurnRecord = buildCaseTurnRecord(caseInfo, caseInfoRecord, userModel, operator, ruleCode);
                finalCaseInfos.add(caseInfo);
                caseTurnRecords.add(caseTurnRecord);
                // 判断案件记录更新还是新增
                PlcCaseInfoRecord caseInfoRecordDb = plcTaskLogService.getPlcCaseInfoRecordByNumber(caseInfo.getCaseNumber());
                if (caseInfoRecordDb != null) {
                    updatedCaseInfoRecords.add(caseInfoRecord);
                    //有主催信息 记录转出流水
                    if (caseInfoRecordDb.getCurrentCollectorId() != null) {
                        caseTurnRecords.add(shiftOutCaseTurnRecord(caseInfoRecord, operator));
                    }
                } else {
                    insertCaseInfoRecords.add(caseInfoRecord);
                }
                // 手动分案发消息
                if (operator != null) {
                    msgNoticeService.sendMessageForCaseTurn(caseInfoRecord, true);
                }
            });
        });
        if (queueAllocatedRecMap != null) {
            ArrayList<PlcMonthAllocatedRec> monthAllocatedRecords = Lists.newArrayList(queueAllocatedRecMap.values());
            saveAllMonthAllotRecord(monthAllocatedRecords, ruleCode, TurnProperty.MAJOR);
        }
        //案件流转流水
        saveAllCaseTurnRecord(caseTurnRecords);
        //修改案件信息
        saveAllCaseInfo(finalCaseInfos);
        //分案信息
        saveCaseInfoRecords(insertCaseInfoRecords);
        if (!updatedCaseInfoRecords.isEmpty()) {
            updatedCaseInfoRecordsAction(updatedCaseInfoRecords);
        }
        // 非手动分案保存明显
        if (operator == null) {
            // 分案结果信息
            List<PlcCaseInfoRecord> allCaseInfoRecord = insertCaseInfoRecords.stream().sequential().collect(Collectors.toCollection(() -> updatedCaseInfoRecords));
            saveAllotResultDetails(allCaseInfoRecord);
            // 催收资源明细
            saveCollectionDetail(allUsers, taskLogId, ruleCode);
        }

        //如果是实时推荐分案则保存水平越权数据
        if(StringUtils.equals(ruleCode.getCodeDistributeType(), CodeDistributeTypeEnum.SMART_RECOMMEND.name())){
            if(!updatedCaseInfoRecords.isEmpty()){
                insertCaseInfoRecords.addAll(updatedCaseInfoRecords);
            }
            //水平越权
            caseAuthService.tryInitCaseAuthByCaseInfoRecord(insertCaseInfoRecords);
        }
    }

    public void saveCollectionDetail(List<PlcUser> userList, Long taskLogId, PlcRuleCode ruleCode) {
        if (userList.isEmpty() || taskLogId == null) {
            return;
        }
        userList.forEach(user -> {
            PlcCollectionDetail detail = new PlcCollectionDetail();
            detail.setUserId(user.getId());
            detail.setRealName(user.getRealName());
            detail.setCaseSwitch(user.getCaseSwitch());
            detail.setProportion(user.getProportion());
            detail.setTaskId(taskLogId);
            detail.setCreatedAt(new Date());
            detail.setUpdatedAt(new Date());
            detail.setRuleCode(ruleCode.getRuleCode());
            plcCollectionDetailMapper.insertSelective(detail);
        });
    }

    public void saveAllotResultDetails(List<PlcCaseInfoRecord> caseInfoRecordList) {
        caseInfoRecordList.forEach(caseInfoRecord -> {
            PlcAllotResultDetail allotResultDetail = new PlcAllotResultDetail();
            allotResultDetail.setCaseNumber(caseInfoRecord.getCaseNumber());
            allotResultDetail.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
            allotResultDetail.setCurrentCollectorRealName(caseInfoRecord.getCurrentCollectorRealName());
            allotResultDetail.setDeptId(caseInfoRecord.getCurrentDeptId());
            allotResultDetail.setDeptCode(caseInfoRecord.getDeptCode());
            allotResultDetail.setDeptName(caseInfoRecord.getDeptName());
            allotResultDetail.setCurrentCollectorCode(caseInfoRecord.getCurrentCollectorCode());
            allotResultDetail.setRuleCode(caseInfoRecord.getRuleCode());
            allotResultDetail.setLeaveDueDate(caseInfoRecord.getCaseExpireDate());
            allotResultDetail.setRuleCategory(caseInfoRecord.getRuleCategory());
            allotResultDetail.setCreatedAt(new Date());
            allotResultDetail.setUpdatedAt(new Date());
            plcAllotResultDetailMapper.insertSelective(allotResultDetail);
        });
    }


    void updatedCaseInfoRecordsAction(List<PlcCaseInfoRecord> plcCaseInfoRecordList) {
        plcCaseInfoRecordList.forEach(plcCaseInfoRecord -> {
            PlcCaseInfoRecordExample plcCaseInfoRecordExample = new PlcCaseInfoRecordExample();
            plcCaseInfoRecordExample.createCriteria().andCaseNumberEqualTo(plcCaseInfoRecord.getCaseNumber());
            plcCaseInfoRecord.setDistributeTime(new Date());
            plcCaseInfoRecord.setCreatedAt(new Date());
            plcCaseInfoRecord.setUpdatedAt(new Date());
            plcCaseInfoRecordMapper.updateByExampleSelective(plcCaseInfoRecord, plcCaseInfoRecordExample);
        });
    }

    void saveCaseInfoRecords(List<PlcCaseInfoRecord> plcCaseInfoRecordList) {
        plcCaseInfoRecordList.forEach(plcCaseInfoRecord -> {
            plcCaseInfoRecord.setDistributeTime(new Date());
            plcCaseInfoRecord.setCreatedAt(new Date());
            plcCaseInfoRecord.setUpdatedAt(new Date());
            plcCaseInfoRecordMapper.insertSelective(plcCaseInfoRecord);
        });
    }

    void saveAllCaseInfo(List<PlcCaseInfo> plcCaseInfoList) {
        plcCaseInfoList.stream().forEach(caseInfo -> {
            plcCaseInfoExtMapper.updateCaseInfoRuleCode(caseInfo.getRuleCode(), caseInfo.getRuleCategory(), caseInfo.getRuleName(), caseInfo.getAllocatedStatus(), caseInfo.getCaseNumber());
        });
    }

    void saveAllCaseTurnRecord(List<PlcCaseTurnRecord> plcCaseTurnRecords) {
        plcCaseTurnRecords.forEach(plcCaseTurnRecord -> {
            plcCaseTurnRecord.setCaseTurnTime(new Date());
            plcCaseTurnRecord.setCreatedAt(new Date());
            plcCaseTurnRecord.setUpdatedAt(new Date());
            caseTurnRecordService.setCaseTurnInTime(plcCaseTurnRecord);
            plcCaseTurnRecordMapper.insertSelective(plcCaseTurnRecord);
        });
    }

    public void saveAllMonthAllotRecord(List<PlcMonthAllocatedRec> monthAllocatedRecordList, PlcRuleCode ruleCode, TurnProperty turnProperty) {
        if (null != monthAllocatedRecordList) {
            monthAllocatedRecordList.forEach(record -> {
                if (record.getId() == null) {
                    record.setRuleCode(ruleCode.getRuleCode());
                    record.setAllocatedMonth(LocalDateUtils.getCurrentMonth());
                    record.setAllocatedYear(LocalDateUtils.getCurrentYear());
                    record.setTurnProperty(turnProperty.toString());
                    record.setCreatedAt(new Date());
                }
                record.setUpdatedAt(new Date());
                plcMonthAllocatedRecMapper.insertSelective(record);
            });

        }
    }

    /**
     * 自动分案时，当前客户号存在plc_case_info_record 需要再记一条转出流水
     *
     * @return
     */
    public PlcCaseTurnRecord shiftOutCaseTurnRecord(PlcCaseInfoRecord caseInfoRecord, UserModel operator) {
        PlcCaseTurnRecord caseTurnRecord = new PlcCaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseNumber());
        caseTurnRecord.setTurnType(operator == null ? TurnType.AUTOMATIC.toString() : TurnType.MANUAL.toString());
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_OUT.toString());
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR.toString());
        caseTurnRecord.setOperatorRealName(operator == null ? "system" : operator.getRealName());
        caseTurnRecord.setOperatorId(operator == null ? 0L : operator.getUserId());
        caseTurnRecord.setLeaveDueDate(caseInfoRecord.getCaseExpireDate());
        caseTurnRecord.setDeptId(caseInfoRecord.getCurrentDeptId());
        caseTurnRecord.setDeptName(caseInfoRecord.getDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        return caseTurnRecord;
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
    public PlcCaseTurnRecord buildCaseTurnRecord(PlcCaseInfo caseInfo, PlcCaseInfoRecord caseInfoRecord, UserModel userModel, UserModel operator, PlcRuleCode ruleCode) {
        PlcCaseTurnRecord caseTurnRecord = new PlcCaseTurnRecord();
        initCaseTurnRecord(caseTurnRecord, caseInfo, userModel, caseInfoRecord, operator == null ? TurnType.AUTOMATIC : TurnType.MANUAL);
        caseTurnRecord.setOperatorRealName(operator == null ? "system" : operator.getRealName());
        caseTurnRecord.setOperatorId(operator == null ? 0L : operator.getUserId());
        caseTurnRecord.setRuleCode(ruleCode.getRuleCode());
        caseTurnRecord.setLeaveDueDate(calculateExpireDate(ruleCode, caseInfo.getOverdueDays().intValue()));
        return caseTurnRecord;
    }

    /**
     * 电催案件转派流转记录
     *
     * @param caseTurnRecord
     * @param caseInfo
     * @param userModel
     * @param caseInfoRecord
     * @param turnType
     * @return
     */
    public PlcCaseTurnRecord initCaseTurnRecord(PlcCaseTurnRecord caseTurnRecord, PlcCaseInfo caseInfo, UserModel userModel, PlcCaseInfoRecord caseInfoRecord, TurnType turnType) {
        caseTurnRecord.setCaseNumber(caseInfo.getCaseNumber());
        //流转动作
        caseTurnRecord.setTurnType(turnType.toString());
        //流转类型
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_TO.toString());
        //流转属性
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR.toString());
        caseTurnRecord.setOperatorRealName("system");
        caseTurnRecord.setOperatorId(0L);
        caseTurnRecord.setDeptId(userModel.getDeptId());
        caseTurnRecord.setDeptName(userModel.getDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
        return caseTurnRecord;
    }

    /**
     * 构建案件信息
     *
     * @param caseInfo
     * @param ruleCode
     */
    public void buildCaseInfo(PlcCaseInfo caseInfo, PlcRuleCode ruleCode) {
        // 客户信息
        caseInfo.setAllocatedStatus(AllocatedStatus.ALLOCATED.toString());
        caseInfo.setRuleCode(ruleCode.getRuleCode());
        caseInfo.setRuleCategory(ruleCode.getRuleCategory());
        caseInfo.setRuleName(ruleCode.getRuleName());
    }

    /**
     * 查询经办信息
     *
     * @param allocatedUsers
     * @return
     */
    public Map<Long, UserModel> listUserInfo(List<AllotRunningModel> allocatedUsers) {
        List<UserModel> userModels = plcTaskLogService.getAllUserInfo(allocatedUsers);
        return userModels.stream().collect(Collectors.toMap(UserModel::getUserId, Function.identity(), (key1, key2) -> key2));
    }


    /**
     * 构建案件流水信息
     *
     * @param caseInfo
     * @param ruleCode
     * @param userModel
     * @return
     */
    public PlcCaseInfoRecord buildCaseInfoRecord(PlcCaseInfo caseInfo, PlcRuleCode ruleCode, UserModel userModel, UserModel operator) {
        PlcCaseInfoRecord caseInfoRecord = new PlcCaseInfoRecord();
        caseInfoRecord.setCaseNumber(caseInfo.getCaseNumber());
        caseInfoRecord.setCurrentCollectorId(userModel.getUserId());
        caseInfoRecord.setCurrentCollectorRealName(userModel.getRealName());
        caseInfoRecord.setCurrentCollectorCode(userModel.getHandCode());
        caseInfoRecord.setCurrentDeptId(userModel.getDeptId());
        caseInfoRecord.setDeptCode(userModel.getDeptCode());
        caseInfoRecord.setDeptName(userModel.getDeptName());
        caseInfoRecord.setOperatorId(operator == null ? 0L : operator.getUserId());
        caseInfoRecord.setOperatorRealName(operator == null ? "system" : operator.getRealName());
        caseInfoRecord.setRuleCategory(ruleCode.getRuleCategory());
        caseInfoRecord.setRuleCode(ruleCode.getRuleCode());
        caseInfoRecord.setCaseExpireDate(calculateExpireDate(ruleCode, caseInfo.getOverdueDays().intValue()));
        caseInfoRecord.setTenantCode(caseInfo.getTenantCode());
        return caseInfoRecord;
    }

    /**
     * 计算留存到期日
     *
     * @param ruleCode   留存日期类型
     * @param overdueDay 逾期天数
     * @return
     */
    public Date calculateExpireDate(PlcRuleCode ruleCode, int overdueDay) {
        Date now = new Date();
        String dateStr = null;
        switch (ruleCode.getLockEndDate()) {
            case "N_DAY":
                dateStr = DateUtil.formatDate(DateUtil.offsetDay(now, ruleCode.getExpireDay() - 1));
                break;
            case "DAY_OF_MONTH":
                dateStr = DateUtil.formatDate(DateUtil.endOfDay(dayOfMonth(ruleCode)));
                break;
            case "OVERDUE_DAYS":
                dateStr = DateUtil.formatDate(DateUtil.endOfDay(DateUtil.offsetDay(now, ruleCode.getExpireDay() - overdueDay)));
                break;
            default:
                break;
        }
        return DateUtil.parse(dateStr, "yyyy-MM-dd");
    }

    private Date dayOfMonth(PlcRuleCode ruleCode) {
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
                throw new CjjClientException(500, "不支持的到期日配置类型");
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
}
