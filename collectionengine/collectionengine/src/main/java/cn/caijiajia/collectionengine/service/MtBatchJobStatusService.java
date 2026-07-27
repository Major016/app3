package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.common.constant.JobStatusEnum;
import cn.caijiajia.collectionengine.domain.ares.MtBatchJobStatus;
import cn.caijiajia.collectionengine.domain.ares.MtBatchJobStatusExample;
import cn.caijiajia.collectionengine.mapper.ares.MtBatchJobStatusMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @author xiongzixuan.
 * @date 2021/5/25.
 */
@Service
@Slf4j
public class MtBatchJobStatusService {


    @Resource
    private MtBatchJobStatusMapper mtBatchJobStatusMapper;



    /**
     * 同步数据结果完成
     *
     * @param batchNo
     * @param jobType
     */
    public void insertMtBatchJobDone(String batchNo, String jobType) {
        MtBatchJobStatusExample example = new MtBatchJobStatusExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andJobTypeEqualTo(jobType);
        if (mtBatchJobStatusMapper.countByExample(example) > 0) {
            return;
        }
        MtBatchJobStatus mtBatchJobStatus = new MtBatchJobStatus();
        mtBatchJobStatus.setBatchNo(batchNo);
        mtBatchJobStatus.setJobType(jobType);
        mtBatchJobStatus.setStatus(JobStatusEnum.DONE.name());
        mtBatchJobStatus.setDay(new Date());
        mtBatchJobStatus.setCreatedAt(new Date());
        mtBatchJobStatus.setUpdatedAt(new Date());
        mtBatchJobStatusMapper.insertSelective(mtBatchJobStatus);
    }


}
