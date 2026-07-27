package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatus;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusExample;
import cn.caijiajia.aresjob.ares.domain.PlcLoanInfo;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcLoanInfoExtMapper;
import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushTobOrderInfoDf;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobOrderInfoDfExtMapper;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.service.AdsAppCollectPushTobOrderInfoDfService;
import cn.caijiajia.aresjob.service.PlcBatchJobService;
import cn.caijiajia.aresjob.service.PlcLoanInfoService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;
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
public class TenantOrderInfoImportJobService extends CollectionAbstractService<CollectionContext,Long> {
    private final Logger logger = LoggerFactory.getLogger(CollectionAbstractService.class);

    @Autowired
    private PlcBatchJobService plcBatchJobService;

    @Autowired
    private AdsAppCollectPushTobOrderInfoDfExtMapper adsOrderInfoDfExtMapper;

    @Autowired
    private AdsAppCollectPushTobOrderInfoDfService adsAppCollectPushTobOrderInfoDfService;

    @Autowired
    private PlcLoanInfoService plcLoanInfoService;

    @Autowired
    private PlcLoanInfoExtMapper plcLoanInfoExtMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;

    @Resource(name = "aresjob")
    private RedisClient redisClient;

    public static final String REDIS_ORDER_INFO_COUNT ="tenantOrderInfoImportJobCount";
    //1、获取批次号
    @Override
    public String getBatchNo(CollectionContext context) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }
    //2、job是否可以运行:判断外表、主表、子表状态
    @Override
    public boolean isExecute(CollectionContext context) {
        String key = getRedisKey(context);
        distributedLock.lock(key);
        try {
            String batchNo = context.getBatchNo(),
                    tenantCode=context.getTenantCode(),
                    done=CollectionJobStatusEnum.DONE.toString(),
                    loneInfoJob=CollectionJobEnum.TENANT_LONE_INFO_JOB.toString(),
                    dayClearJob=CollectionJobEnum.DAY_CLEAR_JOB.toString(),
                    outCollectionJob=CollectionJobEnum.TENANT_OUT_COLLECTION_JOB.toString();
            int shardingItem =context.getShardingItem();
            /* 1、本身未完成
             */
            String  status =plcBatchJobService.getStatusByBatchNoJobTenant(batchNo,loneInfoJob,tenantCode);
            if(done.equals(status)){
                logger.info("订单导入status:{}", status);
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
            if (!Objects.equals(plcBatchJobStatus.getStatus(), CollectionJobStatusEnum.DONE.name())) {
                return false;
            }
            /* 2、子表不为空 返回，往下走说明子表为空
             */
            String plcBatchJobStatusChildStatus = plcBatchJobService.getChildStatusByBatchNoJobTenant(batchNo, loneInfoJob,tenantCode,shardingItem+"");
            if(ObjectUtil.isNotEmpty(plcBatchJobStatusChildStatus)){
                logger.info("订单导入，plcBatchJobStatusChildStatus:{}",plcBatchJobStatusChildStatus);
                return  false;
            }
            /*  3、插入主表
             */
            if(ObjectUtil.isEmpty(status)) {
                initParentJob(batchNo,loneInfoJob,tenantCode);
            }
            /* 4、插入子表
             */
            this.initChildJob(batchNo, loneInfoJob, shardingItem,tenantCode);
        } finally {
            distributedLock.unlock(key);
        }
        return true;
    }
    //3获取索引
    @Override
    public List<Long> getData(String batchNo, CollectionContext context) {
        List<Long> idList;
        if (Objects.equals(context.getShardingTotal(), 1) || Objects.equals(context.getShardingTotal(), 0)) {
            idList = adsOrderInfoDfExtMapper.queryAllId(context.getBatchNo(), context.getTenantCode());
        } else {
            idList = adsOrderInfoDfExtMapper.queryAllIdBySharding(context.getBatchNo(),
                    context.getTenantCode(),
                    context.getShardingTotal(),
                    context.getShardingItem());
        }
        return idList;
    }

    @Override
    public void dealData(CollectionContext context, List<Long> list) {
        //4.1 获取中间表数据
        List<AdsAppCollectPushTobOrderInfoDf> adsOrderInfoDfs = adsAppCollectPushTobOrderInfoDfService.selectByIds(list,context.getTenantCode());
        HashMap<String, AdsAppCollectPushTobOrderInfoDf> adsOrderInfoDfHashMap = new HashMap<>();//中间表<客户号,客户对象>容器
        List<String> orderNos = new ArrayList<>();//中间表所有客户号容器
        adsOrderInfoDfs.forEach(adsOrderInfoDf -> {//装填容器
            adsOrderInfoDfHashMap.put(adsOrderInfoDf.getOrderNo(),adsOrderInfoDf);
            orderNos.add(adsOrderInfoDf.getOrderNo());
        });
        String tenantCode = context.getTenantCode();
        //4.2 根据中间表所有客户号容器获取plc_loan_info集合
        List<PlcLoanInfo> plcLoanInfos =plcLoanInfoService.queryByOrderNos(orderNos, tenantCode);
        //根据索引获取案件A集合 || A集合客户号、<客户号，案件A>放入容器中 || 根据客户号集合获取案件B集合
        ArrayList<PlcLoanInfo> inserts = new ArrayList<>();// 需要插入的数据
        ArrayList<PlcLoanInfo> updates = new ArrayList<>();//需要更新的数据
        if(!ObjectUtil.isEmpty(plcLoanInfos)){//案件B有数据：A是新数据和旧数据掺在一起
            plcLoanInfos.forEach(plcLoanInfo -> {
                AdsAppCollectPushTobOrderInfoDf adsOrderInfoDf = adsOrderInfoDfHashMap.get(plcLoanInfo.getLoanNo());
                if(!ObjectUtils.isEmpty(adsOrderInfoDf)){
                    convertBeanToBean(adsOrderInfoDf, plcLoanInfo,"update");
                    plcLoanInfo.setOverDate(null);
                    updates.add(plcLoanInfo);
                    adsOrderInfoDfHashMap.remove(plcLoanInfo.getLoanNo());//A和B中重复的部分从A中去除--去重
                }
            });
            if(!CollectionUtils.isEmpty(adsOrderInfoDfHashMap)){//去重之后剩下的就是新的
                Object[] key = adsOrderInfoDfHashMap.keySet().toArray();
                for (int i = 0; i < adsOrderInfoDfHashMap.size(); i++) {
                    AdsAppCollectPushTobOrderInfoDf adsorderInfoDf = adsOrderInfoDfHashMap.get(key[i]);
                    PlcLoanInfo loanInfo = new PlcLoanInfo();
                    convertBeanToBean(adsorderInfoDf, loanInfo,"add");
                    inserts.add(loanInfo);
                }
            }
        }else {//案件B没有数据：A的数据都是新数据
            adsOrderInfoDfs.forEach(adsOrderInfoDf -> {
                PlcLoanInfo loanInfo = new PlcLoanInfo();
                convertBeanToBean(adsOrderInfoDf, loanInfo,"add");
                inserts.add(loanInfo);
            });
        }
        updateOrInsert(inserts,updates,context);
    }

    private void updateOrInsert(List<PlcLoanInfo> inserts , List<PlcLoanInfo> updates,CollectionContext context ){
        List<PlcLoanInfo> insertsFilter =inserts.stream().filter(e->ObjectUtil.isNotEmpty(e.getCaseNumber())).collect(Collectors.toList());
        List<PlcLoanInfo> updatesFilter =updates.stream().filter(e->ObjectUtil.isNotEmpty(e.getCaseNumber())).collect(Collectors.toList());
        //标志位+批次号+租号 - 主表、标志位+批次号+租号+分片 - 子表
        String redisKeyFather=REDIS_ORDER_INFO_COUNT+context.getBatchNo()+context.getTenantCode(),
                redisKeyChild=redisKeyFather+context.getShardingItem();
        if(!CollectionUtils.isEmpty(insertsFilter)){
            plcLoanInfoExtMapper.insertBatch(insertsFilter);
            redisClient.getRedisOps().opsForValue().increment(redisKeyFather, insertsFilter.size());
            redisClient.getRedisOps().opsForValue().increment(redisKeyChild, insertsFilter.size());
        }
        if(!CollectionUtils.isEmpty(updatesFilter)){
            plcLoanInfoExtMapper.updateBatch(updatesFilter);
            redisClient.getRedisOps().opsForValue().increment(redisKeyFather, updatesFilter.size());
            redisClient.getRedisOps().opsForValue().increment(redisKeyChild, updatesFilter.size());
        }
    }
    //字段转换
    private void  convertBeanToBean(AdsAppCollectPushTobOrderInfoDf source, PlcLoanInfo target,String type){
        if("update".equals(type)){
            target.setId(source.getId());
        }else {
            target.setCreatedAt(new Date());
        }
        target.setLoanNo(source.getOrderNo());
        target.setCaseNumber(source.getCaseNo());
        target.setAccountNo(source.getAccountNo());
        target.setOverdueDays(source.getOverdueDays());
        target.setOverdueStatus(source.getOverdueStatus());
        target.setCrtTime(source.getCrtTime());
        target.setDueDate(source.getDueDate());
        target.setOrderType(source.getOrderType());
        target.setLastRepaymentTime(source.getLastRepaymentTime());
        target.setFundChannel(source.getFundChannel());
        target.setLoanCardBank(source.getLoanCardBank());
        target.setLoanCardNo(source.getLoanCardNo());
        target.setTotalStage(source.getTotalStage());
        target.setMinOverdueStage(source.getMinOverdueStage());
        target.setOrderChannel(source.getOrderChannel());
        target.setOrderStatus(source.getOrderStatus());
        target.setBatchNo(source.getBatchNo());
        target.setOrderAmount(source.getTotalOrderAmount());//单位分
        target.setOrderPrinciple(source.getTotalOrderAmount()==null?source.getTotalOrderAmount():source.getTotalOrderAmount().movePointLeft(2));//单位元
        target.setCollectionStatus("入催");
        target.setUpdatedAt(new Date());
        target.setTenantCode(source.getTenantCode());
        target.setCorporateAccount(source.getCorporateAccount());

//      target.setAccountLimit(source.getAccountLimit()==null?source.getAccountLimit():source.getAccountLimit().movePointLeft(2));//账户额度
//      target.setAccountType(source.getac());//账户类型
//      target.setIsSpecialFund(source.getIsSpecialFund());//是否特殊资方
//      target.setApiUid(source.getApiUid());//API渠道业务号
//      target.setDataTag(source.getDataTag());//数据标签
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
                    redisKeyFather=REDIS_ORDER_INFO_COUNT+context.getBatchNo()+context.getTenantCode(),
                    redisKeyChild=redisKeyFather+shardingItem,
                    type=CollectionJobEnum.TENANT_LONE_INFO_JOB.toString(), tenantCode=context.getTenantCode();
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
            logger.error("订单导入，主子表更新异常：", e);
        }finally {
            distributedLock.unlock(key);
        }
    }

    public String getRedisKey(CollectionContext collectionContext){
        return RedisConstant.REDIS_KEY_PREFIX + CollectionJobEnum.TENANT_LONE_INFO_JOB.toString() + "_" + collectionContext.getTenantCode();
    }
}
