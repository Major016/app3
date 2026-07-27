package cn.caijiajia.collectioncore.job;

import cn.caijiajia.collectioncore.domain.enums.TenantEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.service.workphone.WorkPhoneVoiceFileService;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author gufeng
 * @version 1.0
 * @date 2021/9/23 22:21
 */

@Slf4j
@JobInfo(jobName = "aoChuangRecordDownLoadJob")
public class AoChuangRecordFileDownLoadJob extends JobExecutor {

    @Autowired
    private WorkPhoneCallRecordMapper workPhoneCallRecordMapper;

    @Autowired
    private WorkPhoneVoiceFileService workPhoneVoiceFileService;

    @Override
    public JobResult execute(String externalData) {
        try {
            AoChuangRecordFileDownLoadJobContext aochuangRecordDownLoadJobContext = new AoChuangRecordFileDownLoadJobContext();
            if (StringUtils.isNotEmpty(externalData)) {
                aochuangRecordDownLoadJobContext = JSON.parseObject(externalData, AoChuangRecordFileDownLoadJobContext.class);
                if (TenantEnum.TENANT_DX.getCode().equals(aochuangRecordDownLoadJobContext.getTenant())) {
                    ParameterThreadLocal.setTenantCode(TenantEnum.TENANT_DX.getCode());
                }
            }
            Date beginTime = null;
            Date endTime = null;
            if (Objects.isNull(aochuangRecordDownLoadJobContext.getBeginTime())) {
                beginTime = DateUtil.dateAdd(new Date(), -1);
                aochuangRecordDownLoadJobContext.setBeginTime(beginTime);
            }
            if (Objects.isNull(aochuangRecordDownLoadJobContext.getEndTime())) {
                endTime = new Date();
                aochuangRecordDownLoadJobContext.setEndTime(endTime);
            }

            List<WorkPhoneCallRecord> callRecordList = workPhoneCallRecordMapper.selectDownloadFileRecord(aochuangRecordDownLoadJobContext.getBeginTime(), aochuangRecordDownLoadJobContext.getEndTime());
            if (CollectionUtil.isNotEmpty(callRecordList)) {
                callRecordList.forEach(item -> workPhoneVoiceFileService.upLoadSoundRecord(item));
            }
        } catch (Exception e) {
            log.error("aoChuangRecordDownLoadJob错误", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
