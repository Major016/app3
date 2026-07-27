package cn.caijiajia.aresjob.service.personmgm.taskexecute;

import cn.caijiajia.aresjob.ares.domain.PersonManagementTask;
import cn.caijiajia.aresjob.ares.domain.PersonManagementTaskExecution;
import cn.caijiajia.aresjob.service.personmanage.PersonInfoChangeService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description 人员信息执行项-分案系数
 * @Date 2023/6/15
 */
@Component
public class PersonInfoCaseCoefficientTaskExecute implements PersonMgmTaskItemExecute {
    @Autowired
    private PersonInfoChangeService personInfoChangeService;

    @Override
    public void run(PersonManagementTaskExecution personManagementTaskExecution, PersonManagementTask personManagementTask, List<Long> taskUsers) {
        String executeValue = personManagementTaskExecution.getExecuteValue();
        JSONObject jsonObject = JSON.parseObject(executeValue);
        BigDecimal caseCoefficient = jsonObject.getBigDecimal("value");
        for (Long taskUser : taskUsers) {
            personInfoChangeService.changeCaseCoefficient(taskUser,caseCoefficient);
        }
    }
}
