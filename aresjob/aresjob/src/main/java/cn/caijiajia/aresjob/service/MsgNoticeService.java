package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecord;
import cn.caijiajia.aresjob.ares.domain.PlcMsgNotice;
import cn.caijiajia.aresjob.ares.mapper.PlcMsgNoticeMapper;
import cn.caijiajia.aresjob.enums.MsgNoticeType;
import cn.caijiajia.aresjob.enums.NoticeMsgName;
import cn.caijiajia.aresjob.enums.NoticeMsgStatus;
import cn.caijiajia.aresjob.enums.NoticeMsgType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Slf4j
@Service
public class MsgNoticeService {
    @Autowired
    private PlcTaskLogService plcTaskLogService;
    @Autowired
    private PlcMsgNoticeMapper plcMsgNoticeMapper;
    /**
     *  案件流转消息
     * @param caseInfoRecord
     * @param flag    true 标识主催   false标识协催
     */
    public void sendMessageForCaseTurn(PlcCaseInfoRecord caseInfoRecord, Boolean flag){
        if (caseInfoRecord.getCurrentCollectorId()!=null){
             PlcMsgNotice msgNotice = new PlcMsgNotice();
            String caseNumber = caseInfoRecord.getCaseNumber();
            PlcCaseInfo plcCaseInfo = plcTaskLogService.getPlcCaseInfoByNumber(caseNumber);
            String customerName = plcCaseInfo.getCustomerName();
            String uid = plcCaseInfo.getUid();
            msgNotice.setCaseNumber(caseNumber);
            msgNotice.setCustomerName(customerName);
            msgNotice.setMsgContent("客户"+"\""+customerName+"\""+"-"+caseNumber
                    +"案件流转");
            msgNotice.setMsgName(NoticeMsgName.CASE_TURN.toString());
            msgNotice.setMsgType(NoticeMsgType.CASE_TURN.toString());
            msgNotice.setNoticeTime(null);
            msgNotice.setNoticeType(MsgNoticeType.TASK.toString());
            msgNotice.setUid(uid);
            msgNotice.setUserId(flag ? caseInfoRecord.getCurrentCollectorId():caseInfoRecord.getAssistCollectorId());
            msgNotice.setNoticeTime(new Date());
            saveMsgNotice(msgNotice);
            log.info("开始给用户推送案件流出类信息{}", msgNotice.getMsgContent());
        }
    }

    public void saveMsgNotice(PlcMsgNotice msgNotice){
        Date date = new Date();
        msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD.toString());
        msgNotice.setCreatedAt(date);
        msgNotice.setUpdatedAt(date);
        msgNotice.setIsDelete(0);
        plcMsgNoticeMapper.insertSelective(msgNotice);
        //图标上的动态数字实时展示 暂时实现不了
//        MsgNoticeType noticeType = msgNotice.getNoticeType();
//        if("TASK".equals(noticeType.name())){
//            this.sendMessageToWeb(msgNotice.getUserId(),MessageType.TASK_NOTICE,MsgNoticeType.TASK);
//        }else{
//            this.sendMessageToWeb(msgNotice.getUserId(),MessageType.BUSINESS_NOTICE,MsgNoticeType.BUSINESS);
//        }
//        //业务通知浮窗展示
//        this.sendMessageToWeb1(msgNotice.getUserId());
    }
}
