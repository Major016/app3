package cn.caijiajia.aresplus.infrastructure.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlcUserTag {

    private Long id;

    @ApiModelProperty(value = "代码编号")
    private String code;

    @ApiModelProperty(value = "标签状态")
    private String tagStatus;

    @ApiModelProperty(value = "审批状态")
    private String applyStatus;

    @ApiModelProperty(value = "标签注记")
    private String note;

    @ApiModelProperty(value = "优先级")
    private Integer priority;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "所属组别")
    private String systemGroup;

    @ApiModelProperty(value = "标签性质")
    private String property;

    @ApiModelProperty(value = "所属层级")
    private String tagLevel;

    @ApiModelProperty(value = "是否可维护")
    private String isMaintain;

    @ApiModelProperty(value = "过期日类型")
    private String expireType;

    @ApiModelProperty(value = "过期日期")
    private Date expirationDate;

    @ApiModelProperty(value = "过期自然月")
    private Integer expirationMonth;

    @ApiModelProperty(value = "是否是系统标签")
    private String isSystem;

    @ApiModelProperty(value = "维护经办人ID")
    private Long agentId;

    @ApiModelProperty(value = "维护经办人代号")
    private String agentCode;

    @ApiModelProperty(value = "维护经办人姓名")
    private String agentName;

    @ApiModelProperty(value = "维护时间")
    private Date maintainDate;

    @ApiModelProperty(value = "复核人ID")
    private Long reviewerId;

    @ApiModelProperty(value = "复核人代号")
    private String reviewerCode;

    @ApiModelProperty(value = "复核人姓名")
    private String reviewerName;

    @ApiModelProperty(value = "复核时间")
    private Date reviewerDate;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    private Date updatedAt;

    @ApiModelProperty(value = "标签来源")
    private String tagSource;

    @ApiModelProperty(value = "特征值是否可见")
    private Integer visible;

    @ApiModelProperty(value = "渠道编码")
    private String tenantCode;
}