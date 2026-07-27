package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @name: MsgMatchNoticeRequest
 * @description:一键已读、删除
 * @return:
 * @date: 2021/10/15 下午6:28
 * @auther: metoo
 *
 */
@Data
public class MsgMatchNoticeRequest {
    @ApiModelProperty("消息状态")
    private String msgStatus;
    @ApiModelProperty("消息类型")
    private String messageType;
    @ApiModelProperty("通知类型")
    private String noticeType;
    @ApiModelProperty("目标消息状态")
    private String noticeStatus;
}
