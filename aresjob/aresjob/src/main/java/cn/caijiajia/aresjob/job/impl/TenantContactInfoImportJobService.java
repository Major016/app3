package cn.caijiajia.aresjob.job.impl;
import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushTobCustomerContactInfoDi;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushTobCustomerContactInfoDiExtMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.enums.ContactSourceEnum;
import cn.caijiajia.aresjob.enums.PhoneType;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.service.*;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.aresjob.util.ZwDateUtil;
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
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TenantContactInfoImportJobService extends CollectionAbstractService<CollectionContext,Long> {

    private final Logger logger = LoggerFactory.getLogger(CollectionAbstractService.class);

    @Autowired
    private PlcBatchJobService plcBatchJobService;

    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;

   @Resource(name = "aresjob")
   private RedisClient redisClient;

    @Autowired
    private AdsAppCollectPushTobCustomerContactInfoDiService adsContactInfoDiService;

    @Autowired
    private PlcPersonalContactService plcPersonalContactService;

    @Autowired
    private Configs configs;

    @Autowired
    private PlcPersonalContactExtMapper plcPersonalContactExtMapper;

    @Autowired
    private AdsAppCollectPushTobCustomerContactInfoDiExtMapper adsContactInfoExtMapper;

    @Autowired
    private DistributedLock distributedLock;

    public static final String REDIS_CONTACT_INFO_COUNT ="tenantContactInfoImportJobCount";

    //1、获取批次号
    @Override
    public String getBatchNo(CollectionContext context) {
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        context.setBatchNo(batchNo);
        return batchNo;
    }
    //2、job是否可以运行
    @Override
    public boolean isExecute(CollectionContext context) {
        String key = getRedisKey(context);
        distributedLock.lock(key);
        try {

            String batchNo = context.getBatchNo(),
                    tenantCode=context.getTenantCode(),
                    done=CollectionJobStatusEnum.DONE.toString(),
                    contactInfoJob=CollectionJobEnum.TENANT_PERSONAL_CONTACT_INFO_JOB.toString(),
                    dayClearJob=CollectionJobEnum.DAY_CLEAR_JOB.toString();
            int shardingItem =context.getShardingItem();
            /* 1、本身未完成
             */
            String status =plcBatchJobService.getStatusByBatchNoJobTenant(batchNo,contactInfoJob,tenantCode);
            if(done.equals(status)){
                logger.info("联系人导入，status:{}",status);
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
            String plcBatchJobStatusChildStatus = plcBatchJobService.getChildStatusByBatchNoJobTenant(batchNo,contactInfoJob,tenantCode,shardingItem+"");
            if(ObjectUtil.isNotEmpty(plcBatchJobStatusChildStatus)){
                return  false;
            }
            /*  3、插入主表
             */
            if(ObjectUtil.isEmpty(status)) {
                initParentJob(batchNo,contactInfoJob,tenantCode);
            }
            /* 4、插入子表
             */
            this.initChildJob(batchNo, contactInfoJob, shardingItem,tenantCode);
        } catch (Exception e) {
            logger.info("联系人导入，校验异常", e);
        }finally {
            distributedLock.unlock(key);
        }
        return true;
    }
    //3获取索引
    @Override
    public List<Long> getData(String batchNo, CollectionContext context) {
        List<Long> idList;
        if (Objects.equals(context.getShardingTotal(), 1) || Objects.equals(context.getShardingTotal(), 0)) {
            idList = adsContactInfoExtMapper.queryAllId(context.getBatchNo(), context.getTenantCode());
        } else {
            idList = adsContactInfoExtMapper.queryAllIdBySharding(context.getBatchNo(),
                    context.getTenantCode(),
                    context.getShardingTotal(),
                    context.getShardingItem());
        }
        return idList;
    }
    //4处理数据
    @Override
    public void dealData(CollectionContext context, List<Long> list) {
       //4.1 获取中间表数据
        List<AdsAppCollectPushTobCustomerContactInfoDi> mtContactInfos = adsContactInfoDiService.selectByIds(list,context.getTenantCode());
        //容器1-4
        HashMap<String,  List<AdsAppCollectPushTobCustomerContactInfoDi>> mtCaseInfoHashMap = new HashMap<>();
        List<String> customerNos = new ArrayList<>();
        ArrayList<PlcPersonalContact> caseInfosInserts = new ArrayList<>();
        ArrayList<PlcPersonalContact> caseInfosUpdates = new ArrayList<>();

        mtContactInfos.forEach(mtCaseInfo -> {//1-A、2-B、2-C
            if(ObjectUtil.isNotEmpty(mtCaseInfoHashMap.get(mtCaseInfo.getCaseNo()))){
                mtCaseInfoHashMap.get(mtCaseInfo.getCaseNo()).add(mtCaseInfo);//1-{A}、2-{B,C}
            }else {
                ArrayList<AdsAppCollectPushTobCustomerContactInfoDi> infos = new ArrayList<>();
                infos.add(mtCaseInfo);
                mtCaseInfoHashMap.put(mtCaseInfo.getCaseNo(),infos);//1-{A}、2-{B}
                customerNos.add(mtCaseInfo.getCaseNo());//1、2、
                logger.info("获取到Mt表案件号,{}",mtCaseInfo.getCaseNo());
            }

        });
        if(CollectionUtils.isEmpty(mtCaseInfoHashMap)){
            return;
        }
        HashMap<String, List<PlcPersonalContact>> listHashMap = new HashMap<>();//客户号，联系人集合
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
                logger.info("共有：{}条，！分为：{}批",size,part);
                for (int i = 0; i < part; i++) {
                    List<String> strings = arr.subList(0, limit);
                    logger.info("第{}次，执行处理：{}：",i+1,strings);
                    this.addMap(strings,listHashMap);
                    arr.subList(0,limit).clear();
                }
                if(!arr.isEmpty()){
                    logger.info("最后一次批数据，执行处理：{}：",arr);
                    this.addMap(arr,listHashMap);
                }
            } else {
                logger.info("不需要分批，执行处理：",arr);
                this.addMap(arr,listHashMap);
            }
        }
        //mtCaseInfoHashMap - ads中的1-{A}、2-{B,C}  || listHashMap - PlcPersonalContact 中的 1-{A}、2-{B,C}
        mtCaseInfoHashMap.forEach((k,v)->{
            List<PlcPersonalContact> personalContacts = listHashMap.get(k);
            if(!CollectionUtils.isEmpty(personalContacts)){
                logger.info("查到plc有数据,客户号：{}",k);
                for (int i = 0; i < v.size(); i++) {
                    String contactRelation = v.get(i).getContactRelation();
//                    contactRelation = this.convertContactRelation(contactRelation);
                    String contactValue = v.get(i).getContactValue();
                    String customerNo = v.get(i).getCaseNo();
                    Boolean flag = false;
                    PlcPersonalContact personalContact = new PlcPersonalContact();
                    for (int j = 0; j < personalContacts.size(); j++) {
                        String contactRelation1 = personalContacts.get(j).getContactRelation();
                        String contValue = personalContacts.get(j).getContValue();
                        String caseNumber = personalContacts.get(j).getCaseNumber();
                        if (contactRelation.equals(contactRelation1) &&
                                contactValue.equals(contValue) &&
                                customerNo.equals(caseNumber)) {
                            flag = true;
                            break;
                        }
                    }
                    if (flag) {
                        List<PlcPersonalContact> plcPersonalContacts = plcPersonalContactService.queryByCaseNumberAndContValueAndContactRelation(customerNo,contactValue,contactRelation);
                        if(ObjectUtil.isNotEmpty(plcPersonalContacts)){
                            personalContact=plcPersonalContacts.get(0);
                        }
                        convertBeanToBean(v.get(i), personalContact);
                        personalContact.setSource(ContactSourceEnum.ORI_SYS.getCode());
                        personalContact.setSourceScene("ORIGIN_SOURCE_SCENE");
                        caseInfosUpdates.add(personalContact);
                    } else {
                        convertBeanToBean(v.get(i), personalContact);
                        personalContact.setContactRelation(v.get(i).getContactRelation());
                        personalContact.setOperatorRealName("system");
                        personalContact.setSource(ContactSourceEnum.ORI_SYS.getCode());
                        personalContact.setSourceScene("ORIGIN_SOURCE_SCENE");
                        caseInfosInserts.add(personalContact);
                    }
                }
            }else{
                for (int i = 0; i < v.size(); i++) {
                    PlcPersonalContact personalContact = new PlcPersonalContact();
                    convertBeanToBean(v.get(i), personalContact);
                    personalContact.setOperatorRealName("system");
                    personalContact.setSource(ContactSourceEnum.ORI_SYS.getCode());
                    personalContact.setSourceScene("ORIGIN_SOURCE_SCENE");
                    caseInfosInserts.add(personalContact);
                }
            }
        });
        updateOrInsert(caseInfosInserts,caseInfosUpdates,context);
    }
    public void addMap(List<String> customerNos,HashMap<String, List<PlcPersonalContact>> listHashMap){
        List<PlcPersonalContact> caseInfos = plcPersonalContactService.queryByCaseNumbers(customerNos);
        caseInfos.forEach(caseInfo -> {
            if(!CollectionUtils.isEmpty(listHashMap.get(caseInfo.getCaseNumber()))){
                listHashMap.get(caseInfo.getCaseNumber()).add(caseInfo);
            }else {
                ArrayList<PlcPersonalContact> infos = new ArrayList<>();
                infos.add(caseInfo);
                listHashMap.put(caseInfo.getCaseNumber(),infos);
            }
        });

    }

    public String convertContactRelation(String originContactRelation) {
        Map<String, String> phoneTypeConvertMap = configs.getPhoneTypeConvertMap();
        String newContactRelation = phoneTypeConvertMap.get(originContactRelation);
        return StringUtils.isNotBlank(newContactRelation) ? newContactRelation : originContactRelation;
    }

    private void updateOrInsert(List<PlcPersonalContact> inserts , List<PlcPersonalContact> updates, CollectionContext context ){
        List<PlcPersonalContact> insertsFilter =inserts.stream().filter(e->ObjectUtil.isNotEmpty(e.getCaseNumber())).collect(Collectors.toList());
        List<PlcPersonalContact> updatesFilter =updates.stream().filter(e->ObjectUtil.isNotEmpty(e.getCaseNumber())).collect(Collectors.toList());
        //标志位+批次号+租号 - 主表、标志位+批次号+租号+分片 - 子表
        String redisKeyFather=REDIS_CONTACT_INFO_COUNT+context.getBatchNo()+context.getTenantCode(),redisKeyChild=redisKeyFather+context.getShardingItem();
        if(!CollectionUtils.isEmpty(insertsFilter)){
            plcPersonalContactExtMapper.insertBatch(insertsFilter);
            redisClient.getRedisOps().opsForValue().increment(redisKeyFather, insertsFilter.size());
            redisClient.getRedisOps().opsForValue().increment(redisKeyChild, insertsFilter.size());
        }
        if(!CollectionUtils.isEmpty(updatesFilter)){
            plcPersonalContactExtMapper.updateBatch(updatesFilter);
            redisClient.getRedisOps().opsForValue().increment(redisKeyFather, updatesFilter.size());
            redisClient.getRedisOps().opsForValue().increment(redisKeyChild, updatesFilter.size());
        }
    }
    //字段转换
    private void  convertBeanToBean(AdsAppCollectPushTobCustomerContactInfoDi ads,PlcPersonalContact target){
        target.setCaseNumber(ads.getCaseNo());
        target.setCustomerName(ads.getCustomerName());
//        target.setContactRelation(this.convertContactRelation(ads.getContactRelation()));
        target.setContactRelation(ads.getContactRelation());
        target.setContName(ads.getContactName());
        target.setContValue(ads.getContactValue());
        target.setSocialRelation(ads.getSocialRelation());
        target.setType(ads.getType());
        target.setBatchNo(ads.getBatchNo());
        target.setPhoneType(PhoneType.MOBILE.toString());
        target.setRelationScore(new BigDecimal("0.00"));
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
                    redisKeyFather=REDIS_CONTACT_INFO_COUNT+context.getBatchNo()+context.getTenantCode(),
                    redisKeyChild=redisKeyFather+shardingItem,
                    type=CollectionJobEnum.TENANT_PERSONAL_CONTACT_INFO_JOB.toString(),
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
            logger.error("联系人导入，主子表更新异常：", e);
        }finally {
            distributedLock.unlock(key);
        }
    }

    public String getRedisKey(CollectionContext collectionContext){
        return RedisConstant.REDIS_KEY_PREFIX + CollectionJobEnum.TENANT_PERSONAL_CONTACT_INFO_JOB.toString() + "_" + collectionContext.getTenantCode();
    }
}
