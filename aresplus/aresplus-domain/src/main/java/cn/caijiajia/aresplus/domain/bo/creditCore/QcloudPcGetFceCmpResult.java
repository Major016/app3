package cn.caijiajia.aresplus.domain.bo.creditCore;

import lombok.Data;

import java.io.Serializable;

/**
 * QcloudPcGetFceCmpResult
 *
 * @author shijianpeng
 */
@Data
public class QcloudPcGetFceCmpResult implements Serializable {
    private static final long serialVersionUID = 8780508827186510906L;
    private String code;
    private String msg;
    private String bizSeqNo;
    private String orderNo;
    private String liveRate;
    private String similarity;
    private String occurredTime;
    private String appId;
    private String photo;
    private String sdkVersion;
    private String trtcFlag;
    private String transactionTime;
}
