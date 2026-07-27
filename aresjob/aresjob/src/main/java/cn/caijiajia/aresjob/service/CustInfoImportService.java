package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatus;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusChild;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoExt;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoExtMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.converter.CaseInfoConverter;
import cn.caijiajia.aresjob.datahub.dao.AdsAppCollectPushCustomerInfoDfDAO;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectPushCustomerInfoDf;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectPushCustomerInfoDfExample;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.caijiajia.aresjob.constant.RedisConstant.REDIS_CASE_INFO_COUNT;

/**
 * 客户信息导入
 */
@Service
@Slf4j
public class CustInfoImportService extends CollectionAbstractService<CollectionContext, Integer> {

    @Resource(name = "aresjob")
    private RedisClient redisClient;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private Configs configs;
    @Resource
    private AdsAppCollectPushCustomerInfoDfDAO adsAppCollectPushCustomerInfoDfDAO;
    @Autowired
    private PlcCaseInfoService plcCaseInfoService;
    @Autowired
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;
    @Autowired
    private PlcBatchJobService plcBatchJobService;
    @Autowired
    private PlcDayJobLogService dayJobLogService;
    @Autowired
    private CaseInfoConverter caseInfoConverter;

    /**
     * 是否执行
     * @param context 上下文
     * @return 是否执行
     */
    @Override
    public boolean isExecute(CollectionContext context) {
        String batchNo = context.getBatchNo();
        String jobType = context.getCollectionJobEnum().name();
        String lock = RedisConstant.REDIS_KEY_PREFIX + jobType + "_" + batchNo + "_" + context.getTenantCode();
        try {
            distributedLock.lock(lock);

            List<String> dependenceCollectionJobs = context.getDependenceCollectionJobs();
            if(!CollectionUtils.isEmpty(dependenceCollectionJobs)){
                List<PlcBatchJobStatus> statusByList = plcBatchJobService.findStatusByList(batchNo, dependenceCollectionJobs);
                if(CollectionUtils.isEmpty(statusByList)){
                    log.info("CustInfoImportService前置job未完成：" + JSON.toJSONString(dependenceCollectionJobs));
                    return false;
                }
                Map<String, String> map = statusByList.stream().collect(Collectors.toMap(PlcBatchJobStatus::getJobType, PlcBatchJobStatus::getStatus, (key1, key2) -> key2));
                for (String dependenceCollectionJob: dependenceCollectionJobs) {
                    if(!CollectionJobStatusEnum.DONE.name().equals(map.get(dependenceCollectionJob))){
                        log.info("CustInfoImportService前置job未完成：" + dependenceCollectionJob);
                        return false;
                    }
                }
            }

            Integer shardingItem = context.getShardingItem();
            PlcBatchJobStatusChild plcBatchJobStatusChild = plcBatchJobService.selectChildByBatchNoAndJobTypeAndItem(batchNo, jobType, shardingItem);
            if(Objects.nonNull(plcBatchJobStatusChild)){
                log.info("案件导入子任务已存在");
                return false;
            }
            //看主任务是否完成
            String status = plcBatchJobService.findStatus(batchNo, jobType);
            if(StringUtils.isNotEmpty(status) && CollectionJobStatusEnum.DONE.name().equals(status)){
                log.info("案件导入已完成");
                return false;
            }

            //初始化父job
            if (StringUtils.isBlank(status)) {
                initParentJob(context.getBatchNo(), jobType,context.getTenantCode());
            }
            //初始化子job
            initChildJob(context.getBatchNo(), jobType,context.getShardingItem(),context.getTenantCode());
            log.info("案件导入当前节点：{}",shardingItem);
            return true;
        }catch (Exception e){
            log.info("订单导入job异常", e);
            return false;
        }finally {
            distributedLock.unlock(lock);
        }
    }

    /**
     * 获取batchNo
     * @param context 上下文
     * @return batchNo
     */
    @Override
    public String getBatchNo(CollectionContext context) {
        return BatchNoUtil.getSimpleBatchNo();
    }

    /**
     * 获取数据
     * @param batchNo batchNo
     * @param context 上下文
     * @return 数据
     */
    @Override
    public List<Integer> getData(String batchNo, CollectionContext context) {
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        return adsAppCollectPushCustomerInfoDfDAO.selectByBatchNoAndSharding(batchNo, shardingTotal, shardingItem);
    }

    /**
     * 处理数据
     * @param context 上下文
     * @param ids       ids
     */
    @Override
    public void dealData(CollectionContext context, List<Integer> ids) {
        if(IterableUtils.isEmpty(ids)){
            return;
        }
        String batchNo = context.getBatchNo();
        try {
            AdsAppCollectPushCustomerInfoDfExample example = new AdsAppCollectPushCustomerInfoDfExample();
            example.createCriteria().andEtlIdIn(ids);
            List<AdsAppCollectPushCustomerInfoDf> mtCustInfos = adsAppCollectPushCustomerInfoDfDAO.selectByExample(example);
            HashMap<String, AdsAppCollectPushCustomerInfoDf> mtCaseInfoHashMap = new HashMap<>();
            //获得中间表所有客户号
            ArrayList<String> customerNos = new ArrayList<>();
            // 需要插入的数据
            ArrayList<PlcCaseInfo> caseInfosInserts = new ArrayList<>();
            //需要更新的数据
            ArrayList<PlcCaseInfo> caseInfosUpdates = new ArrayList<>();
            // 所有扩展数据
            List<PlcCaseInfoExt> allCaseInfoExtList = new ArrayList<>(ids.size());
            mtCustInfos.forEach(mtCaseInfo -> {
                mtCaseInfoHashMap.put(mtCaseInfo.getCustomerNo(),mtCaseInfo);
                customerNos.add(mtCaseInfo.getCustomerNo());
                allCaseInfoExtList.add(this.convertBeanToBean(mtCaseInfo));
            });
            List<PlcCaseInfo> caseInfos = plcCaseInfoService.queryByCustomerNos(customerNos);
            if(!IterableUtils.isEmpty(caseInfos)){
                caseInfos.forEach(caseInfo -> {
                    AdsAppCollectPushCustomerInfoDf mtCaseInfo = mtCaseInfoHashMap.get(caseInfo.getCaseNumber());
                    if(!ObjectUtils.isEmpty(mtCaseInfo)){
                        PlcCaseInfo plcCaseInfo = caseInfoConverter.toPlcCaseInfo(mtCaseInfo);
                        caseInfo.setOverDate(null);
                        caseInfosUpdates.add(plcCaseInfo);
                        mtCaseInfoHashMap.remove(caseInfo.getCaseNumber());
                    }
                });
                if(!CollectionUtils.isEmpty(mtCaseInfoHashMap)){
                    Object[] key = mtCaseInfoHashMap.keySet().toArray();
                    for (int i = 0; i < mtCaseInfoHashMap.size(); i++) {
                        AdsAppCollectPushCustomerInfoDf mtCaseInfo = mtCaseInfoHashMap.get(key[i]);
                        PlcCaseInfo caseInfo = caseInfoConverter.toPlcCaseInfo(mtCaseInfo);
                        caseInfosInserts.add(caseInfo);
                    }
                }
            }else {
                mtCustInfos.forEach(mtCaseInfo -> {
                    PlcCaseInfo caseInfo = caseInfoConverter.toPlcCaseInfo(mtCaseInfo);
                    caseInfosInserts.add(caseInfo);
                });
            }
            updateOrInsert(caseInfosInserts,caseInfosUpdates, batchNo);
            this.updateOrInsertCaseInfoExt(customerNos, allCaseInfoExtList);
        } finally {
            context.getCompleteCount().addAndGet(ids.size());
            redisClient.getRedisOps().opsForValue().increment(REDIS_CASE_INFO_COUNT+batchNo, ids.size());
        }
    }

    /**
     * 执行后
     * @param context 上下文对象
     */
    @Override
    public void postExecute(CollectionContext context) {
        //执行规则码变化操作
        String batchNo = context.getBatchNo();
        String jobType = context.getCollectionJobEnum().name();
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        long completeCount = context.getCompleteCount().longValue();
        //更新子job
        updateChildJobStatus(batchNo, jobType, shardingItem,
                context.getTenantCode(), CollectionJobStatusEnum.DONE.name(), completeCount);
        String lock = RedisConstant.REDIS_KEY_PREFIX + jobType + "_" + batchNo + "_" + context.getTenantCode();
        try {
            distributedLock.lock(lock);
            String parentStatus = plcBatchJobService.getStatusByBatchNoJobTenant(batchNo,
                    jobType,context.getTenantCode());
            if (StringUtils.equals(parentStatus, CollectionJobStatusEnum.DONE.name())) {
                return;
            }
            //父job未完成
            int childDoneCount = plcBatchJobService.getDoneStatusNumByBatchNoJobTenant(batchNo,
                    jobType,context.getTenantCode());
            if (shardingTotal == childDoneCount) {
                Long caseInfoIds = adsAppCollectPushCustomerInfoDfDAO.countByBatchNo(batchNo);
                Long caseInfoCount =redisClient.getRedisOps().opsForValue().increment(REDIS_CASE_INFO_COUNT+batchNo, 0);
                redisClient.getRedisOps().expire(REDIS_CASE_INFO_COUNT+batchNo,2, TimeUnit.HOURS);
                int doneStatusByType = plcBatchJobService.countByStatusAndBatchNoAndJobType(batchNo, jobType, Tenant.SHUHE.getCode());
                if (caseInfoIds.equals(caseInfoCount)||shardingTotal==doneStatusByType){
                    plcBatchJobService.updateStatusByBatchNoJobTenant(batchNo, jobType, Tenant.SHUHE.getCode(), CollectionJobStatusEnum.DONE.name(), caseInfoIds);
                    saveJobLog(caseInfoIds, batchNo, jobType);
                    redisClient.delete(REDIS_CASE_INFO_COUNT+batchNo);
                    redisClient.delete(REDIS_CASE_INFO_COUNT+"errCount"+batchNo);
                    redisClient.delete(REDIS_CASE_INFO_COUNT+"updateCount"+batchNo);
                }
            }
        } finally {
            distributedLock.unlock(lock);
        }
    }

    /**
     * 数据拆分数量
     * @return int
     */
    @Override
    public int dataSplitQuantity() {
        return configs.getDayClearBatchMaxCount();
    }

    /**
     * 记录跑批详情
     * @param caseResultInfoIds caseResultInfoIds
     * @param batchNo batchNo
     * @param jobName jobName
     */
    public void saveJobLog(Long caseResultInfoIds, String batchNo, String jobName){
        Date begin = plcBatchJobService.findBeginDateByType(batchNo, jobName);
        if(begin==null){
            log.info("未查到类型：{},批次号：{}的开始时间", jobName, batchNo);
            return;
        }
        Long caseResultInfoErrorCount = redisClient.getRedisOps().opsForValue().increment(REDIS_CASE_INFO_COUNT+"errCount"+batchNo, 0);
        if(Objects.isNull(caseResultInfoErrorCount)){
            caseResultInfoErrorCount = 0L;
        }
        Long increment = redisClient.getRedisOps().opsForValue().increment(REDIS_CASE_INFO_COUNT + "updateCount" + batchNo, 0);
        if (Objects.isNull(increment)){
            increment = 0L;
        }
        String log ="新增成功案件数量："+(caseResultInfoIds-caseResultInfoErrorCount-increment)+",更新成功案件数量："+increment+",失败数量："+caseResultInfoErrorCount;
        dayJobLogService.insertPlcDayJobLog(begin, batchNo, jobName, log);
    }

    /**
     * 更新或新增
     * @param caseInfosInserts caseInfosInserts
     * @param caseInfosUpdates caseInfosUpdates
     */
    private void updateOrInsert(List<PlcCaseInfo> caseInfosInserts , List<PlcCaseInfo> caseInfosUpdates, String batchNo){
        if(!CollectionUtils.isEmpty(caseInfosInserts)){
            batchInsertCaseInfo(caseInfosInserts, batchNo);
        }
        if(!CollectionUtils.isEmpty(caseInfosUpdates)){
            batchUpdateCaseInfo(caseInfosUpdates, batchNo);
            redisClient.getRedisOps().opsForValue().increment(REDIS_CASE_INFO_COUNT+"updateCount"+batchNo, caseInfosUpdates.size());
        }
    }

    /**
     * updateOrInsertCaseInfoExt
     *
     * @param caseNumberList  客户号
     * @param caseInfoExtList 案件扩展信息
     */
    public void updateOrInsertCaseInfoExt(List<String> caseNumberList, List<PlcCaseInfoExt> caseInfoExtList) {
        // 需要插入的数据
        List<PlcCaseInfoExt> caseInfoExtInsertList = new ArrayList<>();
        // 需要更新的数据
        List<PlcCaseInfoExt> caseInfoExtUpdateList = new ArrayList<>();
        List<String> caseNumberDbList = plcCaseInfoExtMapper.selectCaseNumberByCaseNumber(caseNumberList);
        caseInfoExtList.forEach(caseExtend -> {
            if (caseNumberDbList.contains(caseExtend.getCaseNumber())) {
                caseInfoExtUpdateList.add(caseExtend);
            } else {
                caseInfoExtInsertList.add(caseExtend);
            }
        });
        if (!CollectionUtils.isEmpty(caseInfoExtInsertList)) {
            this.batchInsertCaseInfoExt(caseInfoExtInsertList);
        }
        if (!CollectionUtils.isEmpty(caseInfoExtUpdateList)) {
            this.batchUpdateCaseInfoExt(caseInfoExtUpdateList);
        }
    }

    /**
     * 转换bean
     * @param source 原始数据
     * @param target 目标数据
     */
//    private void  convertBenaToBena(AdsAppCollectPushCustomerInfoDf source, PlcCaseInfo target){
//        target.setCaseNumber(source.getCustomerNo());
//        target.setUid(source.getUid());
//        target.setCustomerName(source.getCustomerName());
//        target.setCustomerNation(source.getCustomerNation());
//        target.setEducationDegree(source.getEducationDegree());
//        //案件总金额
//        target.setTotalLimit(source.getTotalLimit()==null?source.getTotalLimit():source.getTotalLimit().movePointLeft(2));
//        target.setTotalUnpaidAmount(source.getTotalUnpaidAmount()==null?source.getTotalUnpaidAmount():source.getTotalUnpaidAmount().movePointLeft(2));
//        target.setTotalOverdueAmount(source.getTotalOverdueAmount()==null?source.getTotalOverdueAmount():source.getTotalOverdueAmount().movePointLeft(2));
//        target.setHistoryMaxOverdueAmount(source.getHistoryMaxOverdueAmount()==null?source.getHistoryMaxOverdueAmount():source.getHistoryMaxOverdueAmount().movePointLeft(2));
//        target.setHistoryMaxOverduePeriodDays(source.getHistoryMaxOverdueDays());
//        target.setOverdueStatus(source.getOverdueStatus());
//        target.setOverdueDays(source.getOverdueDays());
//        target.setTotalOverduePrincipal(source.getTotalOverduePrincipal()==null?source.getTotalOverduePrincipal():source.getTotalOverduePrincipal().movePointLeft(2));
//        target.setTotalUnpaidPrincipal(source.getTotalUnpaidPrincipal()==null?source.getTotalUnpaidPrincipal():source.getTotalUnpaidPrincipal().movePointLeft(2));
//        target.setLimitRate(source.getLimitRate());
//        target.setDueDate(source.getDueDate());
//        target.setLastRepaymentTime(source.getLastRepaymentTime());
//        target.setCustomerCity(source.getCustomerCity());
//        target.setCollectionAllCount(source.getCollectionAllCount());
//        target.setCollectionM2Count(source.getCollectionM2Count());
//        target.setCurrentScheduleTotalAmount(source.getCurrentScheduleTotalAmount()==null?source.getCurrentScheduleTotalAmount():source.getCurrentScheduleTotalAmount().movePointLeft(2));
//        target.setBatchNumber(source.getBatchNo());
//        target.setCollectionStatus("入催");
//        target.setApiChannelList(source.getApiChannelList());
//        target.setApiCustomer(source.getApiCustomer());
//        target.setOrderType(source.getOrderType());
//        target.setTenantCode(Tenant.SHUHE.getCode());
//    }

    /**
     * 转换bean
     * @param source AdsAppCollectPushCustomerInfoDf
     * @return PlcCaseInfoExt
     */
    private PlcCaseInfoExt convertBeanToBean(AdsAppCollectPushCustomerInfoDf source) {
        PlcCaseInfoExt target = new PlcCaseInfoExt();
        target.setCaseNumber(source.getCustomerNo());
        target.setRealTimeTotalOverdueAmount(source.getTotalOverdueAmount());
        return target;
    }

    /**
     * 批量插入案件信息
     * @param caseInfos caseInfos
     * @param batchNo batchNo
     */
    public void batchInsertCaseInfo(List<PlcCaseInfo> caseInfos, String batchNo){
        if (caseInfos.size() <= 0){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        List<List<PlcCaseInfo>> partition = Lists.partition(caseInfos, batchSize);
        for (List<PlcCaseInfo> list : partition) {
            try {
                plcCaseInfoService.plcBatchInsert(list);
            }catch (Exception e){
                for (PlcCaseInfo caseInfo: list) {
                    String caseNumber = caseInfo.getCaseNumber();
                    try {
                        plcCaseInfoService.plcOneInsert(caseInfo);
                    }catch (Exception ex){
                        redisClient.getRedisOps().opsForValue().increment(REDIS_CASE_INFO_COUNT+"errCount"+batchNo, 1);
                        log.error("caseInfosInsert,caseNumber:{},error信息{}:",caseNumber, e.getMessage());
                    }
                }
            }
        }
    }

    /**
     * 批量更新案件信息
     * @param caseInfos caseInfos
     * @param batchNo batchNo
     */
    public void batchUpdateCaseInfo(List<PlcCaseInfo> caseInfos, String batchNo){
        if (caseInfos.size() <= 0){
            //没有数据就跳出
            return;
        }
        int batchSize = configs.getAresSqlBatchSize();
        List<List<PlcCaseInfo>> partition = Lists.partition(caseInfos, batchSize);
        for (List<PlcCaseInfo> list : partition) {
            try {
                plcCaseInfoService.plcBatchUpdate(list);
            }catch (Exception e){
                for (PlcCaseInfo caseInfo: list) {
                    String caseNumber = caseInfo.getCaseNumber();
                    try {
                        plcCaseInfoService.plcOneUpdate(caseInfo);
                    }catch (Exception ex){
                        redisClient.getRedisOps().opsForValue().increment(REDIS_CASE_INFO_COUNT+"errCount"+batchNo, 1);
                        log.error("caseInfosInsert,caseNumber:{},error信息{}:",caseNumber, e.getMessage());
                    }
                }
            }
        }
    }

    /**
     * 批量插入案件扩展信息
     * @param caseInfoExts caseInfoExts
     */
    public void batchInsertCaseInfoExt(List<PlcCaseInfoExt> caseInfoExts){
        if (caseInfoExts.size() <= 0){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        List<List<PlcCaseInfoExt>> partition = Lists.partition(caseInfoExts, batchSize);
        for (List<PlcCaseInfoExt> subList : partition){
            try {
                plcCaseInfoExtMapper.plcCaseInfoExtBatchInsert(subList);
            }catch (Exception e){
                log.error("insert case extend error", e);
            }
        }
    }

    /**
     * 批量更新案件扩展信息
     * @param caseInfoExts caseInfoExts
     */
    public void batchUpdateCaseInfoExt(List<PlcCaseInfoExt> caseInfoExts){
        if (caseInfoExts.size() <= 0){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        List<List<PlcCaseInfoExt>> partition = Lists.partition(caseInfoExts, batchSize);
        for (List<PlcCaseInfoExt> subList : partition){
            try {
                plcCaseInfoExtMapper.plcCaseInfoExtBatchUpdate(subList);
            }catch (Exception e){
                log.error("update case extend error", e);
            }
        }
    }

}
