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
 * @Description 人员信息执行项-是否管理员
 * @Date 2023/6/15
 */
@Component
public class PersonInfoAdminTaskExecute implements PersonMgmTaskItemExecute{
    @Autowired
    private PersonInfoChangeService personInfoChangeService;
    @Override
    public void run(PersonManagementTaskExecution personManagementTaskExecution, PersonManagementTask personManagementTask, List<Long> taskUsers) {
        String executeValue = personManagementTaskExecution.getExecuteValue();
        JSONObject jsonObject = JSON.parseObject(executeValue);
        String value = jsonObject.getString("value");
        int isAdmin=0;
        if("OPEN".equals(value)){
            isAdmin=1;
        }
        for (Long taskUser : taskUsers) {
            personInfoChangeService.changeAdmin(taskUser,isAdmin);
        }
    }
}
