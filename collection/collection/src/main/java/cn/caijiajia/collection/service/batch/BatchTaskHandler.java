package cn.caijiajia.collection.service.batch;

import cn.caijiajia.collection.common.constant.JobStatus;
import cn.caijiajia.collection.configuration.BatchDataConfContext;
import cn.caijiajia.collection.domain.BatchJobStatus;
import cn.caijiajia.collection.domain.BatchJobStatusExample;
import cn.caijiajia.collection.mapper.BatchJobStatusMapper;
import cn.caijiajia.collection.util.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;


public abstract class BatchTaskHandler {

    @Autowired
    BatchJobStatusMapper batchJobStatusMapper;

    public static final  String BATCH_JOB_PREFIX = "BATCH_DATA_";

    /**
     * job执行幂等判断
     * @param batchType
     * @return
     */
    /**
     * job执行幂等判断
     * @return
     */
    public boolean effitive(BatchDataConfContext batchDataConfContext){
        BatchJobStatusExample example = new BatchJobStatusExample();
        Date current = DateUtils.currentDay();
        if(StringUtils.isNotBlank(batchDataConfContext.getDay())){
            current = DateUtils.parseDateTime(batchDataConfContext.getDay(),"yyyy-MM-dd");
        }
        example.createCriteria()
                .andJobTypeEqualTo(BATCH_JOB_PREFIX+batchDataConfContext.getBatchType())
                .andStatusEqualTo(JobStatus.DONE.toString())
                .andDateEqualTo(current);
        return batchJobStatusMapper.countByExample(example) == 0;
    }

    boolean checkDataReady(BatchDataConfContext batchDataConfContext){
        return false;
    }

    /**
     * 任务执行后置处理
     */
    void afterProcess(BatchDataConfContext batchDataConfContext){
        Date current = DateUtils.currentDay();
        if(StringUtils.isNotBlank(batchDataConfContext.getDay())){
            current = DateUtils.parseDateTime(batchDataConfContext.getDay(),"yyyy-MM-dd");
        }
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setJobType(BATCH_JOB_PREFIX+ batchDataConfContext.getBatchType());
        batchJobStatus.setStatus(JobStatus.DONE.toString());
        batchJobStatus.setDate(current);
        batchJobStatusMapper.insertSelective(batchJobStatus);
    }


    protected Object execute(BatchDataConfContext batchDataConfContext){
        return batchDataConfContext;
    };
}
