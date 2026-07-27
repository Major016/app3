package cn.fintecher.fplms.service.service;

import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.TagSourceCategory;
import cn.fintecher.fplms.common.utils.SplitIndexUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.DayJobLog;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.job.context.CustTagesContext;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.repository.mt.BatchJobStatusChildRepository;
import cn.fintecher.fplms.service.service.featurehub.FeaturehubService;
import cn.fintecher.fplms.service.service.magic.MagicService;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/**
 * @author gufeng
 * @version 1.0
 * @date 2022/6/28 15:14
 */
@Service
public class CustTagsService {

    private static final Logger logger = LoggerFactory.getLogger(CustTagsService.class);

    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private BatchJobStatusRepository batchJobStatusRepository;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private BatchJobStatusChildRepository batchJobStatusChildRepository;

    @Autowired
    private DayJobLogRepository dayJobLogRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private UserTagRepository userTagRepository;
    @Autowired
    private FeaturehubService featurehubService;
    @Autowired
    private MagicService magicService;

    @Resource(name = "outSourceCustTagsExecutor")
    private ThreadPoolTaskExecutor outSourceCustTagsExecutor;

    @Autowired
    private Configs configs;
    @Autowired
    private PlcCustSnapshotTagsRepository plcCustSnapshotTagsRepository;

    private static final String DISTRIBUTE_LOCK_CONSTANT="ares:cust:tags:job:lock:";

    public String getJobType() {
        return DayBatchImportConstant.SYNC_CUST_TAGS_JOB;
    }

    public void run(CustTagesContext custTagesContext) {
        String batchNo = custTagesContext.getBatchNo();
        // 是否可以开启主任务
        if (!isExecute(batchNo,custTagesContext)) {
            logger.info("同步客户标签job校验未通过，不执行，当前分片id:{}",custTagesContext.getShardingItem());
            return;
        }
        startChildTask(custTagesContext);
        executeAndStop(custTagesContext);
    }

    private void startChildTask(CustTagesContext custTagesContext) {
        String itemStatus=batchJobStatusChildRepository.findStatus(custTagesContext.getBatchNo(),DayBatchImportConstant.SYNC_CUST_TAGS_JOB,custTagesContext.getShardingItem().toString());
        if(DayBatchImportConstant.DONE.equals(itemStatus)){
            logger.info("标签同步job的batchNo:{}的子任务:{}已经执行过，无需重复执行",custTagesContext.getBatchNo(),custTagesContext.getShardingItem());
            return;
        }
        if(DayBatchImportConstant.RUN_ING.equals(itemStatus)){
            logger.info("标签同步job的batchNo:{}的子任务:{}正在执行中，无需重复执行",custTagesContext.getBatchNo(),custTagesContext.getShardingItem());
            return;
        }
        if(StringUtils.isBlank(itemStatus)){
            //创建一条规则码日清的子任务
            batchJobStatusChildRepository.saveAndFlush(getChildJobStatus(0L,DayBatchImportConstant.RUN_ING,custTagesContext.getBatchNo(), DayBatchImportConstant.SYNC_CUST_TAGS_JOB,custTagesContext.getShardingItem()));
        }
    }

    public boolean isExecute(String batchNo,CustTagesContext custTagesContext) {
        String lockKey = DISTRIBUTE_LOCK_CONSTANT + getJobType() + batchNo;
        distributedLock.lock(lockKey);
        try {
            String resourceClearStatus=batchJobStatusRepository.findStatus(batchNo,this.getJobType());
            if(StringUtils.isNotBlank(resourceClearStatus) && DayBatchImportConstant.DONE.equals(resourceClearStatus)){
                return false;
            }
            String status = batchJobStatusRepository.findStatus(batchNo, DayBatchImportConstant.UPDATE_RULE_CODE);
            if(!StringUtils.equalsIgnoreCase(status,DayBatchImportConstant.DONE)){
                return false;
            }
            if(StringUtils.isBlank(resourceClearStatus)){
                batchJobStatusRepository.saveAndFlush(getJobStatus(0L, DayBatchImportConstant.RUN_ING, batchNo, DayBatchImportConstant.SYNC_CUST_TAGS_JOB));
            }
            return true;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    public void executeAndStop(CustTagesContext context) {
        String batchNo = context.getBatchNo();
        String lockKey = DISTRIBUTE_LOCK_CONSTANT + getJobType() + batchNo;
        distributedLock.lock(lockKey);
        try {
            //处理数据
            List<CaseInfo> idsForOutsourceTags = caseInfoRepository.findIdsForOutsourceTags(context.getShardingTotal(), context.getShardingItem());
            List<UserTag> featureTags = userTagRepository.findTagsByTagSourceAndTagStatus(TagSourceCategory.FETURE_HUB.name(), CommonState.ENABLED.name());
            List<UserTag> magicTags = userTagRepository.findTagsByTagSourceAndTagStatus(TagSourceCategory.MAGIC.name(), CommonState.ENABLED.name());
            List<List<CaseInfo>> lists = SplitIndexUtil.groupListByQuantity(idsForOutsourceTags, 1000);
            if(CollectionUtils.isEmpty(lists)){
                logger.error("拆分案件后为空");
                return;
            }
            CountDownLatch countDownLatch = new CountDownLatch(lists.size());
            lists.forEach(e -> outSourceCustTagsExecutor.execute(() -> initAndSaveData(e, countDownLatch,context.getBatchNo(),featureTags,magicTags)));
            try {
                countDownLatch.await();
            } catch (InterruptedException e) {
                logger.error("委外客户标签同步异常", e);
            }
            //完成更新子任务状态
            batchJobStatusChildRepository.updateDoneAndCount(0L, context.getBatchNo(),DayBatchImportConstant.SYNC_CUST_TAGS_JOB, context.getShardingItem().toString());

            //判断结束需要更新主任务信息
            Long doneStatusByType = batchJobStatusChildRepository.findDoneStatusByType(batchNo, DayBatchImportConstant.SYNC_CUST_TAGS_JOB, DayBatchImportConstant.DONE);
            String parentJobStatus = batchJobStatusRepository.findStatus(batchNo, DayBatchImportConstant.SYNC_CUST_TAGS_JOB);
            if (context.getShardingTotal().intValue() == doneStatusByType && !Objects.equals(parentJobStatus, DayBatchImportConstant.DONE)) {
                Long custTagsCount = redisTemplate.opsForValue().increment(DayBatchImportConstant.SYNC_CUST_TAGS_JOB + batchNo, 0);
                batchJobStatusRepository.updateDoneAndCount(custTagsCount, context.getBatchNo(), DayBatchImportConstant.SYNC_CUST_TAGS_JOB);
            }
            saveJobLog(context.getBatchNo());

        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    private void initAndSaveData(List<CaseInfo> caseInfos, CountDownLatch countDownLatch, String batchNo, List<UserTag> featureTags, List<UserTag> magicTags) {
        List<PlcCustSnapshotTags> list = new ArrayList<>();
        try {
            List<String> aresIgnoreTagValue = configs.getAresIgnoreTagValue();
            List<String> collect = featureTags.stream().map(UserTag::getCode).collect(Collectors.toList());
            String join = StringUtils.join(collect, ",");
            List<String> magic = magicTags.stream().map(UserTag::getCode).collect(Collectors.toList());
            caseInfos.forEach(caseInfo -> {
                        StringBuilder userTags = new StringBuilder();
                        //系统标签
                        Set<UserTag> sysTags = userTagRepository.findUserTagSetByCaseId(caseInfo.getId());
                        sysTags.forEach(a -> {
                            if ("YES".equals(a.getProperty().name())) {
                                userTags.append(a.getDescription()).append("|");
                            }
                        });
                if(userTags.length() >0){
                    userTags.deleteCharAt(userTags.length()-1);
                }
                userTags.append(";");
                        //特征标签
                        try {
                            StringBuilder featuretags = new StringBuilder();
                            FeatureValueReq featureValueReq = new FeatureValueReq();
                            featureValueReq.setFeatureList(join);
                            featureValueReq.setIdentifier(caseInfo.getUid());
                            featureValueReq.setIdType("UID");
                            Map<String, String> value = featurehubService.getValue(featureValueReq);
                            featureTags.forEach(a -> {
                                String featureData = value.get(a.getCode());
                                if (StringUtils.isNotBlank(featureData) && !aresIgnoreTagValue.contains(featureData)) {
                                    if (a.getVisible() == 1) {
                                        featuretags.append(a.getDescription()).append("[").append(featureData).append("]").append("|");
                                    }else{
                                        featuretags.append(a.getDescription()).append("|");
                                    }
                                }
                            });
                            if(featuretags.length() >0){
                                featuretags.deleteCharAt(featuretags.length()-1);
                            }
                            userTags.append(featuretags);
                        } catch (Exception e) {
                            logger.error("客户{}获取特征标签失败", caseInfo.getCaseNumber(), e);
                        }
                        userTags.append(";");
                        //魔方标签
                        try {
                            StringBuilder magictags = new StringBuilder();
                            Map<String, Object> params = Maps.newHashMap();
                            params.put("uid", caseInfo.getUid());
                            Map<String, String> value = magicService.getValue(caseInfo.getUid(), magic, params);
                            magicTags.forEach(a -> {
                                String magicData = value.get(a.getCode());
                                if (StringUtils.isNotBlank(magicData) && !aresIgnoreTagValue.contains(magicData)) {
                                    if (a.getVisible() == 1) {
                                        magictags.append(a.getDescription()).append("[").append(magicData).append("]").append("|");
                                    }else{
                                        magictags.append(a.getDescription()).append("|");
                                    }
                                }
                            });
                            if(magictags.length() >0){
                                magictags.deleteCharAt(magictags.length()-1);
                            }
                            userTags.append(magictags);
                        } catch (Exception e) {
                            logger.error("客户{}获取魔方标签失败", caseInfo.getCaseNumber(), e);
                        }
                        PlcCustSnapshotTags tag = PlcCustSnapshotTags.builder().batchNo(batchNo)
                                .uid(caseInfo.getUid())
                                .custTags(userTags.toString())
                                .customerNo(caseInfo.getCaseNumber())
                                .createdBy("system")
                                .createdAt(new Date()).updatedAt(new Date())
                                .updatedBy("system").build();
                        list.add(tag);
                    }
            );

            plcCustSnapshotTagsRepository.saveAll(list);
        } finally {
            redisTemplate.opsForValue().increment(DayBatchImportConstant.SYNC_CUST_TAGS_JOB+batchNo, list.size());
            countDownLatch.countDown();
        }
    }

    /**
     * 获取任务实体
     * @param count
     * @param batchNo
     * @param jobType
     * @return
     */
    public BatchJobStatus getJobStatus(Long count, String status, String batchNo, String jobType){
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setStatus(status);
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        batchJobStatus.setCompleteCount(count);
        batchJobStatus.setDay(new Date());
        batchJobStatus.setCreatedAt(new Date());
        batchJobStatus.setUpdatedAt(new Date());
        return batchJobStatus;
    }

    public BatchJobStatusChild getChildJobStatus(Long count,String status,String batchNo,String jobType,Integer shardingItem){
        BatchJobStatusChild batchJobStatus = new BatchJobStatusChild();
        batchJobStatus.setStatus(status);
        batchJobStatus.setShardingItem(shardingItem.toString());
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        batchJobStatus.setCompleteCount(count);
        batchJobStatus.setDay(new Date());
        batchJobStatus.setCreatedAt(new Date());
        batchJobStatus.setUpdatedAt(new Date());
        return batchJobStatus;
    }

    /**
     * 记录跑批详情
     */
    public void saveJobLog(String batchNo){
        Date begin =batchJobStatusRepository.findBeginDateByType(batchNo,DayBatchImportConstant.SYNC_CUST_TAGS_JOB);
        if(begin==null){
            logger.info("未查到类型：{},批次号：{}的开始时间");
            return;
        }
        Date date = new Date();
        DayJobLog dayJobLog = new DayJobLog();
        dayJobLog.setBatchNo(batchNo);
        dayJobLog.setJobName(DayBatchImportConstant.SYNC_CUST_TAGS_JOB);
        dayJobLog.setBeginTime(begin);
        dayJobLog.setCreatedAt(date);
        dayJobLog.setEndTime(date);
        dayJobLog.setRunJobStatus("0");
        dayJobLog.setUpdatedAt(date);
        String runDuration=LocalDateUtils.getTime(String.valueOf((date.getTime() - begin.getTime()) / 1000));
        dayJobLog.setRunDuration(runDuration);
        Long execCount = redisTemplate.opsForValue().increment(DayBatchImportConstant.SYNC_CUST_TAGS_JOB, 0);
        String log ="同步客户标签数量："+(execCount);
        logger.info("同步客户标签开始时间:{},结束时间:{},总耗时:{}",begin,new Date(),runDuration);
        dayJobLog.setRunJobLog(log);
        dayJobLogRepository.saveAndFlush(dayJobLog);
    }
}
