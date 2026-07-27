package cn.caijiajia.aresplus.dto.req.approval;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * ApprovalSensitiveDetailReq
 *
 * @author shijianpeng
 */
@Data
public class ApprovalSensitiveDetailReq implements Serializable {
    private static final long serialVersionUID = 4050025950364963057L;
    @ApiModelProperty("用户ID")
    @NotNull(message = "用户Id必传")
    private Long userId;
    @ApiModelProperty(value = "申请号")
    @NotBlank(message = "申请号必传")
    private String applyNo;
    @ApiModelProperty(value = "Ip", hidden = true)
    private String ip;
}
