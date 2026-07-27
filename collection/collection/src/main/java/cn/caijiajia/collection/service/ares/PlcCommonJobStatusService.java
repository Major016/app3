package cn.caijiajia.collection.service.ares;

import cn.caijiajia.collection.ares.domain.PlcCommonJobStatus;
import cn.caijiajia.collection.ares.mapper.PlcCommonJobStatusMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class PlcCommonJobStatusService {

    @Autowired
    private PlcCommonJobStatusMapper plcCommonJobStatusMapper;

    public PlcCommonJobStatus insert(String jobName,
                                     String businessName,
                                     String businessNo,
                                     String status){
        PlcCommonJobStatus commonJobStatus = new PlcCommonJobStatus();
        commonJobStatus.setJobName(jobName);
        commonJobStatus.setBusinessName(businessName);
        commonJobStatus.setBusinessNo(businessNo);
        commonJobStatus.setStatus(status);
        commonJobStatus.setCreatedAt(new Date());
        commonJobStatus.setUpdatedAt(new Date());
        plcCommonJobStatusMapper.insert(commonJobStatus);
        return commonJobStatus;
    }


}
