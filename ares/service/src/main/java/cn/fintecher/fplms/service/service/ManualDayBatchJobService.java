package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionbase.config.CollectionRedisKey;
import cn.caijiajia.collectionbase.req.JobExecReq;
import cn.caijiajia.collectionbase.req.JobExecStatusReq;
import cn.caijiajia.collectionbase.resp.JobExecStatusResp;
import cn.fintecher.fplms.common.model.request.BatchJobChildUpdateReq;
import cn.fintecher.fplms.common.model.request.BatchJobUpdateReq;
import cn.fintecher.fplms.service.producer.JobExecProducer;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.mt.BatchJobStatusChildRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * ManualDayBatchJobService
 *
 * @author shijianpeng
 */
@Service
public class ManualDayBatchJobService {
    @Resource
    private JobExecProducer jobExecProducer;
    @Resource
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Resource
    private BatchJobStatusRepository batchJobStatusRepository;
    @Resource
    private BatchJobStatusChildRepository batchJobStatusChildRepository;

    /***
     * 更新Ares父级跑批状态
     *
     * @param req req
     * @return int
     */
    public int updateAresJobStatus(BatchJobUpdateReq req) {
        // 批次号
        String batchNo = req.getBatchNo();
        // Job类型
        String jobType = req.getJobType();
        // 租户Code
        String tenantCode = req.getTenantCode();
        // 目标状态
        String targetStatus = req.getTargetStatus();
        // 更新Ares跑批状态
        return batchJobStatusRepository.updateByParam(batchNo, jobType, tenantCode, targetStatus);
    }

    /**
     * 更新Ares子级跑批Job类型
     *
     * @param req req
     * @return int
     */
    public int updateAresJobChildType(BatchJobChildUpdateReq req) {
        // 批次号
        String batchNo = req.getBatchNo();
        // Job类型
        String jobType = req.getJobType();
        // 分片数
        String shardingItem = req.getShardingItem();
        // 租户Code
        String tenantCode = req.getTenantCode();
        // 目标Job类型
        String targetJobType = req.getTargetJobType();
        // 更新Ares跑批状态
        return batchJobStatusChildRepository.updateByParam(batchNo, jobType, shardingItem, tenantCode, targetJobType);
    }

    /**
     * 执行Job
     *
     * @param req req
     */
    public void execJob(JobExecReq req) {
        // 发送消息
        jobExecProducer.sendMsg(req);
    }

    /**
     * 获取Job执行结果
     *
     * @param req req
     * @return JobExecStatusResp
     */
    public JobExecStatusResp getJobExecuteStatus(JobExecStatusReq req) {
        // 执行ID
        String jobExecId = req.getJobExecId();
        // 从redis中获取
        return (JobExecStatusResp) jacksonObjectRedisTemplate.opsForValue().get(CollectionRedisKey.AresJobExecStatus.REDIS_KEY + jobExecId);
    }
}