package cn.caijiajia.themis.application.job.mediate;

import cn.caijiajia.themis.application.utils.SplitIndexUtil;
import cn.caijiajia.themis.domain.constant.ThreadPoolConstants;
import cn.caijiajia.themis.domain.enums.JobStatus;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusChildMapper;
import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.BatchJobStatus;
import cn.caijiajia.themis.infrastructure.themis.pojo.BatchJobStatusChild;
import cn.caijiajia.themis.infrastructure.themis.pojo.BatchJobStatusChildExample;
import cn.caijiajia.themis.infrastructure.themis.pojo.BatchJobStatusExample;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * 调解链路抽象类
 * @param <T>
 * @param <V>
 */
@Slf4j
public abstract class MedAbstractService<T,V> {
    @Resource
    private BatchJobStatusMapper batchJobStatusMapper;

    @Resource
    private BatchJobStatusChildMapper batchJobStatusChildMapper;

    @Resource(name = ThreadPoolConstants.THEMIS_MED_CORE_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolMedCoreTaskExecutor;

    /**
     * job是否可以执行
     */
    public abstract boolean isExecute(T t);

    /**
     * 获取并设置批次号
     */
    public abstract String getBatchNo(T context);

    /**
     * job执行 -> 模板方法
     */
    public void runJob(T context) {
        //获取批次号
        String batchNo = this.getBatchNo(context);

        // job是否可以运行
        if (!this.isExecute(context)) {
            return;
        }
        // 加载数据
        List<V> dataList = this.getData(batchNo, context);
        if (CollectionUtils.isEmpty(dataList)) {
            this.postExecute(context);
            return;
        }
        // 拆分数据
        List<List<V>> lists = SplitIndexUtil.groupListByQuantity(dataList, this.dataSplitQuantity());
        CountDownLatch countDownLatch = new CountDownLatch(lists.size());
        lists.forEach(list -> {
            threadPoolMedCoreTaskExecutor.execute(() -> {
                try {
                    log.info("当前线程:{}", Thread.currentThread().getName());
                    this.dealData(context, list);
                } catch (Exception e) {
                    log.error("导入数据源异常{},具体id为：{}", e, list);
                } finally {
                    countDownLatch.countDown();
                }
            });
        });
        try {
            countDownLatch.await();
        } catch (Exception e) {
            log.error("线程同步异常,", e);
        }
        this.postExecute(context);

    }


    /**
     * job执行 -> 单线程模板方法
     */
    public void runSingleJob(T context) {
        //获取批次号
        String batchNo = this.getBatchNo(context);

        // job是否可以运行
        if (!this.isExecute(context)) {
            return;
        }
        // 加载数据
        List<V> dataList = this.getData(batchNo, context);
        if (CollectionUtils.isEmpty(dataList)) {
            this.postExecute(context);
            return;
        }

        try {
            log.info("当前线程:{}", Thread.currentThread().getName());
            this.dealData(context, dataList);
        } catch (Exception e) {
            log.error("导入数据源异常{},具体id为：{}", e, dataList);
        }

        this.postExecute(context);

    }

    /**
     * 获取跑批数据
     *
     * @param batchNo 批次号
     * @param context 上下文
     * @return
     */
    public abstract List<V> getData(String batchNo, T context);

    /**
     * 处理数据
     */
    public abstract void dealData(T context, List<V> list);

    /**
     * job后置处理
     *
     * @param t 上下文对象
     */
    public abstract void postExecute(T t);


    /**
     * 设置跑批前拆分数据的bounds
     *
     * @return 数值
     */
    public abstract int dataSplitQuantity();

    /**
     * 初始化父job实体,并入库,注意此时job为running状态
     */
    public BatchJobStatus initParentJob(String batchNo, String jobType, String channel) {
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setStatus(JobStatus.RUNNING.name());
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        Date now = new Date();
        batchJobStatus.setCreatedAt(now);
        batchJobStatus.setUpdatedAt(now);
        batchJobStatus.setChannel(channel);
        batchJobStatusMapper.insertSelective(batchJobStatus);
        return batchJobStatus;
    }

    /**
     * 初始化父job实体,并入库,注意此时job为Done状态
     */
    public BatchJobStatus initParentJobDone(String batchNo, String jobType, String channel) {
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setStatus(JobStatus.DONE.name());
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        batchJobStatus.setTotal(0);
        batchJobStatus.setSuccTotal(0);
        batchJobStatus.setFailedTotal(0);
        Date now = new Date();
        batchJobStatus.setCreatedAt(now);
        batchJobStatus.setUpdatedAt(now);
        batchJobStatus.setChannel(channel);
        batchJobStatus.setCompleteTime(now);
        batchJobStatusMapper.insertSelective(batchJobStatus);
        return batchJobStatus;
    }

    /**
     * 初始化子job实体,并入库
     *
     * @param batchNo      批次号
     * @param jobType      job名字
     * @param shardingItem 分片号
     */
    public BatchJobStatusChild initChildJob(String batchNo, String jobType, int shardingItem, String channel) {
        BatchJobStatusChild childJobStatus = new BatchJobStatusChild();
        childJobStatus.setStatus(JobStatus.RUNNING.name());
        childJobStatus.setShardingItem(shardingItem + "");
        childJobStatus.setBatchNo(batchNo);
        childJobStatus.setJobType(jobType);
        childJobStatus.setSuccTotal(0);
        childJobStatus.setFailedTotal(0);
        Date now = new Date();
        childJobStatus.setCreatedAt(now);
        childJobStatus.setUpdatedAt(now);
        childJobStatus.setChannel(channel);
        batchJobStatusChildMapper.insertSelective(childJobStatus);
        return childJobStatus;
    }

    /**
     * 更新子任务状态。
     *
     * 此方法用于根据批次编号、任务类型、分片项和渠道信息，更新特定子任务的状态。
     * 主要用于分布式任务调度中，对任务的各个分片进行状态管理，确保任务的正确执行和跟踪。
     *
     * @param batchNo 批次编号，用于标识任务所属的批次。
     * @param jobType 任务类型，用于区分不同类型的任务。
     * @param shardingItem 分片项，用于标识任务的某个具体分片。
     * @param channel 渠道信息，用于区分任务来源或执行的特定渠道。
     * @param status 新的状态值，用于更新子任务的状态。
     */
    public void updateChildJobStatus(String batchNo, String jobType, int shardingItem, String channel,
                                     String status) {
        BatchJobStatusChildExample example = new BatchJobStatusChildExample();
        example.createCriteria().andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andShardingItemEqualTo(String.valueOf(shardingItem)).
                andChannelEqualTo(channel);
        BatchJobStatusChild plcBatchJobStatusChild = new BatchJobStatusChild();
        plcBatchJobStatusChild.setStatus(status);
        batchJobStatusChildMapper.updateByExampleSelective(plcBatchJobStatusChild, example);
    }

    /**
     * 根据批次号，jobtype和渠道来获取job状态
     * @param batchNo
     * @param jobType
     * @param channel
     * @return
     */
    public String getStatusByBatchNoJobChannel(String batchNo,String jobType,String channel){
        BatchJobStatusExample batchJobStatusExample = new BatchJobStatusExample();
        batchJobStatusExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andChannelEqualTo(channel);

        List<BatchJobStatus> batchJobStatusList = batchJobStatusMapper.selectByExample(batchJobStatusExample);
        if(CollectionUtils.isEmpty(batchJobStatusList)){
            return null;
        }else{
            return batchJobStatusList.get(0).getStatus();
        }
    }


    /**
     * 根据批次号，jobtype和渠道,分片号来获取子job状态
     * @param batchNo
     * @param jobType
     * @param channel
     * @return
     */
    public String getChildStatusByBatchNoJobChannel(String batchNo,String jobType,String channel,String item){
        BatchJobStatusChildExample batchJobStatusChildExample = new BatchJobStatusChildExample();
        batchJobStatusChildExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andChannelEqualTo(channel)
                .andShardingItemEqualTo(item);

        List<BatchJobStatusChild> batchJobStatusChildList = batchJobStatusChildMapper.selectByExample(batchJobStatusChildExample);
        if(CollectionUtils.isEmpty(batchJobStatusChildList)){
            return null;
        }else{
            return batchJobStatusChildList.get(0).getStatus();
        }
    }


    /**
     * 根据批次号，jobtype和渠道来获取job依赖的子job数量
     * @param batchNo
     * @param jobTypes
     * @param channel
     * @return
     */
    public int getDependenceNumByBatchNoJobChannel(String batchNo,List<String> jobTypes,String channel){
        BatchJobStatusExample batchJobStatusExample = new BatchJobStatusExample();
        batchJobStatusExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeIn(jobTypes)
                .andChannelEqualTo(channel)
                .andStatusEqualTo(JobStatus.DONE.name());

        return batchJobStatusMapper.countByExample(batchJobStatusExample);

    }

    /**
     * 根据批次号，jobtype和渠道来获取job实体
     * @param today         today
     * @param jobType       jobType
     * @return  BatchJobStatus
     */
    public BatchJobStatus getDataByBatchNoJob(String today,String jobType){
        BatchJobStatusExample batchJobStatusExample = new BatchJobStatusExample();
        batchJobStatusExample.createCriteria()
                .andBatchNoLike(today)
                .andJobTypeEqualTo(jobType);
        batchJobStatusExample.setOrderByClause("created_at desc");
        List<BatchJobStatus> batchJobStatusList = batchJobStatusMapper.selectByExample(batchJobStatusExample);
        if(CollectionUtils.isEmpty(batchJobStatusList)){
            return null;
        }else{
            return batchJobStatusList.get(0);
        }
    }

    /**
     * 根据批次号，jobtype和渠道,分片号来获取子job实体
     * @param batchNo       batchNo
     * @param jobType       jobType
     * @param item          item
     * @return
     */
    public BatchJobStatusChild getChildDataByBatchNoJob(String batchNo,String jobType,String item){
        BatchJobStatusChildExample batchJobStatusChildExample = new BatchJobStatusChildExample();
        batchJobStatusChildExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andShardingItemEqualTo(item);

        List<BatchJobStatusChild> batchJobStatusChildList = batchJobStatusChildMapper.selectByExample(batchJobStatusChildExample);
        if(CollectionUtils.isEmpty(batchJobStatusChildList)){
            return null;
        }else{
            return batchJobStatusChildList.get(0);
        }
    }

    /**
     * 更新子任务状态
     * @param data      data
     * @param status    status
     */
    public void updateOldChildJobStatusAndCount(BatchJobStatusChild data, String status) {
        data.setStatus(status);
        data.setSuccTotal(0);
        data.setFailedTotal(0);
        batchJobStatusChildMapper.updateByPrimaryKey(data);
    }

    /**
     * 更新任务状态
     * @param data      data
     * @param status    status
     */
    public void updateOldJobStatusAndCount(BatchJobStatus data, String status) {
        data.setStatus(status);
        data.setSuccTotal(0);
        data.setFailedTotal(0);
        data.setTotal(0);
        batchJobStatusMapper.updateByPrimaryKey(data);
    }
}
