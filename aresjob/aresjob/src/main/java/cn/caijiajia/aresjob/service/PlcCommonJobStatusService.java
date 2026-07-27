package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCommonJobStatus;
import cn.caijiajia.aresjob.ares.domain.PlcCommonJobStatusExample;
import cn.caijiajia.aresjob.ares.mapper.PlcCommonJobStatusMapper;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class PlcCommonJobStatusService {


    @Autowired
    private PlcCommonJobStatusMapper plcCommonJobStatusMapper;



    public int initCommonJobStatus(String jobName, String businessNo){
        PlcCommonJobStatus plcCommonJobStatus = new PlcCommonJobStatus();
        plcCommonJobStatus.setJobName(jobName);
        plcCommonJobStatus.setBusinessNo(businessNo);
        plcCommonJobStatus.setCompleteCount(0l);
        plcCommonJobStatus.setStatus(CollectionJobStatusEnum.RUN_ING.name());
        return plcCommonJobStatusMapper.insertSelective(plcCommonJobStatus);
    }

    public int updateDoneCommonJobStatus(String jobName, String businessNo, Long completeCount){
        PlcCommonJobStatusExample commonJobStatusExample = new PlcCommonJobStatusExample();
        commonJobStatusExample.createCriteria().andJobNameEqualTo(jobName).andBusinessNoEqualTo(businessNo);

        PlcCommonJobStatus plcCommonJobStatus = new PlcCommonJobStatus();
        plcCommonJobStatus.setCompleteCount(completeCount);
        plcCommonJobStatus.setCompleteTime(new Date());
        plcCommonJobStatus.setStatus(CollectionJobStatusEnum.DONE.name());

        return plcCommonJobStatusMapper.updateByExampleSelective(plcCommonJobStatus, commonJobStatusExample);
    }


    public int updateCommonStatus(String jobName, String businessNo, String status){
        PlcCommonJobStatusExample commonJobStatusExample = new PlcCommonJobStatusExample();
        commonJobStatusExample.createCriteria().andJobNameEqualTo(jobName).andBusinessNoEqualTo(businessNo);
        PlcCommonJobStatus plcCommonJobStatus = new PlcCommonJobStatus();
        plcCommonJobStatus.setStatus(status);
        return plcCommonJobStatusMapper.updateByExampleSelective(plcCommonJobStatus, commonJobStatusExample);
    }


    public PlcCommonJobStatus getCommonJobStatus(String batchNo, String jobName) {
        PlcCommonJobStatusExample commonJobStatusExample = new PlcCommonJobStatusExample();
        commonJobStatusExample.createCriteria()
                .andJobNameEqualTo(jobName)
                .andBusinessNoEqualTo(batchNo);
        commonJobStatusExample.setOrderByClause("order created_at limit 1");
        List<PlcCommonJobStatus> plcCommonJobStatuses = plcCommonJobStatusMapper.selectByExample(commonJobStatusExample);
        return plcCommonJobStatuses.get(0);
    }

    public void updateDoneCommonJob(String jobName, String batchNo, Long completeCount) {
        plcCommonJobStatusMapper.updateDoneCommonJob(jobName, batchNo, CollectionJobStatusEnum.DONE.name(), completeCount);
    }
}
