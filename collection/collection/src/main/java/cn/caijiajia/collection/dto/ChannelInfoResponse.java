package cn.caijiajia.collection.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ChannelInfoResponse {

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

    //二级渠道名称
    private String channelLv2Name;

}
