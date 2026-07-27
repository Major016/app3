package cn.caijiajia.themis.job.asset;

import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.themis.application.job.asset.impl.AssetRepayInfoImportService;
import cn.caijiajia.themis.application.job.context.DpOssContext;
import cn.caijiajia.themis.application.utils.JobUtil;
import cn.caijiajia.themis.domain.enums.DpResultTableId;

import javax.annotation.Resource;

/**
 * 资处还款信息导入Job
 *
 * @author qiumingli3368
 */
@JobInfo
public class AssetRepayInfoImportJob extends JobExecutor {
    @Resource
    private AssetRepayInfoImportService assetRepayInfoImportService;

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
        assetRepayInfoImportService.runSingleJob(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
