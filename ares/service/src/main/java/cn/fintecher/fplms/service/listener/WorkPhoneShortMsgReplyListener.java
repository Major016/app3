package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgStatus;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.SmsRecordRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 工作手机短信回复
 */
@Component
@Slf4j
public class WorkPhoneShortMsgReplyListener implements MessageListener {
    @Autowired
    private SmsRecordRepository smsRecordRepository;
    @Resource
    private Configs configs;
    @Resource
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    private MsgNoticeService msgNoticeService;
    @Autowired
    private UserRepository userRepository;

    /**
     * 监听到云手机短信回复mq消息
     * @param message message
     */
    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("监听到云手机短信回复mq消息:{}", messageBody);
        try{
            JSONObject jsonObject = JSON.parseObject(messageBody, JSONObject.class);
            String msgId = jsonObject.getString("msgId");
            String deviceId = jsonObject.getString("deviceId");
            String phone = jsonObject.getString("phone");
            String devicePhone = jsonObject.getString("devicePhone");
            String msgContent = jsonObject.getString("msgContent");
            Date sendOrReceiveDate = jsonObject.getDate("sendOrReceiveDate");
            String workMode = jsonObject.getString("workMode");
            if(sendOrReceiveDate==null||StringUtils.isBlank(msgId)||StringUtils.isBlank(deviceId)||StringUtils.isBlank(phone)||StringUtils.isBlank(devicePhone)||StringUtils.isBlank(msgContent)||StringUtils.isBlank(workMode)){
                log.info("监听到云手机短信回复mq消息校验为空，不做处理,message={}", messageBody);
                return;
            }
            Iterable<SmsRecord> iterable = smsRecordRepository.findAll(QSmsRecord.smsRecord.bizNo.eq(msgId));
            List<SmsRecord> smsRecordList = IterableUtils.toList(iterable);
            if (CollectionUtils.isNotEmpty(smsRecordList)) {
                log.info("监听到云手机短信回复mq消息已存在:{}", messageBody);
                return;
            }

            //分云手机和工作手机
            if(Constant.AOCHUANG.equals(workMode)) {
                String channel = "AO_CHUANG";
                Date jdkDate = DateUtil.beginOfDay(DateUtil.offset(DateUtil.date(), DateField.DAY_OF_YEAR, configs.getWorkMobileSmsQueryDay() + 1)).toJdkDate();
                log.info("findByPhoneCreatedAtSendCloud查询时间:{}", jdkDate);
                SmsRecord result =smsRecordRepository.findByPhoneCreatedAtSendCloud(phone, jdkDate, channel);
                //如果为空直接跳过
                if(Objects.isNull(result)){
                    log.info("短信流水再时间范围之内没数据:{}", messageBody);
                    return;
                }
                String caseNumber = result.getCaseNumber();
                if (StringUtils.isEmpty(caseNumber)) {
                    log.info("短信流水无案件编号:{}", result);
                    return;
                }
                //查询caseInfoRecord
                CaseInfoRecord caseInfoRecord =caseInfoRecordRepository.queryByCaseNumber(caseNumber);
                //构建smsRecord新增data
                SmsRecord smsRecord = new SmsRecord();
                smsRecord.setSimPhone(devicePhone);
                smsRecord.setPhone(phone);
                smsRecord.setSmsContent(msgContent);
                smsRecord.setSmsStatus(0);
                smsRecord.setChannel(channel);
                smsRecord.setSmsType("RECEIVE");
                smsRecord.setCreatedAt(sendOrReceiveDate);
                smsRecord.setUpdatedAt(new Date());
                smsRecord.setBizNo(msgId);
                smsRecord.setOperatorId(0L);
                smsRecord.setOperatorRealName("system");
                smsRecord.setCaseNumber(result.getCaseNumber());
                smsRecord.setCustomerName(result.getCustomerName());
                smsRecord.setCustomerRelationship(result.getCustomerRelationship());

                List<MsgNotice> msgNoticeList = new ArrayList<>();
                //根据caseNumber判断主催
                if(StringUtils.isNotBlank(smsRecord.getCaseNumber())){
                    if(caseInfoRecord!=null){
                        //主催
                        Long currentCollectorId = caseInfoRecord.getCurrentCollectorId();
                        if(currentCollectorId !=null){
                            smsRecord.setOperatorId(currentCollectorId);
                            smsRecord.setOperatorRealName(userRepository.findUserNameByLongId(currentCollectorId));
                            CaseInfo caseInfo = caseInfoRecord.getCaseInfo();
                            MsgNotice msgNotice = new MsgNotice();
                            Date now = new Date();
                            msgNotice.setCaseNumber(caseInfo.getCaseNumber());
                            msgNotice.setCustomerName(caseInfo.getCustomerName());
                            msgNotice.setMsgContent("案件" + "\"" + caseInfo.getCustomerName() + "\"" + String.format(Constant.MSG_FORMAT, caseInfo.getCaseNumber())
                                    + "内有"+"\""+smsRecord.getCustomerName()+ PrivacyUtil.encryptMobile(phone) +"\""+ "有工作手机短信来信，请及时查看并跟进！");
                            msgNotice.setMsgName(NoticeMsgName.WORK_SMS_RECEIVE);
                            msgNotice.setMsgType(NoticeMsgType.SMS_REPLY);
                            msgNotice.setNoticeTime(now);
                            msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
                            msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
                            msgNotice.setUid(caseInfoRecord.getCaseInfo().getUid());
                            msgNotice.setUserId(currentCollectorId);
                            msgNotice.setUpdatedAt(now);
                            msgNotice.setCreatedAt(now);
                            msgNotice.setIsDelete(0);
                            msgNoticeList.add(msgNotice);

                            //还有发送协催
                            if(caseInfoRecord.getAssistCollectorId() != null){
                                MsgNotice msgNotice2 = new MsgNotice();
                                msgNotice2.setCaseNumber(caseInfo.getCaseNumber());
                                msgNotice2.setCustomerName(caseInfo.getCustomerName());
                                msgNotice2.setMsgContent("案件" + "\"" + caseInfo.getCustomerName() + "\"" + String.format(Constant.MSG_FORMAT, caseInfo.getCaseNumber())
                                        + "内有"+"\""+smsRecord.getCustomerName()+ PrivacyUtil.encryptMobile(phone) +"\""+ "有工作手机短信来信，请及时查看并跟进！");
                                msgNotice2.setMsgName(NoticeMsgName.WORK_SMS_RECEIVE);
                                msgNotice2.setMsgType(NoticeMsgType.SMS_REPLY);
                                msgNotice2.setNoticeTime(now);
                                msgNotice2.setNoticeType(MsgNoticeType.BUSINESS);
                                msgNotice2.setMsgStatus(NoticeMsgStatus.UNREAD);
                                msgNotice2.setUid(caseInfoRecord.getCaseInfo().getUid());
                                msgNotice2.setUserId(caseInfoRecord.getAssistCollectorId());
                                msgNotice2.setUpdatedAt(now);
                                msgNotice2.setCreatedAt(now);
                                msgNotice2.setIsDelete(0);
                                msgNoticeList.add(msgNotice2);
                            }

                            //根据主催ID查上级
                            Long deptByUser = userRepository.findDeptByUser(currentCollectorId);
                            if (Objects.nonNull(deptByUser)) {
                                //还有主任
                                List<MsgNotice> adminMsg = msgNoticeService.getAdminMsg(msgNotice, deptByUser);
                                if (CollectionUtils.isNotEmpty(adminMsg)) {
                                    msgNoticeList.addAll(adminMsg);
                                }
                            }
                        }
                    }
                }
                smsRecordRepository.save(smsRecord);
                //发站内信
                if(CollectionUtils.isNotEmpty(msgNoticeList)){
                    msgNoticeList.forEach(msgNotice -> {
                        msgNoticeService.saveMsgNotice(msgNotice);
                    });
                }
            } else {
                String channel = Constant.AOCHUANG_CLOUD;
                SmsRecord result =smsRecordRepository.findByPhoneCreatedAtSendCloud(phone, DateUtil.beginOfDay(DateUtil.offset(DateUtil.date(), DateField.DAY_OF_YEAR,configs.getCloudMobileSmsQueryDay()+1)).toJdkDate(), channel);
                SmsRecord smsRecord = new SmsRecord();
                smsRecord.setSimPhone(devicePhone);
                smsRecord.setPhone(phone);
                smsRecord.setSmsContent(msgContent);
                smsRecord.setSmsStatus(0);
                smsRecord.setChannel(channel);
                smsRecord.setSmsType("RECEIVE");
                smsRecord.setCreatedAt(sendOrReceiveDate);
                smsRecord.setUpdatedAt(new Date());
                smsRecord.setBizNo(msgId);
                smsRecord.setOperatorId(0L);
                smsRecord.setOperatorRealName("system");
                if(result!=null){
                    smsRecord.setCaseNumber(result.getCaseNumber());
                    smsRecord.setCustomerName(result.getCustomerName());
                    smsRecord.setCustomerRelationship(result.getCustomerRelationship());
                }
                MsgNotice msgNotice = null;
                //根据caseNumber判断主催
                if(StringUtils.isNotBlank(smsRecord.getCaseNumber())){
                    CaseInfoRecord caseInfoRecord =caseInfoRecordRepository.queryByCaseNumber(smsRecord.getCaseNumber());
                    if(caseInfoRecord!=null&&caseInfoRecord.getCurrentCollectorId()!=null){
                        smsRecord.setOperatorId(caseInfoRecord.getCurrentCollectorId());
                        smsRecord.setOperatorRealName(userRepository.findUserNameByLongId(caseInfoRecord.getCurrentCollectorId()));
                        CaseInfo caseInfo = caseInfoRecord.getCaseInfo();
                        msgNotice = new MsgNotice();
                        Date now = new Date();
                        msgNotice.setCaseNumber(caseInfo.getCaseNumber());
                        msgNotice.setCustomerName(caseInfo.getCustomerName());
                        msgNotice.setMsgContent("案件" + "\"" + caseInfo.getCustomerName() + "\"" + String.format(Constant.MSG_FORMAT, caseInfo.getCaseNumber())
                                + "内有"+"\""+smsRecord.getCustomerName()+ PrivacyUtil.encryptMobile(phone) +"\""+ "有来云短信来信，请及时查看并跟进！");
                        msgNotice.setMsgName(NoticeMsgName.CLOUD_SMS_RECEIVE);
                        msgNotice.setMsgType(NoticeMsgType.CLOUD_SMS);
                        msgNotice.setNoticeTime(now);
                        msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
                        msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
                        msgNotice.setUid(caseInfoRecord.getCaseInfo().getUid());
                        msgNotice.setUserId(caseInfoRecord.getCurrentCollectorId());
                        msgNotice.setUpdatedAt(now);
                        msgNotice.setCreatedAt(now);
                        msgNotice.setIsDelete(0);
                    }
                }
                smsRecordRepository.save(smsRecord);
                //发站内信
                if(msgNotice!=null){
                    msgNoticeService.saveMsgNotice(msgNotice);
                }
            }
        }catch (Exception e){
            log.warn("监听到云手机短信回复mq消息异常,message={}", messageBody, e);
        }
    }
}
