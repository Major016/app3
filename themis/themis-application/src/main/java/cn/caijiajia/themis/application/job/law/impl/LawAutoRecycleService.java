package cn.caijiajia.themis.application.job.law.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.job.AbstractJobHandler;
import cn.caijiajia.themis.application.job.context.JobContext;
import cn.caijiajia.themis.application.service.law.LawBatchService;
import cn.caijiajia.themis.application.service.law.LawCaseInfoService;
import cn.caijiajia.themis.domain.enums.JobType;
import cn.caijiajia.themis.domain.enums.RedisLockKey;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 法诉自动回收Job
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class LawAutoRecycleService extends AbstractJobHandler<JobContext> {
    @Resource
    private LawBatchService lawBatchService;
    @Resource
    private LawCaseInfoService lawCaseInfoService;

    /**
     * 准备上下文
     *
     * @param context 上下文
     */
    @Override
    protected void prepareContext(JobContext context) {
        // 设置Job类型
        context.setJobType(JobType.LAW_AUTO_RECYCLE_JOB);
        // 设置Redis锁Key
        context.setRedisLockKey(RedisLockKey.LAW_AUTO_RECYCLE_JOB);
        // 准备批次号
        super.prepareBatchNo(context);
    }

    /**
     * 是否执行
     *
     * @param context 上下文
     * @return true:执行 false:不执行
     */
    @Override
    protected boolean isExecute(JobContext context) {
        return super.isExecuteSharding(context);
    }

    /**
     * 处理数据
     *
     * @param context 上下文
     */
    @Override
    protected void dealData(JobContext context) {
        // 成功数
        AtomicReference<Integer> successDataNum = new AtomicReference<>(0);
        // 失败数
        AtomicReference<Integer> failedDataNum = new AtomicReference<>(0);
        // 回收批次
        this.batchRecycle(context, successDataNum, failedDataNum);
        // 回收案件
        this.caseRecycle(context, successDataNum, failedDataNum);
        // 更新当前批次数据量
        context.setCurrentShardingDataNum(context.getCurrentShardingDataNum() + successDataNum.get() + failedDataNum.get());
        // 更新成功数
        context.setSuccessDataNum(context.getSuccessDataNum() + successDataNum.get());
        // 更新失败数
        context.setFailedDataNum(context.getFailedDataNum() + failedDataNum.get());
    }

    /**
     * 后置处理
     *
     * @param context 上下文
     */
    @Override
    protected void postExecute(JobContext context) {
        super.postExecuteSharding(context);
    }

    /**
     * 回收批次
     *
     * @param context        上下文
     * @param successDataNum 成功数
     * @param failedDataNum  失败数
     */
    private void batchRecycle(JobContext context, AtomicReference<Integer> successDataNum, AtomicReference<Integer> failedDataNum) {
        // 分片
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        // 获取需要回收的批次
        List<String> batchNoList = lawBatchService.getNeedRecycleBatchNo(shardingTotal, shardingItem);
        if (CollectionUtils.isNotEmpty(batchNoList)) {
            batchNoList.forEach(batchNo -> {
                try {
                    super.throwExceptionWhenInterrupt(context);
                    // 批次回收
                    lawBatchService.tryBatchAutoRecycle(batchNo);
                    successDataNum.set(successDataNum.get() + 1);
                } catch (CjjClientException e) {
                    log.warn("auto recycle warn,batchNo:{}", batchNo, e);
                    failedDataNum.set(failedDataNum.get() + 1);
                } catch (Exception e) {
                    log.error("auto recycle error,batchNo:{}", batchNo, e);
                    failedDataNum.set(failedDataNum.get() + 1);
                }
            });
        }
    }

    /**
     * 回收案件
     *
     * @param context        上下文
     * @param successDataNum 成功数
     * @param failedDataNum  失败数
     */
    private void caseRecycle(JobContext context, AtomicReference<Integer> successDataNum, AtomicReference<Integer> failedDataNum) {
        // 分片
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        // 获取需要回收的案件
        List<String> orderNoList = lawCaseInfoService.getNeedAutoRecycleOrderNo(shardingTotal, shardingItem);
        if (CollectionUtils.isNotEmpty(orderNoList)) {
            orderNoList.forEach(orderNo -> {
                try {
                    super.throwExceptionWhenInterrupt(context);
                    // 案件回收
                    lawCaseInfoService.tryCaseAutoRecycle(orderNo);
                    successDataNum.set(successDataNum.get() + 1);
                } catch (CjjClientException e) {
                    log.warn("auto recycle warn,orderNo:{}", orderNo, e);
                    failedDataNum.set(failedDataNum.get() + 1);
                } catch (Exception e) {
                    log.error("auto recycle error,orderNo:{}", orderNo, e);
                    failedDataNum.set(failedDataNum.get() + 1);
                }
            });
        }
    }

}
