package cn.fintecher.fplms.service.service.node;

import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.service.CaseFollowupRecordService;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInMsg;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInSlot;
import com.yomahub.liteflow.annotation.LiteflowComponent;
import com.yomahub.liteflow.core.NodeComponent;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 更新通话记录
 * @author liuyafe
 * @version 1.0
 * @date 2022/5/18 16:28
 */
@Slf4j
@LiteflowComponent("workCallInUpdatePlcCallInRecord")
public class WorkCallInUpdatePlcCallRecordNode extends NodeComponent {
    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private CaseFollowupRecordService caseFollowupRecordService;


    @Override
    public void process() throws Exception {
        WorkCallInMsg workCallInMsg = this.getSlot().getRequestData();
        WorkCallInSlot workCallInSlot = this.getSlot();
        PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(workCallInMsg.getCallId());
        log.info("workCallInUpdatePlcCallInRecord,callId={},Imei={},iccId={}",workCallInMsg.getCallId(), workCallInMsg.getDeviceImei(), workCallInMsg.getDeviceIccid());
        if (plcCallRecord == null) {
            log.warn("workCallInUpdatePlcCallInRecord notFound,callId={}",workCallInMsg.getCallId());
            return;
        }
        if(StringUtil.isNotBlank(workCallInSlot.getCaseNumber())){
            plcCallRecord.setCaseNumber(workCallInSlot.getCaseNumber());
        }
        if(workCallInSlot.getUser()!=null){
            plcCallRecord.setOperatorId(workCallInSlot.getUser().getId());
        }else{
            plcCallRecord.setOperatorId(0L);
        }
        if(StringUtil.isNotBlank(workCallInSlot.getCaseNumber())){
            PersonalContact personalContact =personalContactRepository.findOtherByContValueCaseNumber(workCallInMsg.getPhone(),workCallInSlot.getCaseNumber());
            if(personalContact!=null){
                plcCallRecord.setContId(personalContact.getId());
                plcCallRecord.setContName(personalContact.getContName());
                plcCallRecord.setSocialRelations(personalContact.getSocialRelation());
                plcCallRecord.setPhoneType(personalContact.getContactRelation());
            }
        }
        plcCallRecord.setUpdatedAt(new Date());
        plcCallRecordReposittory.save(plcCallRecord);
        //初始化小结
        caseFollowupRecordService.wzjFollowup(plcCallRecord);
    }
}
