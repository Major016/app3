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
 * @Description 多人换班
 * @Date 2023/6/16
 */
@Component
public class ScheduleMultipleShiftTaskExecute implements PersonMgmTaskItemExecute {
    @Autowired
    private ScheduleChangeService scheduleChangeService;

    @Override
    public void run(PersonManagementTaskExecution personManagementTaskExecution, PersonManagementTask personManagementTask, List<Long> taskUsers) {
        String executeValue = personManagementTaskExecution.getExecuteValue();
        JSONObject jsonObject = JSON.parseObject(executeValue);
        Long userId1 = jsonObject.getLong("userId1");
        Long userId2 = jsonObject.getLong("userId2");
        String schedulingDate1 = jsonObject.getString("schedulingDate1");
        String schedulingDate2 = jsonObject.getString("schedulingDate2");
        try {
            scheduleChangeService.scheduleMultipleShift(userId1,schedulingDate1,userId2,schedulingDate2);
        }catch (ParseException e){
            throw new CjjClientException(PERSON_EXEC_SCHEDULE_DATE_ERROR_CODE,PERSON_EXEC_SCHEDULE_DATE_ERROR_MSG);
        }

    }
}
