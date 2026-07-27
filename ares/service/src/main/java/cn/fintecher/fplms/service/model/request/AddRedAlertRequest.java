package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @Author tzl
 * @Date 2021/6/23 14:27
 * @Desc
 */
@Data
public class AddRedAlertRequest {


    @ApiModelProperty("联系信息值(电话号码)")
    @NotBlank(message = "请输入电话号码")
    private String  contValue;

    @NotBlank(message = "请输入单位名称")
    @ApiModelProperty("单位名称")
    private String  unitName;

    @NotBlank(message = "请选择敏感类型")
    @ApiModelProperty("敏感类型")
    private String  agilityType;

    @NotBlank(message = "请选择数据来源")
    @ApiModelProperty("数据来源")
    private String  fromSource;





}
