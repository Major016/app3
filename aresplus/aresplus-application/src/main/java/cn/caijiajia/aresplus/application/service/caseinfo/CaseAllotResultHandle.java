package cn.caijiajia.aresplus.application.service.caseinfo;

import cn.caijiajia.aresplus.application.converter.caseInfo.CaseInfoConverter;
import cn.caijiajia.aresplus.application.producer.MsgNoticeProducer;
import cn.caijiajia.aresplus.application.repository.caseinfo.CaseInfoRecordRepository;
import cn.caijiajia.aresplus.application.repository.caseinfo.CaseInfoRepository;
import cn.caijiajia.aresplus.application.service.HorizontalUltraViresAuth;
import cn.caijiajia.aresplus.application.utils.LocalDateUtils;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.SendMsgNoticeDTO;
import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseTurnRecordMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfoRecord;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseTurnRecord;
import cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel;
import cn.caijiajia.collectionbase.algorithm.model.CaseInfoModel;
import cn.caijiajia.collectionbase.algorithm.model.OperationContext;
import cn.caijiajia.collectionbase.algorithm.model.RuleCodeModel;
import cn.caijiajia.collectionbase.enums.LockEndDateType;
import cn.caijiajia.collectionbase.enums.RuleCategory;
import cn.caijiajia.collectionbase.enums.TurnProperty;
import cn.caijiajia.collectionbase.req.ManualAllotRequest;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Vinson
 * @version 1.0
 * @description: 分案结果处理服务
 * @date 2024/4/8 13:58
 */

@Slf4j
@Service
public class CaseAllotResultHandle {


    @Autowired
    private CaseInfoConverter caseInfoConverter;
    @Autowired
    private HorizontalUltraViresAuth horizontalUltraViresAuth;

    @Resource
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private MsgNoticeProducer msgNoticeProducer;


    /**
     * 处理分案结果
     *
     * @param operator 当前上下文
     * @param insertUpdateList 分案结果集合
     * @param runDistributeModel 执行分案模型
     * @param handler 分案操作者
     * @param request 手动分案请求
     * @return Pair <List<CaseInfo>,List<CaseTurnRecord>>
     */
    public Pair<List<CaseInfo>, List<CaseTurnRecord>> processAllotResult(OperationContext operator, List<CaseInfoRecord> insertUpdateList, AllotRunningModel runDistributeModel,
                                                                         UserModel handler, ManualAllotRequest request) {
        List<CaseTurnRecord> caseTurnRecords = new ArrayList<>();
        if (Objects.isNull(handler)) {
            return null;
        }
        List<CaseInfo> updateCaseInfos = new ArrayList<>();
        TurnProperty turnProperty = TurnProperty.findByKey(request.getTurnProperty());
        List<CaseInfoModel> caseInfoModelList = runDistributeModel.getCaseInfo();
        LinkedList<CaseInfo> caseInfoList = caseInfoConverter.toCaseInfoList(caseInfoModelList);
        log.info("{}手动分案，催收员：{},分配到案件数量：{}", turnProperty, handler.getRealName(), caseInfoList.size());
        // 获取案件号集合
        List<String> caseNumberList = caseInfoList.stream().map(CaseInfo::getCaseNumber).distinct().collect(Collectors.toList());
        Map<String, CaseInfoRecord> caseInfoRecordMap = caseInfoRecordRepository.optionalCaseNumberPresent(caseNumberList);
        caseInfoList.stream().forEach(caseInfo -> {
            CaseInfoRecord caseInfoRecord = buildCaseInfoRecord(request, handler, caseInfo);
            CaseTurnRecord turnInRecord = buildTurnRecord(caseInfo, operator, caseInfoRecord, TurnType.MANUAL, TurnGoal.SHIFT_TO, turnProperty);
            // plc_case_info 有当前案件号就放入更新队列，无就放新增队列
            CaseInfoRecord caseInfoRecordDb = caseInfoRecordMap.get(caseInfo.getCaseNumber());
            if (caseInfoRecordDb != null) {
                caseInfoRecord.setId(caseInfoRecordDb.getId());
                caseInfoRecord.setCaseExpireDate(caseInfoRecordDb.getCaseExpireDate());
                // 判断当前案件是否有主催信息 有则记录转出流水
                if (caseInfoRecordDb.getCurrentCollectorId() != null && TurnProperty.MAJOR == turnProperty) {
                    caseTurnRecords.add(buildTurnRecord(caseInfo, operator, caseInfoRecordDb, TurnType.MANUAL, TurnGoal.SHIFT_OUT, turnProperty));
                    // 发送案件流转消息
                    sendMessageForCaseTurn(caseInfoRecordDb, true, caseInfo.getCustomerName());
                }
                // 判断当前案件是否有协催信息，有协催则记入转出流水
                if (caseInfoRecordDb.getAssistCollectorId() != null && TurnProperty.ASSIST == turnProperty) {
                    caseTurnRecords.add(buildTurnRecord(caseInfo, operator, caseInfoRecordDb, TurnType.MANUAL, TurnGoal.SHIFT_OUT, turnProperty));
                    // 发送案件流转消息
                    sendMessageForCaseTurn(caseInfoRecordDb, false, caseInfo.getCustomerName());
                }
            }
            // 若为主催且未分配，则更新一次案件信息为已分配
            if (TurnProperty.MAJOR == turnProperty) {
                updateCaseInfos.add(CaseInfo.builder().caseNumber(caseInfo.getCaseNumber()).allocatedStatus(AllocatedStatus.ALLOCATED.name()).build());
            }
            // 处理分配的案件记录、转入流水的公共信息
            setCasePublicInfo(caseInfo, operator, caseInfoRecord, turnInRecord, request.getAssistDays());
            insertUpdateList.add(caseInfoRecord);
            //先转出再转入
            caseTurnRecords.add(turnInRecord);
        });
        // 暂无月度分案记录
        return Pair.of(updateCaseInfos, caseTurnRecords);
    }

    /**
     * 构建案件分配记录
     * @param request 手动分案请求
     * @param handleInfo 经办
     * @param caseInfo 案件信息
     * @return CaseInfoRecord 分案结果
     */
    public CaseInfoRecord buildCaseInfoRecord(ManualAllotRequest request, UserModel handleInfo, CaseInfo caseInfo) {
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCaseNumber(caseInfo.getCaseNumber());
        if (TurnProperty.MAJOR.name().equals(request.getTurnProperty())){
            caseInfoRecord.setCurrentCollectorId(handleInfo.getUserId());
            caseInfoRecord.setCurrentCollectorCode(handleInfo.getHandCode());
            caseInfoRecord.setCurrentCollectorRealName(handleInfo.getRealName());
            caseInfoRecord.setCurrentDeptId(handleInfo.getDeptId());
            caseInfoRecord.setDeptCode(handleInfo.getDeptCode());
            caseInfoRecord.setDeptName(handleInfo.getDeptName());
            caseInfoRecord.setDistributeTime(new Date());
            //分案信息
            caseInfo.setAllocatedStatus(AllocatedStatus.ALLOCATED.name());
        }else {
            caseInfoRecord.setAssistCollectorId(handleInfo.getUserId());
            caseInfoRecord.setAssistCollectorRealName(handleInfo.getRealName());
            caseInfoRecord.setAssistDeptId(handleInfo.getDeptId());
            caseInfoRecord.setAssistDeptCode(handleInfo.getDeptCode());
            caseInfoRecord.setAssistDeptName(handleInfo.getDeptName());
        }
        return caseInfoRecord;
    }

    /**
     * 设置案件及流水公共信息
     * @param caseInfo 案件信息
     * @param operator 操作人
     * @param caseInfoRecord 分案结果
     * @param turnInRecord 转入流水
     * @param assistDays 协催天数
     */
    public void setCasePublicInfo(CaseInfo caseInfo, OperationContext operator, CaseInfoRecord caseInfoRecord, CaseTurnRecord turnInRecord, Integer assistDays) {
        String ruleCategory = caseInfo.getRuleCategory();
        boolean isOuterOrMed = RuleCategory.OUTER.name().equals(ruleCategory) || RuleCategory.MEDIATION.name().equals(ruleCategory);
        // 非委外场景：新分配和换手的案件需要By规则码计算案件到期日期
        if (!CollectionUtils.isEmpty(operator.getRuleCodeMap()) && !isOuterOrMed) {
            RuleCodeModel ruleCodeModel = operator.getRuleCodeMap().get(caseInfo.getRuleCode());
            caseInfoRecord.setCaseExpireDate(calculateExpireDate(ruleCodeModel, caseInfo.getOverdueDays().intValue()));
        }
        caseInfoRecord.setRuleCode(caseInfo.getRuleCode());
        caseInfoRecord.setRuleCategory(ruleCategory);
        caseInfoRecord.setOperatorId(operator.getUserId());
        caseInfoRecord.setOperatorRealName(operator.getRealName());
        caseInfoRecord.setTenantCode(caseInfo.getTenantCode());
        // 协催赋值
        if (TurnProperty.ASSIST.name().equals(turnInRecord.getTurnProperty())) {
            // 设置协催到期日期
            Date expireDate = isOuterOrMed ? caseInfo.getEntrustEndDate() : caseInfoRecord.getCaseExpireDate();
            caseInfoRecord.setAssistCaseExpireDate(assistCaseExpireDate(expireDate, assistDays));
            // 委外和调解到期日取协催到期日
            turnInRecord.setLeaveDueDate(caseInfoRecord.getAssistCaseExpireDate());
        } else {
            // 委外取案件的到期日，电催取案件分配记录的到期日
            turnInRecord.setLeaveDueDate(isOuterOrMed ? caseInfo.getEntrustEndDate() : caseInfoRecord.getCaseExpireDate());
        }
    }

    /**
     * 构建案件流转记录
     * @param caseInfo 案件信息
     * @param userModel 分案上下文
     * @param caseInfoRecord 分案结果
     * @param turnType 类型
     * @param turnGoal 动作
     * @param turnProperty 属性
     * @return CaseTurnRecord 转入转出流水
     */
    public CaseTurnRecord buildTurnRecord(CaseInfo caseInfo, OperationContext userModel,
                                          CaseInfoRecord caseInfoRecord, TurnType turnType,
                                          TurnGoal turnGoal, TurnProperty turnProperty) {
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        Date now = new Date();
        caseTurnRecord.setCaseNumber(caseInfo.getCaseNumber());
        //流转动作
        caseTurnRecord.setTurnType(turnType.name());
        //流转类型
        caseTurnRecord.setTurnGoal(turnGoal.name());
        //流转属性信息
        caseTurnRecord.setTurnProperty(turnProperty.name());
        caseTurnRecord.setOperatorRealName(userModel.getRealName());
        caseTurnRecord.setOperatorId(userModel.getUserId());
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setCaseTurnTime(now);
        caseTurnRecord.setRuleCode(caseInfo.getRuleCode());
        if (TurnProperty.MAJOR == turnProperty) {
            caseTurnRecord.setDeptId(caseInfoRecord.getCurrentDeptId());
            caseTurnRecord.setDeptName(caseInfoRecord.getDeptName());
            caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
            caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
            caseTurnRecord.setLeaveDueDate(RuleCategory.OUTER.name().equals(caseInfo.getRuleCategory()) ?
                    caseInfo.getEntrustEndDate() : caseInfoRecord.getCaseExpireDate());
        }else {
            caseTurnRecord.setDeptId(caseInfoRecord.getAssistDeptId());
            caseTurnRecord.setDeptName(caseInfoRecord.getAssistDeptName());
            caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
            caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
            caseTurnRecord.setLeaveDueDate(caseInfoRecord.getAssistCaseExpireDate());
        }
        this.setCaseTurnInTime(caseTurnRecord);
        return caseTurnRecord;
    }

    /**
     * 设置案件流转的流入时间
     * @param caseTurnRecord 转入转出流水
     */
    public void setCaseTurnInTime(CaseTurnRecord caseTurnRecord) {
        Date now = new Date();
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setCaseTurnTime(now);
        TurnGoal turnGoal = TurnGoal.valueOf(caseTurnRecord.getTurnGoal());
        switch (turnGoal) {
            case SHIFT_TO:
                caseTurnRecord.setCaseTurnInTime(caseTurnRecord.getCreatedAt()!=null?caseTurnRecord.getCreatedAt():new Date());
                break;
            case SHIFT_OUT:
                String caseNumber = caseTurnRecord.getCaseNumber();
                TurnProperty turnProperty = TurnProperty.findByKey(caseTurnRecord.getTurnProperty());
                String ruleCode = caseTurnRecord.getRuleCode();
                Long currentCollectorId = caseTurnRecord.getCurrentCollectorId();
                //经办转出
                if (Objects.nonNull(caseTurnRecord.getCurrentCollectorId())) {
                    Date date = plcCaseTurnRecordMapper.queryLatestCreatedTimeByCollector(caseNumber, ruleCode, currentCollectorId, turnProperty.name());
                    caseTurnRecord.setCaseTurnInTime(date);
                }else {
                    //委外机构转出
                    CaseTurnRecord record = plcCaseTurnRecordMapper.findTurnInCompanyRecord(caseNumber, ruleCode, turnProperty.name());
                    if (Objects.nonNull(record)) {
                        caseTurnRecord.setCaseTurnInTime(record.getCaseTurnInTime());
                        caseTurnRecord.setDeptId(record.getDeptId());
                        caseTurnRecord.setDeptName(record.getDeptName());
                        log.info("案件[{}]转出设置转入时间:{}", caseTurnRecord.getCaseNumber(), record.getCaseTurnInTime());
                    }else {
                        log.info("案件[{}]未查到转入流水", caseTurnRecord.getCaseNumber());
                    }
                }
                break;
            default:
                break;
        }
    }

    /**
     * 发送案件转出消息
     * @param caseInfoRecord 分案结果
     * @param flag 是否为协催
     * @param customerName 客户名
     */
    public void sendMessageForCaseTurn(CaseInfoRecord caseInfoRecord,Boolean flag, String customerName){
        if (caseInfoRecord.getCurrentCollectorId() == null) {
            return;
        }
        SendMsgNoticeDTO sendMsgNoticeDTO = new SendMsgNoticeDTO();
        sendMsgNoticeDTO.setCaseNumber(caseInfoRecord.getCaseNumber());
        sendMsgNoticeDTO.setNoticeType(MsgNoticeType.TASK);
        sendMsgNoticeDTO.setMsgType(NoticeMsgType.CASE_TURN);
        sendMsgNoticeDTO.setMsgName(NoticeMsgName.CASE_TURN);
        sendMsgNoticeDTO.setMsgContent("客户"+"\""+customerName+"\""+String.format(Constants.MSG_FORMAT, caseInfoRecord.getCaseNumber()) + "案件流转");
        sendMsgNoticeDTO.setUserId(flag ? caseInfoRecord.getCurrentCollectorId():caseInfoRecord.getAssistCollectorId());
        sendMsgNoticeDTO.setNoticeTime(new Date());
        log.info("开始给用户推送案件流出类信息{}", sendMsgNoticeDTO.getMsgContent());
        msgNoticeProducer.sendMsgNotice(sendMsgNoticeDTO);
    }

    /**
     * 协催到期日计算
     * @param caseExpireDate 留案到期日
     * @param assistDays 协催天数
     * @return Date 到期日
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

    /**
     * 计算留存到期日
     *
     * @param ruleCode   留存日期类型
     * @param overdueDay 逾期天数
     * @return Date 到期日
     */
    public Date calculateExpireDate(RuleCodeModel ruleCode, int overdueDay) {
        Date now = new Date();
        String dateStr = null;
        LockEndDateType lockEndDateType = LockEndDateType.valueOf(ruleCode.getLockEndDate());
        switch (lockEndDateType) {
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

    /**
     * 获取指定日期的当月最后一天
     * @param ruleCode 规则模型
     * @return Date 日期
     */
    private Date dayOfMonth(RuleCodeModel ruleCode) {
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

    /**
     * 事务下保存案件分案结果
     * @param turnProp 分案类型
     * @param insertUpdateRecords 分案结果集合
     * @param caseTurnRecords 分案流水集合
     * @param updateCaseInfos 案件更新信息集合
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveAllotCaseResult(String turnProp, List<CaseInfoRecord> insertUpdateRecords, List<CaseTurnRecord> caseTurnRecords, List<CaseInfo> updateCaseInfos) {
        //案件流转流水
        plcCaseTurnRecordMapper.batchInsert(caseTurnRecords);
        log.info("{}手动分案, 案件流转流水入库完成,数量{}", turnProp, caseTurnRecords.size());
        // 主催分配则保存主催分案记录，协催分配则保存协催分案记录
        caseInfoRecordRepository.batchSaveOrUpdateForAllot(turnProp, insertUpdateRecords);
        log.info("{}手动分案，保存分配记录信息完成,数量{}", turnProp, insertUpdateRecords.size());
        // 若为主催分案，则更新案件信息为已分配
        if (TurnProperty.MAJOR.name().equals(turnProp)) {
            caseInfoRepository.batchUpdateAllotStatus(updateCaseInfos);
            log.info("{}手动分案，更新案件信息为已分配完成,数量{}", turnProp, updateCaseInfos.size());
        }
        // 刷新数据权限
        List<String> updateAuthCaseNumbers = insertUpdateRecords.stream().map(CaseInfoRecord::getCaseNumber).collect(Collectors.toList());
        if (!updateAuthCaseNumbers.isEmpty()){
            // 删除老案件权限
            horizontalUltraViresAuth.updateCaseListAuth(updateAuthCaseNumbers);
            // 重新生成案件权限
            horizontalUltraViresAuth.createCaseListAuth(insertUpdateRecords);
        }
    }
}
