package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @Author : SunHao
 * @Description : 系统参数修改请求
 * @Date : 2018/9/5.
 */

@Data
public class ModifySystemParamRequest {

    @ApiModelProperty("系统参数ID")
    private Long id;

    @NotBlank(message = "{paramName.is.required}")
    @ApiModelProperty(notes = "参数名称")
    private String paramName;

    @NotBlank(message = "{paramValue.is.required}")
    @ApiModelProperty(notes = "参数值")
    private String paramValue;

    @ApiModelProperty(notes = "参数Code")
    private String paramCode;

    @ApiModelProperty(notes = "参数状态")
    private CommonState paramStatus;

    @ApiModelProperty(notes = "参数是否可修改")
    private CommonState paramSign;

    @ApiModelProperty(notes = "参数说明")
    private String description;
}
