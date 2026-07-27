package cn.caijiajia.collectionengine.service;


import cn.caijiajia.collectionengine.common.constant.JobStatusEnum;
import cn.caijiajia.collectionengine.common.constant.JobTypeEnum;
import cn.caijiajia.collectionengine.domain.ares.PlcBatchJobStatus;
import cn.caijiajia.collectionengine.mapper.ares.PlcBatchJobStatusMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

@Service
@Slf4j
public class PlcBatchJobStatusService {

    @Resource
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;

    /**
     * ares出催job是否完成
     * @param batchNo
     * @return
     */
    public boolean isJobDone(String batchNo,String jobType){
        Condition<PlcBatchJobStatus> condition = new Condition<>(PlcBatchJobStatus.class);
        condition.and().andEqual(PlcBatchJobStatus::getBatchNo, batchNo).
                andEqual(PlcBatchJobStatus::getJobType, jobType).
                andEqual(PlcBatchJobStatus::getStatus, JobStatusEnum.DONE.name());
        return plcBatchJobStatusMapper.countByCondition(condition)>0;
    }

    /**
     * 根据创建时间判断job是否完成
     * @param date
     * @param jobType
     * @return
     */
    public boolean isJobDone(Date date, String jobType){
        Condition<PlcBatchJobStatus> condition = new Condition<>(PlcBatchJobStatus.class);
        condition.and().andGreaterThanEqual(PlcBatchJobStatus::getCreatedAt, date).
                andEqual(PlcBatchJobStatus::getJobType, jobType).
                andEqual(PlcBatchJobStatus::getStatus, JobStatusEnum.DONE.name());
        return plcBatchJobStatusMapper.countByCondition(condition)>0;
    }
}
