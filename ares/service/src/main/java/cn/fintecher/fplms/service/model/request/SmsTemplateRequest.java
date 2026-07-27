package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ContentTypeEnum;
import cn.fintecher.fplms.common.enums.SmsPrivatizationEnum;
import cn.fintecher.fplms.common.enums.TemplateTypeenums;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @ Author     ：mmzs.
 * @ Date       ：Created in 12:00 2020/12/8
 * @ Description：
 * @ Modified By：
 * @Version: $
 */
@Data
public class SmsTemplateRequest  {

    @ApiModelProperty("模板Id")
    private long id;

    @ApiModelProperty("模板代码")
    private String templateCode;

    @ApiModelProperty("模板名称")
    @NotBlank(message = "请填写模板名称")
    private String templateName;

    @ApiModelProperty("模板类型")
    @NotNull(message = "请选择模板类型")
    private TemplateTypeenums templateType;

    @ApiModelProperty("限发次数")
    private Integer confinedNumber;

    @ApiModelProperty("逾期天数始")
    private Integer startOverdue;

    @ApiModelProperty("逾期天数末")
    private Integer endOverdue;

    @ApiModelProperty("模板状态0启用1停用")
    private Integer archive;
    
    @Size(max = 500,message = "模板内容不能超过500字")
    @ApiModelProperty("模板内容")
    private String templateContent;

    @ApiModelProperty(value = "删除状态  0：未删除 1：已删除")
    private Integer deleteStatus;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty(value = "本人：1；三方：2；全部：3")
    private Integer sendType;

    @ApiModelProperty("内容类型")
    private ContentTypeEnum contentType;

    @ApiModelProperty("发送渠道")
    private String channel;

    @ApiModelProperty("联系人id")
    private Long contId;

    @ApiModelProperty("公私属性")
    private SmsPrivatizationEnum privatization;
}
