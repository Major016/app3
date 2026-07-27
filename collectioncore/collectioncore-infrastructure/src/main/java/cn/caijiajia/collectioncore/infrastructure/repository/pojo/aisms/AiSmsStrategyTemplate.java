package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 交互式短信策略模板DML操作
 * @author pengfeng
 * @description 交互式短信策略模板DML操作
 * @version 1.0
 * @date 2024/04/22
 */

@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "ai_sms_strategy_template")
public class AiSmsStrategyTemplate {
    /**
     * @Description 主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @ApiModelProperty("租户")
    private String tenent;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

    /**
     * 数据库创建时间
     */
    private Date updatedAt;
    /**
     * 数据库更新时间
     */
    private Date createdAt;


}