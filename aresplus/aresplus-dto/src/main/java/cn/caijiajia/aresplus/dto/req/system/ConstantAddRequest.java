package cn.caijiajia.aresplus.dto.req.system;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 常量查询
 *
 * @author shijianpeng
 */
@Data
public class ConstantAddRequest implements Serializable {
    private static final long serialVersionUID = 7015292226423688953L;
    @NotBlank(message = "请输入常量代码")
    @ApiModelProperty("常量代码")
    private String paramCode;
    @NotBlank(message = "请输入常量名称")
    @ApiModelProperty("常量名称")
    private String paramName;
    @NotBlank(message = "请输入常量值")
    @ApiModelProperty("常量值")
    private String paramValue;
    @ApiModelProperty("常量备注")
    private String description;
    @ApiModelProperty("父级常量代码")
    private String parentParamCode;
}
