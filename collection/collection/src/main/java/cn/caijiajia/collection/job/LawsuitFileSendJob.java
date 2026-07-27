package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.SupplierDpService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liuyafei
 */
@JobInfo
public class LawsuitFileSendJob extends JobExecutor {
    @Autowired
    private SupplierDpService supplierDpService;
    @Override
    public JobResult execute(String externalData) {

        supplierDpService.lawsuitFileSend(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
