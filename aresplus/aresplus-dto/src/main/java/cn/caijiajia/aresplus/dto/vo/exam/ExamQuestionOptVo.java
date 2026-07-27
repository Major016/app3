package cn.caijiajia.aresplus.dto.vo.exam;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * ExamQuestionOptVo
 *
 * @author shijianpeng
 */
@Data
public class ExamQuestionOptVo implements Serializable {
    private static final long serialVersionUID = -8061216961123363794L;
    @ApiModelProperty(value = "选项标识")
    private String optNo;
    @ApiModelProperty(value = "选项内容")
    private String optContent;
    @ApiModelProperty(value = "选项名称")
    private String optCaption;
}