package cn.caijiajia.themis.application.job.mediate.impl;

import cn.caijiajia.aresplus.dto.resp.rule.RuleCodeResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectionbase.enums.RuleCategory;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.framework.global.Env;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.feginClient.CollectionFeignClient;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.job.mediate.MedAbstractService;
import cn.caijiajia.themis.application.utils.UniqueNoUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.dto.vo.med.MedBizFlowInfoVo;
import cn.caijiajia.themis.infrastructure.collectionchannel.mapper.AdsAppCollectPushMedBatchResultDfMapper;
import cn.caijiajia.themis.infrastructure.collectionchannel.mapper.AdsAppCollectPushMedCustomerInfoDfMapper;
import cn.caijiajia.themis.infrastructure.collectionchannel.mapper.AdsAppCollectPushMedCustomerInputItemDfMapper;
import cn.caijiajia.themis.infrastructure.collectionchannel.mapper.AdsAppCollectPushMedOrderInfoDfMapper;
import cn.caijiajia.themis.infrastructure.collectionchannel.pojo.*;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseResultInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusChildMapper;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusMapper;
import cn.caijiajia.themis.infrastructure.themis.mapper.MedCaseResultInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import cn.hutool.core.date.DateUtil;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 调解策略分案
 */
@Service
@Slf4j
public class MedDecisionService extends MedAbstractService<MedContext, MedCaseResultInfo> {

    @Autowired
    private AdsAppCollectPushMedBatchResultDfMapper adsAppCollectPushMedBatchResultDfMapper;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private MedCaseResultInfoMapper medCaseResultInfoMapper;
    @Autowired
    private AdsAppCollectPushMedCustomerInfoDfMapper appCollectPushMedCustomerInfoDfMapper;
    @Autowired
    MedCaseResultInfoDAO medCaseResultInfoDAO;
    @Autowired
    private BatchJobStatusChildMapper batchJobStatusChildMapper;

    @Autowired
    private BatchJobStatusMapper batchJobStatusMapper;
    @Resource
    private Configs configs;
    @Autowired
    private AppInfo appInfo;
    @Autowired
    private AdsAppCollectPushMedCustomerInputItemDfMapper inputItemDfMapper;

    @Autowired
    private CollectionengineFeignClient collectionengineFeignClient;
    @Autowired
    private AdsAppCollectPushMedOrderInfoDfMapper orderInfoDfMapper;
    @Autowired
    private CollectionFeignClient collectionFeignClient;
    @Autowired
    private MedBatchService medBatchService;

    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;

    /**
     * 是否执行
     * @param medContext
     * @return
     */
    @Override
    public boolean isExecute(MedContext medContext) {
        //加锁
        String key = getRedisKey(medContext);
        boolean isLock = distributedLock.tryLockV1(key, 1000, -1);
        if (!isLock) {
            log.debug("get lock fail:{}", key);
            return false;
        }
        try {
            // 判断依赖job是否执行
            int doneNum = super.getDependenceNumByBatchNoJobChannel(medContext.getBatchNo(), medContext.getDependenceJobs(), medContext.getChannel());
            if (medContext.getDependenceJobs().size() != doneNum) {
                log.info("未产出数据:{}，跳过", medContext.getDependenceJobs());
                return false;
            }
            //判断当前job的状态
            String status = getStatusByBatchNoJobChannel(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getChannel());
            if(StringUtil.isBlank(status)){
                //初始化数据到med_case_result_info表
                AdsAppCollectPushMedCustomerInfoDfExample customerInfoDfExample = new AdsAppCollectPushMedCustomerInfoDfExample();
                customerInfoDfExample.createCriteria().andBatchNoEqualTo(medContext.getBatchNo()).andChannelEqualTo(medContext.getChannel());
                List<AdsAppCollectPushMedCustomerInfoDf> customerInfoDfs = appCollectPushMedCustomerInfoDfMapper.selectByExample(customerInfoDfExample);
                if(CollectionUtils.isEmpty(customerInfoDfs)){
                    initParentJobDone(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getChannel());
                    log.info("dp无数据，跳过");
                    return false;
                }
                List<MedCaseResultInfo> medCaseList = new ArrayList<>();
                customerInfoDfs.forEach(customerInfoDf -> {
                    MedCaseResultInfo medCaseResultInfo = new MedCaseResultInfo();
                    medCaseResultInfo.setBatchNo(customerInfoDf.getBatchNo());
                    medCaseResultInfo.setChannel(customerInfoDf.getChannel());
                    medCaseResultInfo.setChannelCustNo(customerInfoDf.getChannelCustNo());
                    medCaseResultInfo.setStatus(MedCseResultStatusEnum.INIT.name());
                    medCaseList.add(medCaseResultInfo);
                });
                //批量插入
                medBatchService.medCaseResultBatchInsert(medCaseList);
                //初始化父任务
                initParentJob(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getChannel());
            }else if(JobStatus.DONE.name().equals(status)){
                log.info("任务已完成，跳过");
                return false;
            }
            //判断当前子job是否完成
            String childStatus = getChildStatusByBatchNoJobChannel(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getChannel(),medContext.getShardingItem()+"");
            if(StringUtil.isBlank(childStatus)){
                //初始化子任务
                initChildJob(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getShardingItem(),medContext.getChannel());
                log.info("initChildJob, getShardingItem:{}",medContext.getShardingItem());
                return true;
            }else if(JobStatus.DONE.name().equals(childStatus)){
                log.info("子任务已完成，跳过");
                return false;
            }else if(JobStatus.RUNNING.name().equals(childStatus)){
                log.info("子任务运行中，跳过");
                return false;
            }else if(JobStatus.PAUSED.name().equals(childStatus)){
                //恢复子任务
                updateChildJobStatus(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getShardingItem(),medContext.getChannel(),JobStatus.RUNNING.name());
                log.info("恢复子任务");
                return true;
            }
        }finally {
            distributedLock.unlock(key);
        }
        return false;
    }

    /**
     * 获取批次号
     * @param context
     * @return
     */
    @Override
    public String getBatchNo(MedContext context) {
        String batchNo = UniqueNoUtil.getTodayBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    /**
     * 获取数据
     * @param batchNo 批次号
     * @param context 上下文
     * @return
     */
    @Override
    public List<MedCaseResultInfo> getData(String batchNo, MedContext context) {
        List<MedCaseResultInfo> caseList;
        if (Objects.equals(context.getShardingTotal(), 1) || Objects.equals(context.getShardingTotal(), 0)) {
            caseList=medCaseResultInfoDAO.queryAllIdAllot(batchNo,context.getChannel());
        }else{
            caseList=medCaseResultInfoDAO.queryAllIdAllotBySharding(batchNo,context.getChannel(),context.getShardingTotal(),context.getShardingItem());
        }
        return caseList;
    }

    /**
     * 处理数据
     * @param context
     * @param list
     */
    @Override
    public void dealData(MedContext context, List<MedCaseResultInfo> list) {
        ResponseEntity<List<RuleCodeResponse>> ruleEntity =  aresPlusFeignClient.getRuleCodesByType(RuleCategory.MEDIATION.name());

        List<MedCaseResultInfo> batchUpdate = new ArrayList<>();
        for (MedCaseResultInfo  medCaseResultInfo: list){
            try{
                MedBizFlowInfoVo medBizFlowInfoVo =runbizflow(medCaseResultInfo);
                //新户
                if(medBizFlowInfoVo.getIsAllot()&&MedStrategyNewFlagEnum.NEW.toString().equals(medBizFlowInfoVo.getNewFlag())){
                    //判断规则码是否在现有配置中
                    if(ruleEntity.getBody().stream().anyMatch(ruleCodeResponse -> ruleCodeResponse.getRuleCode().equals(medBizFlowInfoVo.getRuleCode()))){
                        medCaseResultInfo.setStatus(MedCseResultStatusEnum.SUCCESS.name());
                    }else{
                        medCaseResultInfo.setStatus(MedCseResultStatusEnum.UNALLOT.name());
                        medCaseResultInfo.setFailReason(ResponseCode.MED_BIZFLOW_RULECODE_ERROR.getMsg());
                    }
                    medCaseResultInfo.setRuleCode(medBizFlowInfoVo.getRuleCode());
                    if(StringUtil.isNotBlank(medBizFlowInfoVo.getExpireDate())){
                        medCaseResultInfo.setExpiryDate(DateUtil.parseDate(medBizFlowInfoVo.getExpireDate()).toJdkDate());
                    }
                }else if(medBizFlowInfoVo.getIsAllot()&&MedStrategyNewFlagEnum.OLD_NO_ALLOT.toString().equals(medBizFlowInfoVo.getNewFlag())){//老户不重分
                    medCaseResultInfo.setStatus(MedCseResultStatusEnum.SUCCESS.name());
                    medCaseResultInfo.setRuleCode(medBizFlowInfoVo.getRuleCode());
                    if(StringUtil.isNotBlank(medBizFlowInfoVo.getExpireDate())){
                        medCaseResultInfo.setExpiryDate(DateUtil.parseDate(medBizFlowInfoVo.getExpireDate()).toJdkDate());
                    }
                }else if(medBizFlowInfoVo.getIsAllot()&&MedStrategyNewFlagEnum.OLD_ALLOT.toString().equals(medBizFlowInfoVo.getNewFlag())){//老户重分
                    medCaseResultInfo.setStatus(MedCseResultStatusEnum.UNALLOT.name());
                    medCaseResultInfo.setFailReason(medBizFlowInfoVo.getNewFlag());
                }else{
                    medCaseResultInfo.setStatus(MedCseResultStatusEnum.UNALLOT.name());
                    medCaseResultInfo.setFailReason(medBizFlowInfoVo.getRefuseMsg());
                }
                medCaseResultInfo.setSmsTpl(medBizFlowInfoVo.getSmsTpl());
                medCaseResultInfo.setSagCod(medBizFlowInfoVo.getSagCod());
                medCaseResultInfo.setNewFlag(medBizFlowInfoVo.getNewFlag());
                medCaseResultInfo.setUpdatedAt(new Date());
                batchUpdate.add(medCaseResultInfo);
            }catch (Exception e){
                context.getErrorCount().incrementAndGet();
                log.error("调解规则分案失败",e);
                medCaseResultInfo.setStatus(MedCseResultStatusEnum.FAIL.name());
                medCaseResultInfo.setUpdatedAt(new Date());
                medCaseResultInfo.setFailReason(ResponseCode.MED_BIZFLOW_ERROR.getMsg());
                medCaseResultInfoMapper.updateByPrimaryKeySelective(medCaseResultInfo);
            }
        }
        //批量更新
        medBatchService.medCaseResultBatchUpdate(batchUpdate, context);

        if (context.getErrorCount().intValue() > 0) {
            log.error("获取分案策略结果job有异常案件，分片号={}，失败数量={}", context.getShardingItem(), context.getErrorCount().intValue());
        }
    }

    /**
     * 后缀处理
     * @param medContext 上下文对象
     */
    @Override
    public void postExecute(MedContext medContext) {
        // 更新子job状态
        BatchJobStatusChildExample childExample = new BatchJobStatusChildExample();
        childExample.createCriteria().andBatchNoEqualTo(medContext.getBatchNo())
                .andJobTypeEqualTo(medContext.getMedJobTypeEnum().name())
                .andChannelEqualTo(medContext.getChannel())
                .andShardingItemEqualTo(medContext.getShardingItem() + "");
        List<BatchJobStatusChild> batchJobStatusChildrens = batchJobStatusChildMapper.selectByExample(childExample);
        BatchJobStatusChild childJob = batchJobStatusChildrens.get(0);
        if (medContext.getErrorCount().intValue() < configs.getMedDecisionErrorNum()) {//10可配置
            childJob.setStatus(JobStatus.DONE.name());
        }else{
            childJob.setStatus(JobStatus.PAUSED.name());
        }
        Date now = new Date();
        int succTotal=childJob.getSuccTotal()+medContext.getCompleteCount().intValue();
        childJob.setSuccTotal(succTotal);
        childJob.setFailedTotal(medContext.getErrorCount().intValue());
        childJob.setUpdatedAt(now);
        batchJobStatusChildMapper.updateByPrimaryKeySelective(childJob);

        // 更新父job状态
        // 分布式lock
        String key = getRedisKey(medContext);
        boolean isLock = distributedLock.tryLockV1(key, 1000, -1);
        if (!isLock) {
            log.debug("get lock fail:{}", key);
            return;
        }
        try {
            // 查询子job状态为DONE的数量是否和shardingTotal相等
            childExample.clear();
            childExample.createCriteria().andBatchNoEqualTo(medContext.getBatchNo())
                    .andJobTypeEqualTo(medContext.getMedJobTypeEnum().name())
                    .andChannelEqualTo(medContext.getChannel())
                    .andStatusEqualTo(JobStatus.DONE.name());
            List<BatchJobStatusChild> childList = batchJobStatusChildMapper.selectByExample(childExample);

            if (childList.size() == medContext.getShardingTotal()) {
                BatchJobStatusExample parentExample = new BatchJobStatusExample();
                parentExample.createCriteria().andBatchNoEqualTo(medContext.getBatchNo())
                        .andChannelEqualTo(medContext.getChannel())
                        .andJobTypeEqualTo(medContext.getMedJobTypeEnum().name());
                List<BatchJobStatus> parentJobs = batchJobStatusMapper.selectByExample(parentExample);
                BatchJobStatus parentJobStatus = parentJobs.get(0);
                if(!Objects.equals(parentJobStatus.getStatus(), JobStatus.DONE.name())){
                    int successNum = childList.stream().mapToInt(BatchJobStatusChild::getSuccTotal).sum();
                    int failNum = childList.stream().mapToInt(BatchJobStatusChild::getFailedTotal).sum();
                    // 更新父job
                    parentJobStatus.setStatus(JobStatus.DONE.name());
                    parentJobStatus.setTotal(successNum + failNum);
                    parentJobStatus.setSuccTotal(successNum);
                    parentJobStatus.setFailedTotal(failNum);
                    parentJobStatus.setUpdatedAt(new Date());
                    parentJobStatus.setCompleteTime(now);
                    batchJobStatusMapper.updateByPrimaryKeySelective(parentJobStatus);
                }
            }
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 分配大小
     * @return int
     */
    @Override
    public int dataSplitQuantity() {
        return 2000;
    }

    /**
     * 获取rediskey
     * @param medContext 上下文对象
     * @return String
     */
    public String getRedisKey(MedContext medContext){

        return Constants.THEMIS+Constants.COLON_EN + medContext.getMedJobTypeEnum().name() + "_" + medContext.getChannel();
    }

    /**
     * 构建输入项Map
     * 此方法主要用于将调解结果信息对象转换为Map形式，便于后续处理
     * 通过这种方式，可以更灵活地管理和访问数据
     *
     * @param medCaseResultInfo 调解结果信息对象，包含需要转换为Map的各种数据
     * @return 返回一个Map对象，其中包含了输入项的各种属性和值
     */
    public Map<String,Object> bulidInputItem(MedCaseResultInfo medCaseResultInfo){
        //获取dp输入项
        Map<String,Object> inputItem = new HashMap<>();
        AdsAppCollectPushMedCustomerInputItemDfExample inputItemDfExample = new AdsAppCollectPushMedCustomerInputItemDfExample();
        inputItemDfExample.createCriteria().andBatchNoEqualTo(medCaseResultInfo.getBatchNo())
                .andChannelEqualTo(medCaseResultInfo.getChannel()).andChannelCustNoEqualTo(medCaseResultInfo.getChannelCustNo());
        List<AdsAppCollectPushMedCustomerInputItemDf> inputItemDfs =inputItemDfMapper.selectByExample(inputItemDfExample);
        if(!CollectionUtils.isEmpty(inputItemDfs)){
            inputItemDfs.forEach(item->{
                inputItem.put(item.getInputKey(),item.getInputValue());
            });
        }
        //获取订单输入项
        AdsAppCollectPushMedOrderInfoDfExample orderInfoDfExample = new AdsAppCollectPushMedOrderInfoDfExample();
        orderInfoDfExample.createCriteria().andBatchNoEqualTo(medCaseResultInfo.getBatchNo())
                .andChannelEqualTo(medCaseResultInfo.getChannel())
                .andChannelCustNoEqualTo(medCaseResultInfo.getChannelCustNo());
        List<AdsAppCollectPushMedOrderInfoDf> orderInfoDfs = orderInfoDfMapper.selectByExample(orderInfoDfExample);
        if(!CollectionUtils.isEmpty(orderInfoDfs)){
            inputItem.put(Constants.PRODUCT_TYPE,orderInfoDfs.stream().map(AdsAppCollectPushMedOrderInfoDf::getOrderType).distinct()
                    .collect(Collectors.joining(",")));
        }
        //查询12个透传输入项
        Map<String, Object> collectionKey = collectionFeignClient.getMediateByUid(medCaseResultInfo.getChannelCustNo());
        if(!CollectionUtils.isEmpty(collectionKey)){
            inputItem.putAll(collectionKey);
        }
        return inputItem;
    }

    /**
     * 执行bizflow
     * @param medCaseResultInfo 调解结果对象
     * @return 返回MedBizFlowInfoVo
     */
    public MedBizFlowInfoVo runbizflow(MedCaseResultInfo medCaseResultInfo){
        MedBizFlowInfoVo medBizFlowInfoVo = new MedBizFlowInfoVo();
        //封装输入项
        Map<String,Object> inputItem =bulidInputItem(medCaseResultInfo);
        //调策略
        if(appInfo.getEnv()== Env.dev||appInfo.getEnv()== Env.pre){
            medBizFlowInfoVo.setIsAllot(true);
            medBizFlowInfoVo.setRuleCode(configs.getCaseDistributeRuleMap().get(Constants.CHANNEL_HUANBEI).get(0));
            medBizFlowInfoVo.setNewFlag(MedStrategyNewFlagEnum.NEW.toString());
            return medBizFlowInfoVo;
        }
        try{
            //调策略
            RunBizFlowReq runBizFlowReq = new RunBizFlowReq();
            runBizFlowReq.setBizSerial(UUID.randomUUID().toString());
            runBizFlowReq.setBizKey(configs.getMedDecisionBizKey());
            runBizFlowReq.setUid(medCaseResultInfo.getChannelCustNo());
            runBizFlowReq.setFacts(inputItem);
            runBizFlowReq.setTenant(StringUtils.isNotBlank(medCaseResultInfo.getChannel()) && !"HB".equals(medCaseResultInfo.getChannel())?  medCaseResultInfo.getChannel(): Constants.DEFAULT_TENANT_CODE);
            RunBizFlowResp runBizFlowResp = collectionengineFeignClient.runBizFlow(runBizFlowReq);
            String isAllot = runBizFlowResp.getFacts().get(Constants.IS_ALLOT)==null?null:runBizFlowResp.getFacts().get(Constants.IS_ALLOT).toString();
            if(StringUtil.isNotBlank(isAllot)){
                if(Constants.ALLOT_TRUE.equals(isAllot)){
                    medBizFlowInfoVo.setIsAllot(true);
                }else {
                    medBizFlowInfoVo.setIsAllot(false);
                }
            }
            //规则码
            String ruleCode = runBizFlowResp.getFacts().get(Constants.RULE_CODE)==null?null:runBizFlowResp.getFacts().get(Constants.RULE_CODE).toString();
            medBizFlowInfoVo.setRuleCode(ruleCode);
            //拒绝信息
            String refuseMsg = runBizFlowResp.getFacts().get(Constants.REFUSE_MSG)==null?null:runBizFlowResp.getFacts().get(Constants.REFUSE_MSG).toString();
            medBizFlowInfoVo.setRefuseMsg(refuseMsg);
            //拒绝码
            String refuseCode = runBizFlowResp.getFacts().get(Constants.REFUSE_CODE)==null?null:runBizFlowResp.getFacts().get(Constants.REFUSE_CODE).toString();
            medBizFlowInfoVo.setRefuseCode(refuseCode);
            //解约到期时间
            String expireDate = runBizFlowResp.getFacts().get(Constants.EXPIRE_DATE)==null?null:runBizFlowResp.getFacts().get(Constants.EXPIRE_DATE).toString();
            medBizFlowInfoVo.setExpireDate(expireDate);
            //新老案
            String newFlag = runBizFlowResp.getFacts().get(Constants.NEW_FLAG)==null?null:runBizFlowResp.getFacts().get(Constants.NEW_FLAG).toString();
            medBizFlowInfoVo.setNewFlag(newFlag);
            //是否发送短信
            String smsTpl = runBizFlowResp.getFacts().get(Constants.SMS_TPL)==null?null:runBizFlowResp.getFacts().get(Constants.SMS_TPL).toString();
            medBizFlowInfoVo.setSmsTpl(smsTpl);
            //客群码
            String sagCod = runBizFlowResp.getFacts().get(Constants.SAG_COD)==null?null:runBizFlowResp.getFacts().get(Constants.SAG_COD).toString();
            medBizFlowInfoVo.setSagCod(sagCod);

            if(medBizFlowInfoVo.getIsAllot()==null){
                log.warn("runbizflow error,runBizFlowResp:{}",runBizFlowResp);
                throw new CjjClientException(ResponseCode.MED_BIZFLOW_EMPTY_ERROR.getCode(),ResponseCode.MED_BIZFLOW_EMPTY_ERROR.getMsg());
            }
            if(medBizFlowInfoVo.getIsAllot()&&StringUtils.isBlank(medBizFlowInfoVo.getNewFlag())){
                log.warn("runbizflow error,runBizFlowResp:{}",runBizFlowResp);
                throw new CjjClientException(ResponseCode.MED_BIZFLOW_EMPTY_ERROR.getCode(),ResponseCode.MED_BIZFLOW_EMPTY_ERROR.getMsg());
            }
            if(medBizFlowInfoVo.getIsAllot()&&MedStrategyNewFlagEnum.NEW.toString().equals(medBizFlowInfoVo.getNewFlag())&&StringUtils.isBlank(medBizFlowInfoVo.getRuleCode())){
                log.warn("runbizflow error,runBizFlowResp:{}",runBizFlowResp);
                throw new CjjClientException(ResponseCode.MED_BIZFLOW_EMPTY_ERROR.getCode(),ResponseCode.MED_BIZFLOW_EMPTY_ERROR.getMsg());
            }
        }catch (CjjClientException cjjClientException){
            throw cjjClientException;
        }catch (Exception e){
            log.warn("runbizflow error,medCaseResultInfo:{}",medCaseResultInfo,e);
            throw new CjjClientException(ResponseCode.MED_BIZFLOW_ERROR.getCode(),ResponseCode.MED_BIZFLOW_ERROR.getMsg());
        }
        return medBizFlowInfoVo;
    }
}
