package cn.caijiajia.aresplus.dto.common;

import cn.caijiajia.aresplus.dto.enums.MsgNoticeType;
import cn.caijiajia.aresplus.dto.enums.NoticeMsgName;
import cn.caijiajia.aresplus.dto.enums.NoticeMsgType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class SendMsgNoticeDTO {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("通知类型")
    private MsgNoticeType noticeType;

    @ApiModelProperty("消息类型")
    private NoticeMsgType msgType;

    @ApiModelProperty("消息名称")
    private NoticeMsgName msgName;

    @ApiModelProperty("消息内容")
    private String msgContent;

    @ApiModelProperty("通知对象")
    private Long userId;

    @ApiModelProperty("通知时间")
    private Date noticeTime;

}
