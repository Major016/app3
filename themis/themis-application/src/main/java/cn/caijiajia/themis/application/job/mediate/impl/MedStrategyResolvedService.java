package cn.caijiajia.themis.application.job.mediate.impl;

import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.enums.MedCaseStatus;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.job.mediate.MedAbstractService;
import cn.caijiajia.themis.application.service.mediate.MedStrategyService;
import cn.caijiajia.themis.application.service.mediate.MediateCaseInfoService;
import cn.caijiajia.themis.application.utils.NewDateUtil;
import cn.caijiajia.themis.application.utils.UniqueNoUtil;
import cn.caijiajia.themis.domain.config.CaseStrategyResolvedConfig;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.JobStatus;
import cn.caijiajia.themis.domain.enums.MedJobTypeEnum;
import cn.caijiajia.themis.infrastructure.collectionchannel.dao.AdsAppCollectPushMedBatchResultDfDAO;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.BatchJobStatusChildDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.BatchJobStatusDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseStrategyResolvedResultDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import com.google.common.collect.Lists;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 调解策略结案Job
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class MedStrategyResolvedService extends MedAbstractService<MedContext, MedCaseStrategyResolvedResult> {
    @Resource
    private AdsAppCollectPushMedBatchResultDfDAO adsAppCollectPushMedBatchResultDfDAO;
    @Resource
    private MedCaseStrategyResolvedResultDAO medCaseStrategyResolvedResultDAO;
    @Resource
    private MedCaseInfoDAO medCaseInfoDAO;
    @Resource
    private BatchJobStatusChildDAO batchJobStatusChildDAO;
    @Resource
    private BatchJobStatusDAO batchJobStatusDAO;
    @Resource
    private MedStrategyService medStrategyService;
    @Resource
    private MediateCaseInfoService mediateCaseInfoService;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private Configs configs;

    @Override
    public boolean isExecute(MedContext context) {
        String batchNo = context.getBatchNo();
        Integer shardingItem = context.getShardingItem();
        MedJobTypeEnum medJobTypeEnum = context.getMedJobTypeEnum();
        String jobType = medJobTypeEnum.name();
        String channel = context.getChannel();
        // 加锁
        String key = this.getLockKey(context);
        try {
            distributedLock.lock(key);
            // 判断dp是否产出
            int count = adsAppCollectPushMedBatchResultDfDAO.countByBatchNoAndBatchStatusAndChannel(batchNo, CommonFlag.YES.getCode(), channel);
            if (count == 0) {
                log.debug("med dp not finish,batchNo:{},jobType:{}", batchNo, jobType);
                return false;
            }
            // 判断当前job的状态
            String status = this.getStatusByBatchNoJobChannel(batchNo, jobType, channel);
            if (JobStatus.DONE.getCode().equals(status)) {
                log.debug("job is done skip,batchNo:{},jobType:{}", batchNo, jobType);
                return false;
            }
            // 是否父级Job存在
            if (StringUtil.isBlank(status)) {
                // 当日
                Date endDate = NewDateUtil.getTodayStart();
                // 查询需要处理的数据
                List<MedCaseInfo> medCaseInfoList = medCaseInfoDAO.selectSimpleByStatus(MedCaseStatus.FILING.getCode(), endDate);
                if (CollectionUtils.isEmpty(medCaseInfoList)) {
                    // 初始化父任务完成
                    this.initParentJobDone(context.getBatchNo(), jobType, channel);
                    log.debug("no data need to deal skip,batchNo:{},jobType:{},shardingItem:{}", batchNo, jobType, shardingItem);
                    return false;
                }
                // 初始化任务数据
                medStrategyService.initResolvedStrategyTask(medCaseInfoList, batchNo);
                log.debug("init need deal data suc,batchNo:{},jobType:{},size:{}", batchNo, jobType, medCaseInfoList.size());
                // 初始化父任务
                this.initParentJob(batchNo, jobType, channel);
            }
            // 判断当前子job是否完成
            String childStatus = this.getChildStatusByBatchNoJobChannel(batchNo, jobType, channel, String.valueOf(shardingItem));
            if (StringUtil.isBlank(childStatus)) {
                // 初始化子任务
                this.initChildJob(batchNo, jobType, shardingItem, channel);
                log.debug("initChildJob,batchNo:{},jobType:{},shardingItem:{}", batchNo, jobType, shardingItem);
                return true;
            }
            if (JobStatus.DONE.getCode().equals(childStatus)) {
                log.debug("child job is done skip,batchNo:{},jobType:{},shardingItem:{}", batchNo, jobType, shardingItem);
                return false;
            }
            if (JobStatus.RUNNING.getCode().equals(childStatus)) {
                log.debug("child job is running skip,batchNo:{},jobType:{},shardingItem:{}", batchNo, jobType, shardingItem);
                return false;
            }
            if (JobStatus.PAUSED.getCode().equals(childStatus)) {
                log.debug("child job is paused,batchNo:{},jobType:{},shardingItem:{}", batchNo, jobType, shardingItem);
                // 恢复子任务
                this.updateChildJobStatus(batchNo, jobType, shardingItem, channel, JobStatus.RUNNING.getCode());
                return true;
            }
            return false;
        } finally {
            distributedLock.unlock(key);
        }
    }

    @Override
    public String getBatchNo(MedContext context) {
        // 生成批次号
        String batchNo = UniqueNoUtil.getTodayBatchNo();
        // 设置批次号
        context.setBatchNo(batchNo);
        return batchNo;
    }

    @Override
    public List<MedCaseStrategyResolvedResult> getData(String batchNo, MedContext context) {
        // 渠道
        String channel = context.getChannel();
        // 分片信息
        Integer shardingTotal = context.getShardingTotal();
        if (shardingTotal != null && 1 == shardingTotal) {
            // 不分片
            return medCaseStrategyResolvedResultDAO.selectNeedResolvedByParam(batchNo, channel);
        }
        // 分片
        Integer shardingItem = context.getShardingItem();
        return medCaseStrategyResolvedResultDAO.selectNeedResolvedByParamSharding(batchNo, channel, shardingTotal, shardingItem);
    }

    @Override
    public void dealData(MedContext context, List<MedCaseStrategyResolvedResult> list) {
        // 批次号
        String batchNo = context.getBatchNo();
        // 任务类型
        MedJobTypeEnum medJobTypeEnum = context.getMedJobTypeEnum();
        String jobType = medJobTypeEnum.name();
        // 分批处理
        List<List<MedCaseStrategyResolvedResult>> pageList = Lists.partition(list, configs.getJobConfig().getSpiltSize());
        pageList.forEach(page -> {
            try {
                // 执行结案策略
                List<MedCaseStrategyResolvedResult> strategyResultUpdateList = medStrategyService.tryExecuteResolvedStrategy(context, page);
                // 是否空跑
                if (context.isEmptyRun()) {
                    medStrategyService.batchUpdateResolvedResult(strategyResultUpdateList);
                    log.debug("empty run strategy,batchNo:{},jobType:{},suc size:{}", batchNo, jobType, strategyResultUpdateList.size());
                    return;
                }
                // 根据策略结果，按需对案件结案
                mediateCaseInfoService.resolveCaseByStrategyResult(strategyResultUpdateList);
                // 更新策略结案结果
                medStrategyService.batchUpdateResolvedResult(strategyResultUpdateList);
            } catch (Exception e) {
                log.error("execute resolved strategy fail,batchNo:{},jobType:{},size:{}", batchNo, jobType, page.size(), e);
            }
        });
    }

    @Override
    public void postExecute(MedContext context) {
        // 上下文
        String batchNo = context.getBatchNo();
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        Integer completeCount = context.getCompleteCount().intValue();
        Integer errorCount = context.getErrorCount().intValue();
        MedJobTypeEnum medJobTypeEnum = context.getMedJobTypeEnum();
        String jobType = medJobTypeEnum.name();
        String channel = context.getChannel();
        // 更新子job状态
        BatchJobStatusChildExample batchJobStatusChildExample = new BatchJobStatusChildExample();
        batchJobStatusChildExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andChannelEqualTo(channel)
                .andShardingItemEqualTo(String.valueOf(shardingItem));
        List<BatchJobStatusChild> batchJobStatusChildren = batchJobStatusChildDAO.selectByExample(batchJobStatusChildExample);
        if (CollectionUtils.isNotEmpty(batchJobStatusChildren)) {
            BatchJobStatusChild batchJobStatusChild = batchJobStatusChildren.get(0);
            // 调解策略结案配置
            CaseStrategyResolvedConfig caseStrategyResolvedConfig = configs.getCaseStrategyResolvedConfig();
            // 失败阀值
            Integer failThreshold = caseStrategyResolvedConfig.getFailThreshold();
            // 当前子Job是否超过阀值
            boolean isOverThreshold = failThreshold != null && errorCount > failThreshold;
            String jobStatus = isOverThreshold ? JobStatus.PAUSED.getCode() : JobStatus.DONE.getCode();
            // 更新数据
            BatchJobStatusChild updateBatchJobStatusChild = new BatchJobStatusChild();
            updateBatchJobStatusChild.setId(batchJobStatusChild.getId());
            updateBatchJobStatusChild.setStatus(jobStatus);
            updateBatchJobStatusChild.setSuccTotal(batchJobStatusChild.getSuccTotal() + completeCount);
            updateBatchJobStatusChild.setFailedTotal(errorCount);
            int row = batchJobStatusChildDAO.updateByPrimaryKeySelective(updateBatchJobStatusChild);
            log.debug("updateBatchJobStatusChild,batchNo:{},jobType:{},row:{}", batchNo, jobType, row);
        }
        // 更新父job状态
        String key = this.getLockKey(context);
        // 加锁
        distributedLock.lock(key);
        try {
            // 查询子job状态为DONE的数量是否和shardingTotal相等
            batchJobStatusChildExample.clear();
            batchJobStatusChildExample.createCriteria()
                    .andBatchNoEqualTo(batchNo)
                    .andJobTypeEqualTo(jobType)
                    .andChannelEqualTo(channel)
                    .andStatusEqualTo(JobStatus.DONE.getCode());
            List<BatchJobStatusChild> batchJobStatusChildDoneList = batchJobStatusChildDAO.selectByExample(batchJobStatusChildExample);
            // 是否所有子Job都完成
            if (batchJobStatusChildDoneList.size() >= shardingTotal) {
                BatchJobStatusExample batchJobStatusExample = new BatchJobStatusExample();
                batchJobStatusExample.createCriteria()
                        .andBatchNoEqualTo(batchNo)
                        .andChannelEqualTo(channel)
                        .andJobTypeEqualTo(jobType);
                List<BatchJobStatus> batchJobStatusList = batchJobStatusDAO.selectByExample(batchJobStatusExample);
                if (CollectionUtils.isEmpty(batchJobStatusList)) {
                    log.debug("batchJobStatusList is empty,batchNo:{},jobType:{},channel:{}", batchNo, jobType, channel);
                    return;
                }
                BatchJobStatus batchJobStatus = batchJobStatusList.get(0);
                // 如果父级Job未完成 ｜ 未暂停
                if (JobStatus.DONE.getCode().equals(batchJobStatus.getStatus())
                        || JobStatus.PAUSED.getCode().equals(batchJobStatus.getStatus())) {
                    log.debug("batchJobStatus is done,batchNo:{},jobType:{},channel:{}", batchNo, jobType, channel);
                    return;
                }
                // 成功总数
                int successNum = batchJobStatusChildDoneList.stream().mapToInt(BatchJobStatusChild::getSuccTotal).sum();
                // 失败总数
                int failNum = batchJobStatusChildDoneList.stream().mapToInt(BatchJobStatusChild::getFailedTotal).sum();
                // 更新父job
                BatchJobStatus updateBatchJobStatus = new BatchJobStatus();
                updateBatchJobStatus.setId(batchJobStatus.getId());
                updateBatchJobStatus.setStatus(JobStatus.DONE.getCode());
                updateBatchJobStatus.setTotal(successNum + failNum);
                updateBatchJobStatus.setSuccTotal(successNum);
                updateBatchJobStatus.setFailedTotal(failNum);
                updateBatchJobStatus.setCompleteTime(new Date());
                int row = batchJobStatusDAO.updateByPrimaryKeySelective(updateBatchJobStatus);
                log.debug("updateBatchJobStatus,batchNo:{},jobType:{},row:{}", batchNo, jobType, row);
            }
        } finally {
            distributedLock.unlock(key);
        }
    }

    @Override
    public int dataSplitQuantity() {
        return configs.getJobConfig().getSpiltSize();
    }

    /**
     * 获取
     *
     * @param medContext 上下文对象
     * @return String
     */
    public String getLockKey(MedContext medContext) {
        return Constants.THEMIS + Constants.COLON_EN + medContext.getMedJobTypeEnum().name() + "_" + medContext.getChannel();
    }

}