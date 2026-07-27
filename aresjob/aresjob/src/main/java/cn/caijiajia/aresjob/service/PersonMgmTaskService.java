package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PersonManagementTask;
import cn.caijiajia.aresjob.ares.domain.PersonManagementTaskExample;
import cn.caijiajia.aresjob.ares.domain.PersonManagementTaskExecution;
import cn.caijiajia.aresjob.ares.domain.PersonManagementTaskExecutionExample;
import cn.caijiajia.aresjob.ares.mapper.PersonManagementTaskExecutionMapper;
import cn.caijiajia.aresjob.ares.mapper.PersonManagementTaskExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PersonManagementTaskMapper;
import cn.caijiajia.aresjob.ares.mapper.PersonManagementTaskUserMapper;
import cn.caijiajia.aresjob.constant.PersonMgmTaskConstant;
import cn.caijiajia.aresjob.enums.personMgm.PersonManagementExecutionStatusEnum;
import cn.caijiajia.aresjob.enums.personMgm.PersonManagementItemGroupEnum;
import cn.caijiajia.aresjob.enums.personMgm.PersonManagementTaskStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/12
 */
@Service
@Slf4j
public class PersonMgmTaskService {
    @Resource
    private PersonManagementTaskMapper personManagementTaskMapper;
    @Resource
    private PersonManagementTaskExtMapper personManagementTaskExtMapper;
    @Resource
    private PersonManagementTaskExecutionMapper personManagementTaskExecutionMapper;
    @Resource
    private PersonManagementTaskUserMapper personManagementTaskUserMapper;

    /**
     * 更新总任务状态
     * @param taskId
     * @param status
     * @param errorMessage
     */
    public void updateStatusByTaskId(Long taskId,String status, String errorMessage){
        PersonManagementTask personManagementTask = new PersonManagementTask();
        personManagementTask.setStatus(status);
        if(Objects.nonNull(errorMessage)){
            personManagementTask.setErrorMessage(errorMessage);
        }
        PersonManagementTaskExample personManagementTaskExample = new PersonManagementTaskExample();
        personManagementTaskExample.createCriteria()
                .andIdEqualTo(taskId);
        personManagementTaskMapper.updateByExampleSelective(personManagementTask,personManagementTaskExample);
    }


    /**
     * 更新总任务状态和执行时间
     * @param taskId
     * @param status
     * @param errorMessage
     */
    public void updateStatusAndExeTimeByTaskId(Long taskId,Date exeTime,String status, String errorMessage){
        PersonManagementTask personManagementTask = new PersonManagementTask();
        personManagementTask.setStatus(status);
        personManagementTask.setExecuteTime(exeTime);
        if(Objects.nonNull(errorMessage)){
            personManagementTask.setErrorMessage(errorMessage);
        }
        PersonManagementTaskExample personManagementTaskExample = new PersonManagementTaskExample();
        personManagementTaskExample.createCriteria()
                .andIdEqualTo(taskId);
        personManagementTaskMapper.updateByExampleSelective(personManagementTask,personManagementTaskExample);
    }

    /**
     * 更新子任务任务状态
     * @param executeId
     * @param status
     * @param errorMessage
     */
    public void updateItemStatusByExecuteId(Long executeId,String status,String errorMessage){
        PersonManagementTaskExecution personManagementTaskExecution = new PersonManagementTaskExecution();
        personManagementTaskExecution.setStatus(status);
        if(Objects.nonNull(errorMessage)){
            personManagementTaskExecution.setErrorMessage(errorMessage);
        }
        PersonManagementTaskExecutionExample personManagementTaskExecutionExample = new PersonManagementTaskExecutionExample();
        personManagementTaskExecutionExample.createCriteria()
                .andIdEqualTo(executeId);
        personManagementTaskExecutionMapper.updateByExampleSelective(personManagementTaskExecution,personManagementTaskExecutionExample);
    }

    /**
     * 更新子任务任务状态和执行时间
     * @param executeId
     * @param status
     * @param errorMessage
     */
    public void updateItemStatusAndExeTimeByExecuteId(Long executeId, Date exeTime, String status, String errorMessage){
        PersonManagementTaskExecution personManagementTaskExecution = new PersonManagementTaskExecution();
        personManagementTaskExecution.setStatus(status);
        personManagementTaskExecution.setExecuteTime(exeTime);
        if(Objects.nonNull(errorMessage)){
            personManagementTaskExecution.setErrorMessage(errorMessage);
        }
        PersonManagementTaskExecutionExample personManagementTaskExecutionExample = new PersonManagementTaskExecutionExample();
        personManagementTaskExecutionExample.createCriteria()
                .andIdEqualTo(executeId);
        personManagementTaskExecutionMapper.updateByExampleSelective(personManagementTaskExecution,personManagementTaskExecutionExample);
    }
    /**
     * 根据当前子任务状态更新总任务状态
     * @param taskId
     */
    public void updateStatusByItemTask(Long taskId){
        PersonManagementTaskExecutionExample personManagementTaskExecutionExample = new PersonManagementTaskExecutionExample();
        personManagementTaskExecutionExample.createCriteria()
                .andTaskIdEqualTo(taskId);
        List<PersonManagementTaskExecution> personManagementTaskExecutions = personManagementTaskExecutionMapper.selectByExample(personManagementTaskExecutionExample);
        if (CollectionUtils.isEmpty(personManagementTaskExecutions)) {
            log.error("无执行项，taskid:{}",taskId);
            updateStatusByTaskId(taskId, PersonManagementTaskStatusEnum.FAIL.name(), PersonMgmTaskConstant.PERSON_MGM_TASK_ITEM_EXE_EMPTY_ERROR_MAG);
            return;
        }
        Map<String, List<PersonManagementTaskExecution>> executeStatusMap = personManagementTaskExecutions.stream().collect(Collectors.groupingBy(PersonManagementTaskExecution::getStatus));

        if(executeStatusMap.containsKey(PersonManagementExecutionStatusEnum.FAIL.name())){
            //根据失败类型
            List<PersonManagementTaskExecution> failTaskExecutions = executeStatusMap.get(PersonManagementExecutionStatusEnum.FAIL.name());
            Map<String, List<PersonManagementTaskExecution>> itemGroupMap = failTaskExecutions.stream().collect(Collectors.groupingBy(PersonManagementTaskExecution::getItemGroup));
            if(itemGroupMap.containsKey(PersonManagementItemGroupEnum.REPLACE.name())){
                updateStatusByTaskId(taskId, PersonManagementTaskStatusEnum.FAIL.name(), PersonMgmTaskConstant.PERSON_MGM_TASK_REPLACE_TYPE_FAIL_ERROR_MAG);
                return;
            }
            if(itemGroupMap.containsKey(PersonManagementItemGroupEnum.SCHEDULE.name())){
                updateStatusByTaskId(taskId, PersonManagementTaskStatusEnum.FAIL.name(), PersonMgmTaskConstant.PERSON_MGM_TASK_SCHEDULE_TYPE_FAIL_ERROR_MAG);
                return;
            }
            updateStatusByTaskId(taskId, PersonManagementTaskStatusEnum.FAIL.name(), PersonMgmTaskConstant.PERSON_MGM_TASK_PERSON_TYPE_FAIL_ERROR_MAG);
            return;
        }
        // 无fail 含有running
        if(executeStatusMap.containsKey(PersonManagementExecutionStatusEnum.RUNNING.name())){
            updateStatusByTaskId(taskId, PersonManagementTaskStatusEnum.RUNNING.name(), null);
            return;
        }
        // 无fail 无running 有success
        if(executeStatusMap.containsKey(PersonManagementExecutionStatusEnum.SUCCESS.name())){
               //无fail 无running 有success 有 init
            if(executeStatusMap.containsKey(PersonManagementExecutionStatusEnum.INIT.name())){
                updateStatusByTaskId(taskId, PersonManagementTaskStatusEnum.PART_DONE.name(),null);
            }else {
                //无fail 无running 有success 无 init
                updateStatusByTaskId(taskId, PersonManagementTaskStatusEnum.SUCCESS.name(),null);
            }
            return;
        }
    }

}
