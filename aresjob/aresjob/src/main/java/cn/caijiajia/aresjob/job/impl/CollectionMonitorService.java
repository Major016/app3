package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatus;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusExample;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.service.PlcBatchJobService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 数禾主催监控Job
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class CollectionMonitorService extends CollectionAbstractService<CollectionContext, String> {
    @Resource
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;
    @Resource
    private PlcBatchJobService plcBatchJobService;

    @Override
    public boolean isExecute(CollectionContext context) {
        // Job信息
        String batchNo = context.getBatchNo();
        String jobType = context.getCollectionJobEnum().name();
        String tenantCode = context.getTenantCode();
        // 当前任务是否完成
        String status = plcBatchJobService.getStatusByBatchNoJobTenant(batchNo, jobType, tenantCode);
        if (CollectionJobStatusEnum.DONE.name().equals(status)
                || CollectionJobStatusEnum.RUN_ING.name().equals(status)) {
            log.info("current job running or done,status:{}", status);
            return false;
        }
        // 依赖Job是否完成
        List<String> dependenceCollectionJobs = context.getDependenceCollectionJobs();
        if (CollectionUtils.isEmpty(dependenceCollectionJobs)) {
            log.info("dependenceCollectionJobs is empty,jobType:{}", context.getCollectionJobEnum());
            return true;
        }
        int dependenceJobSize = dependenceCollectionJobs.size();
        // 判断前置依赖job是否完成
        PlcBatchJobStatusExample example = new PlcBatchJobStatusExample();
        example.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                .andJobTypeIn(dependenceCollectionJobs)
                .andStatusEqualTo(CollectionJobStatusEnum.DONE.toString())
                .andTenantCodeEqualTo(context.getTenantCode());
        int count = plcBatchJobStatusMapper.countByExample(example);
        return dependenceJobSize == count;
    }

    @Override
    public String getBatchNo(CollectionContext context) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    @Override
    public List<String> getData(String batchNo, CollectionContext context) {
        return Collections.emptyList();
    }

    @Override
    public void dealData(CollectionContext context, List<String> list) {
    }

    @Override
    public void postExecute(CollectionContext context) {
        // Job信息
        String batchNo = context.getBatchNo();
        String jobType = context.getCollectionJobEnum().name();
        String tenantCode = context.getTenantCode();
        // 当前任务状态
        String status = plcBatchJobService.getStatusByBatchNoJobTenant(batchNo, jobType, tenantCode);
        if (StringUtils.isBlank(status)) {
            // 写入当前任务完成
            PlcBatchJobStatus plcBatchJobStatus = this.initParentJob(batchNo, jobType, CollectionJobStatusEnum.DONE.name(), tenantCode);
            log.info("job done,jobType:{},id:{}", jobType, plcBatchJobStatus.getId());
            return;
        }
        // 非done更新为done
        if (CollectionJobStatusEnum.DONE.name().equals(status)) {
            log.info("job already done,jobType:{},status:{}", jobType, status);
            return;
        }
        plcBatchJobService.updateStatusByBatchNoJobTenant(batchNo, jobType, tenantCode, CollectionJobStatusEnum.DONE.toString(), 0L);
    }

    @Override
    public int dataSplitQuantity() {
        return 0;
    }
}
