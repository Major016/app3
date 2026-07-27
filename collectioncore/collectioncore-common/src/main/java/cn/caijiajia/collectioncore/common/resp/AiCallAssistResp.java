package cn.caijiajia.collectioncore.common.resp;

import lombok.Data;


@Data
public class AiCallAssistResp {

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 是否允许外呼
     */
    private Boolean isAllowCall;

    /**
     * 拒绝码
     */
    private String refuseCode;

    /**
     * 拒绝原因
     */
    private String refuseMsg;
    /**
     * 线路前缀
     */
    private String phoneCircuitPrefix;
    /**
     * 主叫号码
     */
    private String callingNumber;

}
