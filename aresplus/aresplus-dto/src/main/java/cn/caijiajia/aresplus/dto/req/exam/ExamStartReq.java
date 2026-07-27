package cn.caijiajia.aresplus.dto.req.exam;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * ExamStartReq
 *
 * @author shijianpeng
 */
@Data
public class ExamStartReq implements Serializable {
    private static final long serialVersionUID = 6288367626410006529L;
    @ApiModelProperty(value = "考试Token", required = true)
    @NotBlank(message = "考试Token不能为空")
    private String examToken;
}
