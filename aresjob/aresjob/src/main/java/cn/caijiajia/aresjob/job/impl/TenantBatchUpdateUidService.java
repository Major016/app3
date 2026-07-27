package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatus;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusChild;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusChildExample;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusExample;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusChildMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.aresjob.collectionchannel.domain.*;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobBatchResultDfMapper;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectTobUserDiExtMapper;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectTobUserDiMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.BatchUpdateUidContext;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.service.TenantPersonalGenerateService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: TenantBatchUpdateUidService
 * <p>
 * 批量更新uidjob实现类
 */
@Service
@Slf4j
public class TenantBatchUpdateUidService extends CollectionAbstractService<BatchUpdateUidContext, Long> {

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;
    @Autowired
    private PlcBatchJobStatusChildMapper plcBatchJobStatusChildMapper;
    @Autowired
    private AdsAppCollectPushTobBatchResultDfMapper adsAppCollectPushTobBatchResultDfMapper;
    @Autowired
    private AdsAppCollectTobUserDiMapper adsAppCollectTobUserDiMapper;
    @Autowired
    private AdsAppCollectTobUserDiExtMapper adsAppCollectTobUserDiExtMapper;
    @Resource
    private TenantPersonalGenerateService tenantPersonalGenerateService;
    @Autowired
    private Configs configs;
    @Resource(name = "aresjob")
    private RedisClient redisClient;


    @Override
    public void runJob(BatchUpdateUidContext context) {
        super.runJob(context);
    }

    @Override
    public boolean isExecute(BatchUpdateUidContext context) {
        // 分布式lock
        String key = RedisConstant.REDIS_KEY_PREFIX + context.getCollectionJobEnum().name() + "_" + context.getTenantCode();

        distributedLock.lock(key);
        try {
            PlcBatchJobStatusExample plcBatchJobStatusExample1=new PlcBatchJobStatusExample();
            plcBatchJobStatusExample1.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                    .andTenantCodeEqualTo(context.getTenantCode())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_OUT_COLLECTION_JOB.name());
            List<PlcBatchJobStatus> plcBatchJobStatusList1=plcBatchJobStatusMapper.selectByExample(plcBatchJobStatusExample1);
            if(CollectionUtils.isEmpty(plcBatchJobStatusList1) && plcBatchJobStatusList1.size()==0 ){
                return false;
            }
            if(!plcBatchJobStatusList1.get(0).getStatus().equals(CollectionJobStatusEnum.DONE.name())){
                return false;
            }
            // 判断数据产出是否完成
            AdsAppCollectPushTobBatchResultDfExample dependencyExample = new AdsAppCollectPushTobBatchResultDfExample();
            dependencyExample.createCriteria()
                    .andBatchNoEqualTo(context.getBatchNo())
                    .andTenantCodeEqualTo(context.getTenantCode());
            List<AdsAppCollectPushTobBatchResultDf> batchResultDfs = adsAppCollectPushTobBatchResultDfMapper.selectByExample(dependencyExample);
            if (CollectionUtils.isEmpty(batchResultDfs)) {
                log.info("{}批量更新uid任务数据未产出", context.getTenantCode());
                return false;
            }
            // 判断当前主job是否为空,空则初始化主job
            PlcBatchJobStatusExample parentExample = new PlcBatchJobStatusExample();
            parentExample.createCriteria()
                    .andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_BATCH_UPDATE_UID_JOB.name())
                    .andTenantCodeEqualTo(context.getTenantCode());
            List<PlcBatchJobStatus> parentStatusList = plcBatchJobStatusMapper.selectByExample(parentExample);
            if (CollectionUtils.isEmpty(parentStatusList)) {
                // 初始化主job
                this.initParentJob(context.getBatchNo(), CollectionJobEnum.TENANT_BATCH_UPDATE_UID_JOB.name(), context.getTenantCode());
            } else {
                PlcBatchJobStatus plcBatchJobStatus = parentStatusList.get(0);
                if (StringUtils.equalsIgnoreCase(plcBatchJobStatus.getStatus(), CollectionJobStatusEnum.PAUSED.name())) {
                    plcBatchJobStatus.setStatus(CollectionJobStatusEnum.RUN_ING.name());
                    plcBatchJobStatus.setUpdatedAt(new Date());
                    plcBatchJobStatusMapper.updateByPrimaryKey(plcBatchJobStatus);
                    log.info("更新重新启动批量更新uid主任务状态");
                }

            }
            // 判断当前子job是否正在运行中
            PlcBatchJobStatusChildExample childExample = new PlcBatchJobStatusChildExample();
            childExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_BATCH_UPDATE_UID_JOB.name())
                    .andShardingItemEqualTo(context.getShardingItem() + "")
                    .andTenantCodeEqualTo(context.getTenantCode());
            List<PlcBatchJobStatusChild> childList = plcBatchJobStatusChildMapper.selectByExample(childExample);
            if (CollectionUtils.isEmpty(childList)) {
                // 初始化子job
                this.initChildJob(context.getBatchNo(), CollectionJobEnum.TENANT_BATCH_UPDATE_UID_JOB.name(), context.getShardingItem(), context.getTenantCode());
            } else {
                PlcBatchJobStatusChild plcBatchJobStatusChild = childList.get(0);
                if (StringUtils.equalsIgnoreCase(plcBatchJobStatusChild.getStatus(), CollectionJobStatusEnum.PAUSED.name())) {
                    plcBatchJobStatusChild.setStatus(CollectionJobStatusEnum.RUN_ING.name());
                    plcBatchJobStatusChild.setUpdatedAt(new Date());
                    plcBatchJobStatusChildMapper.updateByPrimaryKey(plcBatchJobStatusChild);
                    log.info("当前分片{}重新启动批量更新uid子任务", context.getShardingItem());
                } else {
                    log.info("当前分片任务不再执行，当前状态为{}", plcBatchJobStatusChild.getStatus());
                    return false;
                }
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
        // 查出需要进行批更新uid的数据
        return adsAppCollectTobUserDiExtMapper.queryIdsBySharding(batchNo, context.getShardingTotal(), context.getShardingItem(), context.getTenantCode());
    }

    @Override
    public void dealData(BatchUpdateUidContext context, List<Long> data) {
        if (CollectionUtils.isEmpty(data)) {
            return;
        }
        // 成功计数key
        String key = getRedisKey(context) + "_" + context.getShardingItem();
        String tenantCode = context.getTenantCode();
        AdsAppCollectTobUserDiExample example = new AdsAppCollectTobUserDiExample();
        example.createCriteria().andIdIn(data).andTenantCodeEqualTo(tenantCode);
        List<AdsAppCollectTobUserDi> adsAppCollectTobUserDis = adsAppCollectTobUserDiMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(adsAppCollectTobUserDis)) {
            return;
        }
        // 渠道客户号列表
        List<String> channelCustNoList = adsAppCollectTobUserDis.stream().map(AdsAppCollectTobUserDi::getChannelCustNo)
                .distinct().collect(Collectors.toList());
        // 是否三方客户中心生成Uid
        boolean isThirdGenerateUid = Tenant.NWD.getCode().equals(tenantCode) || Tenant.ZXXJ.getCode().equals(tenantCode);
        // 获取本地已有租户客户数据
        Map<String, TenantPersonal> channelCustNoAndDbItemMap = tenantPersonalGenerateService.getTenantPersonal(channelCustNoList, tenantCode);
        // 获取三方客户中心生成的Uid
        Map<String, String> channelCustNoAndThirdUidMap = isThirdGenerateUid ? tenantPersonalGenerateService.getUidByThirdCustomerCenter(tenantCode, channelCustNoList) : Collections.emptyMap();
        // 遍历处理
        adsAppCollectTobUserDis.forEach(adsAppCollectTobUserDi -> {
            String channelCustNo = adsAppCollectTobUserDi.getChannelCustNo();
            // DB租户客户数据
            TenantPersonal tenantPersonal = channelCustNoAndDbItemMap.get(channelCustNo);
            // 是否需要生成
            if (tenantPersonal != null) {
                // 已存在则不需要处理
                // 写成功的计数
                redisClient.getRedisOps().opsForValue().increment(key, 1L);
                return;
            }
            // 生成
            boolean isSuc = tenantPersonalGenerateService.generateTenantPersonal(context, adsAppCollectTobUserDi, isThirdGenerateUid, channelCustNoAndThirdUidMap);
            if (isSuc) {
                // 写成功的计数
                redisClient.getRedisOps().opsForValue().increment(key, 1L);
            }
        });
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
                .andJobTypeEqualTo(CollectionJobEnum.TENANT_BATCH_UPDATE_UID_JOB.name())
                .andTenantCodeEqualTo(context.getTenantCode())
                .andShardingItemEqualTo(context.getShardingItem() + "");
        List<PlcBatchJobStatusChild> plcBatchJobStatusChildrens = plcBatchJobStatusChildMapper.selectByExample(childExample);
        PlcBatchJobStatusChild childJob = plcBatchJobStatusChildrens.get(0);
        //查询每个分片的数量
        List<Long> data = this.getData(context.getBatchNo(), context);
        if (CollectionUtils.isEmpty(data) || (!CollectionUtils.isEmpty(data) && num == data.size())) {
            //如果当前分片处理数量为0或处理数量和分片数一致，更新为done
            childJob.setStatus(CollectionJobStatusEnum.DONE.name());
        } else {
            //标为PAUSED，用于job重试
            childJob.setStatus(CollectionJobStatusEnum.PAUSED.name());
        }
        Date now = new Date();
        childJob.setDay(now);
        childJob.setCompleteCount(num);
        childJob.setUpdatedAt(now);
        plcBatchJobStatusChildMapper.updateByPrimaryKeySelective(childJob);
        //删除用于重跑重新计算数据
        String countKey = getRedisKey(context) + "_" + context.getShardingItem();
        redisClient.delete(countKey);
        // 更新父job状态
        // 分布式lock
        String key = RedisConstant.REDIS_KEY_PREFIX + context.getCollectionJobEnum().name() + "_" + context.getTenantCode();

        distributedLock.lock(key);
        try {
            PlcBatchJobStatusExample parentExample = new PlcBatchJobStatusExample();
            parentExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                    .andTenantCodeEqualTo(context.getTenantCode())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_BATCH_UPDATE_UID_JOB.name());
            List<PlcBatchJobStatus> parentJobs = plcBatchJobStatusMapper.selectByExample(parentExample);
            PlcBatchJobStatus parentJobStatus = CollectionUtils.isEmpty(parentJobs) ? null : parentJobs.get(0);
            if (Objects.equals(parentJobStatus.getStatus(), CollectionJobStatusEnum.DONE.name())) {
                log.info("主任务已更新完成，时间为{}", parentJobStatus.getUpdatedAt());
                return ;
            }
            // 查询子job状态为DONE的
            childExample.clear();
            childExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_BATCH_UPDATE_UID_JOB.name())
                    .andTenantCodeEqualTo(context.getTenantCode())
                    .andStatusEqualTo(CollectionJobStatusEnum.DONE.name());
            List<PlcBatchJobStatusChild> childList = plcBatchJobStatusChildMapper.selectByExample(childExample);

            // 子job状态为DONE的数量是否和shardingTotal相等
            Calendar instance = Calendar.getInstance();
            instance.setTime(new Date());
            int currentHour = instance.get(Calendar.HOUR_OF_DAY);
            Integer aresBatchUpdateUidJobTimeLimit = configs.getAresBatchUpdateUidJobTimeLimit();
            // 查出子job为DONE和PAUSED的总完成数量
            PlcBatchJobStatusChildExample countChildExample = new PlcBatchJobStatusChildExample();
            countChildExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_BATCH_UPDATE_UID_JOB.name())
                    .andTenantCodeEqualTo(context.getTenantCode())
                    .andStatusIn(Arrays.asList(CollectionJobStatusEnum.DONE.name(),CollectionJobStatusEnum.PAUSED.name()));
            List<PlcBatchJobStatusChild> childAllList = plcBatchJobStatusChildMapper.selectByExample(countChildExample);
            log.info("所有分片子任务的内容为{}",JSONObject.toJSONString(childAllList));
            long totalSuccessNum = childAllList.stream().mapToLong(PlcBatchJobStatusChild::getCompleteCount).sum();
            parentJobStatus.setCompleteCount(totalSuccessNum);
            parentJobStatus.setUpdatedAt(new Date());
            long sum = childList.stream().mapToLong(PlcBatchJobStatusChild::getCompleteCount).sum();
            log.info("所有完成状态的分片子任务的内容为{}",JSONObject.toJSONString(childList));
            parentJobStatus.setCompleteCount(sum);
            if (currentHour < aresBatchUpdateUidJobTimeLimit) {
                //未到时间
                if (childList.size() < context.getShardingTotal()) {
                    //完成状态的子任务小于分片数，更新主任务暂停，用于重试
                    parentJobStatus.setStatus(CollectionJobStatusEnum.PAUSED.name());
                } else {
                    //完成状态的子任务和分片数相同时，更新主任务结束
                    parentJobStatus.setStatus(CollectionJobStatusEnum.DONE.name());
                }
                log.info("批量更新uid任务主任务状态更新时间为{}", new Date());
                plcBatchJobStatusMapper.updateByPrimaryKeySelective(parentJobStatus);
            } else {
                int total = adsAppCollectTobUserDiExtMapper.countIds(context.getBatchNo(), context.getTenantCode());
                Integer aresBatchUpdateUidJobLimit = configs.getAresBatchUpdateUidJobLimit();
                if (aresBatchUpdateUidJobLimit > total - totalSuccessNum || (childList.size() == context.getShardingTotal())) {
                    parentJobStatus.setStatus(CollectionJobStatusEnum.DONE.name());
                    PlcBatchJobStatusChildExample newChildExample = new PlcBatchJobStatusChildExample();
                    newChildExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                            .andJobTypeEqualTo(CollectionJobEnum.TENANT_BATCH_UPDATE_UID_JOB.name())
                            .andTenantCodeEqualTo(context.getTenantCode());
                    PlcBatchJobStatusChild childJobNew = new PlcBatchJobStatusChild();
                    childJobNew.setBatchNo(context.getBatchNo());
                    childJobNew.setDay(now);
                    childJobNew.setUpdatedAt(now);
                    childJobNew.setStatus(CollectionJobStatusEnum.DONE.name());
                    plcBatchJobStatusChildMapper.updateByExampleSelective(childJobNew, newChildExample);
                } else {
                    parentJobStatus.setStatus(CollectionJobStatusEnum.PAUSED.name());
                    log.info("当前批量更新uid任务已超时");
                }
                log.info("批量更新uid任务超时主任务状态更新时间为{}", new Date());
                plcBatchJobStatusMapper.updateByPrimaryKeySelective(parentJobStatus);
            }

        } finally {
            distributedLock.unlock(key);
        }
    }

    @Override
    public int dataSplitQuantity() {
        return configs.getAresBatchUpdateUidJobSplitNum();
    }

    private String getRedisKey(CollectionContext collectionContext) {
        return RedisConstant.REDIS_KEY_PREFIX + collectionContext.getCollectionJobEnum().name() + "_" + collectionContext.getTenantCode();
    }
}
