package cn.caijiajia.aresjob.service;


import cn.caijiajia.aresjob.ares.domain.PlcCommonJobStatusChild;
import cn.caijiajia.aresjob.ares.domain.PlcCommonJobStatusChildExample;
import cn.caijiajia.aresjob.ares.mapper.PlcCommonJobStatusChildMapper;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class PlcCommonJobStatusChildService {

    @Autowired
    private PlcCommonJobStatusChildMapper plcCommonJobStatusChildMapper;


    int initCommonJobStatusChild(String jobName, String businessNo, Date createdAt){
        PlcCommonJobStatusChild commonJobStatusChild = new PlcCommonJobStatusChild();
        commonJobStatusChild.setJobName(jobName);
        commonJobStatusChild.setBusinessNo(businessNo);
        commonJobStatusChild.setStatus(CollectionJobStatusEnum.RUN_ING.name());
        commonJobStatusChild.setCreatedAt(createdAt);
        commonJobStatusChild.setShardingItem("0");
        return plcCommonJobStatusChildMapper.insertSelective(commonJobStatusChild);
    }


    public void updateDoneCommonJobStatus(Long id, Long completeCount) {
        PlcCommonJobStatusChildExample commonJobStatusChildExample = new PlcCommonJobStatusChildExample();
        commonJobStatusChildExample.createCriteria().andIdEqualTo(id);
        PlcCommonJobStatusChild plcCommonJobStatusChild = new PlcCommonJobStatusChild();
        plcCommonJobStatusChild.setCompleteCount(completeCount);
        plcCommonJobStatusChild.setCompleteTime(new Date());
        plcCommonJobStatusChild.setStatus(CollectionJobStatusEnum.DONE.name());
        plcCommonJobStatusChildMapper.updateByExampleSelective(plcCommonJobStatusChild, commonJobStatusChildExample);
    }

    public PlcCommonJobStatusChild getCommonJobStatus(String batchNo, String jobName) {
        PlcCommonJobStatusChildExample commonJobStatusExample = new PlcCommonJobStatusChildExample();
        commonJobStatusExample.createCriteria()
                .andJobNameEqualTo(jobName)
                .andBusinessNoEqualTo(batchNo);
        commonJobStatusExample.setOrderByClause(" created_at desc limit 1");
        List<PlcCommonJobStatusChild> plcCommonJobStatuses = plcCommonJobStatusChildMapper.selectByExample(commonJobStatusExample);
        return CollectionUtils.isNotEmpty(plcCommonJobStatuses) ? plcCommonJobStatuses.get(0) : null;
    }
}
