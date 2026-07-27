package cn.caijiajia.aresplus.application.service.outsource;

import cn.caijiajia.aresplus.application.converter.caseInfo.CaseInfoConverter;
import cn.caijiajia.aresplus.application.producer.MsgNoticeProducer;
import cn.caijiajia.aresplus.application.repository.caseinfo.CaseInfoRecordRepository;
import cn.caijiajia.aresplus.application.service.HorizontalUltraViresAuth;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.SendMsgNoticeDTO;
import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseTurnRecordMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcDepartmentMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel;
import cn.caijiajia.collectionbase.algorithm.model.CaseInfoModel;
import cn.caijiajia.collectionbase.enums.TurnProperty;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OutSourceSaveAllotCaseInfo {


    @Autowired
    private CaseInfoConverter caseInfoConverter;
    @Autowired
    private HorizontalUltraViresAuth horizontalUltraViresAuth;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Resource
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;

    @Autowired
    private PlcDepartmentMapper plcDepartmentMapper;

    @Autowired
    private MsgNoticeProducer msgNoticeProducer;

    @Autowired
    private PlcUserMapper plcUserMapper;

    @Transactional(rollbackFor = Exception.class)
    public void saveAllotCaseInfoForWater(UserModel operationUser, List<AllotRunningModel> allocatedUsers, Integer assistDays) {
        //所有经办
        Map<Long, UserModel> userModelMap = listUserInfo(allocatedUsers);
        List<CaseTurnRecord> caseTurnRecords = new ArrayList<>();
        List<CaseInfoRecord> updatedAssistInfo = new ArrayList<>();
        List<String> updateAuthCaseNumberList = new ArrayList<>();

        for (AllotRunningModel runDistributeModel : allocatedUsers) {
            List<CaseInfoModel> caseInfoModelList = runDistributeModel.getCaseInfo();
            LinkedList<CaseInfo> caseInfoList = caseInfoConverter.toCaseInfoList(caseInfoModelList);
            UserModel handleInfo = userModelMap.get(runDistributeModel.getHandleId());
            if (Objects.isNull(handleInfo)) {
                continue;
            }
            caseInfoList.stream().forEach(caseInfo -> {
                CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.getByCaseNumber(caseInfo.getCaseNumber());
                // 判断当前案件是否有协催信息，有协催信息再记入一条转出流水
                if (Objects.nonNull(caseInfoRecord.getAssistCollectorId())) {
                    caseTurnRecords.add(shiftOutCaseTurnRecordForAssist(operationUser, caseInfoRecord, TurnType.MANUAL, TurnProperty.ASSIST, TurnGoal.SHIFT_OUT, caseInfoRecord.getAssistCaseExpireDate()));
                    // 发送案件流转消息
                    sendMessageForCaseTurn(caseInfoRecord, false, caseInfo.getCustomerName());
                }
                caseInfoRecord.setCaseNumber(caseInfo.getCaseNumber());
                caseInfoRecord.setAssistCollectorId(handleInfo.getUserId());
                caseInfoRecord.setAssistCollectorRealName(handleInfo.getRealName());
                caseInfoRecord.setAssistDeptId(handleInfo.getDeptId());
                caseInfoRecord.setAssistDeptCode(handleInfo.getDeptCode());
                caseInfoRecord.setAssistDeptName(handleInfo.getDeptName());
                caseInfoRecord.setOperatorId(operationUser.getUserId());
                caseInfoRecord.setOperatorRealName(operationUser.getRealName());
                //协催到期日期
                caseInfoRecord.setAssistCaseExpireDate(assistCaseExpireDate(caseInfo.getEntrustEndDate(), assistDays));
                caseInfoRecord.setRuleCode(caseInfoRecord.getRuleCode());
                caseInfoRecord.setRuleCategory(caseInfoRecord.getRuleCategory());
                CaseTurnRecord caseTurnRecord = shiftOutCaseTurnRecordForAssist(operationUser, caseInfoRecord, TurnType.MANUAL, TurnProperty.ASSIST, TurnGoal.SHIFT_TO, caseInfoRecord.getAssistCaseExpireDate());
                caseTurnRecords.add(caseTurnRecord);
                updatedAssistInfo.add(caseInfoRecord);
                updateAuthCaseNumberList.add(caseInfo.getCaseNumber());
            });
        }
        //案件流转流水
        plcCaseTurnRecordMapper.batchInsert(caseTurnRecords);
        log.info("协催手动分案, 案件流转流水入库完成");
        //更新协催信息
        caseInfoRecordRepository.batchSaveOrUpdateForAllot(TurnProperty.ASSIST.name(), updatedAssistInfo);
        //新增协催信息
        log.info("协催手动分案，更新协催信息完成");

        if (!updateAuthCaseNumberList.isEmpty()){
            // 删除老案件权限
            horizontalUltraViresAuth.updateCaseListAuth(updateAuthCaseNumberList);
            // 重新生成案件权限
            horizontalUltraViresAuth.createCaseListAuth(updatedAssistInfo);
        }

    }

    public CaseTurnRecord shiftOutCaseTurnRecordForAssist(UserModel operationUser, CaseInfoRecord caseInfoRecord,
                                                          TurnType turnType, TurnProperty turnProperty,
                                                          TurnGoal turnGoal, Date caseExpireDate) {
        Date now = new Date();
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseNumber());
        caseTurnRecord.setTurnType(turnType.name());
        caseTurnRecord.setTurnGoal(turnGoal.name());
        caseTurnRecord.setTurnProperty(turnProperty.name());
        caseTurnRecord.setOperatorRealName(operationUser.getRealName());
        caseTurnRecord.setOperatorId(operationUser.getUserId());
        caseTurnRecord.setLeaveDueDate(caseExpireDate);
        caseTurnRecord.setDeptId(caseInfoRecord.getAssistDeptId());
        caseTurnRecord.setDeptName(caseInfoRecord.getAssistDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setCaseTurnTime(now);
        if(StringUtils.equals(TurnGoal.SHIFT_TO.name() ,turnGoal.name())){
            caseTurnRecord.setCaseTurnInTime(now);
        }else {
            Date caseTurnInTime = plcCaseTurnRecordMapper.queryCaseTurnInTime(caseTurnRecord.getCaseNumber(),
                    caseTurnRecord.getCurrentCollectorId(), caseTurnRecord.getRuleCode(), caseTurnRecord.getTurnProperty());
            caseTurnRecord.setCaseTurnInTime(caseTurnInTime);
        }
        return caseTurnRecord;
    }

    public Map<Long, UserModel> listUserInfo(List<AllotRunningModel> allocatedUsers) {
        List<Long> userIdList = allocatedUsers.stream().map(AllotRunningModel::getHandleId).collect(Collectors.toList());
        List<PlcUser> userList = plcUserMapper.findByIds(userIdList);
        List<UserModel> userModels = userListToUserModel(userList);
        return userModels.stream().collect(Collectors.toMap(UserModel::getUserId, Function.identity(), (key1, key2) -> key2));
    }

    private List<UserModel> userListToUserModel(List<PlcUser> userList) {
        List<UserModel> userModelList = new ArrayList<>();
        List<Long> deptIdList = userList.stream().map(PlcUser::getDeptId).collect(Collectors.toList());
        List<Department> departmentList = plcDepartmentMapper.findByIdList(deptIdList);
        Map<Long, Department> departmentMap = departmentList.stream().collect(Collectors.toMap(k -> k.getId(), v -> v, (k1, k2) -> k1));
        userList.forEach( v -> {
            UserModel userModel = new UserModel();
            userModel.setUserId(v.getId());
            userModel.setRealName(v.getRealName());
            userModel.setHandCode(v.getEmployeeNumber());
            userModel.setDeptId(v.getDeptId());
            userModel.setDeptCode(departmentMap.get(v.getDeptId()).getDeptCode());
            userModel.setDeptName(departmentMap.get(v.getDeptId()).getDeptName());
            userModelList.add(userModel);
        });
        return userModelList;
    }

    public void sendMessageForCaseTurn(CaseInfoRecord caseInfoRecord,Boolean flag, String customerName){
        if (caseInfoRecord.getCurrentCollectorId() == null) {
            log.info("当前案件没有催收员，不发送消息");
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
