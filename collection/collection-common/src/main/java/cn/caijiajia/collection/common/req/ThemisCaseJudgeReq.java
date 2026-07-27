package cn.caijiajia.collection.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 是否themis系统案件
 *
 * @author shijianpeng
 */
@ApiModel(description = "是否themis系统案件请求")
@Data
public class ThemisCaseJudgeReq implements Serializable {
    private static final long serialVersionUID = 7042367988277087713L;
    @ApiModelProperty("uid")
    @NotBlank(message = "uid不为空")
    private String uid;
}
