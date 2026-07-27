package cn.caijiajia.aresplus.dto.req.user.manage;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * UnlockUserReq
 *
 * @author shijianpeng
 */
@Data
public class UnlockUserReq implements Serializable {
    private static final long serialVersionUID = -5157443964833004104L;
    @ApiModelProperty(value = "用户Id", required = true)
    @NotNull(message = "用户Id必填")
    private Long userId;
    @ApiModelProperty(value = "是否取消考试：Y-是，N-否", required = true)
    private String cancelExam;
}
