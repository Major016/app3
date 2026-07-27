package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.domain.PlcHeccAccountLog;
import cn.fintecher.fplms.entity.domain.PlcUserAgentRecord;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.dto.AIAssistMqDTO;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.repository.PlcHeccAccountLogRepository;
import cn.fintecher.fplms.service.repository.PlcLostContactDetailRepository;
import cn.fintecher.fplms.service.repository.PlcLostContactVirtualIdRepository;
import cn.fintecher.fplms.service.repository.PlcUserAgentRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class AiAssistService {

    @Autowired
    private MsgNoticeService msgNoticeService;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private PlcUserAgentRecordRepository plcUserAgentRecordRepository;
    @Autowired
    private SwitchConfigs switchConfigs;
    @Autowired
    private PlcHeccAccountLogRepository plcHeccAccountLogRepository;
    @Autowired
    private PlcCallRecordReposittory plcCallRecordRepository;
    @Autowired
    private PlcLostContactDetailRepository plcLostContactDetailRepository;
    @Autowired
    private PlcLostContactVirtualIdRepository plcLostContactVirtualIdRepository;
    /**
     * mqSendNotice
     * @param aiAssistMqDTO AIAssistMqDTO
     */
    public void mqSendNotice(AIAssistMqDTO aiAssistMqDTO){
        try{
            if(NoticeMsgType.TRANSFER_TO_MANUAL.toString().equals(aiAssistMqDTO.getMsgType())){
                CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.queryByCaseNumber(aiAssistMqDTO.getCaseNumber());
                PlcUserAgentRecord plcUserAgentRecord = plcUserAgentRecordRepository.findByAgentId(aiAssistMqDTO.getAgentId());
                if(plcUserAgentRecord!=null){
                    saveMsgNotice(caseInfoRecord,plcUserAgentRecord.getUserId());
                }else{
                    //获取自研坐席号
                    PlcHeccAccountLog plcHeccAccountLog =plcHeccAccountLogRepository.findByAgentExt(aiAssistMqDTO.getAgentId());
                    if(plcHeccAccountLog!=null){
                        saveMsgNotice(caseInfoRecord,plcHeccAccountLog.getUserId());
                    }
                }
            }else if(MessageType.AI_ASSIST_CALL_NOTICE.toString().equals(aiAssistMqDTO.getMsgType())){
                sendAiNotice(aiAssistMqDTO);
            }


        }catch (Exception e){
            log.warn("mqSendNotice error,aiAssistMqDTO:{}",aiAssistMqDTO,e);
        }



    }

    /**
     * 发送消息
     * @param aiAssistMqDTO AIAssistMqDTO
     */
    public void sendAiNotice(AIAssistMqDTO aiAssistMqDTO){
        if("success".equals(aiAssistMqDTO.getStatus())) {
            msgNoticeService.sendMessageToWeb(aiAssistMqDTO.getUid(), MessageType.AI_ASSIST_CALL_NOTICE, MsgNoticeType.BUSINESS);
        }
        List<MsgNotice> msgNoticeList = new ArrayList<>();
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(aiAssistMqDTO.getCaseNumber());
        msgNotice.setMsgName(NoticeMsgName.TRANSFER_AI_TO_MANUAL);//消息名称:电话总结待补充
        msgNotice.setMsgType(NoticeMsgType.TRANSFER_TO_MANUAL);//消息类型:补充总结
        msgNotice.setMsgContent(aiAssistMqDTO.getMsg());
        msgNotice.setUserId(aiAssistMqDTO.getUid());//发送消息人为电话流水操作人
        msgNotice.setNoticeType(MsgNoticeType.BUSINESS);//通知类型
        msgNotice.setNoticeTime(new Date());

        msgNoticeList.add(msgNotice);
        //协催
        CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.queryByCaseNumber(aiAssistMqDTO.getCaseNumber());
        if (caseInfoRecord != null && caseInfoRecord.getAssistCollectorId() != null) {
            MsgNotice AssistMsgNotice = new MsgNotice();
            BeanUtils.copyProperties(msgNotice,AssistMsgNotice);
            AssistMsgNotice.setUserId(caseInfoRecord.getAssistCollectorId());
            msgNoticeList.add(AssistMsgNotice);
        }
        msgNoticeService.sendAsyncMsg(msgNoticeList);
    }

    /**
     * 保存消息
     * @param caseInfoRecord CaseInfoRecord
     * @param userId Long
     */
    public void saveMsgNotice(CaseInfoRecord caseInfoRecord,Long userId){
        List<MsgNotice> msgNoticeList = new ArrayList<>();
        MsgNotice msgNotice = bulidMsgNotice(caseInfoRecord);
        msgNotice.setUserId(userId);
        msgNoticeList.add(msgNotice);

        //协催
        if (caseInfoRecord.getAssistCollectorId() != null) {
            MsgNotice assistMsgNotice = new MsgNotice();
            BeanUtils.copyProperties(msgNotice, assistMsgNotice);
            assistMsgNotice.setUserId(caseInfoRecord.getAssistCollectorId());
            msgNoticeList.add(assistMsgNotice);
        }
        if(CollectionUtils.isNotEmpty(msgNoticeList)){
            msgNoticeService.sendAsyncMsg(msgNoticeList);

        }

    }

    /**
     * 构造消息
     * @param caseInfoRecord CaseInfoRecord
     * @return MsgNotice
     */
    public MsgNotice bulidMsgNotice(CaseInfoRecord caseInfoRecord){
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        msgNotice.setUid(caseInfoRecord.getCaseInfo().getUid());
        msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
        msgNotice.setCustomerName(caseInfoRecord.getCaseInfo().getCustomerName());

        msgNotice.setNoticeTime(new Date());
        msgNotice.setMsgName(NoticeMsgName.TRANSFER_TO_MANUAL);
        msgNotice.setMsgType(NoticeMsgType.TRANSFER_TO_MANUAL);
        msgNotice.setMsgContent("客户\""+caseInfoRecord.getCaseInfo().getCustomerName()+"\""
                + String.format(Constant.MSG_FORMAT, caseInfoRecord.getCaseInfo().getCaseNumber())+
                "即将AI进线，请注意接听跟进！");
        return msgNotice;
    }

   /**
     * 根据用户id获取坐席id
     * @param userModel UserModel
     * @return String
     */
    public String getAgentIdByUserModel(UserModel userModel){
        if(switchConfigs.getAresAiAssistSwitch()==0){
            if(CallServiceType.GENESYS.getCode().equals(userModel.getAgentType())){
                return userModel.getAgentId();
            }else{
                PlcUserAgentRecord plcUserAgentRecord = plcUserAgentRecordRepository.findByUserId(userModel.getUserId());
                if(plcUserAgentRecord!=null){
                    return plcUserAgentRecord.getAgentId();
                }
            }
        }else{
            return userModel.getAgentId();
        }
        return null;
    }
}
