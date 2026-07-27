package cn.caijiajia.aresplus.dto.resp.exam;

import cn.caijiajia.aresplus.dto.vo.exam.ExamQuestionVo;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * ExamSubmitResp
 *
 * @author shijianpeng
 */
@Data
public class ExamInfoResp implements Serializable {
    private static final long serialVersionUID = 3037038318784925812L;
    @ApiModelProperty(value = "考试编号")
    private String examNo;
    @ApiModelProperty(value = "试卷标题")
    private String paperTitle;
    @ApiModelProperty(value = "考试类型:TEMP-临时小考、STANDARD-正式考试")
    private String type;
    @ApiModelProperty(value = "及格分数线")
    private Integer passMark;
    @ApiModelProperty(value = "有效期")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date expireDate;
    @ApiModelProperty(value = "考试得分（当考试提交后有）")
    private Integer earnedScore;
    @ApiModelProperty(value = "考试结果:PASS-考试通过,NOT_PASS-考试未通过")
    private String result;
    @ApiModelProperty(value = "试题列表")
    private List<ExamQuestionVo> questions;
}
