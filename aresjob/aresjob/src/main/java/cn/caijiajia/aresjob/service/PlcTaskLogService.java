package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.enums.TurnProperty;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import cn.caijiajia.aresjob.util.MyBeanUtils;
import cn.caijiajia.collectionbase.enums.DepartmentType;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PlcTaskLogService {
    @Autowired
    private PlcTaskLogMapper plcTaskLogMapper;
    @Autowired
    private PlcHandleMapper plcHandleMapper;
    @Autowired
    private PlcUserMapper plcUserMapper;
    @Autowired
    private PlcConstantConfigMapper plcConstantConfigMapper;
    @Autowired
    private PlcUserSchedulingMapper plcUserSchedulingMapper;
    @Autowired
    private PlcRuleCodeAlgorithmMapper plcRuleCodeAlgorithmMapper;
    @Autowired
    private PlcMonthAllocatedRecMapper plcMonthAllocatedRecMapper;
    @Autowired
    private PlcDepartmentMapper plcDepartmentMapper;
    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;

    public Long savePlcTaskLog(String ruleCodes,String batchNo) {
        PlcTaskLog record = new PlcTaskLog();
        record.setCaseCount(0);
        record.setCreatedAt(new Date());
        record.setUpdatedAt(new Date());
        record.setHandleCount(0L);
        record.setTaskType("PRODUCTION");
        record.setTaskStatus("RUNNING");
        record.setRuleCodes(ruleCodes);
        record.setBatchNo(batchNo);
        plcTaskLogMapper.insertSelective(record);
        return record.getId();
    }

    public PlcTaskLog insertTaskLog(String batchNo, String taskType){
        PlcTaskLog taskLog = new PlcTaskLog();
        taskLog.setCreatedAt(new Date());
        taskLog.setUpdatedAt(new Date());
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0l);
        taskLog.setTaskType(taskType);
        taskLog.setTaskStatus("RUNNING");
        taskLog.setBatchNo(batchNo);
        plcTaskLogMapper.insertSelective(taskLog);
        return taskLog;
    }

    public void updateTaskLogStatus(Long taskLogId, String taskStatus, String failReason) {
        PlcTaskLog record = new PlcTaskLog();
        record.setId(taskLogId);
        record.setTaskStatus(taskStatus);
        record.setFailReason(failReason);
        record.setUpdatedAt(new Date());
        plcTaskLogMapper.updateByPrimaryKeySelective(record);
    }

    public List<PlcHandle> getPlcHandleByRuleId(Long id) {
        PlcHandleExample plcHandleExample = new PlcHandleExample();
        plcHandleExample.createCriteria().andRuleIdEqualTo(id);

        return plcHandleMapper.selectByExample(plcHandleExample);
    }

    public List<PlcUser> getPlcUserById(List<Long> ids) {
        PlcUserExample plcUserExample = new PlcUserExample();
        plcUserExample.createCriteria().andIdIn(ids).andUserStatusEqualTo("ONTHEJOB");

        return plcUserMapper.selectByExample(plcUserExample);
    }


    /**
     * 根据父类常量code 和 子常量code 查找子常量的值
     *
     * @param parenParamCode
     * @param paramCode
     * @param constant
     * @return
     */
    public PlcConstantConfig findConstantConfig(String parenParamCode, String paramCode, String constant) {
        PlcConstantConfigExample plcConstantConfigExample = new PlcConstantConfigExample();
        PlcConstantConfigExample.Criteria criteria = plcConstantConfigExample.createCriteria();
        if (!StringUtils.isEmpty(parenParamCode)) {
            criteria.andParamCodeEqualTo(parenParamCode);
        }
        criteria.andParamCodeEqualTo(paramCode);
        List<PlcConstantConfig> list = plcConstantConfigMapper.selectByExample(plcConstantConfigExample);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);

    }

    public List<PlcUser> getPlcUserByIdSwitch(List<Long> ids, String caseSwitch) {
        PlcUserExample plcUserExample = new PlcUserExample();
        plcUserExample.createCriteria().andIdIn(ids).andCaseSwitchEqualTo(caseSwitch);

        return plcUserMapper.selectByExample(plcUserExample);
    }

    public List<PlcUserScheduling> getPlcUserSchedulingByDate(String partScheduling, List<Long> ids) {
        PlcUserSchedulingExample plcUserSchedulingExample = new PlcUserSchedulingExample();
        plcUserSchedulingExample.createCriteria().andUserIdIn(ids).
                andPartSchedulingEqualTo(partScheduling).
                andSchedulingDateEqualTo(DateUtil.beginOfDay(DateUtil.date()));
        return plcUserSchedulingMapper.selectByExample(plcUserSchedulingExample);
    }

    public PlcRuleCodeAlgorithm queryAlgorithmByRuleCode(String ruleCode) {
        PlcRuleCodeAlgorithmExample plcRuleCodeAlgorithmExample = new PlcRuleCodeAlgorithmExample();
        plcRuleCodeAlgorithmExample.createCriteria().andRuleCodeEqualTo(ruleCode);

        List<PlcRuleCodeAlgorithm> list = plcRuleCodeAlgorithmMapper.selectByExample(plcRuleCodeAlgorithmExample);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    public List<PlcMonthAllocatedRec> findMonthAllocatedRecords(String ruleCode, List<Long> collectorCodes) {
        PlcMonthAllocatedRecExample plcMonthAllocatedRecExample = new PlcMonthAllocatedRecExample();
        plcMonthAllocatedRecExample.createCriteria().andAllocatedYearEqualTo(LocalDateUtils.getCurrentYear())
                .andAllocatedMonthEqualTo(LocalDateUtils.getCurrentMonth())
                .andRuleCodeEqualTo(ruleCode).andTurnPropertyEqualTo(TurnProperty.MAJOR.toString())
                .andUserIdIn(collectorCodes);
        return plcMonthAllocatedRecMapper.selectByExample(plcMonthAllocatedRecExample);
    }

    public List<UserModel> getAllUserInfo(List<AllotRunningModel> distributedMode) {
        List<Long> userId = distributedMode.stream().map(AllotRunningModel::getHandleId).collect(Collectors.toList());
        PlcUserExample plcUserExample = new PlcUserExample();
        plcUserExample.createCriteria().andIdIn(userId);
        List<PlcUser> plcUserList = plcUserMapper.selectByExample(plcUserExample);

        List<UserModel> userModelList = new ArrayList<>();

        plcUserList.forEach(plcUser -> {
            UserModel userModel = new UserModel();
            MyBeanUtils.copyProperties(plcUser, userModel);
            userModel.setUserId(plcUser.getId());
            userModel.setHandCode(plcUser.getEmployeeNumber());
            userModel.setIsAdmin(Integer.valueOf(plcUser.getIsAdmin()));
            //查组织
           PlcDepartment plcDepartment =plcDepartmentMapper.selectByPrimaryKey(plcUser.getDeptId());

            userModel.setDeptCode(plcDepartment.getDeptCode());
            userModel.setDeptId(plcDepartment.getId());
            userModel.setDeptName(plcDepartment.getDeptName());
            userModel.setDepartmentType(DepartmentType.valueOf(plcDepartment.getDeptType()));
            //查询机构下面所有人
            List<Long> allUserId = findUserIdByDeptId(plcDepartment.getId());
            userModel.setDeptInAllUserId(allUserId);
            userModelList.add(userModel);
        });
        return userModelList;

    }

    List<Long> findUserIdByDeptId(Long deptId){
        PlcUserExample plcUserExample = new PlcUserExample();
        plcUserExample.createCriteria().andDeptIdEqualTo(deptId).andIsDelEqualTo(1);
        List<PlcUser> plcUserList =plcUserMapper.selectByExample(plcUserExample);
        return plcUserList.stream().map(PlcUser::getId).collect(Collectors.toList());
    }

    public int findAssistCountByHandCode(List<Long> ids){
        PlcCaseInfoRecordExample plcCaseInfoRecordExample = new PlcCaseInfoRecordExample();
        plcCaseInfoRecordExample.createCriteria().andAssistCollectorIdIn(ids);
        return plcCaseInfoRecordMapper.countByExample(plcCaseInfoRecordExample);
    }

    public int findCountByHandCode(List<Long> ids){
        PlcCaseInfoRecordExample plcCaseInfoRecordExample = new PlcCaseInfoRecordExample();
        plcCaseInfoRecordExample.createCriteria().andCurrentCollectorIdIn(ids);
        return plcCaseInfoRecordMapper.countByExample(plcCaseInfoRecordExample);
    }

    public List<String> findByAssistCollectorCode(Long userId){
        PlcCaseInfoRecordExample plcCaseInfoRecordExample = new PlcCaseInfoRecordExample();
        plcCaseInfoRecordExample.createCriteria().andAssistCollectorIdEqualTo(userId);
        List<PlcCaseInfoRecord>  plcCaseInfoRecordList=plcCaseInfoRecordMapper.selectByExample(plcCaseInfoRecordExample);
        return plcCaseInfoRecordList.stream().map(PlcCaseInfoRecord::getCaseNumber).collect(Collectors.toList());
    }

    public List<String> findByHandCode(Long userId){
        PlcCaseInfoRecordExample plcCaseInfoRecordExample = new PlcCaseInfoRecordExample();
        plcCaseInfoRecordExample.createCriteria().andCurrentCollectorIdEqualTo(userId);
        List<PlcCaseInfoRecord>  plcCaseInfoRecordList=plcCaseInfoRecordMapper.selectByExample(plcCaseInfoRecordExample);
        return plcCaseInfoRecordList.stream().map(PlcCaseInfoRecord::getCaseNumber).collect(Collectors.toList());
    }

    public PlcCaseInfoRecord getPlcCaseInfoRecordByNumber(String caseNumber){
        PlcCaseInfoRecordExample plcCaseInfoRecordExample = new PlcCaseInfoRecordExample();
        plcCaseInfoRecordExample.createCriteria().andCaseNumberEqualTo(caseNumber);
        List<PlcCaseInfoRecord>  plcCaseInfoRecordList=plcCaseInfoRecordMapper.selectByExample(plcCaseInfoRecordExample);
        if(CollectionUtils.isEmpty(plcCaseInfoRecordList)){
            return null;
        }
        return plcCaseInfoRecordList.get(0);

    }

    public PlcCaseInfo getPlcCaseInfoByNumber(String caseNumber){
        PlcCaseInfoExample plcCaseInfoExample = new PlcCaseInfoExample();
        plcCaseInfoExample.createCriteria().andCaseNumberEqualTo(caseNumber);
        List<PlcCaseInfo>  plcCaseInfoList=plcCaseInfoMapper.selectByExample(plcCaseInfoExample);
        if(CollectionUtils.isEmpty(plcCaseInfoList)){
            return null;
        }
        return plcCaseInfoList.get(0);

    }

    public void updatePlcTaskLog(Long taskId,Integer caseCount,Integer handleCount) {
        plcTaskLogMapper.updateNumByPrimaryKey(taskId,caseCount,handleCount);
    }

}
