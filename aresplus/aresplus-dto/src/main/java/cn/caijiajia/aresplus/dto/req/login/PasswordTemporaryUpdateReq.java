package cn.caijiajia.aresplus.dto.req.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * PasswordTemporaryUpdateReq
 *
 * @author shijianpeng
 */
@Data
public class PasswordTemporaryUpdateReq implements Serializable {
    private static final long serialVersionUID = -7129232148224247728L;
    @ApiModelProperty(value = "用户Id", required = true)
    @NotNull(message = "用户Id必填")
    private Long userId;
    @ApiModelProperty(value = "使用状态", required = true)
    @NotBlank(message = "使用状态必填")
    private String usedStatus;
}