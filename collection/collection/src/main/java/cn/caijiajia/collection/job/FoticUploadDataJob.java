package cn.caijiajia.collection.job;

import cn.caijiajia.collection.bo.FoticUploadParam;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.service.foticUpload.SelectOrderProcess;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.loanutil.pipeline.PipelineTaskFactory;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@JobInfo
public class FoticUploadDataJob extends JobExecutor {

    @Autowired
    private SelectOrderProcess selectOrderProcess;
    @Autowired
    private PipelineTaskFactory pipelineTaskFactory;
    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        Integer batchNo = Integer.parseInt(externalData);
        Date beginDate = DateUtils.getExecuteDate(configs.getFoticUploadConfig().getString("beginDate"));
        Date endDate = DateUtils.getExecuteDate(configs.getFoticUploadConfig().getString("endDate"));
        Integer exceedCount = configs.getFoticUploadConfig().getInteger("exceedCount");
        Integer rateNum = configs.getFoticUploadConfig().getInteger("rateNum");
        FoticUploadParam param = FoticUploadParam.builder().batchNo(batchNo).startDate(beginDate).endDate(endDate).exceedCount(exceedCount).rateNum(rateNum).build();
        String serial = "fotic_upload_data_" + configs.getFoticUploadConfig().getString("endDate") + "_" + batchNo;
        pipelineTaskFactory.restoreOrNewPipelineTask(serial, "fotic_upload_data", selectOrderProcess, param).run();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
