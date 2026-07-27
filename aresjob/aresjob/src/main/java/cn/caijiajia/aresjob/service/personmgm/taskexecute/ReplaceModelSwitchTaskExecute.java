package cn.caijiajia.aresjob.service.personmgm.taskexecute;

import cn.caijiajia.aresjob.ares.domain.PersonManagementTask;
import cn.caijiajia.aresjob.ares.domain.PersonManagementTaskExecution;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.aresjob.service.personmanage.PersonInfoChangeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description 递补人规则-模块继承
 * @Date 2023/6/15
 */
@Component
public class ReplaceModelSwitchTaskExecute implements PersonMgmTaskItemExecute {
    @Autowired
    private PersonInfoChangeService personInfoChangeService;

    @Override
    public void run(PersonManagementTaskExecution personManagementTaskExecution, PersonManagementTask personManagementTask, List<Long> taskUsers) {
        Long replaceUserId = personManagementTask.getReplaceUserId();
        if(checkReplaceUser(replaceUserId,taskUsers)){
            personInfoChangeService.moduleReplace(taskUsers.get(0),replaceUserId);
        }
    }
}
