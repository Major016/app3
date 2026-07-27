package cn.caijiajia.aresplus.application.service.personmgm.fileCheck;

import cn.caijiajia.aresplus.application.repository.user.UserSchedulingRepository;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.common.ExcelErrorMsg;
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
public class OverTimeCancelScheduling implements SchedulingCheck{
    @Resource
    private CommonCheck commonCheck;
    @Resource
    private UserSchedulingRepository userSchedulingRepository;

    @Override
    public List<String> checkModel(List<PersonSchedulingExcelModel> personSchedulingExcelModels, Map<String, PlcUser> userMap, List<Long> limitUserIdByDataAuth, Long configId) {
        List<String> errorMsgList = new ArrayList<>();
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
            // 人员1任务占用情况校验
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
            // 日期1日期格式校验
            Date firstSchedulingDate= DateUtils.convert2Date(firstSchedulingDateStr,DateUtils.YMD2);
            if(Objects.isNull(firstSchedulingDate)){
                errorMsgList.add(sb.append("【日期1】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                continue;
            }
            // 日期1历史日期校验
            Date timeAtStartOfDay = DateUtils.getTimeAtStartOfDay(new Date());
            if(firstSchedulingDate.before(timeAtStartOfDay)){
                errorMsgList.add(sb.append("【日期1】").append(ExcelErrorMsg.HISTORY_DATE_ERROR).toString());
                continue;
            }


            // 【日期2】校验
            String secondSchedulingDateStr = personSchedulingExcelModel.getSecondSchedulingDate();
            if(StringUtils.isBlank(secondSchedulingDateStr)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.EMPTY_ERROR).toString());
                continue;
            }
            // 日期2日期格式校验
            Date secondSchedulingDate=DateUtils.convert2Date(secondSchedulingDateStr,DateUtils.YMD2);
            if(Objects.isNull(secondSchedulingDate)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                continue;
            }
            // 日期2历史日期校验
            if(secondSchedulingDate.before(timeAtStartOfDay)){
                errorMsgList.add(sb.append("【日期2】").append(ExcelErrorMsg.HISTORY_DATE_ERROR).toString());
                continue;
            }
            //开始日期不大于结束日期
            if(firstSchedulingDate.compareTo(secondSchedulingDate)>0){
                errorMsgList.add(sb.append(ExcelErrorMsg.SCHEDULE_DATE_COMPARE_ERROR1).toString());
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
            //原班表进行校验 含有”其他-加班“状态
            try{
                commonCheck.checkApplyOvertimeCancel(schedulingByUserIdInRange);
            }catch (CjjClientException e){
                errorMsgList.add(sb.append(ExcelErrorMsg.OVERTIME_CANCEL_ORIGIN_SCHEDULE_ERROR).toString());
                continue;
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
