package cn.caijiajia.collection.service.batch;

import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.common.constant.JobStatus;
import cn.caijiajia.collection.common.constant.JobTypes;
import cn.caijiajia.collection.domain.BatchJobStatus;
import cn.caijiajia.collection.domain.BatchJobStatusExample;
import cn.caijiajia.collection.domain.BatchJobStatusKey;
import cn.caijiajia.collection.mapper.BatchJobStatusMapper;
import cn.caijiajia.collection.mapper.DbDateMapper;
import com.github.pagehelper.PageHelper;
import org.joda.time.DateTime;
import org.joda.time.Minutes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class BatchJobStatusService {

    @Autowired
    private BatchJobStatusMapper batchJobStatusMapper;

    @Autowired
    private DbDateMapper dbDateMapper;

    @Autowired
    private Configs configs;

    public BatchJobStatus getBatchJobStatus(Date cutDate, JobTypes type) {
        BatchJobStatusKey key = new BatchJobStatusKey(cutDate, type.toString());
        BatchJobStatus batchJobStatus = batchJobStatusMapper.selectByPrimaryKey(key);
        if (batchJobStatus == null) {
            batchJobStatus = new BatchJobStatus();
            batchJobStatus.setDate(cutDate);
            batchJobStatus.setStatus(JobStatus.CREATED.toString());
            batchJobStatus.setLastStartAt(dbDateMapper.getDate());
            batchJobStatus.setJobType(type.toString());
            batchJobStatus.setMaxNo("0");
            batchJobStatusMapper.insertSelective(batchJobStatus);
        }
        return batchJobStatus;
    }

    public void updateJob(Date today, Integer newMaxNo, JobTypes jobTypes) {
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setDate(today);
        batchJobStatus.setJobType(jobTypes.toString());
        batchJobStatus.setMaxNo(String.valueOf(newMaxNo));
        batchJobStatus.setLastStartAt(dbDateMapper.getDate());
        batchJobStatusMapper.updateByPrimaryKeySelective(batchJobStatus);
    }


    public void updateJob(Date today, Integer newMaxNo, JobTypes jobTypes, JobStatus jobStatus) {
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setDate(today);
        batchJobStatus.setJobType(jobTypes.toString());
        batchJobStatus.setMaxNo(String.valueOf(newMaxNo));
        batchJobStatus.setStatus(jobStatus.toString());
        batchJobStatus.setLastStartAt(dbDateMapper.getDate());
        batchJobStatusMapper.updateByPrimaryKeySelective(batchJobStatus);
    }


    public void updateCalculateMax(String dataKeyNo, JobTypes jobTypes, Date today) {
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setDate(today);
        batchJobStatus.setJobType(jobTypes.toString());
        batchJobStatus.setMaxNo(dataKeyNo);
        batchJobStatusMapper.updateByPrimaryKeySelective(batchJobStatus);
    }

    public void updateStatus(JobStatus status, Date today, JobTypes type,int count) {
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setDate(today);
        batchJobStatus.setJobType(type.toString());
        batchJobStatus.setStatus(status.toString());
        batchJobStatus.setBatchSum(count);
        batchJobStatusMapper.updateByPrimaryKeySelective(batchJobStatus);
    }

    public boolean canStart(BatchJobStatus batchJobStatus) {
        return !isRunning(batchJobStatus) && !batchJobStatus.getStatus().equals(JobStatus.DONE.toString());
    }

    private boolean isRunning(BatchJobStatus batchJobStatus) {
        if (batchJobStatus.getStatus().equals(JobStatus.RUNNING)) {
            int minutes = Minutes.minutesBetween(new DateTime(batchJobStatus.getLastStartAt()),
                    new DateTime(dbDateMapper.getDate())).getMinutes();
            //TODO 重试时间要按job分，走default方式
            if (minutes < configs.getBatchRunningMaxMinutes()) {
                return true;
            }
        }
        return false;
    }

    public Date getLatestDoneDate(JobTypes jobTypes) {
        BatchJobStatusExample example = new BatchJobStatusExample();
        example.createCriteria()
                .andJobTypeEqualTo(jobTypes.toString())
                .andStatusEqualTo(JobStatus.DONE.toString());
        example.setOrderByClause("date DESC");
        PageHelper.offsetPage(0, 1);
        List<BatchJobStatus> jobStatuses = batchJobStatusMapper.selectByExample(example);
        if (jobStatuses.size() == 0) {
            return null;
        } else {
            return jobStatuses.get(0).getDate();
        }
    }
}
