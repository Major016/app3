package cn.caijiajia.collection.service.ares;

import cn.caijiajia.collection.ares.domain.PlcCommonJobStatusChild;
import cn.caijiajia.collection.ares.domain.PlcCommonJobStatusChildExample;
import cn.caijiajia.collection.ares.mapper.PlcCommonJobStatusChildMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

@Service
public class PlcCommonJobStatusChildService {

    @Autowired
    private PlcCommonJobStatusChildMapper plcCommonJobStatusChildMapper;


    public PlcCommonJobStatusChild insertOrUpdate(String batchNo, String supNamCod, String jobName, String status){
        PlcCommonJobStatusChildExample childExample = new PlcCommonJobStatusChildExample();
        childExample.createCriteria().andBusinessNoEqualTo(batchNo).andJobNameEqualTo(jobName).andBusinessNameEqualTo(supNamCod);
        List<PlcCommonJobStatusChild> children = plcCommonJobStatusChildMapper.selectByExample(childExample);
        if (CollectionUtils.isEmpty(children)) {
            PlcCommonJobStatusChild commonJobStatusChild = new PlcCommonJobStatusChild();
            commonJobStatusChild.setJobName(jobName);
            commonJobStatusChild.setBusinessName(supNamCod);
            commonJobStatusChild.setBusinessNo(batchNo);
            commonJobStatusChild.setStatus(status);
            commonJobStatusChild.setCreatedAt(new Date());
            commonJobStatusChild.setUpdatedAt(new Date());
            plcCommonJobStatusChildMapper.insert(commonJobStatusChild);
            return commonJobStatusChild;
        }else {
            PlcCommonJobStatusChild jobStatusChild = children.get(0);
            jobStatusChild.setStatus(status);
            jobStatusChild.setUpdatedAt(new Date());
            plcCommonJobStatusChildMapper.updateByPrimaryKey(jobStatusChild);
            return jobStatusChild;
        }
    }


}
