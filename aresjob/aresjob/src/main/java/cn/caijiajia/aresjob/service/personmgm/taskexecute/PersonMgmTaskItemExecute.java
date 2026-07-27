package cn.caijiajia.aresjob.service.personmgm.taskexecute;

import cn.caijiajia.aresjob.ares.domain.PersonManagementTask;
import cn.caijiajia.aresjob.ares.domain.PersonManagementTaskExecution;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;

import static cn.caijiajia.aresjob.enums.ErrorResponseConstant.*;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/14
 */
public interface PersonMgmTaskItemExecute {
    /**
     * 执行项执行方法
     * @param personManagementTaskExecution
     * @return
     */
    void run(PersonManagementTaskExecution personManagementTaskExecution, PersonManagementTask personManagementTask, List<Long> taskUsers);

    /**
     * 递补执行项user个数检查
     * @param replaceUserId
     * @param primaryUserIds
     * @return boolean
     */
    default boolean checkReplaceUser(Long replaceUserId,List<Long> primaryUserIds){
        if(Objects.isNull(replaceUserId)){
            throw new CjjClientException(PERSON_MGM_TASK_CREATE_REPLACEUSERS_ERROR_CODE,PERSON_MGM_TASK_CREATE_REPLACEUSERS_ERROR_MSG);
        }
        if(CollectionUtils.isEmpty(primaryUserIds) || primaryUserIds.size()>1){
            throw new CjjClientException(PERSON_MGM_TASK_CREATE_PRIMARYUSERS_COUNT_ERROR_CODE,PERSON_MGM_TASK_CREATE_PRIMARYUSERS_COUNT_ERROR_MSG);
        }
        if(replaceUserId.equals(primaryUserIds.get(0))){
            throw new CjjClientException(PERSON_MGM_TASK_CREATE_PRIMARYUSERS_EQUALS_REPLACE_ERROR_CODE,PERSON_MGM_TASK_CREATE_PRIMARYUSERS_EQUALS_REPLACE_ERROR_MSG);
        }
        return true;
    }

}
