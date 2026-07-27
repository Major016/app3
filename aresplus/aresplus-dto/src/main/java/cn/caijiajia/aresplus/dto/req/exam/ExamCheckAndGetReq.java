package cn.caijiajia.aresplus.dto.req.exam;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * ExamCheckAndGetReq
 *
 * @author shijianpeng
 */
@Data
public class ExamCheckAndGetReq implements Serializable {
    private static final long serialVersionUID = 9006093161335267773L;
    @ApiModelProperty(value = "userId", required = true)
    @NotNull(message = "userId必填")
    private Long userId;
    @ApiModelProperty(value = "是否账号锁定", required = true)
    @NotNull(message = "是否账号锁定必填")
    private Boolean isLocked;
}