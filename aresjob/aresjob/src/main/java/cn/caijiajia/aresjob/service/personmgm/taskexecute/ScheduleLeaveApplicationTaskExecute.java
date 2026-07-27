package cn.caijiajia.aresjob.service.personmgm.taskexecute;

import cn.caijiajia.aresjob.ares.domain.PersonManagementTask;
import cn.caijiajia.aresjob.ares.domain.PersonManagementTaskExecution;
import cn.caijiajia.aresjob.service.personmanage.ScheduleChangeService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.util.List;

import static cn.caijiajia.aresjob.enums.ErrorResponseConstant.PERSON_EXEC_SCHEDULE_DATE_ERROR_CODE;
import static cn.caijiajia.aresjob.enums.ErrorResponseConstant.PERSON_EXEC_SCHEDULE_DATE_ERROR_MSG;

/**
 * @Author dengyuanshuai
 * @Description 请假申请
 * @Date 2023/6/16
 */
@Component
public class ScheduleLeaveApplicationTaskExecute  implements PersonMgmTaskItemExecute {
    @Autowired
    private ScheduleChangeService scheduleChangeService;

    @Override
    public void run(PersonManagementTaskExecution personManagementTaskExecution, PersonManagementTask personManagementTask, List<Long> taskUsers) {
        String executeValue = personManagementTaskExecution.getExecuteValue();
        JSONObject jsonObject = JSON.parseObject(executeValue);
        Long userId = jsonObject.getLong("userId");
        String startDate = jsonObject.getString("startDate");
        Integer startDateType = jsonObject.getInteger("startDateType");
        String endDate = jsonObject.getString("endDate");
        Integer endDateType = jsonObject.getInteger("endDateType");
        String partScheduling = jsonObject.getString("partScheduling");
        String leaveType = jsonObject.getString("leaveType");
        String remake = jsonObject.getString("remake");
        try {
            scheduleChangeService.scheduleLeaveApplication(userId,startDate,startDateType,endDate,endDateType,partScheduling,leaveType,remake);
        }catch (ParseException e){
            throw new CjjClientException(PERSON_EXEC_SCHEDULE_DATE_ERROR_CODE,PERSON_EXEC_SCHEDULE_DATE_ERROR_MSG);
        }

    }
}
