package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author qiumingli
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportTaskResultDetailResp {
    @ApiModelProperty("方案code")
    private String planCode;
    @ApiModelProperty("绩效名称")
    private String subjectName;
    @ApiModelProperty("排序")
    private Long sort;
    @ApiModelProperty("指标结果")
    private String result;
}
