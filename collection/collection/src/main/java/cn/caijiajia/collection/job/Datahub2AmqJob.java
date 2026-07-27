package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.datahub.DataBatchService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Slf4j
@JobInfo(jobName = "datahub2AmqJob")
@Service
public class Datahub2AmqJob extends JobExecutor {
    @Autowired
    private DataBatchService dataBatchService;

    @Override
    public JobResult execute(String s) {
        Date date = null;
        if (StringUtils.isNotBlank(s)) {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMdd");
            try {
                date = simpleDateFormat.parse(s);
            } catch (ParseException e) {
                log.error("传参错误", e);
                throw new CjjServerException(e);
            }
        }
        dataBatchService.runV2(date);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
