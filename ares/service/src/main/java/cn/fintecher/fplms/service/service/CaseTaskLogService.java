package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.TaskStatus;
import cn.fintecher.fplms.common.enums.TaskType;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.domain.TaskLog;


import cn.fintecher.fplms.service.model.response.TaskLogResponse;
import cn.fintecher.fplms.service.repository.CaseTaskLogRepository;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Case task log service.
 *
 * @Description 分案任务日志
 * @Date 2020 /11/19 13:29
 */
@Service
public class CaseTaskLogService {

    @Autowired
    private CaseTaskLogRepository caseTaskLogRepository;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * Find all task log page.
     *
     * @param booleanBuilder the boolean builder
     * @param pageable       the pageable
     * @return the page
     */
    public  Page<TaskLogResponse> findAllTaskLog(BooleanBuilder booleanBuilder, Pageable pageable){
        Page<TaskLog> taskLogs = caseTaskLogRepository.findAll(booleanBuilder, pageable);
        Type listType = new TypeToken<List<TaskLogResponse>>() {
        }.getType();
        List<TaskLogResponse> taskLogResponses = modelMapper.map(taskLogs.getContent(), listType);
        return new PageImpl<>(taskLogResponses, taskLogs.getPageable(), taskLogs.getTotalElements());
    }


    /**
     * Insert task log task log.
     *
     * @param taskType the task type
     * @return the task log
     */
    public TaskLog insertTaskLog(TaskType taskType){
        TaskLog taskLog = new TaskLog();
        taskLog.setCreatedAt(new Date());
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(taskType);
        taskLog.setTaskStatus(TaskStatus.RUNNING);
        return caseTaskLogRepository.save(taskLog);
    }

    /**
     * Insert task log by rule code task log.
     *
     * @param taskType the task type
     * @param ruleCode the rule code
     * @return the task log
     */
    public TaskLog insertTaskLogByRuleCode(TaskType taskType,String ruleCode,String batchNo){
        TaskLog taskLog = new TaskLog();
        taskLog.setCreatedAt(new Date());
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(taskType);
        taskLog.setRuleCodes(ruleCode);
        taskLog.setTaskStatus(TaskStatus.RUNNING);
        taskLog.setBatchNo(batchNo);
        return caseTaskLogRepository.save(taskLog);
    }

    /**
     * Update task log.
     *
     * @param taskLogId   the task log id
     * @param caseCount   the case count
     * @param handleCount the handle count
     */
    public void updateTaskLog(Long taskLogId,Integer caseCount,Integer handleCount){
        caseTaskLogRepository.updateTaskIncrement(caseCount,handleCount,taskLogId);
    }

    /**
     * Find case task log string.
     *
     * @return the string
     */
    public String findCaseTaskLog(){
        return caseTaskLogRepository.findTaskLog();
    }

    /**
     * Update task log status.
     *
     * @param taskLogId  the task log id
     * @param taskStatus the task status
     * @param failReason the fail reason
     */
    public void updateTaskLogStatus(Long taskLogId,TaskStatus taskStatus,String failReason){
        caseTaskLogRepository.updateTaskLogStatus(taskLogId,taskStatus.toString(),failReason);
    }

    /**
     * Update task log status and rule codes.
     *
     * @param taskLogId  the task log id
     * @param taskStatus the task status
     * @param failReason the fail reason
     * @param ruleCodes  the rule codes
     */
    public void updateTaskLogStatusAndRuleCodes(Long taskLogId,TaskStatus taskStatus,String failReason, String ruleCodes){
        caseTaskLogRepository.updateTaskLogStatusAndRuleCodes(taskLogId,taskStatus.toString(),failReason, ruleCodes);
    }

    /**
     * Insert task log for try task log.
     *
     * @param taskType  the task type
     * @param ruleCodes the rule codes
     * @param userModel the user model
     * @return the task log
     */
    public TaskLog insertTaskLogForTry(TaskType taskType, List<String> ruleCodes, UserModel userModel){
        TaskLog taskLog = new TaskLog();
        taskLog.setCreatedAt(new Date());
        taskLog.setCaseCount(0);
        taskLog.setHandleCount(0);
        taskLog.setTaskType(taskType);
        taskLog.setTaskStatus(TaskStatus.RUNNING);
        taskLog.setCreatedId(userModel.getUserId());
        taskLog.setCreatedRealName(userModel.getRealName());
        taskLog.setRuleCodes(JSONObject.toJSONString(ruleCodes));
        if (Objects.equals(taskType,TaskType.TRY_TO_RUN)){
            taskLog.setBatchNo("TEST_"+ DateUtil.format(new Date(),"yyyyMMddHHmmss"));
        }
        return caseTaskLogRepository.save(taskLog);
    }

    /**
     * 更新催收资源数量和已分案件数量
     *
     * @param taskLogId   the task log id
     * @param caseCount   the case count
     * @param handleCount the handle count
     */
    public void updated(Long taskLogId,Integer caseCount,Integer handleCount){
        caseTaskLogRepository.updateTask(caseCount,handleCount,taskLogId);
    }
}
