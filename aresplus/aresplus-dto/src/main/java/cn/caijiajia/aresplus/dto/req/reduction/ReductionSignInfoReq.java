package cn.caijiajia.aresplus.dto.req.reduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReductionSignInfoReq implements Serializable {

    private static final long serialVersionUID = 8218550129153061924L;

    @ApiModelProperty(value = "减免编号")
    @NotBlank(message = "减免编号不能为空")
    private String reductionNo;

    @ApiModelProperty(value = "uid")
    @NotBlank(message = "uid不能为空")
    private String uid;
}
