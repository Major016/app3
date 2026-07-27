package cn.caijiajia.collectionengine.job;

import cn.caijiajia.collectionengine.common.constant.JobStatusEnum;
import cn.caijiajia.collectionengine.common.constant.JobTypeEnum;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionEmptyTask;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionEmptyTaskExample;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionEmptyTaskMapper;
import cn.caijiajia.collectionengine.service.jobtask.impl.CaseDecisionHtmlEmptyJobTaskImpl;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * @author feiyang.duan
 * @version 1.0
 * 描述: 分案空跑初始化任务，只用来初始化caseDecisionEmptyJob的batchStatus
 */
@JobInfo
@Slf4j
public class CaseDecisionEmptyInitTask extends JobExecutor {

    @Autowired
    private CollectionEmptyTaskMapper collectionEmptyTaskMapper;

    @Autowired
    private CaseDecisionHtmlEmptyJobTaskImpl caseDecisionHtmlEmptyJobTask;

    /**
     * 此方法为job平台手动触发
     *
     * @param externalData 传入的参数
     * @return JobCodeMessages.SUCCESS_CODE
     */
    @Override
    public JobResult execute(String externalData) {
        // externalData为批次号+总分片数+taskId
        String[] split = externalData.split(",");
        String batchNo = split[0];
        String shardingTotalS = split[1];
        int shardingTotal = Integer.parseInt(shardingTotalS);
        String taskId=split[2];


        // 先初始化父job
        String parentJobType = caseDecisionHtmlEmptyJobTask.getJobType().name();
        //this.initializeOrModifyJob(batchNo, parentJobType);
        // 初始化子job
        for (int i = 0; i < shardingTotal; i++) {
            String subJobType = parentJobType + "_" + i + "_" + shardingTotal;
            this.initializeOrModifyJob(batchNo, subJobType,taskId);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 初始化或更新状态
     *
     * @param batchNo 批次号
     * @param jobType job类型(名称)初始化
     */
    private void initializeOrModifyJob(String batchNo, String jobType,String taskId) {
        CollectionEmptyTaskExample collectionEmptyTaskExample=new CollectionEmptyTaskExample();
        collectionEmptyTaskExample.createCriteria().andTaskTypeEqualTo(jobType).andBatchNoEqualTo(batchNo).andTaskIdEqualTo(taskId);
        List<CollectionEmptyTask> collectionEmptyTaskList = collectionEmptyTaskMapper.selectByExample(collectionEmptyTaskExample);
        // 不存在则初始化
        if (CollectionUtils.isEmpty(collectionEmptyTaskList)) {
            //初始化子job
            CollectionEmptyTaskExample parentExample=new CollectionEmptyTaskExample();
            parentExample.createCriteria().andTaskIdEqualTo(taskId).andTaskTypeEqualTo(JobTypeEnum.EMPTY_JOB_PARENT.name());
            List<CollectionEmptyTask> parentJobs=collectionEmptyTaskMapper.selectByExample(parentExample);
            if(CollectionUtils.isEmpty(parentJobs)){
                log.error("页面空跑父job未创建 taskId:{}",taskId);
                return;
            }
            initChildTask(batchNo,taskId,jobType,parentJobs.get(0));
        }
    }

    public void initChildTask(String batchNo, String taskId,String jobType, CollectionEmptyTask parentTask){
        CollectionEmptyTask collectionEmptyTask=new CollectionEmptyTask();
        collectionEmptyTask.setTaskId(taskId);
        collectionEmptyTask.setBatchNo(batchNo);
        collectionEmptyTask.setCreatedAt(new Date());
        collectionEmptyTask.setFlowVersion(parentTask.getFlowVersion());
        collectionEmptyTask.setUpdatedAt(new Date());
        collectionEmptyTask.setCreatedBy(ParameterThreadLocal.getName());
        collectionEmptyTask.setBizKey(parentTask.getBizKey());
        collectionEmptyTask.setFlowName(parentTask.getFlowName());
        collectionEmptyTask.setStatus(JobStatusEnum.CREATED.name());
        collectionEmptyTask.setTaskType(jobType);
        collectionEmptyTaskMapper.insertSelective(collectionEmptyTask);
    }
}
