package cn.fintecher.fplms.service.service.node;

import cn.caijiajia.infoconverter.common.req.FakeMobileGenerateReq;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.WebSocketMessage;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInMsg;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInSlot;
import cn.fintecher.fplms.service.utils.ObjectUtils;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.util.StringUtil;
import com.yomahub.liteflow.annotation.LiteflowComponent;
import com.yomahub.liteflow.core.NodeComponent;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigInteger;
import java.util.*;

/**
 * 通知
 */
@Slf4j
@LiteflowComponent("workCallInNotice")
public class WorkCallInNoticeNode extends NodeComponent {
    @Autowired
    private MsgNoticeService msgNoticeService;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private MsgNoticeRepository msgNoticeRepository;
    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private InfoconverterFeignClient infoconverterFeignClient;
    @Autowired
    private Configs configs;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Override
    public void process() throws Exception {

        WorkCallInMsg workCallInMsg = this.getSlot().getRequestData();
        WorkCallInSlot workCallInSlot = this.getSlot();

        log.info("workCallInNotice:{}",workCallInSlot);
        if(StringUtil.isNotEmpty(workCallInSlot.getCaseNumber())){
            PersonalContact personalContact =personalContactRepository.findOtherByContValueCaseNumber(workCallInMsg.getPhone(),workCallInSlot.getCaseNumber());
            if(personalContact==null){
                log.warn("三方库未查到，按未知来电处理：{}",workCallInSlot);
                String msgParam = String.format("====param===={contId:%s,callid:%s,callType:%s}",
                        workCallInSlot.getContId(),workCallInMsg.getCallId(),4);
                workCallInSlot.setMsgParam(msgParam);
                unknownCallIn(workCallInMsg,workCallInSlot);
                return;
            }
            workCallInSlot.setContId(personalContact.getId());
            workCallInSlot.setContName(personalContact.getContName());
            workCallInSlot.setContRelate(personalContact.getSocialRelation());
            String fakeMobile="";
            try{
                FakeMobileGenerateReq fakeMobileGenerateReq = FakeMobileGenerateReq.builder().realMobile(workCallInMsg.getPhone()).bizType("ares").build();
                fakeMobile = infoconverterFeignClient.generateFakeMobile(fakeMobileGenerateReq);
            }catch (Exception e){
                log.warn("generateFakeMobile:{}",e);
            }

            String msgParam = String.format("====param===={contId:%s,callid:%s,callType:%s,fakeMobile:%s}",
                    workCallInSlot.getContId(),workCallInMsg.getCallId(),4,fakeMobile);
            workCallInSlot.setMsgParam(msgParam);
            if("本人".equals(personalContact.getSocialRelation())){
                selfCallIn(workCallInMsg,workCallInSlot);

            }else{
                //三方来电
                thirdCallIn(workCallInMsg,workCallInSlot);
            }

        }else{
            String msgParam = String.format("====param===={contId:%s,callid:%s,callType:%s}",
                    workCallInSlot.getContId(),workCallInMsg.getCallId(),4);
            workCallInSlot.setMsgParam(msgParam);
            //未知来电
            unknownCallIn(workCallInMsg,workCallInSlot);
        }








    }

    public void thirdCallIn(WorkCallInMsg workCallInMsg,WorkCallInSlot workCallInSlot){
        List<MsgNotice> msgNoticeList = new ArrayList<>();
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(workCallInSlot.getCaseNumber());
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(workCallInSlot.getCaseNumber());
        msgNotice.setUid(caseInfo.getUid());
        msgNotice.setCustomerName(caseInfo.getCustomerName());
        msgNotice.setMsgName(NoticeMsgName.THIRD_CALL_IN);
        msgNotice.setMsgType(NoticeMsgType.CALL_ALERT);
        msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
        msgNotice.setCreatedAt(new Date());
        String caseNumberInfo = "";
        if (StringUtil.isNotEmpty(workCallInSlot.getCaseNumber())) {
            caseNumberInfo = String.format(Constant.MSG_FORMAT, workCallInSlot.getCaseNumber());
        }
        if(workCallInSlot.getCurrentCollectorId()!=null){
            msgNotice.setUserId(workCallInSlot.getCurrentCollectorId());
        }else{
            msgNotice.setUserId(workCallInSlot.getUser().getId());
        }
        List<String> aresPersonContactSpecialSymbols = configs.getAresPersonContactSpecialSymbols();
        String contName= cn.caijiajia.collectionbase.util.PrivacyUtil.encryptStr(workCallInSlot.getContName(), aresPersonContactSpecialSymbols);



        String msgContent = buildCallInMsg(caseInfo.getCustomerName(), caseNumberInfo, contName,
                maskPhoneLast2(workCallInMsg.getPhone()),
                DateUtil.formatDateTime(workCallInMsg.getCallInTime()),
                workCallInSlot.getSimPhoneTail(),
                workCallInSlot.getMsgParam());

        msgNotice.setMsgContent(msgContent);
        msgNotice.setNoticeTime(new Date());
        //发主催消息
        msgNoticeList.add(msgNotice);
        Long assistCollectorId = workCallInSlot.getAssistCollectorId();
        //发协催消息
        if(assistCollectorId !=null){
            MsgNotice assistMsg = JSON.parseObject(JSON.toJSONString(msgNotice),MsgNotice.class);
            assistMsg.setUserId(assistCollectorId);
            msgNoticeList.add(assistMsg);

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
        //上级
        if (StringUtil.isNotEmpty(workCallInSlot.getCaseNumber())) {
            CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.queryByCaseNumber(workCallInSlot.getCaseNumber());
            if (caseInfoRecord != null && caseInfoRecord.getCurrentCollectorId() != null) {
                List<MsgNotice> adminMsg = msgNoticeService.getAdminMsg(msgNotice, caseInfoRecord.getDeptId());
                msgNoticeList.addAll(adminMsg);
            }
        }
        msgNoticeService.sendAsyncMsg(ObjectUtils.distinctByUid(msgNoticeList));
    }

    public void selfCallIn(WorkCallInMsg workCallInMsg,WorkCallInSlot workCallInSlot){
        List<MsgNotice> msgNoticeList = new ArrayList<>();
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(workCallInSlot.getCaseNumber());
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(workCallInSlot.getCaseNumber());
        msgNotice.setUid(caseInfo.getUid());
        msgNotice.setCustomerName(caseInfo.getCustomerName());
        msgNotice.setMsgName(NoticeMsgName.SELF_CALL_IN);
        msgNotice.setMsgType(NoticeMsgType.CALL_ALERT);
        msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
        msgNotice.setCreatedAt(new Date());
        String caseNumberInfo = "";
        if (StringUtil.isNotEmpty(workCallInSlot.getCaseNumber())) {
            caseNumberInfo = String.format(Constant.MSG_FORMAT, workCallInSlot.getCaseNumber());
        }
        if(workCallInSlot.getCurrentCollectorId()!=null){
            msgNotice.setUserId(workCallInSlot.getCurrentCollectorId());
        }else{
            msgNotice.setUserId(workCallInSlot.getUser().getId());
        }
        String contName = workCallInSlot.getContName();
        String msgContent = buildCallInMsg(caseInfo.getCustomerName(), caseNumberInfo,
                contName, maskPhoneLast2(workCallInMsg.getPhone()),
                DateUtil.formatDateTime(workCallInMsg.getCallInTime()),
                workCallInSlot.getSimPhoneTail(),
                workCallInSlot.getMsgParam());

        msgNotice.setMsgContent(msgContent);
        msgNotice.setNoticeTime(new Date());

        //发主催消息或持卡人
        msgNoticeList.add(msgNotice);
        //发协催消息
        Long assistCollectorId = workCallInSlot.getAssistCollectorId();
        if(assistCollectorId !=null){
            MsgNotice assistMsg = JSON.parseObject(JSON.toJSONString(msgNotice),MsgNotice.class);
            assistMsg.setUserId(assistCollectorId);
            msgNoticeList.add(assistMsg);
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
        //上级
        if (StringUtil.isNotEmpty(workCallInSlot.getCaseNumber())) {
            CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.queryByCaseNumber(workCallInSlot.getCaseNumber());
            if (caseInfoRecord != null && caseInfoRecord.getCurrentCollectorId() != null) {
                List<MsgNotice> adminMsg = msgNoticeService.getAdminMsg(msgNotice, caseInfoRecord.getDeptId());
                msgNoticeList.addAll(adminMsg);
            }
        }
        msgNoticeService.sendAsyncMsg(ObjectUtils.distinctByUid(msgNoticeList));
    }

    public void unknownCallIn(WorkCallInMsg workCallInMsg,WorkCallInSlot workCallInSlot){
        List<MsgNotice> msgNoticeList = new ArrayList<>();
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setMsgName(NoticeMsgName.UNKNOWN_CALL_IN);
        msgNotice.setMsgType(NoticeMsgType.CALL_ALERT);
        msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
        msgNotice.setCreatedAt(new Date());
        msgNotice.setUserId(workCallInSlot.getUser().getId());

        String msgContent = buildUnknownCallInMsg(
                maskPhoneLast2(workCallInMsg.getPhone()),
                DateUtil.formatDateTime(workCallInMsg.getCallInTime()),
                workCallInSlot.getSimPhoneTail()
        );

        msgNotice.setMsgContent(msgContent);
        msgNotice.setNoticeTime(new Date());
        msgNoticeList.add(msgNotice);
        //发协催消息
        Long assistCollectorId = workCallInSlot.getAssistCollectorId();
        if(assistCollectorId !=null){
            MsgNotice assistMsgNotice = new MsgNotice();
            BeanUtils.copyProperties(msgNotice, assistMsgNotice);
            assistMsgNotice.setId(null);
            assistMsgNotice.setUserId(assistCollectorId);
            msgNoticeList.add(assistMsgNotice);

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
        //上级
        if (StringUtil.isNotEmpty(workCallInSlot.getCaseNumber())) {
            CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.queryByCaseNumber(workCallInSlot.getCaseNumber());
            if (caseInfoRecord != null && caseInfoRecord.getCurrentCollectorId() != null) {
                List<MsgNotice> adminMsg = msgNoticeService.getAdminMsg(msgNotice, caseInfoRecord.getDeptId());
                msgNoticeList.addAll(adminMsg);
            }
        }
        msgNoticeService.sendAsyncMsg(ObjectUtils.distinctByUid(msgNoticeList));
    }




    public String desePhone(String phone){
        return "******"+phone.substring(phone.length()-4,phone.length());
    }

    private String maskPhoneLast2(String phone) {
        if (StringUtil.isEmpty(phone) || phone.length() < 2) {
            return "**";
        }
        return "******" + phone.substring(phone.length() - 2);
    }

    private String buildCallInMsg(String customerName, String caseNumberInfo, String contName,
                                  String maskedPhoneLast2, String callInTime, String simTail, String msgParam) {
        String simTailSafe = StringUtil.isEmpty(simTail) ? "--" : simTail;
        String contactNameSafe = StringUtil.isEmpty(contName) ? "联系人" : contName;
        String caseInfoSafe = StringUtil.isEmpty(caseNumberInfo) ? "" : caseNumberInfo;
        String customerSafe = StringUtil.isEmpty(customerName) ? "" : customerName;
        String base = String.format("案件\"%s\"%s内有\"%s%s\"，%s来电，SIM卡尾号%s，请及时查看并跟进！",
                customerSafe, caseInfoSafe, contactNameSafe, maskedPhoneLast2, callInTime, simTailSafe);
        String msgParamSafe = StringUtil.isEmpty(msgParam) ? "" : msgParam;
        return base + msgParamSafe;
    }

    private String buildUnknownCallInMsg(String maskedPhoneLast2, String callInTime, String simTail) {
        String simTailSafe = StringUtil.isEmpty(simTail) ? "--" : simTail;
        String callInTimeSafe = StringUtil.isEmpty(callInTime) ? "--" : callInTime;
        return String.format("%s呼入，%s来电，SIM卡尾号%s，请及时查看并跟进！",
                maskedPhoneLast2, callInTimeSafe, simTailSafe);
    }


}
