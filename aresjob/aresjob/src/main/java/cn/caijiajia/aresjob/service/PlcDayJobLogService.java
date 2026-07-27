package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcDayJobLog;
import cn.caijiajia.aresjob.ares.mapper.PlcDayJobLogMapper;
import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
@Service
public class PlcDayJobLogService {

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private PlcDayJobLogMapper plcDayJobLogMapper;

    public void insertPlcDayJobLog(Date begin,CollectionContext context,int caseResultInfoIds){
        Date date = new Date();
        PlcDayJobLog dayJobLog = new PlcDayJobLog();
        dayJobLog.setBatchNo(context.getBatchNo());
        dayJobLog.setJobName(context.getCollectionJobEnum().TENANT_CASE_INFO_JOB.toString());
        dayJobLog.setBeginTime(begin);
        dayJobLog.setCreatedAt(date);
        dayJobLog.setEndTime(date);
        dayJobLog.setRunJobStatus("0");
        dayJobLog.setUpdatedAt(date);
        dayJobLog.setRunDuration(LocalDateUtils.getTime(String.valueOf((date.getTime() - begin.getTime()) / 1000)));
        Long caseResultInfoErrorCount = redisTemplate.opsForValue().increment("caseInfoImportJobCount"+"errCount"+context.getBatchNo(), 0);
        Long increment = redisTemplate.opsForValue().increment("caseInfoImportJobCount" + "updateCount" + context.getBatchNo(), 0);
        String log ="新增成功案件数量："+(caseResultInfoIds-caseResultInfoErrorCount-increment)+",更新成功案件数量："+increment+",失败数量："+caseResultInfoErrorCount;
        dayJobLog.setRunJobLog(log);
        plcDayJobLogMapper.insert(dayJobLog);
    }

    public void saveAllotCaseJobLog(String batchNo, Date beginDate, String formatLog) {
        PlcDayJobLog dayJobLog = new PlcDayJobLog();
        Date now = new Date();
        dayJobLog.setBatchNo(batchNo);
        dayJobLog.setJobName(CollectionJobEnum.CASE_DISTRIBUTE_JOB.name());
        dayJobLog.setBeginTime(beginDate);
        dayJobLog.setEndTime(now);
        dayJobLog.setRunJobStatus("0");
        dayJobLog.setCreatedAt(beginDate);
        dayJobLog.setUpdatedAt(now);
        dayJobLog.setRunDuration(LocalDateUtils.getTime(String.valueOf((now.getTime() - beginDate.getTime()) / 1000)));
        dayJobLog.setRunJobLog(formatLog);
        plcDayJobLogMapper.insert(dayJobLog);
    }

    /**
     * 保存日作业日志
     * @param begin      开始时间
     * @param batchNo     作业批次号
     * @param jobName     作业名称
     * @param log     日志
     */
    public void insertPlcDayJobLog(Date begin,String batchNo, String jobName, String log){
        Date date = new Date();
        PlcDayJobLog dayJobLog = new PlcDayJobLog();
        dayJobLog.setBatchNo(batchNo);
        dayJobLog.setJobName(jobName);
        dayJobLog.setBeginTime(begin);
        dayJobLog.setCreatedAt(date);
        dayJobLog.setEndTime(date);
        dayJobLog.setRunJobStatus("0");
        dayJobLog.setUpdatedAt(date);
        dayJobLog.setRunDuration(LocalDateUtils.getTime(String.valueOf((date.getTime() - begin.getTime()) / 1000)));
        dayJobLog.setRunJobLog(log);
        plcDayJobLogMapper.insert(dayJobLog);
    }

}
