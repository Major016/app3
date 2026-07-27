package cn.caijiajia.aresplus.application.service.personmgm.fileCheck;

import cn.caijiajia.aresplus.application.repository.user.UserSchedulingRepository;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.common.ExcelErrorMsg;
import cn.caijiajia.aresplus.dto.enums.personmgm.LeaveTypeEnum;
import cn.caijiajia.aresplus.dto.enums.personmgm.ScheduleExecType;
import cn.caijiajia.aresplus.dto.enums.personmgm.ScheduleHalfDay;
import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserScheduling;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

@Component
public class LeaveApplyScheduling implements SchedulingCheck {
    @Resource
    private CommonCheck commonCheck;
    @Resource
    private UserSchedulingRepository userSchedulingRepository;

    @Override
    public List<String> checkModel(List<PersonSchedulingExcelModel> personSchedulingExcelModels, Map<String, PlcUser> userMap, List<Long> limitUserIdByDataAuth, Long configId) {
        List<String> errorMsgList = new ArrayList<>();
        JSONObject configValue = commonCheck.getItemRuleConfigDetail(configId, ScheduleExecType.SCHEDULE_LEAVE_APPLICATION.getCode());
        Set<String> userDateSet = new HashSet<>();
        for (PersonSchedulingExcelModel personSchedulingExcelModel : personSchedulingExcelModels) {
            Integer rowNum = personSchedulingExcelModel.getRowNum();
            StringBuilder sb = new StringBuilder();
            sb.append("第").append(rowNum).append("行: ");
            // 【人员1】 校验
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String firstPersonError = commonCheck.checkPerson(firstPerson, userMap, limitUserIdByDataAuth);
            if(Objects.nonNull(firstPersonError)){
                errorMsgList.add(sb.append("【人员1】").append(firstPersonError).toString());
                continue;
            }
            PlcUser firstUser = userMap.get(firstPerson);
            // 任务占用情况校验
            String taskOccupiedError = commonCheck.checkScheduleTaskOccupied(firstUser.getId());
            if(Objects.nonNull(taskOccupiedError)){
                errorMsgList.add(sb.append("【人员1】").append(taskOccupiedError).toString());
                continue;
            }
            // 【日期1】校验
            String firstSchedulingDateStr = personSchedulingExcelModel.getFirstSchedulingDate();
            if(StringUtils.isBlank(firstSchedulingDateStr)){
                errorMsgList.add(sb.append("【日期1】").append(ExcelErrorMsg.EMPTY_ERROR).toString());
                continue;
            }
            // 日期格式校验
            Date firstSchedulingDate=DateUtils.convert2Date(firstSchedulingDateStr,DateUtils.YMD2);
            if(Objects.isNull(firstSchedulingDate)){
                errorMsgList.add(sb.append("【日期1】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                continue;
            }
            // 历史日期校验
            Date timeAtStartOfDay = DateUtils.getTimeAtStartOfDay(new Date());
            if(firstSchedulingDate.before(timeAtStartOfDay)){
                errorMsgList.add(sb.append("【日期1】").append(ExcelErrorMsg.HISTORY_DATE_ERROR).toString());
                continue;
            }
            // 【上下半天1】校验
            String firstHalfDay = personSchedulingExcelModel.getFirstHalfDay();
            if(Objects.isNull(firstHalfDay)){
                errorMsgList.add(sb.append("【上下半天1】").append(ExcelErrorMsg.EMPTY_ERROR).toString());
                continue;
            }
            ScheduleHalfDay firstScheduleHalfDay = ScheduleHalfDay.findByDesc(firstHalfDay);
            if(Objects.isNull(firstScheduleHalfDay)){
                errorMsgList.add(sb.append("【上下半天1】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                continue;
            }

            // 【日期2】校验
            String secondSchedulingDateStr = personSchedulingExcelModel.getSecondSchedulingDate();
            if(StringUtils.isBlank(secondSchedulingDateStr)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.EMPTY_ERROR).toString());
                continue;
            }
            // 日期格式校验
            Date secondSchedulingDate=DateUtils.convert2Date(secondSchedulingDateStr,DateUtils.YMD2);
            if(Objects.isNull(secondSchedulingDate)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                continue;
            }
            // 历史日期校验
            if(secondSchedulingDate.before(timeAtStartOfDay)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.HISTORY_DATE_ERROR).toString());
                continue;
            }
            //开始日期不大于结束日期
            if(firstSchedulingDate.compareTo(secondSchedulingDate)>0){
                errorMsgList.add(sb.append(ExcelErrorMsg.SCHEDULE_DATE_COMPARE_ERROR1).toString());
                continue;
            }

            // 【上下半天2】校验
            String secondHalfDay = personSchedulingExcelModel.getSecondHalfDay();
            if(Objects.isNull(secondHalfDay)){
                errorMsgList.add(sb.append("【上下半天2】").append(ExcelErrorMsg.EMPTY_ERROR).toString());
                continue;
            }
            ScheduleHalfDay secondScheduleHalfDay = ScheduleHalfDay.findByDesc(secondHalfDay);
            if(Objects.isNull(secondScheduleHalfDay)){
                errorMsgList.add(sb.append("【上下半天2】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                continue;
            }
            // 开始结束日期整体校验
            if(firstSchedulingDate.compareTo(secondSchedulingDate)==0&& firstScheduleHalfDay.getCode() == 1 && secondScheduleHalfDay.getCode() == 0){
                errorMsgList.add(sb.append(ExcelErrorMsg.SCHEDULE_DATE_COMPARE_ERROR2).toString());
                continue;
            }
            //限制天数校验
            if(!commonCheck.checkDateInRange(firstSchedulingDate,secondSchedulingDate,firstScheduleHalfDay.getCode(),secondScheduleHalfDay.getCode(),configValue.getString("min"),configValue.getString("max"))){
                errorMsgList.add(sb.append(ExcelErrorMsg.LEAVE_DAYS_ERROR).toString());
                continue;
            }
            //班表存在性校验
            List<PlcUserScheduling> schedulingByUserIdInRange = userSchedulingRepository.findSchedulingByUserIdInRange(firstUser.getId(), firstSchedulingDate, secondSchedulingDate);
            int daysBetween = DateUtils.daysBetween(firstSchedulingDate, secondSchedulingDate) + 1;
            if (CollectionUtils.isEmpty(schedulingByUserIdInRange) || schedulingByUserIdInRange.size() != daysBetween) {
                errorMsgList.add(sb.append(ExcelErrorMsg.SCHEDULE_NOT_EXISTS_ERROR).toString());
                continue;
            }
            //日期占用情况校验
            if(!commonCheck.checkUserDateOccupied(schedulingByUserIdInRange,firstPerson,userDateSet)){
                errorMsgList.add(sb.append(ExcelErrorMsg.SCHEDULE_USER_DATE_REPEAT_ERROR).toString());
                continue;
            }
            //原班表进行校验 必须包含排班,但不能有加班
            try{
                commonCheck.checkApplyLeave(schedulingByUserIdInRange);
            }catch (CjjClientException e){
                errorMsgList.add(sb.append(ExcelErrorMsg.LEAVE_APPLY_ORIGIN_SCHEDULE_ERROR).toString());
                continue;
            }

            //【排班状态】校验
            String secondScheduleStatus = personSchedulingExcelModel.getSecondScheduleStatus();
            if(StringUtils.isBlank(secondScheduleStatus)){
                errorMsgList.add(sb.append("【排班状态】").append(ExcelErrorMsg.EMPTY_ERROR).toString());
                continue;
            }
            LeaveTypeEnum leaveTypeEnum = LeaveTypeEnum.findByDesc(secondScheduleStatus);
            if(Objects.isNull(leaveTypeEnum)){
                if("加班".equals(secondScheduleStatus) ){
                    errorMsgList.add(sb.append(ExcelErrorMsg.SCHEDULE_STATUS_CONTENT_ERROR).toString());
                    continue;
                }
                if(StringUtils.length(secondScheduleStatus)>10){
                    errorMsgList.add(sb.append(ExcelErrorMsg.SCHEDULE_STATUS_LENGTH_ERROR).toString());
                    continue;
                }
            }
            // 【是否参与分案】校验
            String secondPartScheduling = personSchedulingExcelModel.getSecondPartScheduling();
            if(StringUtils.isBlank(secondPartScheduling)){
                errorMsgList.add(sb.append("【是否参与分案】").append(ExcelErrorMsg.EMPTY_ERROR).toString());
                continue;
            }
            if(!commonCheck.checkPartScheduling(secondPartScheduling)){
                errorMsgList.add(sb.append("【是否参与分案】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                continue;
            }

        }
        return errorMsgList;
    }


}
