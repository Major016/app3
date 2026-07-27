package cn.caijiajia.themis.job.law;

import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.themis.application.job.context.DpOssContext;
import cn.caijiajia.themis.application.job.law.impl.LawEvidenceInfoImportService;
import cn.caijiajia.themis.application.utils.JobUtil;
import cn.caijiajia.themis.domain.enums.DpResultTableId;

import javax.annotation.Resource;

/**
 * 法诉证据信息导入Job
 *
 * @author shijianpeng
 */
@JobInfo
public class LawEvidenceInfoImportJob extends JobExecutor {
    @Resource
    private LawEvidenceInfoImportService lawEvidenceInfoImportService;

    @Override
    public JobResult execute(String externalData) {
        return this.execute(JobUtil.assembleSingleSharding(), externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        DpOssContext context = JobUtil.assembleDpOssContext(shardingContext, externalData);
        context.setTableId(DpResultTableId.LAW_ALL.getCode());
        lawEvidenceInfoImportService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
