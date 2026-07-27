package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.job.context.DistributeContext;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.model.SendMsgNoticeDTO;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.aresjob.producer.MsgNoticeProducer;
import cn.caijiajia.aresjob.service.auth.CaseAuthService;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 手工分案父类接口
 */
@Service
@Slf4j
public abstract class ManualAllotCase {


    @Autowired
    private AllotCaseService allotCaseService;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @Autowired
    private PlcAiCaseTurnRecordService plcAiCaseTurnRecordService;

    @Autowired
    private PlcMonthAllocatedRecMapper plcMonthAllocatedRecMapper;
    @Autowired
    private PlcAiCaseTurnRecordMapper plcAiCaseTurnRecordMapper;

    @Autowired
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;

    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    @Autowired
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;

    @Autowired
    private AllocatedCaseService allocatedCaseService;

    @Autowired
    private MsgNoticeProducer msgNoticeProducer;

    @Autowired
    private PlcCaseInfoRecordExtendMapper plcCaseInfoRecordExtendMapper;

    @Autowired
    private CaseAuthService caseAuthService;

    /**
     * 主催分配
     * @param ruleCode
     * @param caseInfoList
     * @param needAllotUsers
     * @return
     */
    abstract LinkedList<AllotRunningModel> allotMajor(PlcRuleCode ruleCode, List<PlcCaseInfo> caseInfoList, List<PlcUser> needAllotUsers, String amountType);

    abstract LinkedList<AllotRunningModel> allotMajor(DistributeContext context);


    /**
     * 协催分配
     * @param caseInfoList
     * @param needAllotUsers
     * @param amountType
     * @return
     */
    abstract LinkedList<AllotRunningModel> allotAssist(List<PlcCaseInfo> caseInfoList, List<PlcUser> needAllotUsers, String amountType);


    /**
     * 主催分配保存
     * @param ruleCode
     * @param operator
     * @param allocatedUsers
     */
    public void saveMajor(PlcRuleCode ruleCode, UserModel operator, List<AllotRunningModel> allocatedUsers, TurnType turnType){
        //所有经办
        Map<Long, UserModel> userModelMap = allotCaseService.getAllUserModel(allocatedUsers);
        allocatedUsers = allocatedUsers.stream().filter(runMode -> !runMode.getCaseInfo().isEmpty()).collect(Collectors.toList());
        for (AllotRunningModel allotRunningModel : allocatedUsers) {
            saveCaseInfo(allotRunningModel, userModelMap.get(allotRunningModel.getHandleId()), operator, turnType,ruleCode);
        }
    }

    /**
     *
     * @param allotRunningModel
     * @param userModel 案件经办
     * @param operator  操作人
     * @param turnType
     * @param ruleCode
     */
    public void saveCaseInfo(AllotRunningModel allotRunningModel, UserModel userModel, UserModel operator, TurnType turnType,PlcRuleCode ruleCode){
        List<PlcCaseInfo> caseInfoList = allotRunningModel.getCaseInfo();
        if (Objects.isNull(userModel)) {
            return;
        }
        List<PlcCaseTurnRecord> caseTurnRecords = new ArrayList<>();
        List<PlcCaseInfoRecord> insertCaseInfoRecords = new ArrayList<>();
        List<PlcCaseInfoRecord> updatedCaseInfoRecords = new ArrayList<>();
        List<PlcAiCaseTurnRecord> aiCaseTurnRecordList = new ArrayList<>();
        List<PlcCaseInfo> caseInfos = new ArrayList<>();
        List<Long> caseInfoRecordId = new ArrayList<>();
        List<String> caseNumberList = caseInfoList.stream().map(PlcCaseInfo::getCaseNumber).distinct().collect(Collectors.toList());
        Map<String, PlcCaseInfoRecord> caseInfoRecordMap = allotCaseService.optionalCaseNumberPresent(caseNumberList);
        log.info("分案规则码：{},催收员：{},分配到案件数量：{}", ruleCode.getRuleCode(), userModel.getRealName(), caseInfoList.size());
        caseInfoList.stream().forEach(caseInfo -> {
            PlcCaseInfoRecord caseInfoRecord = new PlcCaseInfoRecord();
            caseInfoRecord.setCurrentCollectorId(userModel.getUserId());
            caseInfoRecord.setCurrentCollectorRealName(userModel.getRealName());
            caseInfoRecord.setCurrentCollectorCode(userModel.getHandCode());
            caseInfoRecord.setCurrentDeptId(userModel.getDeptId());
            caseInfoRecord.setDeptCode(userModel.getDeptCode());
            caseInfoRecord.setDeptName(userModel.getDeptName());
            caseInfoRecord.setOperatorId(operator.getUserId());
            caseInfoRecord.setOperatorRealName(operator.getRealName());
            caseInfoRecord.setTenantCode(caseInfo.getTenantCode());
            PlcCaseTurnRecord caseTurnRecord = buildTurnRecord(caseInfo, operator, caseInfoRecord, turnType, TurnGoal.SHIFT_TO, TurnProperty.MAJOR);
            //公共信息设置
            allotCaseService.setPublicResource(caseInfo, caseTurnRecord, caseInfoRecord, ruleCode);
            caseInfos.add(caseInfo);
            caseInfoRecord.setCaseNumber(caseInfo.getCaseNumber());
            // plc_case_info 有当前案件号就放入更新队列，无就放新增队列
            PlcCaseInfoRecord caseInfoRecordDb = caseInfoRecordMap.get(caseInfo.getCaseNumber());
            if (caseInfoRecordDb != null) {
                updatedCaseInfoRecords.add(caseInfoRecord);
                caseInfoRecordId.add(caseInfoRecordDb.getId());
                //有主催信息 记录转出流水
                if (caseInfoRecordDb.getCurrentCollectorId() != null) {
                    caseTurnRecords.add(buildTurnRecord(caseInfo, operator, caseInfoRecordDb, turnType, TurnGoal.SHIFT_OUT, TurnProperty.MAJOR));
                    sendMsgNotice(caseInfoRecordDb.getCaseNumber(), caseInfoRecordDb.getCurrentCollectorId(), caseInfo.getCustomerName());
                }
            } else {
                insertCaseInfoRecords.add(caseInfoRecord);
            }
            //案件规则码是否AI属性，最近一条AI流水是否转入流水，是：增加AI转出流水
            PlcAiCaseTurnRecord plcAiCaseTurnRecord = plcAiCaseTurnRecordService.getAiShiftOutRecord(caseInfo, operator, turnType);
            if (plcAiCaseTurnRecord != null) {
                aiCaseTurnRecordList.add(plcAiCaseTurnRecord);
            }
            //先转出再转入
            caseTurnRecords.add(caseTurnRecord);
        });
        PlcMonthAllocatedRec monthAllocatedRecord = allotRunningModel.getMonthAllocatedRecord();
        if (Objects.nonNull(monthAllocatedRecord)) {
            monthAllocatedRecord.setUpdatedAt(new Date());
            if (Objects.nonNull(monthAllocatedRecord.getId())) {
                plcMonthAllocatedRecMapper.updateByPrimaryKeySelective(monthAllocatedRecord);
            }else {
                plcMonthAllocatedRecMapper.insert(monthAllocatedRecord);
            }
        }
        //保存AI转出流水
        if (CollectionUtils.isNotEmpty(aiCaseTurnRecordList)) {
            plcAiCaseTurnRecordMapper.batchSave(aiCaseTurnRecordList);
        }
        //案件流转流水
        caseTurnRecords.forEach(plcCaseTurnRecordMapper::insertSelective);
        log.info("规则码{},案件流转流水入库完成", ruleCode.getRuleCode());
        caseInfos.stream().forEach(caseInfo->{
            plcCaseInfoExtMapper.updateCaseInfoRuleCode(caseInfo.getRuleCode(),caseInfo.getRuleCategory(),caseInfo.getRuleName(),caseInfo.getAllocatedStatus(),caseInfo.getCaseNumber());
        });
        log.info("规则码{},客户信息更新完成", ruleCode.getRuleCode());
        //分案信息
        Date now = new Date();
        insertCaseInfoRecords.stream().forEach(plcCaseInfoRecord->{
            plcCaseInfoRecord.setDistributeTime(now);
            plcCaseInfoRecord.setCreatedAt(now);
            plcCaseInfoRecord.setUpdatedAt(now);
            plcCaseInfoRecordMapper.insertSelective(plcCaseInfoRecord);
        });
        log.info("规则码{},分案信息入库完成", ruleCode.getRuleCode());
        if (!updatedCaseInfoRecords.isEmpty()) {
            updatedCaseInfoRecords.stream().forEach(plcCaseInfoRecord->{
                PlcCaseInfoRecordExample plcCaseInfoRecordExample = new PlcCaseInfoRecordExample();
                plcCaseInfoRecordExample.createCriteria().andCaseNumberEqualTo(plcCaseInfoRecord.getCaseNumber());
                plcCaseInfoRecord.setDistributeTime(now);
                plcCaseInfoRecord.setCreatedAt(now);
                plcCaseInfoRecord.setUpdatedAt(now);
                plcCaseInfoRecordMapper.updateByExampleSelective(plcCaseInfoRecord,plcCaseInfoRecordExample);
            });
            plcCaseInfoRecordExtendMapper.deleteByRecordIdList(caseInfoRecordId);
            log.info("规则码{},分案信息更新完成", ruleCode.getRuleCode());
        }
        //水平越权
        if(!updatedCaseInfoRecords.isEmpty()){
            insertCaseInfoRecords.addAll(updatedCaseInfoRecords);
        }
        caseAuthService.tryInitCaseAuthByCaseInfoRecord(insertCaseInfoRecords);
    }


    /**
     * 协催分配保存
     * @param operator
     * @param allocatedUsers
     * @param assistDays
     * @param amountType
     */
    abstract void saveAssist(UserModel operator, List<AllotRunningModel> allocatedUsers, Integer assistDays, String amountType);

    public PlcCaseTurnRecord buildTurnRecord(PlcCaseInfo caseInfo,
                                             UserModel userModel,
                                             PlcCaseInfoRecord caseInfoRecord,
                                             TurnType turnType,
                                             TurnGoal turnGoal,
                                             TurnProperty turnProperty) {
        Date now = new Date();
        PlcCaseTurnRecord caseTurnRecord = new PlcCaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfo.getCaseNumber());
        //流转动作
        caseTurnRecord.setTurnType(turnType.name());
        //流转类型
        caseTurnRecord.setTurnGoal(turnGoal.name());
        //流转属性
        caseTurnRecord.setTurnProperty(turnProperty.name());
        caseTurnRecord.setOperatorRealName(userModel.getRealName());
        caseTurnRecord.setOperatorId(userModel.getUserId());
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setCaseTurnTime(now);
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        if (TurnProperty.MAJOR.name().equals(turnProperty.name())) {
            caseTurnRecord.setDeptId(caseInfoRecord.getCurrentDeptId());
            caseTurnRecord.setDeptName(caseInfoRecord.getDeptName());
            caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
            caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
            caseTurnRecord.setLeaveDueDate(caseInfoRecord.getCaseExpireDate());
        }else {
            caseTurnRecord.setDeptId(caseInfoRecord.getAssistDeptId());
            caseTurnRecord.setDeptName(caseInfoRecord.getAssistDeptName());
            caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
            caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
            caseTurnRecord.setLeaveDueDate(caseInfoRecord.getAssistCaseExpireDate());
        }
        caseTurnRecordService.setCaseTurnInTime(caseTurnRecord);
        return caseTurnRecord;
    }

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


    void sendMsgNotice(String caseNumber, Long userId, String customerName){
        //案件流转消息
        SendMsgNoticeDTO caseTurnNotice = new SendMsgNoticeDTO();
        caseTurnNotice.setCaseNumber(caseNumber);
        caseTurnNotice.setMsgContent("客户"+"\""+ customerName +"\""+String.format(Constants.MSG_FORMAT, caseNumber)+"案件流转");
        caseTurnNotice.setMsgName(NoticeMsgName.CASE_TURN);
        caseTurnNotice.setMsgType(NoticeMsgType.CASE_TURN);
        caseTurnNotice.setNoticeType(MsgNoticeType.TASK);
        caseTurnNotice.setUserId(userId);
        caseTurnNotice.setNoticeTime(new Date());
        msgNoticeProducer.sendMsgNotice(caseTurnNotice);
    }

}
