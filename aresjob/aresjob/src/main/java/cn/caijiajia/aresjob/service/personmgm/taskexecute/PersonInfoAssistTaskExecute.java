package cn.caijiajia.aresjob.service.personmgm.taskexecute;

import cn.caijiajia.aresjob.ares.domain.PersonManagementTask;
import cn.caijiajia.aresjob.ares.domain.PersonManagementTaskExecution;
import cn.caijiajia.aresjob.service.personmanage.PersonInfoChangeService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description 人员信息执行项-座席辅助类型
 * @Date 2023/6/15
 */
@Component
public class PersonInfoAssistTaskExecute implements PersonMgmTaskItemExecute {
    @Autowired
    private PersonInfoChangeService personInfoChangeService;

    @Override
    public void run(PersonManagementTaskExecution personManagementTaskExecution, PersonManagementTask personManagementTask, List<Long> taskUsers) {
        String executeValue = personManagementTaskExecution.getExecuteValue();
        JSONObject jsonObject = JSON.parseObject(executeValue);
        String callAssistType = jsonObject.getString("value");
        for (Long taskUser : taskUsers) {
            personInfoChangeService.changeAssist(taskUser,callAssistType);
        }
    }
}
