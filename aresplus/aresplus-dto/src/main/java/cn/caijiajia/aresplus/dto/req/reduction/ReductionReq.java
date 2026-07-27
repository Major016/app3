package cn.caijiajia.aresplus.dto.req.reduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * ReductionReq
 *
 * @author shijianpeng
 */
@Data
public class ReductionReq implements Serializable {
    private static final long serialVersionUID = 8089555585182081220L;
    @ApiModelProperty("applyNo")
    @NotBlank(message = "applyNo不能为空")
    private String applyNo;
}
