package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 方案计算详情
 * @author qiumingli
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanCalculateDetailResp {
    @ApiModelProperty("方案名称")
    private String planName;

    @ApiModelProperty("方案code")
    private String planCode;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("计算类型")
    private String calculateType;

    @ApiModelProperty("当月最新绩效日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date latestMeasureDate;


}
