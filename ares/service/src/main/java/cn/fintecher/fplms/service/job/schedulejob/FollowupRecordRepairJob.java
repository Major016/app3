package cn.fintecher.fplms.service.job.schedulejob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgStatus;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.common.utils.Md5;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@JobInfo
@Service
public class FollowupRecordRepairJob extends JobExecutor {
    private static final Logger logger = LoggerFactory.getLogger(FollowupRecordRepairJob.class);

    @Autowired
    private MsgNoticeRepository msgNoticeRepository;

    @Autowired
    private MsgNoticeService msgNoticeService;

    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private  CaseFollowupRecordRepairRepository caseFollowupRecordRepairRepository;

    @Autowired
    private CasePersonalContactRepository casePersonalContactRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private SwitchConfigs switchConfigs;
    @Override
    public JobResult execute(String externalData) {
        log.info("FollowupRecordRepairJob begin");
        try {
            if(switchConfigs.getAddFollowupSwitch()==0){
                detailJob();//发送消息
            }
        }catch (Exception e){
            log.info("FollowupRecordRepairJob Exception"+e.getMessage());
        }
        log.info("FollowupRecordRepairJob end");
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


    public void detailJob(){
        //挂机时间在前10分钟内，有哪些genesys的接通的call_id（call_type等于 2/3/6/7/8/9 ，且能关联到案件号的）但没有电话总结流水的
        //-------呼入/呼出/客服转接/手工拨号/一键多呼/预测外呼
        //2呼入和7手工拨号的时候是没有conId和caseNumber的
        //先把10分钟内打电话的流水给捞出来，再去找这些记录哪些没有催记，没有催记的通知经办记催记
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<PlcCallRecord> plcCallRecords = plcCallRecordReposittory.findByEndTime(sdf.format(DateUtil.offsetMinute(new Date(),-19)),
                sdf.format(DateUtil.offsetMinute(new Date(),-9)),"0",sdf.format(DateUtil.offsetHour(new Date(),-24)));
        if(ObjectUtil.isNotEmpty(plcCallRecords)){
            plcCallRecords=plcCallRecords.stream().filter(e->ObjectUtil.isNotEmpty(e.getCaseNumber())).collect(Collectors.toList());//过滤没有客户号的电话流水
            for(PlcCallRecord plcCallRecord:plcCallRecords){
                try{
                    CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(plcCallRecord.getCaseNumber());
                    if(ObjectUtil.isEmpty(caseInfo)){
                        //客户号不能匹配到案件,doNothing
                    }else{
                        //判断这条通话记录是否有催记
                        if(ObjectUtil.isNotEmpty(plcCallRecord.getCallId())){//callId存在
                            CaseFollowupRecord caseFollowupRecord = caseFollowupRecordRepository.findFirstByCaseNumberAndCallId(plcCallRecord.getCaseNumber(),
                                    plcCallRecord.getCallId());
                            if(ObjectUtil.isEmpty(caseFollowupRecord)){//没有催记发消息、记录补充记录表
                                saveRepairData(plcCallRecord,caseInfo);//记录补充记录表
                            }
                        }
                    }
                }catch (Exception e){
                    log.info("FollowupRecordRepairJob Exception:"+e.getMessage());
                    continue;
                }
            }
        }
    }

    public void sendMessage(PlcCallRecord plcCallRecord,String customerName){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        MsgNotice msgNotice = new MsgNotice();
        //msgNotice.setUid(order.getUid());没有uid就不填
        msgNotice.setCaseNumber(plcCallRecord.getCaseNumber());
        msgNotice.setMsgName(NoticeMsgName.FOLLOWUP_RECORD_REPAIR);//消息名称:电话总结待补充
        msgNotice.setMsgType(NoticeMsgType.FOLLOWUP_RECORD_REPAIR);//消息类型:补充总结
        msgNotice.setMsgContent("您对客户:"+customerName+String.format(Constant.MSG_FORMAT, plcCallRecord.getCaseNumber())+"在"+
                sdf.format(ObjectUtil.isEmpty(plcCallRecord.getCallTime())?new Date():plcCallRecord.getCallTime())+"的通话没有操作总结，请补充！");
        msgNotice.setUserId(plcCallRecord.getOperatorId());//发送消息人为电话流水操作人
        msgNotice.setCreatedAt(new Date());
        msgNotice.setNoticeType(MsgNoticeType.BUSINESS);//通知类型
        msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
        msgNotice.setUpdatedAt(new Date());
        msgNotice.setCreatedAt(new Date());
        msgNotice.setIsDelete(0);
        msgNotice.setNoticeTime(new Date());
        msgNoticeRepository.save(msgNotice);
        msgNoticeService.sendWebsocketMsg(msgNotice);
    }

    public void saveRepairData(PlcCallRecord plcCallRecord,CaseInfo caseInfo){
        CaseFollowupRecordRepair caseFollowupRecordRepair = caseFollowupRecordRepairRepository.findByCallId(plcCallRecord.getCallId());
        if(ObjectUtil.isEmpty(caseFollowupRecordRepair)){//保证callId的唯一性
            CaseFollowupRecordRepair repair = new CaseFollowupRecordRepair();
            //plcCallRecord的数据填充
            repair.setCallId(plcCallRecord.getCallId());
            repair.setCallType(plcCallRecord.getCallType());
            repair.setCaseNumber(plcCallRecord.getCaseNumber());
            repair.setCallTime(ObjectUtil.isEmpty(plcCallRecord.getCallTime())? new Date() : plcCallRecord.getCallTime());
            repair.setEndTime(ObjectUtil.isEmpty(plcCallRecord.getEndTime())? new Date() : plcCallRecord.getEndTime());
            String callName = userRepository.queryUserNameById(String.valueOf(plcCallRecord.getOperatorId()));
            repair.setCallName(ObjectUtil.isEmpty(callName) ? "" : callName);//电话拨打人为电话流水表操作人
            if(ObjectUtil.isNotEmpty(plcCallRecord.getContId())){//联系人信息存在
                //根据电话流水捞出来联系人数据
                PersonalContact personalContact = casePersonalContactRepository.findById(plcCallRecord.getContId()).get();
                //personalContact的数据填充:社会关系、联系人姓名、号码类型、电话号码
                repair.setContName(ObjectUtil.isEmpty(personalContact.getContName())?"":personalContact.getContName());
                repair.setSocialRelation(ObjectUtil.isEmpty(personalContact.getSocialRelation())?"":personalContact.getSocialRelation());
                repair.setContactRelation(ObjectUtil.isEmpty(personalContact.getContactRelation())?"":personalContact.getContactRelation());
                repair.setContValue(ObjectUtil.isEmpty(personalContact.getContValue())?"":personalContact.getContValue());
                repair.setContId(personalContact.getId());
            }
            //系统数据填充
            repair.setStatus(0);//初始状态都是未处理
            repair.setCreatedAt(new Date());
            repair.setCreatedName("system");
            repair.setFlowId(Md5.mD5Encode(""+System.currentTimeMillis()));
            caseFollowupRecordRepairRepository.save(repair);
            sendMessage(plcCallRecord,ObjectUtil.isEmpty(caseInfo.getCustomerName())?"":caseInfo.getCustomerName());//发送消息
        }
    }
}
