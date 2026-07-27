package cn.caijiajia.aresplus.dto.req.system;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 常量查询
 *
 * @author shijianpeng
 */
@Data
public class ConstantUpdateRequest implements Serializable {
    private static final long serialVersionUID = 7015292226423688953L;
    @NotNull(message = "常量Id必传")
    @ApiModelProperty("唯一主键")
    private Long id;
    @NotBlank(message = "请输入常量名称")
    @ApiModelProperty("常量名称")
    private String paramName;
    @NotBlank(message = "请输入常量值")
    @ApiModelProperty("常量值")
    private String paramValue;
    @ApiModelProperty("常量备注")
    private String description;
}
