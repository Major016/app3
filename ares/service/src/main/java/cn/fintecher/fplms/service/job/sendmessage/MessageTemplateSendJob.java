package cn.fintecher.fplms.service.job.sendmessage;

import cn.fintecher.fplms.common.utils.SplitIndexUtil;
import cn.fintecher.fplms.entity.domain.PlcMsgRecord;
import cn.fintecher.fplms.entity.domain.QLoanInfo;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.QConstantConfig;
import cn.fintecher.fplms.entity.managentment.SmsTemplate;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
//import cn.fintecher.fplms.service.producer.MqProducer;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.core.BooleanBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CountDownLatch;

@Service
public class MessageTemplateSendJob {
    private final Logger logger = LoggerFactory.getLogger(MessageTemplateSendJob.class);
    @Autowired
    private CaseResultInfoRepository caseResultInfoRepository;
    @Autowired
    private SmsTemplateRepository smsTemplateRepository;
    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private PlcMsgRecordRepository plcMsgRecordRepository;
//    @Autowired
//    private MqProducer mqProducer;
    @Autowired
    ConstantConfigRepository constantConfigRepository;
    @Autowired
    RestTemplate restTemplate;
    /**
     * 创建律师函
     */
    public void createLawyersLetter() {
        if(flag("lawyerLetterCode")){
            return;
        }
        List<Object[]> existsLawyersLetter = caseResultInfoRepository.findExistsLawyersLetter();
        if(CollectionUtils.isEmpty(existsLawyersLetter)){
            logger.info("当前未查到律师函码");
        }
        for (Object[] object : existsLawyersLetter) {
            AsyncProcessQueue.execute(()->{
                String uuid = UUID.randomUUID().toString().replace("-", "").toLowerCase();
                LawyersLetterEntity lawyersLetterEntity = new LawyersLetterEntity();
                PlcMsgRecord plcMsgRecord = new PlcMsgRecord();
                String uid =(String) object[0];
                String lawTemplate =(String) object[1];
                lawyersLetterEntity.setLawTemplate(lawTemplate);
                lawyersLetterEntity.setUid(uid);
                lawyersLetterEntity.setReqSerial(uuid);
                String url ="{baseURL}/collection/electronic/lawyerLetter?reqSerial=" +uuid+"&lawyerLetterCode=" +lawTemplate+ "&uid=" +uid+ "&operator=system";
                ResponseEntity<Resource> entity = restTemplate.getForEntity(url, Resource.class);
                plcMsgRecord.setLawyerLetterSerial(lawTemplate);
                plcMsgRecord.setSendTime(new Date());
                plcMsgRecord.setUpdatedAt(new Date());
                plcMsgRecord.setCreatedAt(new Date());
                plcMsgRecord.setCaseNumber((String) object[2]);
                plcMsgRecord.setReqSerial(uuid);
            });
        }
    }

    /**
     * 创建短信消息sendMsg
     */
    public void createdMsg(){
      if (flag("sendMsg")){
          return;
      }
      List<SmsTemplate> all = smsTemplateRepository.findAll();
      HashMap<String, MessageMqEntity> map = new HashMap<>();
      String servNum = constantConfigRepository.findParamValue("servNum");
      all.forEach(smsTemplate -> {
          if(map.get(smsTemplate.getTemplateCode())==null){
              MessageMqEntity entity = getMessageMqEntity(smsTemplate);
              if(entity!=null){
                  entity.setServNum(servNum);
                  map.put(smsTemplate.getTemplateCode(),entity);
              }
          }
      });
      map.forEach((k,v) ->{
          List<String> customerNos = caseResultInfoRepository.findExistsSmsTemplate(k);
          if(!CollectionUtils.isEmpty(customerNos)){
              HashMap<String, MessageMqEntity> sends = new HashMap<>();
              List<List<String>> lists = SplitIndexUtil.groupListByQuantity(customerNos, 2000);
              CountDownLatch countDownLatch = new CountDownLatch(lists.size());
              lists.forEach(customerNo ->{
                  AsyncProcessQueue.execute(()->{
                      List<Object[]> message = caseInfoRepository.findMessageMqEntity(customerNos);
                      HashMap<String, MessageMqEntity> hashMap = new HashMap<>();
                      for (Object[] object : message) {
                          if(hashMap.get(object[0])==null){
                              MessageMqEntity messageMqEntity = new MessageMqEntity();
                              messageMqEntity.setUid((String)object[1]);
                              //逾期天数
                              messageMqEntity.setDpd((BigInteger)object[2]);
                              //客户逾期总金额
                              messageMqEntity.setDebtSumFee((BigDecimal)object[3]);
                              //客户逾期总金额
                              messageMqEntity.setAmountStr((BigDecimal)object[3]);
                              //客户逾期总金额
                              messageMqEntity.setTotalLoanAmountFee((BigDecimal)object[4]);
                              messageMqEntity.setTemplateContent(v.getTemplateContent());
                              messageMqEntity.setTemplateName(v.getTemplateName());
                              hashMap.put((String)object[0],messageMqEntity);
                          }
                      }
                      List<Object[]> person = personalContactRepository.findMobileAndType(customerNos);
                      for (Object[] object : person) {
                          String custNo =(String) object[0];
                          String phoneNo =(String) object[1];
                          String type =(String) object[2];
                          Date updatedAt=(Date) object[3];
                          String contName =(String) object[4];
                          String socialRelation =(String) object[5];
                          MessageMqEntity entity = sends.get(custNo);
                          if(entity!=null){
                              if("o".equals(type)){
                                  if("o".equals(entity.getType())){
                                      if(updatedAt.compareTo(entity.getUpdatedAt()) > 0){
//                                      if(updatedAt.compareTo(entity.getUpdatedAt()) > 0){
                                          entity.setCustomerCode(custNo);
                                          entity.setRecMobile(phoneNo);
                                          entity.setUpdatedAt(updatedAt);
                                          sends.replace(custNo,entity);
                                      }
                                  }
                              }
                          }else{
                              MessageMqEntity messageMqEntity = hashMap.get(custNo);
                              if(messageMqEntity!=null){
                                  messageMqEntity.setCustomerCode(custNo);
                                  messageMqEntity.setRecMobile(phoneNo);
                                  messageMqEntity.setUpdatedAt(updatedAt);
                                  messageMqEntity.setType(type);
                                  messageMqEntity.setContName(contName);
                                  messageMqEntity.setSocialRelation(socialRelation);
                                  messageMqEntity.setSmsTemplate(k);
                                  sends.put(custNo,messageMqEntity);
                              }
                          }
                      }
                      countDownLatch.countDown();
                  });
              });
              try {
                  countDownLatch.await();
              } catch (InterruptedException e) {
                  logger.error(e.getMessage());
              }
              sendMsg(sends);
          }
      });
    }

    /**
     * 根据码值查询对应时间是否到期,未到期返回ture
     * @param code
     * @return
     */
    private boolean flag(String code){
        Iterable<ConstantConfig> configs = constantConfigRepository.findAll(new BooleanBuilder().and(QConstantConfig.constantConfig.paramCode.eq(code)));
        for (ConstantConfig config :configs) {
            String paramValue = config.getParamValue();
            if(!StringUtils.isEmpty(paramValue)){
                String[] split = paramValue.split(",");
                for (int j = 0; j < split.length; j++) {
                    if (split[j].equals(LocalDateTime.now().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")))) {
                        return false ;
                    }
                }
            }
        }
        return  true;
    }
    private void sendMsg(HashMap<String, MessageMqEntity> sends ){
        ArrayList<PlcMsgRecord> plcMsgRecords = new ArrayList<>();
        sends.forEach((k,v) ->{
            String[] split = v.getTemplateContent().split(",");
            Class<?> aClass = v.getClass();
            StringBuilder builder = new StringBuilder();
            for (String s :split) {
                try {
                    Field field = aClass.getDeclaredField(s);
                    //打开私有访问
                    field.setAccessible(true);
                    //获取属性值v
                    if(ObjectUtils.isEmpty(field.get(v))){
                        continue;
                    }
                    builder.append(s).append(":").append(field.get(v)).append(",");
                } catch (Exception e) {
                   logger.error("没有该类型，{}",e.getMessage());
                }
            }
            PlcMsgRecord plcMsgRecord = coverParam(v);
            if(plcMsgRecord!=null){
                plcMsgRecords.add(plcMsgRecord);
            }
            logger.info("开始发送"+builder.deleteCharAt(builder.length()-1).toString());
           // mqProducer
        });
        plcMsgRecordRepository.saveAll(plcMsgRecords);
    }

    private PlcMsgRecord coverParam(MessageMqEntity messageMqEntity) {
        if(ObjectUtils.isEmpty(messageMqEntity)){
            return null;
        }
        PlcMsgRecord plcMsgRecord = new PlcMsgRecord();
        plcMsgRecord.setUid(messageMqEntity.getUid());
        plcMsgRecord.setSendTime(new Date());
        plcMsgRecord.setCaseNumber(messageMqEntity.getCustomerCode());
        plcMsgRecord.setContName(messageMqEntity.getContName());
        plcMsgRecord.setSocialRelation(messageMqEntity.getSocialRelation());
        plcMsgRecord.setCreatedAt(new Date());
        plcMsgRecord.setUpdatedAt(new Date());
        plcMsgRecord.setPhone(messageMqEntity.getRecMobile());
        plcMsgRecord.setSmsTemplate(messageMqEntity.getSmsTemplate());
        plcMsgRecord.setSmsContent(messageMqEntity.getTemplateContent());
        plcMsgRecord.setSmsTemplateTitle(messageMqEntity.getTemplateName());
        plcMsgRecord.setSmsStatus("0");
        return plcMsgRecord;
    }

    /**
     * :拼接参数
     * @param smsTemplate
     * @return
     */
    private MessageMqEntity getMessageMqEntity(SmsTemplate smsTemplate) {
        if(!"自动批量发送".equals(smsTemplate.getTemplateType())||smsTemplate.getArchive()!=0||smsTemplate.getDeleteStatus()!=0
        ||StringUtils.isEmpty(smsTemplate.getTemplateContent())){
            return null;
        }
        MessageMqEntity messageMqEntity = new MessageMqEntity();
        messageMqEntity.setTemplateName(smsTemplate.getTemplateName());
        messageMqEntity.setTemplateContent(smsTemplate.getTemplateContent());
        return messageMqEntity;
    }

}
