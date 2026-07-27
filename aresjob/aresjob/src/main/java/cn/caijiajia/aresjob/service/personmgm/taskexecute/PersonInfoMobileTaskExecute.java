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
 * @Description 人员信息执行项-手机账号移除
 * @Date 2023/6/15
 */
@Component
public class PersonInfoMobileTaskExecute implements PersonMgmTaskItemExecute {
    @Autowired
    private PersonInfoChangeService personInfoChangeService;

    @Override
    public void run(PersonManagementTaskExecution personManagementTaskExecution, PersonManagementTask personManagementTask, List<Long> taskUsers) {
        for (Long taskUser : taskUsers) {
            personInfoChangeService.mobileRemove(taskUser, UserModel.getSystemUser());
        }

    }
}
