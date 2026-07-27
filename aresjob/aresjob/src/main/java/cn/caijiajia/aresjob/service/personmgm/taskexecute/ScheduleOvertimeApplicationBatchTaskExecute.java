package cn.caijiajia.aresjob.service.personmgm.taskexecute;

import cn.caijiajia.aresjob.ares.domain.PersonManagementTask;
import cn.caijiajia.aresjob.ares.domain.PersonManagementTaskExecution;
import cn.caijiajia.aresjob.enums.personMgm.ItemTaskEnum;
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
 * @Description 批量加班申请
 * @Date 2023/6/16
 */
@Component
public class ScheduleOvertimeApplicationBatchTaskExecute implements PersonMgmTaskItemExecute {
    @Autowired
    private ScheduleChangeService scheduleChangeService;

    @Override
    public void run(PersonManagementTaskExecution personManagementTaskExecution, PersonManagementTask personManagementTask, List<Long> taskUsers) {
        String executeValue = personManagementTaskExecution.getExecuteValue();
        JSONObject jsonObject = JSON.parseObject(executeValue);
        try {
            scheduleChangeService.scheduleOvertimeApplicationBatch(jsonObject, ItemTaskEnum.SCHEDULE_OVERTIME_APPLICATION_BATCH.name());
        }catch (ParseException e){
            throw new CjjClientException(PERSON_EXEC_SCHEDULE_DATE_ERROR_CODE,PERSON_EXEC_SCHEDULE_DATE_ERROR_MSG);
        }

    }
}

