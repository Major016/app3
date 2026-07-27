package cn.caijiajia.collection.service;


import cn.caijiajia.collection.ares.domain.*;
import cn.caijiajia.collection.ares.mapper.PlcBatchJobStatusChildMapper;
import cn.caijiajia.collection.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.collection.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.collection.configuration.BatchTypeEnum;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.context.ExtendDataPush2AresContext;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectPushAresLabelDf;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectPushAresLabelDfExample;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectPushAresLabelResultDfExample;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushAresLabelDfMapper;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushAresLabelResultDfMapper;
import cn.caijiajia.collection.util.rsa.SplitIndexUtil;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.redis.client.RedisClient;
import cn.hutool.core.date.DateUtil;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2022/7/20 10:42
 */
@Service
public class ExtendDataPush2AresService {

    private static final Logger logger = LoggerFactory.getLogger(ExtendDataPush2AresService.class);

    @Autowired
    private AdsAppCollectPushAresLabelDfMapper adsAppCollectPushAresLabelDfMapper;

    @Autowired
    private AdsAppCollectPushAresLabelResultDfMapper adsAppCollectPushAresLabelResultDfMapper;

    @Resource(name = "amqueHistory")
    private RedisClient redisClient;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;

    @Autowired
    private PlcBatchJobStatusChildMapper plcBatchJobStatusChildMapper;

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Autowired
    private Configs configs;

    private static final String DISTRIBUTE_LOCK_CONSTANT="collection:extendDatd2Ares:clear:job:lock:";

    private static final String EXTEND_DATA_2_ARES_DAY_EXEC_COUNT="extend.data.2.Ares.day.exec.count";

    private static final String EXTEND_DATA_2_ARES_DAY_EXEC_FAIL_COUNT="extend.data.2.Ares.day.fail.count";

    private static Executor threadPool = new ThreadPoolExecutor(4, 15, 5, TimeUnit.MINUTES
            , new ArrayBlockingQueue<>(1000), new ThreadFactoryBuilder().setNameFormat("extend_data_2_ares-%d").build());



    public void run(ExtendDataPush2AresContext extendDataPush2AresContext) {
        // 是否可以执行
        if (!isExecute(extendDataPush2AresContext)) {
            logger.info("扩展字段推送到ARES系统job校验未通过，不执行，当前分片id:{}",extendDataPush2AresContext.getShardingItem());
            return;
        }
        pushExtendData2AresHandle(extendDataPush2AresContext);
        postExecute(extendDataPush2AresContext);
    }

    public boolean isExecute(ExtendDataPush2AresContext extendDataPush2AresContext) {
        String lockKey = DISTRIBUTE_LOCK_CONSTANT + getJobType(extendDataPush2AresContext.getExtendKey()) + extendDataPush2AresContext.getBatchNo();
        distributedLock.lock(lockKey);
        try {
            //查询当天datahub的推送记录是否已存在
            AdsAppCollectPushAresLabelResultDfExample adsAppCollectPushAresLabelResultDfExample=new AdsAppCollectPushAresLabelResultDfExample();
            adsAppCollectPushAresLabelResultDfExample.createCriteria().andBatchNoEqualTo(extendDataPush2AresContext.getBatchNo());
            if(adsAppCollectPushAresLabelResultDfMapper.selectByExample(adsAppCollectPushAresLabelResultDfExample).size()<=0){
                return false;
            }
           //查询依赖的job是否已经跑批完成    最近登录时间job--》自动委外job     推荐评分--》最近登录时间的job
            if(StringUtils.isNotBlank(extendDataPush2AresContext.getExtendKey()) && extendDataPush2AresContext.getExtendKey().equals(configs.getExtendDataLoginTimeKey())){
                //查询当天自动委外的job是否执行完成
                PlcBatchJobStatusExample plcBatchJobStatusExample1=new PlcBatchJobStatusExample();
                plcBatchJobStatusExample1.createCriteria().andBatchNoEqualTo(extendDataPush2AresContext.getAresBatchNo()).andJobTypeEqualTo("AUTO_OUT_CASE_JOB").andStatusEqualTo("DONE");
                List<PlcBatchJobStatus> autoOutCaseJobStatus=plcBatchJobStatusMapper.selectByExample(plcBatchJobStatusExample1);
                if(CollectionUtils.isEmpty(autoOutCaseJobStatus)){
                    return false;
                }
            }

            if((StringUtils.isNotBlank(extendDataPush2AresContext.getExtendKey()) && extendDataPush2AresContext.getExtendKey().equals(configs.getExtendDataRecommendScoreKey1()))
              || (StringUtils.isNotBlank(extendDataPush2AresContext.getExtendKey()) && extendDataPush2AresContext.getExtendKey().equals(configs.getExtendDataRecommendScoreKey2()))){
                //查询当天最近登录时间字段是否同步完成
                String LoginBatchNo= extendDataPush2AresContext.getAresBatchNo();
                PlcBatchJobStatusExample plcBatchJobStatusExample1=new PlcBatchJobStatusExample();
                plcBatchJobStatusExample1.createCriteria().andBatchNoEqualTo(LoginBatchNo).andJobTypeEqualTo(this.getJobType(configs.getExtendDataLoginTimeKey())).andStatusEqualTo("DONE");
                List<PlcBatchJobStatus> autoOutCaseJobStatus=plcBatchJobStatusMapper.selectByExample(plcBatchJobStatusExample1);
                if(CollectionUtils.isEmpty(autoOutCaseJobStatus)){
                    return false;
                }
            }
            //依赖检查结束
            //查询当日扩展字段的执行记录
            PlcBatchJobStatusExample plcBatchJobStatusExample=new PlcBatchJobStatusExample();
            plcBatchJobStatusExample.createCriteria().andBatchNoEqualTo(extendDataPush2AresContext.getAresBatchNo()).andJobTypeEqualTo(this.getJobType(extendDataPush2AresContext.getExtendKey()));
            List<PlcBatchJobStatus> plcBatchJobStatusList=plcBatchJobStatusMapper.selectByExample(plcBatchJobStatusExample);

            if(CollectionUtils.isNotEmpty(plcBatchJobStatusList) && "DONE".equals(plcBatchJobStatusList.get(0).getStatus())){
                return false;
            }
            if(CollectionUtils.isEmpty(plcBatchJobStatusList)){
                PlcBatchJobStatus plcBatchJobStatus=new PlcBatchJobStatus();
                plcBatchJobStatus.setStatus("RUN_ING");
                plcBatchJobStatus.setBatchNo(extendDataPush2AresContext.getAresBatchNo());
                plcBatchJobStatus.setJobType(this.getJobType(extendDataPush2AresContext.getExtendKey()));
                plcBatchJobStatus.setCreatedAt(new Date());
                plcBatchJobStatus.setUpdatedAt(new Date());
                plcBatchJobStatus.setDay(new Date());
                plcBatchJobStatus.setCompleteCount(0l);
                plcBatchJobStatusMapper.insertSelective(plcBatchJobStatus);
            }
            return true;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }


    public void postExecute(ExtendDataPush2AresContext extendDataPush2AresContext) {

        String lockKey = DISTRIBUTE_LOCK_CONSTANT + getJobType(extendDataPush2AresContext.getExtendKey()) + extendDataPush2AresContext.getBatchNo();
        distributedLock.lock(lockKey);
        //记录成功失败总数
        redisClient.getRedisOps().opsForValue().increment(EXTEND_DATA_2_ARES_DAY_EXEC_COUNT+extendDataPush2AresContext.getBatchNo(), extendDataPush2AresContext.getCaseCount());
        redisClient.getRedisOps().opsForValue().increment(EXTEND_DATA_2_ARES_DAY_EXEC_FAIL_COUNT+extendDataPush2AresContext.getBatchNo(), extendDataPush2AresContext.getCaseFailCount());
        try {
            Integer childJobDoneCount=plcBatchJobStatusChildMapper.countChildJob("DONE",this.getJobType(extendDataPush2AresContext.getExtendKey()),extendDataPush2AresContext.getAresBatchNo());
            if(childJobDoneCount==extendDataPush2AresContext.getShardingTotal()){
                //所有子job处理完成，更新父job状态为成功
                Long execCount= redisClient.getRedisOps().opsForValue().increment(EXTEND_DATA_2_ARES_DAY_EXEC_COUNT+extendDataPush2AresContext.getBatchNo(), 0);
                Long failCount= redisClient.getRedisOps().opsForValue().increment(EXTEND_DATA_2_ARES_DAY_EXEC_FAIL_COUNT+extendDataPush2AresContext.getBatchNo(), 0);
                plcBatchJobStatusMapper.updatePlcBatchJobStatus("DONE",execCount-failCount,this.getJobType(extendDataPush2AresContext.getExtendKey()),extendDataPush2AresContext.getAresBatchNo());
                redisClient.delete(EXTEND_DATA_2_ARES_DAY_EXEC_COUNT+extendDataPush2AresContext.getBatchNo());
                redisClient.delete(EXTEND_DATA_2_ARES_DAY_EXEC_FAIL_COUNT+extendDataPush2AresContext.getBatchNo());
            }
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    public void pushExtendData2AresHandle(ExtendDataPush2AresContext extendDataPush2AresContext){
        logger.info("开始执行扩展字段推送到指望系统业务，当前分片:{}",extendDataPush2AresContext.getShardingItem());
        //重跑的时候判断是否执行
        PlcBatchJobStatusChildExample plcBatchJobStatusChildExample=new PlcBatchJobStatusChildExample();
        plcBatchJobStatusChildExample.createCriteria().andBatchNoEqualTo(extendDataPush2AresContext.getAresBatchNo())
                .andJobTypeEqualTo(this.getJobType(extendDataPush2AresContext.getExtendKey())).andShardingItemEqualTo(extendDataPush2AresContext.getShardingItem().toString());
        List<PlcBatchJobStatusChild> plcBatchJobStatusChildList=plcBatchJobStatusChildMapper.selectByExample(plcBatchJobStatusChildExample);
        if(CollectionUtils.isNotEmpty(plcBatchJobStatusChildList) && "DONE".equals(plcBatchJobStatusChildList.get(0).getStatus())){
            logger.info("扩展字段推送至指望系统的推送key:{},BatchNo:{}的子任务:{}已经执行过，无需重复执行",extendDataPush2AresContext.getExtendKey(),extendDataPush2AresContext.getAresBatchNo(),extendDataPush2AresContext.getShardingItem());
            return;
        }
        if(CollectionUtils.isNotEmpty(plcBatchJobStatusChildList) && "RUN_ING".equals(plcBatchJobStatusChildList.get(0).getStatus())){
            logger.info("扩展字段推送至指望系统的推送key:{},BatchNo:{}的子任务:{}正在执行中，无需重复执行",extendDataPush2AresContext.getExtendKey(),extendDataPush2AresContext.getAresBatchNo(),extendDataPush2AresContext.getShardingItem());
            return;
        }
        if(CollectionUtils.isEmpty(plcBatchJobStatusChildList)){
            //创建一条扩展字段推送的子任务
            PlcBatchJobStatusChild plcBatchJobStatusChild=new PlcBatchJobStatusChild();
            plcBatchJobStatusChild.setJobType(this.getJobType(extendDataPush2AresContext.getExtendKey()));
            plcBatchJobStatusChild.setBatchNo(extendDataPush2AresContext.getAresBatchNo());
            plcBatchJobStatusChild.setStatus("RUN_ING");
            plcBatchJobStatusChild.setShardingItem(extendDataPush2AresContext.getShardingItem().toString());
            plcBatchJobStatusChild.setCreatedAt(new Date());
            plcBatchJobStatusChild.setUpdatedAt(new Date());
            plcBatchJobStatusChild.setDay(new Date());
            plcBatchJobStatusChild.setCompleteCount(0l);
            plcBatchJobStatusChildMapper.insertSelective(plcBatchJobStatusChild);
        }
        String batchNo=extendDataPush2AresContext.getBatchNo();
        Integer shardItemTotal=extendDataPush2AresContext.getShardingTotal();
        Integer shardItemId=extendDataPush2AresContext.getShardingItem();
        //根据分片id得到对应的扩展字段
        List<Integer> etlIds=adsAppCollectPushAresLabelDfMapper.selectIdByShardItem(batchNo,shardItemTotal,shardItemId);
        if(CollectionUtils.isEmpty(etlIds) || !this.isOutOfTime(extendDataPush2AresContext.getExtendKey(),extendDataPush2AresContext.getShardingItem())){
            PlcBatchJobStatusChildExample plcBatchJobStatusChildExampleUpdate=new PlcBatchJobStatusChildExample();
            plcBatchJobStatusChildExampleUpdate.createCriteria().andBatchNoEqualTo(extendDataPush2AresContext.getAresBatchNo())
                    .andShardingItemEqualTo(extendDataPush2AresContext.getShardingItem().toString())
                    .andJobTypeEqualTo(this.getJobType(extendDataPush2AresContext.getExtendKey()));
            List<PlcBatchJobStatusChild> plcBatchJobStatusChildList1=plcBatchJobStatusChildMapper.selectByExample(plcBatchJobStatusChildExampleUpdate);
            PlcBatchJobStatusChild plcBatchJobStatusChild=plcBatchJobStatusChildList1.get(0);
            plcBatchJobStatusChild.setStatus("DONE");
            plcBatchJobStatusChild.setUpdatedAt(new Date());
            plcBatchJobStatusChildMapper.updateByPrimaryKeySelective(plcBatchJobStatusChild);
            return;
        }
        pushExtendData2Ares(etlIds,extendDataPush2AresContext);
    }

    //检查key对应的job是否在执行时间范围内
    public Boolean isOutOfTime(String key,Integer shardingItem){
        Date date=new Date();
        Boolean isOutOfTime=Boolean.FALSE;
        Map<String, Map<String,String>> timeConfig=configs.getExtendDataTimeConfigByKey();
        if(CollectionUtil.isEmpty(timeConfig)){
            logger.error("扩展字段推送窗口未配置!");
            return isOutOfTime;
        }
        if(timeConfig.keySet().contains(key)){
            String startTime=timeConfig.get(key).get("startTime");
            String endTime=timeConfig.get(key).get("endTime");
            if(StringUtils.isBlank(startTime) || StringUtils.isBlank(endTime)){
                logger.error("扩展字段推送key:{}未配置推送时间窗口！！！",key);
                return isOutOfTime;
            }
            Date beginDate=DateUtils.parseDateTime(DateUtils.convert2Str(date,DateUtils.YMD2)+" "+startTime,DateUtils.YMDHMS2);
            Date endDate=DateUtils.parseDateTime(DateUtils.convert2Str(date,DateUtils.YMD2)+" "+endTime,DateUtils.YMDHMS2);
            if(DateUtil.compare(date,beginDate)>=0
                    && DateUtil.compare(date,endDate)<=0) {
                isOutOfTime=Boolean.TRUE;
            }else{
                logger.warn("扩至字段推送key:{},分片id:{}未在执行时间范围内",key,shardingItem);
            }
        }
        return isOutOfTime;
    }


    public void pushExtendData2Ares(List<Integer> etlIds,ExtendDataPush2AresContext extendDataPush2AresContext){

        try{
            logger.info("扩展字段推送至ares job当前分片:{},应执行总数",extendDataPush2AresContext.getShardingItem(),etlIds.size());
            extendDataPush2AresContext.setCaseCount(etlIds.size());
            extendDataPush2AresContext.setCaseFailCount(0);
            if (CollectionUtils.isEmpty(etlIds)) {
                plcBatchJobStatusChildMapper.updatePlcBatchJobStatusChild("DONE",0l,this.getJobType(extendDataPush2AresContext.getExtendKey()),extendDataPush2AresContext.getAresBatchNo(),extendDataPush2AresContext.getShardingItem().toString());
                return;
            }
            Map<Integer, List<Integer>> listMap =  etlIds.stream().collect(Collectors.groupingBy(x -> x/2 % 15));
            CountDownLatch countDownLatch = new CountDownLatch(listMap.size());
            for (Map.Entry<Integer, List<Integer>> entry : listMap.entrySet()) {
                threadPool.execute(new ExtendData2AresTask(entry.getValue(), countDownLatch,extendDataPush2AresContext));
                /*ExtendData2AresTask extendData2AresTask=new ExtendData2AresTask(entry.getValue(),countDownLatch,extendDataPush2AresContext);
                extendData2AresTask.run();*/
            }
            /*主线程等待更新最终日志结果*/
            countDownLatch.await();
            //更新当前分片子任务状态为DONE
            Long successCount=Long.valueOf(extendDataPush2AresContext.getCaseCount()-extendDataPush2AresContext.getCaseFailCount());
            plcBatchJobStatusChildMapper.updatePlcBatchJobStatusChild("DONE",successCount,this.getJobType(extendDataPush2AresContext.getExtendKey()),extendDataPush2AresContext.getAresBatchNo(), extendDataPush2AresContext.getShardingItem().toString());
        }catch (Exception e){
            logger.error("规则码清空异常",e);
        }

    }

    public String getJobType(String extendKey) {
        return BatchTypeEnum.EXTEND_DATA_2_ARES+"-"+extendKey;
    }


    private class ExtendData2AresTask implements Runnable {

        private List<Integer> etlIds;

        private CountDownLatch countDownLatch;

        private ExtendDataPush2AresContext extendDataPush2AresContext;

        public ExtendData2AresTask(List<Integer> etlIds, CountDownLatch countDownLatch ,ExtendDataPush2AresContext extendDataPush2AresContext) {
            this.etlIds = etlIds;
            this.countDownLatch = countDownLatch;
            this.extendDataPush2AresContext=extendDataPush2AresContext;
        }

        @Override
        public void run() {
            int failCount=0;
            logger.info("开始推送扩展字段至ares系统job，当前线程名称:{}", Thread.currentThread().getName());
            try {
                List<List<Integer>> lists = SplitIndexUtil.groupListByQuantity(etlIds, 300);
                if (CollectionUtils.isEmpty(lists)) {
                    logger.error("开始推送扩展字段至ares系统job数据进行初始化拆分id后为空");
                    return;
                }
                for (List<Integer> ids : lists) {
                    if (!CollectionUtils.isEmpty(ids)) {
                        try {
                            AdsAppCollectPushAresLabelDfExample adsAppCollectPushAresLabelDfExample=new AdsAppCollectPushAresLabelDfExample();
                            adsAppCollectPushAresLabelDfExample.createCriteria().andEtlIdIn(ids);
                            List<AdsAppCollectPushAresLabelDf> all = adsAppCollectPushAresLabelDfMapper.selectByExample(adsAppCollectPushAresLabelDfExample);
                            if (!CollectionUtils.isEmpty(all)) {
                                all.forEach(adsAppCollectPushAresLabelDf -> {
                                    //根据datahub key变更相应字段的扩展字段
                                    if(Objects.nonNull(adsAppCollectPushAresLabelDf.getKey()) && adsAppCollectPushAresLabelDf.getKey().equals(configs.getExtendDataLoginTimeKey())){
                                        PlcCaseInfoExample plcCaseInfoExample=new PlcCaseInfoExample();
                                        plcCaseInfoExample.createCriteria().andUidEqualTo(adsAppCollectPushAresLabelDf.getUid());
                                        List<PlcCaseInfo> plcCaseInfoList=plcCaseInfoMapper.selectByExample(plcCaseInfoExample);
                                        if(CollectionUtils.isNotEmpty(plcCaseInfoList)){
                                            PlcCaseInfo plcCaseInfo=plcCaseInfoList.get(0);
                                            plcCaseInfo.setLatelyLoginTime(DateUtils.parseDateTime(adsAppCollectPushAresLabelDf.getValue(), DateUtils.YMDHMS2));
                                            plcCaseInfoMapper.updateByPrimaryKeySelective(plcCaseInfo);
                                        }
                                    }
                                    if((Objects.nonNull(adsAppCollectPushAresLabelDf.getKey()) && adsAppCollectPushAresLabelDf.getKey().equals(configs.getExtendDataRecommendScoreKey1()))
                                         || (Objects.nonNull(adsAppCollectPushAresLabelDf.getKey()) && adsAppCollectPushAresLabelDf.getKey().equals(configs.getExtendDataRecommendScoreKey2()))){
                                        PlcCaseInfoExample plcCaseInfoExample=new PlcCaseInfoExample();
                                        plcCaseInfoExample.createCriteria().andUidEqualTo(adsAppCollectPushAresLabelDf.getUid());
                                        List<PlcCaseInfo> plcCaseInfoList=plcCaseInfoMapper.selectByExample(plcCaseInfoExample);
                                        if(CollectionUtils.isNotEmpty(plcCaseInfoList)){
                                            PlcCaseInfo plcCaseInfo=plcCaseInfoList.get(0);
                                            try{
                                                plcCaseInfo.setRecommendScore(Integer.valueOf(adsAppCollectPushAresLabelDf.getValue()));
                                                plcCaseInfoMapper.updateByPrimaryKeySelective(plcCaseInfo);
                                            }catch (Exception exception){
                                                logger.error("扩展字段数据推送异常 uid:{},推送key:{},异常信息:{}",adsAppCollectPushAresLabelDf.getUid(),adsAppCollectPushAresLabelDf.getKey(), exception);
                                            }
                                        }
                                    }
                                });
                            }
                        } catch (Exception e) {
                            failCount += ids.size();
                            logger.error("扩展字段推送至指望系统循环异常：{}", e);
                        }
                    }
                }

            } catch (Exception e) {
                logger.error("扩展字段推送至指望系统异常", e);
            } finally {
                extendDataPush2AresContext.setCaseFailCount(failCount);
                if (countDownLatch != null) {
                    countDownLatch.countDown();
                }
            }
        }

    }
}
