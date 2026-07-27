package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoRecordExtendMapper;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@JobInfo
@Slf4j
public class CaseInfoRecordExtClearJob extends JobExecutor {
    @Autowired
    private PlcCaseInfoRecordExtendMapper plcCaseInfoRecordExtendMapper;


    @Override
    public JobResult execute(String externalData) {
        List<Long> idList =  plcCaseInfoRecordExtendMapper.findByShiftOut();
        if (CollectionUtils.isNotEmpty(idList)) {
            try {
                plcCaseInfoRecordExtendMapper.deleteByIdList(idList);
            }catch (Exception e){
                log.error("批量删除plcCaseInfoRecordExtend异常", e);
            }
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
