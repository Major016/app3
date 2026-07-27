package cn.fintecher.fplms.service.service.node;

import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.service.repository.MobileAccountRepository;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInMsg;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInSlot;
import cn.fintecher.fplms.service.utils.WorkPhoneUtils;
import com.yomahub.liteflow.annotation.LiteflowComponent;
import com.yomahub.liteflow.core.NodeComponent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Date;

/**
 * 保存通话记录
 */
@Slf4j
@LiteflowComponent("workCallInSavePlcCallInRecord")
public class WorkCallInSavePlcCallRecordNode extends NodeComponent {
    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;
    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private MobileAccountRepository mobileAccountRepository;
    @Override
    public void process() throws Exception {
        WorkCallInMsg workCallInMsg = this.getSlot().getRequestData();
        String lockKey = DistributedLockConstant.WORK_PHONE_CALL_RECORD_SAVE_LOCK + workCallInMsg.getCallId();
        distributedLock.lock(lockKey);
        try{
            //先查询一下
            PlcCallRecord plcCallRecordOld = plcCallRecordReposittory.findByCallId(workCallInMsg.getCallId());
            if(plcCallRecordOld!=null){
                log.warn("callid重复，中断流程:{}",workCallInMsg);
                this.setIsEnd(true);
                return;
            }
            //新增电话流水
            PlcCallRecord plcCallRecord = new PlcCallRecord();
            plcCallRecord.setCallId(workCallInMsg.getCallId());
            plcCallRecord.setCallType("4");
            plcCallRecord.setAni(workCallInMsg.getPhone());

            MobileAccount mobileAccount = mobileAccountRepository.findmobileAccountByDeviceId(workCallInMsg.getDeviceId());
            String currentSimPhone = WorkPhoneUtils.getCurrentSimPhone(mobileAccount);
            String calledPhone = resolveCalledPhone(workCallInMsg.getDevicePhone(), currentSimPhone);
            plcCallRecord.setDnis(calledPhone);
            WorkCallInSlot slot = this.getSlot();
            slot.setCurrentSimPhone(calledPhone);
            slot.setSimPhoneTail(getPhoneTail4(calledPhone));
            plcCallRecord.setCallTime(workCallInMsg.getCallInTime());
            plcCallRecord.setPhone(workCallInMsg.getPhone());
            plcCallRecord.setPhoneCircuitPrefix("");
            plcCallRecord.setCreatedAt(new Date());
            plcCallRecord.setTelService(CallServiceType.AOCHUANG.getCode());
            plcCallRecordReposittory.save(plcCallRecord);
        }finally {
            distributedLock.unlock(lockKey);
        }

    }

    private String getPhoneTail4(String phone) {
        if (phone == null || phone.length() < 4) {
            return "--";
        }
        return phone.substring(phone.length() - 4);
    }

    private String resolveCalledPhone(String devicePhone, String fallbackPhone) {
        if (StringUtils.hasText(devicePhone)) {
            return devicePhone;
        }
        return fallbackPhone;
    }
}
