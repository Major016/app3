package cn.caijiajia.collectionengine.service;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.collectionengine.bo.CaseDecisionContext;
import cn.caijiajia.collectionengine.bo.CaseInfoBo;
import cn.caijiajia.collectionengine.common.constant.CaseDecisionStatusEnum;
import cn.caijiajia.collectionengine.common.constant.JobStatusEnum;
import cn.caijiajia.collectionengine.common.constant.JobTypeEnum;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionEmptyDetail;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionEmptyDetailExample;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionEmptyTask;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionEmptyTaskExample;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushCustomerInfoDfExample;
import cn.caijiajia.collectionengine.dto.AddEmptyTaskRequest;
import cn.caijiajia.collectionengine.dto.EmptyTaskRequest;
import cn.caijiajia.collectionengine.enums.ErrorResponseEnum;
import cn.caijiajia.collectionengine.form.PageBean;
import cn.caijiajia.collectionengine.job.CaseDecisionEmptyInitTask;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionEmptyDetailMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionEmptyTaskMapper;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushCustomerInfoDfMapper;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ExecutionException;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/12/13 13:33
 */
@Slf4j
@Service
public class CollectionEmptyTaskService {

    @Autowired
    private CollectionEmptyTaskMapper collectionEmptyTaskMapper;

    @Autowired
    private AdsAppCollectPushCustomerInfoDfMapper adsAppCollectPushCustomerInfoDfMapper;

    @Autowired
    private CaseDecisionFactsService caseDecisionFactsService;

    @Autowired
    private CollectionEmptyDetailMapper collectionEmptyDetailMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private BizFlowService bizFlowService;

    @Autowired
    private CaseDecisionEmptyInitTask caseDecisionEmptyInitTask;

    public Object getBizKey(){
        return configs.getBizHtmlConfig();
    }

    public PageBean<CollectionEmptyTask> queryEmptyTask(EmptyTaskRequest req) {
        PageHelper.startPage(req.getPageNo(), req.getPageSize());
        CollectionEmptyTaskExample example = new CollectionEmptyTaskExample();
        example.setOrderByClause("id desc");
        CollectionEmptyTaskExample.Criteria criteria = example.createCriteria();
        criteria.andTaskTypeEqualTo(JobTypeEnum.EMPTY_JOB_PARENT.name());
        if (StringUtils.isNotBlank(req.getTaskId())) {
            criteria.andTaskIdEqualTo(req.getTaskId());
        }
        if(StringUtils.isNotBlank(req.getStatus())){
            criteria.andStatusEqualTo(req.getStatus());
        }
        if (StringUtils.isNotBlank(req.getCreatedBy())) {
            criteria.andCreatedByLike(req.getCreatedBy() + "%");
        }
        if (StringUtils.isNotBlank(req.getBeginTime())) {
            Date startDate = DateUtils.parseDateTime(req.getBeginTime(), DateUtils.YMDHMS2);
            criteria.andCreatedAtGreaterThanOrEqualTo(startDate);
        }
        if (StringUtils.isNotBlank(req.getEndTime())) {
            Date endDate = DateUtils.parseDateTime(req.getEndTime(), DateUtils.YMDHMS2);
            criteria.andCreatedAtLessThanOrEqualTo(endDate);
        }

        List<CollectionEmptyTask> collectionEmptyTaskList=collectionEmptyTaskMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(collectionEmptyTaskList)){
            return new PageBean<>();
        }
        collectionEmptyTaskList.forEach(item->{
            item.setCreatedAt(item.getCreatedAt());
        });
        PageInfo<CollectionEmptyTask> pageResult = new PageInfo<>(collectionEmptyTaskList);
        PageBean<CollectionEmptyTask> pageBean = new PageBean<>();
        pageBean.setData(pageResult.getList());
        pageBean.setRecordTotalCount(pageResult.getTotal());
        return pageBean;
    }


    public void addEmptyTask(AddEmptyTaskRequest req) {

            //页面单位为元，系统单位为分，做转化
            BigDecimal overDueAmountBegin=req.getOverDueAmountBegin()==null?null:req.getOverDueAmountBegin().movePointRight(2);
            BigDecimal overDueAmountEnd=req.getOverDueAmountEnd()==null?null:req.getOverDueAmountEnd().movePointRight(2);
            BigDecimal debtAmountBegin=req.getDebtAmountBegin()==null?null:req.getDebtAmountBegin().movePointRight(2);
            BigDecimal debtAmountEnd=req.getDebtAmountEnd()==null?null:req.getDebtAmountEnd().movePointRight(2);
            req.setOverDueAmountBegin(overDueAmountBegin);
            req.setOverDueAmountEnd(overDueAmountEnd);
            req.setDebtAmountBegin(debtAmountBegin);
            req.setDebtAmountEnd(debtAmountEnd);
            CollectionEmptyTaskExample example = new CollectionEmptyTaskExample();
            example.createCriteria().andStatusIn(Arrays.asList(JobStatusEnum.CREATED.name(),JobStatusEnum.PAUSED.name(),JobStatusEnum.RUNNING.name()));
            if(collectionEmptyTaskMapper.countByExample(example)>0){
                throw new CjjClientException(ErrorResponseEnum.TASK_IN_RUNNING.getCode(),
                        ErrorResponseEnum.TASK_IN_RUNNING.getMessage());
            }
            Integer customerCount=getEmptyCustomers(req);
            if(customerCount==0){
                throw new CjjClientException(ErrorResponseEnum.NO_EMPTY_CUSTOMER.getCode(),
                        ErrorResponseEnum.NO_EMPTY_CUSTOMER.getMessage());
            }
        try{
            String taskId=UUID.randomUUID().toString();
            Date date=new Date();
            String batchNo=DateUtils.convert2Str(date)+"001";
            //添加主任务
            CollectionEmptyTask collectionEmptyTask=new CollectionEmptyTask();
            collectionEmptyTask.setTaskId(taskId);
            collectionEmptyTask.setBatchNo(batchNo);
            collectionEmptyTask.setCreatedAt(date);
            collectionEmptyTask.setFlowVersion(req.getFlow_version());
            collectionEmptyTask.setUpdatedAt(date);
            collectionEmptyTask.setCreatedBy(ParameterThreadLocal.getName());
            collectionEmptyTask.setBizKey(req.getFlow_key());
            collectionEmptyTask.setFlowName(req.getFlow_name());
            collectionEmptyTask.setExecTotal(customerCount);
            collectionEmptyTask.setParam(JSON.toJSONString(req));
            collectionEmptyTask.setStatus(JobStatusEnum.CREATED.name());
            collectionEmptyTask.setExecTotal(customerCount);
            collectionEmptyTask.setTaskType(JobTypeEnum.EMPTY_JOB_PARENT.name());
            collectionEmptyTaskMapper.insertSelective(collectionEmptyTask);
             // externalData为批次号+总分片数+taskI
            Integer shardingTotals=configs.getShardingTotals();
            String externalData=batchNo+","+shardingTotals+","+taskId;
            log.info("提交的分片串"+externalData);
            caseDecisionEmptyInitTask.execute(externalData);
        }catch (Exception e){
            log.error("添加空跑任务异常 req:{}",JSON.toJSONString(req),e);
        }

    }


    public Integer getEmptyCustomers (AddEmptyTaskRequest addEmptyTaskRequest){
        AdsAppCollectPushCustomerInfoDfExample example = new AdsAppCollectPushCustomerInfoDfExample();
        example.setOrderByClause("etl_id desc");
        AdsAppCollectPushCustomerInfoDfExample.Criteria criteria = example.createCriteria();
        criteria.andBatchNoEqualTo(DateUtils.convert2Str(new Date())+"001");
        if (CollectionUtils.isNotEmpty(addEmptyTaskRequest.getUids())) {
            criteria.andUidIn(addEmptyTaskRequest.getUids());
        }
        if(Objects.nonNull(addEmptyTaskRequest.getOverDueDayBegin())){
            criteria.andOverdueDaysGreaterThanOrEqualTo(Long.valueOf(addEmptyTaskRequest.getOverDueDayBegin()));
        }
        if(Objects.nonNull(addEmptyTaskRequest.getOverDueDayEnd())){
            criteria.andOverdueDaysLessThanOrEqualTo(Long.valueOf(addEmptyTaskRequest.getOverDueDayEnd()));
        }
        if(Objects.nonNull(addEmptyTaskRequest.getOverDueAmountBegin())){
            criteria.andTotalOverdueAmountGreaterThanOrEqualTo(addEmptyTaskRequest.getOverDueAmountBegin());
        }
        if(Objects.nonNull(addEmptyTaskRequest.getOverDueAmountEnd())){
            criteria.andTotalOverdueAmountLessThanOrEqualTo(addEmptyTaskRequest.getOverDueAmountEnd());
        }
        if(CollectionUtils.isNotEmpty(addEmptyTaskRequest.getOverDueStage())){
            criteria.andOverdueStatusIn(addEmptyTaskRequest.getOverDueStage());
        }
        if(Objects.nonNull(addEmptyTaskRequest.getDebtAmountBegin())){
            criteria.andTotalUnpaidAmountGreaterThanOrEqualTo(addEmptyTaskRequest.getDebtAmountBegin());
        }
        if(Objects.nonNull(addEmptyTaskRequest.getDebtAmountEnd())){
            criteria.andTotalUnpaidAmountLessThanOrEqualTo(addEmptyTaskRequest.getDebtAmountEnd());
        }
        return adsAppCollectPushCustomerInfoDfMapper.countByExample(example);
    }

    /**
     * 执行分案
     *
     * @param caseInfoBo caseInfoBo
     * @param context    context
     */
    public void runDecision(CaseInfoBo caseInfoBo, CaseDecisionContext context) {
        //初始化明细
        CollectionEmptyDetail collectionEmptyDetail = initCollectionEmptyDetail(caseInfoBo);
        collectionEmptyDetailMapper.insertSelective(collectionEmptyDetail);

        caseDecisionFactsService.buildFacts(caseInfoBo);
        //step3 执行分案流程
        runEmptyBizFlow(caseInfoBo, context);
    }


    /**
     * 构建案件DO
     * @param caseInfoBo
     * @return
     */
    public CollectionEmptyDetail initCollectionEmptyDetail(CaseInfoBo caseInfoBo){
        CollectionEmptyDetail collectionEmptyDetail = new CollectionEmptyDetail();
        collectionEmptyDetail.setUid(caseInfoBo.getUid());
        collectionEmptyDetail.setBatchNo(caseInfoBo.getBatchNo());
        collectionEmptyDetail.setCaseId(caseInfoBo.getBatchNo() + "_" + caseInfoBo.getCustomerNo());
        collectionEmptyDetail.setCustomerNo(caseInfoBo.getCustomerNo());
        collectionEmptyDetail.setDecisionTryNum(0);
        collectionEmptyDetail.setCreatedAt(new Date());
        collectionEmptyDetail.setUpdatedAt(new Date());
        collectionEmptyDetail.setTaskId(caseInfoBo.getTaskId());
        collectionEmptyDetail.setStatus(CaseDecisionStatusEnum.CASE_INIT.name());
        collectionEmptyDetail.setDatahubCustomerId(caseInfoBo.getCustomerId());
        return collectionEmptyDetail;
    }

    /**
     * 执行bizFlow
     * 根据空跑修改规则
     *
     * @param caseInfoBo          caseInfoBo
     * @param caseDecisionContext caseDecisionContext
     */
    public void runEmptyBizFlow(CaseInfoBo caseInfoBo, CaseDecisionContext caseDecisionContext) {
        // 建立重试机制
        Retryer<String> retryer = RetryerBuilder.<String>newBuilder()
                .retryIfExceptionOfType(ExecutionException.class)
                .retryIfResult(decisionStatus -> CaseDecisionStatusEnum.CASE_DECISION_FAIL.name().equals(decisionStatus))
                .withStopStrategy(StopStrategies.stopAfterAttempt(caseDecisionContext.getTryNum()))
                .build();
        // 执行决策流
        try {
            retryer.call(() -> {
                BizflowResp bizflowResp = null;
                try {
                    bizflowResp = bizFlowService.runBizFlow(caseInfoBo.getBizKey(), UUID.randomUUID().toString(),
                            caseInfoBo.getFacts());
                } catch (Exception e) {
                    log.error("run emptyBizFlow error,e={}", e);
                }
                // 更新空跑明细表
                return updateEmptyTaskDetail(caseInfoBo, bizflowResp);
            });
        } catch (ExecutionException e) {
            // 遇到该异常也进行重试
        } catch (RetryException e) {
            // 重试次数达到上线会抛出该异常
            log.error("run emptyBizflow retry error,caseId:{},uid:{}", caseInfoBo.getCaseId(), caseInfoBo.getUid(), e);
        }

    }

    /**
     * 根据bizflow执行结果更新空跑明细状态
     */
    public String updateEmptyTaskDetail(CaseInfoBo caseInfoBo, BizflowResp bizflowResp) {
        String decisionStatus = CaseDecisionStatusEnum.CASE_DECISION_FAIL.name();
        // 根据caseId查询案件
        CollectionEmptyDetailExample example = new CollectionEmptyDetailExample();
        example.createCriteria().andCaseIdEqualTo(caseInfoBo.getCaseId()).andTaskIdEqualTo(caseInfoBo.getTaskId());
        List<CollectionEmptyDetail> collectionEmptyDetails = collectionEmptyDetailMapper.selectByExample(example);
        CollectionEmptyDetail collectionEmptyDetail = collectionEmptyDetails.get(0);
        int tryNum = CaseDecisionStatusEnum.CASE_DECISION_FAIL.name().equals(collectionEmptyDetail.getStatus()) ?
                collectionEmptyDetail.getDecisionTryNum() + 1 : collectionEmptyDetail.getDecisionTryNum();
        // 更新分案状态
        CollectionEmptyDetail updateCollectionEmptyDetail = new CollectionEmptyDetail();
        if (bizflowResp != null && BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
            decisionStatus = CaseDecisionStatusEnum.CASE_DECISION_SUCC.name();
            updateCollectionEmptyDetail.setExtendInfo(JSON.toJSONString(bizflowResp.getFacts()));
            updateCollectionEmptyDetail.setExecActionCode((String) Optional.ofNullable(bizflowResp.getFacts().get("sag_cod")).orElse(""));
            updateCollectionEmptyDetail.setRuleCode((String) Optional.ofNullable(bizflowResp.getFacts().get("rul_cod")).orElse(""));
            Object lawyer_letter_code = bizflowResp.getFacts().get("lawyerLetterCode");
            if(Objects.nonNull(lawyer_letter_code) && StringUtils.isNotBlank(lawyer_letter_code.toString())){
                updateCollectionEmptyDetail.setLawyerLetterCode(lawyer_letter_code.toString());
            }
            Object new_flag = bizflowResp.getFacts().get("new_flag");
            if(Objects.nonNull(new_flag) && StringUtils.isNotBlank(new_flag.toString())){
                updateCollectionEmptyDetail.setNewFlag(new_flag.toString());
            }
        }
        updateCollectionEmptyDetail.setId(collectionEmptyDetail.getId());
        updateCollectionEmptyDetail.setStatus(decisionStatus);
        updateCollectionEmptyDetail.setDecisionTryNum(tryNum);
        updateCollectionEmptyDetail.setUpdatedAt(new Date());
        collectionEmptyDetailMapper.updateByPrimaryKeySelective(updateCollectionEmptyDetail);
        return decisionStatus;
    }


    /**
     * 更新job状态及数量
     *
     * @param batchNo
     * @param jobType
     * @param status
     */
    public void updateChildJobStatus(String batchNo, String jobType, JobStatusEnum status, int total,String taskId) {
        CollectionEmptyTaskExample example = new CollectionEmptyTaskExample();
        example.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andTaskTypeEqualTo(jobType)
                .andTaskIdEqualTo(taskId);
        CollectionEmptyTask collectionEmptyTask = new CollectionEmptyTask();
        collectionEmptyTask.setStatus(status.name());
        collectionEmptyTask.setExecTotal(total);
        collectionEmptyTask.setUpdatedAt(new Date());
        collectionEmptyTaskMapper.updateByExampleSelective(collectionEmptyTask, example);
    }
}
