package cn.fintecher.fplms.service.job;

import cn.caijiajia.collectionbase.enums.Tenant;
import cn.fintecher.fplms.common.utils.SplitIndexUtil;
import cn.fintecher.fplms.entity.domain.BatchJobStatus;
import cn.fintecher.fplms.entity.domain.BatchJobStatusChild;
import cn.fintecher.fplms.entity.middletable.MtBatchJobStatus;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
import cn.fintecher.fplms.service.utils.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * 导入数据源模板类
 */
public abstract class ImportRecourceJob {
    protected final Logger logger = LoggerFactory.getLogger(ImportRecourceJob.class);
    @Autowired
    Configs configs;
    /**
       开始执行job任务跑批
     */
    public void runImportResource(int shardingTotal,int shardingItem){
        String batchNo = getBatchNo();
        List<Long> list = getIndexs(batchNo, shardingTotal, shardingItem);
        if(CollectionUtils.isEmpty(list)){
            logger.info("当前批次未查到数据");
            return;
        }
        Integer aresJobBatchCount = configs.getAresJobBatchCount();
        List<List<Long>> lists = SplitIndexUtil.groupListByQuantity(list, aresJobBatchCount);
        if(CollectionUtils.isEmpty(lists)){
            logger.info("拆分id后为空");
            return;
        }
        CountDownLatch countDownLatch = new CountDownLatch(lists.size());
        lists.forEach(listId ->{
            AsyncProcessQueue.execute(()->{
                try {
                    logger.info("当前线程:{}",Thread.currentThread().getName());
                    importResourceByIds(listId);
                }catch (Exception e){
                    logger.error("导入数据源异常{},具体id为：{}",e,listId);
                }finally {
                    countDownLatch.countDown();
                    incrementRedis(batchNo,listId);
                }
            });
        });
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
           logger.error(e.getMessage());
        }
        insertJobLog(shardingItem,list.size(),shardingTotal);
    }

    /**
     * 获取任务实体
     * @param count
     * @param batchNo
     * @param jobType
     * @return
     */
    public BatchJobStatus getJobStatus(Long count,String status,String batchNo,String jobType){
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setStatus(status);
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        batchJobStatus.setCompleteCount(count);
        batchJobStatus.setDay(new Date());
        batchJobStatus.setCreatedAt(new Date());
        batchJobStatus.setUpdatedAt(new Date());
        batchJobStatus.setTenantCode(Tenant.SHUHE.getCode());
        return batchJobStatus;
    }
    /**
     * 获取任务实体
     * @param count
     * @param batchNo
     * @param jobType
     * @return
     */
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
        batchJobStatus.setTenantCode(Tenant.SHUHE.getCode());
        return batchJobStatus;
    }

    /**
     * 根据参数获取ids
     * @param maxIdBybatchNo
     * @param minIdBybatchNo
     * @param shardingTotal
     * @param shardingItem
     * @return
     */
    public List<Long> getIds(BigInteger maxIdBybatchNo, BigInteger minIdBybatchNo, int shardingTotal, int shardingItem){
        List<Long> ids = new ArrayList<>();
        Long maxId = maxIdBybatchNo.longValue();
        Long minId = minIdBybatchNo.longValue();
        if(maxIdBybatchNo ==null || minIdBybatchNo ==null){
            return ids;
        }
        if (shardingTotal == 0 || shardingTotal == 1) {
            for (Long i = minId; i <= maxId ; i++) {
                ids.add(i);
            }
        } else {
            for (Long i = minId; i <= maxId ; i++) {
                if (i % shardingTotal == shardingItem){
                    ids.add(i);
                }
            }
        }
        return ids;
    }

    public List<Long> getIds(List<Long> list, int shardingTotal, int shardingItem){
        List<Long> ids = new ArrayList<>();
        if(CollectionUtils.isEmpty(list)){
            return ids;
        }
        for (Long v : list) {
            if (shardingTotal == 0 || shardingTotal == 1) {
                return list;
            } else {
                if (v % shardingTotal == shardingItem) {
                    ids.add(v);
                }
            }
        }
        return ids;
    }

    public abstract String getBatchNo();

    public abstract void setBatchNo(String batchNo);

    /**
     * redis计数增加
     */
    public abstract void incrementRedis(String batchNo,List<Long> ids);
    //根据批次号获取索引
    public abstract List<Long> getIndexs(String batchNo,int shardingTotal,int shardingItem);
    /**
     判断数据源是否到位，根据枚举执行对应方法。
     */
    public abstract boolean judgejobSwitch(List<MtBatchJobStatus> mtBatchJobStatus,int shardingItem);
    /**
     * 抽象方法根据客户Id集合导入中间表数据源；
     */
    public abstract void importResourceByIds(List<Long> ids);

    /**
     * 判断如果结束则插入一条记录到任务表中
     */
    public abstract void insertJobLog(int shardingItem,long ids,int shardingTotal);

    /**
     * 生成批次号
     * @return
     */
    public static String generateBatchNo(){
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        return DateUtils.convert2Str(currentDate, DateUtils.YMD)+"001";
    }
}
