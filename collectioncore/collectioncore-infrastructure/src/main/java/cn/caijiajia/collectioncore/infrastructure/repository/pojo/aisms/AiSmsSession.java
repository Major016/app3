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
 * 交互式短信会话DML操作
 * @author pengfeng
 * @description 交互式短信会话DML操作
 * @version 1.0
 * @date 2024/04/22
 */

@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "ai_sms_session")
public class AiSmsSession {
    /**
     * @Description 主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("会话id")
    private String sessionId;

    @ApiModelProperty("交互式短信策略模板code")
    private String strategyTemplateCode;

    @ApiModelProperty("交互式短信策略模板name")
    private String strategyTemplateName;

    @ApiModelProperty("租户")
    private String tenent;

    @ApiModelProperty("nluCode")
    private String nluCode;

    @ApiModelProperty("上游触发来源系统 AI_SYSTEM:捷通AI外呼系统、BIZ_PLAN_SYSTEM:经营计划、ARES:贷后")
    private String systemSource;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("短信发送对象code")
    private String sendTargetCode;


    @ApiModelProperty("短信发送对象name")
    private String sendTargetName;

    @ApiModelProperty("接收短信电话")
    private String receivePhone;

    @ApiModelProperty("会话截止时间")
    private Date repayDeadline;

    private Integer sendCount;

    private Integer receiveCount;

    private String operator;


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