package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.AifDpService;
import cn.caijiajia.collection.service.SupplierConnectRateService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 获取供应商连接率Job
 * @author qiumingli3368
 * @date 2024/6/26 16:08
 */
@JobInfo
@Service
public class SupplierConnectRateJob extends JobExecutor {

    @Resource
    private SupplierConnectRateService supplierConnectRateService;

    /**
     * 执行任务
     * @param externalData 外部数据
     * @return
     */
    @Override
    public JobResult execute(String externalData) {

        supplierConnectRateService.execute();

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
