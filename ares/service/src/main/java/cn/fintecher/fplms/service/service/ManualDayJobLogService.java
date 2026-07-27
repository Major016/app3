package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.OperatorType;
import cn.fintecher.fplms.common.enums.TaskStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.ManualDayJobLog;
import cn.fintecher.fplms.service.repository.ManualDayJobRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/27 16:25
 * @Description:
 */
@Service
public class ManualDayJobLogService {

    @Autowired
    private ManualDayJobRepository manualDayJobRepository;

    /**
     * 保存手动运行规则码日志
     * @param userModel
     * @param taskStatus
     * @param jobLog
     */
     public void saveManualDayJob(UserModel userModel,
                                  TaskStatus taskStatus,
                                  Integer ruleCodeSize,
                                  String runLog,
                                  String notRunLog,
                                  String jobLog,
                                  OperatorType operatorType){
         // 构建手动运行规则码日志
        ManualDayJobLog manualDayJobLog = new ManualDayJobLog();
        Date date = new Date();
        manualDayJobLog.setOperatorTime(date);
        manualDayJobLog.setCreatedAt(date);
        manualDayJobLog.setUpdatedAt(date);
        manualDayJobLog.setOperatorType(operatorType);
        manualDayJobLog.setOperatorRealName(userModel.getUserName());
        manualDayJobLog.setJobStatus(taskStatus);
        if (StringUtils.isNotBlank(jobLog)){
            manualDayJobLog.setJobLog(jobLog);
        }else {
            String formatLog = String.format("运行规则码：%d个,已运行规则码为：%s,未运行规则码为：%s", ruleCodeSize, runLog, notRunLog);
            manualDayJobLog.setJobLog(formatLog);
        }
        // 保存
        manualDayJobRepository.saveAndFlush(manualDayJobLog);
    }
}
