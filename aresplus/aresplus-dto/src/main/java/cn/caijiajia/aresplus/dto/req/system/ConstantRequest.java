package cn.caijiajia.aresplus.dto.req.system;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 常量查询
 *
 * @author shijianpeng
 */
@Data
public class ConstantRequest implements Serializable {
    private static final long serialVersionUID = 7015292226423688953L;
    @ApiModelProperty("常量名称")
    private String paramName;
    @ApiModelProperty("code")
    private String paramCode;
    @ApiModelProperty("父级Code")
    private String parentParamCode;
}
