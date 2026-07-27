package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatus;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusChild;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusChildExample;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusExample;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusChildMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.aresjob.collectionchannel.domain.*;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobCustomerInfoDfMapper;
import cn.caijiajia.aresjob.collectionchannel.mapper.TenantCaseExtInfoMapper;
import cn.caijiajia.aresjob.collectionchannel.mapper.TenantPersonalMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.BatchUpdateUidContext;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: TenantExtInfoSyncService
 * <p>
 * 扩展信息同步实现类
 */
@Service
@Slf4j
public class TenantExtInfoSyncService extends CollectionAbstractService<BatchUpdateUidContext, Long> {

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;
    @Autowired
    private PlcBatchJobStatusChildMapper plcBatchJobStatusChildMapper;
    @Autowired
    private TenantPersonalMapper tenantPersonalMapper;
    @Autowired
    private AdsAppCollectPushTobCustomerInfoDfMapper adsAppCollectPushTobCustomerInfoDfMapper;
    @Autowired
    private Configs configs;
    @Resource(name = "aresjob")
    private RedisClient redisClient;
    @Autowired
    private TenantCaseExtInfoMapper tenantCaseExtInfoMapper;


    @Override
    public void runJob(BatchUpdateUidContext context) {
        super.runJob(context);
    }

    @Override
    public boolean isExecute(BatchUpdateUidContext context) {
        // 分布式lock
        String key = getRedisKey(context);

        distributedLock.lock(key);
        try {
            // 判断前置依赖job是否完成
            PlcBatchJobStatusExample dependencyExample = new PlcBatchJobStatusExample();
            dependencyExample.createCriteria()
                    .andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_BATCH_UPDATE_UID_JOB.name())
                    .andTenantCodeEqualTo(context.getTenantCode());
            List<PlcBatchJobStatus> mtCaseDecisionStatus = plcBatchJobStatusMapper.selectByExample(dependencyExample);
            if (CollectionUtils.isEmpty(mtCaseDecisionStatus)) {
                return false;
            }
            PlcBatchJobStatus plcBatchJobStatus = mtCaseDecisionStatus.get(0);
            if (!Objects.equals(plcBatchJobStatus.getStatus(), CollectionJobStatusEnum.DONE.name())) {
                return false;
            }
            // 判断当前主job是否为空,空则初始化主job
            PlcBatchJobStatusExample parentExample = new PlcBatchJobStatusExample();
            parentExample.createCriteria()
                    .andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_EXT_INFO_SYNC_JOB.name())
                    .andTenantCodeEqualTo(context.getTenantCode());
            List<PlcBatchJobStatus> parentStatusList = plcBatchJobStatusMapper.selectByExample(parentExample);
            if (CollectionUtils.isEmpty(parentStatusList)) {
                // 初始化主job
                this.initParentJob(context.getBatchNo(), CollectionJobEnum.TENANT_EXT_INFO_SYNC_JOB.name(), context.getTenantCode());
            }
            // 判断当前子job是否正在运行中
            PlcBatchJobStatusChildExample childExample = new PlcBatchJobStatusChildExample();
            childExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_EXT_INFO_SYNC_JOB.name())
                    .andShardingItemEqualTo(context.getShardingItem() + "")
                    .andTenantCodeEqualTo(context.getTenantCode());
            List<PlcBatchJobStatusChild> childList = plcBatchJobStatusChildMapper.selectByExample(childExample);
            if (CollectionUtils.isEmpty(childList)) {
                // 初始化子job
                this.initChildJob(context.getBatchNo(), CollectionJobEnum.TENANT_EXT_INFO_SYNC_JOB.name(), context.getShardingItem(), context.getTenantCode());
            } else {
                log.info("当前分片任务已存在，当前状态为{}", childList.get(0).getStatus());
                return false;
            }

        } finally {
            // 分布式unlock
            distributedLock.unlock(key);
        }
        return true;
    }

    @Override
    public String getBatchNo(BatchUpdateUidContext context) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    @Override
    public List<Long> getData(String batchNo, BatchUpdateUidContext context) {
        // 查出数据
        return tenantPersonalMapper.queryIdsBySharding(context.getShardingTotal(), context.getShardingItem(), context.getTenantCode());
    }

    @Override
    public void dealData(BatchUpdateUidContext context, List<Long> data) {
        if (CollectionUtils.isEmpty(data)) {
            return;
        }
        String key = getRedisKey(context) + "_" + context.getShardingItem();
        String tenantCode = context.getTenantCode();
        data.forEach(id -> {
                    TenantPersonal tenantPersonal = tenantPersonalMapper.selectByPrimaryKey(id);
                    TenantCaseExtInfoExample example = new TenantCaseExtInfoExample();
                    example.createCriteria().andTenantCodeEqualTo(tenantCode).andUidEqualTo(tenantPersonal.getUid());
                    List<TenantCaseExtInfo> tenantCaseExtInfos = tenantCaseExtInfoMapper.selectByExample(example);
                    TenantCaseExtInfo tenantCaseExtInfo = new TenantCaseExtInfo();
                    tenantCaseExtInfo.setTenantCode(tenantCode);
                    tenantCaseExtInfo.setUid(tenantPersonal.getUid());
                    if (!CollectionUtils.isEmpty(tenantCaseExtInfos)) {
                        tenantCaseExtInfo = tenantCaseExtInfos.get(0);
                    } else {
                        tenantCaseExtInfo.setCreatedAt(new Date());
                    }
                    tenantCaseExtInfo.setUpdatedAt(new Date());
                    //数据聚合
                    AdsAppCollectPushTobCustomerInfoDfExample customerExample = new AdsAppCollectPushTobCustomerInfoDfExample();
                    customerExample.createCriteria().andCuidEqualTo(tenantPersonal.getUid());
                    customerExample.setOrderByClause("created_at desc");
                    List<AdsAppCollectPushTobCustomerInfoDf> customerInfoDfs = adsAppCollectPushTobCustomerInfoDfMapper.selectByExample(customerExample);
                    if (!CollectionUtils.isEmpty(customerInfoDfs)) {
                        AdsAppCollectPushTobCustomerInfoDf customerInfoDf = customerInfoDfs.get(0);
                        tenantCaseExtInfo.setSpecialCode(customerInfoDf.getSpecialCode());
                        tenantCaseExtInfo.setApplyAuditAcceptedTime(customerInfoDf.getApplyAuditAcceptedTime());
                        tenantCaseExtInfo.setCompanyName(customerInfoDf.getCompanyName());
                        tenantCaseExtInfo.setCustomerAge(customerInfoDf.getCustomerAge());
                        tenantCaseExtInfo.setCustomerMarriage(customerInfoDf.getCustomerMarriage());
                        tenantCaseExtInfo.setCustomerSex(customerInfoDf.getCustomerSex());
                        tenantCaseExtInfo.setDefaultDeductBankName(customerInfoDf.getDefaultDeductBankName());
                        tenantCaseExtInfo.setDefaultDeductCardNo(customerInfoDf.getDefaultDeductCardNo());
                        tenantCaseExtInfo.setEmail(customerInfoDf.getEmail());
                        tenantCaseExtInfo.setIdAddress(customerInfoDf.getIdAddress());
                        tenantCaseExtInfoMapper.insertOrUpdate(tenantCaseExtInfo);
                        redisClient.getRedisOps().opsForValue().increment(key, 1L);
                    }

                }
        );
    }

    @Override
    public void postExecute(BatchUpdateUidContext context) {
        String numKey = getRedisKey(context) + "_" + context.getShardingItem();
        String numStr = redisClient.get(numKey);
        long num = 0L;
        if (!StringUtils.isEmpty(numStr)) {
            num = Long.parseLong(numStr);
        }
        // 更新子job状态
        PlcBatchJobStatusChildExample childExample = new PlcBatchJobStatusChildExample();
        childExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                .andJobTypeEqualTo(CollectionJobEnum.TENANT_EXT_INFO_SYNC_JOB.name())
                .andTenantCodeEqualTo(context.getTenantCode())
                .andShardingItemEqualTo(context.getShardingItem() + "");
        List<PlcBatchJobStatusChild> plcBatchJobStatusChildrens = plcBatchJobStatusChildMapper.selectByExample(childExample);
        PlcBatchJobStatusChild plcBatchJobStatusChild = plcBatchJobStatusChildrens.get(0);
        Date now = new Date();
        plcBatchJobStatusChild.setStatus(CollectionJobStatusEnum.DONE.name());
        plcBatchJobStatusChild.setDay(now);
        plcBatchJobStatusChild.setCompleteCount(num);
        plcBatchJobStatusChild.setUpdatedAt(now);
        plcBatchJobStatusChildMapper.updateByPrimaryKey(plcBatchJobStatusChild);
        redisClient.delete(numKey);
        // 更新父job状态
        // 分布式lock
        String key = getRedisKey(context);
        distributedLock.lock(key);
        try {
            // 查询子job状态为DONE的
            childExample.clear();
            childExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_EXT_INFO_SYNC_JOB.name())
                    .andTenantCodeEqualTo(context.getTenantCode())
                    .andStatusEqualTo(CollectionJobStatusEnum.DONE.name());
            List<PlcBatchJobStatusChild> childList = plcBatchJobStatusChildMapper.selectByExample(childExample);
            PlcBatchJobStatusExample parentExample = new PlcBatchJobStatusExample();
            parentExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                    .andTenantCodeEqualTo(context.getTenantCode())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_EXT_INFO_SYNC_JOB.name());
            List<PlcBatchJobStatus> parentJobs = plcBatchJobStatusMapper.selectByExample(parentExample);
            PlcBatchJobStatus parentJobStatus = CollectionUtils.isEmpty(parentJobs) ? null : parentJobs.get(0);
            if (childList.size() == context.getShardingTotal() && Objects.nonNull(parentJobStatus)
                    && !Objects.equals(parentJobStatus.getStatus(), CollectionJobStatusEnum.DONE.name())) {
                //完成状态的子任务和分片数相同时，更新主任务结束
                long totalSuccessNum = childList.stream().mapToLong(PlcBatchJobStatusChild::getCompleteCount).sum();
                parentJobStatus.setCompleteCount(totalSuccessNum);
                parentJobStatus.setUpdatedAt(new Date());
                parentJobStatus.setStatus(CollectionJobStatusEnum.DONE.name());
                plcBatchJobStatusMapper.updateByPrimaryKeySelective(parentJobStatus);
            }
        } finally {
            distributedLock.unlock(key);
        }
    }

    @Override
    public int dataSplitQuantity() {
        return configs.getAresExtInfoSyncJobSplitNum();
    }

    private String getRedisKey(CollectionContext collectionContext) {
        return RedisConstant.REDIS_KEY_PREFIX + collectionContext.getCollectionJobEnum().name() + "_" + collectionContext.getTenantCode();
    }
}
