package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.common.enums.FollowupStatus;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.dto.DuyanCallDataDTO;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.CallRecordService;
import cn.fintecher.fplms.service.service.PlcCallRecordExtendService;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import cn.hutool.core.date.DateUtil;
import java.nio.charset.Charset;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Component
@Slf4j
public class DuyanCallDataListener implements MessageListener {
    @Autowired
    private CaseFollowupRecordHistoryRepository caseFollowupRecordHistoryRepository;
    @Autowired
    private CallRecordService callRecordService;

    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private PlcUserAgentInfoRepository plcUserAgentInfoRepository;

    @Autowired
    private PlcCaseDaycallRepository plcCaseDaycallRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PlcCallRecordExtendService plcCallRecordExtendService;


    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset() /*GlobalConstants.DEFAULT_CHARSET*/);
        log.info("度言话务信息回调：{}", messageBody);
        DuyanCallDataDTO duyanCallData = JSONObject.parseObject(messageBody, DuyanCallDataDTO.class);
        //获取callId
        String u_tag = JSON.parseObject(duyanCallData.getVars()).getString("U_TAG");


        String callId = JSON.parseObject(u_tag).getString("callId");
        PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(callId);
        boolean bool = false;
        if(plcCallRecord==null){
            plcCallRecord = new PlcCallRecord();
            bool =true;
        }
        plcCallRecord.setCallId(callId);
        plcCallRecord.setCallUuid(duyanCallData.getCall_uuid());
        plcCallRecord.setCallMode("0");
        plcCallRecord.setAgentId(duyanCallData.getAccount_id());
        plcCallRecord.setRingingResult(bulidRingingResult(duyanCallData.getOutcome()));
        plcCallRecord.setCallTime(DateUtil.date(Long.parseLong(duyanCallData.getCall_time())));
        if(StringUtils.isNotBlank(duyanCallData.getAnswered_time())){
            plcCallRecord.setAnswerTime(DateUtil.date(Long.parseLong(duyanCallData.getAnswered_time())));
        }
        if(StringUtils.isNotBlank(duyanCallData.getHangup_time())){
            plcCallRecord.setEndTime(DateUtil.date(Long.parseLong(duyanCallData.getHangup_time())));
        }
        plcCallRecord.setRingLength(duyanCallData.getRing_time());
        plcCallRecord.setTalkLength(duyanCallData.getDuration());
        plcCallRecord.setAni(duyanCallData.getCaller());
        plcCallRecord.setDnis(duyanCallData.getCallee());
        plcCallRecord.setPhone(duyanCallData.getCallee());
        if(plcCallRecord.getContId()==null){
            Long contId = JSON.parseObject(u_tag).getLong("contId");
            plcCallRecord.setContId(contId);
        }
        if(bool){
            plcCallRecord.setConnId(duyanCallData.getCall_uuid());
            plcCallRecord.setCallType("3");
            String caseNumber = JSON.parseObject(u_tag).getString("caseNumber");
            plcCallRecord.setCaseNumber(caseNumber);
            Long contId = JSON.parseObject(u_tag).getLong("contId");
            plcCallRecord.setContId(contId);
            Optional<PersonalContact> optional = personalContactRepository.findById(contId);
            if(optional.isPresent()){
                PersonalContact personalContact = optional.get();
                plcCallRecord.setContName(personalContact.getContName());
                plcCallRecord.setSocialRelations(personalContact.getSocialRelation());
                plcCallRecord.setPhoneType(personalContact.getContactRelation());
            }
            Date callTime = plcCallRecord.getCallTime();
            if(callTime==null){
                callTime = new Date();
            }
            PlcUserAgentInfo plcUserAgentInfo = plcUserAgentInfoRepository.findByAccountId(duyanCallData.getAccount_id(),callTime);
            if(plcUserAgentInfo!=null){
                plcCallRecord.setAgentExt(plcUserAgentInfo.getAgentExt());
                plcCallRecord.setAgentId(plcUserAgentInfo.getAccountId());
                plcCallRecord.setOperatorId(plcUserAgentInfo.getUserId());

                Optional<User> userOptional = userRepository.findById(plcUserAgentInfo.getUserId());
                if(userOptional.isPresent()){
                    User user = userOptional.get();
                    plcCallRecord.setDeptId(user.getDepartment().getId());
                    plcCallRecord.setDeptName(user.getDepartment().getDeptName());
                }
            }
            plcCallRecord.setTelService(CallServiceType.DUYAN.getCode());
        }
        plcCallRecordReposittory.save(plcCallRecord);

        //新增通话记录ext
        PlcCallRecordExt plcCallRecordExt = new PlcCallRecordExt();
        plcCallRecordExt.setCallId(callId);
        plcCallRecordExt.setBusinessCode("");
        plcCallRecordExt.setLostCall("");
        plcCallRecordExtendService.savePlcCallRecordExtend(plcCallRecordExt);

        //保存通话次数
        saveDayCall(plcCallRecord,plcCallRecord.getRingingResult(),plcCallRecord.getAnswerTime(),bool);
        //自动下催记
        autoFollowup(plcCallRecord);



    }

    public void autoFollowup(PlcCallRecord plcCallRecord){
        if("0".equals(plcCallRecord.getRingingResult())){
            return;
        }
        Date date = new Date();
        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setPhoneCode(bulidPhoneCode(plcCallRecord.getRingingResult()));
        caseFollowupRecord.setOperatorId(0L);
        caseFollowupRecord.setTargetPhone(plcCallRecord.getDnis());
        caseFollowupRecord.setRelationShip(plcCallRecord.getSocialRelations());
        caseFollowupRecord.setContName(plcCallRecord.getContName());
        //更新客户信息表催记字段
        caseInfoRepository.updateFollowupInfo(plcCallRecord.getCaseNumber(), date, bulidPhoneCode(plcCallRecord.getRingingResult()), FollowupStatus.YES.name());
        caseFollowupRecord.setCaseNumber(plcCallRecord.getCaseNumber());
        caseFollowupRecord.setCallType(0);
        caseFollowupRecord.setCallId(plcCallRecord.getCallId());
        caseFollowupRecord.setOperatorRealName(Constants.SYSTEM_STR);
        caseFollowupRecord.setOperatorTime(date);
        caseFollowupRecordRepository.save(caseFollowupRecord);
    }


    public void saveDayCall(PlcCallRecord plcCallRecord,String callResult,Date callAnswerTime,boolean bool){
        Optional<PersonalContact> personalContactOptional = personalContactRepository.findById(plcCallRecord.getContId());
        if (personalContactOptional.isPresent()) {
            // 联系人存在，查询拨打记录表并更新接通次数
            PersonalContact personalContact = personalContactOptional.get();
            BooleanBuilder builder = new BooleanBuilder();
            QPlcCaseDaycall qPlcCaseDaycall = QPlcCaseDaycall.plcCaseDaycall;
            builder.and(qPlcCaseDaycall.phone.eq(personalContact.getContValue()));
            builder.and(qPlcCaseDaycall.caseNumber.eq(personalContact.getCaseNumber()));
            builder.and(qPlcCaseDaycall.todayDate.eq(DateUtils.convert2Str(new Date(), DateUtils.YMD)));
            List<PlcCaseDaycall> daycall = IterableUtils.toList(plcCaseDaycallRepository.findAll(builder));
            PlcCaseDaycall plcCaseDaycall = null;
            if (CollectionUtils.isNotEmpty(daycall)) {
                //当日拨打次数记录表
                plcCaseDaycall = daycall.get(0);
                if(bool){
                    //今日已拨打
                    plcCaseDaycall.setTodayDial(plcCaseDaycall.getTodayDial() + 1);
                }

                plcCaseDaycall.setUpdatedAt(new Date());
            } else {
                plcCaseDaycall = new PlcCaseDaycall();
                //客户号
                plcCaseDaycall.setCaseNumber(personalContact.getCaseNumber());
                //今日已拨打
                plcCaseDaycall.setTodayDial(1);
                //今日已接通
                plcCaseDaycall.setTodayAccepted(0);
                plcCaseDaycall.setCreatedAt(new Date());
                plcCaseDaycall.setUpdatedAt(new Date());
                //联系人号码
                plcCaseDaycall.setPhone(personalContact.getContValue());
                //当天日期
                plcCaseDaycall.setTodayDate(DateUtils.convert2Str(new Date(), DateUtils.YMD));
            }
            if ("0".equals(callResult)) {//接通
                //今日已接通
                plcCaseDaycall.setTodayAccepted(plcCaseDaycall.getTodayAccepted() + 1);
                //最近接通时间
                personalContact.setLatelyAnswerTime(callAnswerTime);
            }else{
                personalContact.setPhoneCode(bulidPhoneCode(callResult));
            }
            //最近联系时间
            personalContact.setLatelyContactTime(new Date());
            personalContact.setUpdatedAt(new Date());
            //跟新联系表的接通时间
            personalContactRepository.save(personalContact);
            plcCaseDaycallRepository.save(plcCaseDaycall);

    }else{
            BooleanBuilder builder = new BooleanBuilder();
            QPlcCaseDaycall qPlcCaseDaycall = QPlcCaseDaycall.plcCaseDaycall;
            builder.and(qPlcCaseDaycall.phone.eq(plcCallRecord.getDnis()));
            builder.and(qPlcCaseDaycall.caseNumber.eq(plcCallRecord.getCaseNumber()));
            builder.and(qPlcCaseDaycall.todayDate.eq(DateUtils.convert2Str(new Date(), DateUtils.YMD)));
            List<PlcCaseDaycall> daycall = IterableUtils.toList(plcCaseDaycallRepository.findAll(builder));
            PlcCaseDaycall plcCaseDaycall = null;
            if (CollectionUtils.isNotEmpty(daycall)) {
                //当日拨打次数记录表
                plcCaseDaycall = daycall.get(0);
                if(bool){
                    //今日已拨打
                    plcCaseDaycall.setTodayDial(plcCaseDaycall.getTodayDial() + 1);
                }

                plcCaseDaycall.setUpdatedAt(new Date());
            } else {
                plcCaseDaycall = new PlcCaseDaycall();
                //客户号
                plcCaseDaycall.setCaseNumber(plcCallRecord.getCaseNumber());
                //今日已拨打
                plcCaseDaycall.setTodayDial(1);
                //今日已接通
                plcCaseDaycall.setTodayAccepted(0);
                plcCaseDaycall.setCreatedAt(new Date());
                plcCaseDaycall.setUpdatedAt(new Date());
                //联系人号码
                plcCaseDaycall.setPhone(plcCallRecord.getDnis());
                //当天日期
                plcCaseDaycall.setTodayDate(DateUtils.convert2Str(new Date(), DateUtils.YMD));
            }
            if ("0".equals(callResult)) {//接通
                //今日已接通
                plcCaseDaycall.setTodayAccepted(plcCaseDaycall.getTodayAccepted() + 1);

            }
            plcCaseDaycallRepository.save(plcCaseDaycall);
        }


}


    public String bulidRingingResult(String outcome){
        switch(outcome){
            case "USER_BUSY":
                return "9";
            case "SUSPENDED":
                return "4";
            case "SUCCESS":
                return "0";
            case "POWER_OFF":
                return "2";
            case "NOT_EXIST":
                return "3";
            case "FAIL":
                return "1";
            default:
                return "-2";
        }
    }

    public String bulidPhoneCode(String callResult){
        if ("2".equals(callResult) ||
                "12".equals(callResult)) {
            return "OFF";
        }else if ("3".equals(callResult) ||
                "18".equals(callResult)) {
            return "LOOO";
        }else if ("11".equals(callResult)){
            return "LIMI";
        }else if("4".equals(callResult) ||
                "8".equals(callResult) ||
                "16".equals(callResult)){
            return "STOP";
        }else if("5".equals(callResult) ||
                "6".equals(callResult) ||
                "7".equals(callResult) ||
                "9".equals(callResult) ||
                "10".equals(callResult) ||
                "13".equals(callResult) ||
                "14".equals(callResult) ||
                "19".equals(callResult) ||
                "20".equals(callResult) ||
                "21".equals(callResult)) {
            return "BUSY";
        }else if("15".equals(callResult) ||
                "1".equals(callResult) ||
                "17".equals(callResult) ||
                "22".equals(callResult) ||
                "23".equals(callResult) ||
                "24".equals(callResult) ||
                "25".equals(callResult) ||
                "26".equals(callResult)) {
            return "NOAS";
        }else{
            return "ZLWSB";
        }

    }



}