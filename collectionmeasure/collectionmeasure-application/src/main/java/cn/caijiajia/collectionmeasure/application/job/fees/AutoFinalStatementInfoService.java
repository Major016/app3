package cn.caijiajia.collectionmeasure.application.job.fees;

import cn.caijiajia.collectionmeasure.application.job.AbstractJobHandler;
import cn.caijiajia.collectionmeasure.application.job.context.impl.CountNumContext;
import cn.caijiajia.collectionmeasure.application.service.fees.FeeFinalStatementInfoService;
import cn.caijiajia.collectionmeasure.application.service.fees.StatementAccountService;
import cn.caijiajia.collectionmeasure.domain.enums.JobType;
import cn.caijiajia.collectionmeasure.domain.enums.RedisLockKey;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeFinalStatementInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeStatementAccountInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 自动生成结算单
 */
@Slf4j
@Service
public class AutoFinalStatementInfoService extends AbstractJobHandler<CountNumContext> {

    @Resource
    private StatementAccountService statementAccountService;
    @Resource
    private FeeFinalStatementInfoService feeFinalStatementInfoService;

    @Override
    protected void prepareContext(CountNumContext context) {
        context.setJobType(JobType.FINAL_STATEMENT_INFO_JOB);
        context.setRedisLockKey(RedisLockKey.FINAL_STATEMENT_INFO_JOB);
        // 成功、失败记数字
        context.setSuccessAtomicNum(new AtomicInteger());
        context.setFailedAtomicNum(new AtomicInteger());
        super.prepareBatchNo(context);
    }

    @Override
    protected boolean isExecute(CountNumContext context) {
        return super.isExecuteSharding(context);
    }

    @Override
    protected void dealData(CountNumContext context) {
        // 分片获取数据 再加上bizScene条件
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        //判断是否是分片任务
        List<FeeStatementAccountInfo> feeStatementAccountInfos = statementAccountService.shardingFeeStatementAccountInfo(shardingTotal, shardingItem);
        if(CollectionUtils.isEmpty(feeStatementAccountInfos)){
            log.info("FinalStatementInfoJob：分片任务，没有数据");
            return;
        }
        int sccNum = 0, failNum = 0, count;
        // 处理数据 ，对账单数据每个月数据很小，已经分片处理的情况下，不用再分批处理
        for (FeeStatementAccountInfo info : feeStatementAccountInfos) {
            try {
                FeeFinalStatementInfo finalStatementInfo = feeFinalStatementInfoService.buildFinalStatementInfo(info);
                count = feeFinalStatementInfoService.insertFinalStatementInfo(finalStatementInfo, info.getId());
                sccNum += count;
            } catch (Exception e) {
                log.error("FinalStatementInfoJob：分片任务，处理数据失败，info：{}", JSONObject.toJSONString(info), e);
                failNum += 1;
            }
        }
        context.setSuccessDataNum(sccNum);
        context.setFailedDataNum(failNum);
    }

    @Override
    protected void postExecute(CountNumContext context) {
        String parentJobType = context.getJobType().getCode();
        super.postExecuteSharding(context, parentJobType);
    }
}
