package cn.caijiajia.aresplus.dto.resp.exam;

import cn.caijiajia.aresplus.dto.vo.exam.ExamQuestionAnswerVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * ExamSubmitResp
 *
 * @author shijianpeng
 */
@Data
public class ExamSubmitResp implements Serializable {
    private static final long serialVersionUID = 1500882481677051711L;
    @ApiModelProperty(value = "考试得分")
    private Integer earnedScore;
    @ApiModelProperty(value = "考试结果:PASS-考试通过,NOT_PASS-考试未通过")
    private String result;
    @ApiModelProperty(value = "阅卷内容")
    private List<ExamQuestionAnswerVo> questionResults;
}
