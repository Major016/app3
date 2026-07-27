package cn.caijiajia.aresplus.dto.vo.exam;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * ExamQuestionVo
 *
 * @author shijianpeng
 */
@Data
public class ExamQuestionAnswerVo implements Serializable {
    private static final long serialVersionUID = 4893514144155056927L;
    @ApiModelProperty(value = "问题标识")
    private String quNo;
    @ApiModelProperty(value = "是否正确:Y-是,N-否")
    private String isCorrect;
}
