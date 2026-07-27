package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatus;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusExample;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoExt;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoExtMapper;
import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushTobCustomerInfoDf;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobCustomerInfoDfExtMapper;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.service.AdsAppCollectTobPushCustomerInfoDfService;
import cn.caijiajia.aresjob.service.CustInfoImportService;
import cn.caijiajia.aresjob.service.PlcBatchJobService;
import cn.caijiajia.aresjob.service.PlcCaseInfoService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TenantCaseInfoImportJobService extends CollectionAbstractService<CollectionContext,Long> {
    private final Logger logger = LoggerFactory.getLogger(CollectionAbstractService.class);

    @Autowired
    private PlcBatchJobService plcBatchJobService;

    @Autowired
    private AdsAppCollectPushTobCustomerInfoDfExtMapper adsCustomerInfoDfExtMapper;

    @Autowired
    private  PlcCaseInfoExtMapper plcCaseInfoExtMapper;

    @Autowired
    private AdsAppCollectTobPushCustomerInfoDfService adsCustomerInfoDfService;

    @Autowired
    private PlcCaseInfoService plcCaseInfoService;
    @Resource
    private CustInfoImportService custInfoImportService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;

    @Resource(name = "aresjob")
    private RedisClient redisClient;

    public static final String REDIS_CASE_INFO_COUNT ="tenantCaseInfoImportJobCount";

    @Override
    public String getBatchNo(CollectionContext context) { //1、获取批次号
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }

    @Override
    public boolean isExecute(CollectionContext context) {
        String key = getRedisKey(context);
        distributedLock.lock(key);
        try {
            String batchNo = context.getBatchNo(),
                    tenantCode=context.getTenantCode(),
                    done=CollectionJobStatusEnum.DONE.toString(),
                    caseInfoJob=CollectionJobEnum.TENANT_CASE_INFO_JOB.toString(),
                    dayClearJob=CollectionJobEnum.DAY_CLEAR_JOB.toString(),
                    outCollectionJob=CollectionJobEnum.TENANT_OUT_COLLECTION_JOB.toString();
            int shardingItem =context.getShardingItem();
            /* 1、本身未完成
             */
            String status =plcBatchJobService.getStatusByBatchNoJobTenant(batchNo,caseInfoJob,tenantCode);
            if(done.equals(status)){
                logger.info("案件导入，status:{}", status);
                return false;
            }
            // 判断前置依赖job是否完成
            PlcBatchJobStatusExample dependencyExample = new PlcBatchJobStatusExample();
            dependencyExample.createCriteria()
                    .andBatchNoEqualTo(context.getBatchNo())
                    .andJobTypeEqualTo(CollectionJobEnum.TENANT_BATCH_UPDATE_UID_JOB.name())
                    .andTenantCodeEqualTo(context.getTenantCode());
            List<PlcBatchJobStatus> mtCaseDecisionStatus = plcBatchJobStatusMapper.selectByExample(dependencyExample);

            if (CollectionUtils.isEmpty(mtCaseDecisionStatus)) {
                return false;
            }
            PlcBatchJobStatus plcBatchJobStatus = mtCaseDecisionStatus.get(0);
            logger.info("依赖批量更新uid任务状态为{},当前时间为{}",plcBatchJobStatus.getStatus(),System.currentTimeMillis());
            if (!Objects.equals(plcBatchJobStatus.getStatus(), CollectionJobStatusEnum.DONE.name())) {
                return false;
            }
            /*  3、插入主表
             */
            if(ObjectUtil.isEmpty(status)) {
                initParentJob(batchNo,caseInfoJob,tenantCode);
            }
            /* 2、子表不为空 返回，往下走说明子表为空
             */
            String plcBatchJobStatusChildStatus = plcBatchJobService.getChildStatusByBatchNoJobTenant(batchNo,caseInfoJob,tenantCode,shardingItem+"");
            if(ObjectUtil.isNotEmpty(plcBatchJobStatusChildStatus)){
                logger.info("案件导入，plcBatchJobStatusChildStatus:{}",plcBatchJobStatusChildStatus);
                return  false;
            }
            /* 4、插入子表
             */
            this.initChildJob(batchNo, caseInfoJob, shardingItem,tenantCode);
        }catch (Exception e) {
            logger.info("案件导入，校验异常", e);
        }finally {
            distributedLock.unlock(key);
        }
        return true;
    }

    @Override
    public List<Long> getData(String batchNo, CollectionContext context) {//3、获取索引
        List<Long> idList;
        if (Objects.equals(context.getShardingTotal(), 1) || Objects.equals(context.getShardingTotal(), 0)) {
            idList = adsCustomerInfoDfExtMapper.queryAllId(context.getBatchNo(), context.getTenantCode());
        } else {
            idList = adsCustomerInfoDfExtMapper.queryAllIdBySharding(context.getBatchNo(),
                    context.getTenantCode(),
                    context.getShardingTotal(),
                    context.getShardingItem());
        }
        return idList;
    }
    /*
        根据索引捞数据源数据A、根据A的客户号从目的源捞数据B
        A、B无重合：A全部插入
        A、B有重合：B中的数据在A中有的为更新数据、剩余的为插入数据
     */
    @Override
    public void dealData(CollectionContext context, List<Long> list) {
        List<AdsAppCollectPushTobCustomerInfoDf> adsCustomerInfoDfs = adsCustomerInfoDfService.selectByIds(list,context.getTenantCode());
        HashMap<String, AdsAppCollectPushTobCustomerInfoDf> customerInfoDfHashMap = new HashMap<>();
        List<String> customerNos = new ArrayList<>();
        // 所有扩展数据
        List<PlcCaseInfoExt> allCaseInfoExtList = new ArrayList<>(list.size());
        adsCustomerInfoDfs.forEach(adsCustomerInfoDf -> {
            customerInfoDfHashMap.put(adsCustomerInfoDf.getCaseNo(),adsCustomerInfoDf);
            customerNos.add(adsCustomerInfoDf.getCaseNo());
            allCaseInfoExtList.add(this.convertBeanToBeanExt(adsCustomerInfoDf));
        });
        List<PlcCaseInfo> caseInfos =plcCaseInfoService.queryByCustomerNos(customerNos);
        ArrayList<PlcCaseInfo> caseInfosInserts = new ArrayList<>();
        ArrayList<PlcCaseInfo> caseInfosUpdates = new ArrayList<>();
        if(!ObjectUtil.isEmpty(caseInfos)){
            caseInfos.forEach(caseInfo -> {
                AdsAppCollectPushTobCustomerInfoDf customerInfoDf = customerInfoDfHashMap.get(caseInfo.getCaseNumber());
                if(!ObjectUtils.isEmpty(customerInfoDf)){
                    convertBeanToBean(customerInfoDf, caseInfo,"update");
                    caseInfo.setOverDate(null);
                    caseInfosUpdates.add(caseInfo);
                    customerInfoDfHashMap.remove(caseInfo.getCaseNumber());
                }
            });
            if(!CollectionUtils.isEmpty(customerInfoDfHashMap)){
                Object[] key = customerInfoDfHashMap.keySet().toArray();
                for (int i = 0; i < customerInfoDfHashMap.size(); i++) {
                    AdsAppCollectPushTobCustomerInfoDf customerInfoDf = customerInfoDfHashMap.get(key[i]);
                    PlcCaseInfo caseInfo = new PlcCaseInfo();
                    convertBeanToBean(customerInfoDf, caseInfo,"add");
                    caseInfosInserts.add(caseInfo);
                }
            }
        }else {
            adsCustomerInfoDfs.forEach(adsCustomerInfoDf -> {
                PlcCaseInfo caseInfo = new PlcCaseInfo();
                convertBeanToBean(adsCustomerInfoDf, caseInfo,"add");
                caseInfosInserts.add(caseInfo);
            });
        }
        updateOrInsert(caseInfosInserts,caseInfosUpdates,context);
        // 扩展表
        custInfoImportService.updateOrInsertCaseInfoExt(customerNos, allCaseInfoExtList);
    }

    private void updateOrInsert(List<PlcCaseInfo> inserts , List<PlcCaseInfo> updates,CollectionContext context ){
        List<PlcCaseInfo> insertsFilter=inserts.stream().filter(e->ObjectUtil.isNotEmpty(e.getCaseNumber())).collect(Collectors.toList());//过滤客户号为空的数据
        List<PlcCaseInfo> updatesFilter=updates.stream().filter(e->ObjectUtil.isNotEmpty(e.getCaseNumber())).collect(Collectors.toList());
        //标志位+批次号+租号 - 主表、标志位+批次号+租号+分片 - 子表
        String redisKeyFather=REDIS_CASE_INFO_COUNT+context.getBatchNo()+context.getTenantCode(),redisKeyChild=redisKeyFather+context.getShardingItem();
        if(!CollectionUtils.isEmpty(insertsFilter)){
            plcCaseInfoExtMapper.insertBatch(insertsFilter);
            redisClient.getRedisOps().opsForValue().increment(redisKeyFather, insertsFilter.size());
            redisClient.getRedisOps().opsForValue().increment(redisKeyChild, insertsFilter.size());
        }
        if(!CollectionUtils.isEmpty(updatesFilter)){
            plcCaseInfoExtMapper.updateBatch(updatesFilter);
            redisClient.getRedisOps().opsForValue().increment(redisKeyFather, updatesFilter.size());
            redisClient.getRedisOps().opsForValue().increment(redisKeyChild, updatesFilter.size());
        }
    }

    private void  convertBeanToBean(AdsAppCollectPushTobCustomerInfoDf source, PlcCaseInfo target,String type){
        if("update".equals(type)){
            target.setId(source.getId());
        }else {
            target.setAllocatedStatus("TO_BE_DISTRIBUTED");
            target.setCreatedAt(new Date());
        }
        target.setUid(source.getCuid());
        target.setCaseNumber(source.getCaseNo());
        target.setTotalOverdueAmount(source.getTotalOverdueAmount()==null?source.getTotalOverdueAmount():source.getTotalOverdueAmount().movePointLeft(2));
        target.setTotalUnpaidAmount(source.getTotalUnpaidAmount()==null?source.getTotalUnpaidAmount():source.getTotalUnpaidAmount().movePointLeft(2));
        target.setTotalUnpaidPrincipal(source.getTotalUnpaidPrincipal()==null?source.getTotalUnpaidPrincipal():source.getTotalUnpaidPrincipal().movePointLeft(2));
        target.setTotalOverduePrincipal(source.getTotalOverduePrincipal()==null?source.getTotalOverduePrincipal():source.getTotalOverduePrincipal().movePointLeft(2));
        target.setLimitRate(source.getLimitRate());
        target.setHistoryMaxOverdueAmount(source.getHistoryMaxOverdueAmount()==null?source.getHistoryMaxOverdueAmount():source.getHistoryMaxOverdueAmount().movePointLeft(2));
        target.setHistoryMaxOverduePeriodDays(source.getHistoryMaxOverdueDays());
        target.setDueDate(source.getDueDate());
        target.setLastRepaymentTime(source.getLastRepaymentTime());
        target.setCollectionAllCount(source.getCollectionAllCount());
        target.setCollectionM2Count(source.getCollectionM2Count());
        target.setCurrentScheduleTotalAmount(source.getCurrentScheduleTotalAmount()==null?source.getCurrentScheduleTotalAmount():source.getCurrentScheduleTotalAmount().movePointLeft(2));
        target.setOverdueDays(source.getOverdueDays());
        target.setCustomerCity(source.getCustomerCity());
        target.setCustomerName(source.getCustomerName());
        target.setCustomerNation(source.getCustomerNation());
        target.setEducationDegree(source.getEducationDegree());
        target.setTotalLimit(source.getTotalLimit()==null?source.getTotalLimit():source.getTotalLimit().movePointLeft(2));
        target.setOverdueStatus(source.getOverdueStatus());
        target.setBatchNumber(source.getBatchNo());
        target.setIdCard(source.getIdNumber());
        target.setCollectionStatus("入催");
        target.setOuterSign((byte)0);
        target.setUpdatedAt(new Date());
        target.setTenantCode(source.getTenantCode());
        target.setFollowupStatus("NO");
        String stopCollectionStatus = target.getStopCollectionStatus();
        target.setStopCollectionStatus(StringUtils.isBlank(stopCollectionStatus) ? "NO" : stopCollectionStatus);
        target.setRecommendScore(-1);
    }

    /**
     * 转为扩展表数据
     *
     * @param adsCustomerInfoDf adsCustomerInfoDf
     * @return PlcCaseInfoExt
     */
    private PlcCaseInfoExt convertBeanToBeanExt(AdsAppCollectPushTobCustomerInfoDf adsCustomerInfoDf) {
        PlcCaseInfoExt target = new PlcCaseInfoExt();
        target.setCaseNumber(adsCustomerInfoDf.getCaseNo());
        String channelUid = adsCustomerInfoDf.getChannelUid();
        String channelCustNo = adsCustomerInfoDf.getChannelCustNo();
        target.setChannelCustNo(StringUtils.isBlank(channelUid) ? channelCustNo : channelUid);
        return target;
    }

    @Override
    public int dataSplitQuantity() {
        return 300;
    }

    @Override
    public void postExecute(CollectionContext context) {
        String key = getRedisKey(context);
        distributedLock.lock(key);
        try {
            int shardingItem=context.getShardingItem();
            String batchNo = context.getBatchNo(),
                    redisKeyFather=REDIS_CASE_INFO_COUNT+context.getBatchNo()+context.getTenantCode(),
                    redisKeyChild=redisKeyFather+shardingItem,
                    type=CollectionJobEnum.TENANT_CASE_INFO_JOB.toString(),
                    tenantCode=context.getTenantCode();
            /*  1、更新子表
             */
            Long shardingItemCount=redisClient.getRedisOps().opsForValue().increment(redisKeyChild, 0);
            plcBatchJobService.updateByBatchNoAndJobTypeAndShardingItem(shardingItemCount,batchNo,type,shardingItem+"",tenantCode);
            redisClient.delete(redisKeyChild);
            /*  2、完成导入：更新主表
             */
            if (context.getShardingTotal()==plcBatchJobService.countByStatusAndBatchNoAndJobType(batchNo,type,tenantCode)){
                Long totalCount= redisClient.getRedisOps().opsForValue().increment(redisKeyFather, 0);
                plcBatchJobService.updateByBatchNoAndJobType(totalCount,batchNo,type,tenantCode);
                redisClient.delete(redisKeyFather);
            }
        }catch (Exception e) {
            logger.error("案件导入，主子表更新异常：", e);
        }finally {
            distributedLock.unlock(key);
        }
    }

    public String getRedisKey(CollectionContext collectionContext){
        return RedisConstant.REDIS_KEY_PREFIX + CollectionJobEnum.TENANT_CASE_INFO_JOB.toString() + "_" + collectionContext.getTenantCode();
    }
}
