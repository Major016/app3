package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusChild;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoRecordExtMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.enums.ErrorResponseConstant;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.service.PlcBatchJobService;
import cn.caijiajia.aresjob.service.auth.CaseAuthService;
import cn.caijiajia.aresjob.service.auth.DeptAuthService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 水平越权
 *
 * @author liuyafei
 */
@Service
@Slf4j
public class TenantCaseAuthService extends CollectionAbstractService<CollectionContext, Long> {
    @Resource
    private PlcBatchJobService plcBatchJobService;
    @Resource
    private DeptAuthService deptAuthService;
    @Resource
    private CaseAuthService caseAuthService;
    @Resource
    private PlcCaseInfoRecordExtMapper plcCaseInfoRecordExtMapper;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private Configs configs;

    @Override
    public boolean isExecute(CollectionContext context) {
        String batchNo = context.getBatchNo();
        String jobType = context.getCollectionJobEnum().name();
        String tenantCode = context.getTenantCode();
        Integer shardingItem = context.getShardingItem();
        List<String> dependenceCollectionJobs = context.getDependenceCollectionJobs();
        // 判断依赖job是否完成
        int numStatus = plcBatchJobService.countStatusByBatchNoJobTenant(batchNo, dependenceCollectionJobs, tenantCode);
        if (numStatus != dependenceCollectionJobs.size()) {
            log.info("UPDATE_RULE_CODE not done,context:{}", JSONObject.toJSONString(context));
            return false;
        }
        String key = this.getLockKey(context);
        distributedLock.lock(key);
        try {
            // 当前Job
            String currentJobStatus = plcBatchJobService.getStatusByBatchNoJobTenant(batchNo, jobType, tenantCode);
            if (CollectionJobStatusEnum.DONE.name().equals(currentJobStatus)) {
                log.info("currentJobStatus done,context:{}", JSONObject.toJSONString(context));
                return false;
            }
            // 当前子Job是否完成
            String currentChildJobStatus = plcBatchJobService.getChildStatusByBatchNoJobTenant(batchNo, jobType, tenantCode, String.valueOf(shardingItem));
            if (CollectionJobStatusEnum.DONE.name().equals(currentChildJobStatus)) {
                log.info("currentChildJobStatus done,context:{}", JSONObject.toJSONString(context));
                return false;
            }
            // 当前子Job是否执行中
            if (CollectionJobStatusEnum.RUN_ING.name().equals(currentChildJobStatus)) {
                log.info("currentChildJobStatus running,context:{}", JSONObject.toJSONString(context));
                return false;
            }
            if (StringUtils.isBlank(currentJobStatus)) {
                // 初始化父Job
                this.initParentJob(batchNo, jobType, tenantCode);
            }
            // 初始化子Job
            this.initChildJob(batchNo, jobType, shardingItem, tenantCode);
            return true;
        } finally {
            distributedLock.unlock(key);
        }
    }

    @Override
    public String getBatchNo(CollectionContext context) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    @Override
    public List<Long> getData(String batchNo, CollectionContext context) {
        return plcCaseInfoRecordExtMapper.selectIdsByTenant(context.getTenantCode(), context.getShardingTotal(), context.getShardingItem());
    }

    @Override
    public void dealData(CollectionContext context, List<Long> list) {
        // 仅第一个片处理
        int countDept = 0;
        Integer shardingItem = context.getShardingItem();
        if (shardingItem == 0) {
            // 初始化部门redis数据
            countDept = deptAuthService.tryInitDeptAuth();
        }
        // 初始化所有案件的权限数据
        long countCase = caseAuthService.tryInitCaseAuthById(list);
        context.setSuccessDataNum(countDept + countCase);
    }

    @Override
    public void postExecute(CollectionContext context) {
        String batchNo = context.getBatchNo();
        String jobType = context.getCollectionJobEnum().name();
        String tenantCode = context.getTenantCode();
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        Long successDataNum = context.getSuccessDataNum();
        // 更新子Job
        plcBatchJobService.updateChildStatusByBatchNoJobTenant(batchNo, jobType, tenantCode,
                CollectionJobStatusEnum.DONE.name(), successDataNum, String.valueOf(shardingItem));
        log.info("child job done,context:{}", JSONObject.toJSONString(context));
        // lock
        String key = this.getLockKey(context);
        distributedLock.lock(key);
        try {
            List<PlcBatchJobStatusChild> plcBatchJobStatusChildList = plcBatchJobService.selectByBatchNoAndJobTypeAndStatus(batchNo, jobType, tenantCode);
            if (shardingTotal != null && shardingTotal == plcBatchJobStatusChildList.size()) {
                long count = plcBatchJobStatusChildList.stream().mapToLong(PlcBatchJobStatusChild::getCompleteCount).sum();
                // 更新父Job
                plcBatchJobService.updateStatusByBatchNoJobTenant(batchNo, jobType, tenantCode,
                        CollectionJobStatusEnum.DONE.name(), count);
                log.info("job done,context:{}", JSONObject.toJSONString(context));
            }
        } catch (Exception e) {
            log.error("authJob postExecute error,batchNo:{},shardingItem:{}", batchNo, shardingItem, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    @Override
    public int dataSplitQuantity() {
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "不支持单片Job，再次多线程分段，请调整系统代码！");
    }

    /**
     * 获取锁Key
     *
     * @param context 上下文
     * @return String lockKey
     */
    public String getLockKey(CollectionContext context) {
        return RedisConstant.REDIS_KEY_PREFIX + context.getCollectionJobEnum().name() + "_" + context.getTenantCode() + "_" + context.getBatchNo();
    }

}
