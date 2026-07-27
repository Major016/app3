package cn.caijiajia.collectionchannel.application.service.loan.shuhe.feginclient.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * 渠道
 *
 * @author shijianpeng
 */
@Data
public class ChannelInfoResp implements Serializable {
    private static final long serialVersionUID = -8220310598398829688L;
    /**
     * 错误码	200:成功
     */
    private String reasonCode;
    /**
     * 错误描述	200:成功
     */
    private String reasonMsg;
    /**
     * 操作结果	S:处理成功  F:处理失败
     */
    private String result;
    /**
     * 一级渠道	一级渠道code
     */
    private String channelLv1;
    /**
     * 二级渠道	二级渠道code
     */
    private String channelLv2;
    /**
     * 二级渠道名称
     */
    private String channelLv2Name;
}
