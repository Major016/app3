package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.managentment.DayJobLog;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.job.caseinit.ResourceClearConstant;
import cn.fintecher.fplms.service.repository.DayJobLogRepository;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/25 16:23
 * @Description:
 */
@Slf4j
@Service
public class DayJobLogService {

    @Autowired
    private DayJobLogRepository dayJobLogRepository;

    /**
     * 新增日批-分案日志
     *
     * @param batchNo
     * @param beginDate
     */
    public void saveAllotCaseJobLog(String batchNo, Date beginDate, String formatLog) {
        DayJobLog dayJobLog = new DayJobLog();
        Date now = new Date();
        dayJobLog.setBatchNo(batchNo);
        dayJobLog.setJobName(DayBatchImportConstant.CASE_DISTRIBUTE_JOB);
        dayJobLog.setBeginTime(beginDate);
        dayJobLog.setEndTime(now);
        dayJobLog.setRunJobStatus("0");
        dayJobLog.setCreatedAt(beginDate);
        dayJobLog.setUpdatedAt(now);
        dayJobLog.setRunDuration(LocalDateUtils.getTime(String.valueOf((now.getTime() - beginDate.getTime()) / 1000)));
        dayJobLog.setRunJobLog(formatLog);
        dayJobLogRepository.saveAndFlush(dayJobLog);
    }

    /**
     * 记录跑批详情
     */
    public DayJobLog saveJobLog(DayJobLog dayJobLog) {
        Date date = new Date();
        if (null == dayJobLog.getId()) {
            dayJobLog = new DayJobLog();
            dayJobLog.setCreatedAt(date);
            dayJobLog.setJobName(DayBatchImportConstant.DAY_CLEAR_JOB);
            dayJobLog.setBeginTime(date);
        } else {
            dayJobLog.setEndTime(date);
            dayJobLog.setRunDuration(LocalDateUtils.getTime(String.valueOf((date.getTime() - dayJobLog.getBeginTime().getTime()) / 1000)));
        }
        dayJobLog.setRunJobStatus("0");
        Map<String, Long[]> resourceMap = ResourceClearConstant.resourceMap;
        Gson gson = new Gson();
        dayJobLog.setRunJobLog(gson.toJson(resourceMap));
        dayJobLog.setUpdatedAt(date);
        dayJobLogRepository.saveAndFlush(dayJobLog);
        return dayJobLog;
    }
}
