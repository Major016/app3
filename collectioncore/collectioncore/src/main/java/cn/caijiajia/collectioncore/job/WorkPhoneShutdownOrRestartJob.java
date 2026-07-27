package cn.caijiajia.collectioncore.job;

import cn.caijiajia.collectioncore.common.resp.QueryAllMobileResponse;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.service.feign.AresFeignClient;
import cn.caijiajia.collectioncore.service.workphone.WorkPhoneService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;


/**
 * @author admin
 */
@Slf4j
@JobInfo(jobName = "workPhoneShutdownOrRestartJob")
public class WorkPhoneShutdownOrRestartJob extends JobExecutor {

    @Autowired
    private Configs configs;

    @Autowired
    private AresFeignClient aresFeignClient;

    @Autowired
    private WorkPhoneService workPhoneService;

    @Override
    public JobResult execute(String externalData) {
        try {
            if(StringUtils.isBlank(configs.getShutdownOrRestartType())){
                log.info("没有配置类型 不处理");
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }
            QueryAllMobileResponse queryAllMobileResponse;
            List<String> deviceIds;
            try {
                 queryAllMobileResponse = aresFeignClient.queryAllMobileDevice();
                 if(queryAllMobileResponse.getCode()!=200 || CollectionUtils.isEmpty(queryAllMobileResponse.getDeviceIds())){
                     log.warn("调用ares查询所有工作手机设备号为空或状态不为200");
                 }
                deviceIds=queryAllMobileResponse.getDeviceIds();
                workPhoneService.shutdownOrRestart(deviceIds,configs.getShutdownOrRestartType());
            }catch (Exception e){
                log.warn("调用ares查询所有工作手机设备号异常",e);
            }
        } catch (Exception e) {
            log.error("workPhoneShutdownOrRestartJob", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
