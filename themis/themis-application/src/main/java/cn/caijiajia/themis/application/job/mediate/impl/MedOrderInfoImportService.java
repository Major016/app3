package cn.caijiajia.themis.application.job.mediate.impl;

import cn.caijiajia.collectionbase.enums.DataTag;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.job.mediate.MedAbstractService;
import cn.caijiajia.themis.application.utils.UniqueNoUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.JobStatus;
import cn.caijiajia.themis.domain.enums.MedAllotStatusEnum;
import cn.caijiajia.themis.infrastructure.collectionchannel.mapper.AdsAppCollectPushMedOrderInfoDfMapper;
import cn.caijiajia.themis.infrastructure.collectionchannel.pojo.AdsAppCollectPushMedOrderInfoDf;
import cn.caijiajia.themis.infrastructure.collectionchannel.pojo.AdsAppCollectPushMedOrderInfoDfExample;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusChildMapper;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusMapper;
import cn.caijiajia.themis.infrastructure.themis.mapper.MedOrderInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import java.util.*;

/**
 * 订单信息导入
 */
@Service
@Slf4j
public class MedOrderInfoImportService extends MedAbstractService<MedContext, Long> {
    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private MedCaseInfoDAO medCaseInfoDAO;

    @Autowired
    private AdsAppCollectPushMedOrderInfoDfMapper adsAppCollectPushMedOrderInfoDfMapper;

    @Autowired
    private MedOrderInfoMapper medOrderInfoMapper;
    @Autowired
    private BatchJobStatusChildMapper batchJobStatusChildMapper;
    @Autowired
    private BatchJobStatusMapper batchJobStatusMapper;

    /**
     * 批量操作
     */
    @Autowired
    private MedBatchService medBatchService;
    /**
     * 是否执行
     * @param medContext MedContext
     * @return boolean
     */
    @Override
    public boolean isExecute(MedContext medContext) {

        String key = getRedisKey(medContext);
        try{
            distributedLock.lock(key);
            //判断依赖job是否产出
            int doneNum = getDependenceNumByBatchNoJobChannel(medContext.getBatchNo(),medContext.getDependenceJobs(), medContext.getChannel());
            if(medContext.getDependenceJobs().size()!=doneNum){
                log.info("未产出数据:{}，跳过",medContext.getDependenceJobs());
                return false;
            }
            //判断当前job的状态
            String status = getStatusByBatchNoJobChannel(medContext.getBatchNo(),medContext.getMedJobTypeEnum().name(),medContext.getChannel());
            if(StringUtil.isBlank(status)){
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
     * 获取batchNo
     * @param context context
     * @return String
     */
    @Override
    public String getBatchNo(MedContext context) {
        String batchNo = UniqueNoUtil.getTodayBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    /**
     * 获取数据
     * @param batchNo batchNo
     * @param context context
     * @return List<Long>
     */
    @Override
    public List<Long> getData(String batchNo, MedContext context) {
        List<Long> idList;
        if (Objects.equals(context.getShardingTotal(), 1) || Objects.equals(context.getShardingTotal(), 0)) {
            idList=medCaseInfoDAO.querySuccessId(batchNo,context.getChannel());
        }else{
            idList=medCaseInfoDAO.querySuccessIdBySharding(batchNo,context.getChannel(),context.getShardingTotal(),context.getShardingItem());
        }
        return idList;
    }

    /**
     * 处理数据
     * @param context context
     * @param list list
     */
    @Override
    public void dealData(MedContext context, List<Long> list) {
        log.info("订单导入数据dealData-{}",list.size());
        List<MedOrderInfo> batchInsert = new ArrayList<>();
        List<MedOrderInfo> batchUpdate = new ArrayList<>();
        for (Long id : list){
            MedCaseInfo medCaseInfo = medCaseInfoDAO.selectByPrimaryKey(id);
            AdsAppCollectPushMedOrderInfoDfExample example = new AdsAppCollectPushMedOrderInfoDfExample();
            example.createCriteria().andBatchNoEqualTo(medCaseInfo.getBatchNo())
                    .andChannelEqualTo(medCaseInfo.getChannel())
                    .andChannelCustNoEqualTo(medCaseInfo.getChannelCustNo());
            List<AdsAppCollectPushMedOrderInfoDf> adsOrderList = adsAppCollectPushMedOrderInfoDfMapper.selectByExample(example);
            if(CollectionUtils.isEmpty(adsOrderList)){
                continue;
            }
            MedOrderInfoExample orderInfoExample = new MedOrderInfoExample();
            orderInfoExample.createCriteria().andMedSerialEqualTo(medCaseInfo.getMedSerial());
            List<MedOrderInfo> orderList = medOrderInfoMapper.selectByExample(orderInfoExample);

            adsOrderList.forEach(adsOrder->{
                int isSuccess = 0;
                try{
                    //判断当前订单中是否有
                    Optional<MedOrderInfo> optional = orderList.stream().filter(order->(order.getChannelCustNo().equals(adsOrder.getChannelCustNo())
                            &&order.getChannel().equals(adsOrder.getChannel())
                            &&order.getOrderNo().equals(adsOrder.getOrderNo()))).findFirst();
                    if(optional.isPresent()){//存在
                        //判断批次号是否一样
                        MedOrderInfo optOrder = optional.get();
                        if(!optOrder.getBatchNo().equals(adsOrder.getBatchNo())){
                            optOrder.setBatchNo(adsOrder.getBatchNo());
                            optOrder.setUpdatedAt(new Date());
                            optOrder.setLastRepaymentTime(adsOrder.getLastRepaymentTime());
                            optOrder.setOrderStatus(adsOrder.getOrderStatus());
                            optOrder.setOverdueStatus(adsOrder.getOverdueStatus());
                            optOrder.setOverdueDays(adsOrder.getOverdueDays());
                            optOrder.setTotalStage(adsOrder.getTotalStage());
                            batchUpdate.add(optOrder);
                            isSuccess = 1;
                        }else{
                            isSuccess = 2;
                        }
                    }else{//不存在
                        Date date = new Date();
                        MedOrderInfo orderInfo = new MedOrderInfo();
                        BeanUtils.copyProperties(adsOrder,orderInfo);
                        orderInfo.setId(null);
                        orderInfo.setCreatedAt(date);
                        orderInfo.setUpdatedAt(date);
                        orderInfo.setMedSerial(medCaseInfo.getMedSerial());
                        if(MedAllotStatusEnum.ALLOT.name().equals(medCaseInfo.getAllotStatus())){
                            orderInfo.setDataTag(DataTag.med_append.name());
                        }else{
                            orderInfo.setDataTag(DataTag.med_filing.name());
                        }
                        batchInsert.add(orderInfo);
                        isSuccess=1;
                    }
                }catch (Exception e){
                    log.warn("保存订单处理异常-{}",e);
                    isSuccess = 0;
                }
                if(isSuccess==0){
                    context.getErrorCount().incrementAndGet();
                }

            });
        }
       //批量操作
        medBatchService.medOrderInfoBatchImport(batchInsert,batchUpdate,context);
        if (context.getErrorCount().intValue() > 0) {
            log.error("保存订单job有异常案件，分片号={}，失败数量={}", context.getShardingItem(), context.getErrorCount().intValue());
        }
    }

    /**
     * 后置处理
     * @param medContext medContext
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
        if (medContext.getErrorCount().intValue() >0) {
            childJob.setStatus(JobStatus.PAUSED.name());
        }else{
            childJob.setStatus(JobStatus.DONE.name());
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

        distributedLock.lock(key);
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
     * 分片数量
     * @return 分片数量
     */
    @Override
    public int dataSplitQuantity() {
        return 2000;
    }

    /**
     * redis key
     * @param medContext medContext
     * @return redis key
     */
    public String getRedisKey(MedContext medContext){

        return Constants.THEMIS+Constants.COLON_EN + medContext.getMedJobTypeEnum().name() + "_" + medContext.getChannel();
    }
}
