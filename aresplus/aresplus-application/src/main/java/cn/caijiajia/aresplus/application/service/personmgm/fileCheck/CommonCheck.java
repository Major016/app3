package cn.caijiajia.aresplus.application.service.personmgm.fileCheck;

import cn.caijiajia.aresplus.application.repository.personmgm.PersonMgmRuleConfigRepository;
import cn.caijiajia.aresplus.application.repository.user.UserSchedulingRepository;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.ExcelErrorMsg;
import cn.caijiajia.aresplus.dto.enums.personmgm.PersonManagementRuleConfigTypeEnum;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonManagementRuleConfigDetail;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonManagementRuleConfigDetailExample;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserScheduling;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.util.*;


@Component
@Slf4j
public class CommonCheck {
    @Resource
    private PersonMgmRuleConfigRepository personMgmRuleConfigRepository;

    @Resource
    private UserSchedulingRepository userSchedulingRepository;

    @Resource
    private PersonManagementRuleConfigDetailMapper personManagementRuleConfigDetailMapper;

    @Resource
    private PersonManagementTaskUserMapper personManagementTaskUserMapper;

    /**
     * 获取规则执行项
     */
    public JSONObject getItemRuleConfigDetail(Long configId, String itemCode){
        JSONObject jsonObject = new JSONObject();
        PersonManagementRuleConfigDetailExample personManagementRuleConfigDetailExample = new PersonManagementRuleConfigDetailExample();
        personManagementRuleConfigDetailExample.createCriteria()
                .andRuleConfigIdEqualTo(configId)
                .andItemCodeEqualTo(itemCode);
        List<PersonManagementRuleConfigDetail> personManagementRuleConfigDetails = personManagementRuleConfigDetailMapper.selectByExampleWithBLOBs(personManagementRuleConfigDetailExample);
        if(CollectionUtils.isEmpty(personManagementRuleConfigDetails)){
            return jsonObject;
        }
        PersonManagementRuleConfigDetail personManagementRuleConfigDetail = personManagementRuleConfigDetails.get(0);
        String configValue = personManagementRuleConfigDetail.getConfigValue();
        jsonObject = JSON.parseObject(configValue);
        return jsonObject;
    }

    /**
     * 1.空值校验
     * 2.系统合法用户校验
     * 3.在职校验
     * 4.数据权限校验
     */
    public String checkPerson(String userName,Map<String, PlcUser> userMap,List<Long> limitUserIdByDataAuth){
        if(StringUtils.isBlank(userName)){
            return ExcelErrorMsg.EMPTY_ERROR;
        }
        PlcUser user = userMap.get(userName);
        if(Objects.isNull(user)){
            return ExcelErrorMsg.USER_NAME_NOT_EXIST_ERROR;
        }
        if("DIMISSION".equals(user.getUserStatus())){
            return ExcelErrorMsg.USER_ON_JOB_ERROR;
        }
        if(!CollectionUtils.isEmpty(limitUserIdByDataAuth) && !limitUserIdByDataAuth.contains(user.getId())){
            return ExcelErrorMsg.USER_DATA_AUTH_ERROR;
        }
        return null;
    }

    /**
     * 任务占用
     * @param userId
     * @return long
     */
    public String checkScheduleTaskOccupied(Long userId){
        List<Map<String, BigInteger>> occupiedTasks = personManagementTaskUserMapper.getOccupiedTasksByUserIdAndConfigType(userId, PersonManagementRuleConfigTypeEnum.SCHEDULE.name());
        if(CollectionUtils.isEmpty(occupiedTasks)){
            return null;
        }
        Long taskId = occupiedTasks.get(0).get("task_id").longValue();
        StringBuilder sb=  new StringBuilder();
        sb.append("目前存在于未执行完成的排班信息调整任务中，任务号为:")
                    .append(taskId)
                    .append("。需等待调整任务执行完成后再次发起！");
        return sb.toString();
    }

    /**
     * 日期重复占用
     */
    public boolean checkUserDateOccupied(List<PlcUserScheduling> schedulingByUserIdInRange,String userName,Set<String> userDateSet){
        boolean res = true;
        for (PlcUserScheduling plcUserScheduling : schedulingByUserIdInRange) {
            String s = DateUtils.convert2Str(plcUserScheduling.getSchedulingDate(), DateUtils.YMD2);
            String key = userName+s;
            if(userDateSet.contains(key)){
                res =  false;
            }
            userDateSet.add(key);
        }
        return res;
    }

    /**
     * 校验分案开关
     * @param partScheduling
     * @return boolean
     */
    public boolean checkPartScheduling(String partScheduling){
        if("N".equals(partScheduling)||"Y".equals(partScheduling)){
            return true;
        }
        return false;
    }
    /**
     * 天数限制校验
     * @param startDate
     * @param endDate
     * @param endDateType
     * @param startDateType
     * @param min
     * @param max
     * @return boolean
     */
    public boolean checkDateInRange(Date startDate, Date endDate,Integer startDateType,Integer endDateType, String min, String max){
        float daysBetween =(float) DateUtils.daysBetween(startDate, endDate);
        if(startDateType.equals(endDateType)){
            daysBetween+=0.5f;
        }
        if(startDateType.equals(0)&& endDateType.equals(1)){
            daysBetween+=1.0f;
        }
        if(!StringUtils.isBlank(min)){
            float minFloat;
            try {
                minFloat = Float.parseFloat(min);
            }catch (NumberFormatException e){
                throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_CODE,ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_MSG);
            }
            if(daysBetween<minFloat){
                log.error("超过最小天数限制：daysBetween:{},min:{}",daysBetween,minFloat);
                return false;
            }

        }
        if(!StringUtils.isBlank(max)){
            float maxFloat;
            try {
                maxFloat = Float.parseFloat(max);
            }
            catch (NumberFormatException e){
                throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_CODE,ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_MSG);
            }
            if(daysBetween>maxFloat){
                log.error("超过最大天数限制：daysBetween:{},min:{}",daysBetween,maxFloat);
                return false;
            }
        }
        return true;
    }

    /**
     * 加班check
     */
    public boolean checkApplyOvertime(List<PlcUserScheduling> plcUserSchedulings) {
        if (CollectionUtils.isEmpty(plcUserSchedulings)) {
            return true;
        }
        for (PlcUserScheduling plcUserScheduling : plcUserSchedulings) {
            checkApplyOvertimeOne(plcUserScheduling);
        }
        return true;
    }

    /**
     * 加班check
     * 1.半天休半天班
     * 2.全天休
     * 3.半天休半天加班
     * = 有休且无假期
     */
    public boolean checkApplyOvertimeOne(PlcUserScheduling plcUserScheduling) {
        if (!plcUserScheduling.haveSchedulingRest()) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_OVERTIME_STATUS_CHECK_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_OVERTIME_STATUS_CHECK_ERROR_MSG);
        }
        if (!plcUserScheduling.haveLeave()) {
            return true;
        }
        throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_OVERTIME_STATUS_CHECK_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_OVERTIME_STATUS_CHECK_ERROR_MSG);
    }

    /**
     * 请假 check
     */
    public boolean checkApplyLeave(List<PlcUserScheduling> plcUserSchedulings) {
        if (CollectionUtils.isEmpty(plcUserSchedulings)) {
            return true;
        }
        for (PlcUserScheduling plcUserScheduling : plcUserSchedulings) {
            checkApplyLeaveOne(plcUserScheduling);
        }
        return true;
    }

    /**
     * 请假 check
     * 有排班并且无加班
     */
    public boolean checkApplyLeaveOne(PlcUserScheduling plcUserScheduling) {
        if (!plcUserScheduling.haveScheduling()) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_LEAVE_STATUS_CHECK_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_LEAVE_STATUS_CHECK_ERROR_MSG);
        }
        if (!plcUserScheduling.haveOverTime()) {
            return true;
        }
        throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_LEAVE_STATUS_CHECK_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_LEAVE_STATUS_CHECK_ERROR_MSG);
    }

    /**
     * 加班取消check
     */
    public boolean checkApplyOvertimeCancel(List<PlcUserScheduling> plcUserSchedulings) {
        if (CollectionUtils.isEmpty(plcUserSchedulings)) {
            return true;
        }
        for (PlcUserScheduling plcUserScheduling : plcUserSchedulings) {
            if (!plcUserScheduling.haveOverTime()) {
                throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_OVERTIME_CANCEL_STATUS_CHECK_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_OVERTIME_CANCEL_STATUS_CHECK_ERROR_MSG);
            }
        }
        return true;
    }

    /**
     * 请假取消check
     */
    public boolean checkApplyLeaveCancel(List<PlcUserScheduling> plcUserSchedulings) {
        if (CollectionUtils.isEmpty(plcUserSchedulings)) {
            return true;
        }
        for (PlcUserScheduling plcUserScheduling : plcUserSchedulings) {
            if (!plcUserScheduling.haveLeave()) {
                throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_LEAVE_CANCEL_STATUS_CHECK_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_LEAVE_CANCEL_STATUS_CHECK_ERROR_MSG);
            }
        }
        return true;
    }

}
