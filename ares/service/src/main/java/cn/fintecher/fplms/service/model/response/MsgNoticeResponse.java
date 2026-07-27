package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgStatus;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;

@Data
public class MsgNoticeResponse {
    @ApiModelProperty("消息Id")
    private Long id;

    @ApiModelProperty("消息类型")
    @Enumerated(EnumType.STRING)
    private NoticeMsgType msgType;

    @ApiModelProperty("消息名称")
    @Enumerated(EnumType.STRING)
    private NoticeMsgName msgName;

    @ApiModelProperty("消息状态")
    @Enumerated(EnumType.STRING)
    private NoticeMsgStatus msgStatus;

    @ApiModelProperty("消息内容")
    private String msgContent;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("客户号")
    private String caseNumber;
}
