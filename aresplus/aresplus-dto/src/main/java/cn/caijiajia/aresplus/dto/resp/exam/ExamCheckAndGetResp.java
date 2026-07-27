package cn.caijiajia.aresplus.dto.resp.exam;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * ExamCheckAndGetResp
 *
 * @author shijianpeng
 */
@Data
public class ExamCheckAndGetResp implements Serializable {
    private static final long serialVersionUID = -705242173150812569L;
    @ApiModelProperty("考试Token")
    private String examToken;
    @ApiModelProperty("考试名称")
    private String examName;
}