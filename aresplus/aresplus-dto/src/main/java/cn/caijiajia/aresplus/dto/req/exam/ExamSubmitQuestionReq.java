package cn.caijiajia.aresplus.dto.req.exam;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * ExamSubmitQuestionReq
 *
 * @author shijianpeng
 */
@Data
public class ExamSubmitQuestionReq implements Serializable {
    private static final long serialVersionUID = -2506405491857227790L;
    @ApiModelProperty(value = "试题编号", required = true)
    @NotBlank(message = "试题编号不能为空")
    private String quNo;
    @ApiModelProperty(value = "回答选项", required = true)
    @NotEmpty(message = "回答选项不能为空")
    private List<String> answerOptCaptions;
}
