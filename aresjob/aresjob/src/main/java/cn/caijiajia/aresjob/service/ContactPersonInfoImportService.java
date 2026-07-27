package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusChild;
import cn.caijiajia.aresjob.ares.domain.PlcPersonalContact;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.converter.ContactPersonConverter;
import cn.caijiajia.aresjob.datahub.dao.AdsAppCollectPushCustomerContactInfoDiDAO;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectPushCustomerContactInfoDi;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectPushCustomerContactInfoDiExample;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.service.collectionengine.BatchJobStatusService;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.aresjob.constant.RedisConstant.REDIS_CONTACT_INFO_COUNT;

/**
 * 联系人信息导入服务
 */
@Service
@Slf4j
public class ContactPersonInfoImportService extends CollectionAbstractService<CollectionContext, Integer> {

    @Resource(name = "aresjob")
    private RedisClient redisClient;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private Configs configs;
    @Autowired
    private PlcBatchJobService plcBatchJobService;
    @Autowired
    private PlcDayJobLogService dayJobLogService;
    @Autowired
    private PlcPersonalContactService personalContactService;
    @Resource
    private BatchJobStatusService batchJobStatusService;
    @Resource
    private AdsAppCollectPushCustomerContactInfoDiDAO adsAppCollectPushCustomerContactInfoDiDAO;

    @Resource
    private ContactPersonConverter contactPersonConverter;

    /**
     * 判断是否执行
     * @param context 上下文
     * @return boolean
     */
    @Override
    public boolean isExecute(CollectionContext context) {
        String batchNo = context.getBatchNo();
        String jobType = context.getCollectionJobEnum().name();
        String lock = RedisConstant.REDIS_KEY_PREFIX + jobType + "_" + batchNo + "_" + context.getTenantCode();
        try {
            distributedLock.lock(lock);
            //查看collectionengine是否执行分案job
            if(!batchJobStatusService.isJobDone(batchNo, CollectionJobEnum.CASE_DECISION_JOB.toString())){
                log.info("CASE_DISTRIBUTE_JOB为执行未完成，不能执行");
                return false;
            }

            //看主任务是否完成
            String status = plcBatchJobService.findStatus(batchNo, jobType);
            if(StringUtils.isNotEmpty(status) && CollectionJobStatusEnum.DONE.name().equals(status)){
                log.info("联系人导入已完成");
                return false;
            }

            Integer shardingItem = context.getShardingItem();
            PlcBatchJobStatusChild plcBatchJobStatusChild = plcBatchJobService.selectChildByBatchNoAndJobTypeAndItem(batchNo, jobType, shardingItem);
            if(Objects.nonNull(plcBatchJobStatusChild)){
                log.info("联系人导入子任务已存在");
                return false;
            }

            //初始化父job
            if (StringUtils.isBlank(status)) {
                initParentJob(context.getBatchNo(), jobType,context.getTenantCode());
            }
            //初始化子job
            initChildJob(context.getBatchNo(), jobType,context.getShardingItem(),context.getTenantCode());
            log.info("联系人导入当前节点：{}",shardingItem);
            return true;
        }catch (Exception e){
            log.info("分案结果导入job异常", e);
            return false;
        }finally {
            distributedLock.unlock(lock);
        }
    }

    /**
     * 获取batchNo
     * @param context 上下文
     * @return String
     */
    @Override
    public String getBatchNo(CollectionContext context) {
        return BatchNoUtil.getSimpleBatchNo();
    }

    /**
     * 获取数据
     * @param batchNo batchNo
     * @param context 上下文
     * @return List<Integer>
     */
    @Override
    public List<Integer> getData(String batchNo, CollectionContext context) {
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        return adsAppCollectPushCustomerContactInfoDiDAO.selectByBatchNoAndSharding(batchNo, shardingTotal, shardingItem);
    }

    /**
     * 处理数据
     * @param context 上下文
     * @param ids 数据
     */
    @Override
    public void dealData(CollectionContext context, List<Integer> ids) {
        if(IterableUtils.isEmpty(ids)){
            return;
        }
        String batchNo = context.getBatchNo();
        try {
            AdsAppCollectPushCustomerContactInfoDiExample example = new AdsAppCollectPushCustomerContactInfoDiExample();
            example.createCriteria().andEtlIdIn(ids);
            List<AdsAppCollectPushCustomerContactInfoDi> mtContactInfos = adsAppCollectPushCustomerContactInfoDiDAO.selectByExample(example);
            if(IterableUtils.isEmpty(mtContactInfos)){
                return;
            }
            HashMap<String, List<AdsAppCollectPushCustomerContactInfoDi>> mtCaseInfoHashMap = new HashMap<>();
            //获得中间表所有客户号
            Set<String> customerNos = new HashSet<>();
            //需要插入的数据
            ArrayList<PlcPersonalContact> caseInfosInserts = new ArrayList<>();
            //需要更新的数据
            ArrayList<PlcPersonalContact> caseInfosUpdates = new ArrayList<>();
            mtContactInfos.forEach(mtCaseInfo -> {
                if(!CollectionUtils.isEmpty(mtCaseInfoHashMap.get(mtCaseInfo.getCustomerNo()))){
                    mtCaseInfoHashMap.get(mtCaseInfo.getCustomerNo()).add(mtCaseInfo);
                }else {
                    ArrayList<AdsAppCollectPushCustomerContactInfoDi> infos = new ArrayList<>();
                    infos.add(mtCaseInfo);
                    mtCaseInfoHashMap.put(mtCaseInfo.getCustomerNo(),infos);
                    customerNos.add(mtCaseInfo.getCustomerNo());
                    log.info("获取到di表案件号,{}",mtCaseInfo.getCustomerNo());
                }
            });
            if(CollectionUtils.isEmpty(mtCaseInfoHashMap)){
                return;
            }
            HashMap<String, List<PlcPersonalContact>> listHashMap = new HashMap<>();
            //分批执行
            List<String> arr = new ArrayList<>();
            arr.addAll(customerNos);
            if(null != arr && arr.size()>0){
                //限制条数
                int limit = 50;
                Integer size =arr.size();
                //判断是否有必要分批
                if(limit < size){
                    //分批数
                    int part = size /limit;
                    log.info("共有：{}条，！分为：{}批",size,part);
                    for (int i = 0; i < part; i++) {
                        List<String> strings = arr.subList(0, limit);
                        log.info("第{}次，执行处理：{}：",i+1,strings);
                        addMap(strings,listHashMap);
                        arr.subList(0,limit).clear();
                    }
                    if(!arr.isEmpty()){
                        log.info("最后一次批数据，执行处理：{}：",arr);
                        addMap(arr,listHashMap);
                    }
                } else {
                    log.info("不需要分批，执行处理：",arr);
                    addMap(arr,listHashMap);
                }
            }
            mtCaseInfoHashMap.forEach((k,v)->{
                List<PlcPersonalContact> personalContacts = listHashMap.get(k);
                PlcPersonalContact personalContact;
                if(!CollectionUtils.isEmpty(personalContacts)){
                    log.info("查到plc有数据,客户号：{}",k);
                    for (AdsAppCollectPushCustomerContactInfoDi source : v) {
                        String contactRelation = source.getContactRelation();
                        contactRelation = personalContactService.convertContactRelation(contactRelation);
                        source.setContactRelation(contactRelation);
                        String contactValue = source.getContactValue();
                        String customerNo = source.getCustomerNo();
                        boolean flag = false;
                        for (PlcPersonalContact contact : personalContacts) {
                            String contactRelation1 = contact.getContactRelation();
                            String contValue = contact.getContValue();
                            String caseNumber = contact.getCaseNumber();
                            if (contactRelation.equals(contactRelation1) &&
                                    contactValue.equals(contValue) &&
                                    customerNo.equals(caseNumber)) {
                                flag = true;
                                break;
                            }
                        }
                        personalContact = contactPersonConverter.toPlcContactPersonInfo(source);
                        personalContact.setPhoneType(PhoneType.MOBILE.name());
                        if (flag) {
                            personalContact.setSource(ContactSourceEnum.ORI_SYS.getCode());
                            personalContact.setSourceScene("ORIGIN_SOURCE_SCENE");

                            log.info("客户号存在，联系人存在时更新{},{}", personalContact.getCaseNumber(), personalContact.getContactRelation());
                            caseInfosUpdates.add(personalContact);
                        } else {
                            personalContact.setOperatorRealName("system");
                            personalContact.setSource(ContactSourceEnum.ORI_SYS.getCode());
                            personalContact.setSourceScene("ORIGIN_SOURCE_SCENE");
                            personalContact.setCreatedAt(new Date());
                            personalContact.setUpdatedAt(new Date());
                            log.info("客户号存在，联系人不存在插入{},{}", personalContact.getCaseNumber(), personalContact.getContactRelation());
                            caseInfosInserts.add(personalContact);
                        }
                    }
                }else{
                    for (AdsAppCollectPushCustomerContactInfoDi adsAppCollectPushCustomerContactInfoDi : v) {
                        personalContact = contactPersonConverter.toPlcContactPersonInfo(adsAppCollectPushCustomerContactInfoDi);
                        personalContact.setPhoneType(PhoneType.MOBILE.name());
                        personalContact.setOperatorRealName("system");
                        personalContact.setSource(ContactSourceEnum.ORI_SYS.getCode());
                        personalContact.setSourceScene("ORIGIN_SOURCE_SCENE");
                        log.info("客户号不存在时插入{},{}", personalContact.getCaseNumber(), personalContact.getContactRelation());
                        caseInfosInserts.add(personalContact);
                    }
                }
            });
            contactInfoInsert(caseInfosInserts,caseInfosUpdates);
        } finally {
            context.getCompleteCount().addAndGet(ids.size());
            redisClient.getRedisOps().opsForValue().increment(REDIS_CONTACT_INFO_COUNT+batchNo, ids.size());
        }
    }

    /**
     * 插入联系人信息
     * @param context context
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
                Long contactInfoIds = adsAppCollectPushCustomerContactInfoDiDAO.countByBatchNo(batchNo);
                Long contactInfoCount = redisClient.getRedisOps().opsForValue().increment(REDIS_CONTACT_INFO_COUNT+batchNo, 0);
                redisClient.getRedisOps().expire(REDIS_CONTACT_INFO_COUNT+batchNo,1, TimeUnit.HOURS);
                int doneStatusByType = plcBatchJobService.countByStatusAndBatchNoAndJobType(batchNo, jobType, Tenant.SHUHE.getCode());
                if (contactInfoIds.equals(contactInfoCount)||shardingTotal==doneStatusByType){
                    plcBatchJobService.updateStatusByBatchNoJobTenant(batchNo, jobType, Tenant.SHUHE.getCode(), CollectionJobStatusEnum.DONE.name(), contactInfoIds);
                    this.saveJobLog(contactInfoIds, batchNo, jobType);
                    redisClient.delete(REDIS_CONTACT_INFO_COUNT+batchNo);
                    redisClient.delete(REDIS_CONTACT_INFO_COUNT+"errCount"+batchNo);
                    redisClient.delete(REDIS_CONTACT_INFO_COUNT+"updateCount"+batchNo);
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
     * 联系人信息插入
     * @param casePersonalContactInserts casePersonalContactInserts
     * @param casePersonalContactUpdate casePersonalContactUpdate
     */
    private void contactInfoInsert(List<PlcPersonalContact> casePersonalContactInserts,List<PlcPersonalContact> casePersonalContactUpdate){
        if(!CollectionUtils.isEmpty(casePersonalContactInserts)){
            batchInsertPersonalContactInfo(casePersonalContactInserts);
        }
        if(!CollectionUtils.isEmpty(casePersonalContactUpdate)){
            String batchNo = casePersonalContactUpdate.get(0).getBatchNo();
            batchUpdatePersonalContactInfo(casePersonalContactUpdate);
            redisClient.getRedisOps().opsForValue().increment(REDIS_CONTACT_INFO_COUNT+"updateCount"+batchNo, casePersonalContactUpdate.size());
        }
    }

    /**
     * 批量更新联系人信息
     * @param casePersonalContacts casePersonalContacts
     */
    private void batchUpdatePersonalContactInfo(List<PlcPersonalContact> casePersonalContacts) {
        if (casePersonalContacts.size() <= 0){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        String batchNo = casePersonalContacts.get(0).getBatchNo();
        List<List<PlcPersonalContact>> partition = Lists.partition(casePersonalContacts, batchSize);
        partition.forEach(list -> {
            try {
                personalContactService.batchUpdate(list);
            }catch (Exception e){
                log.error("batchInsertPersonalContactInfo批量更新失败，开始单个更新");
                for (PlcPersonalContact personalContact : list){
                    String caseNumber = personalContact.getCaseNumber();
                    try {
                        personalContactService.update(personalContact);
                    }catch (Exception ex){
                        redisClient.getRedisOps().opsForValue().increment(REDIS_CONTACT_INFO_COUNT+"errCount"+batchNo, 1);
                        log.error("batchUpdatePersonalContactInfo,id:{},error信息{}:",caseNumber, ex.getMessage());
                    }
                }
            }
        });
    }

    /**
     * 批量插入个人联系方式
     * @param casePersonalContacts 个人联系方式集合
     */
    private void batchInsertPersonalContactInfo(List<PlcPersonalContact> casePersonalContacts) {
        if (casePersonalContacts.size() <= 0){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        String batchNo = casePersonalContacts.get(0).getBatchNo();
        List<List<PlcPersonalContact>> partition = Lists.partition(casePersonalContacts, batchSize);
        partition.forEach(list -> {
            try {
                personalContactService.batchInsert(list);
            }catch (Exception e){
                log.error("batchInsertPersonalContactInfo批量保存失败，开始单个保存");
                for (PlcPersonalContact personalContact : casePersonalContacts){
                    String caseNumber = personalContact.getCaseNumber();
                    try {
                        personalContactService.insert(personalContact);
                    }catch (Exception ex){
                        redisClient.getRedisOps().opsForValue().increment(REDIS_CONTACT_INFO_COUNT+"errCount"+batchNo, 1);
                        log.error("casePersonalContactsInsert,id:{},error信息{}:",caseNumber, ex.getMessage());
                    }
                }
            }
        });
    }


    /**
     * 添加到map中
     * @param customerNos customerNos
     * @param listHashMap PlcPersonalContacts
     */
    public void addMap(List<String> customerNos,HashMap<String, List<PlcPersonalContact>> listHashMap){
        List<PlcPersonalContact> plcPersonalContacts = personalContactService.queryByCaseNumbers(customerNos);
        plcPersonalContacts.forEach(caseInfo -> {
            if(!CollectionUtils.isEmpty(listHashMap.get(caseInfo.getCaseNumber()))){
                listHashMap.get(caseInfo.getCaseNumber()).add(caseInfo);
            }else {
                ArrayList<PlcPersonalContact> infos = new ArrayList<>();
                infos.add(caseInfo);
                listHashMap.put(caseInfo.getCaseNumber(),infos);
                log.info("获取到plc表案件号,{}",caseInfo.getCaseNumber());
            }
        });
    }

    /**
     * 保存日志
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
        Long caseResultInfoErrorCount = redisClient.getRedisOps().opsForValue().increment(REDIS_CONTACT_INFO_COUNT+"errCount"+batchNo, 0);
        if (Objects.isNull(caseResultInfoErrorCount)){
            caseResultInfoErrorCount = 0L;
        }
        Long increment = redisClient.getRedisOps().opsForValue().increment(REDIS_CONTACT_INFO_COUNT + "updateCount" + batchNo, 0);
        if (Objects.isNull(increment)){
            increment = 0L;
        }
        String log ="新增成功联系人数量："+(caseResultInfoIds-caseResultInfoErrorCount-increment)+",更新成功联系人数量："+increment+",失败数量："+caseResultInfoErrorCount;
        dayJobLogService.insertPlcDayJobLog(begin, batchNo, jobName, log);
    }

}
