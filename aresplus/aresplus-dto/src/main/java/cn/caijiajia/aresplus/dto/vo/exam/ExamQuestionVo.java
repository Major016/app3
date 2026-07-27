package cn.caijiajia.aresplus.dto.vo.exam;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * ExamQuestionVo
 *
 * @author shijianpeng
 */
@Data
public class ExamQuestionVo implements Serializable {
    private static final long serialVersionUID = 4893514144155056927L;
    @ApiModelProperty(value = "问题标识")
    private String quNo;
    @ApiModelProperty(value = "问题标题")
    private String title;
    @ApiModelProperty(value = "试题分数")
    private String costScore;
    @ApiModelProperty(value = "问题类型:SINGLE:单选， MULTIPLE:多选")
    private String questionType;
    @ApiModelProperty(value = "问题选项列表")
    private List<ExamQuestionOptVo> opts;
    @ApiModelProperty(value = "回答选项（当考试提交后有）")
    private List<String> answerOptCaptions;
    @ApiModelProperty(value = "正确选项")
    private List<String> correctOptCaptions;
    @ApiModelProperty(value = "是否正确:Y-是,N-否（当考试提交后有）")
    private String isCorrect;
    @ApiModelProperty(value = "解析内容")
    private String analysis;
}
