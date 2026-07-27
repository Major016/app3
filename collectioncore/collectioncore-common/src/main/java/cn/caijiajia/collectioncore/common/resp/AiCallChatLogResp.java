package cn.caijiajia.collectioncore.common.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/15 10:08
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiCallChatLogResp", description = "查询聊天记录返回实体")
public class AiCallChatLogResp {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("任务流水号")
    private String bizSerial;

    @ApiModelProperty("话务流水号")
    private String callSerial;

    @ApiModelProperty("对话Id")
    private String conversationId;

    @ApiModelProperty("角色")
    private String role;

    @ApiModelProperty("该句对话开始时间")
    private String beginTime;

    @ApiModelProperty("该句对话结束时间")
    private String endTime;

    @ApiModelProperty("该句对话内容")
    private String content;

    @ApiModelProperty("对应会话节点or知识库编码 ，说话角色是坐席身份时需要")
    private String node;

    @ApiModelProperty("客户本句话对应的意图，说话角色是客户时需要")
    private String intention;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("删除标记")
    private String delFlag;

    @ApiModelProperty("通话开始时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date callBeginTime;

    @ApiModelProperty("通话结束时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date callEndTime;

    @ApiModelProperty("callId")
    private Long callId;
}
