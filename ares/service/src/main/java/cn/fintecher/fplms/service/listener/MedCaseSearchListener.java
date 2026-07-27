package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.MedCaseInfoRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;
import java.util.Date;

/**
 * 调解案件查询监听
 *
 * @author shijianpeng
 */
@Component
@Slf4j
public class MedCaseSearchListener implements MessageListener {
    @Resource
    private MsgNoticeService msgNoticeService;
    @Resource
    private MedCaseInfoRepository medCaseInfoRepository;
    @Resource
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Override
    public void onMessage(Message message) {
        // 解析消息体
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("med case search,msg:{}", messageBody);
        JSONObject jsonObject = JSONObject.parseObject(messageBody, JSONObject.class);
        // 调解案件号
        String medNo = jsonObject.getString("medNo");
        try {
            // 客户号
            String caseNumber = medCaseInfoRepository.selectCaseNumberByMedNo(medNo);
            if (StringUtils.isBlank(caseNumber)) {
                log.warn("med case search,caseNumber is null,medNo:{}", medNo);
                return;
            }
            // 分案记录表
            CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.queryByCaseNumber(caseNumber);
            if (caseInfoRecord == null) {
                log.warn("med case search,caseInfoRecord is null,medNo:{}", medNo);
                return;
            }
            // 案件信息
            CaseInfo caseInfo = caseInfoRecord.getCaseInfo();
            if (caseInfo == null) {
                log.error("med case search,caseInfo is null,medNo:{}", medNo);
                return;
            }
            String uid = caseInfo.getUid();
            String customerName = caseInfo.getCustomerName();
            Long currentCollectorId = caseInfoRecord.getCurrentCollectorId();
            // 公共消息
            MsgNotice publicMsgNotice = new MsgNotice();
            publicMsgNotice.setUid(uid);
            publicMsgNotice.setNoticeType(MsgNoticeType.BUSINESS);
            publicMsgNotice.setCaseNumber(caseNumber);
            publicMsgNotice.setCustomerName(customerName);
            publicMsgNotice.setMsgType(NoticeMsgType.CASE_SEARCH);
            publicMsgNotice.setMsgName(NoticeMsgName.CASE_SEARCH_OFFICIAL_WEBSITE);
            String msgContent = String.format("案件{ %s }在调解中心官网被查询，请及时跟进处理！", medNo);
            publicMsgNotice.setMsgContent(msgContent);
            publicMsgNotice.setNoticeTime(new Date());
            // 发送主催消息
            if (currentCollectorId != null) {
                publicMsgNotice.setUserId(currentCollectorId);
                msgNoticeService.saveMsgNotice(publicMsgNotice);
            }
            Long assistCollectorId = caseInfoRecord.getAssistCollectorId();
            if (assistCollectorId == null) {
                log.warn("med case search,assistCollectorId is null,medNo:{}", medNo);
                return;
            }
            // 发送协催消息
            MsgNotice assistMsgNotice = new MsgNotice();
            BeanUtils.copyProperties(publicMsgNotice, assistMsgNotice);
            assistMsgNotice.setId(null);
            assistMsgNotice.setUserId(assistCollectorId);
            msgNoticeService.saveMsgNotice(assistMsgNotice);
        } catch (Exception e) {
            log.error("med case search error,medNo:{}", medNo, e);
        }
    }

}
