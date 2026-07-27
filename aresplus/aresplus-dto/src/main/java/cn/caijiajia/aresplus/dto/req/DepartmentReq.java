package cn.caijiajia.aresplus.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * DepartmentReq
 *
 * @author shijianpeng
 */
@Data
public class DepartmentReq implements Serializable {
    private static final long serialVersionUID = -8130552798644321058L;
    @NotBlank(message = "是否刷新必传")
    @ApiModelProperty("是否刷新：1-是，0-否")
    private String isFlush;
    @NotBlank(message = "是否转树必传")
    @ApiModelProperty("是否转树：1-是，0-否")
    private String isNeedTree;
}
