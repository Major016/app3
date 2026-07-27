package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.SupplierDpService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;
@JobInfo
public class LawsuitOssSendJob extends JobExecutor {
    @Autowired
    private SupplierDpService supplierDpService;
    @Override
    public JobResult execute(String externalData) {

        supplierDpService.lawsuitOssSend();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
