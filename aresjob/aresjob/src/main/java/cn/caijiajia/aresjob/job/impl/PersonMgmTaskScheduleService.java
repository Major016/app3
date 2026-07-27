package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.constant.PersonMgmTaskConstant;
import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.enums.personMgm.ItemTaskEnum;
import cn.caijiajia.aresjob.enums.personMgm.PersonManagementExecutionStatusEnum;
import cn.caijiajia.aresjob.enums.personMgm.PersonManagementRuleConfigTypeEnum;
import cn.caijiajia.aresjob.enums.personMgm.PersonManagementTaskStatusEnum;
import cn.caijiajia.aresjob.repository.UserRepository;
import cn.caijiajia.aresjob.service.PersonMgmTaskService;
import cn.caijiajia.aresjob.service.personmgm.taskexecute.PersonMgmTaskItemExecute;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/12
 */
@Service
@Slf4j
public class PersonMgmTaskScheduleService implements ApplicationContextAware {
    private ApplicationContext applicationContext;
    @Autowired
    private PersonMgmTaskService personMgmTaskService;
    @Resource
    private PersonManagementTaskMapper personManagementTaskMapper;
    @Resource
    private PersonManagementTaskExtMapper personManagementTaskExtMapper;
    @Resource
    private PersonManagementTaskExecutionMapper personManagementTaskExecutionMapper;
    @Resource
    private PersonManagementTaskUserMapper personManagementTaskUserMapper;
    @Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private UserRepository userRepository;

    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;

    public void run(ShardingContext shardingContext) {
        log.info("【PersonMgmTaskScheduleService】开始人员管理自动化调度 ，当前分片:{}", shardingContext.getShardingItem());
        List<PersonManagementTask> needExecuteTasks = getNeedExecuteTasks(shardingContext);
        if (CollectionUtils.isEmpty(needExecuteTasks)) {
            log.info("【PersonMgmTaskScheduleService】无可执行的调度任务 ，当前分片:{}", shardingContext.getShardingItem());
            return;
        }
        for (PersonManagementTask needExecuteTask : needExecuteTasks) {
            Long taskId = needExecuteTask.getId();
            try {
                log.info("【PersonMgmTaskScheduleService】执行task开始,taskId:{}", taskId);
                //变更人存在性校验
                List<Long> taskUserIds = getTaskPrimaryUsers(needExecuteTask);
                if (Objects.nonNull(needExecuteTask.getReplaceUserId())) {
                    taskUserIds.add(needExecuteTask.getReplaceUserId());
                }
                List<PlcUser> allUsers = userRepository.findByUserIdList(taskUserIds);
                if(CollectionUtils.isEmpty(allUsers) || allUsers.size()!=taskUserIds.size()){
                    personMgmTaskService.updateStatusAndExeTimeByTaskId(taskId,new Date(), PersonManagementTaskStatusEnum.FAIL.name(), PersonMgmTaskConstant.PERSON_MGM_TASK_USER_NOT_EXIST_ERROR_MSG);
                    log.error("【PersonMgmTaskScheduleService】被调整人员在系统中不存在");
                    continue;
                }
                //离职状态校验
                if (!checkIFUserOnJob(allUsers)) {
                    personMgmTaskService.updateStatusAndExeTimeByTaskId(taskId,new Date(), PersonManagementTaskStatusEnum.FAIL.name(), PersonMgmTaskConstant.PERSON_MGM_TASK_USER_DIMISSION_ERROR_MSG);
                    log.error("【PersonMgmTaskScheduleService】被调整人员目前处于离职状态");
                    continue;
                }
                runTask(needExecuteTask);
                //根据当前子任务状态更新总任务状态
                personMgmTaskService.updateStatusByItemTask(taskId);
                log.info("【PersonMgmTaskScheduleService】执行task结束,taskId:{}", taskId);
            } catch (Exception e) {
                log.error("【PersonMgmTaskScheduleService】执行task异常，taskId:{} Exception: {} ", taskId, e.getMessage());
            }
        }
        log.info("【PersonMgmTaskScheduleService】人员管理自动化调度执行结束 ，当前分片:{}", shardingContext.getShardingItem());
    }

    public void runTask(PersonManagementTask personManagementTask) {
        Long taskId = personManagementTask.getId();
        //查询可执行的子任务
        List<PersonManagementTaskExecution> runnableTaskItems = getRunnableTaskItems(personManagementTask);
        if (CollectionUtils.isEmpty(runnableTaskItems)) {
            log.info("【PersonMgmTaskScheduleService】runTask 无可执行的子任务taskid:{}", taskId);
            return;
        }
        // 总任务变更为running
        personMgmTaskService.updateStatusAndExeTimeByTaskId(taskId, new Date(), PersonManagementTaskStatusEnum.RUNNING.name(), null);
        List<Long> taskUsers = getTaskPrimaryUsers(personManagementTask);
        Map<Integer, List<PersonManagementTaskExecution>> priorityMap = runnableTaskItems.stream().collect(Collectors.groupingBy(PersonManagementTaskExecution::getPriority));
        // 按优先级排序，越小越先执行
        List<Integer> priorityList = priorityMap.keySet().stream().sorted().collect(Collectors.toList());
        for (Integer priority : priorityList) {
            List<PersonManagementTaskExecution> personManagementTaskExecutions = priorityMap.get(priority);
            log.info("【PersonMgmTaskScheduleService】runTask 开始执行taskid:{},priority：{}的执行项", taskId, priority);
            CountDownLatch countDownLatch = new CountDownLatch(personManagementTaskExecutions.size());
            AtomicBoolean priorityStatus = new AtomicBoolean(true);
            for (PersonManagementTaskExecution personManagementTaskExecution : personManagementTaskExecutions) {
                Long executionId = personManagementTaskExecution.getId();
                threadPoolTaskExecutor.execute(() -> {
                    try {
                        log.info("【PersonMgmTaskScheduleService】runTask 执行项开始执行taskid:{}, executionId:{}, priority：{}", taskId, executionId, priority);
                        runItemTask(personManagementTask, personManagementTaskExecution, taskUsers);
                        log.info("【PersonMgmTaskScheduleService】runTask 执行项执行完成 taskid:{},executionId:{}, priority：{}", taskId, executionId, priority);
                    } catch (Exception e) {
                        log.error("【PersonMgmTaskScheduleService】runTask 执行项执行异常taskid:{}, executionId:{},priority：{} ", taskId, executionId, priority, e);
                        priorityStatus.set(false);
                        if (e instanceof CjjClientException) {
                            personMgmTaskService.updateItemStatusByExecuteId(executionId, PersonManagementExecutionStatusEnum.FAIL.name(), e.getMessage());
                        } else {
                            personMgmTaskService.updateItemStatusByExecuteId(executionId, PersonManagementExecutionStatusEnum.FAIL.name(), PersonMgmTaskConstant.PERSON_MGM_TASK_ITEM_EXE_UNKNOWN_ERROR_MAG);
                        }
                    } finally {
                        countDownLatch.countDown();
                    }
                });
            }
            //等待所有同优先级的itemTask处理完成
            try {
                countDownLatch.await();
            } catch (InterruptedException e) {
                log.error(e.getMessage());
            }
            log.info("【PersonMgmTaskScheduleService】runTask 执行完成taskid:{}, priority：{}的执行项", taskId, priority);
            //有失败的 后面的不再执行
            if (!priorityStatus.get()) {
                break;
            }
        }
    }

    public void runItemTask(PersonManagementTask personManagementTask, PersonManagementTaskExecution personManagementTaskExecution, List<Long> taskUsers) {
        Long executionId = personManagementTaskExecution.getId();
        personMgmTaskService.updateItemStatusAndExeTimeByExecuteId(executionId, new Date(), PersonManagementExecutionStatusEnum.RUNNING.name(), null);
        String taskExecuteBeanByCode = ItemTaskEnum.findTaskExecuteBeanByCode(personManagementTaskExecution.getItemCode());
        PersonMgmTaskItemExecute personMgmTaskItemExecute = (PersonMgmTaskItemExecute) applicationContext.getBean(taskExecuteBeanByCode);
        personMgmTaskItemExecute.run(personManagementTaskExecution, personManagementTask, taskUsers);
        personMgmTaskService.updateItemStatusByExecuteId(executionId, PersonManagementExecutionStatusEnum.SUCCESS.name(), null);
    }

    public List<PersonManagementTask> getNeedExecuteTasks(ShardingContext shardingContext) {
        Integer shardingItem = shardingContext.getShardingItem();
        Integer shardingTotal = shardingContext.getShardingTotal();
        List<PersonManagementTask> executeTasks = new ArrayList<>();
        List<PersonManagementTask> needExecuteTasks = personManagementTaskExtMapper.findNeedExecuteTasksSharding(shardingTotal, shardingItem);
        if (CollectionUtils.isEmpty(needExecuteTasks)) {
            return executeTasks;
        }
        for (PersonManagementTask needExecuteTask : needExecuteTasks) {
            String status = needExecuteTask.getStatus();
            String ruleConfigType = needExecuteTask.getRuleConfigType();
            Date effectiveTime = needExecuteTask.getEffectiveTime();
            Date bpmApprovalTime = needExecuteTask.getBpmApprovalTime();
            //排班任务和部分执行任务可执行
            if (PersonManagementRuleConfigTypeEnum.SCHEDULE.name().equals(ruleConfigType) || PersonManagementTaskStatusEnum.PART_DONE.name().equals(status)) {
                executeTasks.add(needExecuteTask);
            }
            if (Objects.isNull(bpmApprovalTime) || Objects.isNull(effectiveTime)) {
                continue;
            }
            // 生效时间>系统时间 等待
            if (effectiveTime.after(new Date())) {
                continue;
            }
            // 审批时间<=生效时间 可以执行
            if (bpmApprovalTime.compareTo(effectiveTime)<=0) {
                executeTasks.add(needExecuteTask);
            }
        }
        return executeTasks;
    }


    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    public List<Long> getTaskPrimaryUsers(PersonManagementTask needExecuteTask) {
        PersonManagementTaskUserExample personManagementTaskUserExample = new PersonManagementTaskUserExample();
        personManagementTaskUserExample.createCriteria()
                .andTaskIdEqualTo(needExecuteTask.getId());
        List<PersonManagementTaskUser> personManagementTaskUsers = personManagementTaskUserMapper.selectByExample(personManagementTaskUserExample);
        List<Long> collect = personManagementTaskUsers.stream().map(item -> item.getUserId()).collect(Collectors.toList());
        return collect;
    }

    public boolean checkIFUserOnJob(List<PlcUser> allUsers) {
        if (CollectionUtils.isEmpty(allUsers)) {
            return true;
        }
        for (PlcUser plcUser : allUsers) {
            if ("DIMISSION".equals(plcUser.getUserStatus())) {
                return false;
            }
        }
        return true;
    }

    public List<PersonManagementTaskExecution> getRunnableTaskItems(PersonManagementTask personManagementTask) {
        Long taskId = personManagementTask.getId();
        PersonManagementTaskExecutionExample personManagementTaskExecutionExample = new PersonManagementTaskExecutionExample();
        personManagementTaskExecutionExample.createCriteria()
                .andTaskIdEqualTo(taskId)
                .andStatusEqualTo(PersonManagementExecutionStatusEnum.INIT.name());
        List<PersonManagementTaskExecution> personManagementTaskExecutions = personManagementTaskExecutionMapper.selectByExampleWithBLOBs(personManagementTaskExecutionExample);
        List<PersonManagementTaskExecution> personManagementTaskExecutionRunnable = personManagementTaskExecutions.stream().filter(item -> {
            if (item.getItemCode().equals(ItemTaskEnum.PERSON_INFO_CASE_ADJUST.name())) {
                return checkCaseAdjustRunnable(personManagementTask);
            }
            return true;

        }).collect(Collectors.toList());
        return personManagementTaskExecutionRunnable;
    }

    /**
     * 判断次日案件均撒是否可执行
     * 主任务的「任务执行状态」 in (“初始化”,“部分执行”)
     * 当前系统日期为主任务「生效时间」的次日
     * 主链路批次全部成功完成
     */
    public boolean checkCaseAdjustRunnable(PersonManagementTask personManagementTask) {
        Date effectiveTime = personManagementTask.getEffectiveTime();
        String status = personManagementTask.getStatus();
        if (Objects.isNull(effectiveTime)) {
            log.error("checkCaseAdjustRunnable 生效时间为空");
            return false;
        }
        // 主任务的「任务执行状态」 =  “部分执行”
        if (!PersonManagementTaskStatusEnum.PART_DONE.name().equals(status) && !PersonManagementTaskStatusEnum.INIT.name().equals(status)) {
            log.error("checkCaseAdjustRunnable 主任务的状态非PART_DONE非INIT");
            return false;
        }
        // 主链路批次全部成功完成
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        PlcBatchJobStatusExample parentExample = new PlcBatchJobStatusExample();
        parentExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(CollectionJobEnum.UPDATE_RULE_CODE.name())
                .andTenantCodeEqualTo("shuhe");
        List<PlcBatchJobStatus> parentStatusList = plcBatchJobStatusMapper.selectByExample(parentExample);
        if (CollectionUtils.isEmpty(parentStatusList)) {
            log.error("checkCaseAdjustRunnable UPDATE_RULE_CODE未完成");
            return false;
        }
        // 案件调整的执行时间为主任务「生效时间」的次日
        String yesterDayStr = DateUtil.convert2Str(DateUtil.getYesterDay(new Date()), DateUtil.YMD2);
        String effectiveTimeStr = DateUtil.convert2Str(effectiveTime, DateUtil.YMD2);
        if (!yesterDayStr.equals(effectiveTimeStr)) {
            log.error("checkCaseAdjustRunnable 当前时间不是生效时间的次日");
            return false;
        }
        return true;
    }

}
