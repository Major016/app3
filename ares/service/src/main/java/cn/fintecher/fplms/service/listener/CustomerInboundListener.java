package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.dto.CustomerInboundDTO;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.ObjectUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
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
public class CustomerInboundListener implements MessageListener {

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private MsgNoticeService msgNoticeService;

    public static final String fmort = "客户\"%s\"{%s}通过客服系统进线，时间:%s。";

    @Autowired
    private UserRepository userRepository;

    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        CustomerInboundDTO customerInboundDTO = JSONObject.parseObject(messageBody, CustomerInboundDTO.class);
        log.info("客服进线小结: {}", customerInboundDTO);
        CaseInfo caseInfo = caseInfoRepository.findByUid(customerInboundDTO.getUid());
        if (Objects.nonNull(caseInfo)&&customerInboundDTO.getReleasedTime()!=null) {
            String msgContent = String.format(fmort, caseInfo.getCustomerName(), caseInfo.getCaseNumber(), DateUtils.convert2Str(customerInboundDTO.getReleasedTime(),DateUtils.YMDHMS2));
            msgNoticeWapper(caseInfo, msgContent);
        }
    }

    private void msgNoticeWapper(CaseInfo caseInfo, String msgContent) {
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(caseInfo.getCaseNumber());
        msgNotice.setCustomerName(caseInfo.getCustomerName());
        msgNotice.setMsgContent(msgContent);
        msgNotice.setMsgName(NoticeMsgName.INBOUND);
        msgNotice.setMsgType(NoticeMsgType.INBOUND);
        msgNotice.setNoticeTime(new Date());
        msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
        msgNotice.setUid(caseInfo.getUid());
        List<CaseInfoRecord> caseInfoRecords = caseInfo.getCaseInfoRecords();
        if (CollectionUtils.isNotEmpty(caseInfoRecords)) {
            CaseInfoRecord caseInfoRecord = caseInfoRecords.get(0);
            List<MsgNotice> msgNoticeList = new ArrayList<>();
            //存在协催
            Long assistCollectorId = caseInfoRecord.getAssistCollectorId();
            if (assistCollectorId != null) {
                MsgNotice msgNotice1 = new MsgNotice();
                MyBeanUtils.copyProperties(msgNotice, msgNotice1);
                msgNotice1.setUserId(assistCollectorId);
                msgNoticeList.add(msgNotice1);

                //也给协催的主任发消息
                //给协催主任发送消息
                Long deptByUser = userRepository.findDeptByUser(assistCollectorId);
                if (Objects.nonNull(deptByUser)) {
                    //还有主任
                    List<MsgNotice> adminMsg = msgNoticeService.getAdminMsg(msgNotice, deptByUser);
                    if (org.apache.commons.collections.CollectionUtils.isNotEmpty(adminMsg)) {
                        msgNoticeList.addAll(adminMsg);
                    }
                }
            }
            //存主催
            if(caseInfoRecord.getCurrentCollectorId() != null &&  caseInfoRecord.getCurrentCollectorId()>1){
                msgNotice.setUserId(caseInfoRecord.getCurrentCollectorId());
                msgNoticeList.add(msgNotice);
            }
            //上级
            List<MsgNotice> adminMsg = msgNoticeService.getAdminMsg(msgNotice, caseInfoRecord.getDeptId());
            msgNoticeList.addAll(adminMsg);
            msgNoticeService.sendAsyncMsg(ObjectUtils.distinctByUid(msgNoticeList));
        }
    }
}
