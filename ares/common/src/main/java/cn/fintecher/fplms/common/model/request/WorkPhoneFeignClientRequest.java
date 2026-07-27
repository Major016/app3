package cn.fintecher.fplms.common.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkPhoneFeignClientRequest {

    /**
     * 电话流水
     */
    String callId;

    /**
     * 被叫号码
     */
    String phone;

    /**
     * 用户uid
     */
    String uid;

    /**
     * 设备id
     */
    String deviceId;

    /**
     * 供应商
     */
    String channel;

    /**
     * 卡槽(1/2)
     */
    Integer simSlot;
}
