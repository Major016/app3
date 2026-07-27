package cn.caijiajia.themis.application.job.mediate.impl;

import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.job.mediate.MedAbstractService;
import cn.caijiajia.themis.application.utils.UniqueNoUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.JobStatus;
import cn.caijiajia.themis.infrastructure.collectionchannel.mapper.AdsAppCollectPushMedContactInfoDfMapper;
import cn.caijiajia.themis.infrastructure.collectionchannel.pojo.AdsAppCollectPushMedContactInfoDf;
import cn.caijiajia.themis.infrastructure.collectionchannel.pojo.AdsAppCollectPushMedContactInfoDfExample;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusChildMapper;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusMapper;
import cn.caijiajia.themis.infrastructure.themis.mapper.MedContactInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

/**
 * 联系人导入
 */
@Service
@Slf4j
public class MedContactInfoImportService extends MedAbstractService<MedContext, Long> {
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private MedCaseInfoDAO medCaseInfoDAO;
    @Autowired
    private BatchJobStatusMapper batchJobStatusMapper;
    @Autowired
    private BatchJobStatusChildMapper batchJobStatusChildMapper;

    @Autowired
    private AdsAppCollectPushMedContactInfoDfMapper adsAppCollectPushMedContactInfoDfMapper;

    @Autowired
    private MedContactInfoMapper medContactInfoMapper;

    @Autowired
    private MedBatchService medBatchService;

    /**
     * 是否可以执行
     * @param medContext  medContext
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
     * 获取批次号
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
        List<MedContactInfo> batchInsert = new ArrayList<>();
        List<MedContactInfo> batchUpdate = new ArrayList<>();

        for (Long id : list){

            MedCaseInfo medCaseInfo = medCaseInfoDAO.selectByPrimaryKey(id);
            AdsAppCollectPushMedContactInfoDfExample example = new AdsAppCollectPushMedContactInfoDfExample();
            example.createCriteria().andBatchNoEqualTo(medCaseInfo.getBatchNo())
                    .andChannelEqualTo(medCaseInfo.getChannel())
                    .andChannelCustNoEqualTo(medCaseInfo.getChannelCustNo());
            List<AdsAppCollectPushMedContactInfoDf> adsContactList = adsAppCollectPushMedContactInfoDfMapper.selectByExample(example);
            if(CollectionUtils.isEmpty(adsContactList)){
                continue;
            }
            MedContactInfoExample orderInfoExample = new MedContactInfoExample();
            orderInfoExample.createCriteria().andMedSerialEqualTo(medCaseInfo.getMedSerial());
            List<MedContactInfo> contactList = medContactInfoMapper.selectByExample(orderInfoExample);

            adsContactList.stream().forEach(adsContact->{
                int isSuccess = 0;
                try{
                    //判断当前联系人中是否有
                    Optional<MedContactInfo> optional = contactList.stream().filter(contact->(contact.getChannelCustNo().equals(adsContact.getChannelCustNo())
                            &&contact.getChannel().equals(adsContact.getChannel())
                            &&contact.getContactRelation().equals(adsContact.getContactRelation())
                            &&contact.getContactValue().equals(adsContact.getContactValue()))).findFirst();
                    if(optional.isPresent()){//存在
                        //判断批次号是否一样
                        MedContactInfo optContact = optional.get();
                        if(!optContact.getBatchNo().equals(adsContact.getBatchNo())){
                            optContact.setBatchNo(adsContact.getBatchNo());
                            optContact.setUpdatedAt(new Date());
                            optContact.setCustomerName(adsContact.getCustomerName());
                            optContact.setContactName(adsContact.getContactName());
                            optContact.setSocialRelation(adsContact.getSocialRelation());
                            optContact.setType(adsContact.getType());
                            batchUpdate.add(optContact);
                            isSuccess = 1;
                        }else{
                            isSuccess = 2;
                        }
                    }else{//不存在
                        Date date = new Date();
                        MedContactInfo contactInfo = new MedContactInfo();
                        BeanUtils.copyProperties(adsContact,contactInfo);
                        contactInfo.setId(null);
                        contactInfo.setCreatedAt(date);
                        contactInfo.setUpdatedAt(date);
                        contactInfo.setMedSerial(medCaseInfo.getMedSerial());
                        batchInsert.add(contactInfo);
                        isSuccess=1;
                    }
                }catch (Exception e){
                    log.warn("保存联系人处理异常-{}",e);
                    isSuccess = 0;
                }
                if(isSuccess==0){
                    context.getErrorCount().incrementAndGet();
                }

            });
        }
        //批量操作
        medBatchService.medContactInfoBatchImport(batchInsert,batchUpdate,context);
        if (context.getErrorCount().intValue() > 0) {
            log.error("保存订单job有异常案件，分片号={}，失败数量={}", context.getShardingItem(), context.getErrorCount().intValue());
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
     * @return int
     */
    @Override
    public int dataSplitQuantity() {
        return 2000;
    }

    /**
     * redis key
     *
     * @param medContext the med context
     * @return string string
     */
    public String getRedisKey(MedContext medContext){

        return Constants.THEMIS+Constants.COLON_EN + medContext.getMedJobTypeEnum().name() + "_" + medContext.getChannel();
    }
}
