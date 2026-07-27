package cn.caijiajia.themis.job.asset;

import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.themis.application.job.asset.impl.AssetCaseInfoImportService;
import cn.caijiajia.themis.application.job.context.DpOssContext;
import cn.caijiajia.themis.application.utils.JobUtil;
import cn.caijiajia.themis.domain.enums.DpResultTableId;

import javax.annotation.Resource;

/**
 * 法诉案件信息导入Job
 *
 * @author shijianpeng
 */
@JobInfo
public class AssetCaseInfoImportJob extends JobExecutor {
    @Resource
    private AssetCaseInfoImportService assetCaseInfoImportService;

    @Override
    public JobResult execute(String externalData) {
        // 执行
        return this.execute(JobUtil.assembleSingleSharding(), externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        // 执行
        DpOssContext context = JobUtil.assembleDpOssContext(shardingContext, externalData);
        context.setTableId(DpResultTableId.ASSET_ALL.getCode());
        assetCaseInfoImportService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
