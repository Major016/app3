package cn.fintecher.fplms.service.dto;

import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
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
