package cn.caijiajia.aresjob.service.collectionengine;

import cn.caijiajia.aresjob.collectionengine.domain.BatchJobStatusExample;
import cn.caijiajia.aresjob.collectionengine.mapper.BatchJobStatusMapper;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * BatchJobStatusService
 */
@Service
@Slf4j
public class BatchJobStatusService {

    @Resource
    private BatchJobStatusMapper batchJobStatusMapper;

    /**
     * 判断job是否完成
     *
     * @param batchNo batchNo
     * @param jobType jobType
     * @return boolean
     */
    public boolean isJobDone(String batchNo, String jobType) {
        BatchJobStatusExample example = new BatchJobStatusExample();
        example.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andStatusEqualTo(CollectionJobStatusEnum.DONE.name())
                .andJobTypeEqualTo(jobType);
        return batchJobStatusMapper.countByExample(example) > 0;
    }

}
