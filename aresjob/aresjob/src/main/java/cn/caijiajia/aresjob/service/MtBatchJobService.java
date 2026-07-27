package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.MtBatchJobStatusMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class MtBatchJobService {
    private final Logger logger = LoggerFactory.getLogger(MtBatchJobService.class);
    @Autowired
    private MtBatchJobStatusMapper mtBatchJobStatusMapper;

    public int getSizeByBatchNoAndJobType(String batchNo,List<String> jobTypeList){
        MtBatchJobStatusExample mtBatchJobStatusExample = new MtBatchJobStatusExample();
        mtBatchJobStatusExample.createCriteria().andBatchNoEqualTo(batchNo).andJobTypeIn(jobTypeList);
        List<MtBatchJobStatus> mtBatchJobStatusList = mtBatchJobStatusMapper.selectByExample(mtBatchJobStatusExample);
        return mtBatchJobStatusList.size();
    }

    public void UpdateMtBatchJobStatusByBatchNoAndJobType(String batchNo,String jobType){
        MtBatchJobStatus mtBatchJobStatus = new MtBatchJobStatus();
        mtBatchJobStatus.setStatus("OVER");
        MtBatchJobStatusExample mtBatchJobStatusExample = new MtBatchJobStatusExample();
        mtBatchJobStatusExample.createCriteria().andBatchNoEqualTo(batchNo).andJobTypeEqualTo(jobType);
        mtBatchJobStatusMapper.updateByExampleSelective(mtBatchJobStatus,mtBatchJobStatusExample);
    }
}
