package cn.caijiajia.collectionengine.service.jobtask.impl;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collectionengine.bo.CaseDecisionContext;
import cn.caijiajia.collectionengine.common.constant.JobStatusEnum;
import cn.caijiajia.collectionengine.common.constant.JobTypeEnum;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionEmptyTask;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionEmptyTaskExample;
import cn.caijiajia.collectionengine.dto.AddEmptyTaskRequest;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionEmptyTaskMapper;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushCustomerInfoDfMapper;
import cn.caijiajia.collectionengine.service.CollectionEmptyTaskService;
import cn.caijiajia.collectionengine.service.executor.CaseDecisionHtmlEmptyExecutor;
import cn.caijiajia.collectionengine.service.jobtask.JobTask;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.collectionengine.common.constant.DistributeLockConstant.CASE_DECISION_EMPTY_JOB_LOCK;
import static cn.caijiajia.collectionengine.common.constant.JobStatusEnum.DONE;
import static cn.caijiajia.collectionengine.common.constant.JobStatusEnum.RUNNING;

/**
 * @author feiyang.duan
 * 页面空跑功能
 * @version 1.0
 */
@Service
@Slf4j
public class CaseDecisionHtmlEmptyJobTaskImpl implements JobTask<CaseDecisionContext> {

    @Autowired
    private BatchExecutorService batchExecutorService;

    @Autowired
    private CaseDecisionHtmlEmptyExecutor caseDecisionHtmlEmptyExecutor;

    @Resource
    private DistributedLock distributedLock;

    @Resource
    private AdsAppCollectPushCustomerInfoDfMapper adsAppCollectPushCustomerInfoDfMapper;

    @Autowired
    private CollectionEmptyTaskMapper collectionEmptyTaskMapper;

    @Autowired
    private CollectionEmptyTaskService collectionEmptyTaskService;

    @Override
    public void run(CaseDecisionContext caseDecisionContext) {

        //查询未完成的父job
        CollectionEmptyTaskExample collectionEmptyTaskExample=new CollectionEmptyTaskExample();
        collectionEmptyTaskExample.createCriteria().andTaskTypeEqualTo(JobTypeEnum.EMPTY_JOB_PARENT.name()).andBatchNoEqualTo(caseDecisionContext.getBatchNo()).andStatusEqualTo(JobStatusEnum.CREATED.name());
        List<CollectionEmptyTask> parentJob=collectionEmptyTaskMapper.selectByExampleWithBLOBs(collectionEmptyTaskExample);
        if(CollectionUtils.isEmpty(parentJob)){
            log.info("分案空跑父jobType还未初始化,job不执行");
            return;
        }
        AddEmptyTaskRequest addEmptyTaskRequest = JSON.parseObject(parentJob.get(0).getParam(), AddEmptyTaskRequest.class);
        caseDecisionContext.setAddEmptyTaskRequest(addEmptyTaskRequest);
        caseDecisionContext.setTaskId(parentJob.get(0).getTaskId());
        caseDecisionContext.setBizKey(parentJob.get(0).getBizKey());
        // 设置job类型
        caseDecisionContext.setJobType(this.getJobType().name() + "_" + caseDecisionContext.getShardingItem() + "_" + caseDecisionContext.getShardingTotal());
        //查询所有
        if (!this.isExecute(caseDecisionContext)) {
            return;
        }
        batchExecutorService.execute(caseDecisionHtmlEmptyExecutor, caseDecisionContext);
        // 后置处理
        postExecute(caseDecisionContext);
    }

    @Override
    public JobTypeEnum getJobType() {
        return JobTypeEnum.EMPTY_JOB_CHILD;
    }

    @Override
    public boolean isExecute(CaseDecisionContext caseDecisionContext) {
        String batchNo = caseDecisionContext.getBatchNo();
        String jobType = caseDecisionContext.getJobType();
        String lockKey = CASE_DECISION_EMPTY_JOB_LOCK + jobType + caseDecisionContext.getBatchNo();
        distributedLock.lock(lockKey);
        try {
            //  查询job是否被初始化
            CollectionEmptyTaskExample collectionEmptyTaskExample=new CollectionEmptyTaskExample();
            collectionEmptyTaskExample.createCriteria().andTaskIdEqualTo(caseDecisionContext.getTaskId()).andBatchNoEqualTo(batchNo).andTaskTypeEqualTo(jobType);
            List<CollectionEmptyTask> childJob = collectionEmptyTaskMapper.selectByExample(collectionEmptyTaskExample);

            if (CollectionUtils.isEmpty(childJob)) {
                log.info("分案空跑jobType={}还未初始化,job不执行", jobType);
                return false;
            }

            // 判断job状态
            if (Objects.equals(childJob.get(0).getStatus(), DONE.name())) {
                log.info("分案空跑jobType={}状态为{},job不执行", jobType, childJob.get(0).getStatus());
                return false;
            }

            // 判断job状态
            if(Objects.equals(childJob.get(0).getStatus(), RUNNING.name())){
                return false;
            }

            AddEmptyTaskRequest addEmptyTaskRequest=caseDecisionContext.getAddEmptyTaskRequest();
            // 查询需要处理的总数
            int batchSum = adsAppCollectPushCustomerInfoDfMapper.countCaseShardingNumWithCondition(batchNo, caseDecisionContext.getShardingTotal(), caseDecisionContext.getShardingItem(),addEmptyTaskRequest.getUids(),addEmptyTaskRequest.getOverDueDayBegin(),
                    addEmptyTaskRequest.getOverDueDayEnd(),addEmptyTaskRequest.getOverDueAmountBegin(),addEmptyTaskRequest.getOverDueAmountEnd(),addEmptyTaskRequest.getOverDueStage(),addEmptyTaskRequest.getDebtAmountBegin(),addEmptyTaskRequest.getDebtAmountEnd());
            caseDecisionContext.setBatchSum(batchSum);
            // 更新job状态为running
            collectionEmptyTaskService.updateChildJobStatus(caseDecisionContext.getBatchNo(), jobType, RUNNING, batchSum,caseDecisionContext.getTaskId());
            return true;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    @Override
    public void postExecute(CaseDecisionContext caseDecisionContext) {
        String jobType = caseDecisionContext.getJobType();
        Integer batchSum = caseDecisionContext.getBatchSum();
        Integer shardingItem = caseDecisionContext.getShardingItem();
        Integer shardingTotal = caseDecisionContext.getShardingTotal();
        // 处理子job状态
        collectionEmptyTaskService.updateChildJobStatus(caseDecisionContext.getBatchNo(), jobType, DONE, batchSum,caseDecisionContext.getTaskId());
        CollectionEmptyTaskExample collectionEmptyTaskExample=new CollectionEmptyTaskExample();
        collectionEmptyTaskExample.createCriteria().andTaskIdEqualTo(caseDecisionContext.getTaskId()).andStatusEqualTo(DONE.name());
        int doneCount=collectionEmptyTaskMapper.countByExample(collectionEmptyTaskExample);
        if(doneCount==caseDecisionContext.getShardingTotal()){
            //更新父job为done状态
            CollectionEmptyTaskExample updateExample=new CollectionEmptyTaskExample();
            updateExample.createCriteria().andTaskIdEqualTo(caseDecisionContext.getTaskId()).andTaskTypeEqualTo(JobTypeEnum.EMPTY_JOB_PARENT.name());
            List<CollectionEmptyTask> collectionEmptyTasks=collectionEmptyTaskMapper.selectByExample(updateExample);
            if(CollectionUtils.isEmpty(collectionEmptyTasks)){
                log.error("未获取到父job taskid:{}",caseDecisionContext.getTaskId());
                return;
            }
            CollectionEmptyTask updateTask=collectionEmptyTasks.get(0);
            updateTask.setStatus(DONE.name());
            collectionEmptyTaskMapper.updateByExample(updateTask,updateExample);
        }
    }


}
