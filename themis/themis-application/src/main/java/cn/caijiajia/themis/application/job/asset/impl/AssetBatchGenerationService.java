package cn.caijiajia.themis.application.job.asset.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.job.AbstractJobHandler;
import cn.caijiajia.themis.application.job.context.BatchGenerationContext;
import cn.caijiajia.themis.application.manager.asset.AssetCaseInfoManager;
import cn.caijiajia.themis.application.service.asset.AssetCaseImportCommonService;
import cn.caijiajia.themis.application.service.asset.AssetSftpPushService;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.AssetBatchStatus;
import cn.caijiajia.themis.domain.enums.AssetCaseStatus;
import cn.caijiajia.themis.domain.enums.JobType;
import cn.caijiajia.themis.domain.enums.RedisLockKey;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetBatchInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetBatchInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 资处案件批次生成Job
 *
 * @author qiumingli3368
 */
@Slf4j
@Service
public class AssetBatchGenerationService extends AbstractJobHandler<BatchGenerationContext> {
    @Resource
    private AssetCaseInfoDAO assetCaseInfoDAO;
    @Resource
    private AssetBatchInfoDAO assetBatchInfoDAO;
    @Resource
    private AssetCaseInfoManager assetCaseInfoManager;
    @Resource
    private AssetSftpPushService assetSftpPushService;
    @Resource
    private AssetCaseImportCommonService assetCaseImportCommonService;
    @Resource
    private Configs configs;

    /**
     * 资处案件批次生成前置条件
     * @param context context
     */
    @Override
    protected void prepareContext(BatchGenerationContext context) {
        context.setJobType(JobType.ASSET_BATCH_GENERATION_JOB);
        context.setRedisLockKey(RedisLockKey.ASSET_BATCH_GENERATION_JOB);
        super.prepareBatchNo(context);
    }

    /**
     * 资处案件批次生成前置条件
     * @param context context
     * @return boolean
     */
    @Override
    protected boolean isExecute(BatchGenerationContext context) {
        // 依赖Job是否完成
        boolean isJobDone = this.isJobDone(context.getBatchNo(), JobType.ASSET_CASE_INFO_IMPORT_JOB.getCode());
        if (!isJobDone) {
            return false;
        }
        isJobDone = this.isJobDone(context.getBatchNo(), JobType.ASSET_REPAY_INFO_IMPORT_JOB.getCode());
        if (!isJobDone) {
            return false;
        }
        isJobDone = this.isJobDone(context.getBatchNo(), JobType.ASSET_EVIDENCE_INFO_IMPORT_JOB.getCode());
        if (!isJobDone) {
            return false;
        }
        return super.isExecuteCommon(context);
    }

    /**
     * 资处案件批次生成
     * @param context context
     */
    @Override
    protected void dealData(BatchGenerationContext context) {
        log.info("AssetBatchGenerationService.dealData,context:{}", context);
        // 成功数
        AtomicReference<Integer> successDataNum = new AtomicReference<>(0);
        // 失败数
        AtomicReference<Integer> failedDataNum = new AtomicReference<>(0);
        //先获取特批次
        List<String> specialBatchNos = configs.getThemisAssetSpecialBatchNo();
        Set<String> allBatchNos = assetCaseImportCommonService.getTodayDpBatchNo();
        //遍历所有批次号
        for(String batchNo : allBatchNos){
            //获取批次信息
            AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectBatchByDpBatchNo(batchNo);
            // 存在批次&已出让
            if (assetBatchInfo != null && AssetBatchStatus.SOLD.getCode().equals(assetBatchInfo.getBatchStatus())) {
                // 尝试补推未推送的证据材料
                assetSftpPushService.tryBatchSftpPushSupplementEvidence(assetBatchInfo);
            }
            // 尝试生成或更新批次
            String batchStatusCode = specialBatchNos.contains(batchNo) ? AssetBatchStatus.PACKET.getCode() : AssetBatchStatus.WAIT_PACKET.getCode();
            List<String> caseStatusList = null;
            // 批次不存在就生成批次
            if(Objects.isNull(assetBatchInfo)){
                caseStatusList = Collections.singletonList(AssetCaseStatus.INIT.getCode());
                batchStatusCode = null;
            } else {
                String batchStatus = assetBatchInfo.getBatchStatus();
                // 待封包
                if(AssetBatchStatus.WAIT_PACKET.getCode().equals(batchStatus)){
                    //待封包的要获取init和待封包两个状态的案件
                    caseStatusList = Lists.newArrayList(AssetCaseStatus.INIT.getCode(), AssetCaseStatus.WAIT_PACKET.getCode());
                }
                //新逻辑，还需要把已封包的取出来 只取已封包的案件，重新计算
                if(AssetBatchStatus.PACKET.getCode().equals(batchStatus)){
                    //已封包的要获取已封包和待封包两个状态的案件
                    caseStatusList = Lists.newArrayList(AssetCaseStatus.PACKET.getCode());
                    batchStatusCode = AssetBatchStatus.PACKET.getCode();
                }
            }
            // 案件状态为空就跳过
            if(CollectionUtils.isEmpty(caseStatusList)){
                log.info("AssetBatchGenerationService.dealData,batchNo:{},caseStatusList is empty", batchNo);
                continue;
            }
            //获取该批次下的案件信息
            AssetCaseInfo assetCaseInfo = assetCaseInfoDAO.selectOneDataByDpBatchNo(batchNo, caseStatusList);
            // 案件不存在就跳过
            if(Objects.isNull(assetCaseInfo)){
                log.info("AssetBatchGenerationService.dealData,batchNo:{},assetCaseInfo is null", batchNo);
                continue;
            }

            try {
                super.throwExceptionWhenInterrupt(context);
                // 生成批次
                this.generateBatch(assetCaseInfo, caseStatusList, batchStatusCode);
                //记录成功
                successDataNum.set(successDataNum.get() + 1);
            } catch (CjjClientException e) {
                log.warn("batch warn,caseBatch:{}", assetCaseInfo, e);
                //记录失败
                failedDataNum.set(failedDataNum.get() + 1);
            } catch (Exception e) {
                log.error("batch error,caseBatch:{}", assetCaseInfo, e);
                //记录失败
                failedDataNum.set(failedDataNum.get() + 1);
            }
        }
        // 更新上下文信息
        context.setCurrentShardingDataNum(context.getCurrentShardingDataNum() + successDataNum.get() + failedDataNum.get());
        context.setSuccessDataNum(context.getSuccessDataNum() + successDataNum.get());
        context.setFailedDataNum(context.getFailedDataNum() + failedDataNum.get());
    }

    /**
     * 批次执行完成
     *
     * @param context 上下文
     */
    @Override
    protected void postExecute(BatchGenerationContext context) {
        super.postExecuteCommon(context);
    }

    /**
     * 生成批次
     *
     * @param caseBatch       批次信息
     * @param caseStatusList 案件状态
     * @param batchStatus    批次状态
     */
    private void generateBatch(AssetCaseInfo caseBatch, List<String> caseStatusList, String batchStatus) {
        // 生成批次
        assetCaseInfoManager.generateBatch(caseBatch.getDpBatchNo(), caseStatusList, batchStatus, caseBatch.getSubMai(), Constants.SYSTEM);
    }
}
