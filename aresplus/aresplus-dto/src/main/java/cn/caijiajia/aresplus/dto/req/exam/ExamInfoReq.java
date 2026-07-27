package cn.caijiajia.aresplus.dto.req.exam;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * ExamInfoReq
 *
 * @author shijianpeng
 */
@Data
public class ExamInfoReq implements Serializable {
    private static final long serialVersionUID = 5389924438809936336L;
    @ApiModelProperty(value = "考试Token", required = true)
    @NotBlank(message = "考试Token不能为空")
    private String examToken;
    @ApiModelProperty(value = "考试编号", required = true)
    @NotBlank(message = "考试编号不能为空")
    private String examNo;
}
