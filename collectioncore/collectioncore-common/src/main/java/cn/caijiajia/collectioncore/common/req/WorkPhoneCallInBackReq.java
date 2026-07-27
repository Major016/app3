package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkPhoneCallInBackReq {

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
    public Long callInTime;

    /**
     * 租户
     */
    public String tenantId;
}
