package cn.fintecher.fplms.service.service.node.slot;

import com.yomahub.liteflow.entity.data.AbsSlot;
import lombok.Data;

import java.util.Date;

/**
 * 工作手机呼入请求
 */
@Data
public class WorkCallInMsg {
    /**
     * 哪台设备
     */
    public String deviceId;
    /**
     * 哪台设备的IMEI
     */
    public String deviceImei;
    /**
     * 设备号码
     */
    public String devicePhone;
    /**
     * 设备号码的iccid
     */
    public String deviceIccid;
    /**
     * 呼入的手机号
     */
    public String phone;
    /**
     * 设备上生成的一个callId
     */
    public String callId;
    /**
     * 电话呼入时间
     */
    public Date callInTime;

}
