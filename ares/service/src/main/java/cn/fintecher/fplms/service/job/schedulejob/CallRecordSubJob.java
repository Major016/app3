package cn.fintecher.fplms.service.job.schedulejob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.entity.domain.PlcCallRecordSub;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.*;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Slf4j
@JobInfo
@Service
public class CallRecordSubJob extends JobExecutor {
    private static final Logger logger = LoggerFactory.getLogger(CallRecordSubJob.class);

    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Autowired
    private PlcCallRecordSubRepository plcCallRecordSubRepository;

    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        log.info("CallRecordSubJob begin");
        try {
            detailJob();
        }catch (Exception e){
            log.info("CallRecordSubJob Exception"+e.getMessage());
        }
        log.info("CallRecordSubJob end");
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    public void detailJob(){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        int hour = ObjectUtil.isEmpty(configs.getAresCallRecordSubTime()) ? -3 : configs.getAresCallRecordSubTime();
        List<PlcCallRecordSub> lists = plcCallRecordSubRepository.findByTime(sdf.format(DateUtil.offsetHour(new Date(),hour)));
        lists.removeIf(plcCallRecordSub -> {
            if(ObjectUtil.isNotEmpty(plcCallRecordSub.getCallId())){
                return  true;
            }else {
                return  false;
            }
        });
        for (PlcCallRecordSub sub:lists){
            PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByConnId(sub.getConnId());
            sub.setCallId(plcCallRecord.getCallId());
            sub.setUpdatedAt(new Date());
            plcCallRecordSubRepository.save(sub);
        }
    }
}
