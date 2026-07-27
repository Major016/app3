package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.domain.PlcUserSupplement;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.UserSupplementRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
@Slf4j
public class SupplementSendListener implements MessageListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(SupplementSendListener.class);

    @Autowired
    private UserSupplementRepository userSupplementRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private MsgNoticeService msgNoticeService;



    @Override
    public void onMessage(Message message) {
        LOGGER.info("材料上传 message body:{}", message);
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        JSONObject jsonObject = JSONObject.parseObject(messageBody, JSONObject.class);
        LOGGER.info("材料上传消息:{}",jsonObject);
        String bizSerial = jsonObject.getString("bizSerial");
        String scene = jsonObject.getString("scene");
        if (StringUtils.equals(SupplementSource.COLLECTION.name(), scene)) {
            PlcUserSupplement supplement = userSupplementRepository.findByBizSerial(bizSerial);
            if (Objects.nonNull(supplement)) {
                supplement.setStatus(SupplementStatus.SUBMIT);
                supplement.setUpdatedAt(new Date());
                supplement.setSubmitTime(new Date());
                userSupplementRepository.save(supplement);
                String uid = jsonObject.getString("uid");
                CaseInfo caseInfo = caseInfoRepository.findByUid(uid);
                msgNoticeWapper(caseInfo, new Date());
            }else {
                log.warn("未查到该上传材料的用户 bizSerial：{}", bizSerial);
            }
        }



    }

    private void msgNoticeWapper(CaseInfo caseInfo, Date currentTime) {
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(caseInfo.getCaseNumber());
        msgNotice.setCustomerName(caseInfo.getCustomerName());
        msgNotice.setMsgContent("客户" + "\"" + caseInfo.getCustomerName() + "\"" + String.format(Constant.MSG_FORMAT, caseInfo.getCaseNumber())
                + "上传材料,时间:" + DateUtil.format(currentTime,"yyyy-MM-dd HH:mm:ss") + ",请跟进！");
        msgNotice.setMsgName(NoticeMsgName.UPLOAD);
        msgNotice.setMsgType(NoticeMsgType.UPLOAD);
        msgNotice.setNoticeTime(currentTime);
        msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
        msgNotice.setUid(caseInfo.getUid());
        List<CaseInfoRecord> caseInfoRecords = caseInfo.getCaseInfoRecords();
        if (caseInfoRecords != null && caseInfoRecords.size() > 0) {
            CaseInfoRecord caseInfoRecord = caseInfo.getCaseInfoRecords().get(0);
            //存在协催
            if (caseInfoRecord.getAssistCollectorId() != null) {
                MsgNotice msgNotice1 = new MsgNotice();
                MyBeanUtils.copyProperties(msgNotice, msgNotice1);
                msgNotice1.setUserId(caseInfoRecord.getAssistCollectorId());
                msgNoticeService.saveMsgNotice(msgNotice1);
            }
            //存主催
            if(caseInfoRecord.getCurrentCollectorId() != null &&  caseInfoRecord.getCurrentCollectorId()>1){
                msgNotice.setUserId(caseInfoRecord.getCurrentCollectorId());
                msgNoticeService.saveMsgNotice(msgNotice);
            }


        }
    }
}
