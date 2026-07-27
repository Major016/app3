package cn.caijiajia.collectioncore.common.resp.aisms;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 *交互式短信策略模板响应类
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/24 15:12
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiSmsStrategyTemplateResp", description = "交互式短信策略模板响应类")
public class AiSmsStrategyTemplateResp {
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("策略模板code")
    private String strategyTemplateCode;

    @ApiModelProperty("策略模板name")
    private String strategyTemplateName;

    @ApiModelProperty("经营计划key")
    private String bizKey;

    @ApiModelProperty("计划描述信息")
    private String comment;

    @ApiModelProperty("nlu模型code")
    private String nluCode;

    @ApiModelProperty("nlu模型名称")
    private String nluName;

    @ApiModelProperty("短信发送对象code")
    private String sendTargetCode;

    @ApiModelProperty("有效期类型")
    private String periodType;

    @ApiModelProperty("有效期截止时间")
    private String periodTime;

    @ApiModelProperty("时间类型")
    private String timeType;

    @ApiModelProperty("租户code")
    private String tenent;

    @ApiModelProperty("租户名称")
    private String tenentName;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
