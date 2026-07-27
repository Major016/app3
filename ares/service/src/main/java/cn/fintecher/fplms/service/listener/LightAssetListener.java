package cn.fintecher.fplms.service.listener;


import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.MsgNoticeRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.utils.ObjectUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
@Slf4j
public class LightAssetListener implements MessageListener {
    private final Logger logger = LoggerFactory.getLogger(LightAssetListener.class);

    @Autowired
    private MsgNoticeRepository msgNoticeRepository;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private MsgNoticeService msgNoticeService;
    @Autowired
    private UserRepository userRepository;

    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset() /*GlobalConstants.DEFAULT_CHARSET*/);
        logger.info("监听到实时放款消息{}", messageBody);
        JSONObject jsonObject = JSONObject.parseObject(messageBody, JSONObject.class);
        //判断为轻资产放款且成功
        if(Objects.nonNull(jsonObject) && Objects.nonNull(jsonObject.get("assetType")) && Objects.nonNull(jsonObject.get("taskType")) &&
                jsonObject.get("assetType").toString().equals("LIGHT_ASSET") && jsonObject.get("taskType").toString().equals("LEND_SUCCESS") ){
            if(Objects.nonNull(jsonObject.get("uid"))){
                String uid=jsonObject.getString("uid");
                CaseInfoRecord caseInfoRecord =caseInfoRecordRepository.findCaseInfoRecordByUid(uid);
                if(Objects.nonNull(caseInfoRecord)){
                    List<MsgNotice> msgNoticeList = new ArrayList<>();
                    // 给主催发消息且不给superAdmin用户发消息
                    MsgNotice msgNotice = new MsgNotice();
                    msgNotice.setUid(uid);
                    msgNotice.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
                    //还款消息里面未传客户姓名，需要根据客户号查询客户姓名
                    msgNotice.setCustomerName(caseInfoRecord.getCaseInfo().getCustomerName());
                    msgNotice.setMsgName(NoticeMsgName.STRATEGY_RECOMMERD);
                    msgNotice.setMsgType(NoticeMsgType.STRATEGY_RECOMMERD);
                    msgNotice.setMsgContent("案件" + String.format(Constant.MSG_FORMAT,caseInfoRecord.getCaseInfo().getCaseNumber())
                            + "策略推荐优先拨打，请及时查看并跟进！");
                    msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
                    msgNotice.setNoticeTime(new Date());
                    if (caseInfoRecord.getCurrentCollectorId() != null && !caseInfoRecord.getCurrentCollectorId().equals(Long.valueOf(1))) {
                        logger.info("保存用户轻资产放款的消息-主催");
                        msgNotice.setUserId(caseInfoRecord.getCurrentCollectorId());
                        msgNoticeList.add(msgNotice);
                        logger.info("主催展示用户轻资产提醒消息{}", JSONObject.toJSON(msgNotice));
                    }
                    // 给协催发消息且不给superAdmin用户发消息
                    if (caseInfoRecord.getAssistCollectorId() != null  && !caseInfoRecord.getAssistCollectorId().equals(Long.valueOf(1))) {
                        logger.info("保存用户轻资产放款的消息-协催");
                        MsgNotice assistMsgNotice = new MsgNotice();
                        BeanUtils.copyProperties(msgNotice, assistMsgNotice);
                        assistMsgNotice.setId(null);
                        assistMsgNotice.setUserId(caseInfoRecord.getAssistCollectorId());
                        msgNoticeList.add(assistMsgNotice);
                        logger.info("协催展示用户轻资产提醒消息{}", JSONObject.toJSON(msgNotice));
                    }
                    //上级
                    List<MsgNotice> adminMsg = msgNoticeService.getAdminMsg(msgNotice, caseInfoRecord.getDeptId());
                    msgNoticeList.addAll(adminMsg);
                    msgNoticeService.sendAsyncMsg(ObjectUtils.distinctByUid(msgNoticeList));
                }
            }
        }
    }
}


