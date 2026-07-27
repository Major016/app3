package cn.caijiajia.collection.service.executor.collection;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.common.req.Contact;
import cn.caijiajia.collection.common.req.PhoneNumber;
import cn.caijiajia.collection.datahub.domain.CollectionFUltronUserList;
import cn.caijiajia.collection.datahub.domain.CollectionFUltronUserListExample;
import cn.caijiajia.collection.datahub.mapper.CollectionFUltronUserListMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerPhoneInfoMapper;
import cn.caijiajia.collection.bo.AoChuangContactBO;
import cn.caijiajia.collection.common.req.AoChuangContactReq;
import cn.caijiajia.collection.common.resp.AoChuangResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.CollectionPushCaseContactInfo;
import cn.caijiajia.collection.domain.CollectionPushCaseContactInfoExample;
import cn.caijiajia.collection.feign.AuchuangWorkPhoneFeignClient;
import cn.caijiajia.collection.mapper.CollectionPushCaseContactInfoMapper;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class AmqueContactInfoExecutor extends BatchExecutor<CollectionFUltronUserList, String> {

    @Autowired
    private Configs configs;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private CollectionFUltronUserListMapper collectionFUltronUserListMapper;
    @Autowired
    private TCustomerPhoneInfoMapper tCustomerPhoneInfoMapper;
    @Autowired
    private CollectionPushCaseContactInfoMapper collectionPushCaseContactInfoMapper;

    @Resource
    private AuchuangWorkPhoneFeignClient auchuangWorkPhoneFeignClient;

    @Value("${aochuang.workphone.url}")
    private String aochuangUrl;

    public static final String CONTENT_TYPE = "application/json; charset=utf-8";


    @Override
    public BatchData<CollectionFUltronUserList, String> getBatchData(BatchData<CollectionFUltronUserList, String> batchData) {
        List<CollectionFUltronUserList> list = getDatahubUserList(batchData);
        batchData.setData(list);
        return batchData;
    }

    private List<CollectionFUltronUserList> getDatahubUserList(BatchData<CollectionFUltronUserList, String> data) {
        //查询经办
        Integer batchLimit = configs.getOutSourceJobConf().getBatchLimit();
        Long lastId = getLastItem(data)!=null?getLastItem(data).getEtlId():0L;
        CollectionFUltronUserListExample example = new CollectionFUltronUserListExample();
        example.setOrderByClause("etl_id ASC LIMIT " + batchLimit);
        example.createCriteria()
                .andEtlIdGreaterThan(lastId);
        return collectionFUltronUserListMapper.selectByExample(example);
    }


    @Override
    protected int getThreadNum() {
        return configs.getOutSourceJobConf().getThreadNum();
    }

    @Override
    public void handle(CollectionFUltronUserList collectionFUltronUserList, BatchData<CollectionFUltronUserList, String> batchData) {
            distributedLock.lock("AOCHUANG_PUSH_CONTACT:" + collectionFUltronUserList.getAmqNam());
//            log.info("开始处理经办{}名下的案件,参数是{}",collectionFUltronUserList.getAmqNam(),batchData.getParam());
            try {
                //查出对应经办名下的案件
                Map<String,String> param = new HashMap<>();
                param.put("user_name",collectionFUltronUserList.getAmqNam());
                param.put("enter_date_num",batchData.getParam());
                String batchNo = batchData.getParam()+"001";
                List<AoChuangContactBO> aoChuangContactBOS = tCustomerPhoneInfoMapper.selectByName(param);
//                log.info("开始处理经办{}名下的案件,结果是{}",collectionFUltronUserList.getAmqNam(),aoChuangContactBOS);
                for (AoChuangContactBO aoChuangContactBO : aoChuangContactBOS) {
                    //判断案件是否推送成功过
                    CollectionPushCaseContactInfoExample example = new CollectionPushCaseContactInfoExample();
                    example.createCriteria().andBatchNoEqualTo(batchNo).andUsernameEqualTo(collectionFUltronUserList.getAmqNam())
                            .andUidEqualTo(aoChuangContactBO.getUid()).andStatusEqualTo("DONE");
                    List<CollectionPushCaseContactInfo> successContactInfoList = collectionPushCaseContactInfoMapper.selectByExample(example);
                    if(CollectionUtils.isNotEmpty(successContactInfoList)){
                        continue;
                    }
                    AoChuangContactReq req  = new AoChuangContactReq();
                    req.setClearContact(false);
                    req.setEncryptPhone(false);
                    List<PhoneNumber> phoneNumberList =new ArrayList<>();
                    List<Contact> contactList =new ArrayList<>();
                    Contact contact = new Contact();
                    Map<String,String> ownPhone =new HashMap<>();
                    Map<String,String> auditPhone = new HashMap<>();
                    Map<String,String> emergenPhone = new HashMap<>();
                    Map<String,String> normalPhone = new HashMap<>();
                    //处理推送失败数据
                    Map<String,String> params = new HashMap<>();
                    params.put("user_name",collectionFUltronUserList.getAmqNam());
                    params.put("batch_no",batchNo);
                    params.put("uid",aoChuangContactBO.getUid());
                    params.put("status","STOP");
                    List<AoChuangContactBO> stopAoChuangContactBOList = collectionPushCaseContactInfoMapper.selectContactInfoByName(params);
                    if(CollectionUtils.isNotEmpty(stopAoChuangContactBOList)){
                        handle(phoneNumberList,stopAoChuangContactBOList,ownPhone,auditPhone,emergenPhone,normalPhone,contact);
                        if(CollectionUtils.isNotEmpty(phoneNumberList)){
                            //处理推送号码
                            contact.setPhoneNumbers(phoneNumberList);
                            contactList.add(contact);
                            req.setContacts(contactList);
                            req.setDeviceId(collectionFUltronUserList.getAoId());
                            //推送名单到奥创
                            HttpClientThreadLocal.setRequestUrl(aochuangUrl);
                            Map<String, String> headers = generateHeaders(configs.getAochuangConfigMap(), req);
//                            log.info("推送经办{}名下的uid为{}的失败案件,参数是{}",collectionFUltronUserList.getAmqNam(),aoChuangContactBO.getUid(),req);
                            AoChuangResp aoChuangResp = auchuangWorkPhoneFeignClient.dataHandlerCommon(req, headers);
                            String taskId = aoChuangResp.getTaskId();
                            CollectionPushCaseContactInfo record =new CollectionPushCaseContactInfo();
                            record.setUpdateAt(new Date());
                            CollectionPushCaseContactInfoExample updateExample = new CollectionPushCaseContactInfoExample();
                            updateExample.createCriteria().andUidEqualTo(aoChuangContactBO.getUid()).andBatchNoEqualTo(batchNo);
                            if(StringUtils.isNotBlank(taskId)){
                                record.setTaskId(taskId);
                                record.setStatus("DONE");
                            }else{
                                record.setStatus("STOP");
                            }
                            collectionPushCaseContactInfoMapper.updateByExample(record,updateExample);
                        }
                        continue;
                    }
                    //处理新数据
                    //每个案件的联系人
                    param.put("customer_code",aoChuangContactBO.getCustomerCode());
                    List<AoChuangContactBO> aoChuangContactBOList = tCustomerPhoneInfoMapper.selectContactInfoByName(param);
//                    log.info("开始处理经办{}名下的案件,客户号是{},结果是{}",collectionFUltronUserList.getAmqNam(),aoChuangContactBO.getCustomerCode(),aoChuangContactBOList);
//                    List<CollectionPushCaseContactInfo> contactInfoList =new ArrayList<>();
                    handle(phoneNumberList,aoChuangContactBOList,ownPhone,auditPhone,emergenPhone,normalPhone,contact);
                    List<CollectionPushCaseContactInfo> contactInfoList = phoneNumberList.stream().map(a -> CollectionPushCaseContactInfo.builder()
                            .phone(a.getNumber()).relationship(a.getLabel()).customerName(a.getAlias()).build()).collect(Collectors.toList());
                    contactInfoList.stream().forEach(a -> a.setBatchNo(batchNo) );
                    contactInfoList.stream().forEach(a -> a.setUsername(collectionFUltronUserList.getAmqNam()) );
                    contactInfoList.stream().forEach(a -> a.setUid(aoChuangContactBO.getUid()) );
                    contactInfoList.stream().forEach(a -> a.setDeviceId(collectionFUltronUserList.getAoId()) );
                    contactInfoList.stream().forEach(a -> a.setCreateAt(new Date()) );
                    contactInfoList.stream().forEach(a -> a.setUpdateAt(new Date()) );
                    if(CollectionUtils.isNotEmpty(phoneNumberList)){
                        //处理推送号码
                        contact.setPhoneNumbers(phoneNumberList);
                        contactList.add(contact);
                        req.setContacts(contactList);
                        req.setDeviceId(collectionFUltronUserList.getAoId());
                        //推送名单到奥创
                        HttpClientThreadLocal.setRequestUrl(aochuangUrl);
                        Map<String, String> headers = generateHeaders(configs.getAochuangConfigMap(), req);
                        log.info("推送经办{}名下的uid为{}的案件,参数是{}",collectionFUltronUserList.getAmqNam(),aoChuangContactBO.getUid(),req);
                        AoChuangResp aoChuangResp = auchuangWorkPhoneFeignClient.dataHandlerCommon(req, headers);
                        String taskId = aoChuangResp.getTaskId();
                        if(StringUtils.isNotBlank(taskId)){
                            contactInfoList.stream().forEach(a ->a.setTaskId(taskId));
                            contactInfoList.stream().forEach(a ->a.setStatus("DONE"));
                        }else{
                            contactInfoList.stream().forEach(a ->a.setStatus("STOP"));
                        }
                        collectionPushCaseContactInfoMapper.insertBatch(contactInfoList);
                    }
                }
            }catch (Exception e){
                log.error("推送经办名下案件联系人信息到奥创失败，经办名{}",collectionFUltronUserList.getAmqNam(),e);
            } finally {
                distributedLock.unlock("AOCHUANG_PUSH_CONTACT:" + collectionFUltronUserList.getAmqNam());
            }

    }

    private void handleContactInfo(List<PhoneNumber> phoneNumberList, List<CollectionPushCaseContactInfo> contactInfoList) {
        contactInfoList = phoneNumberList.stream().map(a -> CollectionPushCaseContactInfo.builder()
                .phone(a.getNumber()).relationship(a.getLabel()).customerName(a.getAlias()).build()).collect(Collectors.toList());
    }

    private void handlePhoneList(List<PhoneNumber> phoneNumberList, Map<String, String> ownPhone, String type) {
        for (Map.Entry<String, String> entry:ownPhone.entrySet()) {
            PhoneNumber phoneNumber = new PhoneNumber();
            phoneNumber.setNumber(entry.getKey());
            phoneNumber.setLabel(type);
            phoneNumber.setAlias(entry.getValue());
            phoneNumberList.add(phoneNumber);
        }
    }

    private void handle(List<PhoneNumber> phoneNumberList ,List<AoChuangContactBO> aoChuangContactBOList,Map<String,String> ownPhone,
                        Map<String,String> auditPhone,Map<String,String> emergenPhone,Map<String,String> normalPhone,Contact contact){
        for (AoChuangContactBO contactBO:aoChuangContactBOList) {
            if(StringUtils.equalsIgnoreCase("本人",contactBO.getRelationship())){
                contact.setName(contactBO.getName());
                contact.setNote(contactBO.getUid());
                ownPhone.put(contactBO.getPhoneNumber(),contactBO.getName());
            }
            if(StringUtils.equalsIgnoreCase("被审核人",contactBO.getRelationship())){
                auditPhone.put(contactBO.getPhoneNumber(),contactBO.getName());
            }
            if(StringUtils.equalsIgnoreCase("紧急联络人",contactBO.getRelationship())){
                emergenPhone.put(contactBO.getPhoneNumber(),contactBO.getName());
            }
            if(StringUtils.equalsIgnoreCase("一般联络人",contactBO.getRelationship())){
                normalPhone.put(contactBO.getPhoneNumber(),contactBO.getName());
            }

        }
        auditPhone.keySet().removeIf(a -> ownPhone.containsKey(a));
        emergenPhone.keySet().removeIf(a -> ownPhone.containsKey(a) || auditPhone.containsKey(a));
        normalPhone.keySet().removeIf(a -> ownPhone.containsKey(a) || auditPhone.containsKey(a) || emergenPhone.containsKey(a));
        handlePhoneList(phoneNumberList,ownPhone,"本人");
        handlePhoneList(phoneNumberList,auditPhone,"被审核人");
        handlePhoneList(phoneNumberList,emergenPhone,"紧急联络人");
        handlePhoneList(phoneNumberList,normalPhone,"一般联络人");
    }


    public Map<String, String> generateHeaders(Map<String, String> aochuangConfigMap,AoChuangContactReq aoChuangContactReq) {
        String account = aochuangConfigMap.get("account");
        String signKey = aochuangConfigMap.get("signKey");
        String requestURI = aochuangConfigMap.get("requestURI");
        String timestamp = Long.toString(System.currentTimeMillis());
        byte[] payload =getBytes(JSON.toJSONString(aoChuangContactReq));
        String sign = signature(requestURI, payload, timestamp,signKey,account);
        Map<String, String> headers = Maps.newHashMap();
        headers.put("Content-Type", CONTENT_TYPE);
        headers.put("Signature-Version", "1.0");
        headers.put("Account-Name", account);
        headers.put("Timestamp", timestamp);
        headers.put("Signature", sign);
        return headers;
    }

    public  String signature(String requestURI, byte[] payload, String timestamp, String signKey, String accountName) {
        byte[] requestURIBytes = getBytes(requestURI);
        byte[] signKeyBytes = getBytes(signKey);
        byte[] timestampBytes = getBytes(timestamp);
        byte[] accountNameBytes = getBytes(accountName);
        byte[] combined = new byte[requestURIBytes.length + signKeyBytes.length + timestampBytes.length + accountNameBytes.length + payload.length];
        System.arraycopy(requestURIBytes, 0, combined, 0, requestURIBytes.length);
        System.arraycopy(payload, 0, combined, requestURIBytes.length, payload.length);
        System.arraycopy(timestampBytes, 0, combined, requestURIBytes.length + payload.length, timestampBytes.length);
        System.arraycopy(accountNameBytes, 0, combined, requestURIBytes.length + payload.length + timestampBytes.length, accountNameBytes.length);
        System.arraycopy(signKeyBytes, 0, combined, requestURIBytes.length + payload.length + timestampBytes.length + accountNameBytes.length, signKeyBytes.length);
        return sha1(combined);
    }

    private  byte[] getBytes(String str) {
        return str.getBytes(StandardCharsets.UTF_8);
    }


    public  String sha1(byte[] byteArray) {
        try {
            MessageDigest sha1 = MessageDigest.getInstance("sha1");
            byte[] sha1Bytes = sha1.digest(byteArray);

            StringBuilder hexValue = new StringBuilder();
            for (byte sha1Byte : sha1Bytes) {
                int val = ((int) sha1Byte) & 0xff;
                if (val < 16)
                    hexValue.append("0");
                hexValue.append(Integer.toHexString(val));
            }
            return hexValue.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


}
