package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.entity.domain.ChannelSetting;
import cn.fintecher.fplms.entity.domain.QueueSignHistory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @Description 队列详情
 * @Date 2020/11/27 15:49
 **/
@Data
public class LightChannelResponse {

    private Long id;

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty("队列名称")
    private String queueName;

    @ApiModelProperty(notes = "短信模板id(plc_sms_template表Id)")
    private Long smsTemplateId;

    @ApiModelProperty(notes = "渠道类型")
    private ChannelCategory channelCategory;

    @ApiModelProperty(notes = "渠道状态")
    private ApplyStatus channelStatus;

    @ApiModelProperty(notes = "申请人代号")
    private String agentCode;

    @ApiModelProperty(notes = "启用状态")
    private CommonState status;

    @ApiModelProperty(notes = "发送对象")
    private Relationship relationship;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("创建人姓名")
    private String createName;

    @ApiModelProperty("修改人姓名")
    private String updateName;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updateTime;

    @ApiModelProperty(notes = "注记")
    private String remark;

    @ApiModelProperty("复核人")
    private  String reviewer;

    @ApiModelProperty("复合时间")
    private  Date reviewerDate;

    @ApiModelProperty("发送渠道设置")
    private Set<ChannelSetting> channelSettingSet;

    @ApiModelProperty("队列标注历史信息")
    private List<QueueSignHistory> queueSignHistoryList;

}
