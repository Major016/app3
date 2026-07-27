package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusChildMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcRepayResultRecordMapper;
import cn.caijiajia.aresjob.config.JobConfig;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.error.ResponseCode;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionAchieveContext;
import cn.caijiajia.aresjob.job.context.DpOssContext;
import cn.caijiajia.aresjob.service.PlcBatchJobService;
import cn.caijiajia.aresjob.util.*;
import cn.caijiajia.aresplus.dto.req.CollectionAchieveListReq;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.common.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 催收达成
 */
@Service
@Slf4j
public class CollectionAchieveService extends CollectionAbstractService<CollectionAchieveContext, String> {
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private Configs configs;
    @Resource
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;
    @Resource
    private PlcBatchJobStatusChildMapper plcBatchJobStatusChildMapper;
    @Resource
    private PlcBatchJobService plcBatchJobService;

    @Resource
    private PlcRepayResultRecordMapper plcRepayResultRecordMapper;

    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;

    /**
     * 判断是否执行
     * @param context context
     * @return boolean
     */
    @Override
    public boolean isExecute(CollectionAchieveContext context) {
        //加锁取一个信息
        String redisKey = RedisConstant.REDIS_KEY_PREFIX+RedisConstant.COLLECTION_ACHIEVE_REDIS + context.getBatchNo();
        boolean isLock =distributedLock.tryLock(redisKey);
        if(!isLock){
            return false;
        }
        try {
            // 判断前置依赖job是否完成
            PlcBatchJobStatusExample dependencyExample = new PlcBatchJobStatusExample();
            dependencyExample.createCriteria()
                    .andBatchNoEqualTo(BatchNoUtil.getSimpleBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.CASE_DISTRIBUTE_JOB.name())
                    .andTenantCodeEqualTo("shuhe");
            List<PlcBatchJobStatus> mtCaseDecisionStatus = plcBatchJobStatusMapper.selectByExample(dependencyExample);
            if (CollectionUtils.isEmpty(mtCaseDecisionStatus)) {
                return false;
            }
            PlcBatchJobStatus plcBatchJobStatus = mtCaseDecisionStatus.get(0);
            if (!Objects.equals(plcBatchJobStatus.getStatus(), CollectionJobStatusEnum.DONE.name())) {
                return false;
            }
            // 判断当前主job是否为空,空则初始化主job
            PlcBatchJobStatusExample parentExample = new PlcBatchJobStatusExample();
            parentExample.createCriteria()
                    .andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.COLLECTION_ACHIEVE_JOB.name());
            List<PlcBatchJobStatus> parentStatusList = plcBatchJobStatusMapper.selectByExample(parentExample);
            if(CollectionUtils.isEmpty(parentStatusList)){
                return initJob(context);
            }
        } catch (Exception e) {
            log.warn("ViolationImportService isExecute is fail", e);
            return false;
        } finally {
            distributedLock.unlock(redisKey);
        }
        return false;
    }

    /**
     * 初始化主子job
     * @param context context
     * @return boolean
     */
    private boolean initJob(CollectionAchieveContext context) {
        // 初始化主job
        this.initParentJob(context.getBatchNo(), CollectionJobEnum.COLLECTION_ACHIEVE_JOB.name(), Constants.SHE_HE);

        // 判断当前子job是否正在运行中
        PlcBatchJobStatusChildExample childExample = new PlcBatchJobStatusChildExample();
        childExample.createCriteria().andBatchNoEqualTo(context.getBatchNo())
                .andJobTypeEqualTo(CollectionJobEnum.COLLECTION_ACHIEVE_JOB.name())
                .andShardingItemEqualTo(context.getShardingItem() + "");
        List<PlcBatchJobStatusChild> childList = plcBatchJobStatusChildMapper.selectByExample(childExample);
        if (CollectionUtils.isEmpty(childList)) {
            // 初始化子job
            this.initChildJob(context.getBatchNo(), CollectionJobEnum.COLLECTION_ACHIEVE_JOB.name(), context.getShardingItem(), Constants.SHE_HE);
        } else {
            return false;
        }
        return true;
    }

    /**
     * 获取批次号 并且设置数据源
     * @param context context
     * @return string
     */
    @Override
    public String getBatchNo(CollectionAchieveContext context) {
        String batchNo = context.getBatchNo();
        if(StringUtils.isEmpty(batchNo)){
            batchNo = BatchNoUtil.getSimpleBatchNo();
            context.setBatchNo(batchNo);
        }

        //时间转换，必须两个都不为空
        if(StringUtils.isNotEmpty(context.getStartTimeStr()) && StringUtils.isNotEmpty(context.getEndTimeStr())){
            context.setStartTime(DateUtils.getExecuteDate(context.getStartTimeStr(), DateUtils.YMDHMSS_FORMATTER2));
            context.setEndTime(DateUtils.getExecuteDate(context.getEndTimeStr(), DateUtils.YMDHMSS_FORMATTER2));
        } else {
            //否则去0点到执行时间
            context.setStartTime(DateUtil.currentDay());
            context.setEndTime(new Date());
        }
        return batchNo;
    }

    /**
     * 获取数据
     * @param batchNo 批次号
     * @param context 上下文
     * @return List<String>
     */
    @Override
    public List<String> getData(String batchNo, CollectionAchieveContext context) {
        //获取时间段内的数据
        return plcRepayResultRecordMapper.selectDistinctCaseNumberByTime(context.getStartTime(), context.getEndTime());
    }

    /**
     * 处理数据
     * @param context 上下文对象
     * @param caseNumbers  caseNumbers
     */
    @Override
    public void dealData(CollectionAchieveContext context, List<String> caseNumbers) {
        //直接交给aresplus处理大批量数据
        CollectionAchieveListReq req = new CollectionAchieveListReq();
        req.setCaseNumbers(caseNumbers);
        try {
            caseInfoFeignClient.calculateCollectionAchieve(req);
        } catch (Exception e) {
            log.warn("caseInfoFeignClient.calculateCollectionAchieve error", e);
        }
        context.setCurrentShardingDataNum(context.getCurrentShardingDataNum() + caseNumbers.size());
        // 更新成功数据量
        context.setSuccessDataNum(context.getSuccessDataNum() + caseNumbers.size());
    }

    /**
     * 后置处理
     * @param context 上下文对象
     */
    @Override
    public void postExecute(CollectionAchieveContext context) {
        String redisKey = RedisConstant.REDIS_KEY_PREFIX+RedisConstant.USER_VIOLATION_REDIS + context.getBatchNo() + Constants.DOWN;
        distributedLock.lock(redisKey);
        try {
            int shardingItem=context.getShardingItem();
            String batchNo = context.getBatchNo(),
                    type=CollectionJobEnum.COLLECTION_ACHIEVE_JOB.toString(),
                    tenantCode=Constants.SHE_HE;
            /*  1、更新子表
             */
            plcBatchJobService.updateByBatchNoAndJobTypeAndShardingItem(context.getCurrentShardingDataNum(),batchNo,type,shardingItem+"",tenantCode);
            /*  2、完成导入：更新主表
             */
            if (context.getShardingTotal()==plcBatchJobService.countByStatusAndBatchNoAndJobType(batchNo,type,tenantCode)){
                plcBatchJobService.updateByBatchNoAndJobType(context.getCurrentShardingDataNum(),batchNo,type,tenantCode);
            }
        }catch (Exception e) {
            log.error("违规导入，主子表更新异常：", e);
        }finally {
            distributedLock.unlock(redisKey);
        }
    }

    /**
     * 数据拆分
     * @return 100
     */
    @Override
    public int dataSplitQuantity() {
        return 100;
    }

    /**
     * 中断
     *
     * @param context context
     * @throws CjjClientException throw CjjClientException when interrupt
     */
    protected void throwExceptionWhenInterrupt(DpOssContext context) {
        // Interrupt
        JobConfig jobConfig = configs.getJobConfig();
        if (jobConfig.getInterruptJobType().contains(CollectionJobEnum.VIOLATION_IMPORT_JOB.name())) {
            throw new CjjClientException(ResponseCode.JOB_INTERRUPT_ERROR.getCode(), ResponseCode.JOB_INTERRUPT_ERROR.getMsg());
        }
    }
}
