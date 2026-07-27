package cn.caijiajia.themis.application.job.law.impl;

import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyRequest;
import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.job.AbstractJobHandler;
import cn.caijiajia.themis.application.job.context.BatchGenerationContext;
import cn.caijiajia.themis.application.manager.law.LawCaseInfoManager;
import cn.caijiajia.themis.application.service.general.TransferSubjectService;
import cn.caijiajia.themis.application.utils.UniqueNoUtil;
import cn.caijiajia.themis.application.utils.NewDateUtil;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.infrastructure.themis.dao.LawBatchInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 法诉案件批次生成Job
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class LawBatchGenerationService extends AbstractJobHandler<BatchGenerationContext> {
    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;
    @Resource
    private LawBatchInfoDAO lawBatchInfoDAO;
    @Resource
    private LawCaseInfoManager lawCaseInfoManager;
    @Resource
    private TransferSubjectService transferSubjectService;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;

    /**
     * 批次号生成逻辑
     *
     * @param context 上下文
     */
    @Override
    protected void prepareContext(BatchGenerationContext context) {
        // 设置Job类型
        context.setJobType(JobType.LAW_BATCH_GENERATION_JOB);
        // 设置Redis锁Key
        context.setRedisLockKey(RedisLockKey.LAW_BATCH_GENERATION_JOB);
        // 获取批次号
        super.prepareBatchNo(context);
    }

    /**
     * 是否执行
     *
     * @param context 上下文
     * @return
     */
    @Override
    protected boolean isExecute(BatchGenerationContext context) {
        // 依赖Job是否完成
        boolean isJobDone = this.isJobDone(context.getBatchNo(), JobType.LAW_CASE_INFO_IMPORT_JOB.getCode());
        if (!isJobDone) {
            return false;
        }
        isJobDone = this.isJobDone(context.getBatchNo(), JobType.LAW_REPAY_INFO_IMPORT_JOB.getCode());
        if (!isJobDone) {
            return false;
        }
        isJobDone = this.isJobDone(context.getBatchNo(), JobType.LAW_EVIDENCE_INFO_IMPORT_JOB.getCode());
        if (!isJobDone) {
            return false;
        }
        return super.isExecuteCommon(context);
    }

    /**
     * 处理数据
     *
     * @param context 上下文
     */
    @Override
    protected void dealData(BatchGenerationContext context) {
        //是否处理历史数据
        List<LawCaseInfo> lawCaseBatchList = lawCaseInfoDAO.selectBatchByCaseStatus(LawCaseStatus.INIT.getCode(), context.isHistoryFlag());
        AtomicReference<Integer> successDataNum = new AtomicReference<>(0);
        AtomicReference<Integer> failedDataNum = new AtomicReference<>(0);
        lawCaseBatchList.forEach(caseBatch -> {
            try {
                super.throwExceptionWhenInterrupt(context);
                // 生成批次
                this.generateBatch(caseBatch, context.getBatchCustomInfo());
                successDataNum.set(successDataNum.get() + 1);
            } catch (CjjClientException e) {
                log.warn("batch warn,caseBatch:{}", caseBatch, e);
                failedDataNum.set(failedDataNum.get() + 1);
            } catch (Exception e) {
                log.error("batch error,caseBatch:{}", caseBatch, e);
                failedDataNum.set(failedDataNum.get() + 1);
            }
        });
        // 更新批次信息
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
    protected void postExecute(BatchGenerationContext context) {
        super.postExecuteCommon(context);
    }

    /**
     * 生成批次
     *
     * @param caseBatch       批次信息
     * @param batchCustomInfo batchCustomInfo
     */
    private void generateBatch(LawCaseInfo caseBatch, BatchGenerationContext.BatchCustomInfo batchCustomInfo) {
        // 获取公司信息
        String companyCode = caseBatch.getCompanyCode();
        OutSourceCompanyRequest req = new OutSourceCompanyRequest();
        req.setCompanyCode(companyCode);
        OutSourceCompanyResponse outSourceCompanyResponse = aresPlusFeignClient.getCompany(req);
        if (outSourceCompanyResponse == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "公司不存在，公司Code:" + companyCode);
        }
        String companyShortName = outSourceCompanyResponse.getCompanyName();
        if (StringUtils.isBlank(companyShortName)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "公司不存在，公司Code:" + companyCode);
        }
        String subMai = caseBatch.getSubMai();
        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(subMai);
        if (StringUtils.isBlank(transferSubjectDesc)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "债权主体不支持，债权主体Code:" + subMai);
        }
        //如果数据中有DpBatchNo说明是历史数据模式
        String dateFormat;
        if (StringUtils.isEmpty(caseBatch.getDpBatchNo())) {
            dateFormat = NewDateUtil.UUUUMMDD_FORMATTER_STRICT.format(LocalDate.now());
        }else {
            dateFormat = caseBatch.getDpBatchNo();
            batchCustomInfo.setDpBatchNo(caseBatch.getDpBatchNo());
        }
        // 生成批次号
        String batchNo = UniqueNoUtil.getCaseBatchNo(companyShortName, transferSubjectDesc, dateFormat);
        int count = lawBatchInfoDAO.countByBatchNo(batchNo);
        if (count > 0) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "批次重复生成：" + batchNo);
        }
        lawCaseInfoManager.generateBatch(batchNo, companyCode, companyShortName, subMai, batchCustomInfo);
    }
}
