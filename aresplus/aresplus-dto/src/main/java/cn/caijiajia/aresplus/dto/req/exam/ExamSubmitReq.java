package cn.caijiajia.aresplus.dto.req.exam;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * ExamSubmitReq
 *
 * @author shijianpeng
 */
@Data
public class ExamSubmitReq implements Serializable {
    private static final long serialVersionUID = -2506405491857227790L;
    @ApiModelProperty(value = "考试Token", required = true)
    @NotBlank(message = "考试Token不能为空")
    private String examToken;
    @ApiModelProperty(value = "考试编号", required = true)
    @NotBlank(message = "考试编号不能为空")
    private String examNo;
    @ApiModelProperty(value = "答案", required = true)
    @NotEmpty(message = "答案不能为空")
    private List<ExamSubmitQuestionReq> answerItems;
}
